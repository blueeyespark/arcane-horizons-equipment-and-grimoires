# Whole-mod maintenance baseline — 2026-12-23

Branch audited: `experimental`, initial source HEAD `cff4fb40787f72a09713e4e7b02a76add4127182`.
This file is a **maintenance tracking record**, not a claim that every line has had manual review or that full-pack gameplay has passed.

## Scope / snapshot

Git tree inventory identified **3,083 tracked files**, of which **825** are production Java files under `src/main/java`, **1,152** are `src/main/resources` files, and the repository also contains native Forge GameTests, compatibility fixtures, and hundreds of maintenance tools. There are **102 primary channel packet registrations** with no repeated numeric ID found in the current `ArcaneHorizonsNetwork.java`. A Git tree is only an inventory; actual runtime acceptance is a separate task.

Production Java subsystem file counts, excluding root classes: gametest 212; network 106; research 97; client 91; grimoire 78; compat 55; gateway 46; storage 46; mixin 24; bridge 21; command 13; item 10; remaining folders and root classes 26. The new whole-mod audit script produces a complete fresh census for every future commit, rather than relying on these counts.

Resource inventory includes 449 model files, 417 texture files, 16 blockstate files, nine biome definitions within the current realm resources, plus recipes, loot, structure, language, dimension and advancements. Existing project-input/resource and recovered-artifact SHA checks remain authoritative for their separate scope.

## Audit order and required evidence

| Group | Code area | Required maintenance checks |
|---|---|---|
| P0 | Build profiles / packaging / network | Compile both native Iron families; verify packet ID stability, client/server boundaries, runtime version lane and no dev-only release commands |
| P0 | Grimoire / Index / research / equipment | Book-ID + soulbind transfer, owned pages and progression across death/relog, spell provider fallback, slot and upgrade durability |
| P0 | Storage / workshop | No-loss and no-duplication on failed transaction, disconnect/unload, full inventory, recipe edge cases |
| P0 | Gateway / runes / chalk | Player/claim permission; failed interaction should not consume items; saved portal links; addon identity survives mod absent, chunk reload; safe travel |
| P1 | Worldgen / realm / academy / chapel | Dimension/biome codecs, safe structure placement, memory load, save compatibility, discoverability |
| P1 | Optional integrations / mixins | Exact installed 387-JAR provider versions; no vendor JAR edits; log and isolate missing target classes without crashing |
| P1 | Client UI / assets / rendering | Real item and equipped poses, textbook/renderer parity, missing texture/model references, client-only class isolation |
| P1 | Performance and multiplayer | JEI indexing duration, heap/native allocation, two-player portal and storage behavior, book entity/particle load |

## Verified by source inspection, not full gameplay

- Main `experimental` head had successful CI and Forgotten Realm integration workflow runs at the start of this audit.
- Primary channel numeric packet IDs 0–101 each appeared once in the reviewed registration class.
- `GrimoireSoulbind` has identity checks and rollback attempts, but external inventory handlers, unloaded containers, and multi-user persistence require real testing.
- `GatewayArrival` has persistent arrival logic; the build path generates several academy areas during first creation. Profile the one-time build and validate rollback/partial-build behavior before relying on it.
- `GrimoireCatalog` uses broad `catch (Throwable ignored)` around optional provider access. Review which failures should be logged rather than silently hidden; do not change compatibility semantics without targeted tests.
- Chalk interaction defects are addressed in draft PR #26 and must pass modern, historical, and gameplay checks. CI coverage fix lives in draft PR #27.
- The locked development New Magic profile is documented as 387 active JARs. Source CI success is not a verified launch with these exact JARs.

## Static maintenance check introduced here

`tools/audit_whole_mod_source.py` traverses **every** production Java file and bundled resource, validates package-vs-path identity, parses every resource JSON, checks numeric primary-network packet IDs for collisions, and inventories high-risk source patterns for human review. Its warnings are not proof of a defect. CI publishes the full JSON census. It is intentionally separate from Forge GameTests and full 387-JAR playtesting.

## No-destructive-work policy

Do not merge unverified work to `main` or `release/stable`. Do not edit or redistribute third-party archives, patch vendor assets or silently remove historical registrations. Keep known-working book models and old saves intact. Use short-lived fix branches and evidence-based acceptance; mark each subsystem audited only after code review plus appropriate tests.
