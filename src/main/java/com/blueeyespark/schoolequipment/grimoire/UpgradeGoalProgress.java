package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeData;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbTypeRegistry;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** A desired TOTAL of one exact orb definition on ONE matching item, not a batch purchase. */
public final class UpgradeGoalProgress {
   private UpgradeGoalProgress() {}
   public static int exactCount(Object rawData, ResourceLocation orb) {
      UpgradeData data=UpgradeData.wrap(rawData);
      long count = 0;
      for (var entry : data.upgrades().entrySet()) if (entry.getKey().unwrapKey().map(key -> key.location().equals(orb)).orElse(false))
         count += Math.max(0, entry.getValue());
      return (int)Math.min(Integer.MAX_VALUE, count);
   }
   public static BuildPlanProgress.Row observe(Player player, GrimoireBuildPlans.Target goal, Map<ResourceLocation,Integer> owned) {
      return observe(player, goal, PlanningOrbSupplies.snapshot(player));
   }
   public static BuildPlanProgress.Row observe(Player player, GrimoireBuildPlans.Target goal, PlanningOrbSupplies.Snapshot supplies) {
      try {
         var registry = UpgradeOrbTypeRegistry.registry(player.level().registryAccess()).orElse(null);
         var type = registry == null ? null : registry.getOptional(goal.orb()).orElse(null);
         if (type == null || !BuiltInRegistries.ITEM.containsKey(goal.id()))
            return new BuildPlanProgress.Row(goal, 0, false, "Upgrade goal provider unavailable; item/orb references retained.");
         List<ItemStack> candidates = GrimoireBuildPlans.ownedStacks(player);
         int best = -1, remaining = 0, inspected = 0, unsafe = 0;
         boolean feasible = false;
         for (ItemStack live : candidates) {
            if (live.isEmpty() || !BuiltInRegistries.ITEM.getKey(live.getItem()).equals(goal.id())) continue;
            if (++inspected > EquipmentPlanning.MAX_VARIANTS) break;
            try {
               ItemStack copy = live.copy();
               var data = EquipmentPlanning.upgradesForPlanning(copy, player.level().registryAccess());
               int count = exactCount(data, goal.orb()), room = EquipmentPlanning.remaining(data, type);
               boolean fits = count >= goal.amount() || OrbUpgrades.canApplyTo(copy) && (long)count + room >= goal.amount();
               if (best < 0 || fits && !feasible || fits == feasible && count > best) { best = count; remaining = room; feasible = fits; }
            } catch (RuntimeException | LinkageError unsafeItem) { unsafe++; }
         }
         if (inspected > 0 && best < 0) return new BuildPlanProgress.Row(goal, 0, false, "Owned upgrade data unavailable; no installed count or capacity is assumed.");
         boolean hasItem = best >= 0;
         int installed = Math.max(0, best), needed = Math.max(0, goal.amount() - installed);
         ItemStack reagent = OrbUpgrades.reagentExample(registry.getHolder(net.minecraft.resources.ResourceKey.create(
            UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY, goal.orb())).orElseThrow(), player.level().registryAccess());
         ResourceLocation reagentId = reagent.isEmpty() ? null : BuiltInRegistries.ITEM.getKey(reagent.getItem());
         boolean mapped = !reagent.isEmpty() && OrbUpgrades.resolveOrb(reagent.copy(), player.level().registryAccess())
            .map(holder -> holder.unwrapKey().map(key -> key.location().equals(goal.orb())).orElse(false)).orElse(false);
         String state = installed >= goal.amount() && hasItem ? "Recorded exact orb count met. This is not an effective-stat/casting guarantee."
            : !hasItem ? "Acquire one matching item first; capacity on a base example is not completion."
            : !feasible ? "BLOCKED by current item eligibility or shared/native cap."
            : "Need " + needed + " more applications on one matching item; remaining capacity " + remaining + ".";
         String supply = !mapped || reagentId == null ? " Reagent not safely resolvable; verify native acquisition."
            : " Orb items: " + reagentId + " | exact-definition have " + supplies.count(goal.orb()) + " | missing "
               + Math.max(0, needed - supplies.count(goal.orb())) + ". Native anvil/XP requirements still apply.";
         if (unsafe > 0) state += " Some matching copies could not be inspected.";
         if (inspected > EquipmentPlanning.MAX_VARIANTS) state += " Inspection limit reached; additional matching copies were not checked.";
         if (supplies.unsafeStacks() > 0) state += " Some reagent stacks could not be resolved safely.";
         state += " Independent goal; other goals may refer to different copies.";
         return new BuildPlanProgress.Row(goal, installed, true, goal.orb() + " | " + state + supply);
      } catch (RuntimeException | LinkageError unavailableProvider) {
         return new BuildPlanProgress.Row(goal, 0, false, "Upgrade goal data unavailable; no item, orb or currency was changed.");
      }
   }
}
