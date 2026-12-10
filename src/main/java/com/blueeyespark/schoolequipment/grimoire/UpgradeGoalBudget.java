package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbType;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbTypeRegistry;
import java.util.*;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;

/** Warning-only fresh-item budget. Does not combine progress on different owned copies. */
public final class UpgradeGoalBudget {
   public record Demand(UpgradeOrbType type, int count) { public Demand(Object nativeType,int count){this(UpgradeOrbType.of(nativeType),count);} }
   private UpgradeGoalBudget() {}
   public static String warning(List<Demand> demands, int nativeLimit) {
      Map<ResourceLocation,Double> totals = new HashMap<>(), caps = new HashMap<>();
      long count = 0, nativeCount = 0; boolean cappedGoals = false;
      if(nativeLimit<0)return "Orb goal budget unavailable: invalid native limit.";
      for (var demand : demands) {
         if (demand.count() < 1) return "Orb goal budget unavailable: invalid saved quantity.";
         var type = demand.type(); double step = Math.abs(type.amount());
         if (!Double.isFinite(step) || step <= 0) return "Orb goal budget unavailable: invalid provider amount.";
         if(!Double.isFinite(step*demand.count()))return "Orb goal budget unavailable: attribute arithmetic exceeds safe numeric limits.";
         count += demand.count();
         if (OrbUpgrades.cap(type) < 0) nativeCount += demand.count();
         else {
            cappedGoals = true;
            var attribute = OrbUpgrades.id(type); double cap = OrbUpgrades.maximumBonus(type);
            if (attribute == null || !Double.isFinite(cap)) return "Orb goal budget unavailable: invalid provider cap.";
            double added=step*demand.count(),combined=totals.getOrDefault(attribute,0D)+added;
            if(!Double.isFinite(added)||!Double.isFinite(combined))return "Orb goal budget unavailable: attribute arithmetic exceeds safe numeric limits.";
            totals.put(attribute,combined);
            caps.merge(attribute, cap, Math::min);
         }
      }
      if(count>Integer.MAX_VALUE)return "Orb goal budget unavailable: native integer count would overflow.";
      if (nativeCount > nativeLimit)
         return "ORB PLAN CONFLICT: combined goals exceed the native total-upgrade limit on one item.";
      for (var entry : totals.entrySet()) if (entry.getValue() > caps.get(entry.getKey()) + 1.0E-7D)
         return "ORB PLAN CONFLICT: combined goals exceed a shared attribute cap on one item (" + entry.getKey() + ").";
      return nativeCount>0&&cappedGoals&&count>nativeLimit?"ORB ORDER REQUIRED: on a fresh item, apply uncapped orbs before capped orbs; installed investment still needs same-copy inspection.":"";
   }
   public static String forItem(GrimoireBuildPlans.Plan plan, ResourceLocation item, RegistryAccess access) {
      var goals = plan.targets().stream().filter(t -> t.kind() == GrimoireBuildPlans.Kind.UPGRADE && t.id().equals(item)).toList();
      if (goals.isEmpty()) return "";
      try {
         var registry = UpgradeOrbTypeRegistry.registryOrThrow(access);
         List<Demand> demands = new ArrayList<>();
         for (var goal : goals) {
            var type = registry.getOptional(goal.orb()).orElse(null);
            if (type == null) return "Orb goal budget unavailable: an addon definition is missing.";
            demands.add(new Demand(type, goal.amount()));
         }
         String warning = warning(demands, ServerConfigs.MAX_UPGRADES.get());
         return warning.isEmpty() ? "Orb goals checked against fresh-item caps only; existing investment, native conditions and same-copy completion still need inspection."
            : warning + " Individual goal counts are not proof of a completed combined build.";
      } catch (RuntimeException | LinkageError providerFailure) { return "Orb goal budget unavailable; no joint compatibility is claimed."; }
   }
}
