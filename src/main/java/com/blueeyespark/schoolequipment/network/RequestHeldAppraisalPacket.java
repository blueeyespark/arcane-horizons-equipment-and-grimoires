package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

/** No client item stack, NBT, price or progression data is accepted. */
public record RequestHeldAppraisalPacket(UUID bookId, UUID requestId, int hand, int slot) {
   private static final Map<ServerPlayer, Long> REQUESTS = new WeakHashMap<>();
   public RequestHeldAppraisalPacket {
      Objects.requireNonNull(bookId); Objects.requireNonNull(requestId);
      if (hand < 0 || hand > 1 || slot < -1 || slot >= EquipmentSlot.values().length)
         throw new IllegalArgumentException("Invalid held appraisal selection");
   }
   public static void encode(RequestHeldAppraisalPacket p, FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeUUID(p.requestId); b.writeVarInt(p.hand); b.writeVarInt(p.slot);
   }
   public static RequestHeldAppraisalPacket decode(FriendlyByteBuf b) {
      return new RequestHeldAppraisalPacket(b.readUUID(), b.readUUID(), b.readVarInt(), b.readVarInt());
   }
   public static void handle(RequestHeldAppraisalPacket p, Supplier<NetworkEvent.Context> supplier) {
      var context = supplier.get();
      context.enqueueWork(() -> {
         var player = context.getSender(); if (player == null) return;
         GrimoireLocator.findMaster(player, p.bookId).ifPresent(book -> {
            long now = player.level().getGameTime(); Long last = REQUESTS.get(player);
            boolean throttled = last != null && now >= last && now - last < 4;
            if (!throttled) REQUESTS.put(player, now);
            var report = throttled ? EquipmentPlanning.unavailable("Please wait a moment, then REFRESH.")
               : EquipmentPlanning.inspectHeld(player, book, p.hand, p.slot);
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
               new EquipmentPlanningSnapshotPacket(p.bookId, p.requestId, report));
         });
      });
      context.setPacketHandled(true);
   }
}
