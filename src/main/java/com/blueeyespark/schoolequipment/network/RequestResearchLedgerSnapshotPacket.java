package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.research.ResearchLedger;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

/** Read-only request for the requesting player's own bounded research history. */
public record RequestResearchLedgerSnapshotPacket(UUID bookId, int domainOrdinal) {
   public static void encode(RequestResearchLedgerSnapshotPacket packet, FriendlyByteBuf buffer) {
      buffer.writeUUID(packet.bookId); buffer.writeByte(packet.domainOrdinal);
   }

   public static RequestResearchLedgerSnapshotPacket decode(FriendlyByteBuf buffer) {
      return new RequestResearchLedgerSnapshotPacket(buffer.readUUID(), buffer.readByte());
   }

   public static void handle(RequestResearchLedgerSnapshotPacket packet, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         var player = context.getSender();
         if (player == null) return;
         GrimoireLocator.findMaster(player, packet.bookId).ifPresent(master -> {
            ResearchLedger.Domain[] domains = ResearchLedger.Domain.values();
            ResearchLedger.Domain filter = packet.domainOrdinal >= 0 && packet.domainOrdinal < domains.length
               ? domains[packet.domainOrdinal] : null;
            var ledger = ResearchLedger.get(player.serverLevel());
            var entries = filter == null ? ledger.recent(player.getUUID(), 48)
               : ledger.recent(player.getUUID(), filter, 48);
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
               ResearchLedgerSnapshotPacket.from(packet.bookId, player.serverLevel().getGameTime(), filter, entries));
         });
      });
      context.setPacketHandled(true);
   }
}
