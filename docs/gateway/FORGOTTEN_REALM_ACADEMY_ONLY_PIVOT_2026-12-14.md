# Forgotten Realm — Academy-Only Dimension Direction
**2026-12-14 | Owner-proposed scope refinement | Design iteration for PR #17**
**The intended player experience:** the **entire dimension is the Forgotten Academy**, not a conventional open wilderness with a school near spawn. Every significant adventure is inside, above, beneath or architecturally connected to the academy.

## Primary vision

An immense, connected, ancient magic school that feels larger within than it looks from any one courtyard. Its central chapel remains the Grand Convergence ceremonial hall; it is the heart of a whole institution, not an isolated worldgen ruin. Exploration is organized in layered, discoverable school spaces: halls, study wings, studios, cloisters, private towers, research laboratories, dormitories, abandoned archives, hidden gardens, unstable magical spaces, and multi-level dungeons under the building. **The world itself is the school.**

Retain the agreed first-visit mechanics: a player is randomly assigned a safe Gateway Chamber from a curated set *within the same shared campus*, the assignment persists in their player data after a successful teleport, all players share one capital and can reach each other, and return portals retain their actual departure-world ticket. No school affiliation is imposed by room assignment.

## Canonical navigable layers (not separate dimensions)

1. **Public Academy:** Grand Chapel, Gateway Ward, Library, Nine School teaching rooms, living quarters, dining hall, workshops, alchemy, infirmary, training grounds, conservatory and observatory. Mostly safe, with legible signs and connected routes.
2. **Old Academy:** sealed/disused classrooms, abandoned student quarters, broken rituals, secret stairs, rotating bookcase passages, archives, collapsed bridges, flooded or overgrown wings, forgotten towers, underground transit halls. Discovery-oriented difficulty.
3. **Nine School Trial Complexes:** physically **within the school**, one major authored dungeon family per foundational school. Each has a distinct visual identity and gameplay: Fire foundry, Ice mirror halls, Lightning conduit towers, Holy restoration cloister, Blood crimson laboratory, Evocation construct atelier, Ender folded corridors, Nature subterranean conservatory, Eldritch forbidden archives. Equal authored attention; the original Nine-of-Convergence ritual remains lore-specific.
4. **Deep Foundations:** multi-tier catacombs, original foundations, old research vaults, buried lecture theatres, ritual engines, restricted libraries, ancient guardians, late-game Grand Convergence support chambers. Higher risk, more powerful discoveries.
5. **Impossible Spaces:** bounded, deliberately magical spatial anomalies—e.g. corridors seeming longer inside, looped passages, vertically inverted chambers or doorways to pocket **rooms in the same dimension**. Avoid endlessly duplicating chunks or claiming physically impossible architecture implemented without safe mechanics.

Outdoor-feeling spaces, where desired, are *inside the academy domain*: roof gardens, walled botanical courtyards, open-air bridges, great conservatories and observation terraces. They do not require a conventional wilderness world. Keep the scope intentionally dense rather than adding sparse outlying biomes.

## Layout and pacing

- **Central Hub:** Grand Chapel + library cross-axis. The player's assigned portal room is an entry, not necessarily the central room.
- **Spoke-and-loop plan:** all major academic districts connect through more than one public route; hidden shortcuts unlock over time. Navigation must not depend on a single fragile stair, one biome, or an optional addon.
- **Vertical dimension:** important gameplay exists below and above the starting floor. Visual identities, landmark towers, maps/wayfinding and safe public elevators or stairs prevent the design from degenerating into one confusing maze.
- **Discovery density:** numerous small secrets (symbols, journals, loose bookshelves, breakable ritual barriers, concealed rooms) interleave with medium puzzles and large school dungeons. Avoid every discovery requiring repetitive catalyst grinding.
- **Persistent structure:** player repairs and unlocks should be saved, not retro-generated over builds. Prebuilt rooms can change *controlled doors/locks/blocks*, not replace full chunks.
- **A sense of life:** primarily a safe school with activity and social spaces; occult danger is gated behind ruined/forbidden zones, not random hostile attacks on player arrival.

## Integrating the old nine biomes without destroying saves

The experimental branch currently contains nine named Forgotten Realm biomes and sanctuary **forecourts**, and a newer set of school-region biome tags. **Do not delete or rename the existing biome IDs.** Their identifiers can remain valid for old worlds and compatibility datapacks, but their use in *new* Academy-only worlds should be redesigned as atmospheric or internal school-zone identities if possible. Example: Pyromancer-themed foundry zone, Frozen mirror wing, Eldritch archive wing. This requires actual chunk/structure/biome generation design and tests; Minecraft biome IDs cannot by themselves give separate fog/climate to individual rooms in the same chunk. Do not falsely promise per-room biome effects.

Existing small randomly generated `forgotten_chapel`, `forgotten_academy_settlement` and `forgotten_school_sanctuary` structures should become reviewed building **pieces/room templates or legacy-world features** rather than remain the defining design for new Academy worlds. Their content and approved rune art remain usable. Previously generated player worlds are not automatically rewritten.

## Addon expansion: make the school grow in content, not duplicate the entire world

The academy must be built around a resource- and data-driven **Wing and Secret Registry**. Optional addon authors/data packs may contribute:
- `school_exhibit`: school signature, rune exhibition, research display.
- `academy_wing`: authored connected group of rooms.
- `secret_room`: hidden room/wayfinding clue with loot/puzzle.
- `academy_dungeon`: designed internal dungeon or challenge floor.
- `trial_chamber`: a school-specific dungeon stage or boss puzzle.
- `undercroft`: lower-level room/catacomb connection.
- `academy_studio`: workshop/training class with school feature hookups.

Continue accepting existing `outer_ruin`, `dungeon`, `sanctuary_trial` definitions as legacy aliases until a documented versioned migration. These aliases do not mean wilderness expansion is still in the new world plan.

Required definition considerations: namespaced school ID, optional required mod ID, real structure/template reference, connection socket/doorway type, bounding-box size, floor/level, max instance count, rarity, encounter difficulty, and whether the room is safe or hostile. No missing-addon blocks or items, no copying addon JAR assets or structure data, no broken incomplete connections. The catalog alone is not generation: **the actual chunk-safe structure-piece connection and save/persistence layer remains work to implement.**

A supported addon magic school should receive equivalent general-purpose rune/chalk/equipment/research support under `SCHOOL_COMPATIBILITY_POLICY.md`; this does not force every addon to create an entire nine-stage campaign. Optional wings and secrets must remain optional and never block core progression if the provider is removed.

## Core gameplay loop

1. Enter the school in your assigned Gateway Chamber; orient using public corridors and the Grand Chapel.
2. Study the Master Grimoire and encounter a damaged chalk formation in the Ritual Studies Wing.
3. Explore classrooms and archives. Read cryptic lore and discover entrances to forgotten school spaces.
4. Repair magical systems, find keys/inscriptions/reagents and unlock shortcuts.
5. Venture into school-specific dungeon wings, complete trials and collect research/progression.
6. Return to the shared Library, Forge and Chapel to restore access and combine school knowledge.
7. Explore deeper floors and hidden impossible spaces; perform the original Nine-school Grand Convergence when ready.
8. Continue discovering optional addon-generated wings and future secrets without resetting or replacing the whole world.

## Technical architecture required for real implementation

**This is a revised design, not a claim that the full world is already coded.**

- One per-world saved academy origin and layout schema, not randomly placed independent settlements.
- One-time generation of an authored, chunk-safe modular structure. **Do not** attempt to create a 500-block castle by calling `setBlock` across unloaded chunks in a portal collision callback.
- Fixed Gateway Ward core with saved room IDs; the first implementation already has four rooms and public return functionality, with end-to-end tests outstanding.
- Structure-piece graph: explicit door/socket alignment, corridors, floor heights, rotation, bounds and overlap checking; deterministic layout plan persisted per world and assembled during legitimate world generation in intended chunks.
- Separate protected **public/campus** floor from challenge/dungeon/secret layers. Gate monsters, loot and puzzles to appropriate rooms; validate lighting, accidental softlocks, navigability and server performance.
- Dedicated realm noise/terrain/void or background strategy to avoid natural wilderness beyond the school. Decide whether the structure floats above a void, sits on a stylized plateau, or rests above featureless bedrock; never allow players to fall into lethal void through broken passages without recovery. Constrain reachable space thoughtfully without an invisible prison.
- Safe failover: if a modular wing from an addon is absent, seal the doorway or route to a stable fallback rather than delete occupied chunks. Players may still remove mods from a modpack without breaking travel to the core building.
- Avoid regenerating structures over player modifications; preserve old world biome IDs, original Gateway runestones/approved textures and any existing persistent return tickets.

## Immediate build order after scope pivot

1. Lock the academy-only layout/biome/noise contract and migration/fallback behavior.
2. Preserve/test four personal gateway rooms. Add public grand hall/chapel and coherent vertical corridor graph.
3. Create real modular-room templates and piece placement using bounded structure generation, including one small secret room and one academy dungeon as end-to-end examples.
4. Expand to every existing core school wing, with original ruins/forecourts refactored into compatible templates; add accessible catacombs and safe exits.
5. Integrate the addon wing/secret catalog into placement only after socket/registry validation. Confirm addon installed/absent and multiplayer save migration.
6. Add differentiated progression and unique school trial gameplay, polished glyph/ritual visuals, boss/loot systems and secrets.
7. Run in-game client, dedicated-server, save-reload and old-world tests before any merge to `main`. Resolve the existing stacked PR conflict carefully.

**Owner's updated scope (2026-12-14):** center dimension gameplay entirely on the school, pack secrets and dungeons into its halls and foundations. The old wide-open nine-biome exploration plan is superseded **as a direction for new worlds**, while legacy biomes and already-generated saves remain protected.
