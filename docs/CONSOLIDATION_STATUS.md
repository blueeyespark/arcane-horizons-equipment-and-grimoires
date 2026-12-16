# Arcane Horizons — one mod, one mainline (consolidation register)

**Status: consolidation performed December 15/16, 2026.** This is the canonical entrypoint for branch/feature status. The single mod ID is `school_equipment_complements`, published as **Arcane Horizons: Equipment & Grimoires**. `main` is the integrated code baseline, **not** a guarantee that every feature has passed graphical/multiplayer playtesting.

## Completed integrations now in `main`

| Source | PR | Integrated content | Evidence / limits |
|---|---|---|---|
| `codex/portable-collaborative-build` | #1 | Portable development and CI foundation | Merged earlier. |
| `policy/school-feature-parity` | #13 | `SCHOOL_COMPATIBILITY_POLICY.md`, agent instructions and PR checklist | Three CI checks passed at source head; merged during consolidation. |
| `feature/gateway-safe-travel` | #7 | Recovered editable Gateway source/resources, nine-school world, safe travel/return and saved arrival | Three CI checks passed, including modern and historical builds; earlier native GameTests. Original PR notes graphical/multiplayer acceptance pending. |
| `feature/new-magic-pack-foundation` | #9 | Latest installed-reference physical book, Gateway 17, preserved Master Grimoire/Index/research/shops, native compat and crash fixes, New Magic profile/lock/handoffs | Source report: 255 targeted/native checks over two runtimes; 234 locked mods, 233 unchanged during Gateway16→17 update. New GitHub `main` CI after merge is a **separate** required gate. In-game pose and full multiplayer testing remain pending. |
| `fix/new-magic-grimoire-version-parity` | #20 | Grimoire/Gateway reconciliation and preservation notes | Already merged into #9 branch, now reachable from `main`. |

**Current integrated mod source version:** `5.1.0-gateway.17-dev`. Source `gradle.properties` defaults to Forge 47.4.10 / Iron 3.15.6 for portable/historical compilation; New Magic's separate installed profile is **Minecraft 1.20.1 / Forge 47.4.28 / Iron 3.16.4 / IronsLib 2.4.0**. Preserve both verified build lanes; don't edit `gradle.properties` to match the pack without considering the shared build matrix.

**Current installed pack receipt:** `modpack/new-magic/INSTALLATION.json` reports **0.10.0-latest-gpt-book**, **234 JARs**, Gateway 17 replacement and unchanged other 233 hashes, backed up before install. `pack.lock.json` is the installed archive/hash authority. Updating `main` alone **does not** install anything on players' computers or validate in-game rendering. Refer to `modpack/new-magic/LATEST_GPT_BOOK_RECONCILIATION.md`, `CURRENT_PROGRESS.md`, and `modpack/new-magic/VERIFICATION.json`.

## Development candidates — one unified implementation

**Detailed experimental feature-by-feature audit:** [EXPERIMENTAL_FEATURE_AUDIT.md](EXPERIMENTAL_FEATURE_AUDIT.md). **Unified current implementation candidate:** the permanent [`experimental` branch](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/tree/experimental), reviewed through [draft PR #23](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/pull/23), containing the nine-biome work, worldgen, Chapel/Academy outpost, Chalk, first Great Eight expedition, party-linked Gateway travel and recall. [PR #21](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/pull/21) was closed as superseded; no change was lost. **Approved focused world design:** [Forgotten Realm direction](gateway/FORGOTTEN_REALM_FOCUSED_DIRECTION_2026-12-14.md).

**Archived experiment, closed PR #19: `feature/forgotten-realm-great-eight-first-expedition` → `main`.** Contains all cumulative ancestor commits from former stacked draft PRs #8, #10–#12 and #14–#18. It stages magical biomes, ruins, Arcane Chalk rituals, school registry, Chapel/Academy structures, experimentation and Great Eight gameplay. All nine intermediate PRs were **closed as superseded**, not merged. Their branches and history are preserved. **Closed PR #19 contains merge conflicts against the integrated main and is NOT ready to merge.** Its useful source has been selectively recovered into `experimental`, never merged wholesale. Its older Gateway base must not overwrite Gateway 17, book models, lockfile, install data, owner-config preservation or new school policy.

### Historical one-off prototypes (closed but preserved)
- **#2 `chatgpt/grimoire-physical-model`:** older physical-model prototype. The newer, exact GPT edit owner reference (Gateway 17) has precedence. Do not swap it back.
- **#3 `chatgpt/ritual-test-1`:** older shrine/ritual prototype; uniquely named `CONVERGENCE_SHRINE.md`, shrine templates, advancements, structure definitions and a command may still be worth selective review. Its closure does **not** prove those files were merged or shipped. Salvage only after comparing against current Convergence/Chapel implementation and acceptance.
- **#4 `chatgpt/gateway-test-10`:** early runestones/Gateway draft; modern integrated Gateway 17 has precedence; diff any unique recipes/art only if needed.
- PR #1/#7/#9/#13/#20 and older branches can be archived after verifying reachability. **Closing PRs is not deleting branches**; no branch tips were deleted in this consolidation.

## Remaining work to honestly call main a fully accepted release
1. **Verify the new `main` CI runs** (modern + historical builds and native package parity). The merge of #9 has no passing head check recorded on its last SHA; past local receipts are not a substitute for new main CI.
2. **Graphical acceptance on the installed Gateway 17 artifact:** actual Grimoire GUI/hand/equipped poses, spell learning, ink/scroll research, rare addon tiers, plugin school fallback, saved book reopen, rune interactions and two-way Forgotten Realm portals. New Minecraft launch/restart required.
3. **Live gameplay acceptance:** original worlds and fresh world, multiplayer/relog, JEI load, dangerous/optional spells, performance and existing issues (Wind attunement, optional recipe diagnostics, Somake/Born in Chaos hooks).
4. **Rebase/reconcile PR #19** with `main` on a temporary integration branch, port only validated feature slices, test each in isolation. Particularly check worldgen registrations, safe arrival and terrain, structure placement, Arcane Chalk compatibility across supported schools, Great Eight narrative and optional addon behavior. Keep experimental Living Academy concepts explicitly unmerged if not accepted.
5. **Reconcile #3 ritual prototype** carefully; preserve any unique historical resources but never replace newer rituals blindly.
6. **Cut one release candidate**, not multiple ambiguous `gateway.x` test lines: run dual build lanes and a full-pack smoke test, record artifact SHA-256, version, native source SHA, rollback and update changelog/lock/install receipts together. Do not invent a successful build.

## Working rules going forward
- **`main` is the authoritative mod code**, with only integrated, tested changes. No more long chains of PRs that depend on unmerged PRs; use a short-lived `feature/<single-system>` branch from latest main, one PR targeting main.
- **One development track for unreleased Forgotten Realm content:** `experimental` / PR #23, using PR #19 as reference history until unique work is reconciled. Split truly independent, testable slices directly from up-to-date `main`, not from the old chained ancestor. Do not merge all its commits as one unreviewed mega-feature.
- **One mod, one registry identity.** Addons/compatibility are optional and capability-driven; default-book, rune, research and school changes must meet `SCHOOL_COMPATIBILITY_POLICY.md` and preserve users' save data.
- **Development status is separate from installation status.** A README roadmap or a compiled test candidate does not equal a live-accepted release. Never publish or replace the working 234-JAR pack without a backup, exact hash lock and explicit test record.
- **Keep Git history; archive rather than destroy.** Old branches may eventually be deleted only after confirmed merge/intentional archival; unique prototype artifacts must remain retrievable.
