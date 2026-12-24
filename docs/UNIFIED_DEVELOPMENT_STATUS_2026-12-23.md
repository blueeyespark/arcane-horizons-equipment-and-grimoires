# Arcane Horizons + New Magic — unified, executable development tracker
**Updated: 2026-12-23** · branch `experimental` · mod ID `school_equipment_complements`

**Canonical current work, not the 234-JAR Gateway17 historical snapshots.**
This record takes precedence over older top-level descriptions in
`docs/CONSOLIDATION_STATUS.md` and `CURRENT_PROGRESS.md` whenever they
still refer to December 15–17 releases. Older files are preserved as evidence.

## Source vs tested vs installed — never conflate

- **Source of current mod:** `experimental`. Combined VS Code pack repairs
  and our Chapel/Chalk/Gateway/Addon runestone implementation share a
  common ancestor; the fast-forward from `625c6e5a` to `2eda0239`
  retained both rather than cherry-picking one over the other.
- **Pinned pack:** `modpack/new-magic/pack.lock.json` =
  `0.12.0-realm19-development`, 387 active JARs, Minecraft 1.20.1,
  Forge 47.4.28, Iron's Spells 3.16.4. Never silently discard or edit
  any third-party original.
- **Most recent owner-played artifact in published evidence:**
  `arcane_horizons_equipment_and_grimoires-5.1.0-realm.19-dev-5603dc2e.jar`,
  SHA-256 `5603dc2e370ef60f196145ded009db762b6765fe6c6b2d134b9ad057ff38b008`.
  **NOT** the latest experimental build.
- **Gameplay evidence:** attempt54 completed 387-JAR initial indexing in
  21.18 minutes, user-driven play/death recovery, save and exit 0.
  It did **not** certify combat, the actual Gateway, Chalk UI, Grimoire
  in-hand pose, fresh-world generation, multiplayer or memory retention.
- **Continuous integration:** Modern/historical portable compilation,
  production-development-command filtering, resource checks, native package
  parity and headless Forge fixtures are independent of a real 387-JAR client.
  A green portable CI run is **not** evidence the exact locked pack has run.
- **Frozen idea/reference branch:**
  `archive/new-magic-jar-reference-2026-12-23`, with 387 original-JAR
  hashes/roster and links to the three byte-containing draft-release ZIPs.
  Preserve it without merging foreign code or media into owner code.

## System-by-system reality and ownership

| System | Already in current source | Still REQUIRED to pass |
|---|---|---|
| Physical Master Grimoire | Five approved VT7 book assets, equipped rendering, Grimoire data, research/Index, Convergence ritual, book tier progression | Exact artifact first/third-person/GUI parity, saved learned-spells/scroll migration, stolen-book recall security, multiuser; no fake autopass |
| Equipment & orbs | Orb limits, native upgrade investment and inherited relic data; 350% category caps | Survival crafting, 100% school-specific resistance thresholds, addon gear and visual pose, persistence across dimensions |
| Arcane Storage & workshops | Existing storage/network classes and workshop hooks | Real 387-pack AE2/RS-style flow, no item loss/duplication, automatic recipe processing, unload/reload |
| Native pack compatibility | 387-pack repairs for Tempo death/mana, JEI indexing, SigilCast catalogs/runes, Tetra, YSM/Epic, quest sync, Elven worldgen, casting & scroll forge, invalid key input | Live casting, combat, respawn, custom animations, large recipes in actual modpack with same owner JAR; retain foreign hashes |
| Forgotten Chapel | Main chapel, scholar buildings, books, tutorial chest, crypt and guarded optional lower archive | Generation in fresh world, entrances/pathing, structures discoverable, guardians/loot fair and not destructive, flying-book polish |
| Arcane Chalk | Three original 3D chalks, Ritual Brush, thin original native glyph art, generic addon school identity and thin-color model | Ground strokes and circles, actual handheld pose, UX/sampling/eraser accuracy, JEI and survival inputs |
| Nine-school Gateway | Original Eight+Eldritch, spell/mana activation, charge effects, 120-tick convergence, dimension collision/travel, safe linked return; fresh permission/ownership safeguards | Correct rune offerings per stone, no land grief, repeat-reset/reopen, reconnect after restarts, two players one portal and saved home mapping |
| Additional runestones | Dedicated Wind with original provider rune, data-driven generic addon runestone, NBT identity and tooltips | Decode live 387 registry before adding dedicated schools; actual addon item recipes/art, item break/drop/re-place, no missing-addon crash |
| Forgotten Realm / academy | Great Eight area and secret Eldritch direction, portal realm entry and ruin structure content | Actual terrain/biome quality, academy discoverability, safe remote return, no worldgen collisions, addon wing expansion |
| Pack performance | Conservative 11-GiB/8-render/6-sim/mipmap0 profile; multiple source/runtime compatibility guards | Reproduce measured memory and lag under full owner JAR, determine 21-minute indexing bottleneck before changing foreign settings |

## Known integrated defects / constraints & corrective work

1. **Build-truth gap:** `gradle.properties` and portable CI use Iron 3.15.6
   / Forge 47.4.10 defaults while New Magic uses Iron 3.16.4 / Forge 47.4.28.
   Do not replace portable matrix with an unverified Modrinth artifact.
   Exact-pack compile and fresh-launch acceptance require a separate lane.
2. **Outdated smoke harness:** previously hardcoded a Windows Forge 47.4.10
   bootstrap, 4-GiB heap and 360-second timeout; now derives locked Forge
   bootstrap, uses portable OS paths, configurable memory/timeout, verified
   immutable JAR reuse. The Python static check ensures old settings cannot
   silently recur; the new smoke harness itself still requires full binary test.
3. **World mutation / protection:** runestone charge, portal creation and
   reset require per-player edit permissions before spending rune or mana,
   and convergence re-checks caster presence/claims before creating veil.
   Forge permission mechanisms outside vanilla's `mayInteract` need actual
   integrated server and claimed-land acceptance.
4. **Actual previous runtime faults:** Tempo cooldown + mana-reserve reads
   after player removal; YSM/Epic interaction; JEI memory/index pressure;
   SigilCast unknown-school nulls; Tetra schema; oversized quest sync;
   loaded-worldgen and input poll errors. Existing owner-only adapters
   preserved. Do not undo their repairs when working in Gateway classes.
5. **Asset/creative parity:** approved v10.5 nine original rune textures
   retained; no internal floor glyph in owner Creative tab. Modded JEI
   visibility and addon bound-identity tint in item/world still require play.
6. **Build artifacts:** CI modern and historical artifacts expire (14 days);
   a compiled JAR from a previous SHA must never be presented as current.

## Sequence of required acceptance, no feature inflation before stability

**Gate 0: source build.** Passing exact-head CI checks (both Forge profiles,
GameTests, native parity, dev-command packaging). Inspect failure logs and
repair *root* issue. Never tag as release from queued/cancelled runs.

**Gate 1: exact 387-JAR staging.** On a disposable profile verify all
third-party hashes match lock, stage *only* the newly compiled own-mod JAR,
back up the old JAR by hash. Launch exactly Forge47.4.28 / Iron3.16.4.
Use the locked conservative settings; don't alter other archives.

**Gate 2: first 30 minutes of play.** Startup, JEI full index, create/open
fresh world, save/reload, death/respawn, basic Iron spell casting and typical
combat, measure actual process/private committed memory. Recheck if
client crashes, hangs, OOM or native key errors recur. No blanket claim
that 21-min startup was fixed just because CI succeeds.

**Gate 3: our mod.** Original physical grimoire, scroll imports and earned
spell retention; upgrade-orbs limits and inventories; storage no-loss;
Chapel discovery, archive, and chalk sample puzzle; Wind rune/blank rune
survival route; nine-school portal cast, linked travel and return; server
reboot; independent second user and access denial. Capture precise issues.

**Gate 4: polish/release.** Profile costly particles/books/worldgen; maintain
approved item models; render and compare textures; produce **one** tracked
candidate JAR with its git SHA, SHA256, pack-lock owner entry and rollback
instructions. Leave `main`, `release/stable` and the original 387-JAR
reference unmodified until owner acceptance.

**Development contract:** all code changes in Arcane Horizons; no editing,
shipping, flattening, or rebranding original third-party mod archives.
Each feature must have a named source path and a testable acceptance gate.
