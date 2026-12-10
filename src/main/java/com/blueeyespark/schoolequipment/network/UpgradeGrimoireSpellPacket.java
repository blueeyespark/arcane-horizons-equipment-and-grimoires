package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.bridge.iron.NativeSpellLearning;
import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.grimoire.InsightEconomy;
import com.blueeyespark.schoolequipment.grimoire.GrimoireUpgradeMaterials;
import com.blueeyespark.schoolequipment.grimoire.GrimoireCatalog;
import com.blueeyespark.schoolequipment.grimoire.GrimoireCompletion;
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

/** Server-authoritative purchase of one spell level. */
public record UpgradeGrimoireSpellPacket(UUID bookId, ResourceLocation school, ResourceLocation spell, int expectedLevel) {
   public static void encode(UpgradeGrimoireSpellPacket p, FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeResourceLocation(p.school);
      b.writeResourceLocation(p.spell);
      b.writeVarInt(p.expectedLevel);
   }

   public static UpgradeGrimoireSpellPacket decode(FriendlyByteBuf b) {
      return new UpgradeGrimoireSpellPacket(b.readUUID(), b.readResourceLocation(), b.readResourceLocation(), b.readVarInt());
   }

   public static void handle(UpgradeGrimoireSpellPacket p, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         if (context.getSender() == null) return;
         GrimoireLocator.findMaster(context.getSender(), p.bookId).ifPresent(master -> {
            GrimoireData.persistBookId(master, p.bookId);
            AbstractSpell value = SpellRegistry.getSpell(p.spell);
            if (!GrimoireData.schools(master).contains(p.school) || !GrimoireCatalog.valid(value, p.school)) {
               GrimoireSync.send(context.getSender(), master, false); return;
            }
            int current = GrimoireData.spellLevel(master, p.school, p.spell);
            if (current < 1 || current >= value.getMaxLevel()) { GrimoireSync.send(context.getSender(), master, false); return; }
            if (current != p.expectedLevel) {
               context.getSender().displayClientMessage(Component.literal("That spell changed before the upgrade completed. Reopen the Grimoire and try again.").withStyle(ChatFormatting.RED), true);
               GrimoireSync.send(context.getSender(), master, false);
               return;
            }
            if (NativeSpellLearning.requiresLearning(value) && !value.isLearned(context.getSender())) {
               context.getSender().displayClientMessage(Component.literal("Complete this spell's native research before upgrading it.").withStyle(ChatFormatting.RED), true);
               GrimoireSync.send(context.getSender(), master, false);
               return;
            }
            int required = InsightEconomy.requiredUpgradeMastery(value, current);
            int actual = GrimoireData.masteryRank(GrimoireData.schoolCasts(master, p.school));
            if (actual < required) {
               context.getSender().displayClientMessage(Component.literal("Requires school mastery " + required + " for the next level.").withStyle(ChatFormatting.RED), true);
               GrimoireSync.send(context.getSender(), master, false);
               return;
            }
            int spellRank = GrimoireData.masteryRank(GrimoireData.castCount(master, p.school, p.spell));
            int cost = InsightEconomy.masteryUpgradeCost(value, current, spellRank);
            var targetRarity = value.getRarity(current + 1);
            int inkRequired = GrimoireUpgradeMaterials.required(targetRarity);
            if (!GrimoireUpgradeMaterials.has(context.getSender(), targetRarity)) {
               context.getSender().displayClientMessage(Component.literal("Requires " + inkRequired + " " + GrimoireUpgradeMaterials.label(targetRarity) + ".").withStyle(ChatFormatting.RED), true);
               GrimoireSync.send(context.getSender(), master, false);
               return;
            }
            if (!GrimoireData.spendInsight(master, cost, "Upgraded " + p.spell.getPath() + " to " + (current + 1))) {
               context.getSender().displayClientMessage(Component.literal("Not enough Arcane Insight.").withStyle(ChatFormatting.RED), true);
               GrimoireSync.send(context.getSender(), master, false);
               return;
            }
            if (!GrimoireUpgradeMaterials.consume(context.getSender(), targetRarity)) {
               GrimoireData.addInsight(master, cost, "Upgrade material rollback");
               context.getSender().displayClientMessage(Component.literal("The required ink changed before the upgrade completed.").withStyle(ChatFormatting.RED), true);
               GrimoireSync.send(context.getSender(), master, false);
               return;
            }
            int next = GrimoireData.upgradeSpell(master, p.school, p.spell, current + 1);
            GrimoireData.recordPurchase(master, p.school, p.spell, current, next, cost);
            SpellCodexCompatibility.synchronizeUnlock(context.getSender(), p.school, p.spell, next);
            GrimoireCompletion.celebrateIfComplete(context.getSender(), master, p.school);
            if (p.school.equals(GrimoireData.activeSchool(master))) GrimoireCastingAdapter.materialize(master);
            GrimoireData.touch(master);
            GrimoireSync.send(context.getSender(), master, false);
            String material = inkRequired > 0 ? " and " + inkRequired + " " + GrimoireUpgradeMaterials.label(targetRarity) : "";
            context.getSender().displayClientMessage(Component.literal("Upgraded " + value.getDisplayName(context.getSender()).getString() + " to level " + next + " for " + cost + " Insight" + material + ".").withStyle(ChatFormatting.LIGHT_PURPLE), true);
         });
      });
      context.setPacketHandled(true);
   }
}
