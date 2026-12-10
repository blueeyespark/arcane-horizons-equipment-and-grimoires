# Six local Iron compatibility packs

Configured November 5, 2026. Arcane Horizons was subsequently updated to 5.6.203 in packs 1-4; the native Forge/Iron assignments and addon sets are unchanged. The packs are dependency-screened test candidates, not certified complete modpacks.

| Profile | Forge | Iron | Jars | Arcane Horizons |
| --- | --- | --- | --- | --- |
| magic play test | 47.4.10 | 3.16.3 | 408 | 5.6.203 |
| magic play test 2 | 47.4.28 | 3.16.3 | 408 | 5.6.203 |
| magic play test 3 | 47.4.0 | 3.15.6 | 353 | 5.6.203 |
| magic play test 4 | 47.4.0 | 3.15.0 | 339 | 5.6.203 |
| magic play test 5 | 47.4.0 | 3.4.0.11 | 273 | Full mod not yet supported; deliberately absent |
| magic play test 6 | 47.2.20 | 3.4.0 | 252 | Full mod not yet supported; deliberately absent |

Close and reopen CurseForge to reload profile metadata and rescan copied jars. Each profile has its own Forge assignment. Its first launch may download the selected loader/libraries. Run one pack at a time: current-Iron profiles have 10 GB allocations and the others have 8 GB on this 32 GB machine. Profile identities, unrelated settings and saves are preserved.

The main pack retains the requested Covenant 1.0.3 spell addon. Pack 2 uses the original Covenant 2.2.6 integration release alongside Ars 'n Spells. These versions share a mod ID and belong in different packs. Artus Arcana 0.6.0 stays on the main pack's exact Forge 47.4.10 target. Older packs exclude newer native requirements and, for Iron 3.4, references to absent Iron API classes.

Original profile metadata and displaced jars are preserved under each profile's `arcane-horizons-pack-backups/setup-5.6.195`. The main pack's misplaced Minecraft 1.12.2 jars are quarantined there. No third-party jar, dependency metadata or saved world was patched. Local copies of Spore, AAA Particles and JourneyMap supply previously missing dependencies where their native ranges allow them. Missing/incompatible bridges remain excluded and documented, rather than silently treated as working integrations.

Each profile's `ARCANE_HORIZONS_TEST_PACK.json` lists installed jar hashes and exclusions. Full native dependency reports, the original plan, applied assignments and setup verification are under `recovered_project/build/pack-setup-195`. Nested library variants remain visible as unresolved checks pending Forge's actual Jar-in-Jar negotiation.

## Acceptance sequence

For 5.6.203, focus on applying different addon school orbs to the same owned item, then saving/reloading and appraising its exact installed counts. Try upgrade-bearing commissions and confirm unrelated names, enchantments and provider data survive. Unknown removed definitions should be unavailable, not silently replaced by another orb. Automated failure/stale-write checks do not replace this client acceptance.

1. Reach the title screen. Record the profile name and exact Forge/Iron versions with any crash report or `logs/latest.log` failure.
2. Use a separate disposable world for each pack. Never share one world between different Iron/API versions.
3. On packs 1-4, verify Archive, Progress and the Index unlock path, then discover an addon spell/school, absorb a native source, equip and cast it, and check durable mastery after reopening and reloading.
4. Check native orb discovery and compatibility restrictions; appraise and compare actual addon equipment without expecting unsupported conditional effects to be guessed.
5. Check shop payments, stackable outputs and buyback, plus storage transfers/workspace switching and lectern opening/removal. Confirm item data survives save/reload.
6. Check two-player ownership and permissions separately. A server test or dependency scan does not certify these client and multiplayer flows.

Packs 5-6 currently test historical native addons and identify the remaining backport work. Their absence of the Master Grimoire is intentional. The historical container backend's isolated thirteen-test pass is not full-mod support on those releases.

The 5.6.203 upgrade preserves the previous Arcane Horizons jar under each modern profile's mods/disabled_previous_versions. The original setup backup remains setup-5.6.195. Current release test evidence is in tester-handoff-5.6.203/VALIDATION.json.

For 5.6.203, verify reagent goals for older native orbs and crypt loot. Automated portability fixtures now run 28 integration contracts; the content fixture runs 1,834. These are curated server fixtures, not full-pack client certification. Main-pack memory assignment may still require launcher review; no unrelated launcher settings are changed by this release.

For 5.6.203, compare native/addon orb attributes and upgrade caps after world reload. The new definition reader preserves exact native amounts and operations; it does not grant upgrades or change native definitions. Historical probes now include exact modifier and mismatched-identity checks.

For 5.6.203, after unlocking the Relic Ledger, run /arcane_horizons compatibility schools and inspect an addon school ID. Check that actual attribute IDs, aliases and declared flags are reported. Unknown historical flags must remain unknown; these diagnostics do not grant learning, bypass reagents or certify every conditional casting hook.
