package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import io.redspace.ironsspellbooks.api.item.UpgradeData;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import static com.blueeyespark.schoolequipment.grimoire.JointOrbGoalAudit.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class JointOrbGoalGameTests {
   private static ResourceLocation id(String path){return ResourceLocation.tryParse("test:"+path);}
   private static Demand goal(String orb,int desired,int installed,double step,double cap){return new Demand(id(orb),id("attribute"),desired,installed,step,cap);}
   private static Result evaluate(List<Demand> goals,Map<ResourceLocation,Double> used,int total,int nativeLimit){return JointOrbGoalAudit.evaluate(goals,used,total,nativeLimit,true);}
   private static boolean has(List<String> lines,String text){return lines.stream().anyMatch(s->s.contains(text));}
   @GameTest(template="empty") public static void jointGoalsUseDeficitsInsteadOfReaddingInstalledInvestment(GameTestHelper h){
      var r=evaluate(List.of(goal("a",3,2,1,5),goal("b",2,1,1,5)),Map.of(id("attribute"),3D),3,10);
      h.assertTrue(r.status()==Status.FITS&&r.remaining()==2,"Installed totals were added a second time");h.succeed();
   }
   @GameTest(template="empty") public static void combinedGoalsCatchSharedCapDespiteIndividuallyFitting(GameTestHelper h){
      var r=evaluate(List.of(goal("a",3,0,1,5),goal("b",3,0,1,5)),Map.of(),0,10);
      h.assertTrue(r.status()==Status.BLOCKED&&r.reason().contains("shared attribute"),"Independent goals bypassed shared cap");h.succeed();
   }
   @GameTest(template="empty") public static void alreadyMetGoalsRemainMetWithoutDemandingUnusedEligibility(GameTestHelper h){
      var r=JointOrbGoalAudit.evaluate(List.of(goal("a",2,3,1,1)),Map.of(id("attribute"),3D),3,1,false);
      h.assertTrue(r.status()==Status.MET&&r.remaining()==0,"Already satisfied saved count became a new impossible application");h.succeed();
   }
   @GameTest(template="empty") public static void mixedGoalsFitByApplyingUncappedBeforeCapped(GameTestHelper h){
      var uncapped=new Demand(id("native"),id("other"),2,0,1,-1);
      var r=evaluate(List.of(goal("a",3,0,1,5),uncapped),Map.of(),0,2);
      h.assertTrue(r.status()==Status.FITS&&r.nativeFirst()&&r.remaining()==5,"Legal application order falsely exceeded native cap");h.succeed();
   }
   @GameTest(template="empty") public static void installedCappedInvestmentCannotBeReorderedToFitNewNativeOrbs(GameTestHelper h){
      var r=evaluate(List.of(new Demand(id("native"),id("other"),2,0,1,-1)),Map.of(id("attribute"),1D),1,2);
      h.assertTrue(r.status()==Status.BLOCKED&&r.reason().contains("native total"),"Existing capped investment was ignored by the native gate");h.succeed();
   }
   @GameTest(template="empty") public static void cappedGoalsCanContinueWhenNativeGoalIsAlreadyMetAtTotalLimit(GameTestHelper h){
      var r=evaluate(List.of(goal("a",2,0,1,5),new Demand(id("native"),id("other"),2,2,1,-1)),Map.of(id("other"),2D),2,2);
      h.assertTrue(r.status()==Status.FITS&&!r.nativeFirst()&&r.remaining()==2,"Native limit incorrectly blocked supported capped continuation");h.succeed();
   }
   @GameTest(template="empty") public static void signedStepsStillConsumeAbsoluteSharedBudget(GameTestHelper h){
      var r=evaluate(List.of(goal("a",3,0,1,5),goal("b",3,0,-1,5)),Map.of(),0,10);
      h.assertTrue(r.status()==Status.BLOCKED,"Opposite signs canceled shared native magnitude budget");h.succeed();
   }
   @GameTest(template="empty") public static void unrelatedInstalledMagnitudeCountsForGoalAttribute(GameTestHelper h){
      var r=evaluate(List.of(goal("a",2,0,1,5)),Map.of(id("attribute"),4D),4,10);
      h.assertTrue(r.status()==Status.BLOCKED,"Unplanned installed orb magnitude was discarded");h.succeed();
   }
   @GameTest(template="empty") public static void jointCountsCannotOverflowNativeIntegerRange(GameTestHelper h){
      var r=evaluate(List.of(goal("a",1,0,1,5)),Map.of(),Integer.MAX_VALUE,Integer.MAX_VALUE);
      h.assertTrue(r.status()==Status.UNAVAILABLE&&r.reason().contains("overflow"),"Overflowing total became feasible");h.succeed();
   }
   @GameTest(template="empty") public static void invalidOrDuplicateGoalDataFailsClosed(GameTestHelper h){
      for(var goals:List.of(List.of(goal("a",0,0,1,5)),List.of(goal("a",1,1,1,5)),List.of(goal("a",1,0,1,5),goal("a",2,0,1,5))))
         h.assertTrue(evaluate(goals,Map.of(),0,10).status()==Status.UNAVAILABLE,"Invalid/duplicate goal accepted");h.succeed();
   }
   @GameTest(template="empty") public static void nonfiniteAndOverflowingProviderArithmeticIsUnknown(GameTestHelper h){
      for(double amount:new double[]{Double.NaN,Double.POSITIVE_INFINITY,Double.MAX_VALUE})h.assertTrue(evaluate(List.of(goal("a",64,0,amount,5)),Map.of(),0,10).status()==Status.UNAVAILABLE,"Unsafe amount became a cap conflict or feasible budget");
      h.assertTrue(evaluate(List.of(goal("a",1,0,1,5)),Map.of(id("attribute"),Double.POSITIVE_INFINITY),0,10).status()==Status.UNAVAILABLE,"Unsafe installed magnitude accepted");h.succeed();
   }
   @GameTest(template="empty") public static void missingApplicationsRequireActualItemEligibility(GameTestHelper h){
      var r=JointOrbGoalAudit.evaluate(List.of(goal("a",1,0,1,5)),Map.of(),0,10,false);
      h.assertTrue(r.status()==Status.BLOCKED&&r.reason().contains("eligible"),"Numerical capacity implied eligible equipment");h.succeed();
   }
   private static GrimoireBuildPlans.Target target(ResourceLocation orb){return new GrimoireBuildPlans.Target(GrimoireBuildPlans.Kind.UPGRADE,ResourceLocation.tryParse("minecraft:diamond_helmet"),orb,1);}
   private static ResourceLocation liveOrb(GameTestHelper h){var registry=h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);return registry.keySet().stream().filter(id->EquipmentPlanning.remaining(UpgradeData.NONE,registry.get(id))>0).findFirst().orElseThrow();}
   @GameTest(template="empty") public static void ownedJointReportPreservesNativeDataAndUsesExactSavedGoal(GameTestHelper h){
      var orb=liveOrb(h);var item=new ItemStack(Items.DIAMOND_HELMET);var upgrades=new CompoundTag();upgrades.putInt(orb.toString(),1);var root=new CompoundTag();root.put(UpgradeData.UPGRADES,upgrades);root.putString(UpgradeData.SLOT,"head");item.getOrCreateTag().put(UpgradeData.NBT,root);
      var before=item.save(new CompoundTag());var lines=JointOrbGoalAudit.inspect(item,List.of(target(orb)),h.getLevel().registryAccess(),true);
      h.assertTrue(has(lines,"ONE owned variant")&&has(lines,"Joint result: MET")&&has(lines,"installed on this copy 1")&&before.equals(item.save(new CompoundTag())),"Owned report rewrote data or lost exact goal counts");h.succeed();
   }
   @GameTest(template="empty") public static void missingDefinitionAndMalformedInvestmentNeverBecomeFreshCapacity(GameTestHelper h){
      var item=new ItemStack(Items.DIAMOND_HELMET);var missing=JointOrbGoalAudit.inspect(item,List.of(target(id("missing_orb"))),h.getLevel().registryAccess(),true);
      item.getOrCreateTag().putString(UpgradeData.NBT,"invalid");var before=item.save(new CompoundTag());var malformed=JointOrbGoalAudit.inspect(item,List.of(target(liveOrb(h))),h.getLevel().registryAccess(),true);
      h.assertTrue(has(missing,"UNAVAILABLE")&&has(malformed,"UNAVAILABLE")&&!has(malformed,"Joint result: FITS")&&before.equals(item.save(new CompoundTag())),"Unknown investment became a fresh fitting build");h.succeed();
   }
   @GameTest(template="empty") public static void baseReportNeverClaimsOwnedCompletionOrChecksOtherItemGoals(GameTestHelper h){
      var item=new ItemStack(Items.DIAMOND_HELMET);var orb=liveOrb(h);var lines=JointOrbGoalAudit.inspect(item,List.of(target(orb)),h.getLevel().registryAccess(),false);
      h.assertTrue(has(lines,"BASE EXAMPLE ONLY")&&!has(lines,"Joint result: MET")&&has(lines,"not XP")
         &&JointOrbGoalAudit.inspect(new ItemStack(Items.DIRT),List.of(target(orb)),h.getLevel().registryAccess(),true).isEmpty(),"Base or unrelated item claimed a completed build");h.succeed();
   }
   @GameTest(template="empty") public static void planningInspectorPrependsJointSavedGoalReportWithoutBookEdits(GameTestHelper h){
      var p=h.makeMockPlayer();var book=new ItemStack(com.blueeyespark.schoolequipment.registry.ModItems.MASTER_GRIMOIRE.get());var orb=liveOrb(h);
      GrimoireBuildPlans.change(p,book,0,GrimoireBuildPlans.Action.CREATE,GrimoireBuildPlans.NONE,"Joint",0);var plan=GrimoireBuildPlans.list(book).get(0).id();
      GrimoireBuildPlans.change(p,book,GrimoireBuildPlans.revision(book),GrimoireBuildPlans.Action.ADD_ITEM,plan,"minecraft:diamond_helmet",1);
      GrimoireBuildPlans.change(p,book,GrimoireBuildPlans.revision(book),GrimoireBuildPlans.Action.ADD_UPGRADE,plan,"minecraft:diamond_helmet|"+orb,1);
      var before=book.save(new CompoundTag());var report=EquipmentPlanning.inspectTarget(p,book,plan,GrimoireBuildPlans.revision(book),0,0,-1);
      h.assertTrue(report.orbs().get(0).startsWith("JOINT SAVED ORB GOALS")&&has(report.orbs(),"Individual routes below")&&before.equals(book.save(new CompoundTag())),"Inspector did not connect saved goals or mutated the plan");h.succeed();
   }
   @GameTest(template="empty") public static void mixedGoalsBelowNativeTotalDoNotClaimOrderIsRequired(GameTestHelper h){
      var r=evaluate(List.of(goal("a",1,0,1,5),new Demand(id("native"),id("other"),1,0,1,-1)),Map.of(),0,10);
      h.assertTrue(r.status()==Status.FITS&&!r.nativeFirst(),"Safe mixed plan claimed an unnecessary ordering restriction");h.succeed();
   }
   @GameTest(template="empty") public static void freshBudgetRejectsNonfiniteProductsWithoutInventingAConflict(GameTestHelper h){
      var unsafe=new io.redspace.ironsspellbooks.item.armor.UpgradeOrbType(net.minecraft.core.Holder.direct(net.minecraft.world.entity.ai.attributes.Attributes.LUCK),Double.MAX_VALUE,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION,Optional.empty());
      var warning=UpgradeGoalBudget.warning(List.of(new UpgradeGoalBudget.Demand(unsafe,64)),1000);
      h.assertTrue(warning.contains("unavailable")&&!warning.contains("CONFLICT"),"Nonfinite budget math became a genuine cap conflict");h.succeed();
   }
}
