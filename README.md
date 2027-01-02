# Arcane Horizons: Equipment & Grimoires

A Minecraft 1.20.1 Forge mod that expands Iron's Spells with the Master
Grimoire, Arcane Horizons Index, spell research, equipment upgrades, storage,
and optional addon integrations.

Formerly **School Equipment Complements (SEC)**, this is the same product after its full rebrand; the legacy mod ID remains `school_equipment_complements`. See the [pre-rebrand project history and archived original development records](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/tree/5c7334d586d46a04b672509f18dabf864a64be08/docs/history/sec-pre-rebrand).

**Single source branch: [`main`](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/tree/main).**
Read the [consolidation register](docs/CONSOLIDATION_STATUS.md) first for which
branches and features have actually been integrated, which prototypes remain
unreleased, and the remaining quality gates. The [current mod and pack handoff](CURRENT_PROGRESS.md)
links the installed 234-JAR New Magic 0.10 roster, current Gateway 17 artifact,
checksums and the separate game-acceptance work.

This repository contains the shared Java sources and resources, both native
Iron API source families, development tools, test fixtures, art sources, and
preserved historical evidence. Build caches, generated files, worlds, and
third-party mod archives are excluded. The codebase was reconstructed from
earlier build artifacts and has continued in development; consult the existing
dated records instead of treating a recovered JAR as the complete history.

## Build

Use Java 17 and the checked-in, checksum-pinned Gradle 8.8 wrapper:

```shell
./gradlew --no-daemon verifyDependencyManifest check build
python tools/validate_project_inputs.py
```

On Windows, run `gradlew.bat` with the same arguments. The default `portable`
profile resolves pinned compiler/runtime dependencies from official Maven
repositories and does not rely on a CurseForge profile path. To build the exact
historical Iron 3.4 family, see [`DEVELOPMENT.md`](DEVELOPMENT.md).

## Development

- [DEVELOPMENT.md](DEVELOPMENT.md): build commands, test boundaries, branching,
  PR workflow, and release safeguards.
- [ARCHITECTURE.md](ARCHITECTURE.md): major systems and native build variants.
- [DEPENDENCIES.md](DEPENDENCIES.md): pinned base dependencies and Yay/full
  profile requirements.
- [ROADMAP.md](ROADMAP.md): active direction, preserved deferrals, and acceptance.
- [SECURITY.md](SECURITY.md): safe reporting and build-integrity policy.
- [AGENTS.md](AGENTS.md): AI coding assistant and repository-specific guidance.
- [CHANGELOG.md](CHANGELOG.md): preserved project/release history.

## Integrated Forgotten Realm / Gateway

The **Forgotten Realm** and its nine-rune gateway are integrated development
features **inside Equipment & Grimoires**, not a separate mod. Gateway 13
recovered the editable source/assets and added safe return travel; the merged
Gateway 17 source also restores the owner's newer physical Grimoire visuals.
The latest unmerged Academy/Chalk experiments are isolated in draft PR #19. Full-pack
acceptance is tracked separately from the build and headless tests.

- [Conversation decisions](docs/gateway/CONVERSATION_DECISIONS_2026-12-12.md):
  book/storage, Grimoire ritual, addon runes, compatibility queues and selected
  SMP installation, with implementation and acceptance boundaries.
- [Gateway 13 source/build handoff](docs/gateway/BUILD_13_HANDOFF.md): recovered
  code/assets, safe travel behavior, reproducible checks and remaining acceptance.
- [Future plans](docs/gateway/FUTURE_PLANS.md): dimension, sanctuary trials,
  structures, equipment, lore and progression roadmap.
- [Gateway handoff](docs/gateway/GATEWAY_HANDOFF_2026-12-12.md): ritual art,
  portal behavior and test-build acceptance.
- [Complete planning inventory](docs/gateway/COMPLETE_PLANNING_INVENTORY.md):
  additional historical requirements, separate project boundaries, artifact
  provenance and ChatGPT/VS Code synchronization procedure.

**Important:** these documents record design intent; they do not certify that
all Gateway Java sources, textures, or test JARs are present in Git or tested.
Read the root [AGENTS.md](AGENTS.md) and [ROADMAP.md](ROADMAP.md) before edits.

No software license is selected in this repository. Do not add one without the
owner's approval.

## New Magic Mod Pack foundation

The owner has started a Minecraft **1.20.1** medieval fantasy pack with
**Iron's Spells as the primary magic system** and compatible addons allowed.
The [pack plan and reproducible lock](modpack/new-magic/README.md) record the
first 57-mod foundation installed into `new magic mod pack`, test scope,
player guide and Done/Started/New queue. This is active pack development,
not an automatically published finished modpack.
