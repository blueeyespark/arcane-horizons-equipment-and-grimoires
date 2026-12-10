package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

public record ManageBuildPlanPacket(UUID bookId, UUID requestId, int revision, GrimoireBuildPlans.Action action,
                                   UUID planId, String text, int amount) {
   private static final Map<ServerPlayer,Long> REQUESTS = new WeakHashMap<>();
   public ManageBuildPlanPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);Objects.requireNonNull(planId);Objects.requireNonNull(text);
      if(bookId.equals(GrimoireBuildPlans.NONE)||requestId.equals(GrimoireBuildPlans.NONE)||revision<0||text.length()>256)throw new IllegalArgumentException("Invalid planning request");
   }
   public static void encode(ManageBuildPlanPacket p, FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeUUID(p.requestId); b.writeVarInt(p.revision); b.writeEnum(p.action);
      b.writeUUID(p.planId); b.writeUtf(p.text, 256); b.writeVarInt(p.amount);
   }
   public static ManageBuildPlanPacket decode(FriendlyByteBuf b) {
      return new ManageBuildPlanPacket(b.readUUID(), b.readUUID(), b.readVarInt(), b.readEnum(GrimoireBuildPlans.Action.class),
         b.readUUID(), b.readUtf(256), b.readVarInt());
   }
   public static void handle(ManageBuildPlanPacket p, Supplier<NetworkEvent.Context> supplier) {
      var context = supplier.get();
      context.enqueueWork(() -> {
         var player = context.getSender();
         if (player == null) return;
         GrimoireLocator.findMaster(player, p.bookId).ifPresent(book -> {
            try{
            long now = player.level().getGameTime(); Long last = REQUESTS.get(player);
            if (p.action == GrimoireBuildPlans.Action.REQUEST) {
               if (last != null && now >= last && now - last < 4) return;
               REQUESTS.put(player, now);
            }
            if(GrimoireBuildPlans.supported(book))GrimoireData.persistBookId(book, p.bookId);
            String message = "Progress refreshed from inventory, Curios and this book.";
            if (p.action != GrimoireBuildPlans.Action.REQUEST) {
               var result = !player.isAlive()||player.isSpectator()?new GrimoireBuildPlans.Result(false,"Plan changes require a living, non-spectator player.")
                  :GrimoireBuildPlans.change(player, book, p.revision, p.action, p.planId, p.text, p.amount);
               message = result.message();
               if (result.success()) GrimoireSync.send(player, book, false);
               player.displayClientMessage(Component.literal(message), true);
            }
            var snapshot=BuildPlanProgress.snapshot(player,book);
            if(snapshot.readOnly())message="Planning inspection unavailable or preserved read-only. Original plan data is retained; no progress counts are confirmed.";
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),new BuildPlanSnapshotPacket(p.bookId,p.requestId,snapshot,message));
            }catch(RuntimeException|LinkageError unsupportedProvider){
               ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new BuildPlanSnapshotPacket(p.bookId,p.requestId,BuildPlanProgress.unavailable(),"Planning result unavailable. REFRESH to verify any change; original unsupported data is retained."));
            }
         });
      });
      context.setPacketHandled(true);
   }
}
