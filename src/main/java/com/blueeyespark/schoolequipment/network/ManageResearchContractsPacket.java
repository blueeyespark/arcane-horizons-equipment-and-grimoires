package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.research.ResearchContracts;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** Empty contract ID refreshes; nonempty ID accepts or explicitly claims. Sender identity is server-owned. */
public record ManageResearchContractsPacket(UUID bookId,UUID requestId,String contract,String rules,boolean claim) {
   public ManageResearchContractsPacket(UUID bookId,UUID requestId,String contract,String rules){this(bookId,requestId,contract,rules,false);}
   public ManageResearchContractsPacket(UUID bookId,UUID requestId,String contract){this(bookId,requestId,contract,"");}
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public static void encode(ManageResearchContractsPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeUtf(p.contract,128);b.writeUtf(p.rules,256);b.writeBoolean(p.claim);}
   public static ManageResearchContractsPacket decode(FriendlyByteBuf b){return new ManageResearchContractsPacket(b.readUUID(),b.readUUID(),b.readUtf(128),b.readUtf(256),b.readBoolean());}
   public static void handle(ManageResearchContractsPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get(); context.enqueueWork(()->{
         var player=context.getSender(); if(player==null)return;
         GrimoireLocator.findMaster(player,p.bookId).ifPresent(book->{
            long tick=player.level().getGameTime(); Long last=REQUESTS.get(player); var data=ResearchContracts.get(player.serverLevel());
            String message;
            if(data.readOnly())message="Contract data is unsupported or malformed and preserved read-only. No progress or changes are confirmed.";
            else if(last!=null && tick>=last && tick-last<4)message="Please wait a moment, then refresh or accept again.";
            else {REQUESTS.put(player,tick);
               var definition=ResearchContracts.definition(p.contract);
               if(p.claim){
                  var result=data.claim(player.getUUID(),p.contract,p.rules,book,com.blueeyespark.schoolequipment.research.ResearchContractDefinitions.INSTANCE.all());
                  message=result.message();
                  if(result.paid()>0){player.getInventory().setChanged();player.containerMenu.broadcastChanges();GrimoireSync.send(player,book,false);}
               }else message=p.contract.isEmpty()?"Server evidence refreshed. Trial-citation contracts may cite retained completed trial proof.":
                  definition==null || !definition.ruleToken().equals(p.rules)?"Contract rules changed or unavailable. Refresh and review before accepting.":data.accept(player.getUUID(),p.contract,tick);
               var cited=data.reviewTrials(player.getUUID(),com.blueeyespark.schoolequipment.research.PracticalTrials.get(player.serverLevel()),
                  com.blueeyespark.schoolequipment.research.PracticalTrials.get(player.serverLevel(),com.blueeyespark.schoolequipment.research.PracticalTrials.Kind.MARKSMAN),
                  tick,com.blueeyespark.schoolequipment.research.ResearchContractDefinitions.INSTANCE.all());
               ResearchContracts.notifyCompleted(player,cited);
               for(var d:cited)com.blueeyespark.schoolequipment.research.ResearchLedger.get(player.serverLevel()).append(player.getUUID(),new com.blueeyespark.schoolequipment.research.ResearchLedger.Entry(
                  tick,com.blueeyespark.schoolequipment.research.ResearchLedger.Domain.WORLD_OBSERVATION,"practical_trial_cited","school_equipment_complements",d.subject(),1,
                  player.level().dimension().location().toString(),"Contract "+d.id()+" cited complete saved trial proof. No new cast or native mastery was created."));
               if(!cited.isEmpty())message="Completed practical trial proof cited. Review the contract and Shift-click CLAIM for its one-time award.";
            }
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),
               new ResearchContractsSnapshotPacket(p.bookId,p.requestId,data.rows(player.getUUID()),message,data.readOnly()));
         });
      });context.setPacketHandled(true);
   }
}
