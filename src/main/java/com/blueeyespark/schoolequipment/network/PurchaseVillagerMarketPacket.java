package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.grimoire.VillagerInsightMarket;
import com.blueeyespark.schoolequipment.research.ResearchLedger;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

public record PurchaseVillagerMarketPacket(UUID bookId, ResourceLocation profession, int level, int slot,
                                           UUID token, VillagerInsightMarket.Payment payment,int quotedInsight) {
   public PurchaseVillagerMarketPacket(UUID bookId,ResourceLocation profession,int level,int slot,UUID token,VillagerInsightMarket.Payment payment){
      this(bookId,profession,level,slot,token,payment,0);
   }
   public PurchaseVillagerMarketPacket {
      java.util.Objects.requireNonNull(bookId);java.util.Objects.requireNonNull(profession);java.util.Objects.requireNonNull(token);java.util.Objects.requireNonNull(payment);
      if(quotedInsight<0||quotedInsight>1000000)throw new IllegalArgumentException("Invalid displayed market quote");
   }
   public static void encode(PurchaseVillagerMarketPacket p, FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeResourceLocation(p.profession); b.writeVarInt(p.level);
      b.writeVarInt(p.slot); b.writeUUID(p.token); b.writeEnum(p.payment);b.writeVarInt(p.quotedInsight);
   }
   public static PurchaseVillagerMarketPacket decode(FriendlyByteBuf b) {
      return new PurchaseVillagerMarketPacket(b.readUUID(), b.readResourceLocation(), b.readVarInt(),
         b.readVarInt(), b.readUUID(), b.readEnum(VillagerInsightMarket.Payment.class),b.readVarInt());
   }
   public static void handle(PurchaseVillagerMarketPacket p, Supplier<NetworkEvent.Context> supplier) {
      var context = supplier.get();
      context.enqueueWork(() -> {
         var player = context.getSender();
         if (player == null || !VillagerInsightMarket.professions().contains(p.profession)) return;
         GrimoireLocator.findMaster(player, p.bookId).ifPresent(book -> {
            GrimoireData.persistBookId(book, p.bookId);
            int before = GrimoireData.insight(book);
            var result = VillagerInsightMarket.purchase(book, p.profession, p.level, p.slot, p.token, p.payment, player,p.quotedInsight);
            if (result.success()) ResearchLedger.record(player, ResearchLedger.Domain.ACQUISITION,
               "villager_market_order", p.profession, GrimoireData.insight(book) - before,
               "Book-only tier " + p.level + " row " + p.slot + " payment " + p.payment + "; " + result.message());
            VillagerMarketSnapshotPacket.send(player, p.bookId, book, p.profession);
            GrimoireSync.send(player, book, false);
            player.displayClientMessage(Component.literal(result.message()).withStyle(
               result.success() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.RED), true);
         });
      });
      context.setPacketHandled(true);
   }
}
