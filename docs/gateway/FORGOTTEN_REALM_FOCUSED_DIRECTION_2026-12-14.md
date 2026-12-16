# Forgotten Realm — Focused Product Direction
**Decision date:** 2026-12-14
**Status:** authoritative design recommendation after owner delegated final scope and requested a return to original idea. Not evidence of implemented gameplay.

## Product thesis
The Forgotten Realm is an **ancient magical dimension** centered on the **Grand Academy / Forgotten Chapel of Convergence**. One memorable, authored school is the player's stable hub; its surrounding **walkable academy grounds** form a genuinely explorable environment; beyond them, **nine established magical biome regions** contain ruins, structures, sanctuaries and optional deep dungeons. The Academy is not the entire world's infinite terrain and not an infinite auto-expanding castle.

The nine schools remain Fire, Ice, Lightning, Holy, Blood, Evocation, Ender, Nature and Eldritch, with their existing registry IDs and biome names preserved. The original nine-school Gateway ritual, runestones and ceremonial light remain unchanged. Mystery is paced through the Master Grimoire, carefully revealed Index, sanctuary discovery, chalk interactions and eventual Grand Convergence. General addon-school parity continues, but addon schools are not required for the Nine capstone.

## Keep from recent explorations
1. **Outdoor academy grounds:** a grand main courtyard, cherry blossom garden, botanical gardens, student/research plots, greenhouses, lake/pond, bridges, training yards, and hidden passages to old school catacombs. This is a designed campus, not an endlessly multiplying library.
2. **Branching exploration:** public wings, hidden old school sections, shortcuts, and school-themed internal trial spaces, but with deliberate authored landmarks, clear navigational paths and a sensible worldgen budget. Outside the school, biome-linked sanctuaries and ruins provide the greater adventure.
3. **Portal identity & reliable return:** travelers through the same physical source Gateway have the same saved arrival destination. A reusable emergency recall item returns players safely to the Chapel/public Gateway hall, while emergency return uses each player's world-of-origin ticket as fallback. Rare discoverable realm exits may send players to another **saved, safe** Overworld destination; these remain optional and are never necessary for progress.
4. **Addon compatibility without empty placeholder rooms:** installed supported addons can add genuine magic, recipes, research, loot and selectively authored school exhibits, wings, ruins or dungeon variants. Missing addons do **not** cause empty “Wind Wing” placeholders. Addon removal never silently overwrites or deletes existing buildings. Registries, versioning and save migration matter more than generating unlimited rooms.

## Reject or defer
- **Indefinitely expanding school sectors**, 48-room temporary grid as final architecture, automatic living-room growth for every newly installed addon, and impossible-door pocket labyrinths are **experimental ideas, not product requirements**.
- No arbitrary relocation of the central academy on save reload or damage; no construction during portal collision that causes large chunk cascades.
- No promise of endless unique content; prioritize a high-quality finite campus and coherent explorable realm that is practically large through Minecraft's ordinary worldgen.
- No automatic destructive retro-generation in already populated chunks.
- No hundreds of meaningless randomized rooms, empty addon classrooms, mandatory 9-addon boss campaigns, fake generic bosses or opaque/undocumented return teleportation.

## Coherent high-level layout

**Central Academy:** Gateway Hall → Grand Chapel → Library and Master Grimoire → Alchemy/Ritual Study and Arcane Forge → Dorms/Commons → Nine School Studios / Training → Old Archives → Catacombs. All public rooms interconnected; sealed wings add controlled secrets and a few excellent dungeons.

**Outer Grounds:** main entrance courtyard, gardens, water features, botanical greenhouse, working student plots and training commons with outward paths and protected expansion room. Some grounds hold old ritual ruins or sealed basement entries.

**Greater Realm:** normal chunk-safe, seed-dependent terrain with nine established biome identities and authored sanctuary/ruin structure families. Resource, lore and trial discovery encourage trips away from the Academy. Players can return by travel, unlocked waypoints, and emergency item. Distinctive magical landscapes—not copy/pasted empty plains.

## First playable milestone (vertical slice)
1. One reliably generated, permanent **central academy chapel**, modest library and outdoor courtyard linked by safe walks (not just four 7x7 rooms and independent rare 25x25 outposts).
2. Nine rune Gate activation enters at a shared **portal-keyed** safe location. Two players entering the same source portal reach the same destination. Reliable return, recall item, persistence after save/reload and two-player test.
3. One real exploratory loop: academy library clue → botanical garden/courtyard → old chapel basement → small meaningful dungeon/puzzle → return path and tangible research/loot reward. Demonstrate chalk or Grimoire without spoiler dumps.
4. At least two visibly distinct nearby magical biome samples / ruins and a reliable safe route back. The full nine-school terrain and structures can follow after the slice has passed.
5. Test absent/present supported addon definitions without generating empty rooms; no addon blocks required for basic progression.

## Implementation gates
- Keep **PR #18** experimental and not releasable in its current form. The existing small grid modules, source-keyed portal and recall work are useful engineering prototypes, not the approved final map. **Do not merge them as the final dimension design.**
- Audit prototype teleport behavior, return destinations, safety caps, migration and chunk loading; retain proven helpers rather than blindly transplanting the auto-expanding grid.
- Implement a dedicated Academy anchor + worldgen structure strategy and proper realm surface/noise, clear structure placement restrictions and explicit old-world support.
- Verify through actual Forge game tests, disposable new and old saves, multi-player portal paths and addon present/absent; compile success alone is not gameplay acceptance.
- Keep CurseForge releases and active worlds untouched until owner tests and accepts a test JAR.
- Record scope additions in this document first; favor completing the committed product over expanding its scope.

## The canonical one-line design
**A grand ancient school at the heart of a magical world: study at the Academy, explore its beautiful grounds, journey into nine varied regions, uncover secrets and master the Convergence—without losing your way home.**
