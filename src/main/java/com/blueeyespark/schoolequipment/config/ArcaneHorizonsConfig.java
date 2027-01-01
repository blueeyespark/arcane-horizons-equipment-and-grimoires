package com.blueeyespark.schoolequipment.config;

import java.util.Arrays;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import net.minecraftforge.common.ForgeConfigSpec;

/** Pack-facing rules for the Master Grimoire. */
public final class ArcaneHorizonsConfig {
   private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
   public static final ForgeConfigSpec.BooleanValue INCLUDE_NON_CRAFTABLE;
   public static final ForgeConfigSpec.BooleanValue LEGACY_REALM_GATEWAYS;
   public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXCLUDED_NAMESPACES;
   public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXCLUDED_SCHOOLS;
   public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXCLUDED_SPELLS;
   public static final ForgeConfigSpec.ConfigValue<List<? extends String>> SCHOOL_COST_PERCENT;
   public static final ForgeConfigSpec.ConfigValue<List<? extends String>> SPELL_UPGRADE_COST;
   public static final ForgeConfigSpec.IntValue UPGRADE_BASE_COST;
   public static final ForgeConfigSpec.IntValue UPGRADE_COST_PER_LEVEL;
   public static final ForgeConfigSpec.IntValue RESPEC_REFUND_PERCENT;
   public static final ForgeConfigSpec.IntValue INSIGHT_CRYSTAL_VALUE;
   public static final ForgeConfigSpec.IntValue CASTS_PER_INSIGHT;
   public static final ForgeConfigSpec.IntValue INSIGHT_CAST_MIN_TICKS;
   public static final ForgeConfigSpec.IntValue REPEAT_INSCRIPTION_DIVISOR;
   public static final ForgeConfigSpec.BooleanValue NORMAL_IRON_CASTING_WITH_SPECS;
   public static final ForgeConfigSpec.BooleanValue DISABLE_STONES_REAGENT_GATE;
   public static final ForgeConfigSpec.BooleanValue ADVERSARY_ADAPTATIONS;
   public static final ForgeConfigSpec.IntValue ADVERSARY_SPAWN_DIVISOR;
   public static final ForgeConfigSpec.IntValue ADVERSARY_DEFENSE_RADIUS;
   public static final ForgeConfigSpec.ConfigValue<List<? extends String>> MARKET_INSIGHT_VALUES;
   public static final ForgeConfigSpec.ConfigValue<List<? extends String>> MARKET_NATIVE_ONLY;
   private static final ForgeConfigSpec.IntValue[] COST_RARITY;
   public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXTENDED_RARITY_RULES;
   public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXTENDED_RARITY_INKS;
   private static final ForgeConfigSpec.IntValue[] REQUIRED_MASTERY;
   private static final ForgeConfigSpec.IntValue[] UPGRADE_INK;
   private static final ForgeConfigSpec.IntValue[] CAST_STUDY_WEIGHT;
   public static final ForgeConfigSpec.IntValue SPELL_MASTERY_DISCOUNT;
   public static final ForgeConfigSpec.IntValue SPELL_MASTERY_DISCOUNT_CAP;
   public static final ForgeConfigSpec.IntValue NON_CRAFTABLE_DIFFICULTY;
   public static final ForgeConfigSpec.IntValue NATIVE_RESEARCH_DIFFICULTY;
   public static final ForgeConfigSpec.IntValue ELDRITCH_DIFFICULTY;
   public static final ForgeConfigSpec.IntValue POCKET_DIMENSION_DIFFICULTY;
   private static final ForgeConfigSpec.IntValue[] MASTERY;
   public static final ForgeConfigSpec SPEC;

   static {
      BUILDER.push("master_grimoire");
      BUILDER.push("bookVillagerMarket");
      MARKET_INSIGHT_VALUES = BUILDER.comment("Exact item_id=Insight unit values for book trades. Set mod currencies explicitly; unknown items use 8. Native costs never change.")
         .defineListAllowEmpty("insightUnitValues", List.of("minecraft:emerald=64", "minecraft:emerald_block=576",
            "minecraft:diamond=96", "minecraft:diamond_block=864", "minecraft:iron_ingot=12", "minecraft:iron_block=108",
            "minecraft:gold_ingot=24", "minecraft:gold_block=216", "minecraft:netherite_ingot=512"), value -> value instanceof String);
      MARKET_NATIVE_ONLY = BUILDER.comment("Item IDs whose book trades require native inputs, with no Insight option. Applies to either input or result, useful for progression currencies.")
         .defineListAllowEmpty("nativeOnlyItems", List.of(), value -> value instanceof String);
      BUILDER.pop();
      INCLUDE_NON_CRAFTABLE = BUILDER.comment("Show enabled non-craftable spells as undiscovered inscriptions.")
         .define("includeNonCraftableSpells", false);
      BUILDER.push("catalogPolicy");
      EXCLUDED_NAMESPACES = BUILDER.comment("Mod namespaces hidden from new discovery, for example: example_mod")
         .defineListAllowEmpty("excludedNamespaces", List.of(), value -> value instanceof String);
      EXCLUDED_SCHOOLS = BUILDER.comment("School IDs hidden from new discovery, for example: irons_spellbooks:fire")
         .defineListAllowEmpty("excludedSchools", List.of(), value -> value instanceof String);
      EXCLUDED_SPELLS = BUILDER.comment("Individual spell IDs hidden from new discovery.")
         .defineListAllowEmpty("excludedSpells", List.of(), value -> value instanceof String);
      SCHOOL_COST_PERCENT = BUILDER.comment("School cost percentage overrides as school_id=percent. 100 keeps normal cost.")
         .defineListAllowEmpty("schoolCostPercent", List.of(), value -> value instanceof String);
      SPELL_UPGRADE_COST = BUILDER.comment("Exact target-level upgrade overrides as spell_id@level=insight.")
         .defineListAllowEmpty("spellUpgradeCost", List.of(), value -> value instanceof String);
      BUILDER.pop();
      BUILDER.push("arcane_insight");
      UPGRADE_BASE_COST = BUILDER.comment("Base Insight cost for purchasing a first spell tier or upgrading a known spell by one level.")
         .defineInRange("upgradeBaseCost", 4, 0, 1000000);
      UPGRADE_COST_PER_LEVEL = BUILDER.comment("Additional base cost for each target spell level; rarity and acquisition multipliers apply afterward.")
         .defineInRange("upgradeCostPerTargetLevel", 4, 0, 1000000);
      RESPEC_REFUND_PERCENT = BUILDER.comment("Percentage of recorded Insight spending returned when a spell is respecced.")
         .defineInRange("respecRefundPercent", 75, 0, 100);
      INSIGHT_CRYSTAL_VALUE = BUILDER.comment("Insight granted when an Arcane Insight Crystal is consumed.")
         .defineInRange("insightCrystalValue", 25, 0, 1000000);
      CASTS_PER_INSIGHT = BUILDER.comment("Study points required to earn one Insight. Spell rarity controls study points earned per qualifying cast.")
         .defineInRange("castsPerInsight", 10, 1, 1000000);
      INSIGHT_CAST_MIN_TICKS = BUILDER.comment("Minimum ticks between casts that advance Insight progress; limits spam exploits.")
         .defineInRange("insightCastMinimumTicks", 20, 0, 72000);
      REPEAT_INSCRIPTION_DIVISOR = BUILDER.comment("A repeated spell inscription grants its level/rarity/acquisition value divided by this number. Higher values grant less Insight.")
         .defineInRange("repeatInscriptionDivisor", 4, 1, 1000);
      BUILDER.push("optionalAddonCompatibility");
      NORMAL_IRON_CASTING_WITH_SPECS = BUILDER.comment(
            "Let ordinary Iron's SPELLBOOK casts (including staffs and the Master Grimoire) enter Specs' normal unlock/tier checks.",
            "This does not unlock spells or bypass Specs progression; it only removes the actionbar-only input restriction.")
         .define("normalIronCastingWithSpecs", true);
      DISABLE_STONES_REAGENT_GATE = BUILDER.comment(
            "Disable the Stones x Iron's Bridge reagent gate so its generated reagent list cannot block staffs or the Master Grimoire.",
            "All other Stones bridge features remain active.")
         .define("disableStonesReagentGate", true);
      BUILDER.pop();
      int[] costDefaults = {1, 4, 12, 35, 100};
      int[] masteryDefaults = {0, 0, 1, 2, 3};
      COST_RARITY = new ForgeConfigSpec.IntValue[5];
      REQUIRED_MASTERY = new ForgeConfigSpec.IntValue[5];
      UPGRADE_INK = new ForgeConfigSpec.IntValue[5];
      CAST_STUDY_WEIGHT = new ForgeConfigSpec.IntValue[5];
      BUILDER.push("rarityMultipliers");
      String[] nativeRarities = {"common", "uncommon", "rare", "epic", "legendary"};
      for (int i = 0; i < 5; i++) {
         String key = nativeRarities[i];
         COST_RARITY[i] = BUILDER.comment("Insight upgrade-cost multiplier for target tiers of " + key + " rarity.")
            .defineInRange(key + "UnlockV2", costDefaults[i], 0, 10000);
         REQUIRED_MASTERY[i] = BUILDER.comment("School mastery rank required to purchase a " + key + " target tier.")
            .defineInRange(key + "RequiredMastery", masteryDefaults[i], 0, 100);
         int[] inkDefaults = {0, 0, 1, 2, 3};
         UPGRADE_INK[i] = BUILDER.comment("Matching ink consumed when purchasing an upgrade whose target rarity is " + key + ".")
            .defineInRange(key + "UpgradeInk", inkDefaults[i], 0, 64);
         int[] studyDefaults = {1, 1, 2, 3, 5};
         CAST_STUDY_WEIGHT[i] = BUILDER.comment("Study points gained from a qualifying cast of a " + key + " spell.")
            .defineInRange(key + "CastStudy", studyDefaults[i], 0, 1000);
      }
      // Existing native five rarity config keys are retained for existing worlds.
      // Addon levels and extended rarity names are resolved by identity, not
      // clamped to Legendary or tied to a fragile numeric enum ordinal.
      EXTENDED_RARITY_RULES = BUILDER.comment(
          "Optional extended Iron rarity balancing as rarity=insightMultiplier,schoolMastery,matchingInkCount,castStudy.",
          "Defaults for Beyond Legendary-style Ancient, Divine and Mythic; no addon is required.",
          "Unknown rarities fail closed for upgrades until explicitly configured and an actual ink exists.",
          "This only changes Arcane Horizons and never edits other mods' loot or advancement rules.")
          .defineListAllowEmpty("extendedRarityProfiles", List.of(
              "ancient=250,4,4,7", "divine=500,5,5,9", "mythic=900,6,6,12"),
              value -> value instanceof String);
      EXTENDED_RARITY_INKS = BUILDER.comment(
          "Optional rarity=namespace:item_id ink mappings. The item must really exist in the runtime Forge registry.",
          "Mappings are only used by our Master Grimoire's own upgrade transactions; no third-party recipe is changed.",
          "Add or update rows for other installed addons; unknown items fail closed rather than charging Common Ink.")
          .defineListAllowEmpty("extendedRarityInkItems", List.of(
              "ancient=beyond_legendary:ancient_ink",
              "divine=beyond_legendary:divine_ink",
              "mythic=beyond_legendary:mythic_ink"),
              value -> value instanceof String);
      BUILDER.pop();
      BUILDER.push("acquisitionDifficulty");
      NON_CRAFTABLE_DIFFICULTY = BUILDER.comment("Unlock-cost multiplier for spells that disallow ordinary crafting.")
         .defineInRange("nonCraftableMultiplier", 3, 1, 10000);
      NATIVE_RESEARCH_DIFFICULTY = BUILDER.comment("Displayed difficulty multiplier for spells requiring their parent mod's research system.")
         .defineInRange("nativeResearchMultiplier", 6, 1, 10000);
      ELDRITCH_DIFFICULTY = BUILDER.comment("Minimum acquisition multiplier for Iron's Eldritch school and its costly manuscript path.")
         .defineInRange("eldritchSchoolMultiplier", 5, 1, 10000);
      POCKET_DIMENSION_DIFFICULTY = BUILDER.comment("Specific multiplier for Pocket Dimension's Ancient Knowledge and Echo Shard progression.")
         .defineInRange("pocketDimensionMultiplier", 10, 1, 10000);
      BUILDER.pop();
      BUILDER.pop();
      BUILDER.push("fieldResearch");
      BUILDER.push("arcaneAdversaries");
      ADVERSARY_ADAPTATIONS = BUILDER.comment(
            "Give Arcane Horizons-promoted adversaries one visible, school-themed vanilla effect.",
            "This never modifies foreign encounter mobs, attributes, AI, loot tables, or native progression.")
         .define("enableSchoolAdaptations", true);
      ADVERSARY_SPAWN_DIVISOR = BUILDER.comment(
            "Approximately one in this many eligible vanilla hostile spawns becomes an adversary near an active DEFEND site.",
            "Set to 1 for every eligible spawn or raise it to make encounters rarer.")
         .defineInRange("promotionSpawnDivisor", 6, 1, 10000);
      ADVERSARY_DEFENSE_RADIUS = BUILDER.comment("Maximum block radius around an active DEFEND site where promotions can occur.")
         .defineInRange("defenseSiteRadius", 96, 8, 512);
      BUILDER.pop(2);
      BUILDER.push("mastery");
      SPELL_MASTERY_DISCOUNT = BUILDER.comment("Insight upgrade discount per mastery rank of that exact spell, in percent.")
         .defineInRange("spellUpgradeDiscountPerRank", 5, 0, 100);
      SPELL_MASTERY_DISCOUNT_CAP = BUILDER.comment("Maximum Insight upgrade discount earned from exact-spell mastery, in percent.")
         .defineInRange("spellUpgradeDiscountCap", 25, 0, 100);
      int[] defaults = {10, 25, 50, 100, 250};
      MASTERY = new ForgeConfigSpec.IntValue[defaults.length];
      for (int i = 0; i < defaults.length; i++) {
         MASTERY[i] = BUILDER.comment("Cast count required for mastery rank " + (i + 1) + ".")
            .defineInRange("rank" + (i + 1), defaults[i], 1, 1_000_000);
      }
      BUILDER.pop(2);
      BUILDER.push("legacyRealm");
      LEGACY_REALM_GATEWAYS = BUILDER.comment(
          "Archive mode is the default: no new Forgotten Realm gateways or entries.",
          "Existing dimension IDs, saved links and player return paths remain readable.",
          "Enable only to revisit the archived dimension features in an existing world.")
         .define("enableGateways", false);
      BUILDER.pop();
      SPEC = BUILDER.build();
   }

   private ArcaneHorizonsConfig() {}

   public static boolean legacyRealmEnabled() {
      // The Gradle GameTest runner explicitly opts in to keep exercising
      // archived save/portal compatibility; retail runs use the config only.
      return Boolean.getBoolean("arcane.horizons.testLegacyRealmGateways") || LEGACY_REALM_GATEWAYS.get();
   }

   public static int[] masteryThresholds() {
      return Arrays.stream(MASTERY).mapToInt(ForgeConfigSpec.IntValue::get).sorted().distinct().toArray();
   }

   /** The native five keys keep their original saved configuration semantics. */
   private static int nativeRarityIndex(SpellRarity rarity) {
      if (rarity == null) return -1;
      return switch (rarity.name()) {
         case "COMMON" -> 0;
         case "UNCOMMON" -> 1;
         case "RARE" -> 2;
         case "EPIC" -> 3;
         case "LEGENDARY" -> 4;
         default -> -1;
      };
   }

   /** A mod may inject new rarity names without requiring a hard dependency. */
   private static int extendedRarity(SpellRarity rarity, int field, int fallback, int cap) {
      if (rarity == null) return fallback;
      for (String row : EXTENDED_RARITY_RULES.get()) {
         int index = row.indexOf('=');
         if (index <= 0 || !row.substring(0, index).trim().equalsIgnoreCase(rarity.name())) continue;
         String[] values = row.substring(index + 1).split(",", -1);
         if (values.length != 4) return fallback;
         try {
            int parsed = Integer.parseInt(values[field].trim());
            return parsed < 0 || parsed > cap ? fallback : parsed;
         } catch (NumberFormatException invalid) {
            return fallback;
         }
      }
      return fallback;
   }

   /** Read a configured optional addon ink item only; never fabricate registry entries. */
   public static ResourceLocation extendedInkId(SpellRarity rarity) {
      if (rarity == null) return null;
      for (String row : EXTENDED_RARITY_INKS.get()) {
         int split = row.indexOf('=');
         if (split < 1 || !row.substring(0, split).trim().equalsIgnoreCase(rarity.name())) continue;
         return ResourceLocation.tryParse(row.substring(split + 1).trim());
      }
      return null;
   }

   public static int insightCostMultiplier(SpellRarity rarity) {
      int nativeIndex = nativeRarityIndex(rarity);
      return nativeIndex >= 0 ? COST_RARITY[nativeIndex].get()
          : extendedRarity(rarity, 0, 1000, 10000);
   }

   public static int requiredMastery(SpellRarity rarity) {
      int nativeIndex = nativeRarityIndex(rarity);
      return nativeIndex >= 0 ? REQUIRED_MASTERY[nativeIndex].get()
          : extendedRarity(rarity, 1, 100, 100);
   }

   public static int upgradeInkRequired(SpellRarity rarity) {
      int nativeIndex = nativeRarityIndex(rarity);
      return nativeIndex >= 0 ? UPGRADE_INK[nativeIndex].get()
          : extendedRarity(rarity, 2, 64, 64);
   }

   public static int castStudyWeight(SpellRarity rarity) {
      int nativeIndex = nativeRarityIndex(rarity);
      return nativeIndex >= 0 ? CAST_STUDY_WEIGHT[nativeIndex].get()
          : extendedRarity(rarity, 3, 0, 1000);
   }

   public static boolean catalogAllows(ResourceLocation spell, ResourceLocation school) {
      if (spell == null || school == null) return false;
      return !contains(EXCLUDED_NAMESPACES.get(), spell.getNamespace())
         && !contains(EXCLUDED_SCHOOLS.get(), school.toString())
         && !contains(EXCLUDED_SPELLS.get(), spell.toString());
   }

   public static int applyUpgradeOverrides(ResourceLocation spell, ResourceLocation school, int targetLevel, int computed) {
      Integer exact = lookup(SPELL_UPGRADE_COST.get(), spell + "@" + targetLevel);
      if (exact != null) return exact;
      return percent(computed, lookup(SCHOOL_COST_PERCENT.get(), school.toString()));
   }

   private static boolean contains(List<? extends String> values, String sought) {
      return values.stream().map(String::trim).anyMatch(value -> value.equalsIgnoreCase(sought));
   }

   private static Integer lookup(List<? extends String> entries, String sought) {
      for (String entry : entries) {
         int split = entry.lastIndexOf('=');
         if (split < 1 || !entry.substring(0, split).trim().equalsIgnoreCase(sought)) continue;
         try { return Math.max(0, Integer.parseInt(entry.substring(split + 1).trim())); }
         catch (NumberFormatException ignored) { return null; }
      }
      return null;
   }

   private static int percent(int value, Integer percentage) {
      if (percentage == null) return value;
      return (int)Math.min(Integer.MAX_VALUE, Math.max(0L, ((long)value * percentage + 99L) / 100L));
   }
}
