# Experimental reference playtest — New Magic Mod Pack

**Branch:** `experimental`. **Status:** candidate only, NOT an approved release. This is an early gameplay reference, not completion of the nine school dungeons or Grand Academy.

## Candidate promotion gate (must use the same exact commit)
1. Record `git rev-parse HEAD` and make sure it matches the green GitHub Actions CI and Forgotten Realm integration acceptance workflows.
2. Download `product-modern` only from that exact **successful** CI workflow run. It contains `modern.jar`; rename only the **copy** for local identification, not the internal mod id. Do **not** use `product-historical` in New Magic.
3. Compute SHA-256 of the JAR and record the exact commit and artifact SHA-256 in playtest notes. The portable modern CI profile uses a different Iron dependency than the recorded New Magic owner profile; portable CI by itself is NOT proof of 3.16.4 compatibility. Verify the actual mod metadata/dependency range before boot.
4. Work only in a **new, disposable duplicate** of the New Magic installation. Back up the original save(s), mods, configs, and lock. Preserve all 233 third-party JARs **byte-for-byte**. Remove only the old Arcane Horizons JAR in the duplicated profile and replace it with the candidate once (avoid two jars with the same mod id).
5. Compare names and SHA-256 hashes of all unchanged foreign mods against the approved `modpack/new-magic/pack.lock.json`. No edits to foreign JARs, configs, or assets. Do not rewrite the live pack lock, installation status, or main/release branches based on candidate testing.
6. **Stop and report** on a failed CI lane, duplicate mod id, missing dependency, failed Forge client or server boot, damaged save, rollback failure, severe rendering failure, or item duplication/loss. Save `logs/latest.log` and crash reports without leaking private tokens or player details.

## Minimal first playable reference — fresh world
- Boot Minecraft **1.20.1 / Forge 47.4.28 / Iron's Spells 3.16.4** with the full recorded New Magic profile. Confirm no errors or missing mod IDs.
- Verify the physical Master Grimoire renders correctly in world, first person, inventory and GUI. Open native spell browsing, index, learning and at least one real compatible spell cast; record any addon mismatch.
- Create a **new throwaway world** and build/activate a real Gateway. Verify persistent source→destination, safe Academy arrival, return, and craftable recall. Close and reopen the world: the linked destination and original return point must survive.
- Explore generated school terrain and find multiple real runestone sanctuaries. Each should retain its school focus and optional underground archive (archive may intentionally skip unsafe terrain). Check that the entrance is actually navigable, no floating stair blocks, that loot manuscripts have readable pages and no chest/save corruption.
- Read the public Library manuscript, request a study manuscript and check that visual flying books cannot be picked up or multiplied. Confirm the secret Ninth Seat requires the eight authentic school records.
- Bind a deliberately owned Grimoire, transfer its actual physical stack to an online tester, recall it, and verify **one** physical stack, same BookId/NBT and no research loss. Test full-inventory refusal and a normal logout/rejoin. Do not rely on recovery from offline inventories or unsupported external backpacks.
- Confirm JEI/recipe and keybind menus load with the full pack; verify no additive or missing duplicate inventory JAR.

## Multiplayer / persisted world gate (separate from first smoke)
- On a dedicated test server use **two** players with the same exact Gateway: confirm both share the same saved destination and can independently return home.
- Test two scholars reading the same manuscript, book reservations, genuine school-specific spell casts and one-time attunement.
- Copy an existing non-production save, test portal travel and save/reload without silently regenerating or destroying player structures. Older worlds need not retro-generate new buildings.
- Attempt bound Grimoire use from a nonowner in native slots and Curios. Supported recovery must remove the source stack before delivery; no invisible copy or duplication.

## Evidence to capture
- Commit SHA, workflow run URLs and results, candidate JAR SHA-256, Forge/Iron/Arcane version, list of third-party JAR checksum differences (must be empty), fresh-world seed, save backup.
- Separate Pass/Fail/Blocked/Not-run for: boot, GUI, casting, both Gateway directions, save/reload, nine school lore, vault entrances, Library displays, Grimoire bind/recall, two-player shared portal, and addon interactions.
- Screenshots and sanitized relevant log lines for failures; record coordinates and a reproducible input sequence.

## Definition of done
**Reference-ready** = exact-head CI + Gateway acceptance green, real candidate JAR available, no compilation/test regressions and a successful isolated local New Magic startup. **Release-ready** additionally requires owner/client visual acceptance, multiplayer/persisted world + content tests, third-party checksum parity and explicit promotion approval. Never equate a green portable workflow with full 234-JAR runtime certification.

**Important worldgen caveat:** the terrain guard rejects ores, obvious structures and unknown blocks, but vanilla stone/dirt may be player-placed and cannot be distinguished from natural blocks by BlockState alone. The guard is NOT a guarantee against every player structure; test fresh untouched chunks and do not run this candidate on valuable worlds.


## Operator-only in-mod testing commands (added after Reference 1)

**Available only in a newly compiled experimental build containing the test-command commits.**
The previous reference JAR (`ac189f71`) does **not** include them. Enable cheats in a disposable
single-player test world or grant operator level 2 on a dedicated test server.

| Command | Purpose |
| --- | --- |
| `/arcane_horizons test help` | In-game quick reference |
| `/arcane_horizons test enter` | From another dimension: initialize or reuse the real saved Academy, transfer to a safe Academy floor, and save an authentic personal return ticket |
| `/arcane_horizons test status` | Print current dimension, biome, and saved Academy origin |
| `/arcane_horizons test academy` | Safe return to the saved Academy from elsewhere in the Forgotten Realm |
| `/arcane_horizons test leave` | Use the personal return mechanism to exit the Realm |

**What they do not do:** hand out research, unlock schools, fake a portal ritual,
duplicate books, alter another mod, or create a Gateway source link.
Test the real nine-runestone/mana ritual separately: operator shortcuts are for
exploration/visual diagnostics, NOT proof that ritual activation works.

**Acceptance:** on a fresh disposable world, `test status` before entering says
Academy uninitialized; `test enter` initializes a real Academy and lands safely;
`test status` reports the modded dimension and biome; `test academy` works
after moving away; `test leave` returns safely to the original world.
Save/reload and repeat, verifying no duplicate Academy construction.
Test denied commands without cheats and a second player's independent ticket.
**Do not use raw /execute in ... tp as the Academy test:** it bypasses the
persistent Academy creation and return-ticket flow.


## Ritual scaffold (new experimental builds only)

In a **disposable creative/cheats-enabled world**, fly to a completely empty 19×19
area with at least seven blocks of vertical clearance. Stand/fly at the exact
height you want the Mana Focus *beneath your feet* and enter:

`/arcane_horizons test gateway`

The operator-only command fails without changes if any block in the inspected
19×19×7 volume is occupied, outside the world border, in unloaded chunks, or
if a required Arcane Horizons runestone is missing. On success it builds a
temporary deepslate/calcite floor, real nine-school runestones at the canonical
ritual positions with **charge 2**, and the genuine Mana Focus. It does NOT
create a portal veil, simulate a cast, modify other mods, or change a normal
player's research. Cast an actual Iron's Spells spell while standing on the
focus; the original convergence handler must then complete. Right-click the
focus for rune/portal obstruction diagnostics. If the command refuses an
area because of trees, ground, buildings, or unloaded chunks, **do not clear
a valuable location**; choose an empty test area. This scaffold is not the
owner's final approved decorative ritual-circle design and must not be
represented as completed worldgen.

Separately test `/arcane_horizons test enter` for Academy visual inspection
without a full portal; it deliberately doesn't certify Gateway mechanics.

**Do not use the original reference JAR** for these commands: they were
added in later commits. Only a new green CI artifact containing the exact
command commits can execute them.


## Temporary testing commands — MUST be disabled for publication

Development artifacts built on `experimental` include a removable resource marker,
`arcane_horizons_test_commands.enabled`, which allows operator-only
`/arcane_horizons test` commands to register. These are **not** gameplay content,
and remain absent from the normal non-operator command tree.

New: `/arcane_horizons test ritual` checks the genuine Mana Focus beneath the
player's feet and reports missing charged runestones and blocked portal space
without altering a single block, spending mana, casting, or spawning a veil.
Use `/arcane_horizons test gateway` on a fully empty disposable testing area to
construct the genuine nine-rune activation scaffold. Both require cheats/OP.

**Before publishing:** build from an approved source revision with
`./gradlew clean build -PproductionRelease=true`. This strips the development
marker, disposable `GatewayTestArena.class`, and complete
`AcademyDevTestCommands.class` debug command dispatcher from both the thin
and shaded products. On the exact candidate JAR run
`python tools/check_testing_command_packaging.py --mode release --jar path/to/candidate.jar`.
A dev JAR can be audited with `--mode dev`. The release check **must pass**
before anyone uploads to CurseForge or updates `main`/`release/stable`.
The standard release acceptance gates (modpack startup, worlds, graphics,
multiplayer, hashes) remain mandatory; passing this check alone does not
certify gameplay or full pack compatibility.

Never delete test-related **source files** while debugging an experimental build;
the packaging switch is deliberately reversible. Before an actual release,
remove the debug command sources only if desired after a full code review.
Never ship a development artifact to ordinary players as a release build.


## Chapel + chalk + real Gateway milestone — developer acceptance (not yet owner tested)

**Do not install this revision into the main modpack until the exact-head
modern build and headless tests pass.** Use a disposable 1.20.1 Forge world.

### Forgotten Chapel

1. `/arcane_horizons test enter` initializes the real Academy; use
   `/arcane_horizons test status` to confirm the Forgotten Realm.
2. Find an empty, reasonably flat 13x13 stretch with solid, dry ground and
   ten clear blocks above. Stand at the intended chapel interior floor height;
   run `/arcane_horizons test chapel`. The optional developer preview skips
   the native Arcane Plains biome gate **only in the operator command**;
   normal worldgen keeps its original biome constraints.
3. Inspect the chapel roof and stained glass, seats, altar, bookshelves,
   manuscript chest, and center Evocation chalk circle. If the two side plots
   were safe, the Chapel also contains paired book galleries with open nave
   passages. If the lower terrain was safe, a trapdoor at x+4,z-2 leads down
   the ladder to an optional underground scriptorium. The dev command reports
   whether both optional sections were generated. A skipped annex must NOT
   overwrite terrain or be incorrectly reported as built. Verify the manuscript
   `The Broken Convergence` explains why the east connector is missing.
4. Repair the east line using Arcane Chalk in LINE mode. The writing tool
   now automatically snaps the connection to the horizontal axis when it
   touches the ritual center; all freehand lines still follow player facing.
5. Inspect the center with empty hands, then test the real Convergence Ward
   with amethyst in the offhand. Verify it still consumes mana and ingredient
   in Survival, grants only its documented nearby absorption, and never
   opens the nine-school Gateway. Inspect missing-line guidance and restart
   behavior. No gameplay unlocks are granted by the chapel chest.

### Chalk writing palette

On an empty flat plot with a solid floor, run
`/arcane_horizons test chalk`. The 9-column by 4-row sample shows every
school's approved glyph in row 1, plus tinted straight lines, quarter arcs
and small circles in rows 2-4. The nine palettes use Forge block color
tinting, not copied textures or replacement rune artwork. The test command
will reject occupied, unsupported or unloaded positions **before** drawing.
Check the white/quartz-based chalk mark against both light and dark floors;
check color differentiation, rotation, joining orientation and Survival
durability. Real chalk placement remains the normal gameplay path.

### Portal to the dimension

1. On a separate empty overworld test plot, run
   `/arcane_horizons test gateway`, then
   `/arcane_horizons test ritual`. The authentic nine runestones must show
   9/9 and an unobstructed portal opening.
2. Cast a REAL, enabled Iron's Spells spell while standing on the Mana Focus.
   Watch the nine different school particle streams converge during the
   six-second sequence. On completion, the real 5x6 veil should open and
   an *optional* 7-wide magical deepslate/amethyst arch should appear.
3. Repeat on another disposable plot with an adjacent non-air frame-position
   block: the portal must still activate normally, but **must not overwrite
   adjacent blocks** to create the optional arch.
4. Enter the veil: the normal Gateway must link to the Academy, not to
   arbitrary /execute coordinates; check shared source-gate chamber identity.
   Return using `/arcane_horizons academy leave` or the actual return portal.
5. The `test enter` command remains an emergency world-view shortcut,
   not evidence that the real portal ritual is correct.

### Publication boundaries

Development-only `/arcane_horizons test chalk`, `chapel`, `gateway`, `ritual`,
`enter`, `academy`, `leave`, `status`, `help` are gated and packaged
out by `-PproductionRelease=true`. Release JAR inspection must prove the
development command dispatcher, scaffolding class, and marker are all gone.
The optional portal arch and authored chapel improvements **are actual
gameplay features**, so they remain in normal published builds.


## Occultism-inspired chalk usability pass (independent Arcane Horizons implementation)

Research reference: the public Occultism Dictionary of Spirits uses in-world
pentacle formation previews, distinct chalk choices, and a brush to erase
marks. We are adopting **the usability principle**, not its source, assets,
pattern identities, spirits, altar progression or recipes. Arcane Horizons
keeps its nine native schools, authored Convergence Ward/Restoration Bloom,
and its real mana/catalyst checks.

New gameplay improvements for the NEXT unverified experimental build:

- Nine chalk GLYPH models are original thin mark-only procedural figures,
  replacing the previous *entire runestone stone-face* placeholder textures.
  The 10.5 runestone blocks themselves remain untouched.
- Chalk glyphs, LINE, ARC and CIRCLE models now use individual school-color
  tints; symbols retain their distinguishable shapes.
- All floor chalk remains visually paper-thin and non-colliding, but its
  selection surface is now 1/16 of a block high instead of 0.125/16, making
  inspection/erasure practical.
- **Sneak-use held chalk on an Evocation or Nature ritual center** to toggle
  a **30-second in-world projected formation**, repeated every second. Each
  required school glyph receives its own colored hint and each connection a
  pale hint; missing positions are brighter. Sneak-inspect again to hide.
  Walking away, changing dimension, logout or timeout cancels the preview.
  It cannot create blocks, bypass research, spend mana or complete rituals.
- Empty-handed inspection of an incomplete ritual also displays a single
  full formation preview and an exact verbal directional instruction.
- Connecting LINEs auto-align to the central ritual's cardinal axis when
  placed immediately next to the actual center, but freehand paths retain
  manual facing. Survival chalk wear and item costs still apply.
- The removable `/arcane_horizons test chalk` palette previews the nine
  glyphs and all three geometric stroke families on an empty 9x4 site.
- `tools/verify_chalk_models.py` checks all glyph assets and is wired to CI.
  A passing static test is not a verified client render.

**Known unfinished work:** A dedicated library-grade UI, Occultism-style
persistent ghost-block multiblock overlay, proper original transparent PNG
line textures, improved tool icons and non-rectangular stroke meshes are not
claimed complete. The first thin procedurally modeled glyphs are a genuine
improvement over full stone-face textures, but need owner visual approval.

Portal testing update: real Gateway activation now announces whether the
optional arch was safely built or intentionally skipped; the five-wide veil
and realm travel logic remain unchanged. The Chapel's optional paired galleries
and optional scriptorium require gameplay accessibility review before the
feature can be labeled finished.


## Final polish before Chapel/Chalk/Gateway owner acceptance (new experimental)

- Chapel placed-feature rarity improved from **1 in 38 to 1 in 24 attempts**
  in fresh Arcane Plains worldgen. Strict natural-ground/empty-space checks
  still apply, so this is NOT a guarantee that one spawns in every 24 chunks.
  The old-save terrain is not retroactively changed.
- Chapel roofs include a luminous amethyst-and-sea-lantern crown, and the
  interior gained stained-glass oculi, nave ribs and processional lamps.
  Review silhouette from the outside and aisle clearance inside.
- The Gateway **developer-only** `/arcane_horizons test gateway` arena now
  includes nine true Arcane Horizons glyphs plus four chalk connection markers
  in addition to the original charged rune blocks. Decorative chalk is
  intentionally **not** a fake substitute for the nine-runestone requirement.
- **Eyedropper usability:** hold any chalk and sneak-click an existing mark
  that is not the center of a known ritual to copy its school and stroke
  mode without spending durability. Sneak-clicking an Evocation/Nature
  ritual center keeps its formation-preview function. Loaded addon-school
  inscriptions can also be sampled, but unsupported addon providers are
  not invented. The saved V1 eraser migration remains unchanged.
- A dedicated Forge GameTest now covers legacy school/arc sampling and
  durability, in addition to the existing ritual preview and Chapel lore
  checks.

**Test order after exact-head CI is green:** (1) create new disposable world,
(2) `test chalk` palette and eyedropper/brush functionality,
(3) `test enter` then `test chapel` and its optional annex/crypt,
(4) `test gateway` plus real spell-cast convergence and return.
Only then can owner screenshots and feedback settle the final visuals.
Never move to main or publish because of a static pass alone.


## Chalk / Chapel / Gateway — visual improvement checkpoint

### Why Occultism was a useful reference

Published ritual scenes show large high-contrast WHITE marks, individually
recognizable curved symbols, negative space around the altar, and readable
peripheral candles and pedestals. Earlier Arcane Horizons chalk was too
blocky and small, even after removing the full runestone-face placeholders.

This revision gives nine original school glyphs and all three geometric stroke
families connected line geometry with a crisp untinted white outer outline
and a softer school-color inner stroke. The layers render close to the floor
using native Forge block tinting. We do not port any Occultism code, assets,
textures, ritual recipes or progression. Approved 10.5 runestone art remains
untouched.

In-game acceptance after CI: run /arcane_horizons test chalk on grass,
deepslate, oak planks and white quartz. View all nine glyphs at 3 blocks
and 15+ blocks. Inspect symbol distinction, rotated arcs, z-fighting,
overlapping layers and shader/resource-pack compatibility. JSON verification
does not establish visual quality. Owner sign-off is required.

### Chapel architectural progress

The nave has matching rooftop bell turrets and a luminous crown. The optional
underground scriptorium contains one bounded guardian from Iron's Spells,
falling back to vanilla skeleton if unavailable; the ceiling placement
keeps the ladder and manuscript chest accessible. The Chapel's broken east
chalk line and readable instructions remain in place. Library galleries
and crypt are still optional: terrain-safety checks can skip them. The
approach path will not pave valuable player-built storage or foreign blocks.

### Real portal — two-sided identity

The source Gateway still requires all nine actually charged runestones,
300 additional mana in Survival and an authentic Iron's Spells spell.
The real six-second convergence opens a five-wide six-high veil; when space
permits a seven-wide arch forms around it. While open, visible portal blocks
produce low-density native client enchant/end-rod shimmer without server
network churn or external shader hooks.

Newly created return courts in the Forgotten Realm also gain a luminous
matching arch and four school floor glyphs; the existing 3x3 return veil,
saved origin, safe landing and player return tickets remain unchanged.
Previously generated courts are NOT rebuilt over player edits. Verify
outbound travel, recall, normal return, persistence after restart, and
shared destination with two players using the same source gate.

Temporary developer commands remain separate and omitted from production
JARs by -PproductionRelease=true. The owner has not yet in-game approved
these three components.


## Detached Chapel estate and clarity fixes — experimental, unverified

The Chapel now optionally generates **two detached study buildings** across
a paved forecourt south of the nave when all required terrain is safe:
a scribes' guesthouse (lectern, paired written curricula, bookcase) and a
Foundation workshop (smithing and brewing stations plus eight common
school-reagent samples: Fire, Ice, Lightning, Holy, Blood, Evocation,
Ender and Nature). This is intentionally lore and modest reagent loot:
no native spell scroll or attunement is awarded.

Placement of both houses and the shared courtyard is a single all-or-nothing
operation. The plot must be flat with naturally safe flooring and replaceable
volume; any chest, unknown modded block, liquid, chunk boundary failure or
out-of-bounds spot aborts the detached-building operation without affecting
the core Chapel. The optional cellar receives one previously supported
limited archive-guardian spawner without closing its ladder or book chest.
Run /arcane_horizons test chapel in a fresh disposable Forgotten Realm
development world: the response now tells you independently whether the
paired libraries, cellar and detached scholar houses actually generated.
Exterior silhouette and interior pathing remain owner-approval work.

The **Gateway return court**, when first initialized in new test saves,
also has a matching amethyst/crying-obsidian arch and four school-floor
inscriptions. Neither the source-mana ritual nor pre-existing saved Academy
arrival addresses changed. The active Gateway veil now emits client-only
subtle shimmer. Test both the normal ritual and the recall/return pathways.


## Held-item chalk overhaul — subsequent dev candidate (pre-owner testing)

The previous three chalk **item** models were not real chalk at all:
Arcane Chalk used vanilla bone meal, Infused Chalk used the amethyst shard,
and Ancient Chalk used the echo shard. Their ground drawing assets were
separate. The user explicitly wants the ITEM in the player's hands improved,
not only the floor sigils.

New original held-item models:
- Arcane Chalk: pale calcite/quartz-style chalk stick with a wrapped collar.
- Infused Chalk: refined white magic writing stylus with amethyst band.
- Ancient Chalk: darker blackstone/gilded stylus and rune-like nib.
- Each is now actual small 3D item geometry, with distinct first-person,
  third-person, inventory GUI, dropped-ground and item-frame transformations.
- All three share the live nine-school palette: item-color tint index zero
  tints the nib and sigil accent based on the selected chalk school in the
  stack's existing NBT. Cycling schools changes the item accent immediately
  without altering durability or creating new item IDs.
- A **dev-only** command /arcane_horizons test tools grants the three real
  chalk items plus the Ritual Brush. The existing /arcane_horizons test chalk
  builds a 9x4 floor-glyph matrix for side-by-side evaluation.
- The real Forgotten Chapel manuscript chest now contains genuine Arcane
  Chalk and a Ritual Brush so a first-time explorer can actually repair
  its missing eastern line without leaving to craft a writing tool.
- The Gateway's optional source arch is now idempotent: reactivating a
  reset veil reuses matching existing arch blocks; any unrelated adjacent
  chest still prevents decorative frame changes. The actual portal and
  return mechanics are not replaced.

**Visual acceptance once exact commit passes CI:** inspect all three
held items first-person, third-person, inventory and item frame; change the
selected school to confirm the visible nib color responds; verify no upside
down grip, occluded symbol, missing item model or unexpected huge model.
Run the Chapel and actual 9-school portal acceptance steps after this.
Do not replace the previously downloaded reference JAR with this source
revision until successful current-head compilation and actual in-game tests.


## Current pretest build milestone — held brush, guarded Chapel wing, active runestones

The entire testing command set remains removable. Improvements since the
last documented candidate include:

- Fixed a real Java compile failure in the chalk tooltip (shadowed variable).
  This is a source fix, **not proof of green CI** until exact-head checks pass.
- Replaced the Ritual Brush's default vanilla item sprite with an original
  small 3D hand-held brush, with GUI, dropped, and first/third-person poses.
  The resource validator now specifically asserts the real model exists.
- Charged nine-school Runestones now emit restrained school-aware CLIENT-only
  ambient particles, without changing their approved textures. Charge level
  still exclusively controls real gameplay effects.
- Optional **connected second lower Chapel archive**: its passage leads from
  the original ladder-accessible scriptorium to a separate 5x5 manuscript
  chamber containing a vanilla Zombie spawner with bounded rates and a
  modest journal chest. An unsafe ore, modded block, fluid, missing floor,
  unloaded footprint or absent scriptorium skips the entire second room.
  No unrelated mod files change.
- The developer Chapel preview reports the optional second guarded archive
  separately from the scriptorium, book galleries and scholar houses.

**Important manual checks after exact-head CI succeeds:** Look at the
Arcane Chalk, Infused Chalk, Ancient Chalk and Arcane Brush while held in each
hand and in the inventory. Check no inverted 3D poses. Verify charging a
Fire rune shows Ember effects, Ice shows Snow, and the charged rune still
uses correct old textures; check frame rate in the modpack. In a fresh Realm
test world, find a flat natural chapel plot and ensure the second basement
room opens from the first and that its monster spawner and cache are optional.
Inspect the real portal's six-second convergence, open veil, dimension trip,
and personal return. NONE of those in-game steps have been signed off yet.


## Gameplay polish & compatibility checkpoint

We are also maintaining a general mod-polish track while finishing the
Forgotten Chapel, Arcane Chalk and Forgotten Realm Gateway.

- Actual survival rune offering now charges **only** the clicked altar.
  Removed the old 49x49x25 block scan: it could mutate other players'
  altars for free and cause unnecessary main-thread work. Each rune
  must receive its own offering. This does not change native Iron's
  Spells items, third-party JARs, or the approved 10.5 runestone art.
- Charge success now gives a small school-specific particle response.
  Gameplay cost is unchanged: one matching rune per successful
  non-Creative attunement.
- Chalk LINE/ARC/CIRCLE with an unimplemented addon school is explicitly
  rejected rather than silently painting a Fire school marking. Registered
  addon *glyph* inscriptions still keep their actual addon school IDs.
- Right-clicking an identical existing chalk marking no longer consumes
  chalk durability or spams redundant sound/particles.
- The internal floor-only arcane_glyph block item remains registered for
  save compatibility but hidden from our Creative tab. The actual three
  held chalk tools and Ritual Brush appear together; JEI and third-party
  item browser displays still require independent verification.
- Added Forge regression tests for single-block attunement and unknown
  addon geometric-ink fallback. The new fast CI source assertions check
  those safety requirements even before the full Forge build completes.

**Acceptance still required:** nine charged runes must require nine
independent native rune items; existing portals must not be affected.
Use the real Gateway spell-cast ritual after validating the circle, and
inspect chalk in multiplayer and across addon presence/absence. No
third-party mod sources or assets are edited by these changes.
