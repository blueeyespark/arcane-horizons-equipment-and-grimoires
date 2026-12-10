package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class MaterialAllocationGameTests {
   private static final ResourceLocation OAK=ResourceLocation.tryParse("minecraft:oak_planks"),BIRCH=ResourceLocation.tryParse("minecraft:birch_planks");
   private static PlanningMaterialAllocation.Requirement requirement(int units,ResourceLocation... alternatives){return new PlanningMaterialAllocation.Requirement(List.of(alternatives),units);}
   @GameTest(template="empty") public static void repeatedIngredientsCannotSpendTheSameUnitTwice(GameTestHelper h){
      var result=PlanningMaterialAllocation.preview(List.of(requirement(2,OAK),requirement(2,OAK)),Map.of(OAK,1));
      h.assertTrue(result.required()==4 && result.allocated()==1 && result.unallocated()==3 && result.uses().get(0).allocated()==1,"Shared material double-counted");h.succeed();
   }
   @GameTest(template="empty") public static void flexibleIngredientsCanBeReassignedToSatisfyRestrictedSlots(GameTestHelper h){
      var result=PlanningMaterialAllocation.preview(List.of(requirement(1,OAK,BIRCH),requirement(1,BIRCH)),Map.of(OAK,1,BIRCH,1));
      h.assertTrue(result.required()==2 && result.allocated()==2 && result.uses().stream().mapToInt(PlanningMaterialAllocation.Use::allocated).sum()==2,"Greedy assignment lost a feasible alternative");h.succeed();
   }
   @GameTest(template="empty") public static void overlappingAlternativesRespectGlobalCapacity(GameTestHelper h){
      var result=PlanningMaterialAllocation.preview(List.of(requirement(3,OAK,BIRCH),requirement(3,OAK,BIRCH)),Map.of(OAK,2,BIRCH,2));
      h.assertTrue(result.required()==6 && result.allocated()==4 && result.unallocated()==2,"Alternative slots created material");h.succeed();
   }
   @GameTest(template="empty") public static void largeAndNegativeInventoryCountsAreBoundedSafely(GameTestHelper h){
      var result=PlanningMaterialAllocation.preview(List.of(requirement(64,OAK),requirement(64,BIRCH)),Map.of(OAK,Integer.MAX_VALUE,BIRCH,-10));
      h.assertTrue(result.required()==128 && result.allocated()==64 && result.uses().size()==1 && result.uses().get(0).available()==Integer.MAX_VALUE,"Supply count overflow/negative leak");h.succeed();
   }
   @GameTest(template="empty") public static void allocationDoesNotMutateInventoryOrRequirements(GameTestHelper h){
      var owned=new HashMap<ResourceLocation,Integer>();owned.put(OAK,2);var before=Map.copyOf(owned);var requirements=new ArrayList<>(List.of(requirement(1,OAK)));
      var result=PlanningMaterialAllocation.preview(requirements,owned);h.assertTrue(owned.equals(before) && requirements.size()==1 && result.allocated()==1,"Preview reserved or consumed supplies");
      boolean immutable=false;try{result.uses().clear();}catch(UnsupportedOperationException expected){immutable=true;}h.assertTrue(immutable,"Allocation result is mutable");h.succeed();
   }
   @GameTest(template="empty") public static void duplicateAlternativeIdsDoNotCreateCapacity(GameTestHelper h){
      var requirement=requirement(2,OAK,OAK);var result=PlanningMaterialAllocation.preview(List.of(requirement),Map.of(OAK,1));
      h.assertTrue(requirement.alternatives().size()==1 && result.allocated()==1 && result.unallocated()==1,"Duplicate alternatives amplified supplies");h.succeed();
   }
   @GameTest(template="empty") public static void emptyAlternativesCannotBecomeFreeIngredients(GameTestHelper h){
      var result=PlanningMaterialAllocation.preview(List.of(requirement(4)),Map.of(OAK,100));
      h.assertTrue(result.required()==4 && result.allocated()==0 && result.unallocated()==4,"Unknown ingredient inferred free");h.succeed();
   }
   @GameTest(template="empty") public static void zeroBatchesNeedNoAllocation(GameTestHelper h){
      var result=PlanningMaterialAllocation.preview(List.of(requirement(0,OAK)),Map.of(OAK,10));h.assertTrue(result.required()==0 && result.allocated()==0 && result.uses().isEmpty(),"Owned target still allocated ingredients");h.succeed();
   }
   @GameTest(template="empty") public static void materialBoundsRejectOversizedProblems(GameTestHelper h){
      int rejected=0;
      try{requirement(65,OAK);}catch(IllegalArgumentException expected){rejected++;}
      try{requirement(-1,OAK);}catch(IllegalArgumentException expected){rejected++;}
      try{PlanningMaterialAllocation.preview(Collections.nCopies(19,requirement(1,OAK)),Map.of());}catch(IllegalArgumentException expected){rejected++;}
      var ids=new ArrayList<ResourceLocation>();for(int i=0;i<7;i++)ids.add(ResourceLocation.tryParse("test:item_"+i));
      try{new PlanningMaterialAllocation.Requirement(ids,1);}catch(IllegalArgumentException expected){rejected++;}
      h.assertTrue(rejected==4,"Oversized/negative flow problem accepted");h.succeed();
   }
   @GameTest(template="empty") public static void maximumSupportedProblemStaysWithinDemandAndSupply(GameTestHelper h){
      var requirements=Collections.nCopies(18,requirement(64,OAK,BIRCH));var result=PlanningMaterialAllocation.preview(requirements,Map.of(OAK,600,BIRCH,600));
      h.assertTrue(result.required()==1152 && result.allocated()==1152 && result.uses().stream().allMatch(use->use.allocated()<=use.available()),"Maximum bounded allocation exceeded supplies");h.succeed();
   }
   @GameTest(template="empty") public static void recipeReportShowsSharedShortfallWithoutCraftabilityClaim(GameTestHelper h){
      var recipe=new ShapelessRecipe(ResourceLocation.tryParse("test:shared_report"),"",CraftingBookCategory.MISC,new ItemStack(Items.STICK),NonNullList.of(Ingredient.EMPTY,Ingredient.of(Items.OAK_PLANKS),Ingredient.of(Items.OAK_PLANKS)));
      var lines=AcquisitionRoutes.describe(h.getLevel().registryAccess(),List.of(recipe),Map.of(OAK,1),ResourceLocation.tryParse("minecraft:stick"),2);
      h.assertTrue(lines.stream().anyMatch(line->line.contains("allocated 1 / 4") && line.contains("unallocated 3") && line.contains("Not native craftability")),"Recipe did not use shared allocation preview");h.succeed();
   }
   @GameTest(template="empty") public static void truncatedAlternativePreviewsDoNotAssertDefinitiveShortages(GameTestHelper h){
      var alternatives=Ingredient.of(Items.APPLE,Items.COAL,Items.DIAMOND,Items.EMERALD,Items.IRON_INGOT,Items.GOLD_INGOT,Items.COPPER_INGOT);
      var recipe=new ShapelessRecipe(ResourceLocation.tryParse("test:bounded_report"),"",CraftingBookCategory.MISC,new ItemStack(Items.STICK),NonNullList.of(Ingredient.EMPTY,alternatives));
      var lines=AcquisitionRoutes.describe(h.getLevel().registryAccess(),List.of(recipe),Map.of(),ResourceLocation.tryParse("minecraft:stick"),1);
      h.assertTrue(lines.stream().anyMatch(line->line.contains("INCOMPLETE slots/options; unallocated units are not a definitive shortage")),"Truncated preview overstated a shortage");h.succeed();
   }
}
