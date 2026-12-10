# Disabled-addon restoration ledger

November 19, 2026. **64/77 previously disabled profile copies restored; 13 still pending.** Tracks 47 distinct original crash-quarantined jar names. This count excludes earlier version-routing exclusions and duplicate releases. Restored means installed with an exact-hash matching successful client startup test. Casting, items, multiplayer, and existing-world gameplay are not yet certified.

| Pack | Forge | Active jars | Restored disabled copies | Still pending |
| --- | --- | ---: | ---: | ---: |
| 1 | 47.4.10 | 410 | 7 | 1 |
| 2 | 47.4.28 | 407 | 6 | 1 |
| 3 | 47.4.0 | 349 | 8 | 4 |
| 4 | 47.4.0 | 335 | 8 | 4 |
| 5 | 47.4.0 | 273 | 5 | 1 |
| 6 | 47.2.20 | 251 | 30 | 2 |

## All original disabled archives

| Original archive | Restored in packs | Remaining packs |
| --- | --- | --- |
| `Icarus-Forge-2.14.1.jar` | 1, 2, 3, 4 | None; gameplay pending |
| `Mine_and_Slash-1.20.1-6.4.13.jar` | 1, 2, 3, 4, 5 | None; gameplay pending |
| `Mine_and_lash-Compatibility-1.20.1-1.0.0.jar` | 1, 2, 3, 4, 5 | None; gameplay pending |
| `fantazia-1.5.0-1.20.1.jar` | None | 1, 2, 3, 4, 5, 6 |
| `magic_team-2.3.1.jar` | 1 | None; gameplay pending |
| `temponottime-forge-1.20.1-1.4.1.jar` | 1 | None; gameplay pending |
| `MundoMagis-1.20.1-1.0.2.jar` | 1, 2, 3, 4, 5 | None; gameplay pending |
| `recolor_tablet-1.3.7+1.20.1.jar` | 1 | None; gameplay pending |
| `apprentice_codex-1.0.0+mc1.20.1.jar` | 2 | None; gameplay pending |
| `protego_diabolica-4.0.jar` | 2 | None; gameplay pending |
| `dnmmod-1.1.2-1.20.1.jar` | None | 3, 4 |
| `beyond-legendary-1.20.1-1.2.2.jar` | 3, 4 | None; gameplay pending |
| `rats_and_magic-1.0.7.jar` | None | 3, 4 |
| `aether_chronicles-1.0.1.jar` | 3, 4 | None; gameplay pending |
| `icy_iron_spell-1.0.1.jar` | None | 3, 4 |
| `Anima-1.0.3+Neoforge-1.20.1.jar` | 3, 4, 5, 6 | None; gameplay pending |
| `legendary_spellbooks-1.20.1+forge-0.4.1.jar` | 3, 4 | None; gameplay pending |
| `hazennstuff-watered-down-edition-1.1.2.jar` | 5, 6 | None; gameplay pending |
| `CombatEvolution-2.3.1-Forge-1.20.1.jar` | None | 6 |
| `more-magic-1.1.1-forge-1.20.1.jar` | 6 | None; gameplay pending |
| `Galosphere-1.20.1-1.5.2-Forge.jar` | 6 | None; gameplay pending |
| `magicweapons-by-fox-1.0.0-forge-1.20.1.jar` | 6 | None; gameplay pending |
| `wc3model2mc-1.20.1-forge-1.0.1.jar` | 6 | None; gameplay pending |
| `craftlevel-1.0.1.jar` | 6 | None; gameplay pending |
| `actioncore-1.20.1-forge-1.0.1.jar` | 6 | None; gameplay pending |
| `arcane_mastery-1.0.0.jar` | 6 | None; gameplay pending |
| `azurelib-neo-1.20.1-3.1.20.jar` | 6 | None; gameplay pending |
| `blood_works-2.0.0-forge-1.20.1.jar` | 6 | None; gameplay pending |
| `catalytic_library-1.1.4-1.20.1.jar` | 6 | None; gameplay pending |
| `chilib-1.4.0-1.20.1.jar` | 6 | None; gameplay pending |
| `emberforge-1.4.5.jar` | 6 | None; gameplay pending |
| `grounded_ebwiz-1.0.0.jar` | 6 | None; gameplay pending |
| `incantation-0.10.6+1.20.1-forge.jar` | 6 | None; gameplay pending |
| `irons_recipe_additions-2.7-forge-1.20.1.jar` | 6 | None; gameplay pending |
| `no_concentration-1.0.0.jar` | 6 | None; gameplay pending |
| `radiation_zone_reborn-1.4.1.4-forge-1.20.1.jar` | 6 | None; gameplay pending |
| `samurai_dynasty-0.0.51-1.20.1-forge.jar` | 6 | None; gameplay pending |
| `spellbooks_attributes_reforged-1.0.0-all.jar` | 6 | None; gameplay pending |
| `wd_spellbooks-1.3.2-forge-1.20.1.jar` | 6 | None; gameplay pending |
| `wizardry_require-1.1.0.jar` | 6 | None; gameplay pending |
| `zetta_spells-1.9.0.jar` | 6 | None; gameplay pending |
| `moonlight_magic-1.20.1-1.2.0.jar` | 6 | None; gameplay pending |
| `majobroom-forge-1.20.1-2.0.2.jar` | 6 | None; gameplay pending |
| `paladin_spells-1.20.1-1.1.1.jar` | 6 | None; gameplay pending |
| `kozhin_lib_k-1.1.5-1.20.1.jar` | 6 | None; gameplay pending |
| `makan-2.13.jar` | 6 | None; gameplay pending |
| `scrollshelf-1.20.1-1.0.5.jar` | 6 | None; gameplay pending |

## Repairs and acceptance

- AntiMagic privately namespaces its bundled Icarus models; the Icarus jar is unchanged.
- Old Forge entry-point constructors delegate to the actual mod-loading context. Config and resource-ID calls use the equivalent native API.
- Anima handles the old renderer lookup returning a non-living renderer. Spartan Weaponry config updates are serialized to prevent concurrent trade-list mutation.
- Expanded Combat client setup is queued through Forge enqueueWork so its model property and menu registration run on the main thread instead of mutating shared registries during parallel setup.
- CGM selects its original gun hook when Mine and Slash is absent, and a cooperative strength modifier when present. Both paths passed actual transformed-code checks across the six startup probes; damage gameplay remains pending.
- Pack 6 Wizardry Require uses eight valid empty item-list defaults instead of invalid blank item IDs, avoiding the observed first-load config correction race while preserving armor and casting defaults.
- Legendary Spellbooks and Hazen use older upstream releases where the newer releases require unavailable native Iron APIs. Pack 4 also updates the two moved Legendary Monsters entity targets. These are version-specific restorations, not ports of all newer content.
- Bytecode verification results are recorded in `build/addon-backports/BYTECODE_VERIFICATION.txt`. Native resource-helper behavior: 22 checks. Actual isolated client results are recorded separately.
- The native API scan now checks inherited fields as well as methods/classes. All planned profile artifacts have no reported native Iron linkage gaps; the audit also detects the known historical Icy missing registry field in Packs 3 and 4. Details: `build/addon-backports/RESTORATION_NATIVE_API_WITH_FIELDS.json`.
- Exact tested archive hashes are required by the installation script. Replaced jars and original manifests are backed up per profile; original quarantined jars remain preserved.
- Unresolved groups include conflicting combat/casting/render redirects, duplicate villager POIs, missing historical Iron APIs, and missing compatible dependencies. Their hooks have not been silently disabled to claim success.

Candidate source and per-class changes: `build/addon-backports/CANDIDATES.json`. Installed evidence: `build/addon-backports/INSTALLED_STATUS.json`. Each profile manifest records the successful probe and the original disabled archive replaced.

Upstream release references: [Legendary 0.1.1](https://www.curseforge.com/minecraft/mc-mods/legendary-spellbooks/files/7794068), [Hazen 1.0.3](https://modrinth.com/mod/hazen-n-stuff/version/1.0.3).
