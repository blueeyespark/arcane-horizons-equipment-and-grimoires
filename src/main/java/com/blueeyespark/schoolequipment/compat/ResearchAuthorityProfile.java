package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.fml.ModList;

/** Describes optional research-system ownership without mutating either addon. */
public final class ResearchAuthorityProfile {
   private ResearchAuthorityProfile() {}

   public enum Health { ABSENT, READY, PARTIAL, CHANGED }

   public record Provider(String modId, String name, Health health, int apiVersion,
                          List<String> readableFeatures, List<String> authoritativeFeatures,
                          String diagnostic) {
      public Provider {
         readableFeatures = List.copyOf(readableFeatures);
         authoritativeFeatures = List.copyOf(authoritativeFeatures);
         diagnostic = diagnostic == null ? "" : diagnostic;
      }
   }

   public record Collision(String feature, String owner, String policy) {}

   public record Profile(List<Provider> providers, List<Collision> collisions) {
      public Profile {
         providers = List.copyOf(providers);
         collisions = List.copyOf(collisions);
      }
      public boolean shouldAwardIndependentMastery() { return !installed("spell_atlas"); }
      public boolean shouldApplyGlobalDifficulty() { return !MagicCompatibilityCatalog.hasInstalled(MagicCompatibilityCatalog.Capability.BALANCE, "irons_spellbooks"); }
      public boolean shouldSpawnGenericCombatCompanion() { return !MagicCompatibilityCatalog.hasInstalled(MagicCompatibilityCatalog.Capability.ACTORS, "irons_spellbooks"); }
      public boolean shouldOwnStaffProgression() { return !installed("artificers_almanac"); }
      public boolean shouldChargeSecondUnlockCurrency() { return !installed("specs_irons_spellbooks"); }
      private boolean installed(String id) {
         return providers.stream().anyMatch(p -> p.modId().equals(id) && p.health() != Health.ABSENT);
      }
   }

   public static Profile inspect() {
      Provider atlas = probe("spell_atlas", "Spell's Atlas", "dev.kubas.spellatlas.api.SpellAtlasApi",
         List.of("atlasSpells", "isDiscovered", "discovered", "masteryCasts", "masteryRank",
            "reactions", "affinity", "chosenSchools", "points", "ownsPerk", "duelOpponent"),
         List.of("discovery", "mastery", "reactions", "affinity", "points/perks", "nemeses/rifts", "duels"));
      Provider almanac = probe("artificers_almanac", "Artificer's Almanac",
         "dev.kubas.artificersalmanac.api.ArtificersAlmanacApi",
         List.of("count", "materials", "legendaries", "affixes", "earnedTitles", "imbuedSpell", "imbuedLevel"),
         List.of("modular staves", "materials", "affixes", "salvage", "seals/vaults", "imbuing"));
      Provider codex = probe("specs_irons_spellbooks", "Spell Codex",
         "com.specs.irons_spellbooks.unlock.SpellUnlockData",
         List.of("getUnlockedTier", "isSpellUnlocked", "isSchoolUnlocked"),
         List.of("Codex unlock gate", "Codex XP investment/refund", "Codex actionbar eligibility"));
      List<Collision> collisions = new ArrayList<>();
      if (atlas.health() != Health.ABSENT) {
         collisions.add(new Collision("spell mastery bonuses", atlas.name(), "observe; do not duplicate stat rewards"));
         collisions.add(new Collision("world encounters", atlas.name(), "exclude Atlas rift/nemesis actors from AH rewards"));
         collisions.add(new Collision("global difficulty", atlas.name(), "AH may scale only AH-owned encounters"));
         collisions.add(new Collision("duels", atlas.name(), "defer while an Atlas duel is active"));
      }
      if (almanac.health() != Health.ABSENT) {
         collisions.add(new Collision("staff/equipment progression", almanac.name(), "observe public progress; never rewrite item data"));
         collisions.add(new Collision("seal/vault encounters", almanac.name(), "exclude Almanac-owned encounter actors"));
      }
      if (codex.health() != Health.ABSENT)
         collisions.add(new Collision("spell purchasing", codex.name(), "synchronize once; never silently charge two currencies"));
      return new Profile(List.of(atlas, almanac, codex), collisions);
   }

   private static Provider probe(String modId, String name, String apiClass,
                                 List<String> desired, List<String> authority) {
      if (!ModList.get().isLoaded(modId))
         return new Provider(modId, name, Health.ABSENT, 0, List.of(), authority, "not installed");
      try {
         Class<?> api = Class.forName(apiClass, false, ResearchAuthorityProfile.class.getClassLoader());
         List<String> available = new ArrayList<>();
         for (String wanted : desired) {
            for (Method method : api.getMethods()) if (method.getName().equals(wanted)) {
               available.add(wanted); break;
            }
         }
         int version = 0;
         try {
            Field field = api.getField("API_VERSION");
            Object value = field.get(null);
            if (value instanceof Number number) version = number.intValue();
         } catch (ReflectiveOperationException ignored) { }
         Health health = available.size() == desired.size() ? Health.READY
            : available.isEmpty() ? Health.CHANGED : Health.PARTIAL;
         return new Provider(modId, name, health, version, available, authority,
            available.size() + "/" + desired.size() + " stable public features detected");
      } catch (Throwable problem) {
         return new Provider(modId, name, Health.CHANGED, 0, List.of(), authority,
            problem.getClass().getSimpleName());
      }
   }
}
