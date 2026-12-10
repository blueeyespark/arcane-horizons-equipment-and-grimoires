package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** Requests carry selection/revision only; evidence is read privately from the live actor's saved systems. */
public record RequestArcaneCaseFilesPacket(UUID bookId,UUID requestId,int revision,Action action,String caseId){
   public enum Action{REQUEST,ACCEPT,REVIEW,CLOSE}
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestArcaneCaseFilesPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);Objects.requireNonNull(caseId);
      var id=ResourceLocation.tryParse(caseId);
      if(bookId.equals(ArcaneCaseFiles.NONE)||requestId.equals(ArcaneCaseFiles.NONE)||revision<0||caseId.length()>192||(action==Action.REQUEST?!caseId.isEmpty():id==null||!id.toString().equals(caseId)))throw new IllegalArgumentException("Invalid case request");
   }
   public static void encode(RequestArcaneCaseFilesPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.revision);b.writeEnum(p.action);b.writeUtf(p.caseId,192);}
   public static RequestArcaneCaseFilesPacket decode(FriendlyByteBuf b){return new RequestArcaneCaseFilesPacket(b.readUUID(),b.readUUID(),b.readVarInt(),b.readEnum(Action.class),b.readUtf(192));}
   public static void handle(RequestArcaneCaseFilesPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null)return;
         try{
            if(GrimoireLocator.findMaster(player,p.bookId).isEmpty())return;
            var data=ArcaneCaseFiles.get(player.serverLevel());var catalog=ArcaneCaseFiles.definitions();long now=player.level().getGameTime();String notice;
            Long last=REQUESTS.get(player);
            if(last!=null&&now>=last&&now-last<4)notice="Please wait a moment, then REFRESH the case board.";
            else{
               REQUESTS.put(player,now);
               if(p.action==Action.REQUEST)notice="Personal investigations. REVIEW records one ordered verified evidence step; CLOSE grants no reward.";
               else if(!player.isAlive()||player.isSpectator())notice="Case changes require a living, non-spectator player.";
               else notice=data.change(player.getUUID(),p.revision,ArcaneCaseFiles.Action.valueOf(p.action.name()),ResourceLocation.tryParse(p.caseId),catalog,
                  ResearchContracts.get(player.serverLevel()),ResearchContractDefinitions.INSTANCE.all(),ObservedBestiary.get(player.serverLevel()),now).message();
            }
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new ArcaneCaseFilesSnapshotPacket(p.bookId,p.requestId,data.revision(player.getUUID()),data.rows(player.getUUID(),catalog),data.readOnly(),notice));
         }catch(RuntimeException|LinkageError unavailable){
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new ArcaneCaseFilesSnapshotPacket(p.bookId,p.requestId,0,List.of(),true,"Case files unavailable. No change or evidence is confirmed; REFRESH to verify."));
         }
      });context.setPacketHandled(true);
   }
}
