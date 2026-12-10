package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.grimoire.GrimoireRepairService;
import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public record RequestGrimoireSnapshotPacket(UUID bookId, boolean openScreen) {
   public static void encode(RequestGrimoireSnapshotPacket p, FriendlyByteBuf b) { b.writeUUID(p.bookId); b.writeBoolean(p.openScreen); }
   public static RequestGrimoireSnapshotPacket decode(FriendlyByteBuf b) { return new RequestGrimoireSnapshotPacket(b.readUUID(), b.readBoolean()); }
   public static void handle(RequestGrimoireSnapshotPacket p, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         if (context.getSender() == null) return;
         GrimoireLocator.findMaster(context.getSender(), p.bookId).ifPresent(master -> {
            com.blueeyespark.schoolequipment.grimoire.RelicBuybackService.normalizeInventoryReceipts(context.getSender());
            GrimoireData.persistBookId(master, p.bookId);
            // Curios do not reliably receive Item#inventoryTick. Run the one-shot
            // import migration here before validation so opening the catalog
            // repairs existing 0/0 books instead of merely displaying them.
            GrimoireData.repairLegacyImports(master);
            GrimoireRepairService.repair(master);
            GrimoireCastingAdapter.materialize(master);
            GrimoireSync.send(context.getSender(), master, p.openScreen);
         });
      });
      context.setPacketHandled(true);
   }
}
