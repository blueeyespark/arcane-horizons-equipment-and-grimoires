package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.research.*;
import com.google.gson.JsonParser;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class TrialResearchIntegrationGameTests{
   private static ResourceLocation id(String value){return ResourceLocation.tryParse(value);}
   private static ResearchContracts.Definition rule(PracticalTrials.Kind kind){return new ResearchContracts.Definition("test:"+kind.name().toLowerCase(Locale.ROOT),"Trial citation","Cite retained complete trial proof",1,ResearchContracts.Objective.PRACTICAL_TRIAL,PracticalTrialCitation.subject(kind),1,35);}
   private static Map<String,ResearchContracts.Definition> catalog(ResearchContracts.Definition d){return Map.of(d.id(),d);}
   private static PracticalTrials complete(UUID owner){
      var trials=new PracticalTrials();trials.accept(owner,0,10);
      int tick=11;for(String type:List.of("minecraft:zombie","minecraft:skeleton","minecraft:spider"))trials.recordDefeat(owner,new PracticalTrials.Proof(UUID.randomUUID(),id(type),id("irons_spellbooks:firebolt"),tick++));return trials;
   }
   private static int count(ResearchContracts data,UUID owner,ResearchContracts.Definition d){return data.rows(owner,catalog(d)).get(0).progress();}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid citation rule or proof accepted");}
   @GameTest(template="empty") public static void trialCitationUsesOnlyMatchingOwnersCompleteTrialAndAllowsRetainedProof(GameTestHelper h){
      var owner=UUID.randomUUID();var other=UUID.randomUUID();var d=rule(PracticalTrials.Kind.MARKSMAN);var data=new ResearchContracts();data.accept(owner,d.id(),100,catalog(d));
      h.assertTrue(data.reviewTrials(owner,complete(owner),complete(other),101,catalog(d)).isEmpty()&&count(data,owner,d)==0,"Other owner or wrong trial proved Marksman");
      var source=complete(owner);h.assertTrue(data.reviewTrials(owner,new PracticalTrials(),source,102,catalog(d)).size()==1&&count(data,owner,d)==1,"Retained completed Marksman proof could not be cited after accepting");
      var saved=data.save(new CompoundTag());h.assertTrue(data.reviewTrials(owner,null,source,103,catalog(d)).isEmpty()&&saved.equals(data.save(new CompoundTag())),"Repeated review replayed completion or rewrote citation");h.succeed();
   }
   @GameTest(template="empty") public static void trialCitationRejectsCastCallbacksPartialAndUnsupportedTrialData(GameTestHelper h){
      var owner=UUID.randomUUID();var d=rule(PracticalTrials.Kind.FINISHER);var data=new ResearchContracts();data.accept(owner,d.id(),0,catalog(d));
      for(String action:List.of("spell_cast","practical_trial_cited","native_spell_cast"))data.observe(owner,ResearchLedger.Domain.CASTING,action,d.subject(),1,20,catalog(d));
      data.observe(owner,ResearchLedger.Domain.WORLD_OBSERVATION,"practical_trial_cited",d.subject(),1,20,catalog(d));
      var partial=new PracticalTrials();partial.accept(owner,0,0);partial.recordDefeat(owner,new PracticalTrials.Proof(UUID.randomUUID(),id("minecraft:zombie"),id("irons_spellbooks:firebolt"),1));
      var future=new CompoundTag();future.putInt("Version",999);var unsupported=PracticalTrials.load(future);
      data.reviewTrials(owner,partial,complete(owner),21,catalog(d));data.reviewTrials(owner,unsupported,complete(owner),22,catalog(d));
      h.assertTrue(count(data,owner,d)==0,"Cast, partial, wrong kind or unsupported data fabricated a trial citation");h.succeed();
   }
   @GameTest(template="empty") public static void trialCitationFreezesFullProofAndClaimCannotReplayAcrossReloadOrBooks(GameTestHelper h){
      var owner=UUID.randomUUID();var d=rule(PracticalTrials.Kind.FINISHER);var data=new ResearchContracts();data.accept(owner,d.id(),100,catalog(d));var source=complete(owner);
      data.reviewTrials(owner,source,null,101,catalog(d));var root=data.save(new CompoundTag());var entry=root.getList("Players",Tag.TAG_COMPOUND).getCompound(0).getList("Contracts",Tag.TAG_COMPOUND).getCompound(0);
      h.assertTrue(PracticalTrialCitation.load(entry.getCompound("TrialProof")).source().equals(source.view(owner)),"Contract did not freeze full three-outcome source proof");
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.root(book);var copy=book.copy();
      h.assertTrue(GrimoireData.insight(book)==0&&data.claim(owner,d.id(),d.ruleToken(),book,catalog(d)).paid()==35,"Citation completion paid automatically or valid explicit claim failed");
      var restored=ResearchContracts.load(data.save(new CompoundTag()));
      h.assertTrue(!restored.readOnly()&&count(restored,owner,d)==1&&restored.claim(owner,d.id(),d.ruleToken(),copy,catalog(d)).paid()==0&&GrimoireData.insight(copy)==0,"Reload/copy lost citation or bypassed receipt");h.succeed();
   }
   @GameTest(template="empty") public static void trialCitationCorruptionCannotBecomeCaseOrRewardEvidence(GameTestHelper h){
      var owner=UUID.randomUUID();var d=rule(PracticalTrials.Kind.FINISHER);var data=new ResearchContracts();data.accept(owner,d.id(),0,catalog(d));data.reviewTrials(owner,complete(owner),null,20,catalog(d));var valid=data.save(new CompoundTag());
      for(int mode=0;mode<4;mode++){var root=valid.copy();var entry=root.getList("Players",Tag.TAG_COMPOUND).getCompound(0).getList("Contracts",Tag.TAG_COMPOUND).getCompound(0);
         if(mode==0)entry.remove("TrialProof");if(mode==1)entry.getCompound("TrialProof").getList("Proofs",Tag.TAG_COMPOUND).remove(0);
         if(mode==2)entry.getCompound("TrialProof").putString("Unknown","preserve");if(mode==3)entry.putLong("Tick",9);
         var loaded=ResearchContracts.load(root);var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());
         h.assertTrue(loaded.readOnly()&&loaded.rows(owner,catalog(d)).isEmpty()&&loaded.claim(owner,d.id(),d.ruleToken(),book,catalog(d)).paid()==0&&root.equals(loaded.save(new CompoundTag())),"Malformed citation became completion evidence or overwrote its original data: "+mode);
         h.assertTrue(ArcaneCaseFiles.evidence(owner,new ArcaneCaseFiles.Step(ArcaneCaseFiles.Kind.CONTRACT,d.id(),1,"Cite trial"),loaded,catalog(d),new ObservedBestiary())==null,"Read-only citation leaked case evidence");
      }h.succeed();
   }
   @GameTest(template="empty") public static void trialCitationRuleChangesAndTimeReversalCannotCreateCompletion(GameTestHelper h){
      var owner=UUID.randomUUID();var d=rule(PracticalTrials.Kind.FINISHER);var data=new ResearchContracts();data.accept(owner,d.id(),100,catalog(d));var trials=complete(owner);
      var changed=new ResearchContracts.Definition(d.id(),d.title(),d.description(),1,d.objective(),d.subject(),2,d.insightReward());var before=data.save(new CompoundTag());
      data.reviewTrials(owner,trials,null,101,catalog(changed));data.reviewTrials(owner,trials,null,99,catalog(d));
      h.assertTrue(before.equals(data.save(new CompoundTag()))&&data.reviewTrials(owner,trials,null,101,catalog(d)).size()==1,"Changed rules/time reversal cited proof or restoring matching rules failed");h.succeed();
   }
   @GameTest(template="empty") public static void practicalCitationDatapacksRejectUnknownTrialsAndImpossibleTargets(GameTestHelper h){
      var json=JsonParser.parseString("{\"title\":\"Trial\",\"description\":\"Cite retained proof\",\"objective\":\"practical_trial\",\"target\":1,\"subject\":\"school_equipment_complements:spell_marksman\"}").getAsJsonObject();
      h.assertTrue(ResearchContractDefinitions.parse(id("test:citation"),json).objective()==ResearchContracts.Objective.PRACTICAL_TRIAL,"Valid citation datapack rejected");
      json.addProperty("target",2);rejects(h,()->ResearchContractDefinitions.parse(id("test:citation"),json));json.addProperty("target",1);
      for(String bad:List.of("","minecraft:spell_marksman","school_equipment_complements:unknown")){json.addProperty("subject",bad);rejects(h,()->ResearchContractDefinitions.parse(id("test:citation"),json));}h.succeed();
   }
   @GameTest(template="empty") public static void completedTrialsConnectContractsCaseBestiaryLeadsAndCosmeticsWithoutFreeStudies(GameTestHelper h){
      var owner=UUID.randomUUID();var contracts=new ResearchContracts();var rules=ResearchContractDefinitions.INSTANCE.all();
      for(String key:List.of("school_equipment_complements:finisher_citation","school_equipment_complements:marksman_citation")){h.assertTrue(rules.containsKey(key),"Shipped citation contract missing");contracts.accept(owner,key,100,rules);}
      h.assertTrue(contracts.reviewTrials(owner,complete(owner),complete(owner),101,rules).size()==2,"Separate trial proofs did not complete both accepted citations");
      var files=new ArcaneCaseFiles();var cases=ArcaneCaseFiles.definitions();var dossier=id("school_equipment_complements:practical_field_dossier");var bestiary=new ObservedBestiary();
      h.assertTrue(files.change(owner,0,ArcaneCaseFiles.Action.ACCEPT,dossier,cases,contracts,rules,bestiary,102).changed(),"Practical dossier could not be accepted");
      for(int i=0;i<2;i++)h.assertTrue(files.change(owner,files.revision(owner),ArcaneCaseFiles.Action.REVIEW,dossier,cases,contracts,rules,bestiary,103+i).changed(),"Completed trial contract could not be cited in dossier");
      h.assertTrue(!files.change(owner,files.revision(owner),ArcaneCaseFiles.Action.REVIEW,dossier,cases,contracts,rules,bestiary,105).changed()&&bestiary.rows(owner).isEmpty(),"Trial hits invented specimen observations or bypassed remaining case step");
      for(String type:List.of("minecraft:zombie","minecraft:skeleton"))bestiary.study(owner,id(type),new ObservedBestiary.Specimen(UUID.randomUUID(),106,false,ObservedBestiary.MobKind.UNDEAD,20,0));
      h.assertTrue(files.change(owner,files.revision(owner),ArcaneCaseFiles.Action.REVIEW,dossier,cases,contracts,rules,bestiary,107).changed()&&files.change(owner,files.revision(owner),ArcaneCaseFiles.Action.CLOSE,dossier,cases,contracts,rules,bestiary,108).changed(),"Independent Bestiary evidence did not finish the connected case");
      var leads=new ResearchLeads();leads.discover(owner,contracts.rows(owner,rules),ResearchLeadDefinitions.INSTANCE.all(),109);
      h.assertTrue(leads.rows(owner,ResearchLeadDefinitions.INSTANCE.all()).stream().anyMatch(row->row.lead().definition().id().equals(id("school_equipment_complements:practical_build_study"))),"Marksman citation did not reveal shipped planning lead");
      h.assertTrue(ResearchTrophies.observe(contracts.rows(owner,rules)).stream().anyMatch(t->t.badge()==ResearchTrophies.Badge.RESEARCHER&&t.earned()),"Verified citation completion could not support existing Researcher cosmetic");h.succeed();
   }
}
