package com.blueeyespark.schoolequipment.grimoire;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.UUID;

/**
 * Explicit physical-book ownership. Never auto-binds a book on pickup:
 * a thief holding an unbound book is NOT proof of its original owner.
 *
 * Recall moves exactly one already-existing stack from a loaded online
 * inventory. It never creates a second Grimoire or changes other mods.
 */
public final class GrimoireSoulbind {
    private static final String PLAYER_KEY = "ArcaneHorizonsBoundGrimoire";
    private static final String BOOK_OWNER = "SoulboundOwner";

    private GrimoireSoulbind() {}

    public static UUID boundOwner(ItemStack book) {
        if (!GrimoireLocator.isMaster(book)) return null;
        var tag = book.getTag();
        if (tag == null || !tag.contains(GrimoireData.ROOT, 10)) return null;
        CompoundTag root = tag.getCompound(GrimoireData.ROOT);
        return root.hasUUID(BOOK_OWNER) ? root.getUUID(BOOK_OWNER) : null;
    }

    public static UUID ownerBook(ServerPlayer player) {
        CompoundTag data = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        return data.hasUUID(PLAYER_KEY) ? data.getUUID(PLAYER_KEY) : null;
    }

    /** Bind on deliberate player command with the book physically in hand. */
    public static boolean bind(ServerPlayer player) {
        ItemStack held = player.getMainHandItem();
        if (!GrimoireLocator.isMaster(held)) {
            say(player, "Hold your Master Grimoire in your main hand to bind it.", false);
            return false;
        }
        UUID priorOwner = boundOwner(held);
        if (priorOwner != null && !priorOwner.equals(player.getUUID())) {
            say(player, "This Grimoire is already soulbound to another scholar.", false);
            return false;
        }
        UUID bookId = GrimoireData.bookId(held);
        UUID previouslyBound = ownerBook(player);
        if (previouslyBound != null && !previouslyBound.equals(bookId)) {
            say(player, "You already have another bound Grimoire. This ritual cannot overwrite its identity.", false);
            return false;
        }
        if (!GrimoireData.hasPersistentBookId(held))
            GrimoireData.persistBookId(held, UUID.randomUUID());
        bookId = GrimoireData.bookId(held);
        CompoundTag bookData = GrimoireData.root(held);
        bookData.putUUID(BOOK_OWNER, player.getUUID());
        CompoundTag retained = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        retained.putUUID(PLAYER_KEY, bookId);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, retained);
        GrimoireData.touch(held);
        say(player, "Master Grimoire soulbound. Your book now remembers its owner.", true);
        return true;
    }

    public static boolean isOwnersBook(ServerPlayer owner, ItemStack stack) {
        UUID id = ownerBook(owner);
        return id != null && GrimoireLocator.isMaster(stack)
            && GrimoireData.hasPersistentBookId(stack)
            && id.equals(GrimoireData.bookId(stack))
            && owner.getUUID().equals(boundOwner(stack));
    }

    /** No copy, fake replacement or destructive change to offline/chest inventories.
     * A stolen book can be recalled only while physically loaded and accessible.
     */
    public static boolean recall(ServerPlayer owner) {
        if (ownerBook(owner) == null) {
            say(owner, "First bind your own book using /arcane_horizons grimoire bind.", false);
            return false;
        }
        var server = owner.getServer();
        if (server == null) return false;
        for (ServerPlayer carrier : server.getPlayerList().getPlayers()) {
            var inventory = carrier.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack found = inventory.getItem(i);
                if (!isOwnersBook(owner, found)) continue;
                if (carrier.getUUID().equals(owner.getUUID())) {
                    say(owner, "Your bound Master Grimoire is already with you.", true);
                    return true;
                }
                if (owner.getInventory().getFreeSlot() < 0) {
                    say(owner, "Clear an inventory slot before recalling your book.", false);
                    return false;
                }
                // Move the SAME stack instance. No cloning or NBT reconstruction.
                inventory.setItem(i, ItemStack.EMPTY);
                boolean delivered = owner.getInventory().add(found);
                if (!delivered) {
                    inventory.setItem(i, found);
                    say(owner, "Transfer failed. Your Grimoire has not been destroyed.", false);
                    return false;
                }
                inventory.setChanged();
                owner.getInventory().setChanged();
                carrier.containerMenu.broadcastChanges();
                owner.containerMenu.broadcastChanges();
                say(owner, "Your Master Grimoire has returned from " + carrier.getGameProfile().getName() + ".", true);
                say(carrier, "A soulbound Master Grimoire returned to its original owner.", false);
                return true;
            }
        }
        // Recover a physically loaded dropped book in any dimension. This
        // deliberately never loads chunks or scans unknown container storage.
        // Only after inventory capacity is confirmed do we relocate its exact stack.
        for (net.minecraft.server.level.ServerLevel level : server.getAllLevels()) {
            for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
                if (!(entity instanceof net.minecraft.world.entity.item.ItemEntity drop)
                        || !drop.isAlive() || !isOwnersBook(owner, drop.getItem())) continue;
                if (owner.getInventory().getFreeSlot() < 0) {
                    say(owner, "Clear an inventory slot before recalling your book.", false);
                    return false;
                }
                ItemStack actual = drop.getItem();
                if (!owner.getInventory().add(actual.copy())) {
                    say(owner, "No room for your dropped Grimoire; the original remains where it was.", false);
                    return false;
                }
                drop.discard(); // Transfer succeeded; retire the original entity.
                owner.getInventory().setChanged();
                say(owner, "Your dropped Master Grimoire returned safely.", true);
                return true;
            }
        }
        say(owner, "No matching book is loaded in an online player's inventory or as a dropped item. No replacement was fabricated; recovery from offline players, Curios and containers remains unimplemented.", false);
        return false;
    }

    private static void say(ServerPlayer player, String text, boolean positive) {
        player.sendSystemMessage(Component.literal(text).withStyle(
            positive ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.YELLOW));
    }
}
