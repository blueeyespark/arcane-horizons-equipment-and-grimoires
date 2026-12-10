package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** Invite/consent and citation selection only; source evidence and ownership come from the server. */
public record RequestCooperativeContractsPacket(UUID bookId,UUID requestId,Action action,UUID team,int revision,String target){
   public enum Action{REQUEST,INVITE,ACCEPT,DECLINE,REVIEW,CANCEL,DISMISS}
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestCooperativeContractsPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);Objects.requireNonNull(team);Objects.requireNonNull(target);
      if(bookId.equals(CooperativeContracts.NONE)||requestId.equals(CooperativeContracts.NONE)||revision<0
         ||(action==Action.REQUEST?(!team.equals(CooperativeContracts.NONE)||revision!=0||!target.isEmpty())
            :action==Action.INVITE?(!team.equals(CooperativeContracts.NONE)||revision!=0||!target.matches("[A-Za-z0-9_]{1,16}"))
            :(team.equals(CooperativeContracts.NONE)||revision<1||!target.isEmpty())))throw new IllegalArgumentException("Invalid cooperative request");
   }
   public static void encode(RequestCooperativeContractsPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeEnum(p.action);b.writeUUID(p.team);b.writeVarInt(p.revision);b.writeUtf(p.target,16);}
   public static RequestCooperativeContractsPacket decode(FriendlyByteBuf b){return new RequestCooperativeContractsPacket(b.readUUID(),b.readUUID(),b.readEnum(Action.class),b.readUUID(),b.readVarInt(),b.readUtf(16));}
   public static void handle(RequestCooperativeContractsPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null)return;
         try{
            if(GrimoireLocator.findMaster(player,p.bookId).isEmpty())return;
            var data=CooperativeContracts.get(player.serverLevel());long now=player.level().getGameTime();String notice;Long last=REQUESTS.get(player);
            if(last!=null&&now>=last&&now-last<4)notice="Please wait a moment, then REFRESH your cooperative records.";
            else{
               REQUESTS.put(player,now);
               if(p.action==Action.REQUEST)notice="Latest private partnership records. Only cited contributions are shared with your chosen partner; no rewards are granted.";
               else if(!player.isAlive()||player.isSpectator())notice="Cooperative changes require a living, non-spectator player.";
               else if(p.action==Action.INVITE){
                  var partner=player.server.getPlayerList().getPlayerByName(p.target);
                  if(partner==null||!partner.isAlive()||partner.isSpectator()||GrimoireLocator.findMaster(partner).isEmpty())notice="Choose an online living player carrying a Master Grimoire.";
                  else{
                     var result=data.invite(player.getUUID(),ResearchLeads.clean(player.getGameProfile().getName(),32),partner.getUUID(),ResearchLeads.clean(partner.getGameProfile().getName(),32),now);notice=result.message();
                     if(result.changed())partner.sendSystemMessage(Component.literal(player.getGameProfile().getName()+" invited you to a two-player research partnership. Open the book's Cooperative Research page to inspect and accept or decline."));
                  }
               }else if(p.action==Action.ACCEPT){
                  var team=data.rows(player.getUUID()).stream().filter(row->row.id().equals(p.team)).findFirst();
                  ServerPlayer leader=team.isEmpty()?null:player.server.getPlayerList().getPlayer(team.get().leader());
                  if(leader==null||!leader.isAlive()||leader.isSpectator()||GrimoireLocator.findMaster(leader).isEmpty())notice="The inviting player must be online, alive and carrying a Master Grimoire when you accept.";
                  else notice=data.change(player.getUUID(),p.team,p.revision,CooperativeContracts.Action.ACCEPT,ResearchContracts.get(player.serverLevel()),ResearchContractDefinitions.INSTANCE.all(),now).message();
               }else notice=data.change(player.getUUID(),p.team,p.revision,CooperativeContracts.Action.valueOf(p.action.name()),ResearchContracts.get(player.serverLevel()),ResearchContractDefinitions.INSTANCE.all(),now).message();
            }
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new CooperativeContractsSnapshotPacket(p.bookId,p.requestId,now,data.readOnly(),data.rows(player.getUUID()),notice));
         }catch(RuntimeException|LinkageError unavailable){
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new CooperativeContractsSnapshotPacket(p.bookId,p.requestId,Math.max(0,player.level().getGameTime()),true,List.of(),"Cooperative records unavailable. No result is confirmed; REFRESH to verify."));
         }
      });context.setPacketHandled(true);
   }
}
