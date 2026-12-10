# Dependencies and build profiles

The machine-readable dependency and profile index is
[`gradle/dependencies.json`](gradle/dependencies.json). Versions below reflect
the checked-in build and the current Yay target; update both records and the
Gradle configuration together when a version changes.

The manifest includes the full local archive catalog referenced by
`build.gradle`, including conditional Yay, workstation-trial, content-batch,
and integration-test dependencies. Each archive entry identifies the Gradle
`local:` artifact alias, the pinned version, and its publisher download/search
page. Optional entries are resolved only when the matching profile or
selection enables them. Historic file availability is not guaranteed by a
project/search page; do not substitute a different version without updating
the compatibility evidence.

## Toolchain and portable profile

| Component | Pinned version | Official source |
|---|---:|---|
| Java | 17 | [Adoptium Temurin](https://adoptium.net/temurin/releases/?version=17) |
| Gradle | 8.8 | [Gradle distributions](https://services.gradle.org/distributions/gradle-8.8-bin.zip) |
| ForgeGradle | 6.0.54 | [Forge Maven](https://maven.minecraftforge.net/net/minecraftforge/gradle/ForgeGradle/6.0.54/) |
| Minecraft | 1.20.1 | [Minecraft Java Edition](https://www.minecraft.net/) |
| Forge | 47.4.10 | [Forge Maven](https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-47.4.10/) |
| Iron's Spells (modern) | 1.20.1-3.15.6 | [Modrinth version](https://modrinth.com/project/s4OWxYQQ/version/Az9kyOso) |
| Iron's Spells (historical) | 1.20.1-3.4.0 | [Modrinth version](https://modrinth.com/project/s4OWxYQQ/version/5N3s3wn6) |
| Iron's Lib | 1.20.1-1.0.2 | [Modrinth version](https://modrinth.com/mod/irons-lib/version/FPYSRrdq) |
| Curios API | 5.14.1+1.20.1 | [Modrinth version](https://modrinth.com/mod/curios/version/IPQlZkz1) |
| GeckoLib | 1.20.1-4.8.4 | [GeckoLib Maven](https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/) |
| JEI Forge API (compile only) | 15.20.0.100 | [JEI Maven](https://maven.blamejared.com/mezz/jei/jei-1.20.1-forge-api/15.20.0.100/) |
| JEI Common API (compile only) | 15.20.0.100 | [JEI Maven](https://maven.blamejared.com/mezz/jei/jei-1.20.1-common-api/15.20.0.100/) |
| REI API (compile only) | 12.0.684 | [Modrinth version](https://modrinth.com/project/nfn13YXA/version/IoS2AjPk) |
| Architectury API (compile only) | 9.2.14 | [Modrinth version](https://modrinth.com/project/lhGA9TYQ/version/1MKTLiiG) |
| Cloth Config API (compile only) | 11.1.136 | [Modrinth version](https://modrinth.com/project/9s6osm5g/version/t8TXrZvZ) |
| MixinExtras Forge (Jar-in-Jar) | 0.5.5 | [Maven Central](https://repo.maven.apache.org/maven2/io/github/llamalad7/mixinextras-forge/0.5.5/) |
| Caelus modern | 3.2.0+1.20.1 | [Modrinth version](https://modrinth.com/mod/caelus/version/mRry0DgY) |
| Caelus historical | 3.1.0+1.20 | [Modrinth version](https://modrinth.com/mod/caelus/version/fs9CeXYZ) |
| playerAnimator | 1.0.2-rc1+1.20 Forge | [Modrinth version](https://modrinth.com/mod/playeranimator/version/xe2EVE6q) |

Modrinth Maven coordinates are pinned to immutable version IDs. ForgeGradle
remaps the mod artifacts for compilation and development runs. Third-party JARs
are resolved from their publisher's Maven repository or Modrinth Maven; this
repository does not redistribute those JARs.

## Yay profile

Yay is the intended gameplay and tester target. It uses Minecraft 1.20.1 /
Forge 47.4.10, Iron's Spells 1.20.1-3.15.6, and Iron's Lib 1.20.1-1.0.2.
Additional installed profile versions are recorded exactly in
`gradle/dependencies.json`, including Alex's Caves 2.0.2, Architectury
9.2.14-forge, Botania 1.20.1-451-FORGE, Caelus 3.2.0+1.20.1, Cloth Config
11.1.136-forge, Kotlin for Forge 4.12.0-all, Patchouli 1.20.1-84.1-FORGE,
REI Plugin Compatibilities 12.0.93, and Spells Gone Wrong 1.20.1-2.0.2.

The optional Yay archives must be obtained separately from the publisher links
in the manifest and supplied with `-PmodDependencyDirs=<mods-folder>`. Do not
commit them, upload them as CI artifacts, or change the installed profile.

## Full compatibility profile

`build.gradle` preserves the broad compatibility matrix and its optional
workstation, content-batch, and native-provider trials. Those historical/local
dependencies are referenced as `local:<artifact>:<version>` and must be
provided in `local-dependencies/` or an explicit `modDependencyDirs` location.
The specific artifact names and versions are the authoritative list in
`build.gradle`; the current pack inventory is not a command to install or
redistribute every experimental addon. Consult `docs/testing/` for the exact
scope and known deferrals before running a compatibility suite.

`modDependencyDirs` replaces the old fixed paths into a developer's CurseForge
folders. Relative paths resolve from the project checkout. The build never
copies, modifies, or installs those files.

For version checks, also review Minecraft/Forge loader compatibility and the
Iron API family's native source selection. A passing portable build proves
compilation and packaging only; it is not full addon compatibility or live
gameplay approval.
