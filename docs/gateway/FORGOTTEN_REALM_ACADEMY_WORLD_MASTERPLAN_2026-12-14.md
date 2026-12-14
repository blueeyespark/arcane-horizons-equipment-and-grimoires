# Forgotten Realm — Academy-Centered World Masterplan (Design Proposal)

> **Scope update — 2026-12-14:** The owner subsequently proposed a stronger academy-only dimension: the school itself is the entire explorable world, containing dungeons, mysteries, secrets and school-specific wings. The older outer-wilderness/nine-region design below is retained as historical context, **not** the current design target for new realms. See [Academy-Only Pivot](FORGOTTEN_REALM_ACADEMY_ONLY_PIVOT_2026-12-14.md). Preserve the legacy biome IDs and existing worlds during migration.

**Date:** 2026-12-14
**Status:** owner-requested design refinement; **NOT implemented or release-approved**.
**Target:** Minecraft Java Forge 1.20.1, integrated into Arcane Horizons: Equipment & Grimoires (`school_equipment_complements`), not a separate dimension/modpack project.

## Design thesis

The Forgotten Realm is a magical **world anchored around one enormous, persistent Academy of Convergence**, historically called the **Forgotten Chapel of Convergence**. This is a restored/reclaimable ancient school-complex, not an isolated small ruin. The Grand Chapel is its central ceremonial heart. A world-shared academy and its surrounding grounds are generated once for that Forgotten Realm save; **all players inhabit the same campus**.

A player enters the realm through the already established nine-school Gateway ritual. On **first entry**, the server randomly chooses one **valid, safe, designed Gateway Chamber within the shared academy**, stores that chamber's stable identity on the player, and always routes **subsequent arrivals to the same chamber** unless it is unavailable and a documented fallback is used. The player's chamber is a personal point of origin, **not an assigned magic school, locked progression class, separate private dimension, or generated new academy**.

The academy provides a protected home-base, a living school with useful rooms, explorable secret wings, and research. Beyond its walls are **nine distinctive magical biomes** with wilderness, villages/ruins, dungeons, dangers, landmarks, and one major sanctuary/trial path for each of the original nine schools. Deep exploration feeds discoveries back into the Master Grimoire / Index and eventually the **Grand Convergence**. Keep Index revelations discoverable, not spoiled in marketing.

## Canonical geography: three connected rings, one dimension

**Layer 1: The Academy interior and courtyard** (center, mostly safe; shared)
- Grand Chapel of Convergence: ceremonial heart, central rune circle/light focal point, high-stakes Grand Convergence; keep the approved Test 10.5 runestone block artwork, Test 12.x gateway geometry and center glow separate from new campus visuals.
- **Gateway Ward:** 6–12 authored portal chambers in different accessible wings (library atrium, observatory, western cloister, student entrance, old study annex, garden archway, etc.). Rooms have separate fixed IDs and safe, non-overlapping arrival bounding boxes; every chamber leads to public corridors, and each contains or links to a valid return gateway.
- Grand Library + Archives: school-indexed Grimoire references, findable manuscripts, research, hidden historical clues; do not reveal all secrets immediately.
- Nine School Studios (teaching/drawing, not nine disconnected builds): core school presence, rune symbols, classroom trials, school-specific colors and architecture. Extra supported addon schools appear via expandable rooms/exhibits or a future annex, using the product-wide school-parity policy; do not falsely claim these rooms are shipped.
- Ritual Studies, Alchemy Labs, Arcane Forge, Engineering/Equipment Wing, Training Grounds, Residence/Dormitories, Dining/Commons, Medical/Restoration Hall, towers/observatory, cloister gardens and botanical greenhouses.
- Older secret chambers, collapsed passages, archive vaults and **multi-level catacombs** under the campus. Their difficulty and puzzle access deepen with exploration; do not make the whole school a hostile dungeon.

**Layer 2: Outer Academy Grounds** (surrounding region, escalating risk)
- Walled gardens, waterworks, ancient statues, paths and bridges, forests, old towers, ruins, observatories, abandoned workshops, early exploration puzzles, minor dungeons and tutorial-grade enemies.
- Multiple walkable exits through gates, tunnels, bridges, cliff routes and optional underground paths. Never imprison users inside campus walls; there are readable paths back and later discoverable return travel.
- Visible sightline landmark (central tower / subtle sky-lit chapel spire) and in-game navigation cues keep exploration approachable without requiring a minimap mod.

**Layer 3: The Greater Forgotten Realm** (full wilderness)
- Nine **existing, named** biome identities (do not rename/save-break): Pyromancer Highlands [Fire], Frozen Dominion [Ice], Storm Peaks [Lightning], Radiant Lands [Holy], Crimson Expanse [Blood], Arcane Plains [Evocation / academy region], Astral Frontier [Ender], Verdant Wilds [Nature], Forbidden Wastes [Eldritch].
- Distinct topography, atmosphere, palettes, material sources, varied hostile/passive creatures, ruins, satellite villages, unique dungeons, dangerous hidden structures and lore. Keep biomes naturally connected rather than nine rigid pie slices.
- Nine base-school sanctuaries, **one authored full trial family** each, with varied puzzle/combat/exploration themes, rewards, and ancient magical history.
- The Eldritch tower / forbidden knowledge branch is intentionally advanced, and the original Nine-of-Convergence ritual remains specifically nine-school lore. Compatible addon schools may add optional content without making the core storyline impossible when the addon is absent.
- No assumed portal links to other unrelated user projects such as the generic dimension aggregator, anime multiverse or Builder's Realm.

## World layout and generation constraints

**One persistent capital per world, never a new school per player.**
- On first realm-generation/initial Gateway access, determine the Academy anchor from a valid region in the realm (seed-stable search or deterministic site selection) and persist its ID, origin, orientation, schema and layout variant in realm SavedData. Use a preflighted build site and generate via tested jigsaw/structure pieces or dedicated structure placement; **do not attempt to paint a giant castle by many independent rare disk features**.
- Proposed scale (tuning target, not a fixed user requirement): roughly **320–600 blocks across** the main campus with multiple navigable floors and linked courtyards; chunk-region preflight/spacing and staged generation are necessary to avoid chunk cascading, giant lag spikes, clipping and partially constructed halls. Generated geometry should remain inside defined structure chunks.
- Architecture: arcane-gothic stone/limestone + deep slate, school-tinted stained glass, manuscript reliefs, worn ancient masonry, restrained cyan/lavender focus glow, unique school sigils, bridges and courtyards. Make it visibly original rather than copying Hogwarts layouts.
- Protect world saves: do not silently replace preexisting GatewayArrival anchors or old player-built structures; legacy worlds retain existing arrivals by default, with opt-in migration after a one-time safety check and backup.
- The realm needs **dedicated noise settings / surface rules**, terrain transitions and structure placement; the current code still uses `minecraft:overworld` noise, and nine biome surface patch features alone do not qualify as finished dimension terrain.
- World settings: choose a configuration for campus size, ruin/academy intactness, spawn frequency, difficulty and structure density with safe defaults and explicit upgrade/version rules; configuration should not alter saved anchors unexpectedly.

## Personal first-arrival contract

1. Player completes valid Gateway activation in Overworld (keep nine runes, mana charge, existing ritual behavior).
2. Server reads saved AcademySavedData; if not created, resolves/generates the **single shared academy** before any spawn is issued. Worldgen failure must fail safely, retaining the player's original world and items.
3. Server reads player persisted `AssignedGatewayChamberId`. If absent: choose one at random from the **currently available, safe arrival rooms**, weighted to avoid repetitive assignment if desired; commit the chosen stable room ID only **after teleport succeeds**. Do not choose a random coordinate within a building.
4. The assigned room has two-block head clearance, valid solid floor, world-border and collision validation, no fluid/hazards or blocked portal, no forced destructive overwrite, and a connected route to the main academy.
5. On subsequent visits, resolve the **same room ID** from AcademySavedData; do not reroll after logout, death, server restart or switching Overworld portal.
6. If room blocked/missing due to player edits or upgrade: use a safe fallback public Gateway Hall and retain the original assigned room ID; report the temporary fallback. Admin-mediated reassignment/repair can be added later.
7. Persist per-player **return ticket to the actual dimension and coordinates left**, respecting the existing server-owned GatewayDimensionTravel contract; school return gateways cannot lose the ticket on failed teleport. Multiplayer must not assign the same physical position simultaneously without collision handling.
8. Optional future convenience: unlock additional fast-travel points, **but never replace the stable home chamber assignment**; keep an accessible return route to Overworld.
9. Never assign a player to a magic school purely by room placement. School learning and spellbooks remain open according to the mod's progression rules.

## Exploration and progression loop

- **Prologue:** First arrival in assigned Gateway Chamber. Discover wayfinding signs, school lore and central chapel. Small tutorial is optional, skippable and replayable in a book.
- **Learning:** Find a damaged chalk inscription in public Academy wing. Inspect/repair with Arcane Chalk and gain first research clue, avoiding forced repeated shrine grinding.
- **First expedition:** Exit to the Outer Grounds; discover ruins, ingredients, a minor dungeon and return path.
- **School expeditions:** Navigate naturally through nine biomes, find school-specific sanctuaries, solve the respective discovery/crafting/chalk/combat challenges and log findings in Master Grimoire / Index. Each school must receive equivalent authored content and presentation quality, even though challenge mechanics differ.
- **Return & improvement:** Use Forge, Alchemy and Library resources to upgrade equipment/research, enhance tools, unlock deeper campus wings and optional travel points. Rooms change by authored unlocks, not by regenerating chunks.
- **Midgame:** Underground campus catacombs, damaged archive, ritual research, Eldritch tower clues and rare area guardians.
- **Endgame:** Nine sanctuary mastery milestones and original school-specific reagents unlock Grand Convergence in Grand Chapel, then later Master Staff gem/socket trials. Keep story revelations mysterious.
- **Replayability:** Distinct saved-room assignments and optional campus layout seeds create personalized origins without splitting world progression, denying schools or duplicating world instances.

## Sanctuary identity examples (new creative proposal; not existing verified trial implementation)

| Biome / School | Trial theme | Key interaction (to design/test) |
|---|---|---|
| Pyromancer / Fire | Heat and containment | Route flames across resistant chalk channels without igniting the arena |
| Frozen / Ice | Stillness and reflection | Redirect frozen reflections, break seals in an ordered sequence |
| Storm / Lightning | Conduction | Connect rune towers via a safe charge grid under environmental hazards |
| Radiant / Holy | Restoration | Purify damaged wards; use healing rather than mandatory damage |
| Crimson / Blood | Sacrifice and restraint | Spend renewable ritual reagents rather than real-life harm or irreversible max-health loss |
| Arcane / Evocation | Control and constructs | Command or counter summoned constructs through a bounded pattern |
| Astral / Ender | Spatial memory | Navigate paired gateways and solve return-position puzzles |
| Verdant / Nature | Balance and growth | Regrow ruined sanctuary circuits via harvestable catalysts |
| Forbidden / Eldritch | Forbidden knowledge | Translate layered ancient glyphs; fight a guardian after learning its counters |

These challenge descriptions are **new proposals**, not established past decisions or working systems. Every trial needs a reward, progression flag and anti-repeat-grind balance, plus tests.

## Architectural migration from current experimental branch

Current source has:
- `GatewayArrival` / `GatewayArrivalSanctuaryBuilder`: **one saved public 13×13 arrival hub**, not yet personal portal chambers.
- `ForgottenChapelFeature`: rare 13×13 hall in Arcane Plains with broken ward.
- `ForgottenAcademySettlementFeature`: rare 25×25 campus outpost/library/dorm/forge/garden and optional catacomb feature, not the central flagship.
- `ForgottenSchoolSanctuaryFeature`: nine biome-specific **exterior** courtyards and first rune attunement stage; no full dungeon trials.
- `ChalkRitualDefinitions`, `SchoolChalkInscriptionBlockEntity`: first step toward namespaced addon-school glyphs, still placeholder art and limited addon ritual support.

**Recommended refactor:**
1. Keep old arrival hub as an **explicit legacy-world fallback**, not the final shared starting destination for new worlds.
2. Introduce `AcademySavedData`, stable `AcademyLayout`, validated `GatewayChamber` pool and player `AssignedGatewayChamberId`; preserve existing return tickets. Test retries, rollback, old-world upgrades and multiplayer.
3. Refactor the current chapel and academy outpost pieces into an authored **central jigsaw structure set**; retain smaller rare ruins, outposts and satellite structures in wilderness with separate identifiers instead of deleting their work.
4. Separate the central protected campus from random natural generation. Build paths/approaches to terrain with biome-aware chunk-safe pieces, not isolated unsupported floating floors.
5. Create the dedicated realm terrain generator/surface rules and central Arcane Plains start territory, then author outer biomes and nine dungeon/structure families.
6. Connect chalk discovery, school-indexed Grimoire/Index information, sanctuary attunement and Grand Convergence with actual progression tests. Full addon-school parity remains a release gate for general mechanisms.
7. Run a **disposable-world integration matrix**: new single player, dedicated multiplayer (two users assign different rooms), relaunch, player death, original portal destruction, blocked chamber, missing addon, old saved world, all nine biomes and full teleport round-trip. Only then consider merge into `main`; reconcile PR #7 conflicts and preserve VS Code modpack work.

## What this design supersedes and what it preserves

**Supersedes (proposal until approved):**
- A small floating public Gateway platform as the only entry design for newly generated worlds.
- A tiny randomly placed Forgotten Chapel as the main start; it becomes part of a much larger fixed world capital.
- A rule that every player arrives at the exact same main hall or that a returning player chooses a different entry each time.

**Preserves:**
- All nine original school rune identities, approved runestone art, ritual circle geometry and central glow.
- The Chapel, library, academy, alchemy, forge, houses/quarters, dining, gardens, crypts, training, old lore, unique boss rooms and research secrets.
- Nine realm biomes, sanctuary mastery and Grand Convergence; server-authoritative travel and per-player return tickets.
- Forge 1.20.1 and integration within **Equipment & Grimoires**, optional addon-school policy, old player-world save safety, and no automatic overwriting of VS Code's separate modpack project.

**Implementation status (2026-12-14):** The proposed first gateway-ward slice is now source-implemented on `feature/academy-capital-and-addon-extensions`: one saved AcademyLayoutVersion 1 capital, four connected/furnished gateway chambers and per-player sticky randomized selection after successful teleport, with version-0 legacy saved worlds untouched. A resource-reload extension catalog can register addon-wing/ruin/dungeon/trial descriptions, but **cannot yet place those structures**. The full 320–600-block campus, jigsaw worldgen, custom terrain/noise, actual addon school art/creatures/loot, dungeon interiors and client/multiplayer acceptance **remain unimplemented**. This is not a release or merge claim.
