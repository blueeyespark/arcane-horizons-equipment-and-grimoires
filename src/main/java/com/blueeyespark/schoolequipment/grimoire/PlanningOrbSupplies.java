package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;

import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbTypeRegistry;
import java.util.*;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Match the exact resolved orb definition, not a shared base item ID. Never mutate stock. */
public final class PlanningOrbSupplies {
   public record Snapshot(Map<ResourceLocation,Integer> counts, int unsafeStacks) {
      public Snapshot { counts = Map.copyOf(counts); }
      public int count(ResourceLocation orb) { return counts.getOrDefault(orb, 0); }
   }
   private PlanningOrbSupplies() {}
   public static Snapshot snapshot(Player player) { return inspect(GrimoireBuildPlans.ownedStacks(player), player.level().registryAccess()); }
   public static Snapshot inspect(List<ItemStack> stacks, RegistryAccess access) {
      Map<ResourceLocation,Integer> counts = new HashMap<>(); int unsafe = 0;
      for (ItemStack original : stacks) {
         if (original.isEmpty()) continue;
         try {
            ItemStack copy = original.copy();
            var identity = OrbUpgrades.identity(copy);
            if (identity.explicit()) {
               var registry = UpgradeOrbTypeRegistry.registry(access).orElse(null);
               if (registry == null || identity.id().isEmpty() || registry.getOptional(identity.id().orElseThrow()).isEmpty()) { unsafe++; continue; }
            }
            OrbUpgrades.resolveOrb(copy, access).flatMap(holder -> holder.unwrapKey()).ifPresent(key ->
               counts.merge(key.location(), Math.max(0, original.getCount()), (a,b) -> (int)Math.min(Integer.MAX_VALUE, (long)a + b)));
         } catch (RuntimeException | LinkageError providerFailure) { unsafe++; }
      }
      return new Snapshot(counts, unsafe);
   }
}
