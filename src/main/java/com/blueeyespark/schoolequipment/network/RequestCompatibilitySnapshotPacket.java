package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.compat.CompatibilityConflictEngine;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

/** Requests the server's effective compatibility policy for one possessed grimoire. */
public record RequestCompatibilitySnapshotPacket(UUID bookId) {
   public static void encode(RequestCompatibilitySnapshotPacket packet, FriendlyByteBuf buffer) {
      buffer.writeUUID(packet.bookId);
   }

   public static RequestCompatibilitySnapshotPacket decode(FriendlyByteBuf buffer) {
      return new RequestCompatibilitySnapshotPacket(buffer.readUUID());
   }

   public static void handle(RequestCompatibilitySnapshotPacket packet,
                             Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         var player = context.getSender();
         if (player == null) return;
         GrimoireLocator.findMaster(player, packet.bookId).ifPresent(master -> {
            var report = CompatibilityConflictEngine.inspect();
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
               CompatibilitySnapshotPacket.from(packet.bookId,
                  player.serverLevel().getGameTime(), report));
         });
      });
      context.setPacketHandled(true);
   }
}
