# Pack 1 resource load review — November 18, 2026

The native fresh-world setup screen opens, but content loading is **not clean**. These addon data failures remain compatibility work. Existing saves were not opened or modified.

| Category | Observed error messages |
| --- | ---: |
| recipes | 111 |
| advancements | 21 |
| tags | 43 |
| other json parse messages | 23 |
| other failed load messages | 31 |

Other parse/load categories can overlap; do not add them into a unique asset total.

## Recipe failure namespaces

| Namespace | Recipes |
| --- | ---: |
| bloodsmeltery | 31 |
| dungeons_and_combat | 30 |
| isa | 16 |
| armor_of_remnants | 6 |
| splendid_slimes | 5 |
| create | 4 |
| samurai_dynasty | 4 |
| somakespells | 4 |
| irons_restrictions | 2 |
| spore | 2 |
| theurgy | 2 |
| covenant_of_the_seven | 1 |
| farmers_spell | 1 |
| galosphere | 1 |
| goetytwilight | 1 |
| tempest_almanac | 1 |

## Repair boundaries

- Missing optional dependencies or removed items require version routing, explicit optional conditions or author-supported migrations. Arbitrary substitute ingredients would change progression.
- Galosphere and Elden Ring advancement schema differences need narrow 1.20.1 conversions that preserve tags versus exact item predicates.
- The two Create/Galosphere cooking migrations already have native RecipeManager checks; this does not repair every other stale silver reference.
- Missing serializers, invalid loot/function JSON and missing registry objects must remain reported until their actual native reload passes. Suppressing logs is not a repair.

Evidence: `build\production-client-probes\pack-1-1795012955461432200/RESULT.json`; exact messages: `build/current-compatibility-review/PACK1_RESOURCE_LOAD_FAILURES.json`.
