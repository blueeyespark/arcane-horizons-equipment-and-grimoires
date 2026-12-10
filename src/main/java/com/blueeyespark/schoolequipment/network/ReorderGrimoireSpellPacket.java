package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import java.util.function.Supplier;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

/** Server-authoritative reordering for the Master Grimoire casting circle. */
public record ReorderGrimoireSpellPacket(UUID bookId, ResourceLocation school, int from, int to) {
   public static void encode(ReorderGrimoireSpellPacket packet, FriendlyByteBuf buffer) {
      buffer.writeUUID(packet.bookId); buffer.writeResourceLocation(packet.school); buffer.writeVarInt(packet.from); buffer.writeVarInt(packet.to);
   }
   public static ReorderGrimoireSpellPacket decode(FriendlyByteBuf buffer) {
      return new ReorderGrimoireSpellPacket(buffer.readUUID(), buffer.readResourceLocation(), buffer.readVarInt(), buffer.readVarInt());
   }
   public static void handle(ReorderGrimoireSpellPacket packet, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         if (context.getSender() == null || packet.from < 0 || packet.to < 0
            || packet.from >= GrimoireData.DEFAULT_ACTIVE_LOADOUT_LIMIT || packet.to >= GrimoireData.DEFAULT_ACTIVE_LOADOUT_LIMIT) return;
         GrimoireLocator.findMaster(context.getSender(), packet.bookId).ifPresent(master -> {
            GrimoireData.persistBookId(master, packet.bookId);
            if (!GrimoireData.schools(master).contains(packet.school)) { GrimoireSync.send(context.getSender(), master, false); return; }
            if (GrimoireData.reorderActiveLoadout(master, packet.school, packet.from, packet.to)) {
               if (packet.school.equals(GrimoireData.activeSchool(master))) GrimoireCastingAdapter.materialize(master);
               GrimoireData.touch(master);
               GrimoireSync.send(context.getSender(), master, false);
            } else GrimoireSync.send(context.getSender(), master, false);
         });
      });
      context.setPacketHandled(true);
   }
}
