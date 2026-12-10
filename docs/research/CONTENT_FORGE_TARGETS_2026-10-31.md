# Iron content compatibility test targets ? 2026-10-31

Priority: native Iron spells, schools, orbs, spellbooks, equipment and other magic content usable by the Master Grimoire. Libraries and non-content integrations matter when required by those providers.

## Local profiles

Read-only scan found 418 active jars in Magic Play Test. Magic Play Test 2?6 contain zero active mod jars; their CurseForge metadata currently selects Forge 47.4.28. No profile Forge settings were changed by this scan.

| Profile | Recommended target | Purpose / status |
| --- | --- | --- |
| Magic Play Test | Forge 47.4.10 / Iron 3.16.3 / IronsLib 2.2.0 | Primary current-content cohort. Preserve the chosen Covenant 1.0.3. Existing duplicate/missing/bridge constraints still need separate resolution. |
| Magic Play Test 2 | Forge 47.4.28 / Iron 3.16.3 / IronsLib 2.2.0 | Newer Forge validation. Artus Arcana 0.6.0 requires exactly 47.4.10 and cannot be included unchanged. Current release runtime acceptance on 47.4.28 is pending. |
| Magic Play Test 3 | Forge 47.4.0 / Iron 3.15.6 / IronsLib 1.1.0 | Older current-API cohort. Choose addon releases whose Iron and Forge ranges permit these versions. Prior core checks passed; arbitrary addon combinations remain untested. |
| Magic Play Test 4 | Forge 47.4.0 / Iron 3.15.0 / no IronsLib required | Earliest currently supported Iron API release. Newer addons requiring 3.16 cannot be used unchanged. |
| Magic Play Test 5 | Forge 47.4.0 / Iron 3.4.0.11 / Caelus | Historical API-family backport target. Full Arcane Horizons does not yet support this Iron family. |
| Magic Play Test 6 | Forge 47.2.20 / Iron 3.4.0 / Caelus | Earlier Forge and historical container API target. Only the isolated container backend is verified here; the full mod is not certified. |

The five empty packs are proposed targets, not populated or validated modpacks. Do not copy every current addon jar into them: select native addon/library versions whose complete constraints match each cohort.

## What the declarations show

Of 156 top-level Iron-dependent addon candidates (excluding Iron itself and Arcane Horizons), 81 declare Forge [47,), 24 declare [47.4.0,), six [47.4,), and nine declare ranges beginning at 47.4.10 including one exact [47.4.10] requirement. Other constraints are in CONTENT_FORGE_COHORTS.json/CSV.

At Iron 3.16.3, Forge 47.4.10 is permitted by the declared Forge/Iron ranges of all 156 candidates; 47.4.28 by 155; and 47.4.0 by 146. These are range intersections, not proof that their APIs, mixins, dependencies, effects or progression work together. Some candidates are libraries or integrations, and static spell references are not counts of actual registered spells.

The underlying checks use Maven VersionRange semantics, verified native Iron metadata and the installed addon versions. Other dependencies and nested library selection require the separate full-pack preflight. Runtime and client/multiplayer tests remain necessary.

Official Forge lists 47.4.28 as current latest/recommended for 1.20.1: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html . That alone does not override an addon's exact Forge requirement.

## Next content-validation batch

Geomancy Plus 2.0.0 with Mowzie's Mobs 1.8.2 and GTBC SpellLib 2.2.0; Ashen Grimoire 0.3.1 with Occultism 1.158.0, Modonomicon 1.79.3 and SmartBrainLib 1.15; Hazen 'N Stuff watered-down 1.1.2; Elemental Synergies without-CS 1.0.4 with Familiars Lib 1.9. Their installed metadata is retained in content-priority-195.json.

Elemental Synergies does not declare Familiars Lib in its mods.toml but references its attribute registry during common setup. The missing-library fixture failure was retained and is not counted as a passing test. No foreign jars or dependency metadata were patched.
