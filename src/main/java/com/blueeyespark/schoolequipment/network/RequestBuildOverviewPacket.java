package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** Requests identify an owned plan only. No alleged recipe, supply count or ingredients cross from the client. */
public record RequestBuildOverviewPacket(UUID bookId,UUID requestId,UUID planId,int revision,BuildPlanOverview.Mode mode){
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestBuildOverviewPacket{
      Objects.requireNonNull(mode);Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(planId);
      if(bookId.equals(GrimoireBuildPlans.NONE)||requestId.equals(GrimoireBuildPlans.NONE)||planId.equals(GrimoireBuildPlans.NONE)||revision<0)throw new IllegalArgumentException("Invalid material request identity");
   }
   public static void encode(RequestBuildOverviewPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeUUID(p.planId);b.writeVarInt(p.revision);b.writeEnum(p.mode);}
   public static RequestBuildOverviewPacket decode(FriendlyByteBuf b){return new RequestBuildOverviewPacket(b.readUUID(),b.readUUID(),b.readUUID(),b.readVarInt(),b.readEnum(BuildPlanOverview.Mode.class));}
   public static void handle(RequestBuildOverviewPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var actor=context.getSender();if(actor==null)return;BuildPlanOverview.Report report;
         try{
            var book=GrimoireLocator.findMaster(actor,p.bookId).filter(stack->GrimoireData.hasPersistentBookId(stack)&&GrimoireData.bookId(stack).equals(p.bookId));
            long now=actor.level().getGameTime();Long previous=REQUESTS.get(actor);
            if(book.isEmpty())report=BuildPlanOverview.unavailable(p.mode,"The identified Master Grimoire is no longer carried.");
            else if(previous!=null&&now>=previous&&now-previous<20)report=BuildPlanOverview.unavailable(p.mode,"Please wait one game second, then REFRESH the build preview.");
            else{REQUESTS.put(actor,now);report=BuildPlanOverview.inspect(actor,book.get(),p.planId,p.revision,p.mode);}
         }catch(RuntimeException|LinkageError unavailable){report=BuildPlanOverview.unavailable(p.mode,"Build preview could not be safely inspected. Nothing was changed.");}
         ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->actor),new BuildOverviewSnapshotPacket(p.bookId,p.requestId,p.planId,p.revision,report));
      });context.setPacketHandled(true);
   }
}
