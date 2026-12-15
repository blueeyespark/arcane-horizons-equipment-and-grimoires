# Living Academy Playtest 01 — Tester Handoff
**Minecraft Java 1.20.1 Forge — Arcane Horizons: Equipment & Grimoires**
**Status:** experimental, test-only, not a complete infinite castle or public release.

## What this candidate actually adds

- Uses the integrated real Forgotten Realm dimension (`school_equipment_complements:forgotten_realm`) and established nine-runestone Gateway.
- Creates one shared four-chamber Gateway Ward for **new test worlds**. Every first visitor is assigned a random safe chamber and subsequent visits remember it; pre-existing Gateway arrival worlds stay on their original hub.
- In the Forgotten Realm, walking down a main central corridor toward an open outer edge asks the server to create a connected **17×17 academy sector**. All sectors are tracked in `arcane_horizons_living_academy_sectors_v1` SavedData and do not regenerate over player changes.
- The module palette includes a book-lined **Grand Library**, an **open-sky Cherry Courtyard** with plants and student garden props, a functional **Arcane Workshop** with smithing/forge/alchemy stations, a small **Forgotten Crypt** with atmosphere, and additional named magic-themed rooms (Nature, Fire, Ice, Lightning, Holy, Blood, Evocation, Ender, Eldritch). These are first-pass vanilla-block architectural prototypes, **not complete nine-school puzzle/guardian dungeons**.
- All modules are connected with narrow stone bridges protected by low sidewalls, maintaining passage into and out of outdoor courtyard sectors.
- Expansion can also be requested by an operator; any occupied room/corridor site is rejected. Generation stops at **48 sectors** in this first test to bound performance. This is deliberately **not literal infinity**.
- Optional addon definitions and school registration are recognized by existing `AcademyAddonExtensions`, but real addon templates/items/mobs are **not yet dynamically placed** in sector rooms.
- The dimension still uses the existing realm terrain and nine biome resources; the finished school-only noise/terrain contract is pending.

## How to test in a disposable instance

1. **Back up your world and profile.** Use a new throwaway Minecraft Java **1.20.1** Forge instance. Do not mix multiple versions of `school_equipment_complements`. Use the exact portable candidate JAR built in CI for this branch plus its required dependency mods, not a historical Gateway-only JAR on top.
2. Open a **fresh test world**, activate the existing nine-school ritual Gateway (or use the project's established development Gateway testing procedure). Actual activation must teleport into `school_equipment_complements:forgotten_realm`.
3. You should appear in one of four distinct assigned Gateway Chambers, with shared corridors and a return veil nearby. Visit the Chapel/Gateway court and identify corridors extending east/west/north/south.
4. **Walk along a public corridor toward its outer end.** On the server's 60-tick check (about once every three seconds for that player), a room should be generated if its site is safe and the test sector cap has not been reached. You should see a real 17×17 building/courtyard with floor, walls, roof or open sky, features, and a connecting walkway.
5. Optional operator commands in the realm:
   - `/arcane_horizons academy sectors` — report the number of saved generated sectors.
   - `/arcane_horizons academy expand` — generate a single eligible next sector without walking; **requires operator permission 2**.
   - `/arcane_horizons academy chamber` — show your permanent Gateway Chamber.
   - `/arcane_horizons academy addons` — show optional addon definitions that the catalog recognizes; **does not mean addon buildings spawn**.
6. Repeat expansion, especially until a Grand Library, outdoor Cherry Courtyard, Arcane Workshop, and Forgotten Crypt have been built. Travel from indoor sector to outdoor courtyard and back through its door. Inspect the guard rails.
7. Return via your room's Gateway veil to the real Overworld departure point. Re-enter: the same Gateway Chamber ID and original generated sectors should remain. Reload the save and repeat.
8. With two players on a dedicated server, verify one shared school and independent room assignments, portals and return tickets.
9. Try placing blocks in a candidate new sector or block an existing sealed wall before building a neighboring sector; expansion should reject occupied destinations rather than overwrite player work. Do not test with valuable builds.
10. Inspect server logs and report missing doors, cut-off paths, bad terrain collisions, crashes, dropped frames, softlocks, unexpected new villages and broken return positions, with seed and coordinates.

## Explicit prototype limitations

- The **48 module test ceiling** is an intentional performance and acceptance limit, not the final design promise. A real scalable, chunk-safe jigsaw/sector generator and better outdoor terrain integration are next.
- Current prototype is **building-block implementation**, not full-featured architecture or visual polish. No authored nine boss trials, long secret chains, dynamic player plots with ownership, impossible-room teleporters, NPC life simulation or full academy lore yet.
- Existing older realm saves do **not** automatically gain this new Gateway Ward. That is deliberate to avoid overwriting player-built structures.
- Missing addon mods can still cause Minecraft missing-registry/block risks independent of our catalog. Back up before removing mod dependencies.
- A successful static check, compile, GameTest, or JAR upload does **not** prove the in-game exploration cycle is free of hazards. User testing is required.
- Normal Forge chunk storage and world border rules apply. This prototype should **never** be promoted as an endless playable finished mod.

## Developer validation

CI workflow `.github/workflows/forgotten-realm-prototype.yml` checks `tools/check_living_academy_playtest.py`, previous Gateway/chalk/realm validators, Java 17 portable `check build`, and a Forge headless Gateway GameTest, then uploads the **candidate JAR** in GitHub Actions artifacts.

Only use a JAR from a green workflow run on `feature/living-academy-playtest-01`. Do not install in Yay, live SMP saves, or publish to CurseForge before separately validated compatibility and owner approval.

## Polish pass — 2026-12-14

After the first green Forge playtest CI run, the exploration architecture received a focused usability pass:

- The first Gateway-to-sector bridge now includes the previously missing central threshold blocks, and the original end fence is opened only once a safe adjoining sector exists.
- New worlds keep the approved nine-runestone central ritual floor; the academy public road does not replace it.
- Public corridors have their four cardinal exploration arms and perimeter guardrails, so unexplored ends are recognizable.
- Once the authored first tour of thirteen themes is complete, the theme scheduler forces an outdoor Cherry Courtyard regularly (every fifth additional placement) with an occasional conservatory, instead of risking long streaks of enclosed rooms.
- Courtyards include additional planted beds, rooted dirt, low flower gardens and a small walled ornamental water basin off the central crossing. The main paths remain dry and accessible.
- The player-modified parent wall must retain expected academy-generated blocks before a new connecting door is cut through it, or expansion is rejected.
- The initial 48-sector cap and **metadata-only** addon catalog remain unchanged.

**QA checks to prioritize:** inspect first north/south/east/west bridge openings, verify the old Gateway circle is intact, and approach the new outdoor courtyard from both adjacent sectors. Ensure the planter/fountain leaves exit paths clear. Repeat after saving and restarting. These are source-level improvements and still require in-client acceptance.


## Portal network / emergency navigation follow-up

**Source Gateways now identify the arrival**, not the player. Multiple travelers entering one physical source portal are routed to a single saved room. The formerly randomized personal room choice is kept as historical data for existing player saves but is no longer authoritative for new physical gate mappings.

Test-safe return routes:
- `/arcane_horizons academy recall` — non-operator command: safely teleport to the public Academy court without losing the original return ticket.
- **Academy Recall Sigil** — survival-craftable equivalent of recall: shape **P / AEA / P** (rows ` P `, `AEA`, ` P `), with P=paper, A=amethyst shard, E=ender pearl. Right-click inside the Forgotten Realm to return to the court; item remains in hand. The temporary icon reuses vanilla Ender Eye art pending original art approval.
- `/arcane_horizons academy leave` — non-operator emergency exit that uses the player's original source-portal landing, personal ticket as fallback, and last-resort safe Overworld spawn.
- `/arcane_horizons academy links` — show how many source Gateway and crypt exit links have been remembered.
- The Forgotten Crypt sector includes a discoverable 2-block **ancient return veil**. It chooses a safe, persistent Overworld surface landing and later sends every user of that same crypt gate to that destination. A real Overworld receiving-gateway structure is still future work.

**Acceptance warning:** Test the same source gate with two players, their return location, Sigil crafting/use, returning from far-away academy areas, portal exit persistence across restart, and blocking the Overworld landing. Realm generation itself remains a limited 48-sector prototype, **not** the full polished dimension.
