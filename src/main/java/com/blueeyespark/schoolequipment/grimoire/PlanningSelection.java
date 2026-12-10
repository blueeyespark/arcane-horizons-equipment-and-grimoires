package com.blueeyespark.schoolequipment.grimoire;

import java.util.UUID;
import net.minecraft.resources.ResourceLocation;

/** Rebind by plan and exact item identity after a snapshot; never trust the old row number. */
public final class PlanningSelection {
   private PlanningSelection() {}
   public static int itemIndex(BuildPlanProgress.Snapshot snapshot, UUID planId, ResourceLocation item) {
      if (item == null) return -1;
      for (var plan : snapshot.plans()) if (plan.id().equals(planId)) {
         for (int i = 0; i < plan.rows().size(); i++) {
            var target = plan.rows().get(i).target();
            if (target.kind() == GrimoireBuildPlans.Kind.ITEM && item.equals(target.id())) return i;
         }
         return -1;
      }
      return -1;
   }
}
