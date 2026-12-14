# Academy Gateway Ward & Optional-Addon Extension Contract
**Arcane Horizons: Equipment & Grimoires | Minecraft Forge 1.20.1**
**Status: implementation slice in draft PR; NOT the complete central academy or the complete Forgotten Realm.**

## Current actual code

The original once-per-realm `GatewayArrival` saved data continues to own the one persistent capital origin. Its `AcademyLayoutVersion` field distinguishes new four-chamber Academy Gateway Wards (version 1) from pre-existing public arrival saves (version 0). Old saves are never rebuilt, moved, or silently converted.

New realm worlds attempt to create a bounded **Gateway Ward** comprising the existing nine-runestone ceremonial portal court and four real constructed gateway chambers:

| Stable ID | Location relative to world anchor | Notes |
|---|---|---|
| `library_gate` | northwest wing | Initial library entry; full library still planned |
| `observatory_gate` | northeast wing | Planned observatory connection |
| `garden_gate` | southwest wing | Planned botanical wing |
| `workshop_gate` | southeast wing | Planned alchemy/forge wing |

Each 7×7 room has a 2-block return veil, safe floor and roof, open interior, light fixtures, and a door into **shared public walkways**. The floor's one-time placement requires a fully empty world-border-safe 39×39 above-ground volume. This reduces existing-build griefing but can result in no eligible site being found; no unsafe teleport is forced. Its high-level layout is a **small gateway ward**, not the promised 320–600 block campus. The school studio halls, large library, dining rooms, academy exterior, full catacombs, custom noise, and all nine authored sanctuary dungeons remain substantial work.

The `GatewayDimensionTravel` flow uses the existing player-persisted return-ticket NBT (the actual departure dimension, x/y/z and rotation). On a first entry to a version-1 academy, the server shuffles valid chamber IDs and selects an actual safe-foot room; it commits `AssignedGatewayChamberId` **only after the player reaches the realm**. Later visits use that saved room rather than re-rolling. If that chamber is missing/blocked, the public gateway court is used temporarily **without overwriting the original assigned ID**. Existing version-0 worlds continue to use the original public court.

A missing saved public Gateway veil fails closed; the server does not rebuild a second capital at another coordinate or overwrite player work. Multiplayer, death/reconnect, portal damage, structure competition and reboot acceptance are pending.

## The addon-content protocol

An independent addon or user datapack can supply descriptions at:

`data/<addon_namespace>/arcane_horizons/academy_extensions/<unique_name>.json`

Example definition **for illustration only**, with placeholders replaced by *genuinely registered provider* and *real structure* identifiers:

```json
{
  "school": "youraddon:your_school",
  "kind": "academy_wing",
  "structure": "youraddon:your_academy_wing",
  "required_mod": "youraddon",
  "weight": 10
}
```

Accepted `kind`: `school_exhibit`, `academy_wing`, `outer_ruin`, `dungeon`, `sanctuary_trial`. `weight` must be 1–100. A namespace is mandatory for school and structure. `required_mod` is optional but must be a valid mod ID. Each JSON is limited by bounded validation; only 256 definitions are indexed. No school feature hardcodes 25 addons, their textures, IDs or unique equipment types.

`AcademyAddonExtensions` reads and validates all available datapack entries on server reload, queries installed mod providers, and checks genuinely registered school IDs through `SchoolFeatureRegistry`. It **indexes eligible expansion candidates**. This does **not** automatically place, register or render an addon building, loot, NPC, dungeon, glyph, or boss. Actual structure placement must follow as a second system: resolve registered structure/template pools, apply spacing/piece limits/biome restrictions, handle absent providers and protect existing world chunks. This prevents missing optional JARs from corrupting worlds or creating invisible structures.

## In-game diagnostics

On a test server, two read-only commands now expose rollout state:

- `/arcane_horizons academy chamber` — your saved room assignment and the four built room IDs, without teleporting, rerolling or changing world blocks.
- `/arcane_horizons academy addons` — number of datapack definitions and genuinely provider/school-compatible candidates (shows up to 40). Explicitly notes that these are still design definitions, not generated structures.

These commands help validate whether optional addons are detected, without distributing or modifying any third-party addon files.

## Cross-system parity

General school systems follow `SCHOOL_COMPATIBILITY_POLICY.md`: every *supported* registered school should get comparable visual identity, research, recipes and useful interactions. The original nine convergence points are a lore-specific exception. Addon-school chalk currently stores namespaced school IDs with placeholder models and does not yet cast addon-specific rituals. The Master Grimoire's per-school page approach is the architectural reference.

## Before main-branch integration

- Validate the exact branch with static checks, Java 17 Forge compilation and headless Gateway tests.
- In *new disposable worlds*, verify site selection, all four chamber doors, a reachable public courtyard, per-player random assignment and return portals.
- Dedicated multiplayer: independent assignments, same shared academy, death/relogin, return tickets, blocked chamber failover, server restart.
- Existing populated world: legacy portal coordinates and historic nine runes remain unchanged.
- Actually create the full central academy via chunk-safe, authored pieces and build a genuine addon structure-placement layer, then test optional addon present/absent and world save migration.
- Finish special realm noise/terrain, biomes, ruins, structural diversity, nine full sanctuary trials, addon artwork and progression.
- Resolve the stacked branch dependency and Gateway PR #7 merge conflict. Do not merge into main or install into the VS Code-curated modpack solely because CI is green.
