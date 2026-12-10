package com.blueeyespark.schoolequipment.network;
import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

public record RequestSpellPlanGuidePacket(UUID bookId,UUID requestId,UUID planId,int revision,int target){
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestSpellPlanGuidePacket{Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(planId);if(revision<0||target<0||target>=GrimoireBuildPlans.MAX_TARGETS)throw new IllegalArgumentException("Invalid spell-plan selection");}
   public static void encode(RequestSpellPlanGuidePacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeUUID(p.planId);b.writeVarInt(p.revision);b.writeVarInt(p.target);}
   public static RequestSpellPlanGuidePacket decode(FriendlyByteBuf b){return new RequestSpellPlanGuidePacket(b.readUUID(),b.readUUID(),b.readUUID(),b.readVarInt(),b.readVarInt());}
   public static void handle(RequestSpellPlanGuidePacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{var player=context.getSender();if(player==null)return;
         GrimoireLocator.findMaster(player,p.bookId).ifPresent(book->{long now=player.level().getGameTime();Long last=REQUESTS.get(player);
            var report=last!=null&&now>=last&&now-last<4?SpellPlanGuide.unavailable("Please wait a moment, then REFRESH.")
               :SpellPlanGuide.inspect(player,book,p.planId,p.revision,p.target);
            REQUESTS.put(player,now);ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new SpellPlanGuideSnapshotPacket(p.bookId,p.requestId,report));
         });});context.setPacketHandled(true);
   }
}
