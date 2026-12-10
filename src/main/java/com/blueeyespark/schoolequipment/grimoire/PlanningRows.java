package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;

/** Filter presentation only; returned indices always refer to the original server snapshot. */
public final class PlanningRows {
   public enum Filter { ALL, MISSING, READY, UNAVAILABLE;
      public Filter next() { return values()[(ordinal() + 1) % values().length]; }
   }
   private PlanningRows() {}
   public static List<Integer> indices(BuildPlanProgress.View plan, Filter filter) {
      if (plan == null) return List.of();
      List<Integer> result = new ArrayList<>();
      for (int i = 0; i < plan.rows().size(); i++) {
         var row = plan.rows().get(i);
         if (switch (filter) { case ALL -> true; case MISSING -> !row.ready(); case READY -> row.ready(); case UNAVAILABLE -> !row.available(); }) result.add(i);
      }
      return List.copyOf(result);
   }
   public static int sourceIndex(List<Integer> indices, int offset, int visibleRow) {
      long index = (long)offset + visibleRow;
      return offset < 0 || visibleRow < 0 || index >= indices.size() ? -1 : indices.get((int)index);
   }
   public static boolean removesLinkedGoals(BuildPlanProgress.View plan, int index) {
      if (plan == null || index < 0 || index >= plan.rows().size()) return false;
      var target = plan.rows().get(index).target();
      return target.kind() == GrimoireBuildPlans.Kind.ITEM && plan.rows().stream().anyMatch(row ->
         row.target().kind() == GrimoireBuildPlans.Kind.UPGRADE && row.target().id().equals(target.id()));
   }
}
