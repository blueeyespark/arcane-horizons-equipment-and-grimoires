package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class PlanMaterials120GameTests {
   private static ResourceLocation id(String path){return ResourceLocation.tryParse("minecraft:"+path);}
   private static GrimoireBuildPlans.Target item(String path,int amount){return new GrimoireBuildPlans.Target(GrimoireBuildPlans.Kind.ITEM,id(path),null,amount);}
   private static PlanMaterialAllocation.Requirement req(int units,ResourceLocation... choices){return new PlanMaterialAllocation.Requirement(List.of(choices),units);}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Unsafe bound accepted");}
   @GameTest(template="empty") public static void wholePlanCannotAllocateSameUnitToTwoRecipes(GameTestHelper h){
      var r=PlanMaterialAllocation.preview(List.of(req(2,id("oak_planks")),req(2,id("oak_planks"))),Map.of(id("oak_planks"),3));
      h.assertTrue(r.required()==4&&r.assigned()==3&&r.missing()==1,"Whole-plan supply double counted");h.succeed();
   }
   @GameTest(template="empty") public static void wholePlanReassignsFlexibleSlotsForRestrictedRecipe(GameTestHelper h){
      var r=PlanMaterialAllocation.preview(List.of(req(1,id("birch_planks"),id("oak_planks")),req(1,id("birch_planks"))),Map.of(id("birch_planks"),1,id("oak_planks"),1));
      h.assertTrue(r.assigned()==2&&r.groups().get(1).assigned()==1,"Shared allocator failed to reassign flexible supply");h.succeed();
   }
   @GameTest(template="empty") public static void wholePlanRetainsLargeTagAlternativesAndRejectsOverBound(GameTestHelper h){
      List<ResourceLocation> options=new ArrayList<>();for(int i=0;i<128;i++)options.add(id("choice_"+i));
      var r=PlanMaterialAllocation.preview(List.of(new PlanMaterialAllocation.Requirement(options,2)),Map.of(options.get(127),1));
      h.assertTrue(r.assigned()==1&&r.groups().get(0).choices().size()==128,"Large alternative list silently truncated");
      options.add(id("choice_128"));rejects(h,()->new PlanMaterialAllocation.Requirement(options,1));rejects(h,()->new PlanMaterialAllocation.Requirement(List.of(id("stone")),65));h.succeed();
   }
   @GameTest(template="empty") public static void wholePlanKeepsOwnedGoalsBeforeAllocatingIngredients(GameTestHelper h){
      var targets=List.of(item("gold_ingot",1),item("golden_apple",1));var free=PlanMaterials.availableAfterGoals(targets,Map.of(id("gold_ingot"),8),Map.of(id("gold_ingot"),8));
      h.assertTrue(free.get(id("gold_ingot"))==7&&PlanMaterialAllocation.preview(List.of(req(8,id("gold_ingot"))),free).missing()==1,"Keep goal spent on crafting ingredients");
      free=PlanMaterials.availableAfterGoals(targets,Map.of(id("gold_ingot"),9),Map.of(id("gold_ingot"),8));h.assertTrue(free.get(id("gold_ingot"))==8,"Outside-main ownership was not counted toward keep goal");h.succeed();
   }
   @GameTest(template="empty") public static void wholePlanRecipeBatchesAndUnresolvedGoalsRemainExplicit(GameTestHelper h){
      var inputs=NonNullList.of(Ingredient.EMPTY,Ingredient.of(Items.OAK_LOG));
      var recipe=new ShapelessRecipe(id("test_materials"),"",CraftingBookCategory.MISC,new ItemStack(Items.OAK_PLANKS,4),inputs);
      var plan=new GrimoireBuildPlans.Plan(UUID.randomUUID(),"Materials",List.of(item("oak_planks",5),item("diamond",1)));
      var report=PlanMaterials.describe(h.getLevel().registryAccess(),List.of(recipe),plan,Map.of(),Map.of(id("oak_log"),1));
      h.assertTrue(report.available()&&report.lines().stream().anyMatch(s->s.contains("batches 2")&&s.contains("excess 3"))&&report.lines().stream().anyMatch(s->s.contains("Unresolved/out-of-scope targets: 1"))&&report.lines().stream().anyMatch(s->s.contains("Allocated 1 / 2")),"Batch or unresolved evidence inaccurate");h.succeed();
   }
   @GameTest(template="empty") public static void materialSnapshotRoundTripRequiresExactCorrelation(GameTestHelper h){
      UUID book=UUID.randomUUID(),request=UUID.randomUUID(),plan=UUID.randomUUID();var p=new PlanMaterialsSnapshotPacket(book,request,plan,7,PlanMaterials.unavailable("Preserved"));var b=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{PlanMaterialsSnapshotPacket.encode(p,b);var decoded=PlanMaterialsSnapshotPacket.decode(b);h.assertTrue(decoded.equals(p)&&b.readableBytes()==0&&decoded.matches(book,request,plan,7)&&!decoded.matches(book,UUID.randomUUID(),plan,7)&&!decoded.matches(book,request,plan,8),"Material snapshot correlation failed");}finally{b.release();}
      rejects(h,()->new RequestPlanMaterialsPacket(GrimoireBuildPlans.NONE,request,plan,0));h.succeed();
   }
   @GameTest(template="empty") public static void materialPageCompactBoundsKeepBodyAboveFooter(GameTestHelper h){
      h.assertTrue(!PlanMaterialsLayout.of(319,224).usable()&&!PlanMaterialsLayout.of(320,223).usable(),"Unsupported layout accepted");
      for(int height:new int[]{224,300,410}){var layout=PlanMaterialsLayout.of(320,height);h.assertTrue(layout.usable()&&PlanMaterialsLayout.BODY_Y+layout.rows()*11<=height-52,"Material rows overlap footer");}h.succeed();
   }
}
