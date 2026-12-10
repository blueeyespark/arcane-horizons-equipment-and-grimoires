package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.resources.ResourceLocation;

/** Personal retained cast evidence, not a combat simulator or proof of a special interaction. */
public final class SpellCombinationNotebook {
   public static final int MAX_EVENTS = 128, MAX_PATTERNS = 16, MAX_SPELLS = 4, MAX_GAP = 100;
   public record Pattern(List<ResourceLocation> spells, List<Integer> gaps, int observations, long latestTick, ResourceLocation dimension) {
      public Pattern {
         spells = List.copyOf(spells); gaps = List.copyOf(gaps); Objects.requireNonNull(dimension);
         if (spells.size() < 2 || spells.size() > MAX_SPELLS || gaps.size() != spells.size()-1
               || new HashSet<>(spells).size() < 2 || spells.stream().anyMatch(id -> !validId(id))
               || !validId(dimension) || gaps.stream().anyMatch(n -> n <= 0 || n > MAX_GAP)
               || gaps.stream().mapToLong(Integer::longValue).sum() > latestTick
               || observations < 1 || observations > MAX_EVENTS || latestTick < 0)
            throw new IllegalArgumentException("Invalid observed spell pattern");
      }
   }
   private record Cast(ResourceLocation spell, ResourceLocation dimension, long tick) {}
   private record Key(List<ResourceLocation> spells, ResourceLocation dimension) {}
   private SpellCombinationNotebook() {}
   private static boolean validId(ResourceLocation id) {
      return id != null && !id.getPath().isEmpty() && id.toString().length() <= 192;
   }

   /** Entries must be newest-first as retained by ResearchLedger. Never reorders broken chronology. */
   public static List<Pattern> observe(List<ResearchLedger.Entry> entries, long snapshotTick) {
      if (snapshotTick < 0) return List.of();
      List<ResearchLedger.Entry> recent = entries.subList(0, Math.min(entries.size(), MAX_EVENTS));
      List<Cast> run = new ArrayList<>(); Map<Key, Pattern> patterns = new LinkedHashMap<>();
      ResourceLocation lastDimension = null; long lastTick = -1;
      for (int i = recent.size()-1; i >= 0; i--) {
         var entry = recent.get(i);
         ResourceLocation seenDimension = ResourceLocation.tryParse(entry.dimension());
         if (!validId(seenDimension) || entry.gameTime() < 0 || entry.gameTime() > snapshotTick) {
            run.clear(); lastDimension = null; lastTick = -1; continue;
         }
         // An intervening non-cast observation can still prove travel or broken chronology.
         if (lastDimension != null && (!lastDimension.equals(seenDimension) || entry.gameTime() < lastTick)) run.clear();
         lastDimension = seenDimension; lastTick = entry.gameTime();
         boolean castAction = entry.domain() == ResearchLedger.Domain.CASTING && (entry.action().equals("spell_cast") || entry.action().equals("native_spell_cast"))
            || entry.domain() == ResearchLedger.Domain.DISCOVERY && entry.action().equals("spell_discovered");
         if (!castAction) {
            // CAST fieldwork logs a contribution in this domain; it is not an intervening cast.
            if (entry.domain() == ResearchLedger.Domain.CASTING && !entry.action().equals("field_research_contribution")) run.clear();
            continue;
         }
         ResourceLocation spell = ResourceLocation.tryParse(entry.subject()), dimension = seenDimension;
         // Amount 0 is a real compatible-source cast, not a Master cast. It breaks adjacency.
         if (entry.amount() != 1 || !validId(spell) || !spell.getNamespace().equals(entry.provider()) || !validId(dimension) || entry.gameTime() < 0 || entry.gameTime() > snapshotTick) { run.clear(); continue; }
         Cast next = new Cast(spell, dimension, entry.gameTime());
         if (!run.isEmpty()) {
            Cast previous = run.get(run.size()-1);
            if (!previous.dimension().equals(dimension) || next.tick() < previous.tick() || next.tick()-previous.tick() > MAX_GAP) run.clear();
            else if (previous.equals(next)) continue; // Duplicate event, not a repeated observed cast.
            else if (next.tick() == previous.tick()) run.clear(); // Tick resolution cannot prove temporal order.
         }
         run.add(next); if (run.size() > MAX_SPELLS) run.remove(0);
         for (int length = 2; length <= run.size(); length++) {
            var window = run.subList(run.size()-length, run.size());
            var spells = window.stream().map(Cast::spell).toList();
            if (new HashSet<>(spells).size() < 2) continue;
            List<Integer> gaps = new ArrayList<>();
            for (int j = 1; j < window.size(); j++) gaps.add((int)(window.get(j).tick()-window.get(j-1).tick()));
            Key key = new Key(spells, dimension); Pattern old = patterns.get(key);
            patterns.put(key, new Pattern(spells, gaps, old == null ? 1 : old.observations()+1, next.tick(), dimension));
         }
      }
      return patterns.values().stream().sorted(Comparator.comparingLong(Pattern::latestTick).reversed()
         .thenComparing(p -> p.dimension().toString()).thenComparing(p -> p.spells().toString()))
         .limit(MAX_PATTERNS).toList();
   }
}
