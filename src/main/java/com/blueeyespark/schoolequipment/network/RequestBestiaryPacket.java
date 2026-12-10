package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** No owner, target entity, position or alleged native traits are accepted from the client. */
public record RequestBestiaryPacket(UUID bookId,UUID requestId,Action action,int revision,String entityType) {
   public enum Action { REQUEST,STUDY,REMOVE }
   private static final UUID ZERO=new UUID(0,0);
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestBestiaryPacket(UUID bookId,UUID requestId,Action action){this(bookId,requestId,action,0,"");}
   public RequestBestiaryPacket {
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);Objects.requireNonNull(entityType);
      if(bookId.equals(ZERO)||requestId.equals(ZERO)||revision<0||entityType.length()>192
            ||(action==Action.REMOVE?!canonical(entityType):!entityType.isEmpty()))throw new IllegalArgumentException("Invalid bestiary request");
   }
   private static boolean canonical(String raw){var id=ResourceLocation.tryParse(raw);return id!=null&&!id.getPath().isEmpty()&&id.toString().equals(raw);}
   public static void encode(RequestBestiaryPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeEnum(p.action);b.writeVarInt(p.revision);b.writeUtf(p.entityType,192);}
   public static RequestBestiaryPacket decode(FriendlyByteBuf b){return new RequestBestiaryPacket(b.readUUID(),b.readUUID(),b.readEnum(Action.class),b.readVarInt(),b.readUtf(192));}
   public static ObservedBestiary.Result removeOwned(ServerPlayer actor,ObservedBestiary data,int revision,ResourceLocation type){
      if(!actor.isAlive()||actor.isSpectator())return new ObservedBestiary.Result(false,false,"Bestiary changes require a living, non-spectator player.");
      var result=data.remove(actor.getUUID(),revision,type);if(result.changed())BestiaryCombatEvidence.get(actor.serverLevel()).forget(actor.getUUID(),type);return result;
   }
   public static void handle(RequestBestiaryPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null)return;
         try{
            if(GrimoireLocator.findMaster(player,p.bookId).isEmpty())return;
            var data=ObservedBestiary.get(player.serverLevel());long now=player.level().getGameTime();Long last=REQUESTS.get(player);
            String notice="Native school readings describe configured responses, not measured final combat damage.";
            if(last!=null&&now>=last&&now-last<4)notice="Please wait a moment, then refresh the bestiary.";
            else{
               REQUESTS.put(player,now);
               if(p.action==Action.STUDY)notice=BestiaryStudyService.study(player,data).message();
               else if(p.action==Action.REMOVE)notice=removeOwned(player,data,p.revision,ResourceLocation.tryParse(p.entityType)).message();
            }
            var entries=BestiarySnapshotPacket.boundedEntries(data.rows(player.getUUID()));var combat=BestiaryCombatEvidence.get(player.serverLevel());boolean available=!data.readOnly()&&!combat.readOnly();
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new BestiarySnapshotPacket(p.bookId,p.requestId,data.revision(player.getUUID()),entries,data.readOnly(),notice,available?combat.visible(player.getUUID(),entries):List.of(),available));
         }catch(RuntimeException|LinkageError provider){
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new BestiarySnapshotPacket(p.bookId,p.requestId,0,List.of(),true,"Bestiary unavailable. No observations or changes are confirmed; refresh to verify."));
         }
      });context.setPacketHandled(true);
   }
}
