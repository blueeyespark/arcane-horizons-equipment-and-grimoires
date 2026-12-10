package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class RecursiveAcquisitionGameTests{
   private static ResourceLocation id(String text){return ResourceLocation.tryParse(text);}
   private static ResourceLocation item(Item value){return BuiltInRegistries.ITEM.getKey(value);}
   private static ShapelessRecipe recipe(String name,Item output,int count,Ingredient... inputs){return new ShapelessRecipe(id("test:"+name),"",CraftingBookCategory.MISC,new ItemStack(output,count),NonNullList.of(Ingredient.EMPTY,inputs));}
   private static Ingredient input(Item value){return Ingredient.of(value);}
   private static RecursiveAcquisitionRoutes.Report inspect(GameTestHelper h,List<? extends Recipe<?>> recipes,Map<ResourceLocation,Integer> stock,Item target,int desired){return RecursiveAcquisitionRoutes.describe(h.getLevel().registryAccess(),recipes,stock,item(target),desired);}
   @GameTest(template="empty") public static void recursiveRoutesExpandRoundedBatchesAcrossMultipleLevels(GameTestHelper h){
      var recipes=List.of(recipe("chest",Items.CHEST,1,input(Items.STICK)),recipe("stick",Items.STICK,4,input(Items.OAK_PLANKS),input(Items.OAK_PLANKS)),recipe("planks",Items.OAK_PLANKS,4,input(Items.OAK_LOG)));
      var result=inspect(h,recipes,Map.of(),Items.CHEST,5);
      h.assertTrue(result.recipeSteps()==3&&!result.limited()&&result.leafNeeds().equals(Map.of(item(Items.OAK_LOG),1)),"Recursive batches did not expand 5 chests -> 8 sticks -> 4 planks -> 1 log: "+result);h.succeed();
   }
   @GameTest(template="empty") public static void recursiveRoutesShareHeldUnitsOnceAndDoNotChangeInputStock(GameTestHelper h){
      var recipes=List.of(recipe("root",Items.CHEST,1,input(Items.APPLE),input(Items.TORCH)),recipe("apple",Items.APPLE,1,input(Items.OAK_PLANKS)),recipe("torch",Items.TORCH,1,input(Items.OAK_PLANKS)));
      var stock=new HashMap<ResourceLocation,Integer>();stock.put(item(Items.OAK_PLANKS),1);var before=Map.copyOf(stock);
      var result=inspect(h,recipes,stock,Items.CHEST,1);
      h.assertTrue(result.leafNeeds().equals(Map.of(item(Items.OAK_PLANKS),1))&&stock.equals(before),"A held ingredient was reused across branches or stock changed: "+result);h.succeed();
   }
   @GameTest(template="empty") public static void recursiveRoutesReuseOnlyHypotheticalIntermediateSurplus(GameTestHelper h){
      var recipes=List.of(recipe("root",Items.CHEST,1,input(Items.STICK),input(Items.TORCH)),recipe("sticks",Items.STICK,4,input(Items.OAK_PLANKS)),recipe("torches",Items.TORCH,4,input(Items.STICK),input(Items.COAL)));
      var result=inspect(h,recipes,Map.of(),Items.CHEST,1);
      h.assertTrue(result.leafNeeds().equals(Map.of(item(Items.OAK_PLANKS),1,item(Items.COAL),1))&&result.lines().stream().anyMatch(line->line.contains("hypothetical surplus 1"))&&result.lines().stream().anyMatch(line->line.contains("NOT READY/craftable")),"Intermediate surplus was lost or presented as native crafting: "+result);h.succeed();
   }
   @GameTest(template="empty") public static void recursiveCyclesRemainExplicitlyUnresolvedWithoutInventedOutputs(GameTestHelper h){
      var result=inspect(h,List.of(recipe("a",Items.STICK,1,input(Items.OAK_PLANKS)),recipe("b",Items.OAK_PLANKS,1,input(Items.STICK))),Map.of(),Items.STICK,1);
      h.assertTrue(result.limited()&&result.visitedNodes()==3&&result.leafNeeds().equals(Map.of(item(Items.STICK),1))&&result.lines().stream().anyMatch(line->line.contains("CYCLE:")),"Recipe cycle fabricated completion or ran unbounded: "+result);h.succeed();
   }
   @GameTest(template="empty") public static void recursiveDepthAndQuantityBoundsKeepUnresolvedRequirements(GameTestHelper h){
      var chain=List.of(recipe("a",Items.CHEST,1,input(Items.STICK)),recipe("b",Items.STICK,1,input(Items.OAK_PLANKS)),recipe("c",Items.OAK_PLANKS,1,input(Items.OAK_LOG)),recipe("d",Items.OAK_LOG,1,input(Items.COAL)),recipe("e",Items.COAL,1,input(Items.DIAMOND)));
      var depth=inspect(h,chain,Map.of(),Items.CHEST,1);h.assertTrue(depth.limited()&&depth.leafNeeds().equals(Map.of(item(Items.COAL),1))&&depth.lines().stream().anyMatch(line->line.contains("DEPTH LIMIT")),"Depth bound omitted unresolved child requirement");
      Ingredient[] sticks=new Ingredient[9],planks=new Ingredient[9],coal=new Ingredient[9],diamonds=new Ingredient[9];Arrays.fill(sticks,input(Items.STICK));Arrays.fill(planks,input(Items.OAK_PLANKS));Arrays.fill(coal,input(Items.COAL));Arrays.fill(diamonds,input(Items.DIAMOND));
      var quantity=inspect(h,List.of(recipe("a",Items.CHEST,1,sticks),recipe("b",Items.STICK,1,planks),recipe("c",Items.OAK_PLANKS,1,coal),recipe("d",Items.COAL,1,diamonds)),Map.of(),Items.CHEST,64);
      h.assertTrue(quantity.limited()&&quantity.leafNeeds().equals(Map.of(item(Items.COAL),46656))&&quantity.lines().stream().anyMatch(line->line.contains("QUANTITY LIMIT")),"Multiplicative quantity bound overflowed or hid unresolved intermediate");h.succeed();
   }
   @GameTest(template="empty") public static void recursiveNodeAndDisplayBoundsNeverBecomeExhaustiveClaims(GameTestHelper h){
      var items=BuiltInRegistries.ITEM.stream().filter(value->value!=Items.AIR).limit(19).toList();var recipes=new ArrayList<Recipe<?>>();
      var children=new Ingredient[9];for(int i=0;i<9;i++)children[i]=input(items.get(i+1));recipes.add(recipe("root",items.get(0),1,children));
      for(int i=1;i<=9;i++){var leaves=new Ingredient[9];for(int j=0;j<9;j++)leaves[j]=input(items.get(j+10));recipes.add(recipe("child_"+i,items.get(i),1,leaves));}
      var result=inspect(h,recipes,Map.of(),items.get(0),1);
      h.assertTrue(result.limited()&&result.visitedNodes()==RecursiveAcquisitionRoutes.MAX_NODES&&result.lines().size()<=RecursiveAcquisitionRoutes.MAX_LINES&&result.lines().stream().anyMatch(line->line.contains("INCOMPLETE:")),"Node/display limit lost or claimed exhaustive material coverage");h.succeed();
   }
   @GameTest(template="empty") public static void recursiveAlternativeChoiceUsesHeldStockAndKeepsRecipeOrderingStable(GameTestHelper h){
      var first=recipe("a",Items.CHEST,1,Ingredient.of(Items.OAK_PLANKS,Items.BIRCH_PLANKS));var second=recipe("z",Items.CHEST,1,input(Items.DIAMOND));
      var result=inspect(h,List.of(second,first),Map.of(item(Items.OAK_PLANKS),1),Items.CHEST,1);
      h.assertTrue(result.leafNeeds().isEmpty()&&result.lines().stream().anyMatch(line->line.contains("Selected test:a"))&&result.lines().stream().noneMatch(line->line.contains("Selected test:z")),"Held alternative or deterministic recipe ordering changed");h.succeed();
   }
   @GameTest(template="empty") public static void recursiveTaggedAndSpecialRecipesNeverBecomeStaticRequirements(GameTestHelper h){
      var tagged=new ItemStack(Items.STICK);tagged.getOrCreateTag().putString("fixture","preserve");var before=tagged.save(new CompoundTag());
      var recipe=new ShapelessRecipe(id("test:tagged"),"",CraftingBookCategory.MISC,tagged,NonNullList.of(Ingredient.EMPTY,input(Items.OAK_PLANKS)));
      var special=new ShapelessRecipe(id("test:special"),"",CraftingBookCategory.MISC,new ItemStack(Items.STICK),NonNullList.of(Ingredient.EMPTY,input(Items.DIAMOND))){
         @Override public boolean isSpecial(){return true;}
         @Override public ItemStack getResultItem(RegistryAccess access){throw new AssertionError("Special recipe must not be sampled");}
      };
      var result=inspect(h,List.of(recipe,special),Map.of(),Items.STICK,1);
      h.assertTrue(result.recipeSteps()==0&&result.leafNeeds().equals(Map.of(item(Items.STICK),1))&&before.equals(tagged.save(new CompoundTag()))&&result.lines().stream().anyMatch(line->line.contains("excluded")),"Tagged/special output was inferred or provider stack mutated");h.succeed();
   }
   @GameTest(template="empty") public static void recursiveProviderFailuresAndScanLimitsPreserveUsableBoundedEvidence(GameTestHelper h){
      var unsafe=new ShapelessRecipe(id("test:unsafe"),"",CraftingBookCategory.MISC,new ItemStack(Items.STICK),NonNullList.of(Ingredient.EMPTY,input(Items.DIAMOND))){@Override public ItemStack getResultItem(RegistryAccess access){throw new IllegalStateException("fixture");}};
      var safe=recipe("safe",Items.STICK,1,input(Items.OAK_PLANKS));var result=inspect(h,List.of(unsafe,safe),Map.of(),Items.STICK,1);
      h.assertTrue(result.recipeSteps()==1&&result.leafNeeds().equals(Map.of(item(Items.OAK_PLANKS),1)),"Unsafe provider suppressed safe static evidence");
      var many=new ArrayList<Recipe<?>>(Collections.nCopies(RecursiveAcquisitionRoutes.MAX_SCAN,safe));many.add(recipe("late",Items.CHEST,1,input(Items.STICK)));
      var limited=inspect(h,many,Map.of(),Items.CHEST,1);h.assertTrue(limited.limited()&&limited.recipeSteps()==0&&limited.lines().stream().anyMatch(line->line.contains("INCOMPLETE:")),"Scan bound claimed no unseen acquisition routes");h.succeed();
   }
   @GameTest(template="empty") public static void acquisitionRecursiveIntegrationReservesExistingTargetsAndRecognizesWornOwnership(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var held=new ItemStack(Items.CHEST);player.getInventory().setItem(0,held);var before=held.save(new CompoundTag());
      var partial=AcquisitionRoutes.inspect(player,item(Items.CHEST),3);
      h.assertTrue(partial.stream().anyMatch(line->line.contains("Additional target copies required: 2"))&&partial.stream().anyMatch(line->line.contains("minecraft:chest | need 2 | assign main inventory 0"))&&before.equals(held.save(new CompoundTag())),"Existing goal stock was deducted twice or consumed by recursive integration");
      player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(Items.DIAMOND_HELMET));
      var worn=AcquisitionRoutes.inspect(player,item(Items.DIAMOND_HELMET),1);
      h.assertTrue(worn.stream().anyMatch(line->line.contains("Owned target stock already meets this goal"))&&worn.stream().noneMatch(line->line.contains("minecraft:diamond_helmet | need 1 | assign")),"Worn target ownership was ignored and generated a redundant acquisition scenario");h.succeed();
   }
}
