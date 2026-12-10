# Yay Test Pack Every-Mod Census — 2026-10-20

## Exact totals

| Coverage class | IDs | Meaning |
|---|---:|---|
| Explicit Arcane Horizons integration | 100 | Catalog entry plus an ownership/behavior profile where the provider needs one. |
| Bundled or narrow bridge ID | 20 | Covered through the scanned host jar or target providers; no duplicate runtime behavior is introduced. |
| Library, API, client or infrastructure ID | 50 | Registry-safe observation only; Arcane Horizons does not call private APIs, rewrite state or take gameplay ownership. |
| Arcane Horizons | 1 | The currently deployed first-party mod ID. |
| **Total declared IDs** | **171** | Declared by **154 physical jars**. |
| Unidentified or unclassified | **0** | Every discovered ID has a compatibility disposition. |

## Gameplay scan progress

- **86 gameplay/content providers** have received full jar-level review across the eleven Yay batches and final census closure.
- **100 installed IDs** now have explicit server-safe compatibility catalog coverage.
- The remaining IDs are not an unfinished gameplay queue: they are bundled aliases/bridges or infrastructure that should stay passive.

## Explicitly integrated installed IDs (100)

`adchimneys`, `aether`, `aether_villages`, `alexscaves`, `alexsmobs`, `almostunified`, `amendments`, `anvilrestoration`, `arcaneessenceblock`, `arcanehorizons_repairstation`, `ardas_uncrafting_table`, `artificers_almanac`, `ashenwheat`, `biomancy`, `biomesoplenty`, `biomeswevegone`, `blue_skies`, `botania`, `botanicadds`, `bountiful`, `bountycraft`, `brewincompatdelight`, `bugs_aplenty`, `butchery`, `butchery_alexs_mobs`, `cbc_at`, `cbc_cw`, `cgs`, `cheesus`, `clockwork`, `create`, `create_biotech`, `create_ca`, `create_connected`, `create_factory_logistics`, `create_fuel_motor`, `create_more_additions`, `create_pneuequip`, `create_winery`, `createaddoncompatibility`, `createbigcannons`, `createbiomass`, `createdeco`, `createenergycannons`, `creategbd`, `createliquidfuel`, `culinary_convergence`, `customvillagertrades`, `deeperdarker`, `destroy`, `displaydelight`, `elytraslot`, `emerald_armour_and_tools`, `etched`, `fusion`, `gamma_creatures`, `herbalistmod`, `immersive_aircraft`, `ironchest`, `ironfurnaces`, `irons_spellbooks`, `manhunter`, `mcreator_create_mod`, `molten_metals`, `naturescompass`, `nuclearboiler`, `numismatics`, `pipeorgans`, `polymorph`, `railways`, `recruits`, `roughlyenoughitems`, `sawmill`, `sculks_of_arda`, `simpleores`, `simpleplanes`, `skarrier_mobs`, `slavic_delight`, `smallships`, `sophisticatedbackpacks`, `spell_atlas`, `spells_gone_wrong`, `spore`, `sporecontainment`, `sporedimension`, `supplementaries`, `tfmc`, `tfmg`, `the_abyssal_leviathan`, `the_deep_void`, `thermodynamics`, `tobacconistmod`, `trotting_wagon_compat`, `trotting_wagons`, `undergarden`, `vanillabackport`, `villageredit`, `voidscape`, `workers`, `wormhole`.

## Bundled and bridge IDs (20)

- Monolith-owned: `alexs__aves_and__reate_recipes`, `ardas_trim_compatibility`, `bioadd`, `canonnukes`, `create_high_pressure`, `createoplenty`, `idealpackcore`, `illagershostility`, `leashablevillagers`, `mr_limbo_dimensiondatapack`, `mr_msm_betterexplosions`, `musket_fire`, `newagealexscaves`, `pack_compatibility_bridge`.
- Containment compilation-owned: `customportalapi`, `tbmg`, `tfth_containment`.
- Narrow compatibility bridges: `createantispam`, `ohthetreesyoullgrow`, `siege_machine_compat`.

These inherit the owning jar's registry scan and conflict safeguards. Treating them as independent systems would risk duplicate recipes, rewards, portals, worldgen or actor behavior.

## Infrastructure and passive IDs (50)

`appleskin`, `architectury`, `caelus`, `chloride`, `chunky`, `citadel`, `cloth_config`, `collective`, `corgilib`, `curios`, `embeddium`, `forgeendertech`, `fragmentum`, `framework`, `geckolib`, `glitchcore`, `hammerlib`, `immediatelyfast`, `irons_lib`, `jade`, `jei`, `jinxedlib`, `kambrik`, `knightlib`, `memoryleakfix`, `mezz_config`, `modernfix`, `moonlight`, `mousetweaks`, `ntgl`, `oculus`, `patchouli`, `petrolpark`, `petrolsparts`, `playeranimator`, `puzzleslib`, `rei_plugin_compatibilities`, `rubidium`, `saturn`, `simplecorelib`, `sophisticatedcore`, `structure_gel`, `supermartijn642configlib`, `supermartijn642corelib`, `terrablender`, `visualworkbench`, `voicechat`, `voicechat_api`, `xaerominimap`, `xaeroworldmap`.

For this class, compatibility means avoiding implementation coupling and side effects: registry discovery is allowed, but no library-owned capabilities, render state, networking, configuration, caches or overlays are rewritten.

## Current status

- Actionable unreviewed gameplay providers: **0**.
- Unclassified declared IDs: **0**.
- This establishes complete static coverage for the current Yay Test Pack snapshot. Runtime play testing can still reveal provider bugs or interactions that are not visible through jar inspection; those should be handled from a reproducible log without claiming ownership of the foreign system.
