package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.grimoire.RelicBuybackService;
import com.blueeyespark.schoolequipment.research.ResearchLedger;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

/** Exact inventory-slot, server-authoritative item buyback. */
public record SellGrimoireRelicPacket(UUID bookId, int inventorySlot, ResourceLocation expectedItem, String expectedFingerprint, int expectedPrice) {
   public static void encode(SellGrimoireRelicPacket packet, FriendlyByteBuf buffer) {
      buffer.writeUUID(packet.bookId); buffer.writeVarInt(packet.inventorySlot); buffer.writeResourceLocation(packet.expectedItem);
      buffer.writeUtf(packet.expectedFingerprint, 64); buffer.writeVarInt(packet.expectedPrice);
   }
   public static SellGrimoireRelicPacket decode(FriendlyByteBuf buffer) {
      return new SellGrimoireRelicPacket(buffer.readUUID(), buffer.readVarInt(), buffer.readResourceLocation(), buffer.readUtf(64), buffer.readVarInt());
   }
   public static void handle(SellGrimoireRelicPacket packet, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         var player = context.getSender(); if (player == null) return;
         GrimoireLocator.findMaster(player, packet.bookId).ifPresent(master -> {
            GrimoireData.persistBookId(master, packet.bookId);
            var sale = RelicBuybackService.sell(player, master, packet.inventorySlot, packet.expectedItem,
               packet.expectedFingerprint, packet.expectedPrice);
            if (sale.success()) ResearchLedger.record(player, ResearchLedger.Domain.ACQUISITION,
               sale.ordered() ? "exchange_return" : "provider_salvage", sale.item(), sale.value(),
               "Server validated exact item, price, and complete payout");
            GrimoireSync.send(player, master, false);
            String message = sale.success() ? "Sold " + sale.name() + " for +" + sale.value() + " Insight."
               : switch (sale.status()) {
                  case INSIGHT_FULL -> "Not enough room for the full Insight payout. Your item was kept.";
                  case PROTECTED_SLOT -> "Move equipped armor into your inventory before selling it.";
                  case PRICE_CHANGED -> "The buyback quote changed. Review the current price; your item was kept.";
                  case ITEM_CHANGED -> "That exact stack changed before the sale. Review it and try again.";
                  default -> "The Grimoire cannot buy that item. Nothing was consumed.";
               };
            player.displayClientMessage(Component.literal(message).withStyle(
               sale.success() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.RED), true);
         });
      });
      context.setPacketHandled(true);
   }
}
