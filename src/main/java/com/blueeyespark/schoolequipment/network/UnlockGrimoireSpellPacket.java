package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.bridge.iron.NativeSpellLearning;
import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.grimoire.InsightEconomy;
import com.blueeyespark.schoolequipment.grimoire.GrimoireCatalog;
import com.blueeyespark.schoolequipment.grimoire.GrimoireCompletion;
import com.blueeyespark.schoolequipment.grimoire.GrimoireShopTransactions;
import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import com.blueeyespark.schoolequipment.compat.SpellCodexCompatibility;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import java.util.function.Supplier;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

public record UnlockGrimoireSpellPacket(UUID bookId, ResourceLocation school, ResourceLocation spell, UUID checkoutToken, int expectedPrice) {
   public static void encode(UnlockGrimoireSpellPacket p, FriendlyByteBuf b) { b.writeUUID(p.bookId); b.writeResourceLocation(p.school); b.writeResourceLocation(p.spell); b.writeUUID(p.checkoutToken); b.writeVarInt(p.expectedPrice); }
   public static UnlockGrimoireSpellPacket decode(FriendlyByteBuf b) { return new UnlockGrimoireSpellPacket(b.readUUID(), b.readResourceLocation(), b.readResourceLocation(), b.readUUID(), b.readVarInt()); }
   public static void handle(UnlockGrimoireSpellPacket p, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         if (context.getSender() == null) return;
         GrimoireLocator.findMaster(context.getSender(), p.bookId).ifPresent(master -> {
            GrimoireData.persistBookId(master, p.bookId);
            AbstractSpell value = SpellRegistry.getSpell(p.spell);
            if (!GrimoireData.schools(master).contains(p.school) || !GrimoireCatalog.valid(value, p.school)) {
               context.getSender().displayClientMessage(Component.literal("That inscription is no longer valid for this school.").withStyle(ChatFormatting.RED), true);
               refreshShop(context.getSender(), master);
               return;
            }
            boolean revealed = GrimoireData.isDiscovered(master, p.school, p.spell);
            if ((!revealed && !GrimoireCatalog.listed(value, p.school, false)) || GrimoireData.spellLevel(master, p.school, p.spell) > 0) {
               refreshShop(context.getSender(), master); return;
            }
            if (NativeSpellLearning.requiresLearning(value) && !value.isLearned(context.getSender())) {
               context.getSender().displayClientMessage(Component.literal("Complete this spell's native research before inscribing it.").withStyle(ChatFormatting.RED), true);
               refreshShop(context.getSender(), master);
               return;
            }
            int cost = InsightEconomy.unlockCost(value);
            String rejection = GrimoireShopTransactions.rejection(master, p.checkoutToken, p.expectedPrice, cost);
            if (!rejection.isEmpty()) {
               context.getSender().displayClientMessage(Component.literal(rejection).withStyle(ChatFormatting.RED), true);
               refreshShop(context.getSender(), master); return;
            }
            if (!GrimoireData.spendInsight(master, cost, "Inscribed " + p.spell.getPath())) {
               context.getSender().displayClientMessage(Component.literal("Not enough Arcane Insight.").withStyle(ChatFormatting.RED), true);
               refreshShop(context.getSender(), master);
               return;
            }
            int level = Math.max(1, value.getMinLevel());
            GrimoireShopTransactions.rotateToken(master);
            GrimoireData.learnSpell(master, p.school, p.spell, level);
            GrimoireData.recordPurchase(master, p.school, p.spell, 0, level, cost);
            SpellCodexCompatibility.synchronizeUnlock(context.getSender(), p.school, p.spell, level);
            GrimoireCompletion.celebrateIfComplete(context.getSender(), master, p.school);
            if (p.school.equals(GrimoireData.activeSchool(master))) GrimoireCastingAdapter.materialize(master);
            GrimoireData.touch(master);
            refreshShop(context.getSender(), master);
            context.getSender().displayClientMessage(Component.literal("Inscribed " + value.getDisplayName(context.getSender()).getString() + " for " + cost + " Insight.").withStyle(ChatFormatting.LIGHT_PURPLE), true);
         });
      });
      context.setPacketHandled(true);
   }
   private static void refreshShop(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.item.ItemStack book) {
      ShopCatalogSnapshotPacket.send(player, book); GrimoireSync.send(player, book, false);
   }
}
