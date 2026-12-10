# Six-pack readiness

Updated November 19, 2026. Earlier isolated startup evidence is scoped to its exact archive inventories. Full gameplay compatibility remains pending. 64/77 original crash-quarantined copies have been restored; 13 still need repair.

| Pack | Forge / Iron | Active jars | Installed startup check | Pending crash-quarantined copies |
| --- | --- | ---: | --- | ---: |
| 1 | 47.4.10 / 3.16.3 | 410 | new_world_data_screen_confirmed | 1 |
| 2 | 47.4.28 / 3.16.3 | 407 | new_world_data_screen_confirmed | 1 |
| 3 | 47.4.0 / 3.15.6 | 349 | new_world_data_screen_confirmed | 4 |
| 4 | 47.4.0 / 3.15.0 | 335 | new_world_data_screen_confirmed | 4 |
| 5 | 47.4.0 / 3.4.0.11 | 273 | new_world_data_screen_confirmed | 1 |
| 6 | 47.2.20 / 3.4.0 | 251 | new_world_data_screen_confirmed | 2 |

The restoration installer checks exact jar hashes against a successful isolated production-client run. Native fixture tests are separate evidence and do not certify complete addon combinations. No saved worlds were opened for these startup tests. Casting, inventory, multiplayer, and existing-world acceptance remain pending.

See `PRIMARY_BUILD_AND_DISTRIBUTION.md` for the installed product release: modern adapters in Packs 1–4, iron34 in Packs 5–6. This restoration work repairs local addon combinations; it does not claim universal compatibility across every addon release.

See [the restoration ledger](DISABLED_ADDON_RESTORATION_2026-11-11.md) for all 47 original archives and per-pack progress, [remaining repair notes](REMAINING_ADDON_REPAIR_NOTES_2026-11-11.md), and [gameplay retest instructions](SIX_PACK_CLIENT_RETEST_5.6.206.md). The broader [active-addon API review](ACTIVE_ADDON_API_REVIEW_2026-11-11.md) also records potential gameplay gaps outside the restored batch.
