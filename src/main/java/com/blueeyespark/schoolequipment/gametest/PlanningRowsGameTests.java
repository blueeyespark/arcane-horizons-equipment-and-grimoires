package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import static com.blueeyespark.schoolequipment.grimoire.GrimoireBuildPlans.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class PlanningRowsGameTests {
   private static final ResourceLocation HELMET=ResourceLocation.tryParse("minecraft:diamond_helmet"), BOOTS=ResourceLocation.tryParse("minecraft:iron_boots"),
      ORB=ResourceLocation.tryParse("test:orb");
   private static BuildPlanProgress.Row row(Kind kind,ResourceLocation id,int desired,int owned,boolean available) {
      return new BuildPlanProgress.Row(new Target(kind,id,kind==Kind.ITEM?null:ORB,desired),owned,available,"Evidence");
   }
   private static BuildPlanProgress.View mixed() {
      return new BuildPlanProgress.View(UUID.randomUUID(),"Mixed",List.of(row(Kind.ITEM,HELMET,2,2,true),row(Kind.ITEM,BOOTS,1,0,true),
         row(Kind.ITEM,ResourceLocation.tryParse("missing:gear"),1,8,false),row(Kind.UPGRADE,HELMET,3,1,true)));
   }
   @GameTest(template="empty")
   public static void filtersPreserveAuthoritativeRowIndices(GameTestHelper h) {
      var plan=mixed();
      h.assertTrue(PlanningRows.indices(plan,PlanningRows.Filter.ALL).equals(List.of(0,1,2,3))
         && PlanningRows.indices(plan,PlanningRows.Filter.MISSING).equals(List.of(1,2,3))
         && PlanningRows.indices(plan,PlanningRows.Filter.READY).equals(List.of(0))
         && PlanningRows.indices(plan,PlanningRows.Filter.UNAVAILABLE).equals(List.of(2)),"Filter mixed readiness, availability or source indices"); h.succeed();
   }
   @GameTest(template="empty")
   public static void filteredClicksMapToSourceRowsNotVisibleOffsets(GameTestHelper h) {
      var indices=PlanningRows.indices(mixed(),PlanningRows.Filter.MISSING);
      h.assertTrue(PlanningRows.sourceIndex(indices,0,0)==1 && PlanningRows.sourceIndex(indices,1,1)==3,"Filtered click mapped to wrong target"); h.succeed();
   }
   @GameTest(template="empty")
   public static void invalidOrOverflowedFilteredRowsCannotSelectTargets(GameTestHelper h) {
      var indices=List.of(2,5);
      h.assertTrue(PlanningRows.sourceIndex(indices,-1,1)==-1 && PlanningRows.sourceIndex(indices,0,-1)==-1
         && PlanningRows.sourceIndex(indices,2,0)==-1 && PlanningRows.sourceIndex(indices,Integer.MAX_VALUE,Integer.MAX_VALUE)==-1
         && PlanningRows.sourceIndex(List.of(),0,0)==-1,"Bad offset selected a target"); h.succeed();
   }
   @GameTest(template="empty")
   public static void noPlanAndEmptyFiltersRemainEmpty(GameTestHelper h) {
      for (var filter:PlanningRows.Filter.values()) h.assertTrue(PlanningRows.indices(null,filter).isEmpty(),"Missing plan produced rows");
      var empty=new BuildPlanProgress.View(UUID.randomUUID(),"Empty",List.of());
      h.assertTrue(PlanningRows.indices(empty,PlanningRows.Filter.MISSING).isEmpty()
         && PlanningRows.Filter.UNAVAILABLE.next()==PlanningRows.Filter.ALL,"Empty filter or cycle failed"); h.succeed();
   }
   @GameTest(template="empty")
   public static void linkedGoalConfirmationOnlyAppliesToItsParentItem(GameTestHelper h) {
      var plan=mixed();
      h.assertTrue(PlanningRows.removesLinkedGoals(plan,0) && !PlanningRows.removesLinkedGoals(plan,1)
         && !PlanningRows.removesLinkedGoals(plan,3) && !PlanningRows.removesLinkedGoals(plan,99)
         && !PlanningRows.removesLinkedGoals(null,0),"Linked-goal warning applied to the wrong row"); h.succeed();
   }
   @GameTest(template="empty")
   public static void filteringDoesNotModifySnapshotAndReturnsImmutableIndices(GameTestHelper h) {
      var plan=mixed(); var before=List.copyOf(plan.rows()); var indices=PlanningRows.indices(plan,PlanningRows.Filter.READY);
      boolean immutable=false; try { indices.add(99); } catch (UnsupportedOperationException expected) { immutable=true; }
      h.assertTrue(immutable && plan.rows().equals(before),"Presentation filtering changed server data"); h.succeed();
   }
   @GameTest(template="empty")
   public static void filteredRemovalEditsOnlyTheOriginalMissingTarget(GameTestHelper h) {
      var p=h.makeMockPlayer(); ItemStack book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());
      GrimoireData.persistBookId(book,UUID.randomUUID()); GrimoireData.setInsight(book,1000);
      change(p,book,0,Action.CREATE,NONE,"Filtered edit",0); var plan=list(book).get(0).id();
      change(p,book,revision(book),Action.ADD_ITEM,plan,HELMET.toString(),1);
      change(p,book,revision(book),Action.ADD_ITEM,plan,BOOTS.toString(),1);
      p.getInventory().setItem(0,new ItemStack(Items.DIAMOND_HELMET));
      var view=BuildPlanProgress.snapshot(p,book).plans().get(0);
      int source=PlanningRows.sourceIndex(PlanningRows.indices(view,PlanningRows.Filter.MISSING),0,0);
      h.assertTrue(source==1 && change(p,book,revision(book),Action.REMOVE,plan,"",source).success()
         && list(book).get(0).targets().size()==1 && list(book).get(0).targets().get(0).id().equals(HELMET)
         && p.getInventory().countItem(Items.DIAMOND_HELMET)==1 && GrimoireData.insight(book)==1000,"Filtered removal removed another target or changed equipment/economy"); h.succeed();
   }
}
