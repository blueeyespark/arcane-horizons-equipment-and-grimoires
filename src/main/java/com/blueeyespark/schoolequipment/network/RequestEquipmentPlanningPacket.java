package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

public record RequestEquipmentPlanningPacket(UUID bookId, UUID requestId, UUID planId, int revision,
                                              int target, int variant, int slot) {
   private static final Map<ServerPlayer,Long> REQUESTS = new WeakHashMap<>();
   public static void encode(RequestEquipmentPlanningPacket p, FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeUUID(p.requestId); b.writeUUID(p.planId); b.writeVarInt(p.revision);
      b.writeVarInt(p.target); b.writeVarInt(p.variant); b.writeVarInt(p.slot);
   }
   public static RequestEquipmentPlanningPacket decode(FriendlyByteBuf b) {
      return new RequestEquipmentPlanningPacket(b.readUUID(), b.readUUID(), b.readUUID(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt());
   }
   public static void handle(RequestEquipmentPlanningPacket p, Supplier<NetworkEvent.Context> supplier) {
      var context = supplier.get();
      context.enqueueWork(() -> {
         var player = context.getSender(); if (player == null) return;
         GrimoireLocator.findMaster(player, p.bookId).ifPresent(book -> {
            long now = player.level().getGameTime(); Long last = REQUESTS.get(player);
            if (last != null && now >= last && now - last < 4) {
               ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                  new EquipmentPlanningSnapshotPacket(p.bookId, p.requestId, EquipmentPlanning.unavailable("Please wait a moment, then refresh the report.")));
               return;
            }
            REQUESTS.put(player, now);
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
               new EquipmentPlanningSnapshotPacket(p.bookId, p.requestId,
                  EquipmentPlanning.inspectTarget(player, book, p.planId, p.revision, p.target, p.variant, p.slot)));
         });
      });
      context.setPacketHandled(true);
   }
}
