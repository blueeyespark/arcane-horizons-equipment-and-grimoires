package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.network.ResearchContractsSnapshotPacket;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class FieldExpeditionGameTests {
   private static final String ID="school_equipment_complements:field_expedition";
   private static String step(int index){return FieldExpeditionProgress.STEPS.get(index);}
   private static ResearchContracts.Row row(ResearchContracts data,UUID player){return data.rows(player).stream().filter(r->r.id().equals(ID)).findFirst().orElseThrow();}
   private static ResearchContracts accepted(UUID player){var data=new ResearchContracts();data.accept(player,ID,10);return data;}
   private static List<ResearchContracts.Definition> complete(ResearchContracts data,UUID player,int index,UUID site,long tick){
      return data.observe(player,ResearchLedger.Domain.WORLD_OBSERVATION,"field_expedition_checkpoint",step(index),0,tick,ResearchContractDefinitions.INSTANCE.all(),site);
   }
   private static CompoundTag savedEntry(CompoundTag root){return root.getList("Players",Tag.TAG_COMPOUND).getCompound(0).getList("Contracts",Tag.TAG_COMPOUND).getCompound(0);}
   @GameTest(template="empty") public static void threeStagesRequireOrderedDistinctCompletedSites(GameTestHelper h){
      var p=new FieldExpeditionProgress(10);for(int i=0;i<3;i++)h.assertTrue(p.append(UUID.randomUUID(),step(i),11+i),"Expected stage rejected");
      h.assertTrue(p.count()==3 && !p.append(UUID.randomUUID(),step(0),14),"Chain overflowed or restarted");h.succeed();
   }
   @GameTest(template="empty") public static void outOfOrderCompletionIsNotBanked(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);complete(data,player,2,UUID.randomUUID(),11);complete(data,player,1,UUID.randomUUID(),12);
      complete(data,player,0,UUID.randomUUID(),13);h.assertTrue(row(data,player).progress()==1,"Future stages banked early");h.succeed();
   }
   @GameTest(template="empty") public static void sameSiteUuidCannotBeReusedUnderDifferentDefinition(GameTestHelper h){
      var p=new FieldExpeditionProgress(10);var site=UUID.randomUUID();p.append(site,step(0),11);
      h.assertTrue(!p.append(site,step(1),12) && p.count()==1,"Repeated site identity advanced another stage");h.succeed();
   }
   @GameTest(template="empty") public static void preAcceptanceAndBackwardsTicksCannotAdvance(GameTestHelper h){
      var p=new FieldExpeditionProgress(10);h.assertTrue(!p.append(UUID.randomUUID(),step(0),9),"Old completion counted");p.append(UUID.randomUUID(),step(0),12);
      h.assertTrue(!p.append(UUID.randomUUID(),step(1),11) && p.count()==1,"Backward completion counted");h.succeed();
   }
   @GameTest(template="empty") public static void customIdsAndNullSiteAreNotDefaultStages(GameTestHelper h){
      var p=new FieldExpeditionProgress(10);h.assertTrue(!p.append(null,step(0),11) && !p.append(UUID.randomUUID(),"other:survey",11)
         && !p.append(UUID.randomUUID(),null,11),"Unproven/wrong definition counted");h.succeed();
   }
   @GameTest(template="empty") public static void distinctOrderedCompletionsMayShareOneServerTick(GameTestHelper h){
      var p=new FieldExpeditionProgress(10);for(int i=0;i<3;i++)p.append(UUID.randomUUID(),step(i),11);
      h.assertTrue(p.count()==3,"Actual same-tick ordered site transitions collapsed");h.succeed();
   }
   @GameTest(template="empty") public static void checkpointRoundTripIsImmutableAndContinuesInOrder(GameTestHelper h){
      var p=new FieldExpeditionProgress(10);p.append(UUID.randomUUID(),step(0),11);var snapshot=p.checkpoints();var saved=p.save();
      var restored=FieldExpeditionProgress.load(saved,10);restored.append(UUID.randomUUID(),step(1),12);saved.clear();
      h.assertTrue(restored.count()==2 && p.count()==1 && snapshot.size()==1,"Persistence shared mutable evidence");h.succeed();
   }
   @GameTest(template="empty") public static void malformedCheckpointKeepsOnlyValidPrefix(GameTestHelper h){
      var p=new FieldExpeditionProgress(10);for(int i=0;i<3;i++)p.append(UUID.randomUUID(),step(i),11+i);var saved=p.save();
      saved.getCompound(1).putString("Definition",step(2));var restored=FieldExpeditionProgress.load(saved,10);
      h.assertTrue(restored.count()==1 && restored.append(UUID.randomUUID(),step(1),15),"Invalid middle stage skipped or valid prefix discarded");h.succeed();
   }
   @GameTest(template="empty") public static void wrongTypedOversizedAndMissingTimestampEvidenceFailsClosed(GameTestHelper h){
      var p=new FieldExpeditionProgress(10);p.append(UUID.randomUUID(),step(0),11);var list=p.save();list.getCompound(0).remove("Tick");
      h.assertTrue(FieldExpeditionProgress.load(list,10).count()==0 && FieldExpeditionProgress.load(StringTag.valueOf("bad"),10).count()==0,"Malformed evidence decoded");
      var oversized=new ListTag();for(int i=0;i<4;i++)oversized.add(new CompoundTag());
      h.assertTrue(FieldExpeditionProgress.load(oversized,10).count()==0,"Oversized checkpoints admitted");h.succeed();
   }
   @GameTest(template="empty") public static void duplicateCheckpointUuidCannotSurviveLoadAsTwoStages(GameTestHelper h){
      var p=new FieldExpeditionProgress(10);p.append(UUID.randomUUID(),step(0),11);p.append(UUID.randomUUID(),step(1),12);var list=p.save();
      list.getCompound(1).putUUID("Site",list.getCompound(0).getUUID("Site"));
      h.assertTrue(FieldExpeditionProgress.load(list,10).count()==1,"Duplicate saved site counted twice");h.succeed();
   }
   @GameTest(template="empty") public static void actualSiteCompletionsAdvanceOfflineParticipantNotBystander(GameTestHelper h){
      var player=UUID.randomUUID();var outsider=UUID.randomUUID();var level=h.getLevel();var data=ResearchContracts.get(level);
      data.accept(player,ID,level.getGameTime());data.accept(outsider,ID,level.getGameTime());
      for(var objective:List.of(ResearchObjectiveType.SURVEY,ResearchObjectiveType.CAST,ResearchObjectiveType.DEFEND)){
         var site=FieldResearchService.create(level,objective,ResourceLocation.tryParse("irons_spellbooks:fire"),h.absolutePos(BlockPos.ZERO),1,1000);
         h.assertTrue(FieldResearchService.contribute(level,site.id(),player,1)==1,"Fixture contribution rejected");
      }h.assertTrue(row(data,player).progress()==3 && row(data,outsider).progress()==0,"Actual transition missed participant or credited outsider");h.succeed();
   }
   @GameTest(template="empty") public static void deferredRewardBookkeepingAndMissingOccurrenceDoNotAdvance(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);
      data.observe(player,ResearchLedger.Domain.WORLD_OBSERVATION,"field_research_completed",step(0),25,11);
      data.observe(player,ResearchLedger.Domain.WORLD_OBSERVATION,"field_research_completed",step(0),0,11,ResearchContractDefinitions.INSTANCE.all(),UUID.randomUUID());
      data.observe(player,ResearchLedger.Domain.EXPLORATION,"field_research_contribution",step(0),1,12,ResearchContractDefinitions.INSTANCE.all(),UUID.randomUUID());
      h.assertTrue(row(data,player).progress()==0,"Reward/contribution mistaken for actual site transition");h.succeed();
   }
   @GameTest(template="empty") public static void expeditionReloadUsesCheckpointsNotScalarCount(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);var site=UUID.randomUUID();complete(data,player,0,site,11);
      var saved=data.save(new CompoundTag());savedEntry(saved).putInt("Count",3);savedEntry(saved).putInt("LastGain",3);
      var restored=ResearchContracts.load(saved);complete(restored,player,1,site,12);var result=row(restored,player);
      h.assertTrue(result.progress()==1 && result.evidence().gain()==1 && result.evidence().subject().equals(step(0)),"Scalar data forged ordered completion");h.succeed();
   }
   @GameTest(template="empty") public static void finalStageNotifiesOnceAndRewardCannotRepeatAcrossBooks(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);for(int i=0;i<2;i++)complete(data,player,i,UUID.randomUUID(),11+i);
      h.assertTrue(complete(data,player,2,UUID.randomUUID(),13).size()==1 && complete(data,player,2,UUID.randomUUID(),14).isEmpty(),"Completion transition repeated");
      var d=row(data,player).definition();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      h.assertTrue(data.claim(player,ID,d.ruleToken(),book,ResearchContractDefinitions.INSTANCE.all()).paid()==60,"Expedition claim failed");
      data=ResearchContracts.load(data.save(new CompoundTag()));h.assertTrue(data.claim(player,ID,d.ruleToken(),book.copy(),ResearchContractDefinitions.INSTANCE.all()).paid()==0,"Copied book repeated reward");h.succeed();
   }
   @GameTest(template="empty") public static void shippedRulesAndNextStageStatusAreExplicit(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);var d=row(data,player).definition();
      h.assertTrue(d.objective()==ResearchContracts.Objective.FIELD_EXPEDITION && d.target()==3 && d.insightReward()==60
         && ContractBoard.status(row(data,player)).contains("Survey"),"Shipped chain or initial guide missing");
      complete(data,player,0,UUID.randomUUID(),11);h.assertTrue(ContractBoard.status(row(data,player)).contains("Casting"),"Next-stage guide stale");h.succeed();
   }
   @GameTest(template="empty") public static void expeditionRuleBoundsRejectCustomTargetAndExactFilter(GameTestHelper h){
      int rejected=0;for(int target:new int[]{1,2,4})try{new ResearchContracts.Definition("test:bad","Bad","Bad",target,ResearchContracts.Objective.FIELD_EXPEDITION,"",1);}catch(IllegalArgumentException expected){rejected++;}
      try{new ResearchContracts.Definition("test:bad","Bad","Bad",3,ResearchContracts.Objective.FIELD_EXPEDITION,step(0),1);}catch(IllegalArgumentException expected){rejected++;}
      h.assertTrue(rejected==4,"Impossible/unsupported expedition rule accepted");h.succeed();
   }
   @GameTest(template="empty") public static void expeditionSnapshotsRoundTripWithoutClientWorldData(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);complete(data,player,0,UUID.randomUUID(),11);
      var packet=new ResearchContractsSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),data.rows(player),"Stages");var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{ResearchContractsSnapshotPacket.encode(packet,buf);h.assertTrue(packet.equals(ResearchContractsSnapshotPacket.decode(buf)),"Stage objective/evidence lost on wire");}finally{buf.release();}h.succeed();
   }
   @GameTest(template="empty") public static void oldVersionSixCountersAndFutureDataArePreserved(GameTestHelper h){
      var player=UUID.randomUUID();var data=new ResearchContracts();data.accept(player,"practice",0);
      data.observe(player,ResearchLedger.Domain.CASTING,"spell_cast","test:a",1,1);var saved=data.save(new CompoundTag());saved.putInt("Version",6);
      var migrated=ResearchContracts.load(saved);h.assertTrue(migrated.rows(player).stream().filter(r->r.id().equals("practice")).findFirst().orElseThrow().progress()==1,"Version-six practice reset");
      var future=new CompoundTag();future.putInt("Version",999);future.putString("Unknown","keep");var readOnly=ResearchContracts.load(future);readOnly.accept(player,ID,0);
      h.assertTrue(readOnly.save(new CompoundTag()).equals(future),"Future storage overwritten");h.succeed();
   }
   @GameTest(template="empty") public static void mismatchedSiteObjectiveCannotPretendToBeSurveyStage(GameTestHelper h){
      var player=UUID.randomUUID();var level=h.getLevel();var data=ResearchContracts.get(level);data.accept(player,ID,level.getGameTime());data.accept(player,"fieldwork",level.getGameTime());
      var site=FieldResearchService.create(level,ResourceLocation.tryParse(step(0)),ResearchObjectiveType.CAST,ResourceLocation.tryParse("irons_spellbooks:fire"),h.absolutePos(BlockPos.ZERO),1,1000);
      FieldResearchService.contribute(level,site.id(),player,1);
      h.assertTrue(row(data,player).progress()==0 && data.rows(player).stream().filter(r->r.id().equals("fieldwork")).findFirst().orElseThrow().progress()==1,
         "Mismatched site became an expedition stage or broke ordinary fieldwork");h.succeed();
   }
   @GameTest(template="empty") public static void changedOrRemovedRulesPauseWithoutDroppingOrderedEvidence(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);var survey=UUID.randomUUID();complete(data,player,0,survey,11);var d=row(data,player).definition();
      var changed=new ResearchContracts.Definition(ID,d.title(),d.description(),3,d.objective(),"",2,100);
      data.observe(player,ResearchLedger.Domain.WORLD_OBSERVATION,"field_expedition_checkpoint",step(1),0,12,Map.of(ID,changed),UUID.randomUUID());
      var restored=ResearchContracts.load(data.save(new CompoundTag()));var paused=restored.rows(player,Map.of()).get(0);
      h.assertTrue(paused.progress()==1 && !paused.available(),"Changed/removed rules advanced or deleted chain");
      complete(restored,player,1,survey,13);complete(restored,player,1,UUID.randomUUID(),14);
      h.assertTrue(row(restored,player).progress()==2,"Restoring rules lost identity dedup or failed to resume");h.succeed();
   }
   @GameTest(template="empty") public static void nonExpiringAndCompletedSiteOperationsRemainAvailable(GameTestHelper h){
      var level=h.getLevel();var player=UUID.randomUUID();var site=FieldResearchService.create(level,ResearchObjectiveType.SURVEY,ResourceLocation.tryParse("irons_spellbooks:fire"),h.absolutePos(BlockPos.ZERO),2,0);
      h.assertTrue(FieldResearchService.active(level).stream().anyMatch(s->s.id().equals(site.id())) && FieldResearchService.setStage(level,site.id(),1)
         && FieldResearchService.contribute(level,site.id(),player,1)==1 && FieldResearchService.complete(level,site.id())
         && FieldResearchService.claimReward(level,site.id(),player) && !FieldResearchService.claimReward(level,site.id(),player),"Deadline repair changed non-expiring or completed reward semantics");h.succeed();
   }
   @GameTest(template="empty",timeoutTicks=80) public static void expiredSiteCannotReceiveLateProgressOrAppearActive(GameTestHelper h){
      boolean[] scheduled={false};h.onEachTick(()->{if(scheduled[0] || h.getLevel().getServer().getTickCount()%20!=3)return;scheduled[0]=true;
         var site=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.SURVEY,ResourceLocation.tryParse("irons_spellbooks:fire"),h.absolutePos(BlockPos.ZERO),1,1);
         h.runAfterDelay(2,()->{h.assertTrue(site.active(),"Fixture must test deadline gap before periodic sweep");
            h.assertTrue(FieldResearchService.active(h.getLevel()).stream().noneMatch(s->s.id().equals(site.id())),"Overdue site offered as active");
            h.assertTrue(FieldResearchService.contribute(h.getLevel(),site.id(),UUID.randomUUID(),1)==0 && site.status()==ResearchSiteStatus.EXPIRED && site.currentProgress()==0,"Late contribution completed expired site");h.succeed();});});
   }
   @GameTest(template="empty",timeoutTicks=80) public static void expiredSiteCannotBeCompletedOrStageEditedBeforeSweep(GameTestHelper h){
      boolean[] scheduled={false};h.onEachTick(()->{if(scheduled[0] || h.getLevel().getServer().getTickCount()%20!=3)return;scheduled[0]=true;
         var a=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.CAST,ResourceLocation.tryParse("irons_spellbooks:fire"),h.absolutePos(BlockPos.ZERO),2,1);
         var b=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.CAST,ResourceLocation.tryParse("irons_spellbooks:fire"),h.absolutePos(BlockPos.ZERO),2,1);
         h.runAfterDelay(2,()->{h.assertTrue(!FieldResearchService.complete(h.getLevel(),a.id()) && !FieldResearchService.setStage(h.getLevel(),b.id(),1)
            && a.status()==ResearchSiteStatus.EXPIRED && b.status()==ResearchSiteStatus.EXPIRED,"Operator mutation bypassed deadline");h.succeed();});});
   }
}
