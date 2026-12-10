package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import io.redspace.ironsspellbooks.api.item.UpgradeData;
import io.redspace.ironsspellbooks.item.UpgradeOrbTypeData;
import io.redspace.ironsspellbooks.item.armor.UpgradeOrbType;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class PlanningSupplyGameTests {
   private static List<ResourceLocation> ids(GameTestHelper h) {
      return h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY).keySet().stream().sorted().toList();
   }
   private static ItemStack orb(ResourceLocation id, int count) {
      ItemStack stack = new ItemStack(Items.STICK, count);
      UpgradeOrbTypeData.set(stack, new UpgradeOrbTypeData(ResourceKey.create(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY, id)));
      return stack;
   }
   private static UpgradeOrbType capped(GameTestHelper h) {
      return h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY).stream()
         .filter(type -> OrbUpgrades.cap(type)>=0 && EquipmentPlanning.remaining(UpgradeData.NONE,type)>=2).findFirst().orElseThrow();
   }
   @GameTest(template="empty")
   public static void sharedBaseItemKeepsDifferentOrbDefinitionsSeparate(GameTestHelper h) {
      var ids=ids(h); var a=orb(ids.get(0),2); var b=orb(ids.get(1),5);
      var beforeA=a.save(new CompoundTag()); var beforeB=b.save(new CompoundTag());
      var supply=PlanningOrbSupplies.inspect(List.of(a,b),h.getLevel().registryAccess());
      h.assertTrue(supply.count(ids.get(0))==2 && supply.count(ids.get(1))==5 && supply.unsafeStacks()==0
         && beforeA.equals(a.save(new CompoundTag())) && beforeB.equals(b.save(new CompoundTag())), "Supply merged variant definitions or changed stock"); h.succeed();
   }
   @GameTest(template="empty")
   public static void heldReagentsCountExactlyOnce(GameTestHelper h) {
      var p=h.makeMockPlayer(); var id=ids(h).get(0); p.getInventory().setItem(0,orb(id,4)); p.getInventory().selected=0;
      h.assertTrue(PlanningOrbSupplies.snapshot(p).count(id)==4 && GrimoireBuildPlans.ownedStacks(p).stream().filter(s -> !s.isEmpty()).count()==1,
         "Held stock was duplicated through equipped slots"); h.succeed();
   }
   @GameTest(template="empty")
   public static void missingExplicitOrbDefinitionDoesNotFallbackToAnotherSupply(GameTestHelper h) {
      var id=ResourceLocation.tryParse("missing_provider:orb"); var stack=orb(id,9); var before=stack.save(new CompoundTag());
      var supply=PlanningOrbSupplies.inspect(List.of(stack),h.getLevel().registryAccess());
      h.assertTrue(supply.counts().isEmpty() && supply.unsafeStacks()==1 && before.equals(stack.save(new CompoundTag())), "Missing explicit orb became another definition"); h.succeed();
   }
   @GameTest(template="empty")
   public static void supplyCountsSaturateInsteadOfOverflowing(GameTestHelper h) {
      var id=ids(h).get(0); var supply=PlanningOrbSupplies.inspect(List.of(orb(id,Integer.MAX_VALUE),orb(id,5)),h.getLevel().registryAccess());
      h.assertTrue(supply.count(id)==Integer.MAX_VALUE, "Supply count overflowed"); h.succeed();
   }
   @GameTest(template="empty")
   public static void sharedAttributeAlternativesCannotExceedCombinedCap(GameTestHelper h) {
      var type=capped(h); int fresh=EquipmentPlanning.remaining(UpgradeData.NONE,type);
      var alternative=new UpgradeOrbType(type.attribute(),type.amount(),type.operation(),Optional.empty());
      String warning=UpgradeGoalBudget.warning(List.of(new UpgradeGoalBudget.Demand(type,fresh),new UpgradeGoalBudget.Demand(alternative,1)),1000);
      h.assertTrue(warning.contains("CONFLICT") && warning.contains("shared attribute"), "Alternative definitions ignored shared budget"); h.succeed();
   }
   @GameTest(template="empty")
   public static void feasibleFreshBudgetDoesNotInventConflict(GameTestHelper h) {
      h.assertTrue(UpgradeGoalBudget.warning(List.of(new UpgradeGoalBudget.Demand(capped(h),1)),1000).isEmpty(), "Feasible goal reported conflict"); h.succeed();
   }
   @GameTest(template="empty")
   public static void mixedFreshBudgetRespectsUncappedFirstApplicationOrder(GameTestHelper h) {
      var nativeType=new UpgradeOrbType(Holder.direct(Attributes.LUCK),1,AttributeModifier.Operation.ADDITION,Optional.empty());
      h.assertTrue(OrbUpgrades.cap(nativeType)<0, "Native-limit fixture unexpectedly supported");
      var warning=UpgradeGoalBudget.warning(List.of(new UpgradeGoalBudget.Demand(capped(h),1),new UpgradeGoalBudget.Demand(nativeType,2)),2);
      h.assertTrue(warning.contains("ORDER REQUIRED")&&!warning.contains("CONFLICT"), "Mixed plan falsely rejected despite legal uncapped-first order"); h.succeed();
   }
   @GameTest(template="empty")
   public static void malformedSavedOrbCountsCannotCreateExtraCapacity(GameTestHelper h) {
      var id=ids(h).get(0); ItemStack stack=new ItemStack(Items.DIAMOND_HELMET);
      for (boolean negative : List.of(true,false)) {
         CompoundTag data=new CompoundTag(), counts=new CompoundTag();
         if (negative) counts.putInt(id.toString(),-3); else counts.putString(id.toString(),"3");
         data.put(UpgradeData.UPGRADES,counts); data.putString(UpgradeData.SLOT,"head"); stack.getOrCreateTag().put(UpgradeData.NBT,data);
         var before=stack.save(new CompoundTag()); boolean rejected=false;
         try { EquipmentPlanning.upgradesForPlanning(stack,h.getLevel().registryAccess()); } catch (IllegalArgumentException expected) { rejected=true; }
         h.assertTrue(rejected && before.equals(stack.save(new CompoundTag())), "Malformed count became capacity or was rewritten");
      } h.succeed();
   }
   @GameTest(template="empty")
   public static void missingGoalBudgetKeepsReferencesUnchanged(GameTestHelper h) {
      var goal=new GrimoireBuildPlans.Target(GrimoireBuildPlans.Kind.UPGRADE,ResourceLocation.tryParse("minecraft:diamond_helmet"),ResourceLocation.tryParse("missing_provider:orb"),1);
      var plan=new GrimoireBuildPlans.Plan(UUID.randomUUID(),"Missing addon",List.of(goal));
      h.assertTrue(UpgradeGoalBudget.forItem(plan,goal.id(),h.getLevel().registryAccess()).contains("unavailable") && plan.targets().equals(List.of(goal)), "Missing budget claimed compatibility or changed references"); h.succeed();
   }
}
