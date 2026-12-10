package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.research.FieldResearchSavedData;
import com.blueeyespark.schoolequipment.research.FieldResearchDefinitions;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

/** Requests the bounded, read-only field ledger for one exact Master Grimoire. */
public record RequestFieldResearchSnapshotPacket(UUID bookId) {
   private static final int MAX_SITES = 128;

   public static void encode(RequestFieldResearchSnapshotPacket packet, FriendlyByteBuf buffer) {
      buffer.writeUUID(packet.bookId);
   }

   public static RequestFieldResearchSnapshotPacket decode(FriendlyByteBuf buffer) {
      return new RequestFieldResearchSnapshotPacket(buffer.readUUID());
   }

   public static void handle(RequestFieldResearchSnapshotPacket packet,
                             Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         var player = context.getSender();
         if (player == null) return;
         // Possession of the precise persistent book id is the authorization boundary.
         GrimoireLocator.findMaster(player, packet.bookId).ifPresent(master -> {
            var data=FieldResearchSavedData.get(player.serverLevel());
            List<FieldResearchSnapshotPacket.Site> sites = data
               .sites().stream()
               .sorted(com.blueeyespark.schoolequipment.research.FieldSiteOrdering.comparator(player.level().dimension().location(),player.blockPosition()))
               .limit(MAX_SITES)
               .map(site -> FieldResearchSnapshotPacket.Site.from(site,
                  FieldResearchDefinitions.INSTANCE.resolve(site.definitionId(), site.objective()),
                  site.contributions().getOrDefault(player.getUUID(), 0)))
               .toList();
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
               new FieldResearchSnapshotPacket(packet.bookId, player.serverLevel().getGameTime(), sites,data.readOnly()));
         });
      });
      context.setPacketHandled(true);
   }
}
