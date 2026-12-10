package com.blueeyespark.schoolequipment.compat;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.ModList;

/**
 * Server-safe ownership catalog for optional magic mods. Entries contain no
 * optional class references, so every integration remains a soft dependency.
 */
public final class MagicCompatibilityCatalog {
   private MagicCompatibilityCatalog() {}

   public enum Capability {
      SPELL_CONTENT, CASTING, MANA, PROGRESSION, REACTIONS, EQUIPMENT,
      RECIPES, WORLD, ACTORS, BALANCE
   }

   public enum SupportLevel { FULL_ADAPTER, SYSTEM_ADAPTER, VERIFIED_CONTENT, GUARDED_POLICY }

   private static final Set<String> FULL_ADAPTERS = Set.of("irons_spellbooks", "spell_atlas",
      "artificers_almanac", "specs_irons_spellbooks", "ars_nouveau_spellbooks", "ebwizardry");
   private static final Set<String> SYSTEM_ADAPTERS = Set.of("nomorespellbooks", "spellranks",
      "cursed_school", "arcane_manifestation", "magicnpcs", "ars_n_spells",
      "bloodmagic", "botania", "occultism", "mna", "goety", "goetyiron", "goetyironlink",
      "primalmagick", "wizards_reborn", "pmmo", "pmmo_spellbooks_compat", "puffish_skills",
      "irons_spells_dynamic_skilltree", "elemental_reactions", "spell_reaction", "hexcasting",
      "naturesaura", "vampirism", "vampire_spells_addon", "spiritual_revival",
      "bloodmagicgreaterorbs", "bloodsmeltery", "blood_works", "dagger_of_bloodletting",
      "ars_nouveau", "ars_elemental", "ars_artifice", "ars_additions", "ars_controle", "ars_creo",
      "ars_conflux", "arscurios", "ars_wa", "ars_botania", "ars_ocultas", "endersourcejars",
      "spell_engine", "spell_power", "wizards", "elemental_wizards_rpg", "lne_wizards",
      "war3spells", "paladin_spells", "allthewizardgear", "wizard_samurai", "wizardcompanion",
      "wizardshelp", "wizard_tower", "arcane_spell_sword", "arcaneascension", "iron_att",
      "irons_easyscroll_forge", "irons_recipe_additions", "irons_restrictions",
      "irons_spellbooks_tweaks", "irons_spells_balancing", "irons_spells_delight",
      "irons_spells_enchantments", "no_concentration", "spell_combo_system",
      "irons_epic_spell_slingers", "irons_spellbooks_epicfight_casting",
      "irons_spellbooks_epicfight_armor_compat", "irons_epicfight_summon_fix",
      "epicspellsnwizards_epicfight_ironsspells_compat", "warspire_punchy_irons_compat",
      "shoulder_surfing_irons_spells_integration", "ambidexterity", "one_mana_bar",
      "irons_spellbooks_light_pollution", "irons_spells_js", "easy_villagers_iron_spells_compat",
      "wind_spellbooks", "traveloptics", "alexs_caves_spellbooks", "ioticspellbooks",
      "cataclysm_spellbooks", "esoteric_spell", "twilight_spellbooks", "legendary_spellbooks",
      "universal_spell", "iss_magicfromtheeast", "cursespells", "sarps_spells", "antimagic",
      "ashen_grimoire", "authentic_wizardry", "even_more_magic", "more_magic", "osmiumsmagic",
      "bigeater_magic", "magicguns", "magictreasures", "pactmagic", "voicespells", "darkermagic",
      "advs_spells_arts", "apprenticecodex", "arcane_mag", "arcane_mastery", "arcaneessenceblock",
      "ars_extensions", "bielgg_spells", "create_wizardry", "draconic_spells", "dynamic_difficulty_k",
      "ebwmagicprotection", "ec_isasb_plugin", "acolyte", "alignment", "alshanex_familiars",
      "as_you_wish", "beyond_legendary", "constructs_casting", "covenant_of_the_seven",
      "darkdoppelganger", "demonology", "elder_tales", "frierenvoid", "geoalignment",
      "actionbar", "arcane_model_bridge", "berezka_api_for_irons_spellbooks", "dac_efm_iss",
      "dacxirons", "ebw_iron", "efis_firstperson", "efiscompat", "efs_iss",
      "emf_compat_iron_spells", "goldcrownissb", "grandsigil", "grimal", "grounded_ebwiz",
      "gtbcs_geomancy_plus", "gtbcs_spell_lib", "irons_chronomancy",
      "irons_spells_mob_type_fix_1790741835", "iss_csw", "iss_elden_ring",
      "iss_ink_upgrade_recipes", "iss_ponder", "issrzrlink", "magic_schools",
      "minecoloniesmages", "pmmo_skill_books", "scrollshelf", "simplyenemy",
      "stones_irons_bridge", "terra_curio", "wizard_terra_cuiros", "wynncasting",
      "spells_gone_wrong", "customvillagertrades", "villageredit", "bountiful",
      "bountycraft", "numismatics", "workers", "recruits", "almostunified", "polymorph",
      "create", "createaddoncompatibility", "arcanehorizons_repairstation", "culinary_convergence",
      "botanicadds", "aether", "blue_skies", "alexscaves", "deeperdarker", "undergarden",
      "voidscape", "biomancy", "sophisticatedbackpacks", "aether_chronicles",
      "aether_villages", "elytraslot", "emerald_armour_and_tools", "ardas_uncrafting_table",
      "sculks_of_arda", "spore", "sporedimension", "herbalistmod", "the_deep_void",
      "gamma_creatures", "the_abyssal_leviathan");
      

   public record Integration(String modId, String name, Set<Capability> capabilities, String policy) {
      public Integration {
         capabilities = Set.copyOf(capabilities);
      }
      public boolean has(Capability capability) { return capabilities.contains(capability); }
   }

   private static final List<Integration> ENTRIES = List.of(
      entry("irons_spellbooks", "Iron's Spells 'n Spellbooks", "Required spell foundation", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.EQUIPMENT),
      entry("spell_atlas", "Spell's Atlas", "Observe public research; Atlas owns rewards and encounters", Capability.PROGRESSION, Capability.REACTIONS, Capability.WORLD, Capability.ACTORS, Capability.BALANCE),
      entry("artificers_almanac", "Artificer's Almanac", "Observe equipment metadata; Almanac owns item calculations", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD),
      entry("specs_irons_spellbooks", "Spell Codex", "Honor its unlock gate and never double-charge", Capability.CASTING, Capability.PROGRESSION, Capability.RECIPES),
      entry("ars_nouveau", "Ars Nouveau", "Preserve glyph, source and spellbook authority", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES),
      entry("ars_nouveau_spellbooks", "Ars Nouveau Spellbooks", "Use the guarded recipe import and proxy-casting adapter", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.EQUIPMENT, Capability.RECIPES),
      entry("mna", "Mana and Artifice", "Preserve mana, ritual and progression authority", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD),
      entry("botania", "Botania", "Observe mana, relics and recipes without conversion", Capability.MANA, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD),
      entry("occultism", "Occultism", "Observe rituals and familiars without claiming ownership", Capability.PROGRESSION, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("goety", "Goety", "Keep soul energy, focuses and servants authoritative", Capability.CASTING, Capability.MANA, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS),
      entry("bloodmagic", "Blood Magic", "Keep LP, rituals and orb progression authoritative", Capability.MANA, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD),
      entry("naturesaura", "Nature's Aura", "Observe aura economy and rituals without conversion", Capability.MANA, Capability.PROGRESSION, Capability.RECIPES, Capability.WORLD),
      entry("hexcasting", "Hex Casting", "Preserve pattern casting and media authority", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.RECIPES),
      entry("ebwizardry", "Electroblob's Wizardry", "Use guarded native wand bridge; preserve progression", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.PROGRESSION, Capability.EQUIPMENT),
      entry("spell_engine", "Spell Engine", "Index content while its casting engine remains authoritative", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT),
      entry("wizards", "Wizards", "Index Spell Engine content and equipment", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT),
      entry("wizards_reborn", "Wizards Reborn", "Observe independent research and equipment", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD),
      entry("primalmagick", "Primal Magick", "Preserve research and ritual progression", Capability.CASTING, Capability.MANA, Capability.PROGRESSION, Capability.RECIPES, Capability.WORLD),
      entry("vampirism", "Vampirism", "Preserve blood progression and ritual authority", Capability.MANA, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.WORLD),
      entry("nomorespellbooks", "No More Spellbooks", "Honor learned-casting rules before Grimoire loadouts", Capability.CASTING, Capability.PROGRESSION, Capability.BALANCE),
      entry("spell_actionbar", "Spell Actionbar", "Observe external casting eligibility", Capability.CASTING),
      entry("voicespells", "Incantation", "Treat voice activation as an external casting gate", Capability.CASTING),
      entry("voicecmd", "Voicebound Spells", "Treat voice activation as an external casting gate", Capability.CASTING),
      entry("voicecastaddon", "Voice Cast", "Treat voice activation as an external casting gate", Capability.CASTING),
      entry("antimagic", "Anti-Magic", "Never bypass suppression or immunity rules", Capability.CASTING, Capability.BALANCE),
      entry("spellranks", "Spell Ranks", "Expose rank requirements; never rewrite rank data", Capability.CASTING, Capability.PROGRESSION, Capability.BALANCE),
      entry("irons_spells_dynamic_skilltree", "Dynamic Spell Skill Tree", "Expose skill gates without granting nodes", Capability.CASTING, Capability.PROGRESSION),
      entry("pmmo_spellbooks_compat", "Project MMO Spellbooks", "Expose level gates without granting levels", Capability.CASTING, Capability.PROGRESSION),
      entry("irons_spellbooks_pufferfish_compat", "Iron/Pufferfish Skills", "Expose skill gates without granting skills", Capability.CASTING, Capability.PROGRESSION),
      entry("pufferfish_unofficial_additions", "Pufferfish Skill Additions", "Observe skill ownership", Capability.PROGRESSION),
      entry("elemental_reactions", "Elemental Reactions", "Do not duplicate foreign reactions", Capability.REACTIONS, Capability.BALANCE),
      entry("spell_reaction", "Spell Reaction", "Do not duplicate foreign reactions", Capability.REACTIONS, Capability.BALANCE),
      entry("irons_spells_balancing", "Iron's Spells Balancing", "Display external balance authority", Capability.BALANCE),
      entry("irons_spellbooks_tweaks", "Iron's Spellbooks Tweaks", "Display external rule overrides", Capability.BALANCE),
      entry("dynamic_difficulty_k", "Dynamic Magic Difficulty", "Do not stack global difficulty scaling", Capability.BALANCE, Capability.WORLD),
      entry("spells_gone_wrong", "Spells Gone Wrong", "Preserve its casting consequences", Capability.CASTING, Capability.BALANCE),
      entry("customvillagertrades", "Custom Villager Trades", "Catalog server-authored listings as exact, separately validated transactions", Capability.RECIPES, Capability.PROGRESSION),
      entry("villageredit", "Villager Edit", "Leave per-entity offer edits authoritative and never mutate live villagers", Capability.RECIPES),
      entry("bountiful", "Bountiful", "Preserve bounty criteria, reputation and reward authority", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.ACTORS),
      entry("bountycraft", "BountyCraft", "Preserve contract encounters and emerald reward ownership", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS),
      entry("alexsmobs", "Alex's Mobs", "Preserve creature, taming, transmutation and loot ownership", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("butchery", "Butchery", "Preserve carcass processing, workstations, recipes and creature rewards", Capability.PROGRESSION, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("butchery_alexs_mobs", "Butchery: Alex's Mobs", "Preserve the provider-specific carcass and processing bridge", Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("numismatics", "Create: Numismatics", "Recognize alternate currency while leaving accounts and shops authoritative", Capability.EQUIPMENT, Capability.RECIPES, Capability.BALANCE),
      entry("workers", "Villager Workers", "Preserve worker jobs, inventories and actor ownership", Capability.PROGRESSION, Capability.ACTORS, Capability.WORLD),
      entry("recruits", "Villager Recruits", "Preserve recruit commands, inventories and combat ownership", Capability.EQUIPMENT, Capability.ACTORS, Capability.WORLD),
      entry("almostunified", "Almost Unified", "Preserve material and recipe unification authority", Capability.RECIPES),
      entry("polymorph", "Polymorph", "Preserve same-input recipe selection authority", Capability.RECIPES),
      entry("createaddoncompatibility", "Create: Addon Compatibility", "Preserve generated Create-addon recipe bridges", Capability.RECIPES),
      entry("create_biotech", "Create: Biotech", "Preserve biological machinery, captured contraptions and creature interactions", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("create_ca", "Create: Components and Additions", "Preserve components, kinetics and native processing routes", Capability.EQUIPMENT, Capability.RECIPES),
      entry("create_connected", "Create: Connected", "Preserve kinetics, mounted fluids, inventories and contraption interactions", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD),
      entry("create_factory_logistics", "Create Factory Logistics", "Preserve factory networks, packages, represented fluids and routing", Capability.RECIPES, Capability.WORLD),
      entry("create_fuel_motor", "Create: Fuel Motor", "Preserve configured motor fuels and kinetic generation", Capability.RECIPES, Capability.WORLD, Capability.BALANCE),
      entry("create_more_additions", "Create: Crafts & More Additions", "Preserve Electrum equipment and Create processing provenance", Capability.EQUIPMENT, Capability.RECIPES),
      entry("create_pneuequip", "Create: Pneumatic Equipment", "Preserve compressed-air equipment and stored-air ownership", Capability.EQUIPMENT, Capability.RECIPES, Capability.BALANCE),
      entry("create_winery", "Create: Winery", "Preserve cellars, fermentation, fluids and drink effects", Capability.RECIPES, Capability.WORLD, Capability.BALANCE),
      entry("createbigcannons", "Create Big Cannons", "Preserve cannon assemblies, ammunition, damage and firing ownership", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS, Capability.BALANCE),
      entry("createdeco", "Create Deco", "Preserve decorative recipes and vault storage ownership", Capability.RECIPES, Capability.WORLD),
      entry("destroy", "Destroy", "Preserve molecular chemistry, mixtures, machines and explosive payloads", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.BALANCE),
      entry("displaydelight", "Display Delight", "Preserve plated food, interactions and registered villager listings", Capability.RECIPES, Capability.WORLD),
      entry("etched", "Etched", "Preserve custom media metadata, inventories and playback ownership", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD),
      entry("railways", "Create: Steam 'n' Rails", "Preserve trains, tracks, schedules, conductors and mounted storage", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("tfmg", "Create: The Factory Must Grow", "Preserve industrial fluids, electricity, machines and factory networks", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.BALANCE),
      entry("createbiomass", "Create: Biomass", "Preserve biomass fluids and processing provenance", Capability.RECIPES, Capability.WORLD),
      entry("createliquidfuel", "Create Liquid Fuel", "Preserve Blaze Burner liquid-fuel definitions and consumption", Capability.RECIPES, Capability.BALANCE),
      entry("cgs", "Create: Gunsmithing", "Preserve firearm state, ammunition, assembly and combat ownership", Capability.EQUIPMENT, Capability.RECIPES, Capability.ACTORS, Capability.BALANCE),
      entry("createenergycannons", "Create Energy Cannons", "Preserve energy, cannon mounts, laser burns and projectiles", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS, Capability.BALANCE),
      entry("biomesoplenty", "Biomes O' Plenty", "Preserve biome placement, world features, fluids and acquisition", Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("biomeswevegone", "Oh The Biomes We've Gone", "Preserve worldgen, creatures, crops and configured trades", Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("immersive_aircraft", "Immersive Aircraft", "Preserve aircraft, cargo, fuel, upgrades, weapons and passengers", Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS),
      entry("simpleplanes", "Simple Planes", "Preserve planes, cargo, energy, fuel and installed upgrades", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("smallships", "Small Ships", "Preserve ships, cargo, passengers, cannons and damage state", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("trotting_wagons", "Trotting Wagons", "Preserve wagons, storage, towing and steering state", Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS),
      entry("trotting_wagon_compat", "Trotting Wagon Compat", "Preserve Recruits-to-wagon control ownership", Capability.WORLD, Capability.ACTORS),
      entry("wormhole", "Wormhole", "Preserve portal groups, target routing and stored energy", Capability.RECIPES, Capability.WORLD, Capability.BALANCE),
      entry("cbc_cw", "CBC: Chemical Warfare", "Preserve chemicals, synthesis and cannon payload ownership", Capability.RECIPES, Capability.WORLD, Capability.ACTORS, Capability.BALANCE),
      entry("cbc_at", "CBC Advanced Technology", "Preserve heavy autocannons, inventories, ammunition and recoil", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS, Capability.BALANCE),
      entry("sporecontainment", "Spore: Mycelium Containment", "Preserve containment worldgen and compatibility decisions", Capability.PROGRESSION, Capability.WORLD, Capability.ACTORS),
      entry("manhunter", "Manhunter", "Preserve its profession, soul progression and registered trades", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES, Capability.ACTORS),
      entry("molten_metals", "Molten Metals", "Preserve molten fluids, material tags and processing recipes", Capability.RECIPES, Capability.WORLD),
      entry("nuclearboiler", "Nuclear Boiler", "Preserve boiler heater integration and heat authority", Capability.RECIPES, Capability.BALANCE),
      entry("skarrier_mobs", "Skarrier Mobs", "Preserve creatures, structures, equipment and encounter rewards", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("tfmc", "The Factory Must Backport", "Preserve its narrow TFMG/Create compatibility patch", Capability.RECIPES, Capability.BALANCE),
      entry("thermodynamics", "Thermodynamics", "Preserve steam pressure, remote engines, fluids and energy", Capability.RECIPES, Capability.WORLD, Capability.BALANCE),
      entry("tobacconistmod", "Tobacconist", "Preserve crops, drying, fermentation, effects and logistics", Capability.PROGRESSION, Capability.RECIPES, Capability.WORLD, Capability.BALANCE),
      entry("adchimneys", "Advanced Chimneys", "Preserve smoke routing, pumps, ducts and source integrations", Capability.RECIPES, Capability.WORLD, Capability.BALANCE),
      entry("amendments", "Amendments", "Preserve enhanced block interactions, soft fluids and cauldron recipes", Capability.RECIPES, Capability.WORLD, Capability.BALANCE),
      entry("anvilrestoration", "Anvil Restoration", "Preserve server-owned anvil repair interaction and consumption", Capability.EQUIPMENT, Capability.BALANCE),
      entry("ashenwheat", "Ashenwheat", "Preserve crops, food effects, recipes and world acquisition", Capability.RECIPES, Capability.WORLD, Capability.BALANCE),
      entry("bugs_aplenty", "Bugs Aplenty", "Preserve insects, nests, world features and rewards", Capability.WORLD, Capability.ACTORS),
      entry("brewincompatdelight", "Cocktails Delight", "Preserve drinks, fluids, crops and consumption effects", Capability.RECIPES, Capability.WORLD, Capability.BALANCE),
      entry("cheesus", "Cheesus", "Preserve cheese processing, foods and advancement triggers", Capability.RECIPES, Capability.WORLD, Capability.BALANCE),
      entry("pipeorgans", "Create: Sound of Steam", "Preserve MIDI data, music machines, inventories and playback", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD),
      entry("sawmill", "Universal Sawmill", "Preserve generated recipes, ordering and Carpenter trades", Capability.RECIPES, Capability.WORLD),
      entry("clockwork", "Clockwork", "Preserve loaded tools, potion payloads, actors and movement authority", Capability.EQUIPMENT, Capability.RECIPES, Capability.ACTORS, Capability.BALANCE),
      entry("creategbd", "Guardian Beam Defense", "Preserve turret targeting, energy, lasers and contraption state", Capability.EQUIPMENT, Capability.RECIPES, Capability.ACTORS, Capability.BALANCE),
      entry("mcreator_create_mod", "Create: Jade Quartz", "Preserve Jade Sugar fluid, poisoning, brewing and world acquisition", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.BALANCE),
      entry("ironchest", "Iron Chests", "Keep tiered storage inventories and upgrades opaque", Capability.EQUIPMENT, Capability.RECIPES),
      entry("ironfurnaces", "Iron Furnaces", "Preserve machine inventories, processing and energy authority", Capability.EQUIPMENT, Capability.RECIPES, Capability.BALANCE),
      entry("simpleores", "Simple Ores", "Preserve ores, equipment, worldgen and acquisition progression", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD),
      entry("fusion", "SimpleOres Fusion", "Preserve alloy-furnace inventories, fuel and processing recipes", Capability.EQUIPMENT, Capability.RECIPES),
      entry("slavic_delight", "Slavic Delight", "Preserve food processing inventories, recipes and effects", Capability.EQUIPMENT, Capability.RECIPES, Capability.BALANCE),
      entry("supplementaries", "Supplementaries", "Preserve containers, fluids, moving blocks and merchant ownership", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("vanillabackport", "VanillaBackport", "Respect feature-gated backports, containers and world progression", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("naturescompass", "Nature's Compass", "Preserve dimension-aware biome search, state and packet authority", Capability.EQUIPMENT, Capability.WORLD),
      entry("arcanehorizons_repairstation", "Mechanical Repair Station", "Preserve companion machine repair and resource authority", Capability.EQUIPMENT, Capability.RECIPES),
      entry("culinary_convergence", "Culinary Convergence", "Preserve companion food semantics, recipes and effects", Capability.EQUIPMENT, Capability.RECIPES, Capability.BALANCE),
      entry("botanicadds", "Botanic Additions", "Preserve Botania mana, flowers, devices and recipes", Capability.MANA, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD),
      entry("create", "Create", "Preserve kinetic, contraption, processing, storage and equipment ownership", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.BALANCE),
      entry("aether", "The Aether", "Preserve dimension progression, equipment, entities and loot", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("aether_villages", "Aether Villages", "Preserve its structure-only Aether village content without inventing trades", Capability.WORLD, Capability.ACTORS),
      entry("elytraslot", "Elytra Slot", "Preserve Curios-backed flight equipment and complete stack data", Capability.EQUIPMENT, Capability.BALANCE),
      entry("emerald_armour_and_tools", "Emerald Armour and Tools", "Index ordinary equipment and recipes with provider provenance", Capability.EQUIPMENT, Capability.RECIPES),
      entry("blue_skies", "Blue Skies", "Preserve dimension, dungeon, boss and equipment ownership", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS),
      entry("alexscaves", "Alex's Caves", "Preserve cave content, equipment, actors and acquisition", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("deeperdarker", "Deeper and Darker", "Preserve Otherside and sculk progression ownership", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS),
      entry("undergarden", "The Undergarden", "Preserve dimension, equipment, actors and loot ownership", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS),
      entry("voidscape", "Voidscape", "Preserve void exposure, progression, equipment and actors", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS, Capability.BALANCE),
      entry("biomancy", "Biomancy", "Preserve biological processing, equipment and actors", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("ardas_uncrafting_table", "Arda's Uncrafting Table", "Preserve dismantling ownership and prevent resale duplication", Capability.EQUIPMENT, Capability.RECIPES, Capability.BALANCE),
      entry("sculks_of_arda", "Arda's Sculks", "Preserve sculk dimension, equipment, actors and acquisition", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("spore", "Spore", "Preserve infection, organisms, equipment and encounter ownership", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS, Capability.BALANCE),
      entry("sporedimension", "Spore Dimension", "Preserve portal and dimension progression ownership", Capability.PROGRESSION, Capability.WORLD, Capability.ACTORS),
      entry("herbalistmod", "Herbalist", "Preserve brewing and trip progression while indexing its sixteen profession trades", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("the_deep_void", "The Deep Void", "Preserve dimension, bosses, equipment and loot ownership", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS),
      entry("gamma_creatures", "Gamma Creatures", "Preserve gamma dimension, creatures, equipment and loot", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS),
      entry("the_abyssal_leviathan", "The Abyssal Leviathan", "Preserve boss encounter, equipment and reward ownership", Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS, Capability.BALANCE),
      entry("sophisticatedbackpacks", "Sophisticated Backpacks", "Preserve nested inventory and upgrade serialization", Capability.EQUIPMENT, Capability.RECIPES),
      entry("aether_chronicles", "Aether Chronicles", "Index Aether spells and equipment while preserving Aether progression, loot and summons", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS, Capability.BALANCE),
      entry("one_mana_bar", "One Mana Bar", "Share display only; never merge or convert mana", Capability.MANA),
      entry("ars_n_spells", "Ars 'n Spells", "Expose cross-system ownership without merging mana", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.EQUIPMENT),
      entry("irons_nouveau", "Iron's Nouveau", "Observe the bridge and avoid duplicate conversion", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.RECIPES),
      entry("ars_conflux", "Ars Conflux", "Observe Ars/Hex bridge ownership", Capability.CASTING, Capability.MANA, Capability.RECIPES),
      entry("ars_botania", "Ars Botania", "Observe mana bridge ownership", Capability.MANA, Capability.RECIPES),
      entry("ars_ocultas", "Ars Ocultas", "Observe ritual bridge ownership", Capability.RECIPES, Capability.WORLD),
      entry("tomeofblood", "Tome of Blood", "Observe Ars/Blood bridge ownership", Capability.MANA, Capability.EQUIPMENT, Capability.RECIPES),
      entry("goetyiron", "Goety Iron", "Observe Goety/Iron bridge ownership", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT),
      entry("goetyironlink", "Goety Iron Link", "Observe Goety/Iron progression bridge", Capability.SPELL_CONTENT, Capability.PROGRESSION),
      entry("ironbound_ars", "Ironbound Ars", "Observe Ars/Iron bridge ownership", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA),
      entry("create_wizardry", "Create Wizardry", "Preserve foreign recipe ownership", Capability.EQUIPMENT, Capability.RECIPES),
      entry("ars_creo", "Ars Creo", "Preserve foreign recipe ownership", Capability.RECIPES),
      entry("spellbooks_craft", "Spellbooks Craft", "Show recipes without replacing them", Capability.RECIPES),
      entry("irons_anvil_on_demand", "Iron's Anvil On Demand", "Show service provenance without duplicating it", Capability.RECIPES),
      entry("easy_villagers_iron_spells_compat", "Easy Villagers/Iron", "Preserve villager trade ownership", Capability.RECIPES),
      entry("irons_spellbooks_emc", "Iron's Spellbooks EMC", "Preserve ProjectE valuation authority", Capability.RECIPES),
      entry("allthewizardgear", "All The Wizard Gear", "Catalog equipment and retain provider data", Capability.EQUIPMENT),
      entry("spellbooks_attributes_reforged", "Spellbook Attributes Reforged", "Display external attributes without recalculation", Capability.EQUIPMENT, Capability.BALANCE),
      entry("irons_spells_enchantments", "Iron's Spell Enchantments", "Preserve enchantment calculation and provenance", Capability.EQUIPMENT, Capability.BALANCE),
      entry("ec_isasb_plugin", "Expanded Combat/Iron", "Preserve combat attribute ownership", Capability.EQUIPMENT, Capability.BALANCE),
      entry("magicnpcs", "Magic NPCs", "Exclude externally owned casters from generic rewards", Capability.ACTORS, Capability.WORLD),
      entry("wizardcompanion", "Wizard Companion", "Exclude companion casters from adversary rewards", Capability.ACTORS),
      entry("wizardshelp", "Wizard's Help", "Exclude owned summons from adversary rewards", Capability.ACTORS),
      entry("summon_guard", "Summon Guard", "Exclude owned summons from adversary rewards", Capability.ACTORS),
      entry("golemmagicka", "Golem Magicka", "Exclude owned golems from adversary rewards", Capability.ACTORS, Capability.WORLD),
      entry("spiritual_revival", "Spiritual Revival", "Preserve spirit actor and encounter ownership", Capability.SPELL_CONTENT, Capability.EQUIPMENT, Capability.ACTORS, Capability.WORLD),
      entry("wizard_tower", "Wizard Tower", "Record sites without altering structures or loot", Capability.WORLD),
      entry("magictreasures", "Magic Treasures", "Record loot provenance without replacing loot tables", Capability.EQUIPMENT, Capability.WORLD)
      ,entry("advs_spells_arts", "Advanced Spells and Arts", "Index registered spells and retain provider combat rules", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT)
      ,entry("apprenticecodex", "Apprentice Codex", "Index its beginner book while preserving native acquisition", Capability.SPELL_CONTENT, Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("arcane_mag", "Arcane Mag", "Preserve TACZ weapon casting and ammunition behavior", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT)
      ,entry("arcane_spell_sword", "Arcane Spell Sword", "Catalog equipment and preserve its combat attributes", Capability.EQUIPMENT, Capability.BALANCE)
      ,entry("arcane_manifestation", "Arcane Manifestation", "Index domain spells and defer encounter balance", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.WORLD, Capability.ACTORS, Capability.BALANCE)
      ,entry("ashen_grimoire", "Ashen Grimoire", "Index occult spells, books, and their source provenance", Capability.SPELL_CONTENT, Capability.EQUIPMENT, Capability.WORLD)
      ,entry("hazennstuff", "Hazen 'N Stuff", "Inspect registered magic equipment without inventing native conditional or set bonuses", Capability.EQUIPMENT)
      ,entry("elemental_synergies", "Elemental Synergies", "Inspect native hybrid-school equipment; preserve variant-specific effects and crafting", Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("bielgg_spells", "BielGG Spells", "Index registered spells and Curios equipment", Capability.SPELL_CONTENT, Capability.EQUIPMENT)
      ,entry("cataclysm_spellbooks", "Cataclysm Spellbooks", "Index spells and relics while preserving boss loot", Capability.SPELL_CONTENT, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS)
      ,entry("cursespells", "Curse Spells", "Preserve curse progression, consequences, and source ownership", Capability.SPELL_CONTENT, Capability.CASTING, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.WORLD, Capability.BALANCE)
      ,entry("darkermagic", "Darker Magic", "Index spells and preserve Deeper Dark source ownership", Capability.SPELL_CONTENT, Capability.EQUIPMENT, Capability.WORLD)
      ,entry("draconic_spells", "Draconic Spells", "Index registered spell content and sources", Capability.SPELL_CONTENT, Capability.WORLD)
      ,entry("echo_spellbooks", "Echo Spellbooks", "Index spells and books while preserving provider rules", Capability.SPELL_CONTENT, Capability.EQUIPMENT, Capability.WORLD)
      ,entry("esoteric_spell", "Esoteric Spell", "Index spells, trials, equipment, and defensive rules", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS, Capability.BALANCE)
      ,entry("ias_spellbooks", "Illage and Spillage Spellbooks", "Index spells and preserve encounter loot ownership", Capability.SPELL_CONTENT, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS)
      ,entry("icy_iron_spell", "Icy Iron Spell", "Index icy spells, books, and equipment provenance", Capability.SPELL_CONTENT, Capability.EQUIPMENT, Capability.WORLD)
      ,entry("ioticspellbooks", "Iotic Spellbooks", "Preserve dual Hex/Iron resource and casting ownership", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("ironsbotany", "Iron's Botany", "Preserve Botania mana payment and botanical research sources", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("iss_magicfromtheeast", "Magic From The East", "Index schools, spells, books, and equipment", Capability.SPELL_CONTENT, Capability.EQUIPMENT, Capability.WORLD)
      ,entry("legendary_spellbooks", "Legendary Spellbooks", "Index books and spells while preserving acquisition", Capability.SPELL_CONTENT, Capability.EQUIPMENT, Capability.WORLD)
      ,entry("pactmagic", "Pact Magic", "Preserve pact progression, Curios, and spell ownership", Capability.SPELL_CONTENT, Capability.CASTING, Capability.PROGRESSION, Capability.EQUIPMENT)
      ,entry("paladin_spells", "Paladin Spells", "Index holy spells and retain provider requirements", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT)
      ,entry("possession_addon", "Possession Addon", "Index spells and preserve possession actor ownership", Capability.SPELL_CONTENT, Capability.CASTING, Capability.ACTORS)
      ,entry("sarps_spells", "Sarp's Spells", "Index work-in-progress spell content defensively", Capability.SPELL_CONTENT)
      ,entry("somakespells", "Soma's Spells", "Index spells and preserve altar acquisition", Capability.SPELL_CONTENT, Capability.RECIPES, Capability.WORLD)
      ,entry("spell_combo_system", "Spell Combo System", "Observe combo state without duplicating its effects", Capability.CASTING, Capability.REACTIONS, Capability.BALANCE)
      ,entry("spirit_mediumship_spell", "Spirit Mediumship Spell", "Index spirit spells and preserve actor ownership", Capability.SPELL_CONTENT, Capability.CASTING, Capability.ACTORS, Capability.WORLD)
      ,entry("tempest_almanac", "Tempest Almanac", "Preserve weather research and seasonal progression", Capability.SPELL_CONTENT, Capability.PROGRESSION, Capability.WORLD, Capability.BALANCE)
      ,entry("twilight_spellbooks", "Twilight Spellbooks", "Index spells and preserve Twilight loot provenance", Capability.SPELL_CONTENT, Capability.EQUIPMENT, Capability.WORLD)
      ,entry("universal_spell", "Universal Spell", "Index spells and preserve provider casting rules", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT)
      ,entry("vampire_spells_addon", "Vampire Spells", "Preserve Vampirism level gates and blood progression", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.PROGRESSION, Capability.EQUIPMENT)
      ,entry("war3spells", "Warcraft Spells", "Index Spell Engine content and retain actionbar casting", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT)
      ,entry("wind_spellbooks", "Wind Spellbooks", "Index wind spells, books, equipment, and sources", Capability.SPELL_CONTENT, Capability.EQUIPMENT, Capability.WORLD)
      ,entry("wizard_samurai", "Wizard Samurai", "Index magic equipment and preserve Samurai combat behavior", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT)
      ,entry("irons_epic_spell_slingers", "Iron's Epic Spell Slingers", "Preserve Epic Fight animation and casting ownership", Capability.CASTING, Capability.EQUIPMENT)
      ,entry("irons_spellbooks_epicfight_casting", "Iron/Epic Fight Casting", "Preserve external animation and casting bridge", Capability.CASTING)
      ,entry("irons_spellbooks_epicfight_armor_compat", "Iron/Epic Fight Armor", "Preserve armor animation and attributes", Capability.EQUIPMENT)
      ,entry("irons_epicfight_summon_fix", "Summon Arsenal Fix", "Preserve summoned equipment and actor ownership", Capability.EQUIPMENT, Capability.ACTORS)
      ,entry("epicspellsnwizards_epicfight_ironsspells_compat", "Epic Fight Spell Bridge", "Preserve combat animation and casting ownership", Capability.CASTING, Capability.EQUIPMENT)
      ,entry("warspire_punchy_irons_compat", "Warspire Casting Fix", "Observe the external combat casting correction", Capability.CASTING)
      ,entry("irons_restrictions", "Iron's Restrictions", "Honor configured spell and equipment restrictions", Capability.CASTING, Capability.EQUIPMENT, Capability.BALANCE)
      ,entry("no_concentration", "No Concentration", "Observe concentration-rule changes", Capability.CASTING, Capability.BALANCE)
      ,entry("portable_inscription_table", "Portable Inscription Table", "Preserve portable service and recipe ownership", Capability.RECIPES, Capability.EQUIPMENT)
      ,entry("irons_easy_scroll", "Iron's Easy Scroll", "Preserve scroll acquisition rules", Capability.RECIPES)
      ,entry("irons_recipe_additions", "Iron's Recipe Additions", "Expose added recipes without replacing them", Capability.RECIPES)
      ,entry("roughlyenoughitems", "Roughly Enough Items", "Use live recipe visibility without taking ownership", Capability.RECIPES)
      ,entry("alexs_caves_spellbooks", "Alex's Caves Spellbooks", "Index cave spells, armor, summons, and loot sources", Capability.SPELL_CONTENT, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS)
      ,entry("arcane_mastery", "Arcane Mastery", "Preserve Wizardry mastery progression", Capability.PROGRESSION, Capability.BALANCE)
      ,entry("arcaneascension", "Arcane Ascension", "Index Iron spell progression and source provenance", Capability.SPELL_CONTENT, Capability.PROGRESSION, Capability.EQUIPMENT)
      ,entry("arcaneessenceblock", "Arcane Essence Plus", "Expose materials and recipes without replacing them", Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("ars_additions", "Ars Additions", "Catalog glyph equipment and retain Ars source authority", Capability.SPELL_CONTENT, Capability.MANA, Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("ars_artifice", "Ars Artifice", "Catalog equipment and preserve Ars crafting state", Capability.MANA, Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("ars_controle", "Ars Controle", "Observe Ars automation and recipe ownership", Capability.MANA, Capability.RECIPES)
      ,entry("ars_elemental", "Ars Elemental", "Catalog elemental glyphs and equipment without copying progression", Capability.SPELL_CONTENT, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("ars_extensions", "Ars Extensions", "Observe extended glyph and progression ownership", Capability.SPELL_CONTENT, Capability.PROGRESSION, Capability.EQUIPMENT)
      ,entry("ars_wa", "Ars Wares", "Catalog Ars equipment and recipes", Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("arscurios", "Ars Curios", "Catalog Curios while Ars retains capability state", Capability.EQUIPMENT)
      ,entry("authentic_wizardry", "Authentic Wizardry", "Observe Wizardry content and progression", Capability.SPELL_CONTENT, Capability.PROGRESSION, Capability.EQUIPMENT)
      ,entry("bigeater_magic", "Magic Food", "Catalog consumables while preserving their spell effects", Capability.EQUIPMENT, Capability.BALANCE)
      ,entry("blood_works", "Blood Works", "Catalog blood-themed items and recipes", Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("bloodmagicgreaterorbs", "Greater Blood Orbs", "Preserve Blood Magic orb tiers and LP authority", Capability.MANA, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("bloodsmeltery", "Blood Smeltery", "Preserve Tinkers/Blood Magic recipe ownership", Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("dagger_of_bloodletting", "Dagger of Bloodletting", "Catalog equipment and preserve Blood Magic effects", Capability.EQUIPMENT, Capability.BALANCE)
      ,entry("ebwmagicprotection", "Wizardry Magic Protection", "Preserve external defense calculations", Capability.EQUIPMENT, Capability.BALANCE)
      ,entry("elemental_wizards_rpg", "Elemental Wizards RPG", "Index Spell Engine spells, classes, and equipment", Capability.SPELL_CONTENT, Capability.CASTING, Capability.PROGRESSION, Capability.EQUIPMENT)
      ,entry("endersourcejars", "Ender Source Jars", "Preserve Ars source storage and recipes", Capability.MANA, Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("even_more_magic", "Even More Magic", "Catalog its independent magic equipment and sources", Capability.EQUIPMENT, Capability.WORLD)
      ,entry("lne_wizards", "LNE Wizards", "Index Spell Engine spells and equipment", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT)
      ,entry("more_magic", "More Magic", "Catalog independent magic equipment and recipes", Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("more_rpg_classes", "More RPG Classes", "Index Spell Engine spells, classes, and equipment", Capability.SPELL_CONTENT, Capability.CASTING, Capability.PROGRESSION, Capability.EQUIPMENT)
      ,entry("osmiumsmagic", "Osmium's Magic", "Catalog independent equipment and experimentation sources", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD)
      ,entry("spell_power", "Spell Power", "Treat attributes as an external calculation authority", Capability.EQUIPMENT, Capability.BALANCE)
      ,entry("irons_spellbooks_light_pollution", "Spell Light Pollution", "Preserve client lighting ownership", Capability.BALANCE)
      ,entry("irons_spells_js", "Iron's Spells JS", "Index scripted registry content dynamically", Capability.SPELL_CONTENT, Capability.RECIPES)
      ,entry("mobconversion", "Priest Defensive Autonomy", "Preserve converted villager actor ownership", Capability.ACTORS, Capability.WORLD)
      ,entry("shoulder_surfing_irons_spells_integration", "Shoulder Surfing/Iron", "Preserve camera and casting presentation ownership", Capability.CASTING)
      ,entry("iron_att", "Iron's Spellbook Mob Attributes", "Preserve Attributizer-owned mob scaling", Capability.ACTORS, Capability.BALANCE)
      ,entry("irons_easyscroll_forge", "Iron's EasyScroll", "Expose its Scroll Forge recipe without replacing it", Capability.RECIPES)
      ,entry("irons_spells_delight", "Iron's Spells Delight", "Preserve arcane food, cooking and temporary effect ownership", Capability.EQUIPMENT, Capability.RECIPES, Capability.BALANCE)
      ,entry("ambidexterity", "Ambidexterity", "Preserve offhand staff behavior without duplicate bonuses", Capability.CASTING, Capability.EQUIPMENT)
      ,entry("traveloptics", "T.O Magic 'n Extras", "Preserve schools, bosses, summons and cross-mod encounters", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS, Capability.BALANCE)
      ,entry("magicguns", "Magic Guns", "Preserve attack-triggered offhand casting ownership", Capability.CASTING, Capability.BALANCE)
      ,entry("acolyte", "Acolyte", "Preserve faction actors, merchants, encounters and equipment ownership", Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS)
      ,entry("alignment", "Alignments", "Preserve Origins-selected school affinity, power and weakness ownership", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.BALANCE)
      ,entry("alshanex_familiars", "Alshanex Familiars", "Preserve familiar ownership, storage, support effects and advancement progression", Capability.SPELL_CONTENT, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS)
      ,entry("as_you_wish", "As You Wish", "Preserve genie wishes, lamps, actors and reward provenance", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS)
      ,entry("beyond_legendary", "Beyond Legendary", "Preserve extended spell rarities, blacklists and ink progression", Capability.CASTING, Capability.PROGRESSION, Capability.RECIPES, Capability.BALANCE)
      ,entry("constructs_casting", "Construct's Casting", "Preserve Tinkers spellbook tools, materials, modifiers and casting", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.RECIPES, Capability.BALANCE)
      ,entry("covenant_of_the_seven", "Covenant of the Seven / Sanctified Legacy", "Preserve version-specific covenant, sacrament, blasphemy and actor consequences", Capability.SPELL_CONTENT, Capability.CASTING, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.BALANCE)
      ,entry("darkdoppelganger", "Dark Doppelganger", "Preserve altar, portal, summon and doppelganger encounter ownership", Capability.SPELL_CONTENT, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS)
      ,entry("demonology", "Demonology & Me", "Preserve ritual, sacrifice, codex and demon actor ownership", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS)
      ,entry("elder_tales", "Elder Tales", "Preserve registered spells, manifestations, equipment and effects", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.ACTORS, Capability.BALANCE)
      ,entry("frierenvoid", "Frieren - Singularity", "Preserve singularity, defense and Zoltraak spell execution", Capability.SPELL_CONTENT, Capability.CASTING, Capability.ACTORS, Capability.BALANCE)
      ,entry("geoalignment", "Geomancy X Alignment", "Preserve Origins-based Geo affinity and cross-school weaknesses", Capability.PROGRESSION, Capability.BALANCE)
      ,entry("actionbar", "Actionbar", "Preserve key, mouse and overlay input ownership", Capability.CASTING)
      ,entry("arcane_model_bridge", "Arcane Model Bridge", "Preserve casting pose and EMF model ownership", Capability.CASTING, Capability.BALANCE)
      ,entry("berezka_api_for_irons_spellbooks", "Berezka API for Iron's Spells", "Preserve its structure and extension boundary", Capability.WORLD)
      ,entry("dac_efm_iss", "Epic Dungeons 'n Combat", "Preserve dungeon casters, equipment and Epic Fight animation ownership", Capability.CASTING, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS)
      ,entry("dacxirons", "Dungeons and Combat x Iron's Spells", "Preserve spells, armor, books, staffs and encounter provenance", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.WORLD, Capability.ACTORS)
      ,entry("ebw_iron", "Iron's Spells x Wizardry Redux", "Preserve proxy casting and infusion ownership across both engines", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.RECIPES)
      ,entry("efis_firstperson", "EFIS First-Person Casting", "Preserve first-person spell animation ownership", Capability.CASTING)
      ,entry("efiscompat", "Epic Fight/Iron Animation Compat", "Preserve Epic Fight spell animation ownership", Capability.CASTING)
      ,entry("efs_iss", "Epic Fight Skill/Iron Spells", "Preserve skill casting, mana shield and passive resource rules", Capability.CASTING, Capability.MANA, Capability.PROGRESSION, Capability.BALANCE)
      ,entry("emf_compat_iron_spells", "EMF Compat: Iron's Spells", "Preserve EMF player casting poses and animation pausing", Capability.CASTING)
      ,entry("goldcrownissb", "Gold Crown Iron Recipe", "Preserve its recipe and advancement provenance", Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("grandsigil", "Apex Arcana", "Preserve its spell effects, entities and high-impact casting", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.ACTORS, Capability.BALANCE)
      ,entry("grimal", "Grimal", "Preserve spell scrolls, barriers, contracts and guide progression", Capability.SPELL_CONTENT, Capability.CASTING, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.BALANCE)
      ,entry("grounded_ebwiz", "Grounded Wizardry", "Preserve grounded knowledge conversion and Wizardry progression", Capability.PROGRESSION, Capability.RECIPES)
      ,entry("gtbcs_geomancy_plus", "GTBC's Geomancy Plus", "Preserve Geo spells, manifestations, tower acquisition, loot and equipment", Capability.SPELL_CONTENT, Capability.CASTING, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS, Capability.BALANCE)
      ,entry("gtbcs_spell_lib", "GTBC's SpellLib", "Preserve shared casting utilities, advanced trades and treasure provenance", Capability.CASTING, Capability.REACTIONS, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS, Capability.BALANCE)
      ,entry("irons_chronomancy", "Iron's Chronomancy", "Preserve time spells, Chronomancer equipment and temporal effects", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.ACTORS, Capability.BALANCE)
      ,entry("irons_spells_mob_type_fix_1790741835", "Iron's Mob Type Fix", "Preserve mob types, raid goals and caster behavior corrections", Capability.ACTORS, Capability.BALANCE)
      ,entry("iss_csw", "Interlace SpellWeaves", "Preserve spell forging, casters, servants and equipment", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.RECIPES, Capability.ACTORS)
      ,entry("iss_elden_ring", "Iron's Spells: Elden Ring", "Preserve sorcery spells, mana, codices, acquisition and manifestations", Capability.SPELL_CONTENT, Capability.CASTING, Capability.MANA, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.ACTORS, Capability.BALANCE)
      ,entry("iss_ink_upgrade_recipes", "Ink Upgrade Recipes", "Preserve ink-upgrade recipe ownership", Capability.RECIPES)
      ,entry("iss_ponder", "Iron's Spell Scroll Ponder", "Preserve client tutorial scenes without gameplay authority", Capability.RECIPES)
      ,entry("issrzrlink", "Iron's Spells/Radiation Zone Link", "Preserve configured mana proxy and attribute ownership", Capability.MANA, Capability.EQUIPMENT, Capability.BALANCE)
      ,entry("magic_schools", "Iron's Spells Magic Schools", "Preserve Puffish school skill definitions and progression", Capability.PROGRESSION, Capability.BALANCE)
      ,entry("minecoloniesmages", "MineColonies Mages", "Preserve colony mage jobs, spell gates, loadouts and citizen AI", Capability.CASTING, Capability.PROGRESSION, Capability.EQUIPMENT, Capability.ACTORS, Capability.WORLD, Capability.BALANCE)
      ,entry("pmmo_skill_books", "PMMO Skill Books", "Preserve skill-grant validation, ranks and player progression", Capability.PROGRESSION, Capability.EQUIPMENT, Capability.BALANCE)
      ,entry("scrollshelf", "Scroll Shelf", "Preserve scroll storage, extraction and inventory synchronization", Capability.EQUIPMENT, Capability.RECIPES)
      ,entry("simplyenemy", "Simply Enemy", "Preserve spell-capable enemy AI, ownership and combat behavior", Capability.CASTING, Capability.ACTORS, Capability.WORLD, Capability.BALANCE)
      ,entry("stones_irons_bridge", "Stones/Iron Bridge", "Preserve reagent gates, casting actions, configuration and trades", Capability.CASTING, Capability.PROGRESSION, Capability.RECIPES, Capability.BALANCE)
      ,entry("terra_curio", "Terra Curio", "Preserve Curio effects, combinations, recipes and Terraria progression", Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.BALANCE)
      ,entry("wizard_terra_cuiros", "Wizard Terra Curios", "Preserve cross-magic Curio combat hooks, drops and buff behavior", Capability.CASTING, Capability.EQUIPMENT, Capability.RECIPES, Capability.WORLD, Capability.BALANCE)
      ,entry("wynncasting", "Wynn Casting", "Preserve click-combo input, quick casting and overlay ownership", Capability.CASTING)
      ,entry("eclipse_arcana", "Eclipse Arcana", "Preserve native school effects, spell rules, enemies and equipment", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.RECIPES, Capability.ACTORS, Capability.WORLD)
      ,entry("eldritch_arcana", "Eldritch Arcana", "Preserve possession, mind effects and actor ownership", Capability.SPELL_CONTENT, Capability.CASTING, Capability.ACTORS, Capability.BALANCE)
      ,entry("bks_weapon_arts", "BK Weapon Arts", "Weapon-bound arts, copied scrolls and Epic Fight input remain native", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.RECIPES, Capability.PROGRESSION)
      ,entry("cataclysm_magic_compat", "Cataclysm / Travel Optics Compat Fix", "Load-time compatibility patches retain ownership; do not reapply transforms", Capability.BALANCE)
      ,entry("myspellsaddon", "My Spells Addon", "Preserve class cores, hybrid scroll data, benches and spell-maker gates", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.PROGRESSION, Capability.RECIPES)
      ,entry("coreaccessories", "Core Accessories", "Preserve native Curio effects and triggered casting", Capability.EQUIPMENT, Capability.CASTING, Capability.BALANCE)
      ,entry("cursed_school", "Cursed School", "Preserve corruption, native spell talent gates and actors", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.PROGRESSION, Capability.ACTORS)
      ,entry("dnmmod", "Dungeons and Minecraft", "Preserve spell effects, classes, bosses and native world progression", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.PROGRESSION, Capability.ACTORS, Capability.WORLD)
      ,entry("testmod", "Elemental Masks", "Use exact mod ID; preserve native mask attributes and equipment effects", Capability.EQUIPMENT, Capability.BALANCE)
      ,entry("familiarslib", "FamiliarsLib", "Library-owned familiar casting and AI remain native; no fabricated spell content", Capability.CASTING, Capability.ACTORS)
      ,entry("hyper_n_hieis_shenanigans", "Hyper N Hiei Shenanigans", "Preserve native rituals, bosses, casting speed and book data", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.PROGRESSION, Capability.ACTORS)
      ,entry("recolor_tablet", "Recolor Tablet", "Preserve school hue settings and client render hooks", Capability.BALANCE)
      ,entry("wre", "Ward Ring Extension", "Preserve native Curio immunities and ring effects", Capability.EQUIPMENT, Capability.BALANCE)
      ,entry("wyse", "What Is Your Specialized Element", "Preserve life class, affinity, summon attributes and player effects", Capability.CASTING, Capability.PROGRESSION, Capability.ACTORS, Capability.BALANCE)
      ,entry("doom_arsenal", "Doom Arsenal", "Preserve infernal spells, Hellforged equipment, upgrades and native effects", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.ACTORS, Capability.BALANCE)
      ,entry("frozen_dominion_spells", "Frozen Dominion Spells", "Preserve ice spells, native summon ownership and conditional citadel loot", Capability.SPELL_CONTENT, Capability.CASTING, Capability.ACTORS, Capability.RECIPES, Capability.WORLD)
      ,entry("refined_mod", "Refined Mod", "Preserve native spell rules, item metadata and Alex Caves integration", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.WORLD)
      ,entry("shadow_arsenal", "Shadow Arsenal", "Preserve darkness spell targeting, Shadow Mage, tower and native armor", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.ACTORS, Capability.WORLD)
      ,entry("tensho", "Tensho Eclipse Legacy", "Preserve native rewind, Scroll Forge, Sovereign Grimoire and Kurogane progression", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.PROGRESSION, Capability.RECIPES, Capability.ACTORS, Capability.WORLD)
      ,entry("voidmanifest", "Void Manifestations", "Preserve native dragon ownership, feeding, growth, eggs, armor and cooldowns", Capability.SPELL_CONTENT, Capability.CASTING, Capability.EQUIPMENT, Capability.PROGRESSION, Capability.ACTORS, Capability.WORLD)
      ,entry("wangs_spells", "Mysterious Spells", "Preserve native spells, cooldowns, effects and library rules", Capability.SPELL_CONTENT, Capability.CASTING, Capability.BALANCE)
      ,entry("ws_effect_lib", "WS Effect Library", "Effect and rendering library remains native; no fabricated spell unlocks", Capability.CASTING, Capability.BALANCE)
      ,entry("mine_and_spells", "Mine and Spells Bridge", "Preserve Mine and Slash mana proxy and resource ownership", Capability.CASTING, Capability.MANA, Capability.PROGRESSION, Capability.BALANCE)
   );

   public static List<Integration> installed() {
      List<Integration> result = new ArrayList<>();
      for (Integration entry : ENTRIES) if (ModList.get().isLoaded(entry.modId())) result.add(entry);
      // Native registry ownership is stronger evidence than a filename list. Unknown
      // addons remain visible without inventing adapters for their private systems.
      try {
         var namespaces = io.redspace.ironsspellbooks.api.registry.SpellRegistry.REGISTRY.get().getKeys().stream()
            .map(net.minecraft.resources.ResourceLocation::getNamespace).collect(java.util.stream.Collectors.toSet());
         var names = new java.util.HashMap<String,String>();
         ModList.get().getMods().forEach(mod -> names.put(mod.getModId(), mod.getDisplayName()));
         return withNativeProviders(result, namespaces, names);
      } catch (RuntimeException | LinkageError registryNotReady) {
         return List.copyOf(result); // Retry on the next query after registry startup.
      }
   }

   /** Registry-only discovery must not advertise a private-system adapter. */
   public static List<Integration> withNativeProviders(List<Integration> explicit, Set<String> namespaces, java.util.Map<String,String> names) {
      var result = new ArrayList<>(explicit);
      var present = explicit.stream().map(Integration::modId).collect(java.util.stream.Collectors.toSet());
      namespaces.stream().sorted().filter(id -> !present.contains(id)).forEach(id -> result.add(entry(id,
         names.getOrDefault(id,id), "Registered native Iron spells detected; private progression, actor effects and recipes remain provider-owned; integration-specific acceptance is pending",
         Capability.SPELL_CONTENT, Capability.CASTING)));
      return List.copyOf(result);
   }

   public static List<Integration> installed(Capability capability) {
      return installed().stream().filter(entry -> entry.has(capability)).toList();
   }

   public static boolean hasInstalled(Capability capability, String exceptModId) {
      return installed(capability).stream().anyMatch(entry -> !entry.modId().equals(exceptModId));
   }

   private static final Set<String> AUDITED_POLICIES = Set.of("bks_weapon_arts", "cataclysm_magic_compat", "myspellsaddon", "coreaccessories", "dnmmod", "testmod", "familiarslib", "recolor_tablet", "wre", "wyse", "ws_effect_lib", "mine_and_spells");

   public static SupportLevel supportLevel(String modId) {
      if (AUDITED_POLICIES.contains(modId)) return SupportLevel.GUARDED_POLICY;
      if (FULL_ADAPTERS.contains(modId)) return SupportLevel.FULL_ADAPTER;
      if (SYSTEM_ADAPTERS.contains(modId)) return SupportLevel.SYSTEM_ADAPTER;
      return ENTRIES.stream().filter(entry -> entry.modId().equals(modId)).findFirst()
         .map(entry -> entry.has(Capability.SPELL_CONTENT) ? SupportLevel.VERIFIED_CONTENT : SupportLevel.GUARDED_POLICY)
         .orElse(SupportLevel.GUARDED_POLICY);
   }

   private static Integration entry(String id, String name, String policy, Capability... capabilities) {
      return new Integration(id, name, EnumSet.copyOf(List.of(capabilities)), policy);
   }
}
