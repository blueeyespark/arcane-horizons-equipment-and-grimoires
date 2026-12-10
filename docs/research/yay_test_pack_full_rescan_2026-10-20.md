# Yay Test Pack full compatibility rescan — 2026-10-20

Scanned **154 jars** containing **171 declared mod IDs**. Every jar opened successfully; classification is based on declared metadata plus packaged recipes, loot tables, trade/profession signals, magic content, and equipment surfaces.

## Coverage summary

- Dedicated adapter: 3
- Explicit catalog policy: 1
- Explicit ownership profile: 35
- Generic registry-safe: 132

`Generic registry-safe` means the mod has no Arcane Horizons-owned bridge state: its registered items retain full NBT/provenance, recipes and loot remain foreign-owned, actors are not mutated, and market purchases are revalidated server-side. It does not mean Arcane Horizons reimplements that mod.

## Live stress-session findings

- Arcane Horizons 5.6.40 loaded and remained running after creative inventory access; no new crash report or synthetic-slot exception was produced.
- Current foreign-pack defects include malformed recipes/advancements, missing Curios slot registrations, and JEI plugins that are incompatible with the installed REI compatibility adapter. These are not Arcane Horizons crashes.
- 5.6.41 adds explicit ownership boundaries for eleven additional Yay gameplay providers discovered in this rescan.

## Per-mod matrix

| Mod ID | Name | Status | Recipes | Loot | Trade signals | Magic signals | Equipment signals | Jar |
|---|---|---:|---:|---:|---:|---:|---:|---|
| adchimneys | Advanced Chimneys | Generic registry-safe | 24 | 12 | 0 | 0 | 0 | AdChimneys-1.20.1-10.1.33.0-build.2358.jar |
| aether | The Aether | Explicit ownership profile | 681 | 191 | 0 | 15 | 505 | aether-1.20.1-1.5.2-neoforge.jar |
| aether_villages | Aether Villages | Explicit ownership profile | 0 | 3 | 1 | 0 | 0 | AetherVillages-1.20.1-1.0.7-forge.jar |
| alexs__aves_and__reate_recipes | Alex's Caves and Create Recipes (bundled in Monolith) | Generic registry-safe | 127 | 38 | 20 | 22 | 95 | Monolith-1.20.1-1.1.0-r23.jar |
| alexscaves | Alex's Caves | Explicit ownership profile | 467 | 407 | 2 | 72 | 69 | alexscaves-2.0.2.jar |
| alexsmobs | Alex's Mobs | Generic registry-safe | 84 | 139 | 8 | 13 | 27 | alexsmobs-1.22.9.jar |
| almostunified | AlmostUnified | Explicit ownership profile | 0 | 0 | 0 | 2 | 1 | almostunified-forge-1.20.1-0.11.0.jar |
| amendments | Amendments | Generic registry-safe | 2 | 2 | 0 | 2 | 1 | amendments-1.20-2.2.6.jar |
| anvilrestoration | Anvil Restoration | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | anvilrestoration-1.20.1-2.4.jar |
| appleskin | AppleSkin | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | appleskin-forge-mc1.20.1-2.5.1.jar |
| arcaneessenceblock | ArcaneEssenceBlock | Explicit ownership profile | 7 | 3 | 0 | 0 | 0 | Arcane_EssencePlus.jar |
| arcanehorizons_repairstation | Arcane Horizons: Mechanical Repair Station | Explicit ownership profile | 1 | 1 | 0 | 1 | 0 | Arcane-Horizons-Mechanical-Repair-Station-1.0.0-forge-1.20.1.jar |
| architectury | Architectury | Generic registry-safe | 0 | 0 | 5 | 25 | 0 | architectury-9.2.14-forge.jar |
| ardas_trim_compatibility | Arda's Trim Compatibility (bundled in Monolith) | Generic registry-safe | 127 | 38 | 20 | 22 | 95 | Monolith-1.20.1-1.1.0-r23.jar |
| ardas_uncrafting_table | Arda's Uncrafting Table | Explicit ownership profile | 1 | 1 | 0 | 0 | 0 | Arda's Uncrafting Table 1.1 [FORGE] [1.20.1].jar |
| artificers_almanac | Artificer's Almanac | Dedicated adapter | 67 | 26 | 1 | 6393 | 46 | artificers_almanac-1.20.1-1.0.1.jar |
| ashenwheat | Ashenwheat | Generic registry-safe | 73 | 32 | 1 | 0 | 0 | Ashenwheat-1.20.1-7.0.0.4.jar |
| bioadd | Bio add (bundled in Monolith) | Generic registry-safe | 127 | 38 | 20 | 22 | 95 | Monolith-1.20.1-1.1.0-r23.jar |
| biomancy | Biomancy | Explicit ownership profile | 1543 | 390 | 12 | 6 | 170 | biomancy-neoforge-1.20.1-2.9.8.1-alpha.0.jar |
| biomesoplenty | Biomes O' Plenty | Generic registry-safe | 616 | 401 | 2 | 162 | 1 | BiomesOPlenty-forge-1.20.1-19.0.0.96.jar |
| biomeswevegone | Oh The Biomes We've Gone | Generic registry-safe | 1550 | 940 | 39 | 3 | 11 | Oh-The-Biomes-Weve-Gone-Forge-1.7.4.jar |
| blue_skies | Blue Skies | Explicit ownership profile | 1390 | 641 | 149 | 37 | 156 | blue_skies-1.20.1-1.3.31.jar |
| botania | Botania | Explicit ownership profile | 2100 | 827 | 30 | 768 | 339 | Botania-1.20.1-451-FORGE.jar |
| botanicadds | Botanic Additions | Explicit ownership profile | 0 | 1 | 1 | 31 | 6 | BotanicAdditions-1.20.1-20.1.3.jar |
| bountiful | Bountiful | Explicit ownership profile | 2 | 1 | 0 | 0 | 3 | Bountiful-6.0.4+1.20.1-forge.jar |
| bountycraft | BountyCraft | Explicit ownership profile | 0 | 0 | 1 | 1 | 0 | bountycraft-1.1.5.jar |
| brewincompatdelight | Cocktails Delight | Generic registry-safe | 107 | 7 | 0 | 0 | 0 | cocktails-Delight-1.20.1-1.3.1.jar |
| bugs_aplenty | Bugs Aplenty | Generic registry-safe | 1 | 1 | 1 | 0 | 0 | BugsAplentyV2.jar |
| butchery | Butchery | Generic registry-safe | 482 | 981 | 172 | 7 | 113 | butchery-4.7.1-forge-1.20.1.jar |
| butchery_alexs_mobs | Butchery: Alexs Mobs | Generic registry-safe | 15 | 38 | 0 | 0 | 0 | butchery_alexs_mobs-1.0.1-BETA-forge-1.20.1.jar |
| caelus | Caelus API | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | caelus-forge-3.2.0+1.20.1.jar |
| canonnukes | Create: Nuclear Shell (bundled in Monolith) | Generic registry-safe | 127 | 38 | 20 | 22 | 95 | Monolith-1.20.1-1.1.0-r23.jar |
| cbc_at | CBC Advanced Technology | Generic registry-safe | 45 | 251 | 0 | 0 | 22 | cbc_at_Forge_1.20.1_0.1.3b.jar |
| cbc_cw | CBC: Chemical Warfare | Generic registry-safe | 165 | 2 | 0 | 0 | 3 | CBC Chemical Warfare v0.50.jar |
| cgs | Create: Gunsmithing | Generic registry-safe | 145 | 7 | 0 | 0 | 64 | create-gunsmithing-1.20.1-1.4.2.jar |
| cheesus | Cheesus | Generic registry-safe | 71 | 9 | 0 | 0 | 0 | cheesus-1.2.2-1.20.1 14.48.00.jar |
| chloride | Chloride | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | chloride-FORGE-mc1.20.1-v1.7.5.jar |
| chunky | Chunky | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | Chunky-1.3.146.jar |
| citadel | Citadel | Generic registry-safe | 0 | 1 | 0 | 6 | 2 | citadel-2.6.3-1.20.1.jar |
| clockwork | Clockwork | Generic registry-safe | 9 | 0 | 0 | 0 | 12 | clockwork-forge-1.20.1-1.1.4.jar |
| cloth_config | Cloth Config v10 API | Generic registry-safe | 0 | 0 | 0 | 3 | 0 | cloth-config-11.1.136-forge.jar |
| collective | Collective | Generic registry-safe | 0 | 0 | 0 | 2 | 0 | collective-1.20.1-8.39.jar |
| corgilib | CorgiLib | Generic registry-safe | 0 | 0 | 1 | 2 | 0 | Corgilib-Forge-1.20.1-4.0.3.4.jar |
| create | Create | Generic registry-safe | 2782 | 640 | 2 | 36 | 333 | create-1.20.1-6.0.8.jar |
| create_biotech | Create: Biotech | Generic registry-safe | 92 | 53 | 4 | 15 | 15 | create_biotech-1.20.1-1.3.0.jar |
| create_ca | Create: Components and Additions | Generic registry-safe | 13 | 6 | 0 | 0 | 0 | create_ca-2.2 - 1.20.1.jar |
| create_connected | Create: Connected | Generic registry-safe | 166 | 65 | 0 | 3 | 6 | create_connected-1.1.13-mc1.20.1-all.jar |
| create_factory_logistics | Create Factory Logistics | Generic registry-safe | 10 | 3 | 0 | 0 | 4 | create_factory_logistics-1.20.1-1.4.7.jar |
| create_fuel_motor | Create: Fuel Motor | Generic registry-safe | 13 | 1 | 0 | 0 | 0 | create_fuel_motor-1.2.2.jar |
| create_high_pressure | Create: High Pressure (Monolith lightweight) | Generic registry-safe | 127 | 38 | 20 | 22 | 95 | Monolith-1.20.1-1.1.0-r23.jar |
| create_more_additions | Create: Crafts & (More) Additions | Generic registry-safe | 61 | 23 | 0 | 0 | 30 | create_more_additions-2.0.0-forge-1.20.1.jar |
| create_pneuequip | Create: pneumatic equipment | Generic registry-safe | 13 | 2 | 0 | 0 | 11 | create_pneuequip-0.2-forge-1.20.1.jar |
| create_winery | Create: Winery | Generic registry-safe | 28 | 13 | 0 | 0 | 0 | create_winery-2.0.1-forge-1.20.1.jar |
| createaddoncompatibility | Create: Addon Compatibility | Explicit ownership profile | 4 | 0 | 0 | 0 | 0 | createaddoncompatibility-0.2.4.jar |
| createantispam | Create: AntiSpam | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | Create-AntiSpam-1.20.1-1.0.0.jar |
| createbigcannons | Create Big Cannons | Generic registry-safe | 222 | 163 | 0 | 11 | 324 | createbigcannons-5.11.2+mc.1.20.1-forge.jar |
| createbiomass | Create: Biomass | Generic registry-safe | 6 | 0 | 0 | 0 | 0 | createbiomass-1.0.0-1.20.1-forge.jar |
| createdeco | Create Deco | Generic registry-safe | 3448 | 397 | 0 | 0 | 0 | createdeco-2.0.3-1.20.1-forge.jar |
| createenergycannons | Create Energy Cannons | Generic registry-safe | 7 | 5 | 0 | 0 | 1 | createenergycannons-forge-0.1.jar |
| creategbd | Guardian Beam Defense | Generic registry-safe | 3 | 2 | 0 | 0 | 2 | Create-Guardian-Beam-Defense-1.3.2b-1.20.1.jar |
| createliquidfuel | Create Liquid Fuel | Generic registry-safe | 0 | 0 | 0 | 0 | 1 | createliquidfuel-2.1.1-1.20.1.jar |
| createoplenty | Create O' Plenty (Monolith lightweight) | Generic registry-safe | 127 | 38 | 20 | 22 | 95 | Monolith-1.20.1-1.1.0-r23.jar |
| culinary_convergence | Arcane Horizons: Culinary Convergence | Explicit ownership profile | 409 | 0 | 0 | 2 | 2 | culinary_convergence-1.0.8.jar |
| curios | Curios API | Generic registry-safe | 0 | 0 | 0 | 3 | 224 | curios-forge-5.14.1+1.20.1.jar |
| customportalapi | Custom Portal Api [Forge] (compiled) | Generic registry-safe | 113 | 0 | 0 | 1 | 2 | Spore-Compilation-Containment-1.0.5.jar |
| customvillagertrades | Custom Villager Trades | Explicit ownership profile | 0 | 0 | 31 | 3 | 0 | customvillagertrades-forge-20.25.0.jar |
| deeperdarker | Deeper and Darker | Explicit ownership profile | 618 | 149 | 0 | 11 | 17 | deeperdarker-forge-1.20.1-1.3.3.jar |
| destroy | Destroy | Generic registry-safe | 400 | 104 | 11 | 54 | 42 | destroy-1.20.1-0.1.3-i+0-all.jar |
| displaydelight | Display Delight | Generic registry-safe | 2 | 2 | 8 | 1 | 0 | displaydelight-1.7.0.jar |
| elytraslot | Elytra Slot | Explicit ownership profile | 0 | 0 | 0 | 0 | 10 | elytraslot-forge-6.4.4+1.20.1.jar |
| embeddium | Embeddium | Generic registry-safe | 0 | 0 | 0 | 8 | 12 | embeddium-0.3.31+mc1.20.1.jar |
| emerald_armour_and_tools | Emerald Armour and Tools | Explicit ownership profile | 11 | 0 | 0 | 0 | 7 | Emerald_Armour_and_Tools_1.20.jar |
| etched | Etched | Generic registry-safe | 18 | 3 | 14 | 2 | 3 | etched-3.0.4.jar |
| forgeendertech | ForgeEndertech | Generic registry-safe | 0 | 0 | 0 | 0 | 5 | ForgeEndertech-1.20.1-11.1.11.1-build.2351.jar |
| fragmentum | Fragmentum | Generic registry-safe | 0 | 0 | 0 | 1 | 0 | fragmentum-5.0.0+1.20.1-forge.jar |
| framework | Framework | Generic registry-safe | 0 | 0 | 0 | 9 | 0 | framework-forge-1.20.1-0.8.0.jar |
| fusion | SimpleOres:Fusion | Generic registry-safe | 270 | 43 | 1 | 0 | 18 | Fusion-1.20.1-6.0.0.3.jar |
| gamma_creatures | gamma creatures | Explicit ownership profile | 136 | 7 | 0 | 2 | 32 | Gamma_creatures-1.2.1_forge_1.20.1.jar |
| geckolib | GeckoLib 4 | Generic registry-safe | 0 | 0 | 0 | 4 | 43 | geckolib-forge-1.20.1-4.8.4.jar |
| glitchcore | GlitchCore | Generic registry-safe | 0 | 0 | 3 | 2 | 0 | GlitchCore-forge-1.20.1-0.0.1.1.jar |
| hammerlib | HammerLib | Generic registry-safe | 1 | 0 | 0 | 10 | 26 | HammerLib-1.20.1-20.1.50.jar |
| herbalistmod | Herbalist | Explicit ownership profile | 27 | 18 | 7 | 6 | 0 | herbalistmod-2.5.0-forge-1.20.1.jar |
| idealpackcore | Monolith | Generic registry-safe | 127 | 38 | 20 | 22 | 95 | Monolith-1.20.1-1.1.0-r23.jar |
| illagershostility | Illagers' Hostility (Monolith optimized) | Generic registry-safe | 127 | 38 | 20 | 22 | 95 | Monolith-1.20.1-1.1.0-r23.jar |
| immediatelyfast | ImmediatelyFast | Generic registry-safe | 0 | 0 | 0 | 3 | 2 | ImmediatelyFast-Forge-1.5.5+1.20.4.jar |
| immersive_aircraft | Immersive Aircraft | Generic registry-safe | 27 | 0 | 0 | 4 | 19 | immersive_aircraft-1.4.1+1.20.1-forge.jar |
| ironchest | Iron Chests | Generic registry-safe | 44 | 14 | 0 | 0 | 0 | ironchest-1.20.1-14.4.4.jar |
| ironfurnaces | Iron Furnaces | Generic registry-safe | 59 | 14 | 0 | 0 | 0 | ironfurnaces-1.20.1-4.1.6.jar |
| irons_lib | Iron's Lib | Generic registry-safe | 2 | 3 | 0 | 3 | 61 | irons_lib-1.20.1-2.2.0.jar |
| irons_spellbooks | Iron's Spells 'n Spellbooks | Dedicated adapter | 305 | 122 | 36 | 4497 | 266 | irons_spellbooks-1.20.1-3.16.3.jar |
| jade | Jade | Generic registry-safe | 0 | 0 | 2 | 2 | 16 | Jade-1.20.1-Forge-11.13.3.jar |
| jei | Roughly Enough Items (JEI Stub) | Generic registry-safe | 0 | 0 | 0 | 12 | 0 | REIPluginCompatibilities-forge-12.0.93.jar |
| jinxedlib | JinxedLib | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | JinxedLib-forge-1.20.1-1.0.3.jar |
| kambrik | Kambrik | Generic registry-safe | 0 | 0 | 0 | 0 | 1 | Kambrik-6.1.1+1.20.1-forge.jar |
| knightlib | Knight Lib | Generic registry-safe | 8 | 1 | 0 | 9 | 8 | knightlib-forge-1.20.1-1.5.3.jar |
| leashablevillagers | Leashable Villagers (bundled in Monolith) | Generic registry-safe | 127 | 38 | 20 | 22 | 95 | Monolith-1.20.1-1.1.0-r23.jar |
| manhunter | Manhunter | Generic registry-safe | 2 | 4 | 17 | 0 | 0 | manhunter-1.0.0.jar |
| mcreator_create_mod | Create:Jade Quartz | Generic registry-safe | 30 | 3 | 0 | 0 | 0 | mcreator_create_mod-1.0.0-forge-1.20.1.jar |
| memoryleakfix | Memory Leak Fix | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | memoryleakfix-forge-1.17+-1.1.5.jar |
| mezz_config | MezzConfig | Generic registry-safe | 0 | 0 | 0 | 3 | 0 | mezz_config-1.20.1-forge-0.6.8.jar |
| modernfix | ModernFix | Generic registry-safe | 0 | 0 | 0 | 17 | 4 | modernfix-forge-5.26.2+mc1.20.1.jar |
| molten_metals | Molten Metals | Generic registry-safe | 190 | 32 | 0 | 0 | 0 | molten_metals-1.20.1-0.1.4-forge.jar |
| moonlight | Moonlight Library | Generic registry-safe | 0 | 0 | 17 | 11 | 6 | moonlight-1.20-2.16.34-forge.jar |
| mousetweaks | Mouse Tweaks | Generic registry-safe | 0 | 0 | 0 | 0 | 1 | MouseTweaks-forge-mc1.20.1-2.25.1.jar |
| mr_limbo_dimensiondatapack | LIMBO Dimension Datapack (bundled in Monolith) | Generic registry-safe | 127 | 38 | 20 | 22 | 95 | Monolith-1.20.1-1.1.0-r23.jar |
| mr_msm_betterexplosions | MSM Better Explosions (Monolith optimized) | Generic registry-safe | 127 | 38 | 20 | 22 | 95 | Monolith-1.20.1-1.1.0-r23.jar |
| musket_fire | Musket Fire (bundled in Monolith) | Generic registry-safe | 127 | 38 | 20 | 22 | 95 | Monolith-1.20.1-1.1.0-r23.jar |
| naturescompass | Nature's Compass | Generic registry-safe | 1 | 0 | 0 | 0 | 0 | NaturesCompass-1.20.1-1.11.2-forge.jar |
| newagealexscaves | Create: New Age / Alex's Caves Integration (Monolith fixed) | Generic registry-safe | 127 | 38 | 20 | 22 | 95 | Monolith-1.20.1-1.1.0-r23.jar |
| ntgl | NukaTeam's Gun Lib | Generic registry-safe | 0 | 1 | 1 | 16 | 248 | ntgl-1.20.1-3.0.6.jar |
| nuclearboiler | Nuclear Boiler | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | nuclearboiler-1.0.0.jar |
| numismatics | Create: Numismatics | Explicit ownership profile | 74 | 6 | 0 | 1 | 1 | CreateNumismatics-1.0.15+forge-mc1.20.1.jar |
| oculus | Oculus | Generic registry-safe | 0 | 0 | 0 | 32 | 29 | oculus-mc1.20.1-1.8.0.jar |
| ohthetreesyoullgrow | Oh The Trees You'll Grow | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | Oh-The-Trees-Youll-Grow-forge-1.20.1-1.5.0.jar |
| pack_compatibility_bridge | Pack Compatibility Bridge (bundled in Monolith) | Generic registry-safe | 127 | 38 | 20 | 22 | 95 | Monolith-1.20.1-1.1.0-r23.jar |
| patchouli | Patchouli | Generic registry-safe | 0 | 0 | 0 | 0 | 6 | Patchouli-1.20.1-84.1-FORGE.jar |
| petrolpark | Petrolpark's Library | Generic registry-safe | 1 | 0 | 2 | 10 | 23 | petrolpark-1.20.1-1.4.23-all.jar |
| petrolsparts | Petrol's Parts | Generic registry-safe | 14 | 12 | 0 | 0 | 2 | petrolsparts-1.20.1-1.2.3-all.jar |
| pipeorgans | Create: Sound of Steam | Generic registry-safe | 29 | 38 | 0 | 80 | 0 | pipeorgans-0.8.2+1.20.1.jar |
| playeranimator | Player Animator | Generic registry-safe | 0 | 0 | 0 | 0 | 2 | player-animation-lib-forge-1.0.2-rc1+1.20.jar |
| polymorph | Polymorph | Explicit ownership profile | 0 | 0 | 0 | 2 | 5 | polymorph-forge-0.49.10+1.20.1.jar |
| puzzleslib | Puzzles Lib | Generic registry-safe | 0 | 0 | 0 | 14 | 24 | PuzzlesLib-v8.1.33-1.20.1-Forge.jar |
| railways | Create: Steam 'n' Rails | Generic registry-safe | 4148 | 1435 | 0 | 82 | 41 | Steam_Rails-1.7.1+forge-mc1.20.1.jar |
| recruits | Villager Recruits Mod | Explicit ownership profile | 0 | 0 | 94 | 28 | 16 | recruits-1.20.1-1.15.2.jar |
| rei_plugin_compatibilities | REI Plugin Compatibilities | Generic registry-safe | 0 | 0 | 0 | 12 | 0 | REIPluginCompatibilities-forge-12.0.93.jar |
| roughlyenoughitems | Roughly Enough Items (REI) | Explicit catalog policy | 0 | 0 | 0 | 32 | 9 | RoughlyEnoughItems-12.1.785-forge.jar |
| rubidium | Rubidium (Embeddium) | Generic registry-safe | 0 | 0 | 0 | 8 | 12 | embeddium-0.3.31+mc1.20.1.jar |
| saturn | Saturn | Generic registry-safe | 0 | 0 | 1 | 0 | 1 | saturn-mc1.20.1-0.1.3.jar |
| sawmill | Universal Sawmill | Generic registry-safe | 2 | 4 | 27 | 2 | 1 | sawmill-1.20-1.4.11.jar |
| school_equipment_complements | Arcane Horizons: Equipment & Grimoires | Generic registry-safe | 21 | 3 | 4 | 144 | 423 | arcane_horizons_equipment_and_grimoires-5.6.41.jar |
| sculks_of_arda | Arda's Sculks | Explicit ownership profile | 217 | 252 | 12 | 0 | 45 | Arda's Sculks 1.4.3.5 [FORGE] [1.20.1].jar |
| siege_machine_compat | Recruits Siege Compatibility | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | Recruits Siege Compatibility-2.1.0.jar |
| simplecorelib | SimpleCoreLib | Generic registry-safe | 0 | 4 | 0 | 0 | 2 | SimpleCoreLib-1.20.1-6.0.0.6.jar |
| simpleores | Simple Ores | Generic registry-safe | 227 | 56 | 0 | 0 | 20 | SimpleOres2-1.20.1-6.0.0.3.jar |
| simpleplanes | Simple Planes | Generic registry-safe | 24 | 2 | 0 | 0 | 15 | simpleplanes-1.20.1-5.3.3.jar |
| skarrier_mobs | Skarrier Mobs | Generic registry-safe | 62 | 43 | 1 | 0 | 21 | skarrier_mobs-1.0.6-forge-1.20.1.jar |
| slavic_delight | Slavic Delight | Generic registry-safe | 51 | 11 | 0 | 0 | 0 | SlavicDelight-0.3.0-forge-1.20.1.jar |
| smallships | Small Ships | Generic registry-safe | 77 | 0 | 0 | 0 | 2 | smallships-forge-1.20.1-2.0.0-b1.4.jar |
| sophisticatedbackpacks | Sophisticated Backpacks | Explicit ownership profile | 143 | 15 | 0 | 5 | 21 | sophisticatedbackpacks-1.20.1-3.24.27.1580.jar |
| sophisticatedcore | Sophisticated Core | Generic registry-safe | 1 | 0 | 0 | 6 | 10 | sophisticatedcore-1.20.1-1.3.8.1524.jar |
| spell_atlas | Spell Atlas | Dedicated adapter | 0 | 10 | 0 | 723 | 4 | spell_atlas-1.20.1-1.88.0.jar |
| spells_gone_wrong | Spells Gone Wrong | Explicit ownership profile | 0 | 0 | 0 | 71 | 0 | spells_gone_wrong-1.20.1-2.0.2.jar |
| spore | Spore | Explicit ownership profile | 177 | 74 | 53 | 17 | 140 | spore_1.20.1_2.2.0j.jar |
| sporecontainment | Spore Compilation: Mycelium Containment | Generic registry-safe | 113 | 0 | 0 | 1 | 2 | Spore-Compilation-Containment-1.0.5.jar |
| sporedimension | Spore Dimension (compiled) | Explicit ownership profile | 113 | 0 | 0 | 1 | 2 | Spore-Compilation-Containment-1.0.5.jar |
| structure_gel | Structure Gel API | Generic registry-safe | 0 | 0 | 0 | 1 | 8 | structure_gel-1.20.1-2.16.2.jar |
| supermartijn642configlib | SuperMartijn642's Config Library | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | supermartijn642configlib-1.1.8-forge-mc1.20.jar |
| supermartijn642corelib | SuperMartijn642's Core Lib | Generic registry-safe | 0 | 0 | 0 | 1 | 2 | supermartijn642corelib-1.1.21-forge-mc1.20.1.jar |
| supplementaries | Supplementaries | Generic registry-safe | 480 | 178 | 43 | 29 | 25 | supplementaries-1.20-3.1.43-forge.jar |
| tbmg | The biomass must grow (compiled) | Generic registry-safe | 113 | 0 | 0 | 1 | 2 | Spore-Compilation-Containment-1.0.5.jar |
| terrablender | TerraBlender | Generic registry-safe | 0 | 0 | 0 | 3 | 0 | TerraBlender-forge-1.20.1-3.0.1.10.jar |
| tfmc | The Factory Must Backport | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | tfmc-1.0.2-forge-1.20.1.jar |
| tfmg | Create: The Factory Must Grow | Generic registry-safe | 1148 | 420 | 0 | 5 | 58 | tfmg-1.0.2f.jar |
| tfth_containment | The Flesh That Hates: Containment Compilation | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | Flesh-That-Hates-Containment-Compilation-1.0.0.jar |
| the_abyssal_leviathan | The Abyssal Leviathan | Explicit ownership profile | 0 | 0 | 0 | 0 | 0 | the_abyssal_leviathan-1.0.5-forge-1.20.1.jar |
| the_deep_void | The Deep Void | Explicit ownership profile | 811 | 507 | 0 | 25 | 235 | the_deep_void-1.96.13.2-forge-1.20.1.jar |
| thermodynamics | Thermodynamics | Generic registry-safe | 3 | 3 | 0 | 12 | 3 | Thermodynamics-1.20.1-1.2.5.jar |
| tobacconistmod | Tobacconist | Generic registry-safe | 350 | 46 | 12 | 0 | 23 | tobacconistmod-4.0.0-forge-1.20.1-CFL-compat.jar |
| trotting_wagon_compat | Trotting Wagon Compat | Generic registry-safe | 0 | 0 | 0 | 0 | 0 | trotting_wagon_compat-1.1.0.jar |
| trotting_wagons | Trotting Wagons | Generic registry-safe | 5 | 0 | 0 | 0 | 23 | trotting_wagons-1.0.4.jar |
| undergarden | The Undergarden | Explicit ownership profile | 578 | 215 | 10 | 2 | 27 | The_Undergarden-1.20.1-0.8.14.jar |
| vanillabackport | VanillaBackport | Generic registry-safe | 229 | 76 | 8 | 10 | 58 | VanillaBackport-forge-1.20.1-1.1.7.10.jar |
| villageredit | Villager Edit | Explicit ownership profile | 0 | 0 | 11 | 1 | 0 | villageredit-1.0.0.jar |
| visualworkbench | Visual Workbench | Generic registry-safe | 0 | 0 | 0 | 0 | 2 | VisualWorkbench-v8.0.1-1.20.1-Forge.jar |
| voicechat | Simple Voice Chat | Generic registry-safe | 0 | 0 | 0 | 47 | 4 | voicechat-forge-1.20.1-2.6.22.jar |
| voicechat_api | Simple Voice Chat API | Generic registry-safe | 0 | 0 | 0 | 47 | 4 | voicechat-forge-1.20.1-2.6.22.jar |
| voidscape | Voidscape | Explicit ownership profile | 72 | 28 | 0 | 29 | 40 | Voidscape-1.20.1-1.5.389.jar |
| workers | Villager Workers Mod | Explicit ownership profile | 0 | 0 | 51 | 3 | 2 | workers-1.20.1-2.0.3.jar |
| wormhole | Wormhole (Portals) | Generic registry-safe | 18 | 8 | 0 | 0 | 0 | wormhole-1.1.16-forge-mc1.20.jar |
| xaerominimap | Xaero's Minimap | Generic registry-safe | 0 | 0 | 4 | 32 | 3 | xaerominimap-forge-1.20.1-25.3.10.jar |
| xaeroworldmap | Xaero's World Map | Generic registry-safe | 0 | 0 | 0 | 13 | 1 | xaeroworldmap-forge-1.20.1-1.40.11.jar |
