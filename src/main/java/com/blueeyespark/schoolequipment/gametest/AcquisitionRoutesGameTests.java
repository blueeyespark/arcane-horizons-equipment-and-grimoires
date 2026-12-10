package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.EquipmentPlanningSnapshotPacket;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class AcquisitionRoutesGameTests {
   private static ResourceLocation id(String text){return ResourceLocation.tryParse(text);}
   private static ShapelessRecipe recipe(String name,ItemStack output,Ingredient... ingredients){
      return new ShapelessRecipe(id("test:"+name),"",CraftingBookCategory.MISC,output,NonNullList.of(Ingredient.EMPTY,ingredients));
   }
   private static List<String> describe(GameTestHelper h,Collection<? extends Recipe<?>> recipes,Map<ResourceLocation,Integer> owned,Item item,int desired){
      return AcquisitionRoutes.describe(h.getLevel().registryAccess(),recipes,owned,BuiltInRegistries.ITEM.getKey(item),desired);
   }
   @GameTest(template="empty") public static void recipeBatchArithmeticRoundsUpWithoutOverflow(GameTestHelper h){
      h.assertTrue(AcquisitionRoutes.batches(5,4)==2 && AcquisitionRoutes.batches(64,Integer.MAX_VALUE)==1 && AcquisitionRoutes.batches(Integer.MAX_VALUE,1)==Integer.MAX_VALUE,"Batch count rounded down or overflowed");
      boolean rejected=false;try{AcquisitionRoutes.batches(1,0);}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Zero-output recipe accepted");h.succeed();
   }
   @GameTest(template="empty") public static void realVanillaArmorRecipeExposesLayoutAndIngredients(GameTestHelper h){
      var recipe=h.getLevel().getRecipeManager().byKey(id("minecraft:diamond_chestplate")).orElseThrow();
      var lines=describe(h,List.of(recipe),Map.of(),Items.DIAMOND_CHESTPLATE,1);
      h.assertTrue(lines.stream().anyMatch(line->line.contains("Recipe minecraft:diamond_chestplate")) && lines.stream().anyMatch(line->line.contains("Layout 3 x 3"))
         && lines.stream().filter(line->line.startsWith("Slot ") && line.contains("minecraft:diamond")).count()==8,"Native armor pattern not described");h.succeed();
   }
   @GameTest(template="empty") public static void sharedIngredientCountsAreNotClaimedAsCraftability(GameTestHelper h){
      var r=recipe("shared",new ItemStack(Items.STICK),Ingredient.of(Items.OAK_PLANKS),Ingredient.of(Items.OAK_PLANKS));
      var lines=describe(h,List.of(r),Map.of(id("minecraft:oak_planks"),1),Items.STICK,2);
      h.assertTrue(lines.stream().filter(line->line.startsWith("Slot ") && line.contains("need 2") && line.contains("have 1")).count()==2
         && lines.stream().anyMatch(line->line.contains("NOT allocated")),"Shared stack was presented as jointly sufficient");h.succeed();
   }
   @GameTest(template="empty") public static void ownedTargetsReduceMissingBatchesWithoutSpendingAnything(GameTestHelper h){
      var owned=new HashMap<ResourceLocation,Integer>();owned.put(id("minecraft:stick"),5);owned.put(id("minecraft:oak_planks"),1);var before=Map.copyOf(owned);
      var lines=describe(h,List.of(recipe("owned",new ItemStack(Items.STICK,4),Ingredient.of(Items.OAK_PLANKS))),owned,Items.STICK,3);
      h.assertTrue(owned.equals(before) && lines.stream().anyMatch(line->line.contains("missing 0")) && lines.stream().anyMatch(line->line.contains("batches for missing items 0")),"Owned target consumed or redundant batches requested");h.succeed();
   }
   @GameTest(template="empty") public static void ingredientAlternativesAreBoundedAndMarkedIncomplete(GameTestHelper h){
      var options=Ingredient.of(Items.APPLE,Items.DIAMOND,Items.EMERALD,Items.COAL,Items.IRON_INGOT,Items.GOLD_INGOT,Items.COPPER_INGOT);
      var lines=describe(h,List.of(recipe("alternatives",new ItemStack(Items.STICK),options)),Map.of(),Items.STICK,1);
      h.assertTrue(lines.stream().anyMatch(line->line.contains("additional alternatives omitted")) && lines.stream().allMatch(line->line.length()<=EquipmentPlanning.MAX_LINE_LENGTH),"Alternative safety limit not disclosed");h.succeed();
   }
   @GameTest(template="empty") public static void throwingProviderDoesNotHideOtherSupportedRoutes(GameTestHelper h){
      var unsafe=new ShapelessRecipe(id("test:unsafe"),"",CraftingBookCategory.MISC,new ItemStack(Items.STICK),NonNullList.of(Ingredient.EMPTY,Ingredient.of(Items.OAK_PLANKS))){
         @Override public ItemStack getResultItem(RegistryAccess access){throw new IllegalStateException("fixture");}
      };
      var lines=describe(h,List.of(unsafe,recipe("safe",new ItemStack(Items.STICK),Ingredient.of(Items.OAK_PLANKS))),Map.of(),Items.STICK,1);
      h.assertTrue(lines.stream().anyMatch(line->line.startsWith("Recipe test:safe")) && lines.stream().anyMatch(line->line.contains("could not be inspected safely")),"Unsafe recipe crashed or suppressed valid route");h.succeed();
   }
   @GameTest(template="empty") public static void dynamicRecipesAreNotExpandedAsStaticAcquisition(GameTestHelper h){
      var dynamic=new ShapelessRecipe(id("test:dynamic"),"",CraftingBookCategory.MISC,new ItemStack(Items.STICK),NonNullList.of(Ingredient.EMPTY,Ingredient.of(Items.OAK_PLANKS))){
         @Override public boolean isSpecial(){return true;}
         @Override public ItemStack getResultItem(RegistryAccess access){throw new AssertionError("Special recipe must not be evaluated");}
      };
      var lines=describe(h,List.of(dynamic),Map.of(),Items.STICK,1);
      h.assertTrue(lines.stream().noneMatch(line->line.startsWith("Recipe test:dynamic")) && lines.stream().anyMatch(line->line.contains("does NOT mean the item is unobtainable")),"Dynamic acquisition was fabricated");h.succeed();
   }
   @GameTest(template="empty") public static void matchingRoutesHaveStableOrderingAndAnExplicitLimit(GameTestHelper h){
      List<Recipe<?>> recipes=new ArrayList<>();for(int i=5;i>=0;i--)recipes.add(recipe("route_"+i,new ItemStack(Items.STICK),Ingredient.of(Items.OAK_PLANKS)));
      var lines=describe(h,recipes,Map.of(),Items.STICK,1);var routes=lines.stream().filter(line->line.startsWith("Recipe test:")).toList();
      h.assertTrue(routes.size()==AcquisitionRoutes.MAX_ROUTES && routes.get(0).contains("route_0") && routes.get(3).contains("route_3")
         && lines.stream().anyMatch(line->line.contains("Additional matching recipes omitted")),"Route order/limit inconsistent");h.succeed();
   }
   @GameTest(template="empty") public static void resultAndIngredientNbtAreNotMutated(GameTestHelper h){
      var output=new ItemStack(Items.STICK);output.getOrCreateTag().putString("fixture","preserve");var input=new ItemStack(Items.OAK_PLANKS);input.getOrCreateTag().putInt("fixture",4);
      var beforeOutput=output.save(new CompoundTag());var beforeInput=input.save(new CompoundTag());var lines=describe(h,List.of(recipe("nbt",output,Ingredient.of(input))),Map.of(),Items.STICK,1);
      h.assertTrue(output.save(new CompoundTag()).equals(beforeOutput) && input.save(new CompoundTag()).equals(beforeInput)
         && lines.stream().anyMatch(line->line.contains("Registered output carries NBT")),"Provider stacks modified or NBT result treated as an exact plan match");h.succeed();
   }
   @GameTest(template="empty") public static void scanLimitIsDisclosedInsteadOfClaimingExhaustiveSearch(GameTestHelper h){
      var other=recipe("other",new ItemStack(Items.STICK),Ingredient.of(Items.OAK_PLANKS));List<Recipe<?>> many=new ArrayList<>(Collections.nCopies(AcquisitionRoutes.MAX_SCAN,other));many.add(recipe("late",new ItemStack(Items.APPLE),Ingredient.of(Items.OAK_PLANKS)));
      var lines=describe(h,many,Map.of(),Items.APPLE,1);h.assertTrue(lines.stream().anyMatch(line->line.contains("scan safety limit")) && lines.stream().noneMatch(line->line.startsWith("Recipe test:late")),"Bounded scan claimed exhaustive coverage");h.succeed();
   }
   @GameTest(template="empty") public static void acquireSectionRoundTripsAndKeepsReportBounds(GameTestHelper h){
      var report=new EquipmentPlanning.Report("Target","Base",0,1,"chest",List.of(),List.of(),List.of(),List.of(),List.of("x".repeat(1000)));
      var packet=new EquipmentPlanningSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),report);var buffer=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{EquipmentPlanningSnapshotPacket.encode(packet,buffer);var decoded=EquipmentPlanningSnapshotPacket.decode(buffer);
         h.assertTrue(packet.equals(decoded) && decoded.report().acquisition().get(0).length()==EquipmentPlanning.MAX_LINE_LENGTH,"Acquire metadata lost or unbounded on wire");}finally{buffer.release();}h.succeed();
   }
   @GameTest(template="empty") public static void plannedTargetUsesServerQuantityAndDoesNotEditBook(GameTestHelper h){
      var player=h.makeMockPlayer();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireBuildPlans.change(player,book,0,GrimoireBuildPlans.Action.CREATE,GrimoireBuildPlans.NONE,"Acquire",0);
      var plan=GrimoireBuildPlans.list(book).get(0);GrimoireBuildPlans.change(player,book,GrimoireBuildPlans.revision(book),GrimoireBuildPlans.Action.ADD_ITEM,plan.id(),"minecraft:diamond_chestplate",2);
      var before=book.save(new CompoundTag());var report=EquipmentPlanning.inspectTarget(player,book,plan.id(),GrimoireBuildPlans.revision(book),0,0,-1);
      h.assertTrue(report.acquisition().stream().anyMatch(line->line.contains("goal 2")) && before.equals(book.save(new CompoundTag())),"Acquisition did not use frozen server target or edited book");h.succeed();
   }
}
