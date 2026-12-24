# Whole-mod polish / current New Magic pack — experimental quality gate

**Scope:** Only `school_equipment_complements` may be modified. No third-party
JAR, resource, balance setting or registry ID is rewritten. The GitHub
`experimental` branch is the working candidate; `main` and current installed
owner artifacts are not silently replaced.

## Actual pack evidence, not guesswork

The checked-in **New Magic** lock `modpack/new-magic/pack.lock.json` is version
**0.10.0-latest-gpt-book**, **234 archival entries** with SHA-256 identities;
**30 entries** are categorized `iron-addon`. It records Minecraft 1.20.1,
Forge **47.4.28**, and Iron **3.16.4**. The installed acceptance receipt
identifies the **5.1.0-gateway.17-dev** owner artifact; that is a DIFFERENT
candidate from this experimental branch.

Current source defaults in `gradle.properties` instead use Forge
**47.4.10**, Iron **3.15.6**, and IronsLib **1.0.2**. They are source/build
defaults, not proof of compatibility with the 234-entry runtime. The pack
receipt describes IronsLib **2.4.0**. Neither an original JAR hash nor an
installed-addon filename establishes its registered schools, rune offerings,
addon chalk texture, or in-game operation. The exact target runtime needs
its own compilation and client/server test.

**Information available here:** exact GitHub manifest, research, plugin
compatibility records, our full source, and runtime/code checks recorded by
prior build receipts. **Not automatically available:** live CurseForge
launcher instance, every 234 full JAR byte streams in the connected
repository, actual registry results after launch, or owner screenshots.

## Existing fixed nine + optional schools

Keep the ancient Great Eight and sealed Eldritch Ninth as the historical
central Gateway **forever**. Their school-specific runestones retain:
- fixed block IDs, original user-approved rune textures, charge states,
- nine canonical Gateway positions and player-supplied native runes,
- no extra additive schools required to enter the Forgotten Realm.

The separate **Addon Convergence Runestone** (`addon_runestone`) is a
new independently registered block with one stable ID and a namespaced
BlockEntity `SchoolId`. Craft the unbound masonry/amethyst plinth, then
hold Arcane Chalk with an **actually registered nonlegacy addon school**
selected; place an Iron's Spells **Blank Rune in the offhand** and use chalk
on the unbound plinth. Only the live registry can authorize binding.
Consumes precisely one Blank Rune in Survival. Already-bound stones are
immutable; they retain their ID when the addon disappears, and their block
loot copies the ID into a dropped item's `BlockEntityTag`.

This is the scalable compatibility foundation for **all schools actually
loaded by current/future addons**, not 30 fictitious runestones named after
mod files. It presently is an **addon memorial/ritual component**, NOT
proof that external addon rune items exist, or an expansion of the central
Nine-School Gateway. Additional individual rune textures, rituals, item
offerings and unlocks must be based on exact loaded school IDs and observed
provider behavior.

Dev command `/arcane_horizons test schools` prints addon school IDs and
whether each provider has a matching `namespace:school_rune` item. It is
developer-only, and removed with the development dispatcher in production.

## Whole-mod polish checklist and release gates

| Domain | Current protection | Release gate |
|---|---|---|
| Registry/save compatibility | Old nine rune IDs retained; addon stone stores namespaced IDs; old glyph item hidden from Creative but registered | New/old world and missing-addon load, bound stone break/place NBT test |
| Grimoire / Index | Existing 78 source files preserved; no generalized source replacement | Original book model, learned spells, pages, Index, migrations and scroll imports verified in runtime |
| Magic integration | Discovered Iron school registry; addon chalk rejects unsupported geometry instead of Fire fallback | Exact loaded school/rune/ink/scroll IDs; no invented provider/item names |
| Equipment / recipes | All own equipment classes retained; addon stone recipe spends one blank rune on binding | JEI visibility, crafting acquisition, no unintended duplication or hidden required items |
| Chapel | Library/reading, puzzle, optional archives, safe terrain rejection | Worldgen, accessibility, reachable chest and guardian safe difficulty |
| Chalk | Original held tool/brush models, nine thin outlined glyphs, creative item cleanup | First/third person, item frame, readable ground marks, brush controls, color-blind readability |
| Gateway | Nine true independent rune offerings, safe optional arch, no overwrite, return court | Outbound/reentry/return across reboot/multiplayer; no leaks or stranded players |
| Server performance | Removed 49x49 rune block scan and redundant chalk writing feedback | Profile 234-JAR survival server; bound particle/flying-book entity costs |
| Network/security | Explicit server-owned binder; no extra optional JAR class references | Dedicated server startup without client-only class loading; permission/regression tests |
| Packaging | Dev-only commands and arenas stripped by production flag | Exact release JAR class scan, modern/historical CI, 234-JAR pack build |
| Player UX | Item/tooltips, Chapel guide, live school audit, distinct real tools | Owner approval of visuals & controls; translated strings / JEI/Creative category cleanup |

### Before moving to main

1. Exact-head CI: static content checks, compiling the two supported Iron
   profiles, Forge GameTests, production package filtering; no compile error.
2. Build a **separate** modern candidate against the locked Forge 47.4.28 /
   Iron 3.16.4 / IronsLib 2.4.0 versions, with real resolved API dependencies.
3. Inspect the exact installed registry IDs from that complete profile,
   record addon-school count and provider native rune presence; test one bound
   stone from an installed addon, relog and break/re-place; then test removing
   an optional addon on a **backup world** and restoring it.
4. Perform the three-scene Chapel, Chalk and real nine-school Gateway visual
   acceptance in an isolated world, followed by Grimoire/Index/research/recipe
   regression testing and multiplayer.
5. Reconcile current packaged artifact hashes and preserve all other 233
   installed archives. Never update pack.lock with an invented new JAR hash.

**Status:** Implementation in progress; neither full-mod polish nor final
addon-specific rune art is declared finished. All of the above are explicit
gates, not silently assumed passes.


## Frozen third-party JAR design-reference branch (December 23, 2026)

The user requested that the other New Magic mod JARs remain available
independently for studying ideas without risking the working mod.

**Reference-only branch**:
`archive/new-magic-jar-reference-2026-12-23`
(commit `0fb5496548c7b05061a17a174bda180b0c0c544a`).

Its `REFERENCE_JAR_ARCHIVE.md` points to the actual 387-mod JAR bytes in
the existing **GitHub draft release** and freezes their filenames/digests,
plus the older retained 365-mod snapshots. The `pack.lock.json` on that
branch is a fixed historical roster; it must NOT be automatically updated
by VS Code pack edits. A read-only `tools/reference_jar_audit.py` script
checks unpacked originals against SHA-256 before inspecting rune/chalk
metadata. The ~2.2 GB original vendor JAR ZIP assets belong in release
storage, not normal git commits. The reference branch is not a byte-level
backup if the draft release is later deleted: preserve the release too.

Continue all NEW Arcane Horizons code only on `experimental` and do not
modify third-party JARs or merge archive metadata into current pack locks.
