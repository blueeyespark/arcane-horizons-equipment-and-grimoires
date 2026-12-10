package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.adversary.ArcaneAdversarySavedData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import java.util.Comparator;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

/** Requests only adversaries the player has personally encountered. */
public record RequestArcaneAdversarySnapshotPacket(UUID bookId) {
   public static void encode(RequestArcaneAdversarySnapshotPacket packet, FriendlyByteBuf buffer) { buffer.writeUUID(packet.bookId); }
   public static RequestArcaneAdversarySnapshotPacket decode(FriendlyByteBuf buffer) { return new RequestArcaneAdversarySnapshotPacket(buffer.readUUID()); }

   public static void handle(RequestArcaneAdversarySnapshotPacket packet, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         var player = context.getSender();
         if (player == null) return;
         GrimoireLocator.findMaster(player, packet.bookId).ifPresent(master -> {
            var entries = ArcaneAdversarySavedData.get(player.serverLevel()).records().stream()
               // Participation is the discovery boundary: undiscovered identities, positions and weaknesses never cross the wire.
               .filter(record -> record.participants().contains(player.getUUID()))
               .sorted(Comparator.comparingDouble(record -> record.dimension().equals(player.level().dimension().location())
                  ? record.lastPosition().distSqr(player.blockPosition()) : Double.MAX_VALUE))
               .limit(ArcaneAdversarySnapshotPacket.MAX_ENTRIES)
               .map(record -> new ArcaneAdversarySnapshotPacket.Entry(record.id(), record.name(), providerId(record.provider()),
                  record.school(), record.entityType(), record.dimension(), record.lastPosition(), record.status().name(),
                  record.traits(), record.clues(), record.weaknesses(), record.explanation(),
                  record.dimension().equals(player.level().dimension().location())
                     ? Math.sqrt(record.lastPosition().distSqr(player.blockPosition())) : -1D))
               .toList();
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
               new ArcaneAdversarySnapshotPacket(packet.bookId, player.serverLevel().getGameTime(), entries));
         });
      });
      context.setPacketHandled(true);
   }

   private static net.minecraft.resources.ResourceLocation providerId(String value) {
      net.minecraft.resources.ResourceLocation parsed = net.minecraft.resources.ResourceLocation.tryParse(value);
      return parsed == null ? new net.minecraft.resources.ResourceLocation("minecraft", "unknown") : parsed;
   }
}
