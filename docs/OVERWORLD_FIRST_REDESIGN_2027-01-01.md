> **January 1 scope update:** [OVERWORLD_CONSOLIDATED_DIRECTION_2027-01-01.md](OVERWORLD_CONSOLIDATED_DIRECTION_2027-01-01.md) supersedes proposed new-play teleportation, destination links, and the mandatory replacement Grand Convergence. Old suggestions below are preserved only as migration/design history; chalk is the principal repurposed ritual system.

# Arcane Horizons — Overworld-first redesign / retire the Forgotten Realm

**Direction accepted January 1, 2027.** This is a *design and save-migration plan*, not a declaration that the dimension has already been removed. Target development base is `experimental`. No third-party mod JARs or worlds are changed by this document.

## Product decision

Remove **the Forgotten Realm as a new-gameplay destination** and move the unique gameplay into **Overworld exploration**. Keep the mod's existing Grimoire, chalk, spell schools, runestones, player progression, lore, academy architecture, NPC/loot ideas, and rituals. Abandon the nine-biome separate-dimension map as a required progression world. The ordinary Minecraft Overworld should remain the primary place to play, build, and discover magic.

The canonical Great Eight and secret Eldritch Ninth remain a **historical narrative**, not a mandatory portal toll. Addon schools remain registry-driven; do not hard-code them into a fixed nine-school universality claim.

## Destination map

| Existing system | Overworld replacement | Design restrictions |
|---|---|---|
| Forgotten Chapel and scholar houses | Rare chapel/archive ruins and small scholastic hamlets in eligible Overworld biomes | Structure generation only in **new chunks**; avoid villages/other structures, protected terrain and player builds; deterministic rarity and terrain preflight |
| Academy Gateway Ward, Great Library, specialist wings, study pavilions | Rare multi-structure **Ruined Academy** landmark, with an intact explorable library and classrooms | No guaranteed spawn-adjacent construction or first-use synchronous world mutation; use validated structure placement, spacing, landmarks, and locating hints |
| Great Eight school regions / nine custom biomes | School-themed **points of interest** across ordinary Overworld climate categories: fire/heat, ice/snow, lightning/high peaks, holy/open/ruins, blood/caverns, evocation/woodland, ender/remote anomalies, nature/forest, secret Eldritch underground | Do **not** globally replace Overworld biome generation, inject all nine custom biomes, or force large terrain rewrites into existing saves |
| Forgotten Ruins, crystal spires/trees and school sanctuaries | Small worldgen decorations and mini-structures with rare trial encounters | Prefer structures over unconditional placed features; restrict to explicitly reviewed biome tags and valid natural terrain |
| Gateway nine-runestone and mana focus | **Convergence Ritual Site** used for lore, spell research, exploration map clues, high-tier crafting and optional academy unlocking | Preserve stone IDs, rune inventory assets, school order and existing blockstates; do not consume a nine-rune set merely to open a now-removed dimension |
| Chalk rituals and journal puzzles | Repairable puzzles within Chapel/Academy/ruins and player-constructed rituals anywhere permitted | Honor edit permissions, survival item costs, missing addons; protect older chalk NBT |
| Academy Recall Sigil | Later rework as an **attuned return-to-visited-sanctuary** tool in the same dimension | Requires explicit attunement, safety search, anti-abuse cooldown and no shortcut around exploration/progression; preserve old item ID |
| Linked Gate travel | Optional local Overworld route network between already-discovered, attuned sanctuaries **after** safe implementation and multiplayer testing | No coordinate teleport to unsafe/unloaded/unowned places; no new dimension dependency |
| Living Library and stolen Grimoire recall | Library animations / ownership systems work in ordinary Overworld structures | Do not spawn unbounded book entities; no duplicate or deleted inventory stacks |
| Forbidden Eldritch reveal | Hidden underground archive beneath a rare academy/chapel, protected by existing Iron's Spells acquisition requirements | Never auto-learn Eldritch from entrance or structure loot |

## Precise source dependencies that require migration

- `src/main/resources/data/school_equipment_complements/dimension/forgotten_realm.json`: old dimension registration in save and datapacks. **Do not remove in the first compatibility release.**
- `src/main/resources/data/school_equipment_complements/worldgen/biome/*.json` and `worldgen/{placed_feature,configured_feature,structure,structure_set}`: the current features are predominantly placed into **custom realm biomes**, not automatically Overworld biomes. Simply changing a Java biome-name check will not make structures spawn in the Overworld.
- `gateway/GatewayManaRitual.java`: currently builds a portal veil after nine-runestone validation; future ritual effect and cost must change deliberately.
- `gateway/GatewayDimensionTravel.java`: handles old portal entry, return tickets, saved destinations and fallback. Keep this for legacy-world evacuation until its migration gate passes.
- `gateway/GatewayArrival.java`: currently constructs multiple Academy buildings on first Realm arrival; this mechanism **must not** be repurposed to auto-build structures in the Overworld at arbitrary coordinates.
- `gateway/AcademyPortalLinks.java`: persistent links need preservation even after gameplay no longer creates new ones.
- `gateway/AcademyRecallSigilItem.java`: currently Realm-only; old items must stay registered, even if their effect becomes Overworld-safe.
- `gateway/ForgottenChapelFeature.java` and `ForgottenAcademySettlementFeature.java`: currently explicitly require the custom `arcane_plains` biome; their footprint checks must be reviewed for native Overworld ground/biome variance. Do not simply disable the check without reviewing generation collisions.
- `gateway/GatewayRunestones.java`: owns the registry identities, features, glyphs, stones and items used by both migration pathways.
- `gateway/GatewayWorldgenCompatibility.java`: dynamically filters older optional landmark pools. Keep compatible on both historical and modern Iron dependencies while rerouting or retiring landscape references.
- `command/AcademyCommands.java` and `command/AcademyDevTestCommands.java`, plus Gateway fixture GameTests: old Realm commands and test assumptions require replacements / explicit legacy naming.
- `tools/check_gateway_resources.py` and other original-art provenance validators: update expected native worldgen changes **explicitly** in reviewed snapshots; never weaken checks or silently overwrite approved rune/grimoire art.

## Staged implementation and migration contract

### Phase 0 — Freeze and inventory
1. Keep `main`, `release/stable` and previous owner JARs unchanged; create short-lived branches from `experimental`.
2. Maintain a source reference SHA, resource/registry identity inventory, original Gateway tests and rollback.
3. Fix chalk/gameplay maintenance independently first (draft PR #26), and enable experimental PR CI (draft PR #27 / #28).

### Phase 1 — Build actual Overworld content (no destructive transition)
1. Implement one **small Chapel Overworld worldgen slice**, not an entire custom-biome injection. Use Forge 1.20.1 biome modifiers or a compatible structure-set solution with strictly reviewed biome tags/allowlist and spacing.
2. Use existing Chapel geometry and loot only after footprint/terrain checks and fresh-world GameTests; record biomes, seeds, rarity and structure separation.
3. Add a discoverable lore/map lead to the Academy and its school-specific sites. Test all nine lore schools, plus installed addon identities, without inferring nonexistent runes from JAR names.
4. Add Academy as a later, rarer Overworld landmark; control memory cost and avoid synchronous generation during portal cast.

### Phase 2 — Redefine the convergence ritual
1. Nine original runestones and Eldritch symbol remain craftable and useful, with **new Overworld rewards and research** instead of a mandatory dimension trip.
2. Avoid spawning a permanent portal veil for new rituals once a tested alternative exists. Preserve the old veil block ID while repairing old gates.
3. Define the reward economy and in-game hints before changing item/mana debits, preventing player traps or free rare spells.

### Phase 3 — Legacy Realm exit and save support
1. Keep the old dimension key, JSON and persisted data available as a **legacy-only compatibility path** until there is an audited, tested and reversible safe-return flow for every player, including offline players and pets/other entities.
2. Old players inside the Realm must retain a working exit/return path. Never delete saved dimensional chunks or silently teleport a user to a blocked/unsafe spawn.
3. Don't run destructive retro-generation on existing Overworld chunks; new content appears in new chunks or via explicitly invoked, permission-checked tooling.
4. New saves should never **require** the Realm to reach any Arcane Horizons progression.
5. Only after test migration of backed-up existing saves decide whether a separate future version can remove the historical dimension resource; dropping the gameplay direction does **not** imply immediately deleting the registry.

## Acceptance checklist — mandatory before promotion

- Exact-head modern/historical Forge compilation + GameTests; packet IDs, registration, NBT and legacy saved-data parity.
- Fresh Overworld seeds: Chapel generation rate, structure separation, no villages/buildings/terrain damage, playable navigation, readable lore and loot.
- Existing saved Overworld: no retro-gen, unobstructed player bases and no missing blocks/items after reload.
- Existing Realm worlds: load successfully, return home after server restart, unmodified saved gateway and book data; test blocked return coordinate and absent optional mods.
- 387-JAR exact locked New Magic pack: startup/JEI, frame and memory behavior, new structures, optional school discovery, multiplayer and dedicated server.
- Full Grimoire/Index/research/storage/network and original rune art regressions.
- Evidence including candidate JAR git SHA, SHA-256 and rollback. **No auto-promotion to main or stable.**

## Scope and exclusions

This decision removes future **dimension gameplay**, not everything created for the Forgotten Realm. It is a world-design restructuring and compatibility migration, **not** permission to erase player saves, change external JARs, or declare old source obsolete without tracing its call sites.
