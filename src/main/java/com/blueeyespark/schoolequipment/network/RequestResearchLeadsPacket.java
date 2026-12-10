package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** Requests contain no clue text, evidence, owner identity, coordinates or reward authority. */
public record RequestResearchLeadsPacket(UUID bookId,UUID requestId,int revision,Action action,String leadId) {
   public enum Action { REQUEST, MARK_READ, PIN, UNPIN }
   private static final UUID ZERO=new UUID(0,0);
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestResearchLeadsPacket {
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);Objects.requireNonNull(leadId);
      if(bookId.equals(ZERO)||requestId.equals(ZERO)||revision<0||leadId.length()>192
            ||(action==Action.REQUEST?!leadId.isEmpty():!canonicalId(leadId)))throw new IllegalArgumentException("Invalid research-lead request");
   }
   private static boolean canonicalId(String raw){var id=ResourceLocation.tryParse(raw);return id!=null&&!id.getPath().isEmpty()&&raw.equals(id.toString());}
   public static void encode(RequestResearchLeadsPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.revision);b.writeEnum(p.action);b.writeUtf(p.leadId,192);}
   public static RequestResearchLeadsPacket decode(FriendlyByteBuf b){return new RequestResearchLeadsPacket(b.readUUID(),b.readUUID(),b.readVarInt(),b.readEnum(Action.class),b.readUtf(192));}
   /** Trusted server helper: the actor's own contract rows are the only discovery input. */
   public static ResearchLeads.Result discoverOwned(ServerPlayer actor,ResearchLeads data,ResearchContracts contracts,
         Map<String,ResearchContracts.Definition> contractCatalog,Map<ResourceLocation,ResearchLeads.Definition> leadCatalog,long now){
      if(contracts.readOnly())return new ResearchLeads.Result(false,false,"New lead discoveries are unavailable while contract data is preserved read-only. Saved leads remain separate.");
      return data.discover(actor.getUUID(),contracts.rows(actor.getUUID(),contractCatalog),leadCatalog,now);
   }
   /** Book ownership was checked by the caller; target ownership still always comes from the live actor. */
   public static ResearchLeads.Result applyMutation(ServerPlayer actor,ResearchLeads data,int revision,Action action,ResourceLocation leadId){
      if(action==Action.REQUEST)return new ResearchLeads.Result(false,false,"Refresh discoveries using your own verified research evidence.");
      if(!actor.isAlive()||actor.isSpectator())return new ResearchLeads.Result(false,false,"Lead edits require a living, non-spectator player.");
      return data.change(actor.getUUID(),revision,ResearchLeads.Action.valueOf(action.name()),leadId);
   }
   public static void handle(RequestResearchLeadsPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null)return;
         try{
            if(GrimoireLocator.findMaster(player,p.bookId).isEmpty())return;
            var data=ResearchLeads.get(player.serverLevel());var catalog=ResearchLeadDefinitions.INSTANCE.all();
            long now=player.level().getGameTime();Long last=REQUESTS.get(player);String notice;
            if(last!=null&&now>=last&&now-last<4)notice="Please wait a moment, then refresh your research leads.";
            else{
               REQUESTS.put(player,now);
               if(p.action==Action.REQUEST)notice=discoverOwned(player,data,ResearchContracts.get(player.serverLevel()),ResearchContractDefinitions.INSTANCE.all(),catalog,now).message();
               else notice=applyMutation(player,data,p.revision,p.action,ResourceLocation.tryParse(p.leadId)).message();
            }
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new ResearchLeadsSnapshotPacket(p.bookId,p.requestId,data.revision(player.getUUID()),data.rows(player.getUUID(),catalog),data.readOnly(),notice));
         }catch(RuntimeException|LinkageError unavailable){
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new ResearchLeadsSnapshotPacket(p.bookId,p.requestId,0,List.of(),true,"Research leads unavailable. No discoveries or changes are confirmed; refresh to verify."));
         }
      });context.setPacketHandled(true);
   }
}
