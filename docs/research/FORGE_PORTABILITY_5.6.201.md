# Native upgrade and loot compatibility

The portability fixture now reuses actual native upgrade tests across supported Iron API versions. Its 24 required tests cover native spell containers, live orb discovery, installed counts, exact reagent examples, transactional commissions, real anvil previews and native loot loading. The separate primary content fixture runs 1,830 required tests. Counts describe curated server fixtures, not complete client modpacks.

Older supported Iron versions can register usable orb items while leaving their upgrade definition's container template empty. The reagent adapter first checks the template, then obtains a disposable example through the real registered native UpgradeOrbItem and its setupItem method. It verifies the resulting key against the live native registry. It neither invents items for definitions without a registered reagent nor writes to native registry/cache state. Equipment planning, acquisition routes, upgrade goal progress and commission provenance use the same adapter.

The crypt loot compatibility override retains its Minecraft 1.20.1 table-reference syntax. Its version-specific phylactery reward now uses an optional native-item entry: absent items emit no reward; present items still use the native count function. Unknown IDs survive serialization without becoming air or a substitute reward. Tests load the actual crypt table and round-trip/generate a mixed present/missing reward table through Forge's loader.

Before Gradle starts, the compatibility runner checks the selected Iron and IronsLib jars' declared Forge/Minecraft and mutual dependency ranges with Maven VersionRange. Modern Iron 3.15/3.16 targets require Forge 47.4.0 or later. Forge 47.2.20 remains a historical Iron 3.4 backend target, not a valid modern Iron profile. This preflight does not resolve every addon or Jar-in-Jar dependency.

The release matrix requires fresh source-matched passes on Iron 3.15.0, 3.15.2, 3.15.6 and 3.16.3, using Forge 47.4.0, 47.4.10 and 47.4.28. Full mod minimum remains Iron 3.15.0. Unchanged historical backend evidence is nine isolated tests per 3.4 release; remaining missing modern APIs prevent full historical mod support.

Older Iron jars still contain unrelated upstream trial-chamber loot/recipe references to absent expulsion_ring/wind_charge items. These warnings are recorded, not hidden or presented as repaired by the crypt fix. Third-party jars are unchanged. Full client gameplay, rendering and multiplayer acceptance remain pending. Artwork/storage UI, protocol 88 and schema 3 are unchanged.

## Source-matched verification, November 6, 2026

| Iron | Forge | Fixture | Required tests |
| --- | --- | --- | --- |
| 3.15.0 | 47.4.0 | Native portability | 24/24 |
| 3.15.2 | 47.4.0 | Native portability | 24/24 |
| 3.15.6 / IronsLib 1.1.0 | 47.4.0 | Native portability | 24/24 |
| 3.16.3 / IronsLib 2.2.0 | 47.4.10 | Curated addon content | 1,830/1,830 |
| 3.16.3 / IronsLib 2.2.0 | 47.4.28 | Native portability | 24/24 |

Every result above passed with source hash `67a2a31a4fbed854d874069da53a9713b8ff7bceecbf5d5fca2d6e1487c489f6`. The content report records 501 spells across 21 namespaces. Its import/loadout/synthetic mastery checks do not establish the behavior of every spell's actual effects. Detailed results, native dependency metadata and hashes accompany the tester package.
