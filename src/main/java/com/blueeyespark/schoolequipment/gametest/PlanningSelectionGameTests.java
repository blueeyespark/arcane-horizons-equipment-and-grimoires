package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.redspace.ironsspellbooks.api.item.UpgradeData;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.*;
import static com.blueeyespark.schoolequipment.grimoire.GrimoireBuildPlans.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class PlanningSelectionGameTests {
   private static final ResourceLocation HELMET=ResourceLocation.tryParse("minecraft:diamond_helmet"),
      BOOTS=ResourceLocation.tryParse("minecraft:iron_boots");
   private static ItemStack fixture(GameTestHelper h) {
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get()); GrimoireData.persistBookId(book,UUID.randomUUID());
      GrimoireData.setInsight(book,1234); var p=h.makeMockPlayer();
      change(p,book,0,Action.CREATE,NONE,"Stable order",0); var id=list(book).get(0).id();
      change(p,book,revision(book),Action.ADD_ITEM,id,HELMET.toString(),1);
      change(p,book,revision(book),Action.ADD_ITEM,id,BOOTS.toString(),1); return book;
   }
   private static ResourceLocation orb(GameTestHelper h) {
      var registry=h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
      return registry.keySet().stream().filter(id -> EquipmentPlanning.remaining(UpgradeData.NONE,registry.get(id))>=1).findFirst().orElseThrow();
   }
   private static BuildPlanProgress.Row row(Kind kind,ResourceLocation item) {
      return new BuildPlanProgress.Row(new Target(kind,item,kind==Kind.ITEM?null:ResourceLocation.tryParse("test:reference"),1),0,true,"");
   }
   private static BuildPlanProgress.Snapshot snapshot(UUID plan,BuildPlanProgress.Row... rows) {
      return new BuildPlanProgress.Snapshot(7,NONE,List.of(new BuildPlanProgress.View(plan,"Selection",List.of(rows))));
   }
   @GameTest(template="empty")
   public static void itemQuantityEditPreservesOrderAndLinkedGoals(GameTestHelper h) {
      var b=fixture(h); var id=list(b).get(0).id(); var p=h.makeMockPlayer();
      h.assertTrue(change(p,b,revision(b),Action.ADD_UPGRADE,id,HELMET+"|"+orb(h),1).success(),"Goal fixture failed");
      var before=list(b).get(0).targets();
      h.assertTrue(change(p,b,revision(b),Action.ADD_ITEM,id,HELMET.toString(),3).success(),"Quantity update failed");
      var after=list(b).get(0).targets();
      h.assertTrue(after.size()==3 && after.get(0).id().equals(HELMET) && after.get(0).amount()==3
         && after.subList(1,3).equals(before.subList(1,3)) && GrimoireData.insight(b)==1234,"Edit reordered targets, dropped goals or spent Insight"); h.succeed();
   }
   @GameTest(template="empty")
   public static void updatingOrbGoalPreservesItsRow(GameTestHelper h) {
      var b=fixture(h); var id=list(b).get(0).id(); var p=h.makeMockPlayer(); String reference=HELMET+"|"+orb(h);
      h.assertTrue(change(p,b,revision(b),Action.ADD_UPGRADE,id,reference,1).success(),"Goal fixture failed");
      change(p,b,revision(b),Action.ADD_ITEM,id,"minecraft:diamond_sword",1);
      var before=list(b).get(0).targets();
      h.assertTrue(change(p,b,revision(b),Action.ADD_UPGRADE,id,reference,1).success()
         && list(b).get(0).targets().equals(before),"Orb update reordered the plan"); h.succeed();
   }
   @GameTest(template="empty")
   public static void fullPlanAllowsInPlaceQuantityEdit(GameTestHelper h) {
      var b=fixture(h); var id=list(b).get(0).id(); var p=h.makeMockPlayer();
      for (var item : BuiltInRegistries.ITEM) {
         if (list(b).get(0).targets().size()==MAX_TARGETS) break;
         var key=BuiltInRegistries.ITEM.getKey(item);
         if (!new ItemStack(item).isEmpty() && !key.equals(HELMET) && !key.equals(BOOTS))
            change(p,b,revision(b),Action.ADD_ITEM,id,key.toString(),1);
      }
      h.assertTrue(list(b).get(0).targets().size()==MAX_TARGETS && change(p,b,revision(b),Action.ADD_ITEM,id,HELMET.toString(),2).success()
         && list(b).get(0).targets().get(0).id().equals(HELMET) && list(b).get(0).targets().get(0).amount()==2,"Full-plan edit appended or rejected an existing target"); h.succeed();
   }
   @GameTest(template="empty")
   public static void rebindFindsExactItemAfterRowsMove(GameTestHelper h) {
      var id=UUID.randomUUID(); var next=snapshot(id,row(Kind.ITEM,BOOTS),row(Kind.UPGRADE,HELMET),row(Kind.ITEM,HELMET));
      h.assertTrue(PlanningSelection.itemIndex(next,id,HELMET)==2,"Selection followed old row or orb goal instead of item identity"); h.succeed();
   }
   @GameTest(template="empty")
   public static void removedItemNeverFallsBackToAnotherTarget(GameTestHelper h) {
      var id=UUID.randomUUID(); var next=snapshot(id,row(Kind.ITEM,BOOTS),row(Kind.UPGRADE,HELMET));
      h.assertTrue(PlanningSelection.itemIndex(next,id,HELMET)==-1 && PlanningSelection.itemIndex(next,id,null)==-1,"Removed item rebound to a different target"); h.succeed();
   }
   @GameTest(template="empty")
   public static void selectionCannotCrossPlanIdentity(GameTestHelper h) {
      var id=UUID.randomUUID(); var next=snapshot(id,row(Kind.ITEM,HELMET));
      h.assertTrue(PlanningSelection.itemIndex(next,UUID.randomUUID(),HELMET)==-1 && PlanningSelection.itemIndex(next,id,HELMET)==0,"Selection crossed plan identity"); h.succeed();
   }
}
