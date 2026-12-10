package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.google.gson.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class AcquisitionHintsGameTests {
   private static ResourceLocation id(String text){return ResourceLocation.tryParse(text);}
   private static JsonObject hint(String item){var json=new JsonObject();json.addProperty("item",item);json.addProperty("title","Pack guidance");json.addProperty("text","Check the native provider's research guide.");return json;}
   private static boolean rejected(JsonObject json){try{AcquisitionHintDefinitions.parse(id("test:hint"),json);return false;}catch(RuntimeException expected){return true;}}
   @GameTest(template="empty") public static void strictHintParserKeepsSourceAndDefaultsToGuide(GameTestHelper h){
      var parsed=AcquisitionHintDefinitions.parse(id("test:guide"),hint("minecraft:stick"));
      h.assertTrue(parsed.source().equals(id("test:guide")) && parsed.item().equals(id("minecraft:stick")) && parsed.kind()==AcquisitionHintDefinitions.Kind.GUIDE,"Source/default kind lost");h.succeed();
   }
   @GameTest(template="empty") public static void unknownExecutableAndRewardFieldsAreRejected(GameTestHelper h){
      for(String key:List.of("command","reward","unlock","price","url")){var json=hint("minecraft:stick");json.addProperty(key,"ignored?");h.assertTrue(rejected(json),"Unsupported field silently accepted: "+key);}h.succeed();
   }
   @GameTest(template="empty") public static void hintBoundsAndNonStringFieldsAreRejected(GameTestHelper h){
      var json=hint("minecraft:stick");json.addProperty("title",15);h.assertTrue(rejected(json),"Numeric title coerced to string");
      json=hint("minecraft:stick");json.addProperty("title","x".repeat(65));h.assertTrue(rejected(json),"Long title accepted");
      json=hint("minecraft:stick");json.addProperty("text","x".repeat(385));h.assertTrue(rejected(json),"Long hint accepted");
      json=hint("bad item!");h.assertTrue(rejected(json),"Malformed subject accepted");
      json=hint("");h.assertTrue(rejected(json),"Empty item path accepted");
      json=hint("minecraft:stick");json.addProperty("kind","invented");h.assertTrue(rejected(json),"Unknown route kind accepted");h.succeed();
   }
   @GameTest(template="empty") public static void formattingAndControlCharactersCannotMasqueradeAsNativeEvidence(GameTestHelper h){
      for(String text:List.of("line\nbreak","color\u00a7a","hidden\u202eformat","tab\there")){var json=hint("minecraft:stick");json.addProperty("text",text);h.assertTrue(rejected(json),"Control/formatting hint accepted");}h.succeed();
   }
   @GameTest(template="empty") public static void optionalModConditionsHideHintsUntilAllDependenciesArePresent(GameTestHelper h){
      var json=hint("minecraft:stick");json.add("requires",JsonParser.parseString("[\"alpha_mod\",\"beta_mod\"]"));
      var catalog=AcquisitionHintDefinitions.compile(Map.of(id("test:conditional"),json));
      h.assertTrue(catalog.lines(id("minecraft:stick"),mod->mod.equals("alpha_mod")).isEmpty(),"Partial provider set exposed hint");
      var lines=catalog.lines(id("minecraft:stick"),mod->true);
      h.assertTrue(lines.size()==3 && lines.get(0).contains("not verified availability") && lines.get(1).contains("source test:conditional"),"Authorship/availability distinction lost");h.succeed();
   }
   @GameTest(template="empty") public static void malformedRequiredModsDoNotSilentlyActivateGuidance(GameTestHelper h){
      for(String requires:List.of("[1]","[\"bad:mod\"]","[\"alpha_mod\",\"alpha_mod\"]","{}","[\"aa\",\"bb\",\"cc\",\"dd\",\"ee\",\"ff\",\"gg\",\"hh\",\"ii\"]")){
         var json=hint("minecraft:stick");json.add("requires",JsonParser.parseString(requires));h.assertTrue(rejected(json),"Invalid provider condition accepted: "+requires);
      }h.succeed();
   }
   @GameTest(template="empty") public static void badFilesAreIsolatedWithoutLosingValidGuidance(GameTestHelper h){
      var bad=hint("minecraft:stick");bad.addProperty("command","not supported");
      var catalog=AcquisitionHintDefinitions.compile(Map.of(id("test:bad"),bad,id("test:good"),hint("minecraft:stick")));
      h.assertTrue(catalog.lines(id("minecraft:stick"),mod->true).stream().anyMatch(line->line.contains("source test:good")) && catalog.warnings().size()==1,"Invalid file suppressed valid hints or was silently ignored");h.succeed();
   }
   @GameTest(template="empty") public static void perItemLimitUsesStableFileOrderingAndReportsOmissions(GameTestHelper h){
      Map<ResourceLocation,JsonElement> input=new HashMap<>();for(int i=9;i>=0;i--)input.put(id("test:hint_"+i),hint("minecraft:stick"));
      var catalog=AcquisitionHintDefinitions.compile(input);var hints=catalog.byItem().get(id("minecraft:stick"));
      h.assertTrue(hints.size()==6 && hints.get(0).source().equals(id("test:hint_0")) && hints.get(5).source().equals(id("test:hint_5"))
         && !catalog.warnings().isEmpty() && catalog.lines(id("minecraft:stick"),mod->true).size()==13,"Per-item catalog bounds/order inconsistent");h.succeed();
   }
   @GameTest(template="empty") public static void globalLimitsAndDiagnosticsStayBounded(GameTestHelper h){
      Map<ResourceLocation,JsonElement> input=new HashMap<>();for(int i=0;i<1100;i++)input.put(id(String.format(Locale.ROOT,"test:hint_%04d",i)),hint("test:item_"+i));
      var catalog=AcquisitionHintDefinitions.compile(input);
      h.assertTrue(catalog.byItem().size()==AcquisitionHintDefinitions.MAX_ENTRIES && catalog.warnings().size()<=32 && catalog.warnings().stream().allMatch(line->line.length()<=512),"Catalog/diagnostic safety limit exceeded");h.succeed();
   }
   @GameTest(template="empty") public static void emptyReloadCompilationRemovesOldHintsWithoutMutatingPreviousSnapshot(GameTestHelper h){
      var previous=AcquisitionHintDefinitions.compile(Map.of(id("test:old"),hint("minecraft:stick")));var empty=AcquisitionHintDefinitions.compile(Map.of());
      h.assertTrue(empty.lines(id("minecraft:stick"),mod->true).isEmpty() && !previous.lines(id("minecraft:stick"),mod->true).isEmpty(),"Removed guidance lingered or previous snapshot mutated");
      boolean immutable=false;try{previous.byItem().clear();}catch(UnsupportedOperationException expected){immutable=true;}h.assertTrue(immutable,"Published catalog mutable");h.succeed();
   }
   @GameTest(template="empty") public static void hintsDoNotLeakOntoUnrelatedItems(GameTestHelper h){
      var catalog=AcquisitionHintDefinitions.compile(Map.of(id("test:one"),hint("minecraft:stick")));
      h.assertTrue(catalog.lines(id("minecraft:diamond"),mod->true).isEmpty(),"Guidance applied to a different item");h.succeed();
   }
   @GameTest(template="empty") public static void mergedReportPreservesProvenanceAndNativeTailAtTheWireLimit(GameTestHelper h){
      List<String> nativeLines=new ArrayList<>();for(int i=0;i<128;i++)nativeLines.add("Native "+i);
      var authors=new ArrayList<String>();for(int i=0;i<13;i++)authors.add("AUTHOR "+i);
      var merged=AcquisitionReportLines.merge(nativeLines,authors,List.of("Shop hint"));
      h.assertTrue(merged.size()==128 && merged.get(0).equals("Native 0") && merged.contains("AUTHOR 12") && merged.contains("Shop hint")
         && merged.get(127).equals("Native 127") && merged.contains("Native 124") && merged.stream().anyMatch(line->line.contains("Additional recipe details omitted")),"Hints/limits silently lost at report cap");h.succeed();
   }
   @GameTest(template="empty") public static void emptyAndOversizedReportInputsRemainBoundedAndImmutable(GameTestHelper h){
      var merged=AcquisitionReportLines.merge(List.of("x".repeat(1000)),List.of(),List.of());
      h.assertTrue(merged.size()==1 && merged.get(0).length()==512 && AcquisitionReportLines.merge(List.of(),List.of(),List.of()).isEmpty(),"Empty/long report invalid");
      boolean immutable=false;try{merged.clear();}catch(UnsupportedOperationException expected){immutable=true;}h.assertTrue(immutable,"Merged report is mutable");h.succeed();
   }
   @GameTest(template="empty") public static void shippedMasterHintLoadsThroughTheRealServerListener(GameTestHelper h){
      var lines=AcquisitionHintDefinitions.INSTANCE.lines(id(ArcaneHorizons.MODID+":master_grimoire"),mod->true);
      h.assertTrue(lines.stream().anyMatch(line->line.contains("Universal Master Grimoire recipe")) && lines.stream().anyMatch(line->line.contains("not verified availability")),"Shipped guide absent after server reload");h.succeed();
   }
   @GameTest(template="empty") public static void realAcquisitionReportLabelsAuthorGuidanceWithoutMutatingBookOrInventory(GameTestHelper h){
      var player=h.makeMockPlayer();var before=player.getInventory().save(new net.minecraft.nbt.ListTag()).copy();
      var lines=AcquisitionRoutes.inspect(player,id(ArcaneHorizons.MODID+":master_grimoire"),1);
      h.assertTrue(lines.stream().anyMatch(line->line.startsWith("AUTHOR GUIDE:")) && lines.stream().anyMatch(line->line.contains("source-book tiers"))
         && before.equals(player.getInventory().save(new net.minecraft.nbt.ListTag())),"Author hint absent or inventory edited");h.succeed();
   }
}
