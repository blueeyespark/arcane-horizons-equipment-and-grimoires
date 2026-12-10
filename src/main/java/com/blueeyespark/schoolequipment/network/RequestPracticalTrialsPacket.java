package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.research.PracticalTrials;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** No creature, alleged spell outcome, owner or counter arrives from the client. */
public record RequestPracticalTrialsPacket(UUID bookId,UUID requestId,Action action,int revision,PracticalTrials.Kind kind){
   public RequestPracticalTrialsPacket(UUID bookId,UUID requestId,Action action,int revision){this(bookId,requestId,action,revision,PracticalTrials.Kind.FINISHER);}
   public enum Action{REQUEST,ACCEPT}
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestPracticalTrialsPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);Objects.requireNonNull(kind);
      if(bookId.equals(PracticalTrials.NONE)||requestId.equals(PracticalTrials.NONE)||revision<0||(action==Action.REQUEST&&revision!=0))throw new IllegalArgumentException("Invalid practical trial request");
   }
   public static void encode(RequestPracticalTrialsPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeEnum(p.action);b.writeVarInt(p.revision);b.writeEnum(p.kind);}
   public static RequestPracticalTrialsPacket decode(FriendlyByteBuf b){return new RequestPracticalTrialsPacket(b.readUUID(),b.readUUID(),b.readEnum(Action.class),b.readVarInt(),b.readEnum(PracticalTrials.Kind.class));}
   public static void handle(RequestPracticalTrialsPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null||GrimoireLocator.findMaster(player,p.bookId).filter(book->com.blueeyespark.schoolequipment.grimoire.GrimoireData.hasPersistentBookId(book)&&com.blueeyespark.schoolequipment.grimoire.GrimoireData.bookId(book).equals(p.bookId)).isEmpty())return;
         try{
            var data=PracticalTrials.get(player.serverLevel(),p.kind);long now=player.level().getGameTime();Long last=REQUESTS.get(player);String notice=p.kind.goal+" REFRESH after combat.";
            if(last!=null&&now>=last&&now-last<4)notice="Please wait a moment, then REFRESH the trial.";
            else{
               REQUESTS.put(player,now);
               if(p.action==Action.ACCEPT)notice=!player.isAlive()||player.isSpectator()?"Enrollment requires a living, non-spectator player.":data.accept(player.getUUID(),p.revision,now);
            }
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new PracticalTrialsSnapshotPacket(p.bookId,p.requestId,data.view(player.getUUID()),notice,p.kind));
         }catch(RuntimeException|LinkageError failure){
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new PracticalTrialsSnapshotPacket(p.bookId,p.requestId,new PracticalTrials.View(0,PracticalTrials.Phase.UNAVAILABLE,0,List.of()),"Trial data unavailable. No enrollment or progress is confirmed; REFRESH.",p.kind));
         }
      });context.setPacketHandled(true);
   }
}
