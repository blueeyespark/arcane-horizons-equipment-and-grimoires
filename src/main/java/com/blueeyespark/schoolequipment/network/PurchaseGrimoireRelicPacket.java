package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.grimoire.GrimoireShopTransactions;
import com.blueeyespark.schoolequipment.research.ResearchLedger;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

/** One exact server-quoted relic order. Stale or repeated checkout tokens cannot buy again. */
public record PurchaseGrimoireRelicPacket(UUID bookId, ResourceLocation itemId, UUID checkoutToken, int expectedPrice) {
   public static void encode(PurchaseGrimoireRelicPacket p, FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeResourceLocation(p.itemId); b.writeUUID(p.checkoutToken); b.writeVarInt(p.expectedPrice);
   }
   public static PurchaseGrimoireRelicPacket decode(FriendlyByteBuf b) {
      return new PurchaseGrimoireRelicPacket(b.readUUID(), b.readResourceLocation(), b.readUUID(), b.readVarInt());
   }
   public static void handle(PurchaseGrimoireRelicPacket p, Supplier<NetworkEvent.Context> supplier) {
      var c = supplier.get();
      c.enqueueWork(() -> {
         var player = c.getSender(); if (player == null) return;
         GrimoireLocator.findMaster(player, p.bookId).ifPresent(book -> {
            GrimoireData.persistBookId(book, p.bookId);
            var result = GrimoireShopTransactions.buyRelic(player, book, p.itemId, p.checkoutToken, p.expectedPrice);
            if (result.success()) ResearchLedger.record(player, ResearchLedger.Domain.ACQUISITION, "provider_exchange_order", p.itemId,
               -result.price(), "Confirmed server quote; " + result.delivered() + " delivered items");
            ShopCatalogSnapshotPacket.send(player, book); GrimoireSync.send(player, book, false);
            player.displayClientMessage(Component.literal(result.message()).withStyle(
               result.success() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.RED), true);
         });
      });
      c.setPacketHandled(true);
   }
}
