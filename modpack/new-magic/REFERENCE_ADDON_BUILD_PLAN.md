# Reference addon build plan

Minecraft 1.20.1; medieval fantasy; Iron Spells remains the primary magic system.

The actual jar scan covers all 13 workspace reference profiles (2,701 active physical jars, 213 distinct Iron-reference hashes). The 175 checksum-verified published originals collected for review include libraries and integrations; they are not 175 approved content addons. The refreshed saved research inventory has 301 source rows plus 13 workspace supplements (314 review rows), retained separately.

Done: physical scan and original provenance collection. Started: current-runtime original integration and native reversible equipment rules. New/held: every remaining row below, with its concrete gate. Source/metadata screening, production startup, rune mapping, client casting and survival/multiplayer acceptance are separate.

No Iron version upgrade, gun addon, industrial carrier, foreign patch, free spell-learning overhaul or reference-pack replacement is implicit in this plan. Newer-core addons require a separately tested runtime lane. Wind ritual mapping remains tracked in GitHub issue #5; installation is not rune acceptance.

## Collected: declared runtime gate

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| Chronomancy-forge-1.20.1-1.4.jar | irons_chronomancy | Original metadata rejects current core/dependency version(s); test a separate newer runtime lane. |
| CoreAccessories-1.5.5.jar | coreaccessories | Original metadata rejects current core/dependency version(s); test a separate newer runtime lane. |
| darkdoppelganger-9.9.0-1.20.1.jar | darkdoppelganger | Original metadata rejects current core/dependency version(s); test a separate newer runtime lane. |
| Doom-Arsenal-Forge-1.20.1-2.0.1.jar | doom_arsenal | Original metadata rejects current core/dependency version(s); test a separate newer runtime lane. |
| Echo-Spellbooks-1.20.1-1.3.0-experimental.jar | echo_spellbooks | Original metadata rejects current core/dependency version(s); test a separate newer runtime lane. |
| elemental_mask-1.0.0.jar | testmod | Original metadata rejects current core/dependency version(s); test a separate newer runtime lane. |
| enderstaves-1.3.0.jar | enderstaves | Original metadata rejects current core/dependency version(s); test a separate newer runtime lane. |
| frierenvoid-1.20.1-forge-1.11.7.jar | frierenvoid | Original metadata rejects current core/dependency version(s); test a separate newer runtime lane. |
| iron_rune_forging-1.C.jar | iron_rune_forging | Original metadata rejects current core/dependency version(s); test a separate newer runtime lane. |
| iss_magicfromtheeast-1.20.1-1.1.3.jar | iss_magicfromtheeast | Original metadata rejects current core/dependency version(s); test a separate newer runtime lane. |
| Shadow-Arsenal-Forge-1.20.1-1.8.0-OVERHAUL.jar | shadow_arsenal | Original metadata rejects current core/dependency version(s); test a separate newer runtime lane. |
| tempest_almanac-1.20.1-0.21.5.jar | tempest_almanac | Original metadata rejects current core/dependency version(s); test a separate newer runtime lane. |
| wizardcompanion-1.0.2.jar | wizardcompanion | Original metadata rejects current core/dependency version(s); test a separate newer runtime lane. |
| wizardshelp-1.2.2.jar | wizardshelp | Original metadata rejects current core/dependency version(s); test a separate newer runtime lane. |

## Collected: known composition gate

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| allthewizardgear-1.20.1-1.1.12.jar | allthewizardgear | Absent Allthemodium/Vibranium/Unobtainium materials/templates; acquisition must be integrated. |
| antimagic-1.0.0.jar | antimagic | Model-isolation original-input work remains deferred. |
| farmers_spell-1.0.7-1.20.1.jar | farmers_spell | Missing-item recipe and native API issues remain held. |
| gtbcs_geomancy_plus-2.0.0-1.20.1.jar | gtbcs_geomancy_plus | Original resource-edit acceptance remains deferred. |
| iss_csw-0.3.7.jar | iss_csw | Original 0.3.7 failed production recipes/tags without undeclared Goety/Iron Restrictions providers; provider composition or fixed original release must pass. |
| legendary_spellbooks-1.20.1+forge-0.3.2-hotfix.jar | legendary_spellbooks | Recorded missing Legendary Monsters dependency and IceSpike mixin failure; complete provider combination must pass. |

## Collected: missing partners/libraries

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| alexs_caves_spellbooks-1.2.0.jar | alexs_caves_spellbooks | Review complete dependency bundle before installation. |
| Alignments 1.20.1 -  1.0.8.jar | alignment | Review complete dependency bundle before installation. |
| alshanex_familiars-1.20.1_v4.1.0.jar | alshanex_familiars | Review complete dependency bundle before installation. |
| armor_of_remnants-1.20.1-1.0.6.jar | armor_of_remnants | Review complete dependency bundle before installation. |
| ars_n_spells-3.3.7.jar | ars_n_spells | Review complete dependency bundle before installation. |
| ars_nouveau_spellbooks-1.0.4.jar | ars_nouveau_spellbooks | Review complete dependency bundle before installation. |
| ashen_grimoire-0.3.1-forge-1.20.1.jar | ashen_grimoire | Review complete dependency bundle before installation. |
| better_spellcasting-1.20.1-1.2.0.jar | better_spellcasting | Review complete dependency bundle before installation. |
| bks_weapon_arts-1.3.1.jar | bks_weapon_arts | Review complete dependency bundle before installation. |
| cataclysm_traveloptics_compat_fix-1.5.jar | cataclysm_magic_compat | Review complete dependency bundle before installation. |
| constructs_casting-2.2.5.jar | constructs_casting | Review complete dependency bundle before installation. |
| dac_efm_iss-1.0.1-hotfix.jar | dac_efm_iss | Review complete dependency bundle before installation. |
| dacxirons-1.5.4.jar | dacxirons | Review complete dependency bundle before installation. |
| darkermagic-1.3.1-1.20.1-ver.b.jar | darkermagic | Review complete dependency bundle before installation. |
| easy_villagers_iron_spells_compat-1.20.1-forge-1.0.jar | easy_villagers_iron_spells_compat | Review complete dependency bundle before installation. |
| ebw_iron-1.0.0.jar | ebw_iron | Review complete dependency bundle before installation. |
| ec_isasb_plugin-1.20.1-1.0.1-all.jar | ec_isasb_plugin | Review complete dependency bundle before installation. |
| epicspellsnwizards_epicfight_ironsspells_compat-1.0.0.jar | epicspellsnwizards_epicfight_ironsspells_compat | Review complete dependency bundle before installation. |
| ff-fungus-1.7.1-forge-1.20.1.jar | ff_fungus | Review complete dependency bundle before installation. |
| galosphere_spellbooks-1.1.3.jar | galosphere_spellbooks | Review complete dependency bundle before installation. |
| geoalignment-1.0.1.jar | geoalignment | Review complete dependency bundle before installation. |
| golemmagicka-0.2.1.jar | golemmagicka | Review complete dependency bundle before installation. |
| ioticspellbooks-1.1.0.jar | ioticspellbooks | Review complete dependency bundle before installation. |
| Ironbound-Ars-0.2.0-beta.jar | ironbound_ars | Review complete dependency bundle before installation. |
| irons-spells-epicfight-armor-compat-1.6.2-mc1.20.1-forge.jar | irons_spellbooks_epicfight_armor_compat | Review complete dependency bundle before installation. |
| irons-spells-epicfight-casting-compat-1.20.1-1.0.0.jar | irons_spellbooks_epicfight_casting | Review complete dependency bundle before installation. |
| irons_spellbooks_pufferfish_compat-1.20.1-1.0.0.jar | irons_spellbooks_pufferfish_compat | Review complete dependency bundle before installation. |
| IronsSpellbooks-EpicFight-SummonArsenal-1.4.2-ReliableArsenal.jar | irons_epicfight_summon_fix | Review complete dependency bundle before installation. |
| issrzrlink-0.0.1.jar | issrzrlink | Review complete dependency bundle before installation. |
| minecolonies-mages-v2.3-forge-1.20.1.jar | minecoloniesmages | Review complete dependency bundle before installation. |
| obsidian_arsenal-1.0.5.jar | obsidian_arsenal | Review complete dependency bundle before installation. |
| pufferfish_unofficial_additions-1.20.1-2.2.4-all.jar | pufferfish_unofficial_additions | Review complete dependency bundle before installation. |
| refined_mod-1.20.1-1.1.6.jar | refined_mod | Review complete dependency bundle before installation. |
| stones_irons_bridge_1.20.1_forge_1.0.2.1.jar | stones_irons_bridge | Review complete dependency bundle before installation. |
| traveloptics-6.3.0-1.20.1.jar | traveloptics | Review complete dependency bundle before installation. |
| vampire_spells_addon-forge-1.20.1-0.0.9.jar | vampire_spells_addon | Review complete dependency bundle before installation. |
| VoidManifestations-Forge-1.20.1-7.3.0-MEAL-GROWTH.jar | voidmanifest | Review complete dependency bundle before installation. |
| witchbroomcompat-1.0.1.jar | witchbroomcompat | Review complete dependency bundle before installation. |

## Collected: native API gate

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| advs_spells_arts-1.0.0.a-forge-1.20.1.jar | advs_spells_arts | Original references unavailable current native symbols or needs parse review. |
| aether_chronicles-1.0.1.jar | aether_chronicles | Original references unavailable current native symbols or needs parse review. |
| aether_spellbooks-1.20.1-1.2.0.jar | aether_spellbooks | Original references unavailable current native symbols or needs parse review. |
| apprentice_codex-1.0.0+mc1.20.1.jar | apprenticecodex | Original references unavailable current native symbols or needs parse review. |
| ArcaneManifestation-Forge-1.0.1.jar | arcane_manifestation | Original references unavailable current native symbols or needs parse review. |
| artificers_almanac-1.20.1-1.0.1.jar | artificers_almanac | Original references unavailable current native symbols or needs parse review. |
| artus_arcana-0.6.0.jar | artus_arcana | Original references unavailable current native symbols or needs parse review. |
| cc core sng-1.20.1-3.0.7.jar | myspellsaddon | Original references unavailable current native symbols or needs parse review. |
| cursed_school-1.20.1-1.0.16.jar | cursed_school | Original references unavailable current native symbols or needs parse review. |
| cursespells-1.20.1-1.0.0.jar | cursespells | Original references unavailable current native symbols or needs parse review. |
| dnmmod-1.1.2-1.20.1.jar | dnmmod | Original references unavailable current native symbols or needs parse review. |
| Frozen_Dominion_Spells-forge-1.20.1-1.0.4.jar | frozen_dominion_spells | Original references unavailable current native symbols or needs parse review. |
| GoetyIron-1.20.1-Forge-2.2.jar | goetyiron | Original references unavailable current native symbols or needs parse review. |
| ias_spellbooks-1.1.0-1.20.1.jar | ias_spellbooks | Original references unavailable current native symbols or needs parse review. |
| icy_iron_spell-1.0.1.jar | icy_iron_spell | Original references unavailable current native symbols or needs parse review. |
| immortal_spells-1.2.5.jar | immortal_spells | Original references unavailable current native symbols or needs parse review. |
| irons-nouveau-0.17.22-mc1.20.1-forge.jar | irons_nouveau | Original references unavailable current native symbols or needs parse review. |
| ironsbotany-2.0.1.jar | ironsbotany | Original references unavailable current native symbols or needs parse review. |
| iss_elden_ring-1.0.3.jar | iss_elden_ring | Original references unavailable current native symbols or needs parse review. |
| iss_ponder-forge1.20.1-1.0.3-all.jar | iss_ponder | Original references unavailable current native symbols or needs parse review. |
| overlord_spells-1.20.1-1.5.0.jar | overlord_spells | Original references unavailable current native symbols or needs parse review. |
| power_of_the_void-0.3.4-BETA.jar | power_of_the_void | Original references unavailable current native symbols or needs parse review. |
| rats_and_magic-1.0.7.jar | pandace_ratarcana, pandace_ratlantean | Original references unavailable current native symbols or needs parse review. |
| somakespells-1.0.9-1.20.1-fixaltar.jar | somakespells | Original references unavailable current native symbols or needs parse review. |
| spell_atlas-1.20.1-1.88.0.jar | spell_atlas | Original references unavailable current native symbols or needs parse review. |
| Tensho-Eclipse-Legacy-Forge-1.20.1-3.1.0.jar | tensho | Original references unavailable current native symbols or needs parse review. |
| twilight_spellbooks-1.2.0.jar | twilight_spellbooks | Original references unavailable current native symbols or needs parse review. |
| wangs_spells-halloween_version-1.4.jar | wangs_spells | Original references unavailable current native symbols or needs parse review. |
| war3spells-1.20.1-forge-0.14.11.jar | war3spells | Original references unavailable current native symbols or needs parse review. |
| XzcNoxs-Spell-Extension-Forge-1.20.1-1.0.0.jar | xzcnox_spell_extension | Original references unavailable current native symbols or needs parse review. |

## Collected: optional client/tooling review

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| EFISCompat-FirstPersonFix-1.0.0.jar | efis_firstperson | Support integration rather than new spell/school/book content. |
| emf_compat_iron_spells_1.20.1-2.0.0.jar | emf_compat_iron_spells | Support integration rather than new spell/school/book content. |
| incantation-0.10.6+1.20.1-forge.jar | voicespells | Support integration rather than new spell/school/book content. |
| irons_spells_js-1.20.1-6.5-3.16-r3-release.jar | irons_spells_js | Support integration rather than new spell/school/book content. |
| Irons_Voicebound_Spells-English_Only-0.3.4-all.jar | voicecmd | Support integration rather than new spell/school/book content. |
| miaoModifiesIronspellsArtifacts-1.12.jar | portable_inscription_table | Support integration rather than new spell/school/book content. |
| recolor_tablet-1.3.7+1.20.1.jar | recolor_tablet | Support integration rather than new spell/school/book content. |
| shoulder_surfing_irons_spells_integration-0.0.8-mc1.20.1-forge.jar | shoulder_surfing_irons_spells_integration | Support integration rather than new spell/school/book content. |
| voicecastaddon-1.0.3-1.20.1.jar | voicecastaddon | Support integration rather than new spell/school/book content. |
| warspire-punchy-irons-casting-fix-1.2.2-forge-1.20.1.jar | warspire_punchy_irons_compat | Support integration rather than new spell/school/book content. |

## Collected: progression policy review

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| Arcane_School_Skill_Trees-1.20.1-1.3.2-12schools-forge.jar | custom_magic_schools | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| arcaneascension-1.0.2.jar | arcaneascension | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| beyond-legendary-1.20.1-1.2.2.jar | beyond_legendary | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| craftlevel-1.0.1.jar | craftlevel | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| dynamic_difficulty_k-1.1.0-1.20.1.jar | dynamic_difficulty_k | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| goldcrownissb-1.0.0.jar | goldcrownissb | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| inkchantery-1.3.8.jar | inkchantery | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| iron_att-1.0.0-forge-1.20.1.jar | iron_att | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| irons_easy_scroll_forge-1.0.jar | irons_easyscroll_forge | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| irons_recipe_additions-2.7-forge-1.20.1.jar | irons_recipe_additions | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| irons_restrictions-1.20.1-1.4.0.jar | irons_restrictions | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| irons_spellbooks_tweaks-1.5.0.jar | irons_spellbooks_tweaks | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| isa-1.20.1-1.1.jar | isa | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| no_concentration-1.0.0.jar | no_concentration | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| nomorespellbooks-1.3.0-forge+neoforge1.20.1.jar | nomorespellbooks | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| Skillbound-Origins-Forge-1.20.1-2.1.0.jar | skillbound_origins | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| specs_irons_spellbooks-1.6.10-forge-1.20.1.jar | specs_irons_spellbooks | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| spell-relay-1.20.1-forge-1.0.1.jar | ironautospell | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| spell_combo_system-1.0.5-all.jar | spell_combo_system | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| spellbooks_craft-1.0.1-forge-1.20.1.jar | spellbooks_craft | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| spellranks-1.5.4-1.20.1.jar | spellranks | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| spiritual_revival-1.0.3lhdy.jar | spiritual_revival | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| temponottime-forge-1.20.1-1.4.1.jar | temponottime | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |
| wyse-2.0.0.jar | wyse | Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression. |

## Done: installed original; gameplay pending

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| acolyte-1.20.1-1.0.0.jar | acolyte | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| Arcane-Horizons-Gateway-Test-12.8.1-Registry-Fix.jar | school_equipment_complements | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| Arcane_EssencePlus.jar | arcaneessenceblock | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| arcane_spell_sword-1.0.6.jar | arcane_spell_sword | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| cataclysm_spellbooks-1.2.9-1.20.1-all.jar | cataclysm_spellbooks | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| codinglitchs_sorcery-1.20.1-1.0.0.jar | codinglitchs_sorcery | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| draconic_spells-1.6.jar | draconic_spells | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| eclipse_arcana-1.20.1-1.2.0.jar | eclipse_arcana | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| eldritch_arcana-1.0.0.jar | eldritch_arcana | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| elemental_reactions-1.3.4.jar | elemental_reactions | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| esoteric_spell-1.3.71-all.jar | esoteric_spell | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| grandsigil-1.20.1-forge-1.4.0.jar | grandsigil | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| gtbcs_spell_lib-2.2.0-1.20.1.jar | gtbcs_spell_lib | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| hazennstuff-watered-down-edition-1.0.3.jar | hazennstuff | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| hyper_n_hieis_shenanigans-forge-1.20.1-1.0.1.jar | hyper_n_hieis_shenanigans | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| ice_and_fire_spellbooks-2.3.2-1.20.1.jar | ice_and_fire_spellbooks | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| irons_spellbooks-1.20.1-3.15.0.jar | irons_spellbooks | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| irons_spells_delight-1.1.41.jar | irons_spells_delight | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| irons_spells_enchantments-1.0.6.jar | irons_spells_enchantments | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| magic_team-2.3.1.jar | magic_team | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| magicnpcs-0.9.1.jar | magicnpcs | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| MajoSpellEnchantment-Forge-1.20.1-1.2.0.jar | majospellenchantment | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| mine_and_spells-0.60.jar | mine_and_spells | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| NarutoJutsu-1.20.1-1.3.0.jar | narutojutsu | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| order_quarter_spell-1.0.4.jar | order_quarter_spell | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| pactmagic-1.20.1-forge-1.0.0.jar | pactmagic | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| paladin_spells-1.20.1-1.1.1.jar | paladin_spells | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| sarps_spells-0.0.2-beta.jar | sarps_spells | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| scrollshelf-1.20.1-1.0.5.jar | scrollshelf | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| sevendeadlysins-1.2.0-forge-1.20.1.jar | sevendeadlysins | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| spell_actionbar-1.1.7-forge-1.20.1.jar | spell_actionbar | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| spells_gone_wrong-1.20.1-2.0.2.jar | spells_gone_wrong | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| spirit_mediumship_spell-1.4.1-all.jar | spirit_mediumship_spell | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| summon_guard-1.20.1-forge-1.2.0.jar | summon_guard | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| universal_spell-1.0.4-all.jar | universal_spell | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| wind_spellbooks-1.20.1-1.0.3.jar | wind_spellbooks | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |
| wre-1.0.0-forge-1.20.1.jar | wre | Exact original is selected in the accepted 0.6.0 lock; static native and production startup gates passed. Client, casting, runes and survival balance remain pending. |

## Excluded: advanced tech/guns/industrial economy

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| arcane_mag-1.20.1-1.1.0-hotfix.jar | arcane_mag | Owner explicitly excludes guns and advanced technology; no mixed Monolith carrier import. |
| barrelspell-2.1.jar | barrelspell | Owner explicitly excludes guns and advanced technology; no mixed Monolith carrier import. |
| create_wizardry-1.20.1-0.4.2.jar | create_wizardry | Owner explicitly excludes guns and advanced technology; no mixed Monolith carrier import. |
| irons_epic_spell_slingers-forge-1.0.0.jar | irons_epic_spell_slingers | Owner explicitly excludes guns and advanced technology; no mixed Monolith carrier import. |
| irons_spellbooks_emc-0.2.0+forge-1.20.1.jar | irons_spellbooks_emc | Owner explicitly excludes guns and advanced technology; no mixed Monolith carrier import. |
| Monolith-1.20.1-1.1.0-r23.jar | alexs__aves_and__reate_recipes, ardas_trim_compatibility, bioadd, canonnukes, create_high_pressure, createoplenty, idealpackcore, illagershostility, leashablevillagers, mr_limbo_dimensiondatapack, mr_msm_betterexplosions, musket_fire, newagealexscaves, pack_compatibility_bridge | Owner explicitly excludes guns and advanced technology; no mixed Monolith carrier import. |

## Held: original provenance/download

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| elder_tales-1.5.1.jar | elder_tales | No published original download/hash in reference metadata |

## Held: production/API composition

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| covenant_of_the_seven-1.0.3.jar | covenant_of_the_seven | Held: original 1.0.3 has four missing orb recipe ingredients from Traveloptics, Geomancy Plus and Aeromancy Plus. |
| elemental_synergies-1.0.4-free-trial-edition-without-cs.jar | elemental_synergies | Held: original 1.0.4 requires undeclared FamiliarsLib and Traveloptics attributes. Current complete partner lane has not passed. |
| familiarslib-1.20.1-1.9.jar | familiarslib | Queued support library; held with Elemental Synergies because no selected addon otherwise references it. |

## New: combat framework integration

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| efiscompat-2.6.0.jar | efiscompat | Epic Fight integration is a partner framework choice, not independent Iron spell content. |

## New: optional input integration

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| wynncasting-1.0.1.jar | wynncasting | Casting/input integration needs client keybind review with Iron and the Grimoire; not an extra school/book content provider. |

## New: partner bundle

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| caverns_and_chasms_spellbooks-1.1.1.jar | caverns_and_chasms_spellbooks | Requires a separately selected Caverns and Chasms/Blueprint content bundle; metadata alone does not establish optional partner safety. |
| GoetyIronLink-Forge-1.0.5.jar | goetyironlink | Goety partner progression and current complete original provider combination have not passed. |
| slimes_and_slimebooks-1.0.2.jar | slimes_and_slimebooks | Original description explicitly integrates Splendid Slimes; that partner bundle is not selected/tested. |

## New: partner/acquisition review

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| lla_rings-1.1.0-forge-1.20.1.jar | lla_rings | Confirm ring provider identity, intended acquisition and optional partner behavior before claiming content support. |

## New: relationship review

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| spell_reaction-1.0.9.jar | spell_reaction | Metadata describes a Tetra/Patchouli guide; confirm actual Iron content and partner requirements before classifying it as a spell addon. |

## New: support behavior review

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| irons_spells_mob_type_fix-1.0.0.jar | irons_spells_mob_type_fix_1790741835 | Support fix with minimal description; establish original behavior and overlap with shared compatibility hooks before enabling. |

## Partner integration review

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| ars_extensions-1.2.4.jar | ars_extensions | Optional bridge or partner system, not yet selected as independent Iron content. |
| Blood-Smeltery-1.20.1-1.2.1a.jar | bloodsmeltery | Optional bridge or partner system, not yet selected as independent Iron content. |
| goety-2.5.59.2.jar | goety | Optional bridge or partner system, not yet selected as independent Iron content. |
| GoetyTwilight-1.20.1Forge-1.2.0.jar | goetytwilight | Optional bridge or partner system, not yet selected as independent Iron content. |
| modulargolems-2.7.4.jar | modulargolems | Optional bridge or partner system, not yet selected as independent Iron content. |
| wizard_terra_cuiros-1.4.99.jar | wizard_terra_cuiros | Optional bridge or partner system, not yet selected as independent Iron content. |

## Started: progression review

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| authentic_wizardry-2.0.0.jar | authentic_wizardry | Data-only acquisition changes; reconcile with scroll learning and ritual progression before enabling. |
| irons_spells_balancing-1.0.jar | irons_spells_balancing | Rebalances the central magic system; survival and Grimoire progression must be reviewed first. |
| irons_spells_dynamic_skilltree_1.1.0.jar | irons_spells_dynamic_skilltree | Adds a skill-tree progression route; reconcile with existing rune/scroll progression. |
| ISS_Ambidexterity-1.20.1-1.0.2.jar | ambidexterity | Enables staff attributes in either hand; review dual-staff orb/mana stacking before changing end-game balance. |
| iss_ink_upgrade_recipes-1.1.jar | iss_ink_upgrade_recipes | Changes ink acquisition; preserve intended spell/ritual grind until recipe balance is reviewed. |
| OP_UIS_magic_schools_1.19.2_1.20.1_1.21.1.jar | magic_schools | Changes school definitions/progression; avoid silently replacing native and addon school identities. |
| spellbooks_attributes_reforged-1.0.0-all.jar | spellbooks_attributes_reforged | Attribute rebalance needs stacking tests with Arcane Horizons equipment/orbs. |

## Started: provider composition

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| bielgg_spells-1.5-patchwork.jar | bielgg_spells | Published patchwork original identified; TravelOptics/Roaring integration and complete provider data graph need acceptance. |

## Support library/framework, not content

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| berezka_api_for_irons_spellbooks-1.0.0-forge-1.20.1.jar | berezka_api_for_irons_spellbooks | Retain as a possible dependency; not counted as another themed content addon. |
| chilib-1.4.0-1.20.1.jar | chilib | Retain as a possible dependency; not counted as another themed content addon. |
| efs_iss-1.0.3.jar | efs_iss | Retain as a possible dependency; not counted as another themed content addon. |
| ws_effect_lib-1.4.jar | ws_effect_lib | Retain as a possible dependency; not counted as another themed content addon. |

## Unconfirmed/embedded relationship

| Original/reference archive | Mod IDs | Gate |
|---|---|---|
| simplyenemy-1.0.0.jar | simplyenemy | Inspect embedded/source claim before calling this an Iron content addon. |
