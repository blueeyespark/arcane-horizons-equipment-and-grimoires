package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.network.*;
import com.google.gson.JsonParser;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ContractRewardGameTests {
   private static ResearchContracts.Definition rule(int reward){return new ResearchContracts.Definition("test:award","Research Award","Craft two observed items",2,ResearchContracts.Objective.CRAFTED_ITEMS,"test:wand",1,reward);}
   private static Map<String,ResearchContracts.Definition> catalog(ResearchContracts.Definition d){return Map.of(d.id(),d);}
   private static ItemStack book(){var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.root(book);return book;}
   private static ResearchContracts complete(UUID player,ResearchContracts.Definition d){var data=new ResearchContracts();data.accept(player,d.id(),0,catalog(d));data.observe(player,ResearchLedger.Domain.CRAFTING,"item_crafted","test:wand",2,1,catalog(d));return data;}
   private static ResearchContracts.Claim claim(ResearchContracts data,UUID player,ResearchContracts.Definition d,ItemStack book){return data.claim(player,d.id(),d.ruleToken(),book,catalog(d));}

   @GameTest(template="empty") public static void rewardPaysOnceAndRecordsInsightHistory(GameTestHelper h){
      var player=UUID.randomUUID();var d=rule(75);var data=complete(player,d);var book=book();var bookId=GrimoireData.bookId(book);
      h.assertTrue(GrimoireData.insight(book)==0,"Completion itself paid before claiming");
      h.assertTrue(claim(data,player,d,book).paid()==75 && GrimoireData.insight(book)==75 && GrimoireData.revision(book)==1,"Full reward or book revision missing");
      h.assertTrue(GrimoireData.hasPersistentBookId(book) && GrimoireData.bookId(book).equals(bookId),"Claim changed legacy book identity");
      h.assertTrue(claim(data,player,d,book).paid()==0 && GrimoireData.insight(book)==75 && data.rows(player,catalog(d)).get(0).claimed(),"Repeated claim paid twice");
      h.assertTrue(GrimoireData.root(book).getList("InsightHistory",Tag.TAG_COMPOUND).size()>0,"Reward missing from Insight journal");h.succeed();
   }
   @GameTest(template="empty") public static void copiedAndReplacementBooksCannotResetClaimsAfterReload(GameTestHelper h){
      var player=UUID.randomUUID();var d=rule(75);var data=complete(player,d);var original=book();var before=original.copy();claim(data,player,d,original);
      var restored=ResearchContracts.load(data.save(new CompoundTag()));
      h.assertTrue(claim(restored,player,d,before).paid()==0 && claim(restored,player,d,book()).paid()==0,"Copy/new book bypassed player/world claim");h.succeed();
   }
   @GameTest(template="empty") public static void claimsCannotUseAnotherPlayersCompletion(GameTestHelper h){
      var owner=UUID.randomUUID();var d=rule(75);var data=complete(owner,d);var book=book();
      h.assertTrue(claim(data,UUID.randomUUID(),d,book).paid()==0 && GrimoireData.insight(book)==0,"Foreign completion paid");
      h.assertTrue(claim(data,owner,d,book).paid()==75,"Owner could not claim afterwards");h.succeed();
   }
   @GameTest(template="empty") public static void incompleteAndLegacyNoRewardContractsDoNotPay(GameTestHelper h){
      var player=UUID.randomUUID();var d=rule(75);var data=new ResearchContracts();data.accept(player,d.id(),0,catalog(d));
      h.assertTrue(claim(data,player,d,book()).paid()==0,"Incomplete objective paid");var zero=rule(0);
      h.assertTrue(claim(complete(player,zero),player,zero,book()).paid()==0,"Record-only objective paid");h.succeed();
   }
   @GameTest(template="empty") public static void changedOrMissingRewardRulesPauseClaims(GameTestHelper h){
      var player=UUID.randomUUID();var d=rule(75);var data=complete(player,d);var book=book();var changed=rule(100);
      h.assertTrue(!d.ruleToken().equals(changed.ruleToken()) && !d.sameRules(changed),"Reward omitted from rule identity");
      h.assertTrue(claim(data,player,changed,book).paid()==0 && data.claim(player,d.id(),d.ruleToken(),book,Map.of()).paid()==0,"Reload changed accepted reward");
      h.assertTrue(data.claim(player,d.id(),"stale",book,catalog(d)).paid()==0 && claim(data,player,d,book).paid()==75,"Bad token consumed claim or matching rules could not resume");h.succeed();
   }
   @GameTest(template="empty") public static void cappedBalanceRetainsWholeRewardForLater(GameTestHelper h){
      var player=UUID.randomUUID();var d=rule(75);var data=complete(player,d);var book=book();GrimoireData.addInsight(book,Integer.MAX_VALUE-74);var original=book.save(new CompoundTag());
      h.assertTrue(claim(data,player,d,book).paid()==0 && book.save(new CompoundTag()).equals(original) && !data.rows(player,catalog(d)).get(0).claimed(),"Full balance lost or partially paid reward");
      GrimoireData.spendInsight(book,1);h.assertTrue(claim(data,player,d,book).paid()==75 && GrimoireData.insight(book)==Integer.MAX_VALUE,"Exact capacity reward failed");h.succeed();
   }
   @GameTest(template="empty") public static void invalidFutureAndStackedBooksRetainClaims(GameTestHelper h){
      var player=UUID.randomUUID();var d=rule(75);var data=complete(player,d);
      var future=book();GrimoireData.root(future).putInt("Format",999);var original=future.save(new CompoundTag());
      h.assertTrue(claim(data,player,d,future).paid()==0 && future.save(new CompoundTag()).equals(original),"Future book modified");
      var stacked=book();stacked.setCount(2);h.assertTrue(claim(data,player,d,stacked).paid()==0 && claim(data,player,d,new ItemStack(Items.BOOK)).paid()==0,"Wrong/stacked book paid");
      h.assertTrue(claim(data,player,d,book()).paid()==75,"Rejected recipient consumed reward");h.succeed();
   }
   @GameTest(template="empty") public static void newerWorldDataRemainsReadOnlyDuringClaim(GameTestHelper h){
      var root=new CompoundTag();root.putInt("Version",999);root.putString("Future","preserve");var data=ResearchContracts.load(root);var d=rule(75);var book=book();
      h.assertTrue(claim(data,UUID.randomUUID(),d,book).paid()==0 && data.save(new CompoundTag()).equals(root) && GrimoireData.insight(book)==0,"Future world state changed");h.succeed();
   }
   @GameTest(template="empty") public static void oldFormatsCannotRetroactivelyGainRewards(GameTestHelper h){
      var player=UUID.randomUUID();var d=rule(75);var saved=complete(player,d).save(new CompoundTag());saved.putInt("Version",3);
      var data=ResearchContracts.load(saved);var row=data.rows(player,catalog(d)).get(0);
      h.assertTrue(row.definition().insightReward()==0 && row.progress()==2 && !row.available() && claim(data,player,d,book()).paid()==0,"Migration retroactively granted reward");h.succeed();
   }
   @GameTest(template="empty") public static void rewardMetadataAndClaimActionRoundTrip(GameTestHelper h){
      var player=UUID.randomUUID();var d=rule(75);var data=complete(player,d);claim(data,player,d,book());
      var packet=new ResearchContractsSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),data.rows(player,catalog(d)),"Claimed");var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{ResearchContractsSnapshotPacket.encode(packet,buf);h.assertTrue(packet.equals(ResearchContractsSnapshotPacket.decode(buf)),"Reward state lost on wire");buf.clear();
         var request=new ManageResearchContractsPacket(packet.bookId(),packet.requestId(),d.id(),d.ruleToken(),true);ManageResearchContractsPacket.encode(request,buf);
         h.assertTrue(request.equals(ManageResearchContractsPacket.decode(buf)),"Claim action lost on wire");}finally{buf.release();}h.succeed();
   }
   @GameTest(template="empty") public static void rewardParserRejectsFractionalNegativeAndOversizedAwards(GameTestHelper h){
      var json=JsonParser.parseString("{\"title\":\"Award\",\"description\":\"Craft\",\"objective\":\"crafted_items\",\"target\":2}").getAsJsonObject();
      for(String value:List.of("-1","1.5","1001","2147483648")){json.add("insight_reward",JsonParser.parseString(value));boolean rejected=false;
         try{ResearchContractDefinitions.parse(ResourceLocation.tryParse("test:award"),json);}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid reward accepted: "+value);}
      json.addProperty("insight_reward",75);h.assertTrue(ResearchContractDefinitions.parse(ResourceLocation.tryParse("test:award"),json).insightReward()==75,"Valid reward rejected");h.succeed();
   }
   @GameTest(template="empty") public static void shippedAwardsLoadWithSmallOneTimeRewards(GameTestHelper h){
      var all=ResearchContractDefinitions.INSTANCE.all();
      h.assertTrue(all.get("school_equipment_complements:practical_research_award").insightReward()==75
         && all.get("school_equipment_complements:equipment_research_award").insightReward()==50
         && all.get("school_equipment_complements:field_research_award").insightReward()==100,"Shipped reward definitions missing");h.succeed();
   }
}
