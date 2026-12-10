package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ContractEvidenceGameTests {
   private static ResearchContracts.Definition field(){return new ResearchContracts.Definition("test:field","Field","Complete different sites",3,ResearchContracts.Objective.FIELDWORK,"test:site",1);}
   private static List<ResearchContracts.Definition> site(ResearchContracts data,UUID player,UUID site,long tick){var d=field();return data.observe(player,ResearchLedger.Domain.WORLD_OBSERVATION,"field_research_completed","test:site",0,tick,Map.of(d.id(),d),site);}
   @GameTest(template="empty") public static void separateSitesWithSameDefinitionCountInSameTick(GameTestHelper h){
      var data=new ResearchContracts();var player=UUID.randomUUID();var d=field();data.accept(player,d.id(),0,Map.of(d.id(),d));
      site(data,player,UUID.randomUUID(),1);site(data,player,UUID.randomUUID(),1);
      h.assertTrue(data.rows(player,Map.of(d.id(),d)).get(0).progress()==2,"Distinct same-tick sites were collapsed");h.succeed();
   }
   @GameTest(template="empty") public static void repeatedSiteUuidCannotCountAfterRestart(GameTestHelper h){
      var data=new ResearchContracts();var player=UUID.randomUUID();var d=field();var id=UUID.randomUUID();data.accept(player,d.id(),0,Map.of(d.id(),d));site(data,player,id,1);
      var restored=ResearchContracts.load(data.save(new CompoundTag()));site(restored,player,id,2);
      h.assertTrue(restored.rows(player,Map.of(d.id(),d)).get(0).progress()==1,"Site replay counted after reload");h.succeed();
   }
   @GameTest(template="empty") public static void genericRewardCollectionIsNotNewSiteEvidence(GameTestHelper h){
      var data=new ResearchContracts();var player=UUID.randomUUID();data.accept(player,"fieldwork",0);
      data.observe(player,ResearchLedger.Domain.WORLD_OBSERVATION,"field_research_completed","test:site",100,9);
      h.assertTrue(data.rows(player).stream().filter(r->r.id().equals("fieldwork")).findFirst().orElseThrow().progress()==0,"Reward collection became a new site completion");h.succeed();
   }
   @GameTest(template="empty") public static void offlineContributorGetsProgressAtActualCompletion(GameTestHelper h){
      var player=UUID.randomUUID();var data=ResearchContracts.get(h.getLevel());data.accept(player,"fieldwork",h.getLevel().getGameTime());
      var site=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.SURVEY,ResourceLocation.tryParse("irons_spellbooks:fire"),h.absolutePos(BlockPos.ZERO),1,100);
      FieldResearchService.contribute(h.getLevel(),site.id(),player,1);
      var row=data.rows(player).stream().filter(r->r.id().equals("fieldwork")).findFirst().orElseThrow();
      h.assertTrue(row.progress()==1 && site.rewardedPlayers().isEmpty() && row.evidence().gain()==1,"Completion waited for reward claim/book/login");h.succeed();
   }
   @GameTest(template="empty") public static void completedOldSiteCannotAdvanceNewlyAcceptedContract(GameTestHelper h){
      var player=UUID.randomUUID();var site=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.SURVEY,ResourceLocation.tryParse("irons_spellbooks:fire"),h.absolutePos(BlockPos.ZERO),1,100);
      FieldResearchService.contribute(h.getLevel(),site.id(),player,1);var data=ResearchContracts.get(h.getLevel());data.accept(player,"fieldwork",h.getLevel().getGameTime());
      h.assertTrue(!FieldResearchService.complete(h.getLevel(),site.id()),"Completed site transitioned again");
      h.assertTrue(data.rows(player).stream().filter(r->r.id().equals("fieldwork")).findFirst().orElseThrow().progress()==0,"Historical site replayed at acceptance");h.succeed();
   }
   @GameTest(template="empty") public static void completionNotificationsAreReturnedOnlyForTheTransition(GameTestHelper h){
      var data=new ResearchContracts();var player=UUID.randomUUID();var d=field();data.accept(player,d.id(),0,Map.of(d.id(),d));
      site(data,player,UUID.randomUUID(),1);site(data,player,UUID.randomUUID(),2);
      h.assertTrue(site(data,player,UUID.randomUUID(),3).equals(List.of(d)) && site(data,player,UUID.randomUUID(),4).isEmpty(),"Completion notification repeated or missing");
      var restored=ResearchContracts.load(data.save(new CompoundTag()));h.assertTrue(site(restored,player,UUID.randomUUID(),5).isEmpty(),"Completed reload notified again");h.succeed();
   }
   @GameTest(template="empty") public static void interleavedPracticeDuplicatesAreRejectedAcrossSaveReload(GameTestHelper h){
      var data=new ResearchContracts();var player=UUID.randomUUID();data.accept(player,"practice",0);
      data.observe(player,ResearchLedger.Domain.CASTING,"spell_cast","test:a",1,1);
      data.observe(player,ResearchLedger.Domain.CASTING,"spell_cast","test:b",1,1);
      var restored=ResearchContracts.load(data.save(new CompoundTag()));restored.observe(player,ResearchLedger.Domain.CASTING,"spell_cast","test:a",1,1);
      h.assertTrue(restored.rows(player).stream().filter(r->r.id().equals("practice")).findFirst().orElseThrow().progress()==2,"Interleaved same-tick cast counted again");h.succeed();
   }
   @GameTest(template="empty") public static void evidenceReportsCappedGainAndRoundTripsToClient(GameTestHelper h){
      var data=new ResearchContracts();var player=UUID.randomUUID();var d=new ResearchContracts.Definition("test:craft","Craft","Output",3,ResearchContracts.Objective.CRAFTED_ITEMS,"",1);
      data.accept(player,d.id(),5,Map.of(d.id(),d));data.observe(player,ResearchLedger.Domain.CRAFTING,"item_crafted","test:item",64,6,Map.of(d.id(),d));
      var row=data.rows(player,Map.of(d.id(),d)).get(0);h.assertTrue(row.evidence().gain()==3 && row.evidence().acceptedAt()==5 && row.evidence().tick()==6,"Evidence overstated capped progress");
      var packet=new ResearchContractsSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),List.of(row),"Evidence");var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{ResearchContractsSnapshotPacket.encode(packet,buf);h.assertTrue(packet.equals(ResearchContractsSnapshotPacket.decode(buf)),"Evidence lost on wire");}finally{buf.release();}h.succeed();
   }
   @GameTest(template="empty") public static void restoredDiscoveryEvidenceCannotExceedDistinctProgress(GameTestHelper h){
      var data=new ResearchContracts();var player=UUID.randomUUID();data.accept(player,"discoveries",0);
      data.observe(player,ResearchLedger.Domain.DISCOVERY,"spell_discovered","test:a",1,1);
      var saved=data.save(new CompoundTag());var entry=saved.getList("Players",net.minecraft.nbt.Tag.TAG_COMPOUND).getCompound(0)
         .getList("Contracts",net.minecraft.nbt.Tag.TAG_COMPOUND).getCompound(0);entry.putInt("Count",3);entry.putInt("LastGain",3);
      var restored=ResearchContracts.load(saved);var row=restored.rows(player).stream().filter(r->r.id().equals("discoveries")).findFirst().orElseThrow();
      h.assertTrue(row.progress()==1 && row.evidence().gain()==1,"Malformed gain exceeded restored distinct discovery progress");h.succeed();
   }
}
