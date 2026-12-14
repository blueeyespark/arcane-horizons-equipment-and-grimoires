# THE FORGOTTEN ACADEMY — Unified Dimension Blueprint
**Arcane Horizons: Equipment & Grimoires | Minecraft Forge 1.20.1**
**Design edition:** 2026-12-14 — owner-directed synthesis of all four academy design tasks
**Scope:** (1) master vision; (2) floor-by-floor architecture; (3) nine school dungeon wings; (4) addon expansion protocol.
**Status:** planning and acceptance specification. **NOT** a completed in-game structure, generator, dungeon pack or addon placement engine.

## 1. Master vision: an impossible school that never stops revealing itself

**Single guiding rule: the entire Forgotten Realm is one colossal shared magical academy.** The school, including its rooftops, towers, interior gardens, ancient wings, deep foundations, secret chambers and trial dungeons, IS the explorable dimension. No conventional vast wilderness needs to separate content. Optional addons expand its *rooms, floors, wings, dungeons and secrets*, not spawn additional unrelated worlds.

The historic **Forgotten Chapel of Convergence** is the spiritual center; the **Academy of Convergence** is the full institution. The school predates its current inhabitants. Parts still function, others are sealed, damaged, forgotten, or spatially strange. A player may uncover a new corridor, library vault, ritual engine or entire underground district in a room they walked past many times. The surrounding sense of mystery must come from authored exploration rather than infinite filler corridors.

**Four non-negotiable player promises**
1. **One shared school per world.** Friends and strangers occupy one persistent academy, not private copies.
2. **A personal starting place.** First entry assigns a random safe Gateway Chamber and permanently remembers its ID. All chambers lead to accessible shared space; assignments do not restrict magic school.
3. **Meaningful discovery.** Every optional route either teaches, rewards, reveals lore, unlocks a shortcut or stages an encounter. Do not claim procedural repetition as endless discovery.
4. **Expandable without destroying saves.** Base building and nine-school progression remain functional without optional addons. Structure versions and room identities persist; expansion must not overwrite modified chunks or player constructions.

**Tone and visual language:** monumental arcane Gothic architecture, stone/deepslate/limestone, school-colored ornamental glass, ancient inscription and carved rune geometry, large readable hallways, libraries, hanging bridges, observatory towers, formal gardens, lower stonework showing much older construction, deliberate supernatural geometry. Preserve **approved Test 10.5 runestone-block artwork**, Gateway nine-altars and central focal light. Keep the Index story mysterious; do not spoil its revelations in user-facing release notes.

**Scope control:** a complete, polished opening zone plus one fully playable school wing/dungeon is more valuable than 500 blocks of empty corridors. Target a layered campus of roughly 320–600 blocks across as a *long-term art/engineering target*, not one mandatory worldgen operation. Each section is authored in bounded, independently testable units.

## 2. World organization and floor-by-floor architecture

### Coordinate convention

Use a **local academy coordinate frame** anchored to persisted academy origin `A`, not hardcoded global coordinates. Each module has local origin, rotation, floor number, bounding box, doorway sockets, path links and version. Values below are **conceptual floor elevations** relative to public Ground Floor (`Y=0`) and are not hard requirements for a finished NBT template. Chunk-safe generation, terrain/void settings and vertical clearance must be validated before picking exact Y.

| Level | Proposed relative Y | Program | Main connectors / player use |
|---|---:|---|---|
| Roof and skywalks (+4) | +64 to +100 | Spires, great observatory, sky bridges, lightning conductors, upper astral archive | Controlled stair/lift from Towers; dramatic vistas without open wilderness |
| High towers (+3) | +42 to +64 | Spell research, upper library, Ender spatial rooms, secret headmaster offices | Tower stairs, vertical shortcut shafts, limited advanced access |
| Upper academy (+2) | +28 to +42 | Nine teaching studios, upper classrooms, enchanted rehearsal halls, library galleries | Public Grand Stairs, west/east balcony walkways |
| Residential floor (+1) | +14 to +28 | Dormitories, infirmary, common rooms, dining gallery, practical workshops | Clearly signposted stairs to Grand Hall; accessible multiplayer routes |
| **Public ground (0)** | 0 to +14 | **Grand Chapel**, public Gateway Ward, Grand Library, reception, Ritual Studies, main forge, courtyards | Primary orientation loop; all assigned Gateway Chambers eventually converge here |
| Lower service (−1) | −14 to 0 | Alchemy stores, botanical glasshouses, training arenas, archive annexes, maintenance systems | Public descent plus elective secret/quest doors |
| Old academy (−2) | −30 to −14 | Forgotten dorms, old studies, damaged chalk circuits, abandoned workshops, short exploratory dungeons | Optional unlocking by exploration and school-study milestones |
| Catacomb layer (−3) | −48 to −30 | Crypts, ruined lecture theaters, historical records, trial cross-passages, dungeon lobbies | Multiple entrances from old library, gardens and Chapel crypt |
| Deep foundations (−4) | −70 to −48 | Nine late-stage trial interiors, ritual engine rooms, sealed vaults and guardian chambers | Requires discovered clues and school mastery, not arbitrary grinding |
| Convergence depths (−5) | −94 to −70 | Hidden convergence machinery, Index lore vaults, Master Staff socket ritual space | Long-term capstone; spoilers deliberately withheld |

**Important Minecraft constraint:** these levels are design slices, not a promise that Java 1.20.1 can place a giant castle in a single chunk, that every world has usable vertical height, or that every room has its own biome/fog. The actual worldgen must choose floor bounds compatible with the dimension height and placement rules. Old realm chunks keep original biome IDs/terrain unless explicitly migrated.

### Horizontal district plan

Create a **cross-and-ring hub**, not endless one-way hallways:

- **Center — Grand Chapel:** main chapel, Grand Convergence, ceremonial rune ring. A grand staircase runs between public hall, galleries and catacomb entrance.
- **North — Grand Library / Observatory:** archives, Grimoire school pages, study halls, reading galleries, navigation and upper tower.
- **East — Arcane Forge / Training:** equipment upgrades, armor/workshops, combat practice, Fire foundry, Lightning towers, Evocation construct studios.
- **South — Commons / Living Wing:** gateway route signage, living areas, dorms, kitchens, dining hall, infirmary, beginner rituals and accessible garden courtyard.
- **West — Alchemy / Conservatory:** brewing labs, botanical greenhouses, Nature, Holy and Blood academic branches and side-secret systems.
- **Underground — Restricted School:** ancient crypt, old archive, forgotten laboratories, concealed paths and nine final trial complexes.
- **Annex sockets:** deliberately reserved *valid doors, stairheads and tower branches* for optional new addon school rooms. At least one fallback path remains when an addon is absent.

Suggested circulation: 4 public primary routes + at least 2 **loopbacks** between districts, accessible main Grand Stairs plus secondary stairs; clearly distinct wall palettes per district; maps/signs that reference authored room IDs. Each puzzle may conceal a shortcut but must never be the only way home.

### Gateway Chamber contract

The current development branch implements 4 first-phase stable rooms: `library_gate`, `observatory_gate`, `garden_gate`, `workshop_gate`. The full academy can later expand toward 8–12 stable arrival rooms, but it must **preserve those existing identifiers** for already assigned players.

- Randomly choose a safe authored **room ID**, not a random block position; persist it **only after successful cross-dimension teleport**.
- Each assigned chamber has a solid floor, clear headroom, return veil, readable exit, chamber label, and safe path to central Chapel.
- On return, use the same room. If it is blocked or missing, use the public fallback without overwriting the assignment.
- On any entry, preserve the existing per-player **actual world of origin and coordinates** for returning home.
- Room identity never decides a player's Fire/Ice/etc affinity or access to the Grimoire.

### Exploration density targets (design budgets, not proof of runtime content)

For each completed public district: at least one meaningful accessible function, two visible points of interest, one optional secret and one navigational landmark. For a completed ruined district: one short discovery chain, one interactive chalk/research challenge, a useful shortcut, and an optional advanced branch. For each major dungeon: unique entrance clue, at least three differentiated encounters, a culminating interaction, reward and a safe exit.

Keep public-space hostile spawns suppressed through authored logic/lighting; avoid punitive encounters that kill new players in assigned Gateway rooms.

## 3. The nine original-school dungeon wings

All nine core schools receive **equal design completeness**, not identical effects. Each wing sits *inside the Academy*, with its own teaching front-room, hidden or restricted entrance, three to five authored modules, puzzle language, unique guardian and research/Grimoire reward. Exact boss/item registrations are not yet implemented and must use real asset/registry IDs.

| Core school | Academy dungeon district | Distinct traversal / challenge | Chalk / Grimoire interaction | Finale concept |
|---|---|---|---|---|
| Fire | **The Ashen Foundry** (East, −2 to −4) | Heat valves, rotating forges, fireproof routes; no forced lethal lava | Connect fire runes to controlled forge channels | Caged furnace construct; gain forging knowledge |
| Ice | **The Hall of Still Mirrors** (North, +2 to −3) | Frozen reflection puzzle, alternate corridors, ice bridges | Inscribe/repair mirrored ice patterns and record ordering | Mirror sentinel; gain preservation insight |
| Lightning | **Storm Conductor Spire** (East, +2 to +4) | Multi-floor switches, grounded paths, timed conductor circuits | Link four conduits with oriented school runes | Charged coil guardian; unlock electrical attunement |
| Holy | **The Restoration Cloister** (West, 0 to −3) | Cleanse damaged wards, protect fragile targets, restore light | Restoration Bloom and multi-room ward restoration | Corrupted keeper purified rather than merely killed |
| Blood | **Crimson Anatomy Archives** (West, −1 to −4) | Reagent routing, ethical restraint, warded specimen vaults | Renewable reagent preparation and bounded blood ritual | Escaped ritual construct; reward specialized research |
| Evocation | **The Construct Atelier** (Center/East, +2 to −3) | Pattern-building, summoned decoy targets, mechanical chambers | Arrange five ordered runes to command a construct | Master training golem; learn advanced conjuration |
| Ender | **The Folded Passage** (North tower, +3 to −4) | Paired doorways, landmarks, spatial memory; no arbitrary softlocks | Record paired glyph addresses in Grimoire | Spatial warden with reversible teleports |
| Nature | **The Rootbound Conservatory** (West, 0 to −3) | Growth and decay cycles, water routing, protected gardens | Restoration Bloom, harvest/regrowth glyph circuits | Ancient seed guardian; unlock cultivation discoveries |
| Eldritch | **The Sealed Index** (Deep archives, −3 to −5) | Translate layered inscriptions, distorted corridors, unseen clues | Decipher old school scripts; Index secrets stay undisclosed | Forbidden archive guardian and advanced mystery branch |

**Shared five-act dungeon standard**:
1. **Invitation:** a believable academy clue in a public classroom/library.
2. **Discovery:** secret entry, key/ritual and safe checkpoint.
3. **Learning:** distinct school-specific mechanic introduced without punishing blind guessing.
4. **Mastery:** multiple encounters and a culminating guardian/major puzzle.
5. **Return:** lore/research/crafting reward, saved completion, a shortcut or exit back to the familiar school.

Rewards must be meaningful but not force players to grind all dungeons before enjoying ordinary school functions. The Grand Convergence is the **original Nine** lore capstone; addon schools may offer optional bonus wings that never block the original nine-school path.

### Dungeon implementation safety

- No dungeon should rely on a client-only spell effect to complete a server-validated ritual.
- Death and player disconnect preserve earned progression; one-time loot must avoid farmable duplicate rewards and respect multiplayer ownership.
- Puzzles have discoverable clues and reset/fail-safe behavior; spatial loops include emergency exit logic.
- Guardian difficulty scales through tested balance, not unbounded repeated mob spawns.
- Art and item identifiers for every school are validated by the shared `SchoolFeatureRegistry`, with clear **discovered vs implemented vs tested** states.
- Future Index lore reveals require actual discovered context, not automatically exposed tooltips.

## 4. Addon expansion system: Academy Wing & Secret Registry

### Product rule

**Addons extend the Academy; they never replace the base school.** Every supported addon is optional. Its content may add a school exhibit, classroom, tower, sealed research annex, dungeon, secret passage, trial stage, catacomb floor, or crafting studio. Removing it must not destroy the primary campus or prevent normal entry/exit.

### Current implementation (verified in repository)

The branch already contains a server-reload `AcademyAddonExtensions` catalog that reads JSON at
`data/<namespace>/arcane_horizons/academy_extensions/<entry>.json`.

It parses `school`, `kind`, `structure`, optional `required_mod`, and `weight`, bounds to at most 256 entries and validates installed provider and school IDs. Current kinds include `school_exhibit`, `academy_wing`, `academy_studio`, `secret_room`, `academy_dungeon`, `trial_chamber`, `undercroft`, and backward-compatible `outer_ruin`, `dungeon`, `sanctuary_trial`.

**Crucial honesty:** this is only **discovery/validation/catalog metadata**. No actual addon building is generated, no structures are auto-registered, and no extra mob/item/texture is copied from third-party JARs by that catalog.

### Planned version-2 extension format (proposal, NOT yet parsed)

A richer format should define:
- `schema_version` for migration, `id` implied by resource path and full `school` ResourceLocation.
- `kind`, `required_mod`, optional capability prerequisites rather than a hard Forge-modpack lock.
- `structure` referencing an **actually provided template/jigsaw pool**, never fabricated.
- `socket`: named corridor/door/stair/lift/secret-wall connection type; exact rotation/door bounds.
- `footprint`: chunk-aware width/depth/height, maximum Y and floor band.
- `frequency` and `max_instances` with explicit deterministic per-world layout budget.
- `difficulty`, `safe_zone`, `public_access`, `school_progression`, `discoverability`.
- `fallback`: sealed/empty archway or authored ordinary stone corridor if provider missing.
- `loot_table`, `entity_spawn`, `research`, `chalk_pattern` only as **optional references to validated real assets**, never fake defaults.
- `visual_palette` and `glyph` references with approved original or provider-owned asset permissions.

**Illustrative proposed V2 JSON; not compatible with the current parser without code changes:**
```json
{
  "schema_version": 2,
  "school": "examplemagic:wind",
  "kind": "academy_wing",
  "structure": "examplemagic:whispering_hall_pool",
  "required_mod": "examplemagic",
  "weight": 12,
  "socket": "academy:upper_corridor_3x4",
  "footprint": { "width": 48, "depth": 32, "height": 24 },
  "floor_band": "upper_academy",
  "max_instances": 1,
  "difficulty": 2,
  "safe_zone": false,
  "fallback": "school_equipment_complements:sealed_archway"
}
```

This demonstration ID does **not** assert such an addon or structure actually exists.

### Real generation pipeline required

1. **Registry discovery:** enumerate actually registered supported magic schools, installed mods and valid datapack extension definitions.
2. **Content validation:** confirm the referenced structure/template pool, room pieces, assets, encounter hooks and optional loot exist. Unsupported content is omitted and marked pending, not silently faked.
3. **Socket inventory:** start from central pre-authored campus graph. Each unoccupied tagged connector has known orientation, clearance, floor ID and dimension coordinates.
4. **Deterministic layout selection:** use saved world seed/layout version to select compatible optional pieces within count and size budgets; store resulting piece graph in per-world `AcademyLayoutSavedData`. A chunk cannot spontaneously re-roll its wing after reload.
5. **Spatial constraints:** avoid overlap, world-border violation, unloaded-chunk writes, bad roof clearance, incompatible rotations and blocked traversal. Use Minecraft's structure/jigsaw placement APIs or equivalent chunk-safe placement, **not** `setBlock` across several hundred chunks during portal collision.
6. **Failure and addon removal:** an invalid or absent addon should leave the portal network and core school intact; preserve occupied generated blocks rather than silently deleting old rooms; seal abandoned connectors when safe. Never replace a modified player-built room.
7. **Activation:** rooms reveal appropriate Grimoire pages, school glyphs, crafting, rituals or research only when these features genuinely work. General school mechanics must meet parity policy.
8. **Diagnostics:** compare detected versus indexed versus structurally placed versus client-verified content. Keep existing read-only `/arcane_horizons academy addons` command and extend it with explicit, non-misleading states.
9. **Performance limits:** bound total pieces, connection search depth, feature counts, mob cap, server ticking and chunk load radius; profile real multiplayer use.
10. **Regression suite:** with addon, without addon, upgraded addon, removed addon, save/reload, mixed clients, 2+ players, original Gateway and nine-convergence integrity.

### Practical way to let users add content

Provide an **Academy Expansion Kit** with:
- A blank 3x4 corridor socket specification.
- A small-room NBT template and one full wing tutorial.
- Structure-pool and datapack examples.
- A manifest validator and `/arcane_horizons academy addons` diagnostics.
- Clear allowed asset licenses, addon-provider requirements and compatibility matrices.
- A world-update workflow that **only adds content to reserved unused sockets in approved chunks**; never forces retro-generation over existing buildings.

The kit is a future deliverable, not yet a working external authoring interface.

## 5. A reproducible development and release roadmap

| Slice | Concrete output | Exit criteria |
|---|---|---|
| 0 — Gateway Ward foundation | Four random-but-persistent player portal rooms, current-source prototype | Confirm two-player assignments, restart, old worlds, returns, no accidental rerolls |
| 1 — Grand Chapel hub | Real Chapel + library + main stair and wayfinding, connected to Gateway Ward | Survival walkthrough, no trapped paths, safe first-time arrival |
| 2 — Modular building engine | Chunk-safe persistent module graph, doors/sockets, one secret room + one classroom | Deterministic seed test and save/reload; no destructive overwrites |
| 3 — First complete dungeon | One of nine school wings (recommend Fire Foundry) with puzzle, loot and exit | Actual client and dedicated multiplayer challenge playable end-to-end |
| 4 — Nine-school parity | Eight more full dungeon families and connected classrooms | All nine school visual/ritual/reward coverage checked |
| 5 — Addon placement | Parsed V2 extension definitions and real room placement/fallback | Addon present/absent, changed addon, save migration safe |
| 6 — Deep mysteries and capstone | Catacombs, Eldritch secrets, hidden rooms, Grand Convergence, Master Staff paths | Functional progression without revealing Index spoilers in public docs |
| 7 — Main release candidate | Complete accepted source merge with prior PR stack | Java 17 CI, Forge tests, visual/performance/new and existing world QA, owner sign-off |

**Never mark a slice finished solely because a source file exists or CI compiles.** Forge headless smoke tests, actual saved-world tests and gameplay/visual acceptance are separate evidence.

## 6. Reconciliation with older development and owner constraints

Preserve: Minecraft Forge 1.20.1, `school_equipment_complements`, existing two chalk rituals, 9 approved original runestone IDs/art, the original nine-school Grand Convergence, SchoolFeatureRegistry namespaced ID strategy, Master Grimoire separate school pages and gradual Index discovery, equipment/forge/alchemy plans, first four saved Gateway Chamber IDs, per-player return ticket and original legacy arrival worlds.

Supersede for **new worlds only**: far-flung nine-biome wilderness adventure and random small settlements as the primary destination. Existing nine biome resource identifiers must **not** be deleted or renamed; previous generated regions remain valid. Repurpose prototypes as library/classroom/dungeon/legacy structure-piece candidates, not silently regenerate them over saved locations.

Owner's separate VS Code-maintained New Magic Mod Pack and third-party addon JARs remain untouched. Do not merge the current stacked gameplay branches into `main` without resolving Gateway PR #7 conflict and documented acceptance checks.

## Executive definition of done

A player can enter the Forgotten Realm from a working Gateway, reliably arrive in their own persistent room in the **same shared giant Academy**, navigate a coherent safe school, discover optional hidden classrooms and pathways, delve into nine substantially different magic school dungeon experiences, restore/learn chalk and Grimoire systems, and progress to a meaningful Grand Convergence. Adding an optional magic addon adds *validated new content to appropriate school sockets* without harming old worlds; removing it leaves core navigation and saves usable.

Everything described beyond the existing Gateway Ward, early prototypes and metadata catalog is **design work**, not yet built.
