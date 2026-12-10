# Compatibility expansion: Forge 1.20.1 and addon versions

Main runtime remains Minecraft 1.20.1 / Forge 47.4.10. Goal: support the widest tested set of Forge 47.x and native Iron addon releases, including supported upgrades/downgrades. Neither an open dependency range nor registering a spell establishes complete compatibility. Existing build 5.6.192 remains installed; this pass adds research and development preflight tools, not a new gameplay release.

## Candidate priorities and connections to our systems

| Priority | Mod | What it strengthens | Local status / next acceptance requirement |
| --- | --- | --- | --- |
| 1 | [Iron's Spells More Interaction](https://www.curseforge.com/minecraft/mc-mods/irons-spells-more-interaction) | Apotheosis school gems and sound-related equipment integrations across several addons; useful for Appraisal, Comparison and Upgrade Planning | Not found in the 418-jar census. Author lists Forge 1.20.1 1.4.2. Check exact gem/echo APIs, socket effects, transaction valuation and optional dependencies in an isolated fixture before installation. |
| 2 | [ScrollShelf](https://www.curseforge.com/minecraft/mc-mods/scrollshelf) | Real scroll storage grouped by spell and level; useful terminal organization and acquisition reference | Installed 1.0.5, Forge 1.20.1. Any storage access must use actual item handlers and preserve exact scroll levels/NBT, ownership and atomic transfers. No direct shelf transfer adapter is claimed. |
| 3 | Iron Rune Forging | Native three-rune gear enchantment and collection progression; useful Upgrade Planning and Appraisal | Installed 1.C. Local author metadata: Bleaktorium; Iron >=1.20.1-3.16.0 and GeckoLib >=4.4. Public exact project URL was not verified; do not link a guessed page. Inspect native rune provenance/capacity before numerical previews. |
| 4 | [Geomancy Plus](https://www.curseforge.com/minecraft/mc-mods/gtbcs-geomancy-plus) | Geo school, spells and equipment; extends Archive, mastery and equipment routes | Installed 2.0.0 for 1.20.1. Author requires Mowzie's Mobs and GTBC SpellLib. Native effect/learning gate tests remain separate from generic registry visibility. |
| 5 | [Elemental Synergies](https://www.curseforge.com/minecraft/mc-mods/elemental-synergies/files/all) | Hybrid-school equipment for build comparison and planning | Installed Forge Watered Down Edition 1.0.4 without-CS. Match the exact with/without Cataclysm Spellbooks variant; newer NeoForge content is not evidence for this version. |
| 6 | [Hazen 'N Stuff](https://www.curseforge.com/minecraft/mc-mods/hazen-n-stuff/files/all?page=1) | Armor, Curios, weapons and staves; equipment targets, appraisal and acquisition routes | Installed Forge Watered Down Edition 1.1.2. [Official wiki](https://hazennstuff.wiki.gg/) warns the Forge backport lacks some documented features. Inspect the actual installed item classes/attributes. |
| 7 | [Spellranks](https://www.curseforge.com/minecraft/mc-mods/spellranks-lotm-irons-spells-addon) | Native rank/path progression, exploration requirements and quest connections; research goals and trial guidance | Installed 1.5.4 for Forge 1.20.1. Native requirements include T.O Magic and FTB Quests. Read native progress; do not grant or reinterpret native ranks as our mastery. |
| 8 | [Ars 'n Spells](https://github.com/otectus/ars-n-spells) | Cross-casting, mana routing and progression connections | Installed 3.3.7. Current exact metadata rejects present Covenant 1.0.3; see conflicts below. Upstream documentation has moved beyond installed 3.3.7, so newer features must not be attributed to the local jar. |
| 9 | Iron & Nouveau / Ars Conflux | Composable spell/glyph integrations and shared cross-mod APIs; possible future acquisition/build adapters | Installed Iron & Nouveau 0.17.22 and Conflux 0.1.27. Exact local Iron & Nouveau requirements: Iron [1.20.1-3.16.3,1.20.1-4), Conflux [0.1.25,0.2), Ars [4.12.7,5), Forge [47.4.0,48). Multiple cross-casting bridges require one authoritative cost route. |
| 10 | [Goety Iron](https://www.curseforge.com/minecraft/mc-mods/goety-iron/files/7141296) | Native servant/summon content; useful bestiary and research observations | Installed Forge 2.2; the linked historical file is 1.1.1 and the project lists current Forge 2.2. Exact local APIs still need testing. Preserve native ownership, summon lifetime and costs; NPC actions cannot automatically become player mastery. |
| 11 | [Magic NPCs](https://github.com/otectus/magic-npcs) | Datapack-defined NPC spell pools; useful encounter/training references | Installed 0.9.1. Local metadata allows optional Iron [1.20.1-3.15.0,1.20.1-3.17.0). Preserve caster identity and native actors; external NPC casts are not player progression evidence. |
| 12 | [Elemental Reactions project](https://www.curseforge.com/minecraft/mc-mods/elemental-reactions-iss-addon) | Genuine aura/reaction events could enrich Notebook and observed bestiary | Local elemental_reactions 1.3.4 identifies author Skuppens; web project identifies ratbound and lists 1.1.1. Identity/release lineage unverified. Do not assume their APIs or claims are interchangeable. |

Additional installed local candidate: Ashen Grimoire 0.3.1 declares an Occult school and requires Occultism >=1.150.0 and Iron >=1.20.1-3.15.0. This can extend spirit-related research and Archive content, but the public project URL was not verified and its effects/ritual progression remain untested in our expanded fixture.

[Iron's own documentation](https://github.com/iron431/Irons-Spellbooks-Docs/blob/main/index.md) already describes JEI/JEED, Apotheosis, Tetra, Better Combat and Patchouli support. Prefer their native routes/interfaces to duplicate recipe or attribute assumptions.

Excluded from current target: [Reliquified Iron's Spells](https://www.curseforge.com/minecraft/mc-mods/reliquified-irons-spells-n-spellbooks) currently lists NeoForge 1.21.1, so it is a future-port reference, not a Forge 1.20.1 candidate. Previously identified Discerning the Eldritch and ManaMoreMore have the same loader/version boundary. No foreign jar was newly installed or modified by this research pass.

## Upgrade/downgrade policy

1. Discover native registered spell/school/orb IDs and native spell containers rather than hardcoding an addon release's item list.
2. Keep private-system adapters separate and version-specific. Audit method signatures, return semantics and mutation behavior before expanding an adapter's supported releases. A changed version number alone is not enough.
3. Test supported older/current versions in isolated fresh fixtures. Check absence, reload, client/server class loading, normal casts, owned actors, imports, levels, gear, orbs, recipe costs and save retention. Run Forge/addon combinations rather than a Forge-only matrix.
4. Preserve provider research, mana, cooldown and acquisition rules. Multiple mana/casting bridges must not double-charge or grant bypasses.
5. Treat missing-provider item/spell data retention as an acceptance requirement: unknown data should remain dormant and recoverable when the provider returns. This is a requirement to verify per migration, not a claim that every foreign downgrade already works.
6. Record exact jar hashes and supported feature scopes. Distinguish registry recognition, inspected API adapter, passing automated fixture and live gameplay acceptance.
7. Our adapters cannot override another mod's declared Forge/dependency constraints. An older runtime may need a coordinated set of older addons, not just an older Forge binary.

## New read-only version preflight

Implemented `tools/check_pack_versions.py` with a tiny Java helper using Maven's actual VersionRange/DefaultArtifactVersion rules. It reads top-level Forge metadata, declared nested archives and manifest versions; it never loads foreign mod code or edits a jar. It reports installed optional dependencies outside their allowed range as well as missing required mods and duplicate top-level IDs. Nested versions that need Forge negotiation remain unresolved instead of being guessed.

Example (run from recovered_project):

```powershell
python tools/check_pack_versions.py --pack '..\..\..\magic play test\mods' --forge 47.4.10 --out build/compatibility-preflight/forge-47.4.10.json
python tools/test_check_pack_versions.py
```

Requires Java 17+ and the locally cached Maven artifact/commons-lang3 libraries. Eight tool regressions passed: Maven boundary/qualifier/union semantics, present optional mismatch, absent optional, required missing/duplicate ID, nested ambiguity, side filtering, manifest/nested parsing and unresolved-version handling. This is metadata preflight only, not a complete Forge Jar-in-Jar solver or API/effect compatibility test.

### Current full-pack findings

Scanned 418 active top-level jars; checked 1,314 dependency version relations. On Forge 47.4.10: 10 declared conflicts, 132 unresolved version checks and two metadata-encoding warnings. The unresolved checks are mostly multiple nested library candidates, not 132 confirmed incompatibilities. See JSON reports for exact evidence.

Newly detected beyond the earlier ID-only census:

- Ars 'n Spells 3.3.7 declares optional Covenant >=2.2.6. Optional means it can be absent; if installed, its version must still match. User-selected Covenant 1.0.3 is present and rejected by that declared range. Preserve the selected Covenant version; use a matching bridge release/profile or a verified upstream change. No silent replacement.
- Goety & Nouveau 0.1.7 requires Ars Conflux [0.1.45,0.2), but the installed Conflux is 0.1.27. A coordinated bridge/library update needs validation with installed Iron & Nouveau.
- Artus Arcana 0.6.0 declares exactly Forge [47.4.10]. The full 418-jar pack therefore has one extra conflict on 47.4.23. Our earlier 47.4.23 test passed only the documented smaller native integration runtime, which did not include Artus Arcana.
- Existing duplicate Ars Extensions versions and seven missing required-ID relations remain recorded.

Preflight comparison: Forge 47.4.0 has 21 declared conflicts; 47.4.10 has 10; 47.4.23 has 11. These counts concern this exact pack, not general support for our jar. The previously passing 1,803-test runtime on 47.4.10 and 47.4.23 is unchanged. Production 5.6.192 and all player worlds remain unchanged by the development tooling.

Suggested next integration batch: More Interaction gems/echoes, Rune Forging appraisal, ScrollShelf item access, Geomancy native gates/effects, and hybrid equipment from Hazen/Elemental Synergies. These connect existing book systems before adding another independent progression system.
