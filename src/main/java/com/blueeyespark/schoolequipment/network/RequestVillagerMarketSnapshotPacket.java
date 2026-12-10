package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.VillagerInsightMarket;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

public record RequestVillagerMarketSnapshotPacket(UUID bookId, ResourceLocation profession,UUID requestId) {
   public RequestVillagerMarketSnapshotPacket(UUID bookId,ResourceLocation profession){this(bookId,profession,new UUID(0,0));}
   public static void encode(RequestVillagerMarketSnapshotPacket packet, FriendlyByteBuf b) {
      b.writeUUID(packet.bookId); b.writeResourceLocation(packet.profession);b.writeUUID(packet.requestId);
   }
   public static RequestVillagerMarketSnapshotPacket decode(FriendlyByteBuf b) {
      return new RequestVillagerMarketSnapshotPacket(b.readUUID(), b.readResourceLocation(),b.readUUID());
   }
   public static void handle(RequestVillagerMarketSnapshotPacket packet, Supplier<NetworkEvent.Context> supplier) {
      var context = supplier.get();
      context.enqueueWork(() -> {
         var player = context.getSender();
         if (player == null || !VillagerInsightMarket.professions().contains(packet.profession)) return;
         GrimoireLocator.findMaster(player, packet.bookId).ifPresent(book -> {
            GrimoireData.persistBookId(book, packet.bookId);
            VillagerMarketSnapshotPacket.send(player, packet.bookId, book, packet.profession,packet.requestId);
         });
      });
      context.setPacketHandled(true);
   }
}
