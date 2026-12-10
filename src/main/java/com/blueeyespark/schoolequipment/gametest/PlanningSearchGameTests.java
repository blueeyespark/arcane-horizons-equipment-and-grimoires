package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.PlanningTargetSearch;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class PlanningSearchGameTests {
   private PlanningSearchGameTests() {}
   private static PlanningTargetSearch.Entry entry(String id, String name, int maximum) {
      return new PlanningTargetSearch.Entry(ResourceLocation.tryParse(id), name, maximum);
   }
   private static List<PlanningTargetSearch.Entry> catalog() {
      return List.of(entry("minecraft:diamond_helmet", "Diamond Helmet", 64),
         entry("example_magic:diamond_helmet", "Diamond Helmet", 64),
         entry("irons_spellbooks:fireball", "Fireball", 10), entry("minecraft:iron_helmet", "Iron Helmet", 64));
   }
   @GameTest(template = "empty")
   public static void nameAndModSearchCombinesWordsIgnoringCase(GameTestHelper h) {
      var found = PlanningTargetSearch.filter(catalog(), "  DIAMOND   example magic  ");
      h.assertTrue(found.size() == 1 && found.get(0).id().getNamespace().equals("example_magic"), "Combined name/mod search did not match normalized words"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void exactIdAndNamesSortAheadOfPartialMatches(GameTestHelper h) {
      var source = List.of(entry("test:fireball_copy", "A Fireball", 1), entry("irons_spellbooks:fireball", "Fireball", 10));
      h.assertTrue(PlanningTargetSearch.filter(source, "fireball").get(0).name().equals("Fireball"), "Exact name did not rank first");
      h.assertTrue(PlanningTargetSearch.filter(catalog(), "minecraft:diamond_helmet").get(0).id().toString().equals("minecraft:diamond_helmet"), "Exact ID was lost"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void emptySearchHasStableIdTieBreakWithoutMutatingCatalog(GameTestHelper h) {
      var source = catalog(); var first = PlanningTargetSearch.filter(source, "");
      h.assertTrue(first.equals(PlanningTargetSearch.filter(source, " ")) && source.equals(catalog()) && first.size() == source.size(), "Empty search changed catalog or ordering");
      h.assertTrue(first.get(0).id().getNamespace().equals("example_magic"), "Equal display names lack stable registry-ID ordering"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void noMatchAndLiteralSearchStaySafe(GameTestHelper h) {
      h.assertTrue(PlanningTargetSearch.filter(catalog(), "does_not_exist").isEmpty()
         && PlanningTargetSearch.filter(catalog(), "[.*]").isEmpty(), "Search treated player input as a pattern or invented matches"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void quantityPreviewClampsWithoutGrantingOrExceedingLimits(GameTestHelper h) {
      h.assertTrue(PlanningTargetSearch.clampAmount("60", 10) == 10 && PlanningTargetSearch.clampAmount("0", 10) == 1
         && PlanningTargetSearch.clampAmount("-10", 64) == 1 && PlanningTargetSearch.clampAmount("999999999999", 64) == 1
         && PlanningTargetSearch.clampAmount("99", 100) == 64 && PlanningTargetSearch.clampAmount("text", 10) == 1,
         "Picker quantity preview exceeded native or hard limits"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void paginationHandlesFilteringResizeAndEmptyResults(GameTestHelper h) {
      h.assertTrue(PlanningTargetSearch.pageStart(100, 11, 4) == 8 && PlanningTargetSearch.pageStart(-4, 11, 4) == 0
         && PlanningTargetSearch.pageStart(8, 1, 4) == 0 && PlanningTargetSearch.pageStart(8, 0, 4) == 0
         && PlanningTargetSearch.pageStart(7, 11, 4) == 4, "Pagination left the visible result range"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void pickerClicksRequirePaintedPageAndInvalidateOnChange(GameTestHelper h) {
      var binding = new PlanningTargetSearch.PageBinding();
      h.assertTrue(binding.choose(0) == null, "Unpainted picker accepted a click");
      binding.paint(catalog(), 1, 2);
      h.assertTrue(binding.choose(0).equals(catalog().get(1)) && binding.choose(1).equals(catalog().get(2)), "Click did not resolve the painted page");
      binding.clear();
      h.assertTrue(binding.choose(0) == null, "Search/page change retained a stale click target");
      binding.paint(PlanningTargetSearch.filter(catalog(), "iron helmet"), 0, 2);
      h.assertTrue(binding.choose(0).id().toString().equals("minecraft:iron_helmet") && binding.choose(1) == null, "New filtered page retained a previous row"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void pickerBindingsCopyRowsRatherThanFollowingMutableCatalog(GameTestHelper h) {
      var source = new java.util.ArrayList<>(catalog());
      var binding = new PlanningTargetSearch.PageBinding(); binding.paint(source, 0, 2);
      var shown = binding.choose(0); source.set(0, source.get(3)); source.clear();
      h.assertTrue(binding.choose(0).equals(shown) && binding.choose(-1) == null && binding.choose(2) == null,
         "Picker click followed live catalog mutation or accepted a hidden row"); h.succeed();
   }
   @GameTest(template = "empty")
   public static void pickerEmptyAndInvalidPagesDiscardPreviousBindings(GameTestHelper h) {
      var binding = new PlanningTargetSearch.PageBinding(); binding.paint(catalog(), 0, 4);
      binding.paint(List.of(), 0, 4); h.assertTrue(binding.choose(0) == null, "Empty search kept an old target");
      binding.paint(catalog(), -1, 4); h.assertTrue(binding.choose(0) == null, "Negative page bound a target");
      binding.paint(catalog(), 4, 4); h.assertTrue(binding.choose(0) == null, "Past-end page bound a target");
      binding.paint(catalog(), 0, 0); h.assertTrue(binding.choose(0) == null, "Zero-row page bound a target"); h.succeed();
   }
}
