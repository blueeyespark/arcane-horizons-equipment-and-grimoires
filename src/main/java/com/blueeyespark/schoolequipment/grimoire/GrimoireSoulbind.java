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
    private static final String PENDING = "ArcaneHorizonsPendingSoulcall";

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

    private static boolean pending(ServerPlayer owner) {
        return owner.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(PENDING);
    }

    private static void setPending(ServerPlayer owner, boolean value) {
        CompoundTag data = owner.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        data.putBoolean(PENDING, value);
        owner.getPersistentData().put(Player.PERSISTED_NBT_TAG, data);
    }

    /** Retain only this mod's soulbinding claim and pending recall across
     * Minecraft death respawns. Avoid overwriting Forge/other mod persistent
     * data; the actual physical book remains in its existing inventory/entity.
     */
    public static void playerCloned(net.minecraftforge.event.entity.player.PlayerEvent.Clone event) {
        CompoundTag original = event.getOriginal().getPersistentData()
            .getCompound(Player.PERSISTED_NBT_TAG);
        if (!original.hasUUID(PLAYER_KEY)) return;
        CompoundTag retained = event.getEntity().getPersistentData()
            .getCompound(Player.PERSISTED_NBT_TAG);
        if (!retained.hasUUID(PLAYER_KEY))
            retained.putUUID(PLAYER_KEY, original.getUUID(PLAYER_KEY));
        if (original.getBoolean(PENDING)) retained.putBoolean(PENDING, true);
        event.getEntity().getPersistentData().put(Player.PERSISTED_NBT_TAG, retained);
    }

    /** Recheck when a stolen book re-enters a loaded player inventory after login,
     * without editing an offline player's file or making a replacement copy.
     */
    public static void playerTick(net.minecraftforge.event.TickEvent.PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END
                || !(event.player instanceof ServerPlayer carrier)
                || carrier.tickCount % 40 != 0 || carrier.getServer() == null) return;
        var inv = carrier.getInventory();
        for (int slot = 0; slot < inv.getContainerSize(); slot++) {
            ItemStack found = inv.getItem(slot);
            UUID identity = boundOwner(found);
            if (identity == null || identity.equals(carrier.getUUID())) continue;
            ServerPlayer owner = carrier.getServer().getPlayerList().getPlayer(identity);
            if (owner == null || !pending(owner) || !isOwnersBook(owner, found)) continue;
            if (transfer(owner, carrier, slot, false)) return;
        }
        // A thief may equip a stolen book; use Curios' public native slot
        // handler and its canUnequip gate, never its private internals.
        var server = carrier.getServer();
        for (ServerPlayer owner : server.getPlayerList().getPlayers()) {
            if (!owner.getUUID().equals(carrier.getUUID()) && pending(owner)) {
                if (transferCurio(owner, carrier, false)) return;
                if (transferEnderChest(owner, carrier, false)) return;
            }
        }
    }

    /** Never access an unbound book or an unverified UUID owner claim. */
    private static boolean transfer(ServerPlayer owner, ServerPlayer carrier,
                                    int slot, boolean announceFailures) {
        var inv = carrier.getInventory();
        ItemStack book = inv.getItem(slot);
        if (!isOwnersBook(owner, book) || carrier.getUUID().equals(owner.getUUID())) return false;
        if (owner.getInventory().getFreeSlot() < 0) {
            if (announceFailures) say(owner, "Clear an inventory slot before recalling your book.", false);
            return false;
        }
        ItemStack moved = book.copy(); // full item NBT, same BookId and spell pages
        inv.setItem(slot, ItemStack.EMPTY);
        if (!inv.getItem(slot).isEmpty()) {
            if (announceFailures) say(owner, "Carrier inventory refused to release the book.", false);
            return false;
        }
        if (!owner.getInventory().add(moved)) {
            inv.setItem(slot, book); // rollback: never destroy the original
            if (announceFailures) say(owner, "Soulcall could not deliver the book; it remains with the carrier.", false);
            return false;
        }
        inv.setChanged();
        owner.getInventory().setChanged();
        carrier.containerMenu.broadcastChanges();
        owner.containerMenu.broadcastChanges();
        setPending(owner, false);
        recallFlourish(owner);
        say(owner, "Your Master Grimoire returned from " + carrier.getGameProfile().getName() + ".", true);
        say(carrier, "A soulbound Master Grimoire returned to its original owner.", false);
        return true;
    }

    /** Vanilla Ender Chest item container, when the carrier is actually
     * online. We never edit offline saves or force-load any world storage.
     */
    private static boolean transferEnderChest(ServerPlayer owner, ServerPlayer carrier,
                                              boolean reportFailure) {
        var chest = carrier.getEnderChestInventory();
        for (int slot = 0; slot < chest.getContainerSize(); slot++) {
            ItemStack book = chest.getItem(slot);
            if (!isOwnersBook(owner, book)) continue;
            if (carrier.getUUID().equals(owner.getUUID())) {
                setPending(owner, false);
                if (reportFailure) say(owner, "Your Grimoire is safe in your Ender Chest.", true);
                return true;
            }
            if (owner.getInventory().getFreeSlot() < 0) {
                if (reportFailure) say(owner, "Clear a free inventory slot before using Soulcall.", false);
                return false;
            }
            ItemStack moved = book.copy();
            chest.setItem(slot, ItemStack.EMPTY);
            if (!chest.getItem(slot).isEmpty()) {
                if (reportFailure) say(owner, "The Ender Chest did not release the original book.", false);
                return false;
            }
            if (!owner.getInventory().add(moved)) {
                chest.setItem(slot, book);
                if (reportFailure) say(owner, "Soulcall failed; original Ender Chest contents restored.", false);
                return false;
            }
            chest.setChanged();
            owner.getInventory().setChanged();
            setPending(owner, false);
            recallFlourish(owner);
            say(owner, "Your Master Grimoire returned from the carrier's Ender Chest.", true);
            say(carrier, "A soulbound Master Grimoire returned to its original owner.", false);
            return true;
        }
        return false;
    }

    /** Official Curios slot-handler transfer. Rejects locked slots and respects
     * the source Curio's canUnequip rule; never edits Curios or other mods.
     * One already-existing stack moves, or the source is restored on failure.
     */
    private static boolean transferCurio(ServerPlayer owner, ServerPlayer carrier,
                                         boolean reportFailure) {
        var api = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(carrier).resolve();
        if (api.isEmpty()) return false;
        for (var entry : api.get().getCurios().entrySet()) {
            String slotName = entry.getKey();
            var stacks = entry.getValue().getStacks();
            int slots = Math.min(256, stacks.getSlots());
            for (int slot = 0; slot < slots; slot++) {
                ItemStack candidate = stacks.getStackInSlot(slot);
                if (!isOwnersBook(owner, candidate)) continue;
                if (carrier.getUUID().equals(owner.getUUID())) {
                    setPending(owner, false);
                    if (reportFailure) say(owner, "Your bound Grimoire is already equipped.", true);
                    return true;
                }
                var slotContext = new top.theillusivec4.curios.api.SlotContext(
                    slotName, carrier, slot, false, true);
                boolean canUnequip = top.theillusivec4.curios.api.CuriosApi.getCurio(candidate)
                    .resolve().map(curio -> curio.canUnequip(slotContext)).orElse(false);
                if (!canUnequip) {
                    if (reportFailure) say(owner,
                        "Your book was located in an equipped slot whose native unequip rules currently block removal.", false);
                    return false;
                }
                if (owner.getInventory().getFreeSlot() < 0) {
                    if (reportFailure) say(owner, "Clear an inventory slot before recalling your book.", false);
                    return false;
                }
                ItemStack physicalBook = candidate.copy();
                // Clear first, and restore on unsuccessful delivery. Do not
                // copy the book into a second persistent location.
                stacks.setStackInSlot(slot, ItemStack.EMPTY);
                // A third-party Curios handler may refuse replacement. Do not
                // deliver a duplicate unless the source slot really emptied.
                if (!stacks.getStackInSlot(slot).isEmpty()) {
                    if (reportFailure) say(owner, "This Curios slot did not release the book; no copy was created.", false);
                    return false;
                }
                if (!owner.getInventory().add(physicalBook)) {
                    stacks.setStackInSlot(slot, candidate);
                    if (reportFailure) say(owner, "Soulcall transfer failed; equipped book was restored.", false);
                    return false;
                }
                owner.getInventory().setChanged();
                carrier.containerMenu.broadcastChanges();
                owner.containerMenu.broadcastChanges();
                setPending(owner, false);
                recallFlourish(owner);
                say(owner, "Your Master Grimoire returned from an equipped Curios slot.", true);
                say(carrier, "A soulbound Master Grimoire returned to its original owner.", false);
                return true;
            }
        }
        return false;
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
        retained.putBoolean(PENDING, false);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, retained);
        GrimoireData.touch(held);
        say(player, "Master Grimoire soulbound. Your book now remembers its owner.", true);
        return true;
    }

    /** A legitimate owner can deliberately release an existing book for
     * gifting/trading. This never edits other players or external inventory
     * providers, and never grants any new book or bypasses its progression.
     */
    public static boolean release(ServerPlayer owner) {
        ItemStack held = owner.getMainHandItem();
        if (!isOwnersBook(owner, held)) {
            say(owner, "Hold your own previously soulbound Master Grimoire to release it.", false);
            return false;
        }
        CompoundTag root = GrimoireData.root(held);
        root.remove(BOOK_OWNER);
        CompoundTag retained = owner.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        retained.remove(PLAYER_KEY);
        retained.remove(PENDING);
        owner.getPersistentData().put(Player.PERSISTED_NBT_TAG, retained);
        GrimoireData.touch(held);
        say(owner, "Soulbinding released. All spells, pages and research remain in the same Grimoire.", true);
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
                    setPending(owner, false);
                    say(owner, "Your bound Master Grimoire is already with you.", true);
                    return true;
                }
                if (transfer(owner, carrier, i, true)) return true;
                return false;
            }
        }
        for (ServerPlayer carrier : server.getPlayerList().getPlayers()) {
            if (transferCurio(owner, carrier, true)) return true;
            if (transferEnderChest(owner, carrier, true)) return true;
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
                setPending(owner, false);
                recallFlourish(owner);
                say(owner, "Your dropped Master Grimoire returned safely.", true);
                return true;
            }
        }
        setPending(owner, true);
        say(owner, "Soulcall recorded. Your exact book will return when it enters a loaded online player's inventory while you are online. No duplicate was made; unopened containers and dropped items in unloaded chunks still need integration.", false);
        return false;
    }

    /** Magic return flourish uses only native particles/sounds; the physical
     * Master Grimoire is already transferred by the server transaction.
     */
    private static void recallFlourish(ServerPlayer owner) {
        var level = owner.serverLevel();
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.ENCHANT,
            owner.getX(), owner.getY() + 1.1D, owner.getZ(), 32,
            0.45D, 0.5D, 0.45D, 0.07D);
        level.playSound(null, owner.blockPosition(),
            net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE,
            net.minecraft.sounds.SoundSource.PLAYERS, 0.6F, 1.4F);
    }

    private static void say(ServerPlayer player, String text, boolean positive) {
        player.sendSystemMessage(Component.literal(text).withStyle(
            positive ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.YELLOW));
    }
}
