package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** No site, readiness measurements or completion evidence comes from the client. */
public record RequestExpeditionJourneyPacket(UUID bookId,UUID requestId,Action action,int revision){
   public enum Action{REQUEST,BEGIN,PREPARE,DEBRIEF}
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestExpeditionJourneyPacket{Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);if(bookId.equals(ExpeditionJourneys.NONE)||requestId.equals(ExpeditionJourneys.NONE)||revision<0||revision>6||action==Action.REQUEST&&revision!=0)throw new IllegalArgumentException("Expedition request");}
   public static void encode(RequestExpeditionJourneyPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeEnum(p.action);b.writeVarInt(p.revision);}
   public static RequestExpeditionJourneyPacket decode(FriendlyByteBuf b){return new RequestExpeditionJourneyPacket(b.readUUID(),b.readUUID(),b.readEnum(Action.class),b.readVarInt());}
   public static void handle(RequestExpeditionJourneyPacket p,Supplier<NetworkEvent.Context> supplier){var ctx=supplier.get();ctx.enqueueWork(()->{
      var player=ctx.getSender();if(player==null)return;try{
         var book=GrimoireLocator.findMaster(player,p.bookId).filter(b->GrimoireData.hasPersistentBookId(b)&&GrimoireData.bookId(b).equals(p.bookId));
         if(book.isEmpty()){reply(player,p,new ExpeditionJourneys.View(0,ExpeditionJourneys.Phase.UNAVAILABLE,0,List.of(),null,0),"The identified Master Grimoire is no longer carried.");return;}
         var data=ExpeditionJourneys.get(player.serverLevel());long now=player.level().getGameTime();Long last=REQUESTS.get(player);String notice="Review the next stage below. REFRESH after fieldwork.";
         if(last!=null&&now>=last&&now-last<10)notice="Please wait half a game second, then REFRESH.";
         else{REQUESTS.put(player,now);if(p.action!=Action.REQUEST&&(!player.isAlive()||player.isSpectator()))notice="Journey actions require a living, non-spectator player.";
            else switch(p.action){
               case REQUEST -> {}
               case BEGIN -> notice=data.begin(player.getUUID(),p.revision,now);
               case PREPARE -> notice=data.prepare(player,book.get(),p.revision,now);
               case DEBRIEF -> {int before=data.view(player.getUUID()).revision();notice=data.debrief(player.getUUID(),p.revision,now);if(before==p.revision&&data.view(player.getUUID()).revision()==before+1)ResearchLedger.record(player,ResearchLedger.Domain.WORLD_OBSERVATION,"expedition_report_filed",net.minecraft.resources.ResourceLocation.tryParse("school_equipment_complements:field_journey"),1,"Ordered Survey, prepared native kit, Casting, Defense and final report retained.");}
            }
         }reply(player,p,data.view(player.getUUID()),notice);
      }catch(RuntimeException|LinkageError unsafe){reply(player,p,new ExpeditionJourneys.View(0,ExpeditionJourneys.Phase.UNAVAILABLE,0,List.of(),null,0),"Journey data unavailable; REFRESH. Existing evidence was retained.");}
   });ctx.setPacketHandled(true);}
   private static void reply(ServerPlayer player,RequestExpeditionJourneyPacket p,ExpeditionJourneys.View view,String notice){ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new ExpeditionJourneySnapshotPacket(p.bookId,p.requestId,view,notice));}
}
