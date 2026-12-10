# Saved native upgrade investment — development repair

This work continues the historical Iron compatibility port. It is not an installed release or full historical-mod certification.

## Shared reader

`NativeUpgradeState` validates investment before exposing decoded native data. It accepts the real historical `ISBUpgrades` list and modern `irons_spellbooks:upgrade_data` compound. IDs must resolve in the active native registry. Counts must be integer, nonnegative, bounded and free of total overflow; duplicate historical identities and conflicting slots/counts are rejected. A historical runtime rejects newer investment even when an old shadow payload is also present, preventing stale historical counts from replacing newer investment during a downgrade.

Modern reads resolve actual holders from the current registry and construct the native `UpgradeData` record. They do not depend on or populate Iron's global backwards-compatibility cache. Historical reads use Iron's native decoder on a disposable item copy and compare the decoded IDs, counts and slot with the validated saved evidence. Input item count, unrelated tags and original upgrade payload stay untouched.

Historical lists can be inspected on modern Iron without rewriting them during inspection. Missing providers and unsupported saved state are explicit failures, not fresh-item capacity. The existing planning and orb-read paths now use this boundary.

## Player registry context

The native anvil Mixin captures its inventory player and reads that player's level registry. This supplies context on multiplayer clients where a local server does not exist. The server fallback is retained for construction-time calls before an owner is captured.

Orb tooltips likewise prefer their player registry. If investment cannot be resolved, they retain the existing provider tooltip, show an unavailable message, and preserve the saved item. They do not remove provider accounting text before a successful read.

## Verification

Four shared tests cover every registered native orb written through its actual native writer, immutable count snapshots and input preservation, malformed/removed/oversized/overflowing investment, historical-format inspection, explicit downgrade rejection and live-registry authority with an empty modern cache.

Existing real-anvil integration tests additionally verify menu player/registry capture and safe unavailable tooltip behavior. Current results are recorded by `tools/record_upgrade_state_progress.py` in `build/native-upgrade-state-progress.json` after all source-matched checks complete.

## Completed checks — November 9, 2026

| Native target | Scope | Passed |
| --- | --- | --- |
| Iron 3.16.3 / Forge 47.4.10 | Curated addon content fixture | 1,843 / 1,843 |
| Iron 3.16.3 / Forge 47.4.28 | Core portability fixture | 37 / 37 |
| Iron 3.15.6 / Forge 47.4.0 | Core portability fixture | 37 / 37 |
| Iron 3.15.2 / Forge 47.4.0 | Core portability fixture | 37 / 37 |
| Iron 3.15.0 / Forge 47.4.0 | Core portability fixture | 37 / 37 |
| Iron 3.4.0.11 / Forge 47.4.0 | Shared backend/equipment/reader only | 22 / 22 |
| Iron 3.4.0 / Forge 47.2.20 | Shared backend/equipment/reader only | 22 / 22 |

The first expanded run exposed two appraisal classification regressions: the new reader rejected invalid input but changed the error categories used by existing reports. The final source restores those categories; the complete expanded rerun passed. Tests were not weakened.

Main source fingerprint: `e95788e4ccdf0dff8e1615f1b9f1a73104acfcb1f93d24ddfdb6fb8cdd38025e`. Historical fixture fingerprint: `c6a1babd0163d657a254689baff5d56b139f200d1ac06e57a417b90a30040bcc`.

The full-source historical audit has no errors in the shared reader. Its remaining product diagnostics fell from 179 to 153 across 15 files; many cascade from the same incompatible native upgrade types. The historical full mod still does not compile.

## Local development candidate

`build/libs/arcane_horizons_equipment_and_grimoires-5.6.204-dev.jar` was built and reobfuscated on the primary modern target. It is **not installed** and retains the modern native dependency floor.

- SHA256: `5308d034c3f1537418598f0f04dec53b460791c009cfb2303d7c0c11e6fad94c`.
- All 32 packaged native orb-handler/target checks passed across four modern Iron binaries, including the new constructor hook.
- All four packaged vanilla selectors and four direct target calls passed the production Minecraft linkage check.
- Evidence: `build/native-upgrade-state-candidate.json`, `build/native-upgrade-state-production-mixins.json`, and `build/upgrade-state-vanilla-production-mixins.log`.

These are static packaging checks plus development-runtime tests, not full production client or multiplayer acceptance.

The older full-mod upgrade writer, effective attributes and matching native Mixin descriptors still need porting. No supported dependency floor has been lowered, and packs 5 and 6 have not received an unsupported full-mod jar.
