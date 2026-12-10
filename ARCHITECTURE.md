# Architecture

Arcane Horizons is one Forge mod (`school_equipment_complements`) targeting
Minecraft 1.20.1. Shared gameplay and resources are built from `src/main`.
`src/compat/iron34` supplies source-level adapters for the historical Iron's
Spells API; it replaces selected shared adapter and mixin classes only for that
family. These variants are not interchangeable JARs and are not installed
together.

## Major systems

- `ArcaneHorizons.java` and the registry packages bootstrap the mod and register
  items, blocks, menus, recipes, data attachments, networking, and lifecycle
  integrations.
- `grimoire/`, `research/`, `school/`, `spell/`, and `upgrade/` implement the
  Master Grimoire, research/progression, school unlocks, spell integration, and
  equipment upgrades.
- `client/` contains screens, rendering, and client-only setup. Compact screens
  share the Archive book layout and viewport contracts enforced by
  `tools/check_book_visual_contract.py`.
- `storage/`, `workstation/`, and `recipe/` implement the book storage and
  processing flows.
- `compat/` and `bridge/` isolate optional addon discovery and supported
  integrations. Compatibility behavior belongs to this project; third-party
  mod archives are never patched or bundled.
- `network/` contains server-authoritative client/server packets and snapshots.
- `src/main/resources/assets` and `src/main/resources/data` contain the shipped
  art, models, translations, recipes, tags, loot, and other data-driven content.
- `src/main/java/.../gametest` and `tools/fixtures` hold automated Forge tests
  and their structures. Historical compatibility notes and test evidence remain
  under `docs/`.

## Build variants and outputs

`build.gradle` configures ForgeGradle 6.0.54, official Minecraft 1.20.1
mappings, Java 17, and the Java source family selected by
`ironSpellsVersion`. The normal build produces a Jar-in-Jar runtime artifact and
a thin artifact. The historical Iron 3.4 family uses an `iron34` classifier and
the historical source adapters.

Resources and mod identity are shared. The native parity verifier permits only
the known family-specific adapter/mixin classes and metadata range to differ;
it requires all shipped assets and data resources to match. GameTest classes
are excluded from shipped product JARs.

This structural boundary does not assert that every optional addon is supported
or that an installed pack, world migration, visual layout, multiplayer session,
or release has been accepted.
