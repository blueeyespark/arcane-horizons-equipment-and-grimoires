package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/** Read-only request for the sender's own slot inventory while using a real Grimoire. */
public record RequestSlotUpgradeSnapshotPacket(UUID bookId) {
   public static void encode(RequestSlotUpgradeSnapshotPacket packet, FriendlyByteBuf buffer) { buffer.writeUUID(packet.bookId); }
   public static RequestSlotUpgradeSnapshotPacket decode(FriendlyByteBuf buffer) { return new RequestSlotUpgradeSnapshotPacket(buffer.readUUID()); }
   public static void handle(RequestSlotUpgradeSnapshotPacket packet, Supplier<NetworkEvent.Context> supplier) {
      var context = supplier.get();
      context.enqueueWork(() -> {
         var player = context.getSender();
         if (player != null) GrimoireLocator.findMaster(player, packet.bookId).ifPresent(master -> SlotUpgradeSnapshotPacket.send(player, packet.bookId));
      });
      context.setPacketHandled(true);
   }
}
