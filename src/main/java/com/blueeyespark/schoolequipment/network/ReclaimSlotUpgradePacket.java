package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.item.SlotUpgradeReclamation;
import com.blueeyespark.schoolequipment.research.ResearchLedger;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

/** Server-authoritative reversal of one owned permanent slot upgrade. */
public record ReclaimSlotUpgradePacket(UUID bookId, String slot, UUID upgradeId, boolean sellForInsight, int expectedPrice) {
   public static void encode(ReclaimSlotUpgradePacket packet, FriendlyByteBuf buffer) {
      buffer.writeUUID(packet.bookId); buffer.writeUtf(packet.slot, 192); buffer.writeUUID(packet.upgradeId);
      buffer.writeBoolean(packet.sellForInsight); buffer.writeVarInt(packet.expectedPrice);
   }
   public static ReclaimSlotUpgradePacket decode(FriendlyByteBuf buffer) {
      return new ReclaimSlotUpgradePacket(buffer.readUUID(), buffer.readUtf(192), buffer.readUUID(), buffer.readBoolean(), buffer.readVarInt());
   }
   public static void handle(ReclaimSlotUpgradePacket packet, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         var player = context.getSender();
         if (player == null || packet.slot == null || packet.slot.isBlank()) return;
         GrimoireLocator.findMaster(player, packet.bookId).ifPresent(master -> {
            SlotUpgradeReclamation.Result result = packet.sellForInsight
               ? SlotUpgradeReclamation.sell(player, master, packet.slot, packet.upgradeId, packet.expectedPrice)
               : SlotUpgradeReclamation.reclaim(player, packet.slot, packet.upgradeId);
            if (result == SlotUpgradeReclamation.Result.SUCCESS) {
               GrimoireData.touch(master);
               ResearchLedger.record(player, ResearchLedger.Domain.ACQUISITION, packet.sellForInsight ? "slot_upgrade_sold" : "slot_upgrade_reclaimed",
                  new ResourceLocation("school_equipment_complements", "accessory_slot_upgrade"), packet.sellForInsight ? packet.expectedPrice : 0,
                  "Removed one owned permanent " + packet.slot + " upgrade; " + (packet.sellForInsight ? "credited Insight, no item returned" : "returned the original physical upgrade"));
               player.displayClientMessage(Component.literal(packet.sellForInsight
                  ? "Sold one " + label(packet.slot) + " slot upgrade for +" + packet.expectedPrice + " Insight."
                  : "Reclaimed one " + label(packet.slot) + " slot. The Slot Upgrade was returned.").withStyle(ChatFormatting.GREEN), true);
            } else {
               String reason = result == SlotUpgradeReclamation.Result.SLOT_OCCUPIED
                  ? "Empty the ending " + label(packet.slot) + " equipment and cosmetic slots first."
                  : "That slot upgrade could not be reclaimed (" + result.name().toLowerCase().replace('_', ' ') + ").";
               player.displayClientMessage(Component.literal(reason).withStyle(ChatFormatting.RED), true);
            }
            // Also refresh failures: a stale quote or newly equipped item should
            // update the list and release the screen's pending-action lock.
            GrimoireSync.send(player, master, false);
            SlotUpgradeSnapshotPacket.send(player, packet.bookId);
         });
      });
      context.setPacketHandled(true);
   }
   private static String label(String value) { return value.replace('_', ' '); }
}
