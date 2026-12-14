# Chalk + Forgotten Realm + Structures: integration slice (2026-12-14)

**Branch:** `feature/realm-settlement-and-ritual-integration`, stacked on the Forgotten Chapel development branch. **No merge to main, publication or installation.**

## School-aware chalk

The original `chalk_mark` block uses a nine-valued blockstate. Changing its `school=0..8` property would risk existing player worlds, so this slice **does not change it**.

- Players can cycle all available namespaced Iron school identities with the same three chalk tools, retaining a new `ArcaneChalkSchoolId` string in item NBT. Old tools lacking it continue using the original ordinal key `ArcaneChalkSchool`.
- For the nine legacy schools, glyph drawing still uses the approved V1 `chalk_mark` block, legacy textures and existing runestone IDs.
- For a newly registered addon school, glyph mode places a separate `school_chalk_inscription` block with a block entity storing `SchoolId`, safely persisted by NBT and block update packets. Removing an addon does not erase already-written school IDs, although new inscription placement checks that its school is currently registered.
- Both old and new mark types can be erased using Chalk's existing eraser. Players can inspect addon inscriptions to read their exact ID, even when the school provider is unavailable.
- **Current visible model is explicitly a placeholder**, generic amethyst-colored square; finished per-school transparent rune art, unique animations, high-quality selectable UI, and addon ritual interpretations are still pending. Do not advertise the addon glyphs as finished or fully supported. Addon glyphs are not accepted by the original nine-school ritual formations.
- The existing `SchoolFeatureRegistry` still counts only the nine fully implemented school glyphs as completed; addon identities remain discoverable/experimental.

- Chalk has **five drawing modes**: glyph, straight line, quarter arc, small circle and eraser. Arc models rotate with facing; seal models use an approximate octagonal ring. These are flat floor geometry prototypes, not polished per-school luminous art; current ritual validation still requires straight connections.
- V1 tools serialized **mode 2 as Eraser**. The new `ArcaneChalkModeSchema=2` NBT tag migrates older items safely: old mode-2 chalk still erases, and new mode 2 is Arc only after the player cycles into the upgraded schema.

The built-in Convergence Ward and Restoration Bloom school placements are now loaded from two JSON files in `data/school_equipment_complements/arcane_horizons/chalk_rituals`. The server reload listener validates center + N/E/S/W school IDs and reverts to safe defaults on malformed or ambiguous layouts. Catalyst, mana and actual effect logic remain in the existing shared caster; no uncontrolled addon ritual effect is created.

## Forgotten Academy settlement

The new `forgotten_academy_settlement` is a separate, rare, **bounded 25×25 world-generation feature** in Arcane Plains with preflight terrain/obstruction checks. It contains:

- The academy library and study space with bookshelves, lecterns and an enchanting table.
- Student living quarters with real, properly formed beds.
- Workshop including an anvil, smithing table and blast furnace.
- Alchemy space with brewing stand and cauldron.
- Gardens, paving and connecting central courtyard.
- An optional **underground catacomb research chamber**, accessible by a stone staircase from the garden when the underground site passes dry/fluid checks. Its modest chest contains amethyst, books, lapis and an echo shard; no unverified addon loot IDs.
- A Nature-centered Restoration Bloom circle with the **north linking stroke missing**; find and repair it to activate the ritual.

This is an academy **outpost/slice**, not the entire multi-building flagship Forgotten Chapel settlement or a final decorative architecture pass. Structure placement requires broad clear dry terrain, with conservative supports allowing slopes of up to two blocks below the central floor. Catacombs are skipped if underground fluids are found; actual spawn frequency, stair access and worldgen safety need client testing.

## Nine school sanctuary exteriors

A `forgotten_school_sanctuary` feature now generates in each of the nine existing magical biomes, using distinct floor, column and accent palettes. Each sanctuary places that school's **real registered legacy runestone**, never a fabricated addon rune ID. The courtyard/altar exterior is complete at the source level. A first playable **rune attunement step** is now implemented: players charge the matching real runestone, then sneak + empty-hand click it to record that school's sanctuary attunement and earn 30 experience points once per school. The attunement is stored in the Forge-persisted player tag; this does **not** complete boss/dungeon trials, special rewards, full school puzzles or advancement research integration. The structure is intentionally small and safe for the first spawning tests.

## New arrival sanctuary (fresh save positions only)

The original `GatewayArrival` still stores one persistent realm anchor and never rebuilds it during revisits. **Only the initial creation** of a new arrival point now calls `GatewayArrivalSanctuaryBuilder`, replacing the bare 7×7 slab with an enclosed, lit ceremonial arrival court:

- A 13×13 bounded circular paved surface with a south opening and a short descending stair approach.
- Nine real, uncharged, legacy runestone blocks arranged around the central portal without altering their approved textures or charging rules.
- The original Gateway veil and frame position remain unchanged; safe arrival feet at `center + (0,1,2)` and the existing per-player return tickets are preserved.
- The gateway checks a larger empty area before creating a new sanctuary, never forces through occupied terrain, and does not expand/rebuild existing saved arrival anchors.
- **Still needs a fresh disposable-world traversal test**: arrival, walking out of the court, returning through the veil, server restart and blocked-site fallback. This is not proof the staircase always reaches traversable land across every terrain seed.

## Dimension status and save safety

- The new worldgen additions use the existing nine biome IDs and do not rewrite older chunks.
- The underlying noise generator in `dimension/forgotten_realm.json` still references `minecraft:overworld`. Custom realm terrain noise, subterranean catacombs, robust capital settlement structure sets, arrival sanctuary improvements, nine trial gameplay and the proper complete academy are **remaining release blockers**.
- The Gateway 13 runestone and texture provenance checks remain enabled. The arrival **presentation for newly generated hubs** changes, but existing portal IDs, saved anchors, return-ticket logic and old world saves are preserved.
- Owner's VS Code modpack branch and third-party JARs are untouched.

## Tests and merge gates

Automated static scripts cover all nine sanctuary feature links, academy configured/placed resources, archive layout checks, source NBT contract and ritual layout JSON. CI performs Java 17 portable `check build`, resource integrity and Forge Gateway/worldgen smoke tests. CI passing is **not** enough to assert these new structures spawn or addon marks render correctly.

Before the owner's main merge:
1. Spawn and document the chapel, academy and nine sanctuaries in disposable new chunks (coordinates/seeds/screenshots; daylight/night).
2. Actually draw, save/reload and erase both legacy and namespaced addon marks. Check texture orientation, absent-addon startup, server/client synchronization and protected chunks.
3. Repair both structure ritual puzzles and verify catalyst, cooldown and mana handling in survival + dedicated multiplayer.
4. Create and validate custom Forgotten Realm terrain/noise, safer arrival sanctuary and return travel across restarts.
5. Finish flagship settlement, nine full school trial interiors, guardians, loot and mobs; verify all nine schools against the parity policy. The new per-school attunement is only the first stage.
6. Resolve the existing Gateway PR #7 conflict with main, reconcile stacked PRs in order, run acceptance on the exact final candidate and merge only what meets the owner's approved criteria.
