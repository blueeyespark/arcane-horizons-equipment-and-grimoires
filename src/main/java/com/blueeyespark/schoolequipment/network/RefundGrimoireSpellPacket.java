package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.grimoire.GrimoireCatalog;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

public record RefundGrimoireSpellPacket(UUID bookId, ResourceLocation school, ResourceLocation spell, int expectedLevel) {
   public static void encode(RefundGrimoireSpellPacket p, FriendlyByteBuf b) { b.writeUUID(p.bookId); b.writeResourceLocation(p.school); b.writeResourceLocation(p.spell); b.writeVarInt(p.expectedLevel); }
   public static RefundGrimoireSpellPacket decode(FriendlyByteBuf b) { return new RefundGrimoireSpellPacket(b.readUUID(), b.readResourceLocation(), b.readResourceLocation(), b.readVarInt()); }
   public static void handle(RefundGrimoireSpellPacket p, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         if (context.getSender() == null) return;
         GrimoireLocator.findMaster(context.getSender(), p.bookId).ifPresent(master -> {
            if (!GrimoireData.schools(master).contains(p.school)
               || !GrimoireCatalog.valid(SpellRegistry.getSpell(p.spell), p.school)) {
               GrimoireSync.send(context.getSender(), master, false); return;
            }
            int current = GrimoireData.spellLevel(master, p.school, p.spell);
            if (current != p.expectedLevel || GrimoireData.refundableSpent(master, p.school, p.spell) <= 0) {
               GrimoireSync.send(context.getSender(), master, false); return;
            }
            int refund = GrimoireData.refundPurchases(master, p.school, p.spell, ArcaneHorizonsConfig.RESPEC_REFUND_PERCENT.get());
            if (refund < 0) {
               GrimoireSync.send(context.getSender(), master, false);
               context.getSender().displayClientMessage(Component.literal("Refund cannot fit in your Insight balance. Purchases were kept.")
                  .withStyle(ChatFormatting.RED), true);
               return;
            }
            if (GrimoireData.spellLevel(master, p.school, p.spell) <= 0)
               GrimoireData.removeFromActiveLoadout(master, p.school, p.spell, GrimoireData.DEFAULT_ACTIVE_LOADOUT_LIMIT);
            if (p.school.equals(GrimoireData.activeSchool(master))) GrimoireCastingAdapter.materialize(master);
            GrimoireData.touch(master); GrimoireSync.send(context.getSender(), master, false);
            context.getSender().displayClientMessage(Component.literal("Respecced spell purchases: +" + refund + " Insight.").withStyle(ChatFormatting.LIGHT_PURPLE), true);
         });
      });
      context.setPacketHandled(true);
   }
}
