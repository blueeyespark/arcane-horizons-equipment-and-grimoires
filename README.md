# Arcane Horizons: Equipment & Grimoires

This project was reconstructed from the `4.0.0-rc.5` build artifact and
subsequently developed further.

The repository includes the mod source and resources, development tools and
test fixtures, documentation, and art source. Generated builds, caches, game
worlds, historical archives, and third-party mod JARs are not included.

## Build

Use Java 17 and a compatible Gradle installation; this project does not include
a Gradle wrapper. `build.gradle` references local mod dependencies and a JEI API
JAR outside the source tree, so those dependencies must be obtained separately
and their paths adjusted before building. The full compatibility test runtime
also expects additional locally installed mods.

Some historical tools and reports contain `C:\Users\YOUR_USERNAME` placeholders
in place of the original machine's profile path. Configure these paths for your
own environment before using those tools.

## Recovery note

ForgeFlower recovered Mojang-mapped Java from bytecode. Treat `4.0.0-rc.5` as the
behavioral reference when reviewing recovery artifacts or compiler differences.
