package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** One null-safe source of truth for every Master Grimoire catalog view and count. */
public final class GrimoireCatalog {
   private GrimoireCatalog() {}

   /** Iron returns its NONE sentinel for ids it does not own. */
   public static AbstractSpell exactIronSpell(ResourceLocation id) {
      if (id == null) return null;
      try {
         AbstractSpell spell = SpellRegistry.getSpell(id);
         return spell != null && id.equals(spell.getSpellResource()) ? spell : null;
      } catch (Throwable ignored) { return null; }
   }

   public static ResourceLocation schoolId(AbstractSpell spell) {
      try { return spell == null || spell.getSchoolType() == null ? null : spell.getSchoolType().getId(); }
      catch (Throwable ignored) { return null; }
   }

   public static boolean listed(AbstractSpell spell, ResourceLocation school, boolean learned) {
      if (!valid(spell, school)) return false;
      try {
         ResourceLocation id = spell.getSpellResource();
         ResourceLocation actualSchool = schoolId(spell);
         // Addon spells are frequently marked non-craftable because their own mod
         // supplies a special acquisition path. That must not make them disappear
         // from the Master Grimoire. Pack authors can still exclude exact entries,
         // namespaces, or schools with the catalog policy lists.
         return learned || ArcaneHorizonsConfig.catalogAllows(id, actualSchool);
      } catch (Throwable ignored) { return false; }
   }

   public static boolean valid(AbstractSpell spell, ResourceLocation school) {
      if (spell == null || school == null) return false;
      try {
         ResourceLocation id = spell.getSpellResource();
         ResourceLocation actualSchool = schoolId(spell);
         return id != null && actualSchool != null && school.equals(actualSchool) && spell.isEnabled();
      } catch (Throwable ignored) { return false; }
   }

   public static List<Entry> entries(ItemStack master, ResourceLocation school) {
      Map<ResourceLocation, Integer> learned = GrimoireData.learnedSpells(master, school);
      List<Entry> result = new ArrayList<>();
      for (AbstractSpell spell : SpellRegistry.REGISTRY.get().getValues()) {
         ResourceLocation id;
         try { id = spell == null ? null : spell.getSpellResource(); }
         catch (Throwable ignored) { continue; }
         if (id == null) continue;
         int level = learned.getOrDefault(id, 0);
         boolean discovered = GrimoireData.isDiscovered(master, school, id);
         if (valid(spell, school) && (discovered || listed(spell, school, level > 0))) result.add(new Entry(id, level, discovered, spell));
      }
      // Saved page data wins over optional-addon client registration timing.
      // Never hide an absorbed inscription: known Iron spells retain their
      // real icon/casting metadata, while external providers use their adapter.
      java.util.LinkedHashSet<ResourceLocation> saved = new java.util.LinkedHashSet<>(GrimoireData.discoveredSpells(master, school));
      saved.addAll(learned.keySet());
      for (ResourceLocation id : saved) {
         if (result.stream().anyMatch(entry -> entry.id().equals(id))) continue;
         AbstractSpell spell = exactIronSpell(id);
         if (spell != null || MagicProviderRegistry.owns(id)) {
            result.add(new Entry(id, learned.getOrDefault(id, 0), true, spell));
         }
      }
      // External registries cannot be enumerated through Iron. Include every
      // Wizardry inscription already proven by an absorbed source instead.
      for (Map.Entry<ResourceLocation, Integer> learnedEntry : learned.entrySet()) {
         ResourceLocation id = learnedEntry.getKey();
         if (MagicProviderRegistry.owns(id)
               && result.stream().noneMatch(entry -> entry.id().equals(id))) {
            result.add(new Entry(id, learnedEntry.getValue(), true, null));
         }
      }
      result.sort(Comparator.comparing(entry -> entry.id().toString()));
      return List.copyOf(result);
   }

   public record Entry(ResourceLocation id, int level, boolean discovered, AbstractSpell spell) {
      public boolean learned() { return level > 0; }
   }
}
