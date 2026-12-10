package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireRelicShop;
import com.blueeyespark.schoolequipment.grimoire.RelicBuybackService;
import com.blueeyespark.schoolequipment.upgrade.RelicProvenance;
import java.util.Comparator;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class SalvageOverflowGameTests {
   private SalvageOverflowGameTests() {}

   /** An actual catalog item exercises quote(), not an isolated arithmetic helper. */
   private static ItemStack equipment(GameTestHelper h) {
      ItemStack stack = GrimoireRelicShop.offers().stream()
         .filter(offer -> offer.kind() != GrimoireRelicShop.Kind.SERVICE)
         .sorted(Comparator.comparingInt(GrimoireRelicShop.Offer::insightCost))
         .map(GrimoireRelicShop.Offer::create)
         .filter(item -> !item.isEmpty() && RelicBuybackService.quote(item) > 0
            && RelicBuybackService.quote(item) < 200)
         .findFirst().orElseThrow(() -> new IllegalStateException("No uncapped salvage fixture in provider catalog"));
      h.assertTrue(!RelicBuybackService.isOrdered(stack), "Fixture must exercise unreceipted equipment salvage");
      return stack;
   }

   private static void provenance(ItemStack stack, int... counts) {
      ListTag history = new ListTag();
      for (int count : counts) {
         CompoundTag entry = new CompoundTag();
         entry.putString("Orb", "school_equipment_complements:salvage_test");
         entry.putInt("AppliedCount", count);
         history.add(entry);
      }
      stack.getOrCreateTag().put(RelicProvenance.ROOT, history);
   }

   @GameTest(template = "empty")
   public static void maximumProvenanceCountUsesCappedBonusWithoutOverflow(GameTestHelper h) {
      ItemStack stack = equipment(h); int baseline = RelicBuybackService.quote(stack);
      provenance(stack, Integer.MAX_VALUE); CompoundTag before = stack.save(new CompoundTag());
      h.assertTrue(RelicBuybackService.quote(stack) == Math.min(300, baseline + 100),
         "Maximum saved count wrapped or bypassed the existing 100-point provenance cap");
      h.assertTrue(before.equals(stack.save(new CompoundTag())), "Salvage quote mutated provenance or item data");
      h.succeed();
   }

   @GameTest(template = "empty")
   public static void manyMaximumCountsRemainBoundedBeforeSalvageCap(GameTestHelper h) {
      ItemStack stack = equipment(h); int baseline = RelicBuybackService.quote(stack);
      int[] counts = new int[32]; java.util.Arrays.fill(counts, Integer.MAX_VALUE);
      provenance(stack, counts);
      h.assertTrue(RelicBuybackService.quote(stack) == Math.min(300, baseline + 100),
         "Multiple maximum provenance counts overflowed the summed bonus");
      h.succeed();
   }

   @GameTest(template = "empty")
   public static void normalCountsRetainTwentyPerApplicationAndExistingCap(GameTestHelper h) {
      ItemStack stack = equipment(h); int baseline = RelicBuybackService.quote(stack);
      provenance(stack, 1, 2);
      h.assertTrue(RelicBuybackService.quote(stack) == Math.min(300, baseline + 60),
         "Ordinary provenance application counts changed salvage behavior");
      provenance(stack, 3, 3);
      h.assertTrue(RelicBuybackService.quote(stack) == Math.min(300, baseline + 100),
         "Ordinary provenance counts exceeded the existing bonus cap");
      h.succeed();
   }

   @GameTest(template = "empty")
   public static void negativeSavedCountsCannotSubtractSalvageBonus(GameTestHelper h) {
      ItemStack stack = equipment(h); int baseline = RelicBuybackService.quote(stack);
      provenance(stack, Integer.MIN_VALUE, 0, 1);
      h.assertTrue(RelicBuybackService.quote(stack) == Math.min(300, baseline + 20),
         "Invalid negative counts subtracted from legitimate provenance salvage");
      h.succeed();
   }
}
