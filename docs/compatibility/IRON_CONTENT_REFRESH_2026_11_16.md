# Forge 1.20.1 Iron content refresh

This scan prioritizes Iron-native spells, schools, upgrade orbs and spellbooks. It preserves one Arcane Horizons product across six compatibility environments. Research and downloaded archives are not automatic compatibility certification.

The fresh Modrinth census found 88 related projects with Forge 1.20.1 files. This includes utilities and integrations, not 88 new spell-content mods. Local matching uses archive metadata as well as filenames. Evidence is in `build/addon-discovery-2026-11-16`.

Official Forge Maven metadata lists 138 published 1.20.1 builds, from 47.0.0 through 47.4.29. The coverage report checks 1,656 declared version ranges across five local Iron releases and seven staged addon releases. These are metadata checks, not 138 tested clients. An addon's broad Forge range does not establish compatibility with every Iron API release.

| Exact staged release | Relevant content | Current route / blocker |
| --- | --- | --- |
| Order Quarter Spell 1.0.3 | Temporal school, spells, native book, upgrade orb | Pack-3 startup and Grimoire catalog eligibility passed; Tensho coexistence in packs 1–2 still needs repair |
| Unholyhexcraft 1.2.0 | Unholy school, spells, native book, upgrade orb; Goety integration | Resolve actual selected GeckoLib dependency before trial |
| Universal Spell 1.0.6 | Utility spells and interactions | Isolated pack-2 title-screen startup and live registry capture passed; gameplay pending |
| BielGG Spells 1.7-2-Hotfix | Spells, school declarations, books and orbs | Static review permits packs 1–4; runtime trial pending |
| Elder Tales 1.8.9 | Additional spells | Static review permits packs 1–3; runtime trial pending |
| Unraveling the Spells 1.3.0b | Spell learning/progression integration | 18 Minecraft API findings; needs repair or compatible historical release |
| Dark Doppelganger 10.0.0 | Additional spells | 14 Minecraft API findings plus dependency selection review |

Trial preparation rejects Minecraft API findings, mismatched source/product hashes and duplicate retained classes. It replaces archives by mod ID only in an isolated profile copy. The seven downloads have local SHA-256/SHA-512 identities. Four Modrinth downloads also match supplied author hashes; CurseForge CDN downloads have no independently supplied hash in this evidence set.

The probe-only observer can capture actual selected mod versions, global school/spell/item registry keys and native spellbook item identities. Archive subclasses or language keys are not counted as registered spells. World-specific upgrade-orb datapack behavior, casts, mastery, acquisition, learning rules and multiplayer still require gameplay tests.

Universal Spell 1.0.6 passed pack-2 startup in 363 seconds using the 5.6.209-dev candidate. Native registries contain 41 spells, two items, no new school and no native spellbook for its namespace. This differs from the static class count, demonstrating why subclasses must not be presented as registered spell counts. The probe inventory is frozen and hash-verified. No active addon was installed or replaced. See `CONTENT_RUNTIME_TRIALS.json` for the exact product, addon and probe inputs.

Order Quarter 1.0.3 passed pack-3 startup in 334 seconds with the same modern product candidate and Iron 3.15.6. Actual registries contain 23 spells, one `order_quarter_spell:order_quarter` school, six items and one native spellbook (`time_tome`). The product's real `GrimoireCatalog.listed` predicate accepts all 23 new spells under the tested catalog policy. The upgrade-orb item is registered; world-specific orb application is not certified by this title-screen test. Evidence: `pack-3-1794851902271840100/AH_RUNTIME_REGISTRY_CENSUS.json` under production probes.

## Author sources

- [Order Quarter Spell](https://www.curseforge.com/minecraft/mc-mods/oqs-order-quarter-spell-irons-spells-addon/files/9631469)
- [Unholyhexcraft](https://www.curseforge.com/minecraft/mc-mods/unholyhexcraft/files/9622608)
- [Universal Spell](https://www.curseforge.com/minecraft/mc-mods/us-universal-spell-irons-spells-addon/files/9622827)
- Exact Modrinth version URLs and hashes for the other four releases are stored in `CONTENT_REFRESH_CANDIDATES.json`.
- [Official Forge Maven metadata](https://maven.minecraftforge.net/net/minecraftforge/forge/maven-metadata.xml)

No claim is made that every published addon has been found, every old release works, or all six full packs are ready. Installed product version remains 5.6.206-dev; the isolated trials use 5.6.209-dev.

## Recorded runtime failures

The combined Order Quarter / Universal trial failed in 49 seconds, before registry capture. Mixin reported that `TemporalServerWorldTickMixin.orderQuarter$pauseScheduledTicks` lost its required injection to `tensho.common.mixins.json:RewindWorldTickMixin.tensho$freezeScheduledSrg`. Raising priority or suppressing the required check would discard one mod's time policy; neither is accepted as a compatibility fix. A cooperative scheduled-tick bridge needs separate implementation and behavior tests. Universal is tested independently to avoid assigning this failure to both addons.

An archive scan found Tensho 3.1.0 in packs 1 and 2 only. Pack 3 has Iron 3.15.6, passes the new addon's static native review, and has no Tensho. A separate pack-3 Order Quarter trial is prepared without changing or removing existing mods. This tests an alternate supported combination; it does not resolve the pack-1/2 coexistence defect.

Full original-casting-addon testing also exposed a world-selection resource failure in pack 1. Create 6.0.8 contains two cooking recipes whose result is missing `galosphere:silver_ingot`; Galosphere Spellbooks 1.1.3 also references it in an item tag. The three resource paths and original JSON are retained in `GALOSPHERE_MISSING_ITEM_RESOURCES.json`. This is a repair target, not grounds to silently delete a mod or fabricate an item.

Galosphere 1.5.2's own `MappingEvents.itemRemapping` explicitly maps `silver_ingot` to `GItems.PALLADIUM_INGOT` and `raw_silver` to `GItems.RAW_PALLADIUM`. Native recipe resources also use `galosphere:palladium_ingot`. A future conditional resource bridge can use this author-defined migration when the old item is absent and the replacement exists; no bridge is claimed installed yet.
