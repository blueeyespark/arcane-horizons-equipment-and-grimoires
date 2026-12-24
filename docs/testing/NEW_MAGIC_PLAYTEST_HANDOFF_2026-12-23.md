# New Magic playtest handoff — December 23

The owner accepted the completed candidate54 session as the basis for a GitHub playtest handoff and requested every active jar plus performance polish. Additional unified-control feature work is paused. This checkpoint prioritizes loading and crash-free playtesting, retaining the frozen roster and medieval/Iron Spells direction.

Minecraft1.20.1, Forge47.4.28, Iron Spells3.16.4;387 active jars. The exact roster and original archive hashes are in [pack.lock.json](../../modpack/new-magic/pack.lock.json), with readable names in [MOD_LIST.md](../../modpack/new-magic/MOD_LIST.md).

The standalone Arcane Horizons artifact is `arcane_horizons_equipment_and_grimoires-5.1.0-realm.19-dev.jar`, SHA256 `5603dc2e370ef60f196145ded009db762b6765fe6c6b2d134b9ad057ff38b008`. Its production source is checkpoint0038786; later handoff commits update evidence and pack settings. All five approved physical Grimoire resources remain identical to the reference.

## Completed evidence

- Candidate54 completed initial recipe indexing in21.18minutes, survived death recovery and subsequent user-driven play, saved and exited0. [Session evidence](evidence/realm19-pack-runtime/ATTEMPT54_SESSION.json) distinguishes this from controlled acceptance.
- Seven focused control/input/render/lifecycle checks, two native Tempo lifecycle server cases, one isolated server-control fixture, the existing43 native/data checks, input validation and production check/build passed.
- Both removed-player crash paths are guarded within Arcane Horizons: native Tempo cooldown ticks and its mana reserve injector. Native live-player behavior and invalidated capability state are preserved. No foreign jar patch is shipped.
- The invalid-key keyboard guard and reversible ordinary-player presentation preference remain included. The native YSM/Epic Fight warning remains visible; custom animations are not certified.

## Pack-local performance preset

Use an11GiB heap, render distance8, simulation distance6 and mipmaps0, matching the completed test. Enable string deduplication and ModernFix's dynamic resource option through this profile's additional JVM arguments:

```text
-XX:+UseStringDeduplication -Dmodernfix.config.mixin.perf.dynamic_resources=true
```

The option contract was checked against the installed original ModernFix5.26.2 native `ModernFixEarlyConfig.readJVMProperties`: it reads `modernfix.config.` plus the option name after file/global options. This enables the same effective dynamic-resource option as the successful diagnostic client without editing the provider's config file. Diagnostic native-memory tracking is omitted from normal play. Existing additional JVM arguments and keybindings are preserved; original pack-local settings and superseded jars are backed up before replacement.

This is a conservative preset, not a measured FPS improvement. Low Windows commit headroom previously caused native allocation failures; an11GiB heap still requires substantial memory outside Java. Do not allocate the former roughly19GiB profile setting on this machine. No applications, global pagefile settings, saved worlds or foreign archive contents are changed.

## Handoff and limits

The draft GitHub handoff includes every active jar in three ZIP parts, per-part inventories and SHA256 verification, the standalone owner jar, and curated progress/evidence. It excludes saves, launcher/account metadata and credentials. Generated ZIP copies may be reconstructed and retired locally after server digest verification to avoid exhausting disk space; source jars remain intact.

Previously owner-approved inactive Artu/Touhou/DragonMineZ-family archives remain inactive; Spell Recycling remains removed. No newly active mod is removed. Earlier realm/pack snapshots remain historical.

Controlled representative combat, physical spellcasting, current-artifact fresh-world creation, controlled save/reopen, multiplayer, measured smoothness and long-duration memory retention remain pending. The owner authorized sharing this playtest checkpoint despite those gaps; they are not converted into passed checks. The release remains a draft development handoff.
