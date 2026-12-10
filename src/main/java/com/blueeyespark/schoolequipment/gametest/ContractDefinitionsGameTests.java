package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.network.*;
import com.google.gson.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ContractDefinitionsGameTests {
   private static ResearchContracts.Definition custom(int target,int revision){return new ResearchContracts.Definition("test:craft","Crafting","Observed crafting only",target,ResearchContracts.Objective.CRAFTED_ITEMS,"test:wand",revision);}
   private static Map<String,ResearchContracts.Definition> catalog(ResearchContracts.Definition d){return Map.of(d.id(),d);}
   private static int count(ResearchContracts data,UUID owner,ResearchContracts.Definition d){return data.rows(owner,catalog(d)).get(0).progress();}
   private static void craft(ResearchContracts data,UUID owner,ResearchContracts.Definition d,int amount,long tick){data.observe(owner,ResearchLedger.Domain.CRAFTING,"item_crafted","test:wand",amount,tick,catalog(d));}
   @GameTest(template="empty") public static void datapackParserValidatesRulesAndRejectsFractionalTargets(GameTestHelper h){
      var json=JsonParser.parseString("{\"title\":\"Craft\",\"description\":\"Observed items\",\"objective\":\"crafted_items\",\"target\":3,\"subject\":\"test:wand\"}").getAsJsonObject();
      var parsed=ResearchContractDefinitions.parse(ResourceLocation.tryParse("test:craft"),json);
      h.assertTrue(parsed.target()==3 && parsed.subject().equals("test:wand"),"Valid datapack rule rejected");
      for(String bad:List.of("0","65","1.5","2147483648")){json.add("target",JsonParser.parseString(bad));boolean rejected=false;
         try{ResearchContractDefinitions.parse(ResourceLocation.tryParse("test:craft"),json);}catch(RuntimeException expected){rejected=true;}
         h.assertTrue(rejected,"Invalid target accepted: "+bad);}
      json.addProperty("target",3);json.addProperty("objective","discoveries");boolean impossibleRejected=false;
      try{ResearchContractDefinitions.parse(ResourceLocation.tryParse("test:discovery"),json);}catch(IllegalArgumentException expected){impossibleRejected=true;}
      h.assertTrue(impossibleRejected,"Impossible distinct-discovery target accepted for one exact subject");h.succeed();
   }
   @GameTest(template="empty") public static void unsupportedRewardFieldsAreNotSilentlyIgnored(GameTestHelper h){
      var json=JsonParser.parseString("{\"title\":\"Craft\",\"description\":\"Items\",\"objective\":\"crafted_items\",\"target\":3,\"reward\":100}").getAsJsonObject();boolean rejected=false;
      try{ResearchContractDefinitions.parse(ResourceLocation.tryParse("test:craft"),json);}catch(IllegalArgumentException expected){rejected=true;}
      h.assertTrue(rejected,"Unsupported reward was silently presented as supported");h.succeed();
   }
   @GameTest(template="empty") public static void craftingMatchesExactSubjectsAndCountsSameTickOutputs(GameTestHelper h){
      var data=new ResearchContracts();var id=UUID.randomUUID();var d=custom(6,1);data.accept(id,d.id(),0,catalog(d));
      data.observe(id,ResearchLedger.Domain.CRAFTING,"item_crafted","test:other",3,1,catalog(d));
      craft(data,id,d,2,2);craft(data,id,d,3,2);
      h.assertTrue(count(data,id,d)==5,"Wrong subject counted or legitimate same-tick crafting lost");h.succeed();
   }
   @GameTest(template="empty") public static void changedDefinitionPausesWithoutReinterpretingAcceptedProgress(GameTestHelper h){
      var data=new ResearchContracts();var id=UUID.randomUUID();var old=custom(6,1);var changed=custom(2,2);data.accept(id,old.id(),0,catalog(old));craft(data,id,old,1,1);
      craft(data,id,changed,1,2);var row=data.rows(id,catalog(changed)).get(0);
      h.assertTrue(!row.available() && row.definition().equals(old) && row.progress()==1,"Reload changed accepted rules or progress");
      craft(data,id,old,1,3);h.assertTrue(count(data,id,old)==2,"Restoring accepted rules did not resume progress");h.succeed();
   }
   @GameTest(template="empty") public static void removedContractSurvivesSaveReloadAsUnavailable(GameTestHelper h){
      var data=new ResearchContracts();var id=UUID.randomUUID();var d=custom(6,1);data.accept(id,d.id(),0,catalog(d));craft(data,id,d,2,1);
      var restored=ResearchContracts.load(data.save(new CompoundTag()));var row=restored.rows(id,Map.of()).get(0);
      h.assertTrue(!row.available() && row.active() && row.progress()==2 && row.definition().equals(d),"Removed datapack record was dropped or rewritten");h.succeed();
   }
   @GameTest(template="empty") public static void cosmeticChangesDoNotPauseSemanticRules(GameTestHelper h){
      var old=custom(6,1);var renamed=new ResearchContracts.Definition(old.id(),"New title","New wording",6,old.objective(),old.subject(),1);
      h.assertTrue(old.sameRules(renamed) && old.ruleToken().equals(renamed.ruleToken()) && !old.ruleToken().equals(custom(5,1).ruleToken()),"Rule token confused text and semantic changes");h.succeed();
   }
   @GameTest(template="empty") public static void legacyVersionOneContractsMigrateWithOriginalBuiltinRules(GameTestHelper h){
      var id=UUID.randomUUID();var root=new CompoundTag();root.putInt("Version",1);var owners=new ListTag();var owner=new CompoundTag();owner.putUUID("Player",id);
      var entries=new ListTag();var entry=new CompoundTag();entry.putString("Id","practice");entry.putInt("Count",4);entry.putLong("AcceptedAt",0);entry.putLong("Tick",1);entries.add(entry);
      owner.put("Contracts",entries);owners.add(owner);root.put("Players",owners);var data=ResearchContracts.load(root);
      var row=data.rows(id).stream().filter(r->r.id().equals("practice")).findFirst().orElseThrow();
      h.assertTrue(row.progress()==4 && row.definition().target()==10 && data.save(new CompoundTag()).getInt("Version")==8,"Legacy completion history changed during migration");h.succeed();
   }
   @GameTest(template="empty") public static void customContractMetadataRoundTripsWithoutClientDatapack(GameTestHelper h){
      var row=new ResearchContracts.Row(custom(6,1),true,2,false);var packet=new ResearchContractsSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),List.of(row),"Paused");
      var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{ResearchContractsSnapshotPacket.encode(packet,buf);
         h.assertTrue(packet.equals(ResearchContractsSnapshotPacket.decode(buf)),"Custom/removed rules required client catalog or lost metadata");}finally{buf.release();}h.succeed();
   }
   @GameTest(template="empty") public static void shippedDatapackContractLoadsThroughRealReloadListener(GameTestHelper h){
      var d=ResearchContracts.definition("school_equipment_complements:arcane_fabrication");
      h.assertTrue(d!=null && d.objective()==ResearchContracts.Objective.CRAFTED_ITEMS && d.target()==3,"Shipped datapack contract missing after reload");h.succeed();
   }
}
