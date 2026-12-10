package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.google.gson.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ResearchLeadDefinitionsGameTests {
   private static ResourceLocation id(String path){return new ResourceLocation("test",path);}
   private static JsonObject json(){var json=new JsonObject();json.addProperty("title","A useful lead");json.addProperty("clue","Review the related research contracts.");json.addProperty("requires_contract","practice");json.addProperty("destination","contracts");return json;}
   private static boolean rejected(JsonObject json){try{ResearchLeadDefinitions.parse(id("lead"),json);return false;}catch(RuntimeException invalid){return true;}}
   @GameTest(template="empty") public static void leadParserPreservesExactGateAndSafeDestination(GameTestHelper h){
      var parsed=ResearchLeadDefinitions.parse(id("lead"),json());h.assertTrue(parsed.id().equals(id("lead"))&&parsed.requiresContract().equals("practice")&&parsed.revision()==1&&parsed.destination()==ResearchLeads.Destination.CONTRACTS,"Lead source, default revision or gate changed");h.succeed();
   }
   @GameTest(template="empty") public static void leadParserRejectsCommandsCoordinatesRewardsAndUnknownFields(GameTestHelper h){
      for(String field:List.of("command","reward","coordinates","url","unlock","requires_mods")){var json=json();json.addProperty(field,"not supported");h.assertTrue(rejected(json),"Unsupported lead field silently accepted: "+field);}h.succeed();
   }
   @GameTest(template="empty") public static void leadParserRejectsCoercedStringsAndMissingFields(GameTestHelper h){
      for(String field:List.of("title","clue","requires_contract","destination")){var json=json();json.addProperty(field,17);h.assertTrue(rejected(json),"Number coerced to lead string");json=json();json.remove(field);h.assertTrue(rejected(json),"Required lead string omitted");}h.succeed();
   }
   @GameTest(template="empty") public static void leadParserRequiresPositiveExactIntegerRevision(GameTestHelper h){
      for(String value:List.of("0","-1","1.5","2147483648","true","\"2\"","null")){var json=json();json.add("revision",JsonParser.parseString(value));h.assertTrue(rejected(json),"Invalid lead revision accepted: "+value);}var json=json();json.addProperty("revision",2);h.assertTrue(!rejected(json),"Valid lead revision rejected");h.succeed();
   }
   @GameTest(template="empty") public static void leadParserRejectsUnsafeTextBoundsAndInvalidGate(GameTestHelper h){
      for(String text:List.of(" padded","line\nbreak","color\u00a7a","hidden\u202Etext","separator\u2028text","x".repeat(257))){var json=json();json.addProperty("clue",text);h.assertTrue(rejected(json),"Unsafe lead clue accepted");}
      for(String gate:List.of("bad gate!","minecraft:",":practice")){var json=json();json.addProperty("requires_contract",gate);h.assertTrue(rejected(json),"Invalid contract gate accepted: "+gate);}var json=json();json.addProperty("destination","teleport");h.assertTrue(rejected(json),"Unsupported destination accepted");h.succeed();
   }
   @GameTest(template="empty") public static void leadCompileIsolatesBadFilesWithoutMutatingInput(GameTestHelper h){
      var bad=json();bad.addProperty("title",false);var good=json();var catalog=ResearchLeadDefinitions.compile(Map.of(id("bad"),bad,id("good"),good));good.addProperty("clue","Caller mutation");
      h.assertTrue(catalog.definitions().size()==1&&catalog.definitions().containsKey(id("good"))&&catalog.definitions().get(id("good")).clue().equals("Review the related research contracts.")&&catalog.warnings().size()==1,"Bad file suppressed good guidance or catalog aliases input");h.succeed();
   }
   @GameTest(template="empty") public static void leadCatalogUsesStableOrderingAndBounds(GameTestHelper h){
      Map<ResourceLocation,JsonElement> input=new HashMap<>();for(int i=150;i>=0;i--)input.put(id(String.format(Locale.ROOT,"lead_%03d",i)),json());var catalog=ResearchLeadDefinitions.compile(input);
      var keys=new ArrayList<>(catalog.definitions().keySet());h.assertTrue(keys.size()==32&&keys.get(0).equals(id("lead_000"))&&keys.get(31).equals(id("lead_031"))&&!catalog.warnings().isEmpty()&&catalog.warnings().size()<=32&&catalog.warnings().stream().allMatch(w->w.length()<=192),"Lead compile order or bounds changed");h.succeed();
   }
   @GameTest(template="empty") public static void leadDiagnosticsStayPlainAndBoundedWhenAuthorIdsAreLong(GameTestHelper h){
      Map<ResourceLocation,JsonElement> input=new HashMap<>();for(int i=0;i<50;i++){var bad=json();bad.addProperty("unknown",true);input.put(id("lead_"+i+"x".repeat(170)),bad);}var catalog=ResearchLeadDefinitions.compile(input);
      h.assertTrue(catalog.definitions().isEmpty()&&catalog.warnings().size()==32&&catalog.warnings().stream().allMatch(w->w.length()<=192&&w.equals(ResearchLeads.clean(w,192))),"Malformed lead diagnostics exceeded display bounds");h.succeed();
   }
   @GameTest(template="empty") public static void emptyCompilationRemovesCurrentRulesWithoutMutatingFrozenCatalog(GameTestHelper h){
      var previous=ResearchLeadDefinitions.compile(Map.of(id("lead"),json()));var empty=ResearchLeadDefinitions.compile(Map.of());
      h.assertTrue(empty.definitions().isEmpty()&&previous.definitions().size()==1,"Empty reload retained old current rules or changed frozen catalog");boolean immutable=false;try{previous.definitions().clear();}catch(UnsupportedOperationException expected){immutable=true;}h.assertTrue(immutable,"Published lead catalog mutable");h.succeed();
   }
   @GameTest(template="empty") public static void realContractCompletionCanUncoverParsedCustomLead(GameTestHelper h){
      var rule=ResearchLeadDefinitions.parse(id("lead"),json());var contracts=new ResearchContracts();var actor=UUID.randomUUID();contracts.accept(actor,"practice",1);contracts.observe(actor,ResearchLedger.Domain.CASTING,"spell_cast","test:spell",1,2);
      var leads=new ResearchLeads();h.assertTrue(!leads.discover(actor,contracts.rows(actor),Map.of(rule.id(),rule),3).changed(),"Incomplete real contract revealed lead");
      for(int i=0;i<9;i++)contracts.observe(actor,ResearchLedger.Domain.CASTING,"spell_cast","test:spell",1,4+i);
      h.assertTrue(leads.discover(actor,contracts.rows(actor),Map.of(rule.id(),rule),20).changed()&&leads.rows(actor,Map.of(rule.id(),rule)).size()==1,"Completed real contract did not reveal parsed lead");h.succeed();
   }
   @GameTest(template="empty") public static void shippedLeadsLoadThroughTheRealServerListener(GameTestHelper h){
      var catalog=ResearchLeadDefinitions.INSTANCE.all();var gates=new HashSet<String>();
      catalog.values().stream().filter(d->d.id().getNamespace().equals(ArcaneHorizons.MODID)).forEach(d->gates.add(d.requiresContract()));
      h.assertTrue(gates.containsAll(Set.of("practice","discoveries","fieldwork"))&&catalog.size()<=ResearchLeads.MAX_LEADS,"Shipped research leads were absent after real datapack reload");h.succeed();
   }
}
