# Development guide

## Requirements

- Java 17 (the Gradle toolchain and Minecraft 1.20.1 runtime target).
- Git and an internet connection for the first dependency resolution.
- The checked-in Gradle 8.8 wrapper. Do not install a separate Gradle version.

The portable build resolves the ForgeGradle plugin, Forge, the two supported
Iron's Spells API families, Iron's Lib, Curios, GeckoLib, JEI's compile API,
MixinExtras, Caelus, and playerAnimator from their pinned repositories. It does
not require CurseForge, another developer's profile, or files outside this
checkout.

## Portable build and verification

Run from the repository root:

```shell
./gradlew --no-daemon verifyDependencyManifest check build
python tools/validate_project_inputs.py
```

On Windows, use `gradlew.bat` instead of `./gradlew`. `check` runs the existing
book visual contract checker. `build` creates the normal and thin development
JARs under `build/libs/`.

Build both supported Iron API families using the versions and Modrinth version
IDs in `gradle/dependencies.json`:

```shell
./gradlew --no-daemon clean check build \
  -PbuildProfile=portable \
  -PironSpellsVersion=1.20.1-3.15.6 \
  -PironModrinthVersion=Az9kyOso

./gradlew --no-daemon clean check build \
  -PbuildProfile=portable \
  -PironSpellsVersion=1.20.1-3.4.0 \
  -PironModrinthVersion=5N3s3wn6 \
  -PcaelusModrinthVersion=fs9CeXYZ \
  -PincludeIronLib=false
```

Do not install both native adapter JARs in one Minecraft profile. They are
separate builds of the same product for different Iron API families.

## Profiles and local mod archives

- `portable` is the default, network-resolved compile/package profile. Optional
  addon runtime dependencies are not downloaded or bundled.
- `yay` adds the pinned Yay profile archives listed in
  [`DEPENDENCIES.md`](DEPENDENCIES.md). Obtain those JARs from their official
  project pages; do not commit or redistribute them. Point Gradle at their
  directory with `-PmodDependencyDirs=<path>`.
- `full` enables the existing broad compatibility test runtime. It requires the
  exact archive versions referenced by `build.gradle`, available in
  `local-dependencies/` or in directories passed through `modDependencyDirs`.

`modDependencyDirs` accepts multiple paths separated by the host operating
system's path separator (`;` on Windows, `:` on Linux/macOS). These paths are
only dependency search paths; this project never copies, patches, or changes
installed modpacks, saves, or third-party archives.

The current Yay profile is Minecraft 1.20.1, Forge 47.4.10, Iron's Spells
1.20.1-3.15.6, and Iron's Lib 1.20.1-1.0.2. Preserve these exact target versions
unless the project owner approves a target update.

## Tests and acceptance boundaries

The CI workflow runs Java compilation, both native API builds, the book visual
contract, JSON/resource validation, and the supported headless Forge GameTests.
The portable modern run selects the core-only
`school_equipment_portability` namespace; the historical build selects
`school_equipment_iron34`. This avoids treating addon-specific regression
fixtures as portable tests. The broader fixtures require their documented
third-party archives and are not represented as passing by this CI job.
It uploads development JARs for review; it never creates a CurseForge release.
Its native artifact parity check compares package contents and resource hashes,
not gameplay.

The broader historical addon matrix requires locally obtained third-party
archives and is not silently treated as a passing portable test. Tests requiring
an installed CurseForge profile, a graphical client, live rendering, saved-world
migration, multiplayer, or human gameplay review remain separate acceptance
work. Follow the preserved evidence under [`docs/testing/`](docs/testing/) and
report what was actually run.

## Collaborative workflow

1. Sync `main`, then create a narrowly named branch such as
   `feature/<topic>` or `repair/<topic>`.
2. Make changes on that branch. Do not force-push shared branches or commit
   unrelated work.
3. Run the relevant tests above and record commands/results in the pull request.
4. Open a pull request against `main`. Wait for required CI and a maintainer
   review before merging.
5. Rebase or merge the latest `main` into your branch when it changes; resolve
   conflicts deliberately and rerun checks. Do not overwrite another
   contributor's changes.
6. Keep development notes in `CHANGELOG_DEVELOPMENT.md`. Preserve the existing
   [`CHANGELOG.md`](CHANGELOG.md) history; update public release notes only for
   owner-approved releases.

GitHub repository settings should protect `main` by requiring pull requests,
the `CI / build` and `CI / native-package-parity` checks, and at least one
maintainer approval. The repository owner must enable these settings because
they are hosted permissions, not versioned files.

No CI job publishes or installs a public release. A release always requires
explicit owner approval.
