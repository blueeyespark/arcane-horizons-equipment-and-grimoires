package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ResearchContractsGameTests {
   private static int count(ResearchContracts data,UUID id,String key){return data.rows(id).stream().filter(r->r.id().equals(key)).findFirst().orElseThrow().progress();}
   private static void cast(ResearchContracts data,UUID id,long tick){data.observe(id,ResearchLedger.Domain.CASTING,"spell_cast","irons_spellbooks:firebolt",1,tick);}
   @GameTest(template="empty") public static void unacceptedEvidenceNeverBecomesProgress(GameTestHelper h){
      var data=new ResearchContracts();var id=UUID.randomUUID();cast(data,id,1);data.accept(id,"practice",5);
      h.assertTrue(count(data,id,"practice")==0,"Old evidence replayed at acceptance");cast(data,id,4);
      h.assertTrue(count(data,id,"practice")==0,"Pre-acceptance timestamp counted");h.succeed();
   }
   @GameTest(template="empty") public static void verifiedCastsCountButFailedAndExternalAttemptsDoNot(GameTestHelper h){
      var data=new ResearchContracts();var id=UUID.randomUUID();data.accept(id,"practice",0);cast(data,id,1);
      data.observe(id,ResearchLedger.Domain.CASTING,"spell_cast","test:spell",0,2);
      data.observe(id,ResearchLedger.Domain.CASTING,"spell_cast","test:spell",20,3);
      data.observe(id,ResearchLedger.Domain.EXTERNAL,"spell_cast","test:spell",1,4);
      h.assertTrue(count(data,id,"practice")==1,"Unverified/bulk/external event counted");h.succeed();
   }
   @GameTest(template="empty") public static void duplicateAcceptAndSameTickEventCannotResetOrDoubleCount(GameTestHelper h){
      var data=new ResearchContracts();var id=UUID.randomUUID();data.accept(id,"practice",0);cast(data,id,1);cast(data,id,1);data.accept(id,"practice",2);
      h.assertTrue(count(data,id,"practice")==1,"Repeated request reset or duplicated progress");h.succeed();
   }
   @GameTest(template="empty") public static void discoveriesRequireDistinctPostAcceptanceSpellIds(GameTestHelper h){
      var data=new ResearchContracts();var id=UUID.randomUUID();data.accept(id,"discoveries",0);
      data.observe(id,ResearchLedger.Domain.DISCOVERY,"spell_discovered","test:a",0,1);
      data.observe(id,ResearchLedger.Domain.DISCOVERY,"spell_discovered","test:a",0,2);
      data.observe(id,ResearchLedger.Domain.DISCOVERY,"spell_discovered","test:b",1,3);
      h.assertTrue(count(data,id,"discoveries")==2,"Duplicate discovery counted or valid observation omitted");h.succeed();
   }
   @GameTest(template="empty") public static void zeroRewardFieldCompletionStillCountsButContributionDoesNot(GameTestHelper h){
      var data=new ResearchContracts();var id=UUID.randomUUID();data.accept(id,"fieldwork",0);
      data.observe(id,ResearchLedger.Domain.WORLD_OBSERVATION,"field_research_contribution","test:site",10,1);
      h.assertTrue(count(data,id,"fieldwork")==0,"Contribution was mistaken for completion");
      data.observe(id,ResearchLedger.Domain.WORLD_OBSERVATION,"field_research_completed","test:site",0,2,ResearchContractDefinitions.INSTANCE.all(),UUID.randomUUID());
      h.assertTrue(count(data,id,"fieldwork")==1,"Completion incorrectly depended on payout");h.succeed();
   }
   @GameTest(template="empty") public static void playerOwnedRecordsCannotBeTransferredByBookCopy(GameTestHelper h){
      var data=new ResearchContracts();var owner=UUID.randomUUID();var other=UUID.randomUUID();data.accept(owner,"practice",0);cast(data,owner,1);
      h.assertTrue(count(data,owner,"practice")==1 && data.rows(other).stream().noneMatch(ResearchContracts.Row::active),"Progress crossed player identities");h.succeed();
   }
   @GameTest(template="empty") public static void contractProgressSurvivesWorldDataRoundTrip(GameTestHelper h){
      var data=new ResearchContracts();var id=UUID.randomUUID();data.accept(id,"discoveries",0);
      data.observe(id,ResearchLedger.Domain.DISCOVERY,"spell_discovered","test:a",1,1);
      var restored=ResearchContracts.load(data.save(new CompoundTag()));
      restored.observe(id,ResearchLedger.Domain.DISCOVERY,"spell_discovered","test:a",1,2);
      h.assertTrue(restored.rows(id).equals(data.rows(id)),"Reload lost discovery deduplication or ownership");h.succeed();
   }
   @GameTest(template="empty") public static void completionIsBoundedAndRepeatedAcceptanceCannotRestartIt(GameTestHelper h){
      var data=new ResearchContracts();var id=UUID.randomUUID();data.accept(id,"practice",0);for(int i=1;i<=30;i++)cast(data,id,i);
      data.accept(id,"practice",31);h.assertTrue(count(data,id,"practice")==10,"Completed contract overflowed or restarted");h.succeed();
   }
   @GameTest(template="empty") public static void futureWorldDataIsPreservedWithoutEdits(GameTestHelper h){
      var root=new CompoundTag();root.putInt("Version",999);root.putString("Future","preserve me");var data=ResearchContracts.load(root);var id=UUID.randomUUID();
      data.accept(id,"practice",0);cast(data,id,1);h.assertTrue(data.save(new CompoundTag()).equals(root),"Future contract data overwritten");h.succeed();
   }
   @GameTest(template="empty") public static void contractPacketsPreserveCorrelationAndProgress(GameTestHelper h){
      var request=new ManageResearchContractsPacket(UUID.randomUUID(),UUID.randomUUID(),"practice");var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{ManageResearchContractsPacket.encode(request,buf);h.assertTrue(request.equals(ManageResearchContractsPacket.decode(buf)),"Contract request changed");buf.clear();
         var data=new ResearchContracts();var id=UUID.randomUUID();data.accept(id,"practice",0);cast(data,id,1);
         var response=new ResearchContractsSnapshotPacket(request.bookId(),request.requestId(),data.rows(id),"Observed");
         ResearchContractsSnapshotPacket.encode(response,buf);h.assertTrue(response.equals(ResearchContractsSnapshotPacket.decode(buf)),"Contract response changed");
      }finally{buf.release();}h.succeed();
   }
   @GameTest(template="empty") public static void unknownContractsAndMalformedSubjectsCannotChangeRecords(GameTestHelper h){
      var data=new ResearchContracts();var id=UUID.randomUUID();var before=data.save(new CompoundTag());data.accept(id,"unknown",0);
      h.assertTrue(before.equals(data.save(new CompoundTag())),"Unknown acceptance changed world data");data.accept(id,"practice",0);
      data.observe(id,ResearchLedger.Domain.CASTING,"spell_cast","bad id!",1,1);
      h.assertTrue(count(data,id,"practice")==0,"Malformed subject counted");h.succeed();
   }
   @GameTest(template="empty") public static void realLedgerEventsAdvanceWorldOwnedContracts(GameTestHelper h){
      var id=UUID.randomUUID();var player=net.minecraftforge.common.util.FakePlayerFactory.get(h.getLevel(),new com.mojang.authlib.GameProfile(id,"ContractTest"));
      var data=ResearchContracts.get(h.getLevel());data.accept(id,"practice",h.getLevel().getGameTime());
      ResearchLedger.record(player,ResearchLedger.Domain.CASTING,"spell_cast",net.minecraft.resources.ResourceLocation.tryParse("irons_spellbooks:firebolt"),1,"Verified test fixture");
      h.assertTrue(count(data,id,"practice")==1 && data==ResearchContracts.get(h.getLevel().getServer().overworld()),"Ledger hook or overworld ownership failed");h.succeed();
   }
   @GameTest(template="empty") public static void storageLimitRejectsNewOwnersWithoutEvictingExistingProgress(GameTestHelper h){
      var data=new ResearchContracts();var first=UUID.randomUUID();data.accept(first,"practice",0);cast(data,first,1);
      for(int i=1;i<ResearchContracts.MAX_PLAYERS;i++)data.accept(UUID.randomUUID(),"practice",0);
      var extra=UUID.randomUUID();data.accept(extra,"practice",0);
      h.assertTrue(count(data,first,"practice")==1 && data.rows(extra).stream().noneMatch(ResearchContracts.Row::active),"Capacity evicted ownership or admitted overflow");h.succeed();
   }
}
