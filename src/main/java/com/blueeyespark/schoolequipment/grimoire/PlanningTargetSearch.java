package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.resources.ResourceLocation;

/** Pure search model: browsing metadata is never purchase or progression authority. */
public final class PlanningTargetSearch {
   public record Entry(ResourceLocation id, String name, int maximum) {}
   /** Clicks may only resolve entries from the last painted, still-current page. */
   public static final class PageBinding {
      private List<Entry> painted = List.of();
      public void clear() { painted = List.of(); }
      public void paint(List<Entry> results, int offset, int rows) {
         painted = offset < 0 || offset >= results.size() || rows <= 0 ? List.of()
            : List.copyOf(results.subList(offset, offset + Math.min(rows, results.size() - offset)));
      }
      public Entry choose(int row) { return row < 0 || row >= painted.size() ? null : painted.get(row); }
   }
   private PlanningTargetSearch() {}

   public static List<Entry> filter(List<Entry> catalog, String query) {
      String normalized = query.strip().toLowerCase(Locale.ROOT);
      String[] words = normalized.isEmpty() ? new String[0] : normalized.split("\\s+");
      Comparator<Entry> order = Comparator.comparing((Entry entry) -> !entry.id().toString().equals(normalized))
         .thenComparing(entry -> !entry.name().toLowerCase(Locale.ROOT).equals(normalized))
         .thenComparing(Entry::name, String.CASE_INSENSITIVE_ORDER).thenComparing(entry -> entry.id().toString());
      return catalog.stream().filter(entry -> {
         String text = (entry.name() + " " + entry.id() + " " + entry.id().getNamespace().replace('_', ' ')).toLowerCase(Locale.ROOT);
         for (String word : words) if (!text.contains(word)) return false;
         return true;
      }).sorted(order).toList();
   }
   public static int clampAmount(String amount, int maximum) {
      try { return Math.max(1, Math.min(Math.min(64, Math.max(1, maximum)), Integer.parseInt(amount))); }
      catch (NumberFormatException invalid) { return 1; }
   }
   public static int pageStart(int requested, int total, int pageSize) {
      if (pageSize < 1) throw new IllegalArgumentException("Positive page size required");
      int clamped = Math.max(0, Math.min(requested, total <= 0 ? 0 : (total - 1) / pageSize * pageSize));
      return clamped / pageSize * pageSize;
   }
}
