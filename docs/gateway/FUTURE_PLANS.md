# Arcane Horizons — Gateway, Forgotten Realm and Future Vision

**Owner planning record — 2026-12-12.** Intended as shared context for ChatGPT, VS Code/Codex, and future collaborators. **Plans are not implementation claims.** Preserve and refine this document as the user makes decisions; do not silently remove ideas. See [Gateway handoff](GATEWAY_HANDOFF_2026-12-12.md) for the recent test-build sequence.

## Core decisions (confirmed by owner)
- The gateway and **Forgotten Realm are built into Arcane Horizons: Equipment & Grimoires**, **not a separate Minecraft mod**. Preserve the existing shared project identity and source conventions.
- Primary game target: **Minecraft Java Edition 1.20.1, Forge**.
- The development goal is an ambitious, polished, playable magical expansion rather than a disconnected feature showcase.
- The Index/Grimoire research and discovery experience should retain secrets; public release notes should not reveal every discovery or hidden mechanic.
- Retain approved art while fixing adjacent defects. The runestone blocks' previously approved **Test 10.5** appearance should not be overwritten merely to revise symbols or ritual circle graphics.
- Existing ROADMAP.md, AGENTS.md, dependency pins, compatibility deferrals, and build/release safeguards continue to apply; this future-facing document does not override them.

## Phase A — Gateway and ritual (active testing)
- Nine school runes: **Fire, Ice, Lightning, Holy, Blood, Evocation, Ender, Nature, Eldritch**.
- A **nine-point star** / geometric ritual circle with nine correctly positioned school-specific runestone altars, a concentric magical inscription ring, detailed inner connections, and a central lit focal point.
- Rune inventory/item symbols must have appropriate school color with subtle surrounding color/halo, in the visual style and quality of established magic runes.
- Preserve beautiful existing outer ring. Fix the visibly **blank square-like interior**, broken or missing segments, excessive empty space and random white dots. Keep details legible at actual in-game texture scale.
- A central convergence heart/portal core; ritual construction and activation must have understandable feedback and not destroy valid completed builds.
- **Portal should actually transfer player to a real dimension**; visually activated texture alone is not a passing test.
- Return travel, safe landing, safe fallback if a destination anchor is missing, sensible server-side validation, persistence and multiplayer functionality.
- Test history: 10.5 approved earlier blocks; 12.3 nine ornate altars; 12.4 convergence heart; 12.5 ritual; 12.6 Forgotten Realm travel preview; 12.7 Forgotten Realm nine biomes/glyph fix; 12.8 described as complete circle. Each historical JAR needs inspection and in-game verification before marking as functional.

## Phase B — Forgotten Realm dimension
- **Nine distinct magical biomes** (previously specified number; exact final biome names, generators and descriptions should be recovered from source/JAR or newly approved, not fabricated).
- Distinct terrain, environmental atmosphere, natural resources and discoverable exploration landmarks; balance beauty with Minecraft traversal and performance.
- Gateway arrival regions and return destinations remain robust over terrain generation, revisits, server restarts, unloads and respawns.
- Magical structures and story locations tied to schools and ancient magic.
- **Nine sanctuary trials** associated with the schools; puzzle/combat/exploration progression and associated rune/ritual discoveries are longer-term goals. Exact trial mechanics are TBD.
- **Forgotten Chapel of Convergence**, part of a bigger discoverable settlement/academy complex: large magical library; wizard houses; chapel; academy; alchemy hall; arcane forge; dormitories; dining hall; gardens; underground catacombs, ritual chambers and secrets.
- Chapel structure should feel like a small multi-building magical village, not a tiny isolated building; include loot and encounters from **all magic classes**. Previously desired threats include enhanced/trial zombies, ordinary zombies, skeletons and sword-wielding skeletons.
- Support modular addon structures, exploration rewards and lore without inventing compatibility claims.
- Secret discoveries, ancient magical history, forbidden research and layered story beats. Keep spoilers optional/hidden in player-facing materials.

## Phase C — School mastery / Grand Convergence
- Evolve the **Master Grimoire** and **Arcane Horizons Index** into the discovery and progression center without making every secret available immediately.
- A **Grand Convergence** or major capstone ritual linked to the nine schools, sanctuary trials and progression discoveries.
- Preserve the previously discussed **Eldritch Rune**, **Eldritch Tower gateway**, forbidden-knowledge theme and Eldritch attunement as future exploration threads.
- Upgrade the **Master Staff** via meaningful rituals and **elemental gem sockets**, with distinctive class-related behavior; final balance and recipes TBD.
- Integration with existing spell-school systems, research and equipment rather than a parallel incompatible progression track.

## Phase D — Original equipment and gameplay content
- Expand original **armor, weapons, tools, shields, Elytra, horse armor**, magical materials, item patterns, sets, crafting, progression and lore.
- Maintain recognizable Iron's Spells compatibility while making Arcane Horizons' authored content distinctive.
- Additional **custom mobs, creatures, NPCs and bosses**, including school-themed encounters and future structure guardians. Exact names, AI and drops are not yet finalized.
- Future rituals, new systems and modular content integrations should be tracked as proposals until approved.

## Phase E — Longer-term world / release direction
- Make the full adventure cohesive from entry ritual to dimension exploration to discoveries, trials and mastery.
- Further dimensions and magical systems are a **future possibility**, not an approved list of named new dimensions; do not assume a specific portal destination beyond Forgotten Realm without a new decision.
- Plan for an **official modpack** once the integrated mod's major systems are playable and sufficiently tested.
- Preserve the distinction between Arcane Horizons Equipment & Grimoires' integrated Forgotten Realm and the user's **other mod concepts** (such as a generic portal/dimension aggregator and anime-themed dimension project). Do not silently merge those projects.

## Outstanding questions / intentionally unspecified
- Exact names and terrain of all nine Forgotten Realm biomes.
- Structure spawning rates, exact sanctuary layouts, guardians and puzzles.
- Precise recipes and gateway activation costs; whether different runestones require progression.
- Detailed Master Staff gem mechanics and balancing.
- Final lore canon, more dimensions, mob/boss rosters and launch scope.
- The integration status of gateway source code / final textures in the repository: **must be verified**, not assumed from chat and compiled artifacts.

## Handoff rules for ChatGPT and Codex
1. Read **AGENTS.md**, **ROADMAP.md**, this file and **GATEWAY_HANDOFF_2026-12-12.md** before altering gateway/dimension content.
2. Distinguish **approved design**, **planned feature**, **test artifact**, **committed source**, and **in-game verified**. Never mark one as another.
3. When user gives a new idea, append a dated entry or update the relevant section. Preserve earlier commitments and record superseded decisions.
4. Create feature branches for implementation; avoid direct conflicting edits and follow normal checks/PR process.
5. Keep working sources, textures/assets, data resources, reproducible Gradle build and regression tests under the same version-controlled repository; do not rely on chat-only images or JARs.
6. Test the gateway in-world, including return travel, world persistence and dedicated server behavior. A visual reference or archive integrity check does not prove it works.
7. Do not publish new release or change license without owner approval; avoid spoilers when writing public descriptions.

## Decisions log
- **2026-12-11:** User established Forgotten Realm as a built-in Equipment & Grimoires feature rather than a separate mod.
- **2026-12-12:** User requested filling the blank-square ritual interior while preserving successful outer and center; then requested inclusion in a testable portal build.
- **2026-12-12:** User requested that all current ideas **and future plans** be stored in GitHub to allow work interchangeably with ChatGPT and VS Code/Codex. This roadmap captures currently recoverable plans; it does not pretend to be a full export of all prior conversations.

- **2026-12-12, Gateway 13 work:** Owner selected Gateway travel, safe return,
  and source integration as the next implementation step. Wind rune acceptance
  remains deferred in issue #5. Nine biome IDs were recovered from Test 12.8;
  see `BUILD_13_HANDOFF.md` for the exact list, recovered assets, registry repair,
  implementation paths and test status. This supersedes the earlier uncertainty
  about biome names; their final terrain/lore and sanctuary designs remain open.

- **2026-12-12, full conversation follow-up:** Added
  [book/storage/ritual/compatibility decisions](CONVERSATION_DECISIONS_2026-12-12.md)
  from the recoverable owner messages, including both addon attunement paths,
  repeated qualifying books, eleven core rune offerings versus nine base
  schools, utility-buff rationale, separate reverse navigation, single-storage
  direction and the Done/Started/New integration queue requirement. Gateway 13
  was installed into the owner-selected regular SMP edit profile, not GPT edit;
  deployment evidence is separate from pending live acceptance.

- **2026-12-14, academy-centered realm design proposal:** The owner proposed an enormous shared Forgotten Chapel/Academy as the Forgotten Realm's starting capital, with a first-entry **random but persistent per-player gateway room**, broad Academy interior and grounds, and free exploration beyond into the nine magical biomes, dungeons and other structures. Synthesized the prior Chapel/Grand Convergence/Index/portal/sanctuary commitments and the new entry idea in [Academy World Masterplan](FORGOTTEN_REALM_ACADEMY_WORLD_MASTERPLAN_2026-12-14.md). **Proposal, not implemented or final release approval**; preserve legacy arrival and shared-world save compatibility.

- **2026-12-14, owner approved the academy world direction and addon expandability:** Implemented a first *experimental* four-chamber Academy Gateway Ward with persistent per-player randomized arrival room assignments on the `feature/academy-capital-and-addon-extensions` branch. Added a datapack-reloadable, provider-aware catalog for future addon school exhibits, academy wings, ruins, dungeons and sanctuary trials, plus read-only diagnostics. The current campus footprint is only the first gateway ward, not the enormous complete school; addon extension structures are indexed but not spawned. See [Gateway Ward/Addon Protocol](ACADEMY_GATEWAY_WARD_AND_ADDON_PROTOCOL_2026-12-14.md) and [World Masterplan](FORGOTTEN_REALM_ACADEMY_WORLD_MASTERPLAN_2026-12-14.md). Preserve old realms, the original Nine ritual, and the independent VS Code modpack branch. Full structure placement and in-game acceptance remain merge blockers.

- **2026-12-14, unified four-part Academy Blueprint:** At the owner's request, consolidated **(1) final Academy-only dimension vision, (2) floor-by-floor vertical/horizontal structure plan, (3) nine fully scoped school-dungeon concepts, and (4) addon Wing & Secret Registry / V2 generation protocol** into [Forgotten Academy Unified Blueprint](FORGOTTEN_ACADEMY_UNIFIED_BLUEPRINT_2026-12-14.md). Current source implements four starting chambers and metadata discovery, NOT giant chunk-safe academy pieces, final dungeons or addon room placement. The older wilderness exploration idea remains historical, and existing biome IDs/saves stay protected.

- **2026-12-14, shared portal identity and always-available navigation:** User clarified that all travelers through the *same physical source portal* should arrive at its *same saved Academy location*, superseding the earlier per-player random room logic for new worlds. Return from great distances must remain available, and hidden realm portals may exit to separate persistent Overworld destinations. Implemented first source-portal link SavedData, safe `academy recall` and `academy leave` commands, and a first discoverable crypt-to-Overworld gate on the Living Academy test branch. Preserve original per-player return tickets, old-world Gateways and previously saved personal room IDs for diagnostics. See [Portal Network and Navigation Polish](LIVING_ACADEMY_PORTAL_NETWORK_2026-12-14.md). **Draft test code, not yet live-accepted**, with real portal activation, multiplayer, save/restart and safe overworld location verification pending.
