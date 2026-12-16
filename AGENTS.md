# Arcane Horizons development workflow

## Mandatory school-compatibility policy (owner direction, 2026-12-14)

Read and follow [SCHOOL_COMPATIBILITY_POLICY.md](SCHOOL_COMPATIBILITY_POLICY.md) for every school-specific or school-agnostic addition. **Canonical precedent: the Master Grimoire's per-school pages.** Follow its stable school-ID, shared-page-template, per-school state and coverage-testing approach for rune blocks, chalk, equipment, crafting, ritual integrations and future addon schools; do not duplicate hardcoded school lists across systems. **Any generic school-based feature built for one magic school must also cover all applicable supported schools**, including verified addon schools: runestone blocks, rune symbols, chalk glyphs, ritual mechanics, catalysts, equipment, crafting, research, and matching resources. No silently missing school variants, hardcoded nine-school claims of universal compatibility, or low-effort placeholder art marketed as complete. Maintain a coverage matrix and tests for registered/visual/functional/optional-addon states. Lore-specific exceptions must be documented and approved. Preserve the existing Gateway Nine and its save IDs. If full coverage isn't ready, keep the feature experimental/draft and disclose unsupported schools rather than claiming completion.


- November 26 December-release priority overrides the six-mirror distribution workflow below for current storage polish: Yay is the main target. Finish the existing storage work and targeted Yay checks; leave the six compatibility packs unchanged as references. The user deferred their compatibility sweep and wider book polish to a later update, tentatively February or March. Maintain one shared codebase, preserve earlier evidence, and do not describe a Yay-only delivery as verified across all six mirrors.

- The user's November 20 direction makes `yay` the main intended build/gameplay target. Preserve its actual Forge/Iron dependency versions while checking support; do not copy the entire experimental addon inventory into it. `magic play test` (pack 1) remains the shared development and broad addon regression environment, with packs 2–6 as compatibility mirrors.
- Build one shared Arcane Horizons codebase and product ID (`school_equipment_complements`). Features, persistence, progression, resources, book screens and fixes belong in shared source. Do not make per-pack feature forks.
- Run pack 1's native regression fixture first, followed by the other five native-family fixtures. Package one release version from that exact tested source.
- Current Iron API differences require modern and iron34 package variants. These are adapters for the same product. Do not claim their jars are identical or that a universal jar exists. All unexpected non-test differences must fail the product parity check.
- After verification, distribute the matching native-family artifact to all six packs through `tools/install_native_port_candidates.py`, using its backup and inventory guards. Keep release versions synchronized. Do not modify foreign addon jars, saves or configs as part of product distribution.
- Check installed parity after distribution and report the actual installed version. A packaged candidate, regression pass or dry run does not mean an update was installed or that full-pack gameplay passed.
- Keep compatibility findings and unfinished repairs in the shared evidence/knowledge files. The verified consolidation archive remains recovery history; do not delete packs because of older consolidation plans.
- Product parity proves our shared packages match; it does not prove earlier addon-side patches were absorbed. Track those separately with `tools/audit_shared_compatibility_delivery.py`. Do not claim original-addon support until original archive inputs pass the corresponding shared-hook checks. Magic Test is a separate seventh development profile and must be audited alongside the six mirrors when checking delivery coverage.
- The user explicitly requires compatibility implementation inside Arcane Horizons. Do not generate or install new patched third-party addon jars. Keep earlier patched jars as historical evidence only; retire installed copies by restoring checksum-verified originals after the shared hooks pass exact-original-input acceptance. Preserve upstream rules and do not bundle foreign classes as a shortcut. Runtime adapters, guarded transforms, mixins and conditional integration resources must be owned and shipped by this shared product.
- The historical foreign-archive generator and patched-addon installer entry points are retired. Preserve their recorded inputs for provenance; do not reactivate them to resolve a new conflict. When the user requests archive-only work, do not open Minecraft clients. Report bytecode equivalence and headless fixture acceptance separately from full installed-pack gameplay.

See `docs/testing/PRIMARY_BUILD_AND_DISTRIBUTION.md` for commands and current release scope.

- Latest November 24 clarification overrides the storage deferral below: compatibility remains deferred, but our own Arcane Storage and workshop improvements are active development. Do not treat storage as an external compatibility project.

- November 24 scope direction: finish the existing build and supported integrations; leave repairs that cannot be completed reliably for another update. AntiMagic model isolation, the separate Geomancy resource edit and the 13 quarantined copies are deferred. Preserve their evidence and backups; do not restart broad addon discovery, reactivate quarantined mods, generate foreign patches or claim these gaps are solved. Focus current work on existing book/storage/shop/progression flows and tester handoff. See `docs/testing/DEFERRED_NEXT_UPDATE.md`.

## Portable build and collaboration

- Use Java 17 and the checked-in Gradle 8.8 wrapper. Do not depend on a local Gradle installation or fixed CurseForge profile paths.
- `buildProfile=portable` is the standalone compile/package baseline. `yay` and `full` intentionally require user-provided third-party archives; never commit or redistribute those archives.
- Preserve the exact Yay target versions in `DEPENDENCIES.md` and `gradle/dependencies.json`. Preserve both Iron API families and the `school_equipment_complements` product identity.
- Work on feature/repair branches and open pull requests to `main`. Run `check`, `build`, input/resource validation, and applicable tests. Do not force-push shared branches or overwrite another contributor's changes.
- Preserve dated compatibility/testing evidence and all explicit deferrals. Do not claim client, visual, saved-world, multiplayer, or full-pack acceptance from a compile, GameTest, or archive parity check.
- CI artifacts are development outputs only. Never publish or install a CurseForge release without explicit owner approval.
- Do not select or change a software license without owner approval.
- See `DEVELOPMENT.md`, `DEPENDENCIES.md`, `ARCHITECTURE.md`, `ROADMAP.md`, and `SECURITY.md` for the current contributor workflow. Keep historic instructions and evidence in `docs/` intact.
