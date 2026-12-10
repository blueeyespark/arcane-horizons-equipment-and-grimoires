package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.google.gson.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class CaseFileDefinitionsGameTests{
   private static ResourceLocation id(String path){return new ResourceLocation("test",path);}
   private static JsonObject json(){return JsonParser.parseString("{\"title\":\"Research dossier\",\"question\":\"What do your own records show?\",\"steps\":[{\"kind\":\"contract\",\"subject\":\"test:study\",\"instruction\":\"Complete the accepted study.\"},{\"kind\":\"creature_types\",\"target\":2,\"instruction\":\"Study two creature types.\"}]}").getAsJsonObject();}
   private static boolean rejected(JsonObject json){try{CaseFileDefinitions.parse(id("dossier"),json);return false;}catch(RuntimeException invalid){return true;}}
   private static ResearchContracts.Definition contract(){return new ResearchContracts.Definition("test:study","Test study","One verified cast",1,ResearchContracts.Objective.PRACTICE,"",1);}
   private static Map<String,ResearchContracts.Definition> contracts(){var rule=contract();return Map.of(rule.id(),rule);}
   private static ResearchContracts completed(UUID owner){var data=new ResearchContracts();var rule=contract();data.accept(owner,rule.id(),0,contracts());data.observe(owner,ResearchLedger.Domain.CASTING,"spell_cast","test:spell",1,1,contracts());return data;}
   @GameTest(template="empty") public static void caseAuthorParserPreservesOrderExactContractAndDefaultRevision(GameTestHelper h){
      var parsed=CaseFileDefinitions.parse(id("dossier"),json());
      h.assertTrue(parsed.id().equals(id("dossier"))&&parsed.revision()==1&&parsed.steps().size()==2&&parsed.steps().get(0).kind()==ArcaneCaseFiles.Kind.CONTRACT&&parsed.steps().get(0).subject().equals("test:study")&&parsed.steps().get(0).target()==1&&parsed.steps().get(1).kind()==ArcaneCaseFiles.Kind.CREATURE_TYPES&&parsed.steps().get(1).target()==2,"Authored evidence order, subject, count or defaults changed");h.succeed();
   }
   @GameTest(template="empty") public static void caseAuthorParserRejectsRewardsCommandsUnknownFieldsAndEvidenceKinds(GameTestHelper h){
      for(String field:List.of("command","reward","insight_reward","unlock","coordinates","next_case")){var input=json();input.addProperty(field,"unsupported");h.assertTrue(rejected(input),"Unsupported case action was silently accepted: "+field);}
      var input=json();input.getAsJsonArray("steps").get(0).getAsJsonObject().addProperty("command","unsupported");h.assertTrue(rejected(input),"Step command accepted");
      input=json();input.getAsJsonArray("steps").get(0).getAsJsonObject().addProperty("kind","free_items");h.assertTrue(rejected(input),"Unknown evidence kind accepted");h.succeed();
   }
   @GameTest(template="empty") public static void caseAuthorParserRejectsCoercedTextAndFractionalOrImpossibleNumbers(GameTestHelper h){
      for(String field:List.of("title","question")){var input=json();input.addProperty(field,17);h.assertTrue(rejected(input),"Non-string case text coerced");input=json();input.remove(field);h.assertTrue(rejected(input),"Required case text omitted");}
      for(String revision:List.of("0","-1","1.5","2147483648","true","\"2\"","null")){var input=json();input.add("revision",JsonParser.parseString(revision));h.assertTrue(rejected(input),"Invalid revision accepted: "+revision);}
      for(String target:List.of("0","-1","1.5","65","\"2\"","null")){var input=json();input.getAsJsonArray("steps").get(1).getAsJsonObject().add("target",JsonParser.parseString(target));h.assertTrue(rejected(input),"Invalid evidence target accepted: "+target);}
      var input=json();input.getAsJsonArray("steps").get(0).getAsJsonObject().addProperty("target",2);h.assertTrue(rejected(input),"One completed contract treated as multiple distinct steps");h.succeed();
   }
   @GameTest(template="empty") public static void caseAuthorParserRejectsUnsafeTextMalformedSubjectsAndStepBounds(GameTestHelper h){
      for(String text:List.of(" padded","line\nbreak","color\u00a7a","hidden\u202etext","x".repeat(257))){var input=json();input.addProperty("question",text);h.assertTrue(rejected(input),"Unsafe author question accepted");}
      for(String subject:List.of("","bad gate!","minecraft:",":practice")){var input=json();input.getAsJsonArray("steps").get(0).getAsJsonObject().addProperty("subject",subject);h.assertTrue(rejected(input),"Malformed contract subject accepted");}
      var input=json();input.getAsJsonArray("steps").get(1).getAsJsonObject().addProperty("subject","test:creature");h.assertTrue(rejected(input),"Unsupported filtered creature evidence was silently accepted");
      input=json();input.add("steps",new JsonArray());h.assertTrue(rejected(input),"Empty case accepted");input=json();var steps=input.getAsJsonArray("steps");while(steps.size()<5)steps.add(steps.get(0).deepCopy());h.assertTrue(rejected(input),"Case step bound ignored");h.succeed();
   }
   @GameTest(template="empty") public static void caseAuthorCompilationIsolatesInvalidFilesAndProtectsReservedBuiltins(GameTestHelper h){
      var good=json();var bad=json();bad.addProperty("reward",1);var reserved=ArcaneCaseFiles.builtins().keySet().iterator().next();
      var catalog=CaseFileDefinitions.compile(Map.of(id("good"),good,id("bad"),bad,reserved,json()));good.addProperty("title","Caller changed");
      h.assertTrue(catalog.definitions().size()==ArcaneCaseFiles.builtins().size()+1&&catalog.definitions().get(id("good")).title().equals("Research dossier")&&catalog.definitions().get(reserved).equals(ArcaneCaseFiles.builtins().get(reserved))&&catalog.warnings().size()==2,"Bad/reserved file suppressed valid rules, changed a builtin or aliased caller JSON");h.succeed();
   }
   @GameTest(template="empty") public static void caseAuthorCatalogAndDiagnosticsHaveDeterministicBounds(GameTestHelper h){
      Map<ResourceLocation,JsonElement> inputs=new HashMap<>();for(int i=150;i>=0;i--)inputs.put(id(String.format(Locale.ROOT,"case_%03d",i)),json());var catalog=CaseFileDefinitions.compile(inputs);
      int authored=ArcaneCaseFiles.MAX_CASES-ArcaneCaseFiles.builtins().size();
      h.assertTrue(catalog.definitions().size()==ArcaneCaseFiles.MAX_CASES&&catalog.definitions().containsKey(id("case_000"))&&catalog.definitions().containsKey(id(String.format(Locale.ROOT,"case_%03d",authored-1)))&&!catalog.definitions().containsKey(id(String.format(Locale.ROOT,"case_%03d",authored)))&&catalog.warnings().size()<=CaseFileDefinitions.MAX_WARNINGS,"Catalog bounds/order changed");
      h.assertTrue(catalog.warnings().stream().allMatch(w->w.length()<=192&&w.equals(ResearchLeads.clean(w,192))),"Unsafe/unbounded author diagnostic");h.succeed();
   }
   @GameTest(template="empty") public static void caseAuthorEmptyReloadKeepsBuiltinsAndDoesNotMutatePublishedCatalog(GameTestHelper h){
      var previous=CaseFileDefinitions.compile(Map.of(id("dossier"),json()));var empty=CaseFileDefinitions.compile(Map.of());
      h.assertTrue(empty.definitions().equals(ArcaneCaseFiles.builtins())&&previous.definitions().containsKey(id("dossier")),"Empty reload retained removed author rules or changed frozen catalog");
      boolean immutable=false;try{previous.definitions().clear();}catch(UnsupportedOperationException expected){immutable=true;}h.assertTrue(immutable,"Published case catalog is mutable");h.succeed();
   }
   @GameTest(template="empty") public static void caseAuthorRuleChangesAndRemovalArchiveFrozenEvidenceAcrossSaveReload(GameTestHelper h){
      UUID actor=UUID.randomUUID();var catalog=CaseFileDefinitions.compile(Map.of(id("dossier"),json())).definitions();var data=new ArcaneCaseFiles();var bestiary=new ObservedBestiary();var contracts=completed(actor);
      data.change(actor,0,ArcaneCaseFiles.Action.ACCEPT,id("dossier"),catalog,contracts,contracts(),bestiary,10);data.change(actor,1,ArcaneCaseFiles.Action.REVIEW,id("dossier"),catalog,contracts,contracts(),bestiary,11);
      var saved=data.save(new CompoundTag());var loaded=ArcaneCaseFiles.load(saved);var changedJson=json();changedJson.addProperty("revision",2);var changed=CaseFileDefinitions.compile(Map.of(id("dossier"),changedJson)).definitions();var removed=CaseFileDefinitions.compile(Map.of()).definitions();
      for(var rules:List.of(changed,removed)){
         var row=loaded.rows(actor,rules).stream().filter(r->r.definition().id().equals(id("dossier"))).findFirst().orElseThrow();
         h.assertTrue(!row.available()&&row.file().proofs().size()==1&&!loaded.change(actor,loaded.revision(actor),ArcaneCaseFiles.Action.REVIEW,id("dossier"),rules,contracts,contracts(),bestiary,12).changed()&&saved.equals(loaded.save(new CompoundTag())),"Reloaded author changes rewrote/lost/advanced frozen evidence");
      }
      h.assertTrue(loaded.rows(actor,catalog).stream().anyMatch(r->r.definition().id().equals(id("dossier"))&&r.available()),"Restoring exact authored rules did not restore availability");h.succeed();
   }
   @GameTest(template="empty") public static void parsedCaseRequiresIndependentActorOwnedContractAndBestiaryEvidence(GameTestHelper h){
      UUID actor=UUID.randomUUID(),other=UUID.randomUUID();var catalog=CaseFileDefinitions.compile(Map.of(id("dossier"),json())).definitions();var data=new ArcaneCaseFiles();var bestiary=new ObservedBestiary();
      data.change(actor,0,ArcaneCaseFiles.Action.ACCEPT,id("dossier"),catalog,completed(actor),contracts(),bestiary,10);
      h.assertTrue(!data.change(actor,1,ArcaneCaseFiles.Action.REVIEW,id("dossier"),catalog,completed(other),contracts(),bestiary,11).changed(),"Authored case accepted another actor's completion");
      h.assertTrue(data.change(actor,1,ArcaneCaseFiles.Action.REVIEW,id("dossier"),catalog,completed(actor),contracts(),bestiary,12).changed()&&!data.change(actor,2,ArcaneCaseFiles.Action.REVIEW,id("dossier"),catalog,completed(actor),contracts(),bestiary,13).changed()&&bestiary.rows(actor).isEmpty(),"Contract citation fabricated specimen studies");
      for(String type:List.of("minecraft:zombie","minecraft:skeleton"))bestiary.study(actor,ResourceLocation.tryParse(type),new ObservedBestiary.Specimen(UUID.randomUUID(),14,false,ObservedBestiary.MobKind.UNDEAD,20,0));
      h.assertTrue(data.change(actor,2,ArcaneCaseFiles.Action.REVIEW,id("dossier"),catalog,completed(actor),contracts(),bestiary,15).changed()&&data.change(actor,3,ArcaneCaseFiles.Action.CLOSE,id("dossier"),catalog,completed(actor),contracts(),bestiary,16).changed(),"Authored case did not close after separate verified evidence");h.succeed();
   }
   @GameTest(template="empty") public static void shippedAuthoredDossierLoadsThroughRealServerReloadListener(GameTestHelper h){
      var id=new ResourceLocation(ArcaneHorizons.MODID,"applied_research_dossier");var catalog=CaseFileDefinitions.INSTANCE.all();
      h.assertTrue(catalog.containsKey(id)&&catalog.get(id).steps().size()==4&&catalog.size()<=ArcaneCaseFiles.MAX_CASES&&ArcaneCaseFiles.builtins().entrySet().stream().allMatch(entry->entry.getValue().equals(catalog.get(entry.getKey()))),"Shipped author case absent after real reload or stable builtins changed");h.succeed();
   }
}
