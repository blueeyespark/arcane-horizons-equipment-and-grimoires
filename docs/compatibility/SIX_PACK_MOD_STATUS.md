# Six-pack mod status — November 16, 2026

## Completed checks, not blanket gameplay certification

All six inventories were scanned. Installed Arcane Horizons release(s): 5.6.212-dev. Five native Iron versions are covered by the selected regression environments. No addon is labeled fully gameplay certified merely because startup or static checks passed. Arcane Horizons itself is tracked separately from the external addon-release rows.

| Pack | Forge | Iron | Active jars |
| --- | --- | --- | ---: |
| 1 | 47.4.10 | 1.20.1-3.16.3 | 409 |
| 2 | 47.4.28 | 1.20.1-3.16.3 | 405 |
| 3 | 47.4.0 | 1.20.1-3.15.6 | 346 |
| 4 | 47.4.0 | 1.20.1-3.15.0 | 332 |
| 5 | 47.4.0 | 1.20.1-3.4.0.11 | 272 |
| 6 | 47.2.20 | 1.20.1-3.4.0 | 250 |

Current source passed all six native regression fixtures: 2,042 tests. This is candidate-source evidence; it does not update the installed profiles or certify full-pack gameplay.


Packaged shared release: 5.6.212-dev. Installed release(s): 5.6.212-dev.

- Candidate production trial: new_world_data_screen_confirmed (build\production-client-probes\pack-1-1794888697536791600\RESULT.json).
- Candidate production trial: native_addon_definitions_captured_only (build\production-client-probes\pack-1-1794889352004437700\RESULT.json).

## Live registry inventory from the isolated pack-1 trial

Registered spell keys: 3,437; schools: 65; native spellbook items: 183. Catalog-eligible spells at title screen: 3,428.

These counts describe the most recent completed isolated pack-1 census, not every installed pack. Original Magic Team and TempoNotTime are now restored in pack 1. No player unlocks were granted. World upgrade-orb data and gameplay were not tested.

Current catalog exclusions: apprenticecodex:soul_conversion (Native spell is disabled), irons_chronomancy:temporal_anchors (Native spell is disabled), iss_csw:great_sword_strike (Native spell is disabled), iss_csw:soul_strike (Native spell is disabled), overlord_spells:conjure_bloodlust (Native spell is disabled), overlord_spells:conjure_crimson_moon (Native spell is disabled), overlord_spells:conjure_duskfire (Native spell is disabled), overlord_spells:conjure_hf_murasama (Native spell is disabled), overlord_spells:conjure_kusabimaru (Native spell is disabled). Native disablement is preserved.


## Goety and Iron integrations already installed

Installed presence is an inventory result, not a claim that every cross-mod spell or rule has passed gameplay testing.

| Mod ID | Recorded version | Packs |
| --- | --- | --- |
| goety | 2.5.59.2 | 1, 2, 3, 4, 5, 6 |
| goetyiron | 2.2 | 1, 2 |
| goetyironlink | 1.20.1-1.0.5 | 1, 2, 3, 4, 5, 6 |
| goetytwilight | 1.2.0 | 1, 2, 3, 4 |
| goety_invasion | 1.1.3.1 | 1, 2, 3, 4, 5, 6 |

Unholyhexcraft is a separately staged discovery below; it is not counted as an installed Goety bridge.


## Restored: startup verified, gameplay pending

The accepted restorations include Magic Team and TempoNotTime restored in pack 1 on November 16. Exact installed hashes are checked by the disabled-mod audit; gameplay remains pending.

| Archive | Accepted packs |
| --- | --- |
| Icarus-Forge-2.14.1.jar | 1, 2, 3, 4 |
| Mine_and_Slash-1.20.1-6.4.13.jar | 1, 2, 3, 4, 5 |
| Mine_and_lash-Compatibility-1.20.1-1.0.0.jar | 1, 2, 3, 4, 5 |
| magic_team-2.3.1.jar | 1 |
| temponottime-forge-1.20.1-1.4.1.jar | 1 |
| recolor_tablet-1.3.7+1.20.1.jar | 1 |
| protego_diabolica-4.0.jar | 2 |
| Anima-1.0.3+Neoforge-1.20.1.jar | 3, 4, 5, 6 |
| legendary_spellbooks-1.20.1+forge-0.4.1.jar | 3, 4 |
| hazennstuff-watered-down-edition-1.1.2.jar | 5, 6 |
| Galosphere-1.20.1-1.5.2-Forge.jar | 6 |
| magicweapons-by-fox-1.0.0-forge-1.20.1.jar | 6 |
| wc3model2mc-1.20.1-forge-1.0.1.jar | 6 |
| craftlevel-1.0.1.jar | 6 |
| actioncore-1.20.1-forge-1.0.1.jar | 6 |
| arcane_mastery-1.0.0.jar | 6 |
| azurelib-neo-1.20.1-3.1.20.jar | 6 |
| blood_works-2.0.0-forge-1.20.1.jar | 6 |
| catalytic_library-1.1.4-1.20.1.jar | 6 |
| chilib-1.4.0-1.20.1.jar | 6 |
| emberforge-1.4.5.jar | 6 |
| grounded_ebwiz-1.0.0.jar | 6 |
| incantation-0.10.6+1.20.1-forge.jar | 6 |
| irons_recipe_additions-2.7-forge-1.20.1.jar | 6 |
| no_concentration-1.0.0.jar | 6 |
| radiation_zone_reborn-1.4.1.4-forge-1.20.1.jar | 6 |
| samurai_dynasty-0.0.51-1.20.1-forge.jar | 6 |
| spellbooks_attributes_reforged-1.0.0-all.jar | 6 |
| wd_spellbooks-1.3.2-forge-1.20.1.jar | 6 |
| wizardry_require-1.1.0.jar | 6 |
| zetta_spells-1.9.0.jar | 6 |
| moonlight_magic-1.20.1-1.2.0.jar | 6 |
| majobroom-forge-1.20.1-2.0.2.jar | 6 |
| paladin_spells-1.20.1-1.1.1.jar | 6 |
| kozhin_lib_k-1.1.5-1.20.1.jar | 6 |
| makan-2.13.jar | 6 |
| scrollshelf-1.20.1-1.0.5.jar | 6 |

## Disabled / compatibility repair required

| Mod IDs | Packs | Recorded blocker |
| --- | --- | --- |
| aether_chronicles | 3, 4 | Iron 3.15.x lacks the newer InkItem constructor used by Beyond Legendary/Aether Chronicles and ONE_HANDED_RAY_SHOOT used by Rats and Magic; actual Pack 3 registry crash confirms the native incompatibility. Keep these versions on modern Iron 3.16 lanes. |
| apprenticecodex | 2 | Reproduced required cooldown/onCast redirect collisions with TempoNotTime and Magic Team; retain Codex in pack 1 |
| beyond_legendary | 3, 4 | Iron 3.15.x lacks the newer InkItem constructor used by Beyond Legendary/Aether Chronicles and ONE_HANDED_RAY_SHOOT used by Rats and Magic; actual Pack 3 registry crash confirms the native incompatibility. Keep these versions on modern Iron 3.16 lanes. |
| combat_evolution | 6 | See preserved crash evidence |
| dnmmod | 3, 4 | DnM 1.1.2 constructor requires the newer Irons Library AbstractStatueBlock class absent in this historical lane. Startup failure confirmed Pack 3; DnM retained in modern packs 1/2.; DnM 1.1.2 requires newer Irons Library statue API; none installed in this historical lane. Same constructor failure confirmed Pack 3; DnM retained in modern packs 1/2. |
| fantazia | 1, 2, 3, 4, 5, 6 | Actual Fantazia advancedHeal / Iron Chronomancy regeneration redirect collision; Required Fantazia render redirect conflicts with Apoli bundled inside Origins; confirmed production failure on Pack 6 with same renderer mixins present here. |
| icy_iron_spell | 3, 4 | Actual Iron 3.15.6 client attribute registration also fails on Icy Iron Spell referencing missing native ARCANE_SHACKLE_SPELL; retained in Iron 3.16 modern lanes.; Icy Iron Spell boss attribute registration directly references Iron SpellRegistry.ARCANE_SHACKLE_SPELL, absent in Iron 3.15.0; confirmed production crash plus bytecode field owner. Retain in newer Iron lanes. |
| more_magic | 6 | Split reproduced More Magic/MundoMagis POI registration collision and Protego/Recolor Tablet required fire-render redirects; preserve each provider in other profiles |
| mundomagis | 1, 2, 3, 4, 5 | Split reproduced More Magic/MundoMagis POI registration collision and Protego/Recolor Tablet required fire-render redirects; preserve each provider in other profiles |
| pandace_ratlantean, pandace_ratarcana | 3, 4 | Iron 3.15.x lacks the newer InkItem constructor used by Beyond Legendary/Aether Chronicles and ONE_HANDED_RAY_SHOOT used by Rats and Magic; actual Pack 3 registry crash confirms the native incompatibility. Keep these versions on modern Iron 3.16 lanes. |

## New discoveries absent from all six inventories

These have their own list. Author-declared features are research evidence; staged archives and runtime acceptance are separate.

| Addon | Useful content | Status |
| --- | --- | --- |
| [Apex Arcana: Tides](https://www.curseforge.com/minecraft/mc-mods/apex-arcana-tides-t-o-magic-n-extras-addon/files/9206808) | Aqua ultimate using T.O and Apex rules | Staged 1.0.0; native/helper checks clear; candidate routes packs 1-4; runtime pending |
| [Calamity Spells](https://www.curseforge.com/minecraft/mc-mods/calamity-spells/files/9549903) | Additional schools, spells, grimoires and Mythic progression | Staged 4.1.1; native/helper checks clear for packs 1-2; runtime pending |
| [Frieren Flight / Zoltraak Cinematic](https://www.curseforge.com/minecraft/mc-mods/frieren-flight-irons-spells/files/9525303) | Flight/combat spells and spellbooks; distinct from installed Frieren addons | Staged 1.0.5; native/helper checks clear for packs 1-2; runtime pending |
| [Blue Skies Spellbooks](https://www.curseforge.com/minecraft/mc-mods/blue-skies-spellbooks-irons-spells-n-spellbooks/files/9585936) | Four boss spellbook declarations | Staged; Blue Skies dependency absent; runtime pending |
| [Kaelo's Gems](https://www.curseforge.com/minecraft/mc-mods/kaelos-gems-apotheosis-addon/files/9278607) | Apotheosis socket-gem definitions for magic equipment; not Iron upgrade orbs | Staged; Apotheosis absent; runtime pending |
| [Unholyhexcraft](https://www.curseforge.com/minecraft/mc-mods/unholyhexcraft/files/9622608) | Iron/Goety Unholy school, spells and equipment | Staged 1.2.0; runtime pending |
| [Unraveling the Spells](https://modrinth.com/mod/unraveling-the-spells/version/6oi9ycEl) | School/spell learning rules | Staged 1.3.0b; 18 Minecraft helper findings; repair needed before runtime |
| [Modular Staffs for Iron's Spells](https://www.curseforge.com/minecraft/mc-mods/modular-staffs-for-irons-spells) | Modular spellcasting staff, socketed spell/stat/support modules and programmed casts | Author lists Forge 1.20.1 release 1.0.0; no matching installed name found; exact archive ID and runtime inspection pending |

## Updates to installed addons — separate from new discoveries

- Eclipse Arcana 1.2.0 → 1.5.1: isolated startup/catalog pass; 114 spells, 10 schools, 9 books. Not installed.
- Iron & Nouveau 0.17.22 → 0.17.46: requires newer Ars Conflux; no runtime pass for this update.
- T.O Magic 6.3.0 → author-listed 7.2.0, Apex Arcana 1.4.0 → 1.6.0, and Artificer’s Almanac 1.0.1 → 1.0.2 are research/update targets, not installed or certified updates.
- Universal Spell and Order Quarter Spell are already present under older/different releases. Their isolated candidate trials do not make them newly discovered mod identities. Order Quarter 1.0.3 and 1.0.4 each have an exact-input scheduled-tick collision with Tensho 3.1.0. The 5.6.211-dev bridge passes both Forge script engines, and both 1.0.4/Tensho handlers are reachable in the native transformed ServerLevel. Full-pack gameplay acceptance remains pending.

## Active conflicts under repair

- Order Quarter 1.0.4 / Tensho 3.1.0: reproduced startup failure with 5.6.210-dev. Candidate 5.6.211-dev gets past that injection failure and preserves both native tick-handler paths. Original addon archives remain unchanged; pause/resume behavior and multiplayer remain untested. This is separate from the remaining quarantined groups.
- Galosphere / Create silver-to-palladium cooking migration: 17 focused checks, all native fixtures and two actual RecipeManager cooking outputs verified with 5.6.211-dev. Other stale tag references and world-level recipe acceptance remain follow-up work.

## Multiple native versions and shared compatibility repairs

The shared product has modern and iron34 native adapters. Selected fixture targets are Iron 3.16.3, 3.15.6, 3.15.0, 3.4.0.11 and 3.4.0; this does not prove every intermediate version. Bard Armor 0.5.0 with Familiars 4.1.0/FamiliarsLib 1.9 has an original-addon startup and registry-identity proof in the candidate. Magic Team 2.3.1, TempoNotTime 1.4.1 and Apprentice Codex 1.0.0 have shared casting composition/class-loading proof; Magic Team and TempoNotTime are restored in pack 1. Apprentice Codex remains quarantined in pack 2; behavior acceptance remains pending. Travel Optics has a packaged namespace migration bridge, with affected spell/entity gameplay still pending.

## Original-addon API migrations

The shared bridge repairs 23 reviewed call sites in nine original ADV Spell Arts, Power of the Void and IAS classes: native particle suppliers, shockwave packet migration and live summon-owner callbacks. Actual Forge script engines from packs 1 and 6 passed frame, idempotence and unsupported-signature checks. Native fixtures verify actual Iron goals and owner changes across the selected releases. See `build/iron-addon-api-bridge/SCRIPT_CHECKS.json`; full spell/summon gameplay remains pending.

## Default fresh-world datapack errors

The native fresh-world screen opens, but its reload still reports recipe, advancement and tag errors in the addon combination. These are unresolved content failures, not a clean datapack pass. See `PACK1_RESOURCE_LOAD_REVIEW.md` for the measured failures and repair boundaries.

### Installed addon version rotations

These different releases are present across the packs. Presence records a test target, not completed behavior acceptance for every release.

| Addon | Version and pack targets |
| --- | --- |
| covenant_of_the_seven | 1.0.3: packs 1, 3, 4; 2.2.6-hotfix: packs 2 |
| hazennstuff | 1.1.2: packs 1, 2, 3, 4; 1.0.3: packs 5; 1.0.3: packs 6 |
| legendary_spellbooks | 0.4.1: packs 1, 2; 0.3.2-hotfix: packs 3; 0.1.1: packs 4 |

## Installed Iron-related releases

API-reference categories below are discovery signals, not assertions that every mod registers its own spell, school or orb. Libraries and integration utilities are included. Zero static findings is not gameplay certification. Different hashes/versions are retained as separate rows.

| Mod ID | Version | Packs | API references | Native findings per pack |
| --- | --- | --- | --- | --- |
| acolyte | 1.0.3 | 1, 2, 3, 4 | spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| advs_spells_arts | 1.0.0 | 1, 2, 3, 4, 5, 6 | schools, spells | {'1': 2, '2': 2, '3': 2, '4': 2, '5': 0, '6': 0} |
| aether_chronicles | 1.0.1 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| aether_spellbooks | 1.2.0 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| alexs_caves_spellbooks | 1.2.0 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| allthewizardgear | 1.20.1-1.1.12 | 1, 2, 3, 4 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0} |
| alshanex_familiars | 1.20.1_v4.1.0 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| ambidexterity | 1.20.1-1.0.2 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| antimagic | 1.0.0 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| apprenticecodex | 1.0.0 | 1 | orbs, schools, spells | {'1': 0} |
| arcane_mag | 1.1.0 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| arcane_manifestation | 1.0.30 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| arcane_spell_sword | 1.0.6 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| arcaneascension | 1.0.2 | 1, 2, 3, 4, 5, 6 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| armor_of_remnants | 1.20.1-1.0.6 | 1, 2, 3 | schools, spells | {'1': 0, '2': 0, '3': 0} |
| ars_extensions | 1.2.4 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| ars_n_spells | 3.3.7 | 2 | schools, spells | {'2': 0} |
| ars_nouveau_spellbooks | 1.0.4 | 1, 2, 3, 4 | orbs, schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| artificers_almanac | 1.0.1 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| artus_arcana | 0.6.0 | 1 | schools, spells | {'1': 0} |
| ashen_grimoire | 0.3.1 | 1, 2, 3, 4 | orbs, schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| barrelspell | 2.1 | 1, 2, 3 | schools, spells | {'1': 0, '2': 0, '3': 0} |
| better_spellcasting | 1.0.0 | 1, 2, 3, 4 | spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| beyond_legendary | 1.20.1-1.2.2 | 1, 2 | spells | {'1': 0, '2': 0} |
| bielgg_spells | 1.5-patchwork | 1, 2, 3, 4 | orbs, schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| bks_weapon_arts | 1.3.1 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| cataclysm_magic_compat | 1.0.0-r40 | 1, 2 | other Iron API | {'1': 0, '2': 0} |
| cataclysm_spellbooks | 1.2.9-1.20.1 | 1, 2, 3, 4 | orbs, schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| caverns_and_chasms_spellbooks | 1.1.1 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| codinglitchs_sorcery | 1.20.1-1.0.0 | 1, 2, 3, 4, 5, 6 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| constructs_casting | 2.2.5 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| coreaccessories | 1.5.5 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| covenant_of_the_seven | 1.0.3 | 1, 3, 4 | schools, spells | {'1': 0, '3': 0, '4': 0} |
| covenant_of_the_seven | 2.2.6-hotfix | 2 | schools, spells | {'2': 0} |
| create_wizardry | 1.20.1-0.4.2 | 1, 2, 3 | spells | {'1': 6, '2': 6, '3': 0} |
| cursed_school | 1.20.1-1.0.16 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| cursespells | 1.20.1-1.0.0 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| custom_magic_schools | 1.3.2-1.20.1 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| dac_efm_iss | 1.0.1-hotfix | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| dacxirons | 1.5.4 | 1, 2, 3 | schools, spells | {'1': 0, '2': 0, '3': 0} |
| darkdoppelganger | 9.9.0-1.20.1 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| darkermagic | 1.3.1-1.20.1 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| dnmmod | 1.1.2-1.20.1 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| doom_arsenal | 2.0.1 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| draconic_spells | 1.6 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| dynamic_difficulty_k | 1.1.0-1.20.1 | 1, 2, 3 | schools, spells | {'1': 0, '2': 0, '3': 0} |
| easy_villagers_iron_spells_compat | 1.20.1-forge-1.0 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| ebw_iron | 1.0.0 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| ec_isasb_plugin | 1.0.1 | 1, 2, 3, 4, 5 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0} |
| echo_spellbooks | 1.3.0-experimental | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| eclipse_arcana | 1.20.1-1.2.0 | 1, 2, 3, 4, 5 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0} |
| efis_firstperson | 1.0.2 | 1, 2 | other Iron API | {'1': 0, '2': 0} |
| efiscompat | 2.6.0 | 1, 2, 3, 4 | spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| efs_iss | 1.0.3 | 1, 2, 3, 4 | spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| elder_tales | 1.5.1 | 1, 2, 3 | schools, spells | {'1': 0, '2': 0, '3': 0} |
| eldritch_arcana | 1.0.0 | 1, 2, 3, 4, 5 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0} |
| elemental_reactions | 1.3.4 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| elemental_synergies | 1.0.4 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| emf_compat_iron_spells | 2.0.0 | 1, 2, 3, 4 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0} |
| enderstaves | 1.3.0 | 1, 2 | other Iron API | {'1': 0, '2': 0} |
| epicspellsnwizards_epicfight_ironsspells_compat | 1.0.0 | 1, 2, 3, 4 | spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| esoteric_spell | 1.3.71 | 1, 2, 3, 4 | orbs, schools, spells | {'1': 0, '2': 0, '3': 0, '4': 2} |
| familiarslib | 1.20.1-1.9 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| farmers_spell | 1.0.7-1.20.1 | 1, 2, 3, 4 | orbs, schools, spells | {'1': 0, '2': 0, '3': 2, '4': 2} |
| ff_fungus | 1.7.1 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| frierenvoid | 1.11.7 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| frozen_dominion_spells | 1.0.4 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 2, '4': 2} |
| galosphere_spellbooks | 1.1.3 | 1, 2, 3, 4 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0} |
| geoalignment | 1.0.1 | 1, 2, 3, 4 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0} |
| goetyiron | 2.2 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| goetyironlink | 1.20.1-1.0.5 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| goetytwilight | 1.2.0 | 1, 2, 3, 4 | spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| goldcrownissb | 1.0.0 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| golemmagicka | 0.2.1 | 1, 2, 3, 4 | spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| grandsigil | 1.4.0 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| gtbcs_geomancy_plus | 2.0.0-1.20.1 | 1, 2, 3, 4 | orbs, schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| gtbcs_spell_lib | 2.2.0-1.20.1 | 1, 2, 3, 4 | spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| hazennstuff | 1.0.3 | 5 | other Iron API | {'5': 0} |
| hazennstuff | 1.0.3 | 6 | other Iron API | {'6': 0} |
| hazennstuff | 1.1.2 | 1, 2, 3, 4 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0} |
| hyper_n_hieis_shenanigans | 1.0.1 | 1, 2, 3 | schools, spells | {'1': 0, '2': 0, '3': 0} |
| ias_spellbooks | 1.1.0-1.20.1 | 1, 2, 3, 4 | schools, spells | {'1': 15, '2': 15, '3': 15, '4': 15} |
| ice_and_fire_spellbooks | 2.3.2-1.20.1 | 1, 2, 3, 4 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0} |
| icy_iron_spell | 1.0.1 | 1, 2 | spells | {'1': 0, '2': 0} |
| immortal_spells | 1.2.5 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| ioticspellbooks | 1.1.0 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| iron_att | 1.0.0 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| iron_rune_forging | 1.C | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| ironautospell | 1.0.1 | 1, 2, 3 | spells | {'1': 0, '2': 0, '3': 0} |
| ironbound_ars | 0.2.0-beta | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| irons_chronomancy | 1.4 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| irons_epic_spell_slingers | 1.0.0 | 1, 2, 3 | orbs, schools, spells | {'1': 0, '2': 0, '3': 0} |
| irons_epicfight_summon_fix | 1.4.2 | 1, 2 | other Iron API | {'1': 0, '2': 0} |
| irons_nouveau | 0.17.22 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| irons_recipe_additions | 1.0.0 | 1, 2, 3, 4, 5 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0} |
| irons_recipe_additions | 1.0.0 | 6 | other Iron API | {'6': 0} |
| irons_restrictions | 1.20.1-1.4.0 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| irons_spellbooks_emc | 0.1.0 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| irons_spellbooks_epicfight_armor_compat | 1.6.2 | 1, 2 | other Iron API | {'1': 0, '2': 0} |
| irons_spellbooks_epicfight_casting | 1.0.0 | 1, 2 | other Iron API | {'1': 0, '2': 0} |
| irons_spellbooks_pufferfish_compat | 1.20.1-1.0.0 | 1, 2, 3, 4, 5 | spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0} |
| irons_spellbooks_tweaks | 1.5.0 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| irons_spells_balancing | 1.0 | 1, 2, 3, 4, 5, 6 | spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| irons_spells_delight | 1.1.41 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| irons_spells_enchantments | 1.0.6 | 1, 2, 3, 4 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0} |
| irons_spells_js | 6.5-3.16-r3 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| irons_spells_mob_type_fix_1790741835 | 1.6.0 | 1, 2 | spells | {'1': 0, '2': 0} |
| ironsbotany | 2.0.1 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| isa | 1.20.1-1.1 | 1 | other Iron API | {'1': 0} |
| iss_csw | 0.3.7 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 1} |
| iss_elden_ring | 1.0.3 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| iss_magicfromtheeast | 1.20.1-1.1.3 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| iss_ponder | 1.0.3 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 3, '4': 5} |
| issrzrlink | 0.0.1 | 1, 2 | other Iron API | {'1': 0, '2': 0} |
| legendary_spellbooks | 0.1.1 | 4 | schools, spells | {'4': 0} |
| legendary_spellbooks | 0.3.2-hotfix | 3 | orbs, schools, spells | {'3': 0} |
| legendary_spellbooks | 0.4.1 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| magic_team | 2.3.1 | 1, 2, 3 | spells | {'1': 0, '2': 0, '3': 0} |
| magicnpcs | 0.9.1 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| majospellenchantment | 1.20.1-1.2.0 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| mine_and_spells | ${file.jarVersion} | 1, 2, 3, 4, 5, 6 | spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| minecoloniesmages | 2.3 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| myspellsaddon | 1.0.0 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 1, '4': 2} |
| narutojutsu | 1.3.0 | 1 | schools, spells | {'1': 0} |
| no_concentration | 1.0.0 | 1, 2, 3, 4, 5 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0} |
| no_concentration | 1.0.0 | 6 | other Iron API | {'6': 0} |
| nomorespellbooks | 1.2.0 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| obsidian_arsenal | 1.0.5 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| order_quarter_spell | 1.0.4 | 1 | orbs, schools, spells | {'1': 0} |
| overlord_spells | 1.5.0 | 1, 2, 3, 4 | orbs, schools, spells | {'1': 0, '2': 0, '3': 1, '4': 1} |
| pactmagic | 1.0.0 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| paladin_spells | 1.20.1-1.1.1 | 1, 2, 3, 4, 5 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0} |
| paladin_spells | 1.20.1-1.1.1 | 6 | schools, spells | {'6': 0} |
| pandace_ratarcana | 1.1.0 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| pandace_ratlantean | 1.10.0 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| portable_inscription_table | 1.12 | 1, 2, 3, 4, 5, 6 | spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| power_of_the_void | 0.3.4-BETA | 1, 2, 3, 4, 5, 6 | schools, spells | {'1': 6, '2': 6, '3': 6, '4': 6, '5': 0, '6': 0} |
| pufferfish_unofficial_additions | 2.2.4 | 1, 2, 3, 4, 5, 6 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| recolor_tablet | 1.3.7+1.20.1 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| refined_mod | 1.20.1-1.1.6 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| sarps_spells | 0.0.2-beta | 1, 2, 3 | orbs, schools, spells | {'1': 0, '2': 0, '3': 0} |
| scrollshelf | 1.0.5 | 1, 2, 3, 4, 5 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0} |
| scrollshelf | 1.0.5 | 6 | schools, spells | {'6': 0} |
| sevendeadlysins | 1.2.0 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| shadow_arsenal | 1.8.0 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| shoulder_surfing_irons_spells_integration | 0.0.8 | 1, 2, 3, 4 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0} |
| skillbound_origins | 2.1.0 | 1, 2, 3, 4, 5 | spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0} |
| somakespells | 1.0.9 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| specs_irons_spellbooks | 1.6.13 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| spell_actionbar | 1.1.7 | 1, 2, 3, 4 | spells | {'1': 0, '2': 0, '3': 0, '4': 3} |
| spell_atlas | 1.91.1 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| spell_combo_system | 1.0.5 | 1, 2, 3, 4 | spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| spell_reaction | 1.0.9 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| spellbooks_attributes_reforged | 1.0.0 | 1, 2, 3, 4, 5 | spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0} |
| spellbooks_attributes_reforged | 1.0.0 | 6 | spells | {'6': 0} |
| spellranks | 1.5.4-1.20.1 | 1, 2, 3, 4 | orbs, schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| spells_gone_wrong | 1.20.1-2.0.2 | 1, 2, 3, 4, 5 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0} |
| spirit_mediumship_spell | 1.4.1 | 1, 2, 3, 4 | orbs, schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| spiritual_revival | 1.0.0 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| stones_irons_bridge | 1.0.2.1 | 1, 2, 3 | schools, spells | {'1': 0, '2': 0, '3': 0} |
| summon_guard | 1.2.0 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| tempest_almanac | 0.21.5 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| temponottime | 1.4.1 | 1, 2 | spells | {'1': 0, '2': 0} |
| tensho | 3.1.0 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| testmod | 1.0.0 | 1, 2 | other Iron API | {'1': 0, '2': 0} |
| traveloptics | 6.3.0-1.20.1 | 1, 2, 3, 4 | orbs, schools, spells | {'1': 1, '2': 1, '3': 0, '4': 0} |
| twilight_spellbooks | 1.2.0 | 1, 2 | other Iron API | {'1': 0, '2': 0} |
| universal_spell | 1.0.4 | 1, 2, 3, 4 | schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| vampire_spells_addon | 1.20.1-0.0.9 | 1, 2, 3, 4 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0} |
| voicecastaddon | 1.0.3-1.20.1 | 1, 2, 3, 4, 5 | spells | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0} |
| voicecmd | 0.3.4 | 1, 2, 3 | spells | {'1': 0, '2': 0, '3': 0} |
| voicespells | 0.10.6 | 1, 2, 3, 4, 5 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0} |
| voicespells | 0.10.6 | 6 | other Iron API | {'6': 0} |
| voidmanifest | 7.3.0 | 1, 2 | orbs, schools, spells | {'1': 0, '2': 0} |
| wangs_spells | 1.0.0 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| war3spells | 0.14.11 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| warspire_punchy_irons_compat | 1.2.2 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| wind_spellbooks | 1.0.3 | 1, 2, 3, 4 | orbs, schools, spells | {'1': 0, '2': 0, '3': 0, '4': 0} |
| witchbroomcompat | 1.0.1 | 1, 2, 3, 4 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0} |
| wizard_terra_cuiros | 1.4.99 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| wizardcompanion | 1.0.2 | 1, 2 | spells | {'1': 0, '2': 0} |
| wizardshelp | 1.2.2 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| wre | 1.0.0 | 1, 2, 3, 4, 5, 6 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0, '5': 0, '6': 0} |
| ws_effect_lib | 1.0 | 1, 2 | spells | {'1': 0, '2': 0} |
| wynncasting | 1.0.1 | 1, 2, 3, 4 | other Iron API | {'1': 0, '2': 0, '3': 0, '4': 0} |
| wyse | 2.0.0 | 1, 2 | schools, spells | {'1': 0, '2': 0} |
| xzcnox_spell_extension | 1.0.0 | 1, 2 | schools, spells | {'1': 0, '2': 0} |

Machine-readable exact hashes, categories and source reports: `build/current-compatibility-review/MOD_STATUS.json`. The original six-pack API audit and instruction triage remain the detailed evidence for unresolved calls.
