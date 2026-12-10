# Current Iron's Spells Addon Survey — 2026-10-15

Scope: public projects that currently advertise Minecraft 1.20.1 Forge support and add spells, schools, spellbooks, upgrade orbs/progression, equipment, or meaningful spell-acquisition/world sources. Primary CurseForge/Modrinth project and file pages were checked against the jars in the local `magic test/mods` directory. This is a discovery and integration-planning document, not an instruction to redistribute or copy another project's code/assets.

## Executive findings

- The local profile already has excellent registry breadth: Iron's Spells 3.16.3, Magic From the East, Wind's Spellbooks, Iron's Botany, Alex's Caves: Spellbooks, Iotic Spellbooks, T.O Magic 'n Extras, and An Assortment of Spells.
- Most conventional addons need **no hardcoded spell list**. If they register `AbstractSpell`, school, item, entity, recipe, and loot content normally, Arcane Horizons' registry/provider discovery should index them dynamically.
- Dedicated adapters are justified for non-registry progression state: corruption, domains/clashes, alternate mana, learned-spell casting, spellbook rarity/covers, rank/orb paths, owner-bound inventories, and custom crafting/reinforcement systems.
- The highest-value newly discovered 1.20.1 candidates are **Esoteric Spells 1.3.71**, **Arcane Manifestations 1.0.1**, **Cursed School 1.0.16**, **Universal Spell 1.0.4**, **Iron's Spell's Enchantments 1.0.6**, and **Moyan's Superior Sorcery 1.0.0**. They are not installed locally.
- The installed `ironsbotany-2.0.1.jar` trails the published 2.1.0 release. Verify its changelog/dependencies before updating. The locally installed Alex's Caves Spellbooks says 1.2.0 while the public page surfaced 1.1.2; do not downgrade based on the page index alone.

## Installed content providers

| Project / likely mod ID | Current 1.20.1 build found | Content | Local status | Arcane Horizons opportunity | Support assessment |
|---|---:|---|---|---|---|
| [Iron's Spells 'n Spellbooks](https://www.curseforge.com/minecraft/mc-mods/irons-spells-n-spellbooks) / `irons_spellbooks` | 3.16.3, Forge | Core schools, spells, spellbooks, scroll/ink/upgrade-orb progression, equipment, structures and mobs | Installed 3.16.3 | Canonical registry source; retain dynamic indexing and provenance | High confidence |
| [Magic From the East](https://www.curseforge.com/minecraft/mc-mods/magic-from-the-east) / likely `iss_magicfromtheeast` | 1.1.3, Forge | Symmetry and Spirit-related schools/spells, summons, weapons, armor, materials, possible future world systems | Installed 1.1.3 | Schools/spells/items should be automatic; tag summons and future bosses as Field Notes sources | High confidence; dynamic first |
| [Wind's Spellbooks](https://www.curseforge.com/minecraft/mc-mods/winds-spellbooks-irons-spells-n-spellbooks-addon) / likely `wind_spellbooks` | 1.0.3, Forge | Wind school, spells and related content | Installed 1.0.3 | Automatic school/spell/provenance support; generate Wind research objectives | High confidence; dynamic |
| [Iron's Botany](https://www.curseforge.com/minecraft/mc-mods/irons-botany) / `ironsbotany` | 2.1.0, Forge | Botany school, spells, armor, Botania mana bridge, guidebook and progression items | Installed 2.0.1 (update available) | Registry content automatic; adapter should explain Botania mana payment and botanical research sources without double charging | High confidence; custom resource adapter valuable |
| [Alex's Caves: Spellbooks](https://www.curseforge.com/minecraft/mc-mods/alexs-caves-spellbooks) / likely `alexscaves_spellbooks` | Public index shows 1.1.2 | Two armor sets, two summons, cave integration and compatibility patches | Installed jar says 1.2.0 | Automatic spells/equipment; biome/source provenance and cave Field Research are valuable | High confidence; dynamic plus world-source adapter |
| [Iotic Spellbooks](https://www.curseforge.com/minecraft/mc-mods/ioticspellbooks) / `ioticspellbooks` | 1.1.0, Forge | Hex Casting ↔ Iron's Spells interoperability | Installed 1.1.0 | Detect dual-resource/casting rules and expose them in Compatibility Observatory | High confidence; custom interop explanation |
| [T.O Magic 'n Extras](https://www.curseforge.com/minecraft/mc-mods/to-tweaks-irons-spells) / `traveloptics` | 6.3.0, Forge | Large spell/equipment/boss integration for Cataclysm, Alex's Caves and others | Installed 6.3.0 | Existing registry discovery should index content; custom adapter needed for boss/source provenance and version-conflict diagnostics | High confidence; mixed |
| [An Assortment of Spells](https://www.curseforge.com/minecraft/mc-mods/an-assortment-of-spells) / likely `sarps_spells` | 0.0.2-beta, Forge | Work-in-progress spell set | Installed 0.0.2-beta | Pure dynamic spell/provider indexing; mark beta provider health | High confidence; dynamic |

## Missing, current 1.20.1 additions

| Project / likely mod ID | Current build | What it adds | Integration recommendation | Confidence |
|---|---:|---|---|---|
| [Esoteric Spells](https://www.curseforge.com/minecraft/mc-mods/es-esoteric-spells-irons-spells-addon/files/all) / likely `esoteric_spell` | 1.3.71, Forge, Oct 13 2026 | Esoteric school, offensive/defensive/spellblade magic, warlocks, trials, accessories, friendly dimension | Dynamic spells/school/items; dedicated trials, dimension and world-source Field Notes adapter | High |
| [Arcane Manifestations](https://www.curseforge.com/minecraft/mc-mods/irons-spells-addon-arcane-manifestations) | 1.0.1, Forge, Oct 7 2026 | 20 school domains, mana clashes, boss encounters, invasions and barriers; advertises support for installed MFE/Wind and other addons | Must avoid duplicate domains/encounters. Read its public/configured school/boss data where possible; Observatory should declare it authoritative for domain clashes | High |
| [Cursed School](https://www.curseforge.com/minecraft/mc-mods/cursed-school-irons-spells-n-spellbooks-addon/files/all) / likely `cursed_school` | 1.0.16, Forge, Sep 18 2026 | Cursed school, 35 spells, gear, wraith, permanent 0–1000 Corruption progression | Dynamic content plus dedicated corruption snapshot, corruption requirements, risk text and Field Notes exclusion/interop | High |
| [[US] Universal Spell](https://www.curseforge.com/minecraft/mc-mods/us-universal-spell-irons-spells-addon/files/all) / likely `universal_spell` | 1.0.4, Forge, Jul 16 2026 | Utility spells | Dynamic indexing is likely sufficient; inspect namespaces after installation | High |
| [[ISE] Iron's Spell's Enchantments](https://www.curseforge.com/minecraft/mc-mods/irons-spells-enchantments-irons-spells-addon/files/all) / likely `irons_spells_enchantments` | 1.0.6, Forge, Sep 22 2026 | Configurable enchantments granting Iron's spell attributes | Index enchantments/equipment effects in Relic Ledger; no spell adapter expected | High |
| [Moyan's Superior Sorcery](https://www.curseforge.com/minecraft/mc-mods/moyans-superior-sorcery) | 1.0.0, Forge, Oct 11 2026 | New high-tier spells across base schools and Ascension Ink unlocking | Dynamic spells/items; dedicated Ascension Ink acquisition/requirement provenance if registry recipes/loot are insufficient | Medium-high; very new |
| [Cataclysm: Spellbooks](https://www.curseforge.com/minecraft/mc-mods/cataclysm-spellbooks/files/all) / likely `cataclysm_spellbooks` | 1.2.9, Forge, Feb 27 2026 | Cataclysm spells, gear, mobs/integration | Dynamic magic; boss-drop provenance and conflict diagnostics with T.O are important | High |
| [GTBC's Geomancy Plus](https://www.curseforge.com/minecraft/mc-mods/gtbcs-geomancy-plus) / likely `geomancy_plus` | 2.0.0, Forge, Feb 5 2026 | Geo school, earth magic, equipment, Mowzie's Mobs-inspired spells | Dynamic school/spells; Mowzie boss/source mapping adapter | High |
| [Legendary Spellbooks](https://www.curseforge.com/minecraft/mc-mods/legendary-spellbooks/files/all) / likely `legendary_spellbooks` | 0.4.1 beta, Forge, Aug 18 2026 | Legendary Monsters compatibility, new magic content/spellbooks | Dynamic index; map Legendary Monsters encounters and drops to Field Notes | High |
| [RefinedRain's Spells](https://www.curseforge.com/minecraft/mc-mods/refinedrains-spells/files/all) / likely `refined_mod` | 1.1.6, Forge, Jul 14 2026 | Expanded/reworked spell set, optional Alex's Caves build | Dynamic spell discovery. Observatory must detect which mutually exclusive jar variant is installed | High |
| [No More Spellbooks](https://www.curseforge.com/minecraft/mc-mods/no-more-spellsbook-irons-spells-addon/files/all) / likely `nomorespellbooks` | 1.3.0, Forge/NeoForge, Jul 31 2026 | Learn from scrolls and cast without spellbooks | Dedicated acquisition/loadout adapter essential; do not claim a book is required when this provider is active | High |
| [Fundamental Principles](https://www.curseforge.com/minecraft/mc-mods/fundamental-principles) | current 1.20.1 project page | Spellbook rarity/levels, covers, inscription restrictions, slot upgrades, new caster mobs | Dedicated book progression and requirement adapter; dynamic spell indexing alone is insufficient | Medium-high; exact file/version needs recheck |
| [Spellranks](https://www.curseforge.com/minecraft/mc-mods/spellranks-lotm-irons-spells-addon) / likely `spellranks` | 1.5.4, Forge, Feb 5 2026 | Rank paths, potions, world exploration, Domain/Eldritch Upgrade Orbs and Echo Curios | Dedicated rank/orb progression snapshot and ownership policy; Index should show its prerequisites without replacing them | High |
| [Covenant of the Seven](https://www.curseforge.com/minecraft/mc-mods/covenant-of-the-seven) | 1.0.3, Forge, Mar 13 2026 | Seven ring paths, unique mana systems, owner-bound conceptual inventory/items | Dynamic items plus adapter for ownership, conceptual inventory and alternate resources | High |
| [Sanctified Legacy](https://www.curseforge.com/minecraft/mc-mods/sanctified-legacy) | 2.2.6-hotfix, Forge, Mar 27 2026 | Iron's Spells integration with Blood Magic, Nature's Aura and Enigmatic Legacy | Maintenance-only/deprecated. Support if detected, but prefer Covenant for new packs; show alternate Life Essence casting clearly | High |
| [Osmium's Magic](https://www.curseforge.com/minecraft/mc-mods/osmiums-magic-irons-spells-n-spellbooks-addon) / likely `osmiumsmagic` | 1.0.5, Forge, Apr 19 2026 | Ring reinforcement/synthesis and curse magic | Dynamic spell/item index; adapter for reinforcement tiers and synthesis provenance | High |
| [Wizards Help!](https://www.curseforge.com/minecraft/mc-mods/wizards-help-irons-spells-n-spellbooks-addon/files/all) / likely `wizardshelp` | 1.2.1, Forge, Feb 12 2026 | Friendly wizard summons | Dynamic spells/entities; identify summons as controllable allies and research observations | High |
| [IMA](https://modrinth.com/mod/ima) | 1.20–1.20.1 Forge release | Party-support spells | Dynamic indexing should cover it; add support-role facets if spell metadata permits | High project compatibility; exact latest version not surfaced |
| [Iron's Spells: Incantation](https://www.curseforge.com/minecraft/mc-mods/irons-spells-incantation) | 1.20.1 Forge supported | Voice casting and automatically discovered addon spell names | Compatibility/diagnostics only; do not duplicate voice casting. Our normalized display names can improve aliases | High |
| [ArcaneMag](https://www.curseforge.com/minecraft/mc-mods/arcanemag/files/all) / likely `arcane_mag` | 1.1.0-hotfix, Forge, Aug 23 2026 | TaCZ guns trigger Iron's spells | Dedicated casting-source provenance; spell registry remains dynamic | High |

## Projects excluded from the 1.20.1 build target

- **Monsters & Spellbooks** is currently NeoForge 1.21.1 only and explicitly says there will be no 1.20 port. It should not be added to the 1.20.1 compatibility manifest.
- **Magic School Choice** is currently NeoForge 1.21.1 only. Its specialization concept is relevant research, but not a current 1.20.1 dependency target.
- **Reliquified Iron's Spells** is currently NeoForge 1.21.1 only.

## Implementation priority

1. Preserve universal registry scans for schools, spells, items, entities, recipes, loot tables and provider namespaces. This immediately covers most addons above without compile-time dependencies.
2. Add a generic `ExternalProgressionFacet` interface to the Compatibility Observatory: resource/currency, rank, risk, learned/locked state, acquisition hint, authoritative owner and health. Reflection adapters can populate it only when a mod is present.
3. First dedicated adapters: Cursed Corruption, Arcane Manifestation domains, No More Spellbooks learned casting, Fundamental Principles book rarity, Spellranks rank/orb state.
4. Add world-source mappings for Esoteric trials/dimension, Cataclysm bosses, Legendary Monsters, Mowzie's Mobs, Alex's Caves and T.O bosses. Never spawn duplicate objectives around another addon-owned active encounter.
5. Add Relic Ledger facets for ISE enchantments, Osmium reinforcement/synthesis, Covenant ownership and Iron's Botany mana linkage.
6. Treat metadata unavailable through stable APIs as optional/read-only. Fail closed with an honest “provider does not expose this detail,” not guessed requirements.

## Update cautions observed

- Iron's Spells 3.16 introduced API changes that required specific Iron's Botany builds; version-aware health checks are necessary.
- T.O Magic 'n Extras has known compatibility sensitivity around newer Cataclysm/Lionfish releases. Observatory diagnostics should report exact installed versions rather than claiming blanket compatibility.
- RefinedRain's Spells publishes mutually exclusive Alex's Caves/no-Alex's-Caves variants.
- New projects such as Moyan's Superior Sorcery and Cursed School are moving quickly. Prefer registries/tags/public APIs over class-name reflection where possible.

## Confidence note

## Inventory delta and new-project scan — 2026-10-15

This second pass checked both real directories before recommending anything:

- `magic test/mods`: 31 jars; this is the smaller development inventory.
- `magic play test/mods`: 101 jars; this is the authoritative broad integration profile.

The earlier “missing” table was based on the smaller development folder. The play-test folder already contains **Esoteric Spells 1.3.71**, **Arcane Manifestations 1.0.1**, **Cursed School 1.0.16**, **Universal Spell 1.0.4**, **Iron's Spell's Enchantments 1.0.6**, **Cataclysm Spellbooks 1.2.9**, **GTBC's Geomancy Plus 2.0.0**, **Legendary Spellbooks 0.4.1**, **No More Spellbooks 1.3.0**, and **ArcaneMag 1.1.0-hotfix**. These must not be proposed as new downloads. It also has Ars Nouveau Spellbooks 1.0.4; the current public continuation/version needs migration testing rather than side-by-side installation.

### Genuinely absent Forge 1.20.1 candidates

| Project | Verified 1.20.1 build | What is genuinely new for this pack | Arcane Horizons integration target | Confidence |
|---|---:|---|---|---|
| [Magic NPCs](https://www.curseforge.com/minecraft/mc-mods/magic-npcs) | 0.9.1, Forge 47+, Sep 13 2026 | Datapack-driven spellcasting loadouts for almost any mob, reactive conditions, mana/cooldowns, validation and diagnostics | Treat its configured casters as external Field Notes actors; index loadout provenance without spawning duplicate defenders; surface its validation health rather than guessing AI failures | High — primary page explicitly supports Iron's 3.15.x–3.16.x and current local 3.16.3 |
| [Mobbility: Iron's Spells addon](https://www.curseforge.com/minecraft/mc-mods/mobbility-addon-irons-spells-n-spellbooks) | 1.0.1, Forge, Mar 25 2026 | Automatic player-like wizard AI for equipped mobs, role categorization, mana and cooldown behavior | Detect Mobbility-owned casters and wizard roles as observed world actors; avoid reclassifying/spawning them; show required core/config dependencies in diagnostics | High — primary project/file page; requires Mobbility Core, Fzzy Config and Forge 47.4.10+ |
| [[CS] Curse Spells](https://www.curseforge.com/minecraft/mc-mods/cs-curse-spells-irons-spells-addon) | 1.0.0, Forge, Oct 11 2026 | 44 spells, a separate Curse school, 3 tomes, gear, Heretic Temples and a Transcendent boss | Registry-index spells/tomes/gear; map temples, Heretics and boss acquisition into provenance/Field Notes; keep distinct from installed **Cursed School** despite similar names | High — primary page and exact file; very new/low-download, so quarantine-test before adding |
| [Hyper 'N Hiei's Shenanigans](https://www.curseforge.com/minecraft/mc-mods/hyper-n-hieis-shenanigans) | 1.0.0, Forge 47.4.0+, Oct 13 2026 | 10+ spells, spellbooks, equipment and a boss using Iron's mana/power/resistance | Dynamic content indexing plus boss/source provenance and Field Notes ownership; surface Apothic Attributes as optional enhancement | High for compatibility metadata; very new, all-rights-reserved, so use public registries only and test in isolation |

### Relevant installed project with a newer public line

- [Ars 'n Spells](https://www.curseforge.com/minecraft/mc-mods/ars-n-spells) is currently **3.3.7 for Forge 1.20.1** (Oct 5 2026), while the play profile contains `ars_nouveau_spellbooks-1.0.4.jar`. Its current line adds configurable unified/separate/hybrid mana, cross-system equipment bonuses, school progression, Ars scroll export and spellbook binding. Do not install 3.3.7 beside 1.0.4: first confirm the old jar's mod ID and whether this is an in-place project rename/update, then back up the world and migration-test. Arcane Horizons should expose the selected mana authority and bound-spell provenance instead of adding another charge.

### Duplicate and safety decisions

- **Cursed School** and **Curse Spells** are different projects. Similar names/schools are a collision risk; the Observatory should show provider namespaces and flag duplicate display names rather than merging records.
- **Magic NPCs** and **Mobbility** overlap heavily. Recommend choosing one AI authority per pack unless controlled testing proves their goal injection compatible; Arcane Horizons should observe either, not own their casting AI.
- No jar was downloaded or altered during this scan.
- Confidence is based on primary CurseForge project/file pages plus exact local filenames. Public claims about internal APIs remain unverified until a jar is locally available for inspection.

## Arcane Horizons 5.2 compatibility implementation - 2026-10-17

The broad `magic play test` inventory was inspected directly rather than inferred from filenames. Arcane Horizons now recognizes and generates provider-aware research and commissions for 24 additional namespaces, including Apprentice Codex, ArcaneMag, Arcane Manifestation, Bielgg's Spells, Chronomancy, Constructs Casting, Cursed School, Dacx Iron's, Draconic Spells, Elder Tales, Esoteric Spells, Frieren Void, IAS Spellbooks, Epic Spell Slingers, ISS CSW, ISS Elden Ring, Legendary Spellbooks, Pact Magic, Paladin Spells, Somake Spells, Twilight Spellbooks, Universal Spell, Vampire Spells Addon and WYSE.

Deterministic book-to-school hints were added only where the installed jars expose an unambiguous school identity: Time, Cursed, Esoteric, Fusion, Glintstone, Annihilation, Aqua, and Twilight's Iron/Fire routes. Unknown books remain registry-indexed and are never guessed into a school.

Ten optional discovery advancements were added for those providers. Their criteria remain valid when an addon is absent, so one Arcane Horizons jar works across both small and large packs without hard dependencies.

Additional current Forge 1.20.1 candidates worth isolated testing:

- **Wizard's Help 1.2.1**: summon-focused companion behavior; useful for Field Notes actor ownership and encounter provenance.
- **Project MMO / Iron's compatibility 1.0.8**: relevant only when Project MMO is installed; useful for Observatory reporting of duplicated level and casting gates.
- **Magic NPCs 0.9.1** remains the strongest next world-system candidate because its datapack-driven actors and validation model align with provider-aware Field Notes.
- **Mobbility addon 1.0.1** is an alternative casting-AI authority, not something to combine casually with Magic NPCs.
- **Fundamental Principles** was rejected for this build because its public release is Minecraft 1.21.1 NeoForge, not Forge 1.20.1.

Verification: the clean 5.2.0 build succeeded and all 28 required Forge GameTests passed against the focused Iron's Spells 3.16.3 matrix. Third-party malformed tag and loot references observed during reload are retained as Observatory diagnostics rather than silently patched or claimed as Arcane Horizons compatibility failures.


“High” means a primary project/file page directly confirmed Forge 1.20.1 and its content. “Medium-high” means the primary project confirms the feature but the exact current file metadata or stable API still needs inspection after installation. Mod IDs marked “likely” must be confirmed from `META-INF/mods.toml` before writing an adapter.
