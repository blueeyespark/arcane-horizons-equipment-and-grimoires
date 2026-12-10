package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import java.util.function.Supplier;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

public record SetGrimoireSchoolPacket(UUID bookId, ResourceLocation school) {
   public static void encode(SetGrimoireSchoolPacket packet, FriendlyByteBuf buffer) {
      buffer.writeUUID(packet.bookId); buffer.writeResourceLocation(packet.school);
   }

   public static SetGrimoireSchoolPacket decode(FriendlyByteBuf buffer) {
      return new SetGrimoireSchoolPacket(buffer.readUUID(), buffer.readResourceLocation());
   }

   public static void handle(SetGrimoireSchoolPacket packet, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> {
         if (context.getSender() == null) return;
         GrimoireLocator.findMaster(context.getSender(), packet.bookId).ifPresent(master -> {
            GrimoireData.persistBookId(master, packet.bookId);
            if (GrimoireCastingAdapter.activateSchool(master, packet.school)) {
               GrimoireData.touch(master);
               GrimoireSync.send(context.getSender(), master, false);
            } else GrimoireSync.send(context.getSender(), master, false);
         });
      });
      context.setPacketHandled(true);
   }
}
