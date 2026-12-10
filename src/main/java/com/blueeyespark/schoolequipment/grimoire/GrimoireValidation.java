package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

public final class GrimoireValidation {
   private GrimoireValidation() {}

   public static List<String> check() {
      List<String> problems = new ArrayList<>();
      for (String value : ArcaneHorizonsConfig.EXCLUDED_NAMESPACES.get())
         if (!value.trim().matches("[a-z0-9_.-]+")) problems.add("Invalid excluded namespace: " + value);
      checkIds(problems, "excluded school", ArcaneHorizonsConfig.EXCLUDED_SCHOOLS.get(), true);
      checkIds(problems, "excluded spell", ArcaneHorizonsConfig.EXCLUDED_SPELLS.get(), false);
      checkCosts(problems, "school cost", ArcaneHorizonsConfig.SCHOOL_COST_PERCENT.get(), false, true);
      checkCosts(problems, "spell upgrade cost", ArcaneHorizonsConfig.SPELL_UPGRADE_COST.get(), true, false);
      problems.addAll(checkMarketPolicy());
      for (AbstractSpell spell : SpellRegistry.REGISTRY.get().getValues()) {
         if (spell == null || !spell.isEnabled()) continue;
         if (GrimoireCatalog.schoolId(spell) == null) { problems.add("Enabled spell has no school: " + spell.getSpellResource()); continue; }
         if (spell.getMinLevel() < 1 || spell.getMaxLevel() < spell.getMinLevel()) problems.add("Invalid level range: " + spell.getSpellResource());
      }
      return List.copyOf(problems);
   }

   public static List<String> checkMarketPolicy() {
      List<String> problems = new ArrayList<>();
      java.util.Set<String> seen = new java.util.HashSet<>();
      for (String entry : ArcaneHorizonsConfig.MARKET_INSIGHT_VALUES.get()) {
         String[] pair = entry.split("=", 2); String key = pair[0].trim();
         boolean valid = key.contains(":") && ResourceLocation.tryParse(key) != null && pair.length == 2;
         if (valid) try { long amount = Long.parseLong(pair[1].trim()); valid = amount >= 1 && amount <= 1000000; }
         catch (NumberFormatException invalid) { valid = false; }
         if (!valid) problems.add("Invalid market Insight value (expected item_id=1..1000000): " + entry);
         if (!seen.add(key)) problems.add("Duplicate market Insight value: " + key);
      }
      for (String entry : ArcaneHorizonsConfig.MARKET_NATIVE_ONLY.get())
         if (!entry.trim().contains(":") || ResourceLocation.tryParse(entry.trim()) == null)
            problems.add("Invalid native-only market item ID: " + entry);
      return List.copyOf(problems);
   }

   private static void checkIds(List<String> out, String kind, List<? extends String> values, boolean school) {
      for (String value : values) {
         ResourceLocation id = ResourceLocation.tryParse(value.trim());
         if (id == null || (school ? SchoolRegistry.getSchool(id) == null : SpellRegistry.getSpell(id) == null)) out.add("Unknown " + kind + ": " + value);
      }
   }

   private static void checkCosts(List<String> out, String kind, List<? extends String> values, boolean levelKey, boolean school) {
      for (String entry : values) {
         int equals = entry.lastIndexOf('=');
         String key = equals < 0 ? entry : entry.substring(0, equals).trim();
         String idText = key; int level = 0;
         if (levelKey) { int at = key.lastIndexOf('@'); if (at > 0) { idText = key.substring(0, at); try { level = Integer.parseInt(key.substring(at + 1)); } catch (NumberFormatException ignored) {} } }
         ResourceLocation id = ResourceLocation.tryParse(idText);
         boolean known = id != null && (school ? SchoolRegistry.getSchool(id) != null : SpellRegistry.getSpell(id) != null);
         try {
            int amount = equals < 0 ? -1 : Integer.parseInt(entry.substring(equals + 1).trim());
            if (!known || amount < 0 || (levelKey && level < 1)) out.add("Invalid " + kind + ": " + entry);
         } catch (NumberFormatException error) { out.add("Invalid " + kind + ": " + entry); }
      }
   }
}
