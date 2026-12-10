# Arcane Horizons: Equipment & Grimoires

A Minecraft 1.20.1 Forge mod that expands Iron's Spells with the Master
Grimoire, Arcane Horizons Index, spell research, equipment upgrades, storage,
and optional addon integrations.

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

No software license is selected in this repository. Do not add one without the
owner's approval.
