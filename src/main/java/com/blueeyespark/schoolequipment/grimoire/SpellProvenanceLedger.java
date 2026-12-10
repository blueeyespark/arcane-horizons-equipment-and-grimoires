package com.blueeyespark.schoolequipment.grimoire;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/**
 * Compact, provider-neutral evidence explaining how an inscription entered a
 * Master Grimoire. This deliberately records identifiers rather than foreign
 * objects, allowing addon removal and later reinstallation without corrupting
 * the book.
 */
public final class SpellProvenanceLedger {
   private static final String KEY = "SpellProvenance";
   private static final int FORMAT = 1;
   private static final int MAX_RECORDS = 512;
   private static final int MAX_EVIDENCE_LENGTH = 160;

   private SpellProvenanceLedger() {}

   public enum AcquisitionKind {
      ABSORBED_INSCRIPTION,
      ABSORBED_EXTERNAL_PAYLOAD,
      RECOVERED_SOURCE_CATALOG,
      INSIGHT_INSCRIPTION,
      LEGACY_SOURCE_INDEX,
      UNKNOWN;

      private static AcquisitionKind parse(String value) {
         try { return valueOf(value); }
         catch (RuntimeException ignored) { return UNKNOWN; }
      }
   }

   public enum Confidence {
      VERIFIED,
      INFERRED,
      LEGACY
   }

   public record Observation(ResourceLocation schoolId, ResourceLocation spellId,
                             String providerNamespace, ResourceLocation sourceItemId,
                             AcquisitionKind acquisitionKind, long firstObservedGameTime,
                             ResourceLocation firstObservedDimension, Confidence confidence,
                             String evidence) {
      public boolean hasWorldObservation() {
         return firstObservedGameTime >= 0L && firstObservedDimension != null;
      }
   }

   public static void record(ItemStack master, ResourceLocation school, ResourceLocation spell,
                             ResourceLocation sourceItem, AcquisitionKind kind,
                             Confidence confidence, String evidence) {
      record(master, school, spell, sourceItem, kind, confidence, evidence, null);
   }

   /** Supply a level when acquisition occurs in-world; import previews may omit it. */
   public static void record(ItemStack master, ResourceLocation school, ResourceLocation spell,
                             ResourceLocation sourceItem, AcquisitionKind kind,
                             Confidence confidence, String evidence, ServerLevel level) {
      if (master == null || master.isEmpty() || school == null || spell == null) return;
      CompoundTag root = GrimoireData.root(master);
      ListTag records = root.getList(KEY, Tag.TAG_COMPOUND);
      String source = sourceItem == null ? "" : sourceItem.toString();
      String acquisition = (kind == null ? AcquisitionKind.UNKNOWN : kind).name();
      for (Tag raw : records) {
         if (!(raw instanceof CompoundTag entry)) continue;
         if (spell.toString().equals(entry.getString("Spell"))
               && school.toString().equals(entry.getString("School"))
               && source.equals(entry.getString("Source"))
               && acquisition.equals(entry.getString("Acquisition"))) return;
      }
      CompoundTag entry = new CompoundTag();
      entry.putInt("Format", FORMAT);
      entry.putString("School", school.toString());
      entry.putString("Spell", spell.toString());
      entry.putString("Provider", bounded(spell.getNamespace(), 64));
      if (sourceItem != null) entry.putString("Source", sourceItem.toString());
      entry.putString("Acquisition", acquisition);
      entry.putString("Confidence", (confidence == null ? Confidence.INFERRED : confidence).name());
      entry.putString("Evidence", bounded(evidence, MAX_EVIDENCE_LENGTH));
      if (level != null) {
         entry.putLong("FirstGameTime", Math.max(0L, level.getGameTime()));
         entry.putString("FirstDimension", level.dimension().location().toString());
      }
      while (records.size() >= MAX_RECORDS) records.remove(0);
      records.add(entry);
      root.put(KEY, records);
   }

   /** Query API for screens, commands, exports, and compatibility diagnostics. */
   public static List<Observation> forSpell(ItemStack master, ResourceLocation school, ResourceLocation spell) {
      if (master == null || school == null || spell == null) return List.of();
      ArrayList<Observation> result = new ArrayList<>();
      CompoundTag root = master.hasTag() && master.getTag().contains(GrimoireData.ROOT, Tag.TAG_COMPOUND)
         ? master.getTag().getCompound(GrimoireData.ROOT) : null;
      if (root != null) {
         for (Tag raw : root.getList(KEY, Tag.TAG_COMPOUND)) {
            if (!(raw instanceof CompoundTag entry)
                  || !school.toString().equals(entry.getString("School"))
                  || !spell.toString().equals(entry.getString("Spell"))) continue;
            ResourceLocation source = ResourceLocation.tryParse(entry.getString("Source"));
            ResourceLocation dimension = ResourceLocation.tryParse(entry.getString("FirstDimension"));
            Confidence confidence;
            try { confidence = Confidence.valueOf(entry.getString("Confidence")); }
            catch (RuntimeException ignored) { confidence = Confidence.INFERRED; }
            result.add(new Observation(school, spell,
               bounded(entry.getString("Provider"), 64), source,
               AcquisitionKind.parse(entry.getString("Acquisition")),
               entry.contains("FirstGameTime", Tag.TAG_LONG) ? entry.getLong("FirstGameTime") : -1L,
               dimension, confidence, bounded(entry.getString("Evidence"), MAX_EVIDENCE_LENGTH)));
         }
      }
      // Read-only migration view: old books already index exact source items.
      for (ResourceLocation source : GrimoireData.sourceItemsForSpell(master, school, spell)) {
         boolean present = result.stream().anyMatch(row -> source.equals(row.sourceItemId()));
         if (!present) result.add(new Observation(school, spell, spell.getNamespace(), source,
            AcquisitionKind.LEGACY_SOURCE_INDEX, -1L, null, Confidence.LEGACY,
            "Recorded by the legacy absorbed-source index"));
      }
      result.sort(Comparator.comparing((Observation row) -> row.confidence().ordinal())
         .thenComparing(row -> row.sourceItemId() == null ? "" : row.sourceItemId().toString()));
      return List.copyOf(result);
   }

   public static Observation best(ItemStack master, ResourceLocation school, ResourceLocation spell) {
      List<Observation> rows = forSpell(master, school, spell);
      return rows.isEmpty() ? null : rows.get(0);
   }

   private static String bounded(String value, int limit) {
      if (value == null) return "";
      return value.length() <= limit ? value : value.substring(0, limit);
   }
}
