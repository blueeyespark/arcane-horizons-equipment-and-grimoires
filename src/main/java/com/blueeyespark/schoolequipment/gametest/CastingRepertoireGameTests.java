package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.network.ResearchContractsSnapshotPacket;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.google.gson.JsonParser;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class CastingRepertoireGameTests {
   private static final String ID="school_equipment_complements:casting_repertoire";
   private static ResearchContracts.Row row(ResearchContracts data,UUID player){return data.rows(player).stream().filter(r->r.id().equals(ID)).findFirst().orElseThrow();}
   private static ResearchContracts accepted(UUID player){var data=new ResearchContracts();data.accept(player,ID,10);return data;}
   private static List<ResearchContracts.Definition> cast(ResearchContracts data,UUID player,String spell,long tick){
      return data.observe(player,ResearchLedger.Domain.CASTING,"native_spell_cast",spell,1,tick);
   }
   @GameTest(template="empty") public static void repertoireCountsDistinctIronAndNativeSuccesses(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);
      data.observe(player,ResearchLedger.Domain.CASTING,"spell_cast","irons_spellbooks:firebolt",1,11);
      cast(data,player,"wizardry:heal",12);
      data.observe(player,ResearchLedger.Domain.DISCOVERY,"spell_discovered","irons_spellbooks:gust",1,13);
      h.assertTrue(row(data,player).progress()==3,"Verified mixed-provider casts did not complete repertoire");h.succeed();
   }
   @GameTest(template="empty") public static void repetitionsAndCrossCallbackDiscoveryCannotInflateVariety(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);cast(data,player,"test:spell",11);
      data.observe(player,ResearchLedger.Domain.DISCOVERY,"spell_discovered","test:spell",1,11);
      cast(data,player,"test:spell",12);cast(data,player,"test:spell",100);
      h.assertTrue(row(data,player).progress()==1,"Repeated spell became distinct evidence");h.succeed();
   }
   @GameTest(template="empty") public static void attemptsBulkAndBookkeepingDoNotCount(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);
      for(int amount:new int[]{-1,0,2,Integer.MAX_VALUE})data.observe(player,ResearchLedger.Domain.CASTING,"native_spell_cast","test:a",amount,11);
      data.observe(player,ResearchLedger.Domain.DISCOVERY,"spell_discovered","test:b",0,12);
      data.observe(player,ResearchLedger.Domain.EXTERNAL,"native_spell_cast","test:c",1,13);
      data.observe(player,ResearchLedger.Domain.CASTING,"field_research_contribution","test:d",1,14);
      data.observe(player,ResearchLedger.Domain.CASTING,"spell_attempt","test:e",1,15);
      h.assertTrue(row(data,player).progress()==0,"Non-success evidence counted");h.succeed();
   }
   @GameTest(template="empty") public static void acceptanceAndMonotonicEvidenceAreRequired(GameTestHelper h){
      var player=UUID.randomUUID();var data=new ResearchContracts();cast(data,player,"test:a",1);data.accept(player,ID,10);
      cast(data,player,"test:b",9);cast(data,player,"test:c",12);cast(data,player,"test:d",11);
      h.assertTrue(row(data,player).progress()==1,"Old history or backward evidence counted");h.succeed();
   }
   @GameTest(template="empty") public static void varietyDedupSurvivesReloadAndNamespaceIsSignificant(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);cast(data,player,"one:spell",11);
      data=ResearchContracts.load(data.save(new CompoundTag()));cast(data,player,"one:spell",12);cast(data,player,"two:spell",13);
      h.assertTrue(row(data,player).progress()==2,"Reload lost exact namespaced distinct evidence");h.succeed();
   }
   @GameTest(template="empty") public static void completionNotifiesOnceAndDoesNotReset(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);cast(data,player,"test:a",11);cast(data,player,"test:b",12);
      h.assertTrue(cast(data,player,"test:c",13).size()==1 && cast(data,player,"test:d",14).isEmpty(),"Completion transition repeated");
      data.accept(player,ID,15);h.assertTrue(row(data,player).progress()==3,"Repeated acceptance reset completion");h.succeed();
   }
   @GameTest(template="empty") public static void repertoireDoesNotChangeIronOnlyPracticeRules(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);data.accept(player,"practice",10);cast(data,player,"test:a",11);
      h.assertTrue(data.rows(player).stream().filter(r->r.id().equals("practice")).findFirst().orElseThrow().progress()==0
         && row(data,player).progress()==1,"Native evidence was awarded Iron practice");h.succeed();
   }
   @GameTest(template="empty") public static void distinctRulesRejectImpossibleExactTargets(GameTestHelper h){
      boolean rejected=false;try{new ResearchContracts.Definition("test:bad","Bad","Impossible",2,ResearchContracts.Objective.CAST_VARIETY,"test:spell",1);}
      catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"One exact spell could require multiple distinct identities");h.succeed();
   }
   @GameTest(template="empty") public static void datapacksCanDefineExactSingleSpellExercise(GameTestHelper h){
      var d=ResearchContractDefinitions.parse(ResourceLocation.tryParse("test:exercise"),JsonParser.parseString(
         "{\"title\":\"Exercise\",\"description\":\"Cast the spell\",\"objective\":\"cast_variety\",\"target\":1,\"subject\":\"test:a\"}").getAsJsonObject());
      var catalog=Map.of(d.id(),d);var player=UUID.randomUUID();var data=new ResearchContracts();data.accept(player,d.id(),10,catalog);
      data.observe(player,ResearchLedger.Domain.CASTING,"native_spell_cast","test:b",1,11,catalog);
      h.assertTrue(data.rows(player,catalog).get(0).progress()==0,"Exact filter ignored");
      data.observe(player,ResearchLedger.Domain.CASTING,"native_spell_cast","test:a",1,12,catalog);
      h.assertTrue(data.rows(player,catalog).get(0).progress()==1,"Matching exact exercise failed");h.succeed();
   }
   @GameTest(template="empty") public static void completedRepertoireRewardIsWorldOwnedAndOneTime(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);for(int i=0;i<3;i++)cast(data,player,"test:spell_"+i,11+i);
      var d=row(data,player).definition();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      h.assertTrue(data.claim(player,ID,d.ruleToken(),book,ResearchContractDefinitions.INSTANCE.all()).paid()==30,"Explicit reward failed");
      data=ResearchContracts.load(data.save(new CompoundTag()));
      h.assertTrue(data.claim(player,ID,d.ruleToken(),book.copy(),ResearchContractDefinitions.INSTANCE.all()).paid()==0
         && row(data,player).claimed() && row(data,UUID.randomUUID()).progress()==0,"Copy/reload/other player bypassed ownership");h.succeed();
   }
   @GameTest(template="empty") public static void versionFiveProgressMigratesWithoutReset(GameTestHelper h){
      var player=UUID.randomUUID();var data=new ResearchContracts();data.accept(player,"practice",10);
      data.observe(player,ResearchLedger.Domain.CASTING,"spell_cast","test:a",1,11);
      var tag=data.save(new CompoundTag());tag.putInt("Version",5);var restored=ResearchContracts.load(tag);
      h.assertTrue(restored.rows(player).stream().filter(r->r.id().equals("practice")).findFirst().orElseThrow().progress()==1
         && restored.save(new CompoundTag()).getInt("Version")==8,"Existing progress reset in migration");h.succeed();
   }
   @GameTest(template="empty") public static void repertoirePacketAndExactCorrelationRoundTrip(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);cast(data,player,"test:a",11);var book=UUID.randomUUID();var request=UUID.randomUUID();
      var packet=new ResearchContractsSnapshotPacket(book,request,data.rows(player),"Observed");var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{ResearchContractsSnapshotPacket.encode(packet,buf);h.assertTrue(packet.equals(ResearchContractsSnapshotPacket.decode(buf)),"New objective/evidence lost on wire");}
      finally{buf.release();}
      h.assertTrue(packet.matches(book,request) && !packet.matches(book,null) && !packet.matches(UUID.randomUUID(),request)
         && !packet.matches(book,UUID.randomUUID()),"Unsolicited, expired or wrong-book response matched");h.succeed();
   }
   @GameTest(template="empty") public static void forgedCountDoesNotReplaceRetainedDistinctEvidence(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);cast(data,player,"test:a",11);var tag=data.save(new CompoundTag());
      tag.getList("Players",Tag.TAG_COMPOUND).getCompound(0).getList("Contracts",Tag.TAG_COMPOUND).getCompound(0).putInt("Count",3);
      h.assertTrue(row(ResearchContracts.load(tag),player).progress()==1,"Saved scalar counter bypassed retained distinct evidence");h.succeed();
   }
   @GameTest(template="empty") public static void shippedExerciseLoadsThroughRealDatapackListener(GameTestHelper h){
      var d=ResearchContracts.definition(ID);
      h.assertTrue(d!=null && d.objective()==ResearchContracts.Objective.CAST_VARIETY && d.target()==3 && d.insightReward()==30,
         "Shipped exercise did not load through server resource reload");h.succeed();
   }
   @GameTest(template="empty") public static void realLedgerHookCountsNativeSuccessWithoutReplayingOldHistory(GameTestHelper h){
      var player=net.minecraftforge.common.util.FakePlayerFactory.get(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"RepertoireTest"));
      ResearchLedger.record(player,ResearchLedger.Domain.CASTING,"native_spell_cast",ResourceLocation.tryParse("test:old"),1,"Fixture success");
      var data=ResearchContracts.get(h.getLevel());data.accept(player.getUUID(),ID,h.getLevel().getGameTime());
      h.assertTrue(row(data,player.getUUID()).progress()==0,"Acceptance replayed ledger history");
      ResearchLedger.record(player,ResearchLedger.Domain.CASTING,"native_spell_cast",ResourceLocation.tryParse("test:new"),1,"Fixture success");
      h.assertTrue(row(data,player.getUUID()).progress()==1,"Actual ledger hook failed to forward native success");h.succeed();
   }
   @GameTest(template="empty") public static void removedAndChangedExerciseRetainsEvidenceUntilOriginalRulesReturn(GameTestHelper h){
      var player=UUID.randomUUID();var data=accepted(player);cast(data,player,"test:a",11);var d=row(data,player).definition();
      var changed=new ResearchContracts.Definition(ID,d.title(),d.description(),2,d.objective(),d.subject(),2,d.insightReward());
      data.observe(player,ResearchLedger.Domain.CASTING,"native_spell_cast","test:b",1,12,Map.of(ID,changed));
      var restored=ResearchContracts.load(data.save(new CompoundTag()));var paused=restored.rows(player,Map.of()).get(0);
      h.assertTrue(paused.progress()==1 && !paused.available(),"Removed/changed definition reinterpreted or deleted evidence");
      cast(restored,player,"test:a",13);cast(restored,player,"test:b",14);
      h.assertTrue(row(restored,player).progress()==2,"Restoring rules lost distinct evidence or could not resume");h.succeed();
   }
}
