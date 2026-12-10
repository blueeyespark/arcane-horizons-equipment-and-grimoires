package com.blueeyespark.schoolequipment.compat;

import com.blueeyespark.schoolequipment.bridge.IronSpellBridge;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraftforge.fml.ModList;

/**
 * Server-safe explanation engine for overlapping magic systems. It deliberately
 * uses mod ids and Arcane Horizons' own registry census instead of linking any
 * optional mod classes. A conflict means "two systems touch the same concern",
 * not necessarily that either mod is broken.
 */
public final class CompatibilityConflictEngine {
   private CompatibilityConflictEngine() {}

   public enum Domain {
      PROGRESSION("progression"), CURRENCY("currencies"), CASTING_GATE("casting gates"),
      EQUIPMENT_BONUS("equipment bonuses"), WORLD_ENCOUNTER("world encounters"),
      MANA("mana systems"), REACTION("spell reactions"), RECIPE("recipes and trades"),
      ACTOR_OWNERSHIP("summons and actors"), BALANCE("balance rules");

      private final String label;
      Domain(String label) { this.label = label; }
      public String label() { return label; }

      public static Domain parse(String value) {
         String key = value.toLowerCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
         for (Domain domain : values())
            if (domain.name().toLowerCase(Locale.ROOT).equals(key)
               || domain.label.replace(' ', '_').equals(key)) return domain;
         return null;
      }
   }

   public enum Severity { INFO, NOTICE, WARNING }
   public enum Status { COOPERATIVE, POTENTIAL_OVERLAP, GUARDED }

   public record Owner(String modId, String displayName, boolean authoritative) {}

   public record Conflict(String id, Domain domain, Severity severity, Status status,
                          String subject, List<Owner> owners, List<String> evidence,
                          String decision, String playerImpact) {
      public Conflict {
         owners = List.copyOf(owners);
         evidence = List.copyOf(evidence);
      }
      public boolean involves(String modId) {
         return owners.stream().anyMatch(owner -> owner.modId().equals(modId));
      }
   }

   public record Report(List<Conflict> conflicts, List<String> installedMagicProviders) {
      public Report {
         conflicts = List.copyOf(conflicts);
         installedMagicProviders = List.copyOf(installedMagicProviders);
      }
      public List<Conflict> byDomain(Domain domain) {
         return conflicts.stream().filter(c -> c.domain() == domain).toList();
      }
      public List<Conflict> involving(String modId) {
         return conflicts.stream().filter(c -> c.involves(modId)).toList();
      }
      public long warnings() {
         return conflicts.stream().filter(c -> c.severity() == Severity.WARNING).count();
      }
      public boolean has(String id) { return conflicts.stream().anyMatch(c -> c.id().equals(id)); }
   }

   public static Report inspect() {
      Set<String> providers = new LinkedHashSet<>(IronSpellBridge.INSTANCE.spellsByNamespace().keySet());
      providers.remove("minecraft");
      providers.remove("arcane_horizons_equipment_and_grimoires");
      List<Conflict> result = new ArrayList<>();
      List<MagicCompatibilityCatalog.Integration> integrations = MagicCompatibilityCatalog.installed();
      integrations.stream().map(MagicCompatibilityCatalog.Integration::modId).forEach(providers::add);

      boolean atlas = loaded("spell_atlas");
      boolean almanac = loaded("artificers_almanac");
      boolean codex = loaded("specs_irons_spellbooks");

      if (providers.size() > 1) result.add(conflict("multi_provider_progression", Domain.PROGRESSION,
         Severity.NOTICE, Status.COOPERATIVE, "Spell discovery and mastery span multiple providers",
         providerOwners(providers), List.of(providers.size() + " spell namespaces discovered"),
         "Keep provider progression authoritative and join observations in the Research Ledger.",
         "Progress is displayed together without converting or deleting foreign progress."));

      if (atlas) {
         result.add(conflict("atlas_progression", Domain.PROGRESSION, Severity.NOTICE, Status.GUARDED,
            "Atlas discovery, mastery, affinity and perks overlap research progression",
            owners(owner("spell_atlas", "Spell's Atlas", true), self(false)),
            List.of("spell_atlas is installed", "Atlas public progress bridge is probed at runtime"),
            "Atlas owns its mastery rewards; Arcane Horizons records and explains them without duplicating bonuses.",
            "Atlas progression remains intact and visible beside Grimoire research."));
         result.add(conflict("atlas_currency", Domain.CURRENCY, Severity.INFO, Status.COOPERATIVE,
            "Atlas points and Arcane Horizons Insight can unlock related knowledge",
            owners(owner("spell_atlas", "Spell's Atlas", true), self(true)),
            List.of("Atlas points are externally owned", "Insight is owned by Arcane Horizons"),
            "Never convert or automatically charge Atlas points; label the currency on every action.",
            "A purchase spends only the currency printed on its button."));
         result.add(conflict("atlas_encounters", Domain.WORLD_ENCOUNTER, Severity.NOTICE, Status.GUARDED,
            "Rifts, nemeses and duels coexist with Field Research",
            owners(owner("spell_atlas", "Spell's Atlas", true), self(true)),
            List.of("spell_atlas is installed", "known Atlas encounter ownership"),
            "Exclude Atlas-owned actors from generic Field Research rewards and observe public events only.",
            "Atlas encounters cannot be claimed twice by Arcane Horizons."));
      }
      if (almanac) {
         result.add(conflict("almanac_equipment", Domain.EQUIPMENT_BONUS, Severity.NOTICE, Status.GUARDED,
            "Modular staff materials, affixes and imbuing overlap relic equipment bonuses",
            owners(owner("artificers_almanac", "Artificer's Almanac", true), self(true)),
            List.of("artificers_almanac is installed", "Almanac item data remains externally owned"),
            "Read public equipment progress; never rewrite foreign item data or reproduce its bonus calculation.",
            "Relic Ledger explains the item while Almanac continues to calculate its effects."));
         result.add(conflict("almanac_encounters", Domain.WORLD_ENCOUNTER, Severity.NOTICE, Status.GUARDED,
            "Seal and vault activities overlap Field Research observations",
            owners(owner("artificers_almanac", "Artificer's Almanac", true), self(true)),
            List.of("artificers_almanac is installed", "known seal/vault authority"),
            "Treat Almanac actors as foreign encounters and award only explicitly configured observations.",
            "No accidental duplicate encounter reward."));
      }
      if (codex) {
         result.add(conflict("codex_casting_gate", Domain.CASTING_GATE, Severity.WARNING, Status.GUARDED,
            "Codex unlock eligibility and Grimoire loadout eligibility both affect casting",
            owners(owner("specs_irons_spellbooks", "Spell Codex", true), self(true)),
            List.of("specs_irons_spellbooks is installed", "Codex unlock state is queried without mutation"),
            "Require the foreign unlock when applicable, then apply only Arcane Horizons' loadout rule; explain both failures.",
            "A blocked spell reports which system blocked it instead of silently failing."));
         result.add(conflict("codex_currency", Domain.CURRENCY, Severity.WARNING, Status.GUARDED,
            "Codex XP/ink investment and Insight may appear to purchase the same spell",
            owners(owner("specs_irons_spellbooks", "Spell Codex", true), self(true)),
            List.of("Codex owns its investment/refund path", "Arcane Horizons owns Insight inscriptions"),
            "Synchronize an observed unlock once and never silently charge both systems.",
            "Every acquisition path states its owner and exact cost before confirmation."));
      }

      if (!atlas && !almanac && !codex) result.add(conflict("native_authority", Domain.PROGRESSION,
         Severity.INFO, Status.COOPERATIVE, "Arcane Horizons is the only detected research framework",
         owners(self(true)), List.of("no supported optional research framework is installed"),
         "Use native progression while retaining provider provenance.",
         "All detected spell providers remain indexed even without companion frameworks."));

      addCapabilityConflict(result, MagicCompatibilityCatalog.Capability.CASTING, Domain.CASTING_GATE,
         "casting_authorities", "Multiple systems can permit, suppress, or redirect casting",
         "Evaluate every foreign casting gate first, then apply the Grimoire loadout rule. Never bypass a denial.",
         "Blocked casts identify the responsible system instead of failing silently.");
      addCapabilityConflict(result, MagicCompatibilityCatalog.Capability.MANA, Domain.MANA,
         "mana_authorities", "Multiple independent magical resources are installed",
         "Keep each resource independent. Arcane Horizons may display values but never converts or merges them.",
         "Costs remain attached to the provider that owns the spell or ritual.");
      addCapabilityConflict(result, MagicCompatibilityCatalog.Capability.PROGRESSION, Domain.PROGRESSION,
         "progression_authorities", "Multiple systems own ranks, research, skills, or unlocks",
         "Join evidence in the Research Ledger while leaving rewards and unlock state with their owner.",
         "The Grimoire explains every gate without granting foreign progress.");
      addCapabilityConflict(result, MagicCompatibilityCatalog.Capability.REACTIONS, Domain.REACTION,
         "reaction_authorities", "Multiple systems define cross-spell or elemental reactions",
         "Observe reaction results and provenance; never inject a duplicate reaction for the same event.",
         "A cast produces only the reactions selected by their owning mods.");
      addCapabilityConflict(result, MagicCompatibilityCatalog.Capability.EQUIPMENT, Domain.EQUIPMENT_BONUS,
         "equipment_authorities", "Multiple systems attach magical data or bonuses to equipment",
         "Read attributes, capabilities and tags without flattening or rewriting foreign item data.",
         "Purchased and equipped relics retain their original mod behavior and provenance.");
      addCapabilityConflict(result, MagicCompatibilityCatalog.Capability.RECIPES, Domain.RECIPE,
         "recipe_authorities", "Multiple systems define recipes, rituals, services, or trades",
         "Expose source and availability while recipes, rituals and trades remain owned by their provider.",
         "Arcane Horizons does not remove or replace a foreign acquisition path.");
      addCapabilityConflict(result, MagicCompatibilityCatalog.Capability.WORLD, Domain.WORLD_ENCOUNTER,
         "world_authorities", "Multiple systems own magical structures, loot, or encounters",
         "Record observations only; award generic research only when the actor or site is not foreign-owned.",
         "World activities cannot be claimed twice or have their loot silently replaced.");
      addCapabilityConflict(result, MagicCompatibilityCatalog.Capability.ACTORS, Domain.ACTOR_OWNERSHIP,
         "actor_authorities", "Summons, companions, servants, and hostile casters have several owners",
         "Identify ownership before adversary rewards; exclude tame, allied, summoned, or provider-owned actors.",
         "Players cannot farm Field Research from their own or another mod's summoned allies.");
      addCapabilityConflict(result, MagicCompatibilityCatalog.Capability.BALANCE, Domain.BALANCE,
         "balance_authorities", "External mods alter costs, attributes, risks, or difficulty",
         "Use runtime values as authoritative and restrict Arcane Horizons scaling to Arcane Horizons-owned content.",
         "The book reports observed values instead of stale base values or stacked global scaling.");

      // Pack-authored policies extend the report but never replace built-in
      // safety decisions. Duplicate IDs are isolated to keep explanations stable.
      Set<String> ids=result.stream().map(Conflict::id).collect(Collectors.toCollection(LinkedHashSet::new));
      for(var policy:CompatibilityPolicyDefinitions.INSTANCE.active()){
         Conflict custom=policy.conflict();if(ids.add(custom.id()))result.add(custom);
      }

      result.sort(Comparator.comparing(Conflict::domain).thenComparing(Conflict::id));
      List<String> sortedProviders = providers.stream().sorted().toList();
      return new Report(result, sortedProviders);
   }

   public static List<String> explain(Conflict conflict) {
      String owners = conflict.owners().stream()
         .map(o -> o.displayName() + (o.authoritative() ? " [authority]" : " [observer]"))
         .collect(Collectors.joining(", "));
      List<String> lines = new ArrayList<>();
      lines.add(conflict.subject());
      lines.add("Domain: " + conflict.domain().label() + " | " + conflict.status().name().toLowerCase(Locale.ROOT)
         + " | " + conflict.severity().name().toLowerCase(Locale.ROOT));
      lines.add("Owners: " + owners);
      for (String evidence : conflict.evidence()) lines.add("Evidence: " + evidence);
      lines.add("Decision: " + conflict.decision());
      lines.add("Player impact: " + conflict.playerImpact());
      return List.copyOf(lines);
   }

   private static boolean loaded(String modId) { return ModList.get().isLoaded(modId); }
   private static Owner self(boolean authoritative) {
      return owner("arcane_horizons_equipment_and_grimoires", "Arcane Horizons", authoritative);
   }
   private static Owner owner(String id, String name, boolean authoritative) {
      return new Owner(id, name, authoritative);
   }
   private static List<Owner> owners(Owner... owners) { return List.of(owners); }
   private static List<Owner> providerOwners(Set<String> providers) {
      List<Owner> owners = providers.stream().sorted().map(id -> owner(id, id, true)).collect(Collectors.toCollection(ArrayList::new));
      owners.add(self(false));
      return owners;
   }
   private static Conflict conflict(String id, Domain domain, Severity severity, Status status,
                                    String subject, List<Owner> owners, List<String> evidence,
                                    String decision, String impact) {
      return new Conflict(id, domain, severity, status, subject, owners, evidence, decision, impact);
   }

   private static void addCapabilityConflict(List<Conflict> output, MagicCompatibilityCatalog.Capability capability,
                                             Domain domain, String id, String subject, String decision, String impact) {
      List<MagicCompatibilityCatalog.Integration> active = MagicCompatibilityCatalog.installed(capability);
      if (active.size() < 2) return;
      List<Owner> owners = active.stream().map(entry -> owner(entry.modId(), entry.name(), true))
         .collect(Collectors.toCollection(ArrayList::new));
      owners.add(self(false));
      List<String> evidence = active.stream().map(entry -> entry.name() + ": " + entry.policy()).toList();
      output.add(conflict(id, domain, Severity.NOTICE, Status.GUARDED, subject, owners, evidence, decision, impact));
   }
}
