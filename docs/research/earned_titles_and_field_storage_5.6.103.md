# Earned titles and Field Research preservation — 5.6.103

Continues original #24 with real cosmetic title selection and repairs a persistence boundary used by #16/#18. Three agents investigated practical-trial evidence, implemented title preferences, and audited/implemented Field Research preservation. Root integrated the main-book title, field notices, operator capacity checks, wire changes and regression coverage.

## Earned titles

Master Grimoire > Build Planning > CONTRACTS > TROPHIES > USE TITLE on an earned badge. CLEAR TITLE removes the preference. Return to the main book to see the selected title in the archive/progress header and Index subtitle. The server confirms the selection; it is not a local toggle or item grant. Compact cards reserve a button area and retain full hover text.

Selections are per player/world, shared across that player's books, and are not copied in book NBT. The server rechecks completed accepted contract evidence before selecting or displaying a badge. Claimed-only receipts and unearned badges cannot qualify. If evidence becomes unreadable, the preference is retained but hidden until proof is valid again. No power, currency, mastery, service permission or native progression is granted. Covers and display blocks remain future #24 work.

New `arcane_horizons_cosmetics` SavedData is version 1, bounded to 4096 selected-player records without eviction. Clearing a preference frees its slot. Future/malformed/duplicate/oversized data is preserved read-only. Request/SELECT/CLEAR packets use sender-owned book authorization, exact request UUIDs, server-owned eligibility and bounded responses. Late responses are ignored. The main screen clears pending title requests when removed, refreshes on re-entry and retries unanswered read-only requests at a bounded three-second interval while open.

## Field Research persistence repair

The old loader ignored DataVersion, overwrote duplicate site IDs and discarded unreadable records. That could lose progress or reward receipts. It now retains the **entire original NBT root** read-only for unsupported/malformed versions, wrong list types, duplicate site IDs, excessive site/participant/receipt counts or unreadable site data. No unknown records are decoded as active sites. Unknown objective/status values no longer default to SURVEY/ACTIVE. Preserved roots are defensively copied and returned unchanged on save.

Current field schema stays version 1; contract storage stays 7. Missing legacy version/definition and absent participant lists remain supported. Legitimate positive duplicate contributor amounts retain their previous saturating merge, and historical operator completions need not have contribution totals equal to target progress. Existing paid receipts are retained.

Site capacity is 8192, with at most 2048 raw contributor and reward entries per site. Exact-capacity valid saves remain readable; further creation is rejected, never evicted. Oversized existing data is preserved read-only rather than truncated. Creation cannot return an unattached phantom site. Creation, contribution, completion/cancellation, stage edits, reward claims and expiry reject read-only storage before mutation. Operator start/generate commands explain read-only/full storage and limit generation to remaining capacity. Field Notes and personal map snapshots distinguish unsupported storage from an ordinary empty world.

No production saves are rewritten by deployment. In-game field files are normally saved by Minecraft. If a world reports read-only data, back it up and inspect/restore a corresponding valid save; do not discard it to silence the warning. This release does not add a destructive repair command. Older loaders do not have these preservation guards: do not downgrade unknown/newer save data without matching backups.

## Known separate work

Survey activity still remembers only the last sampled four-block cell in a session cache. Revisited cells and logout re-entry are not yet a durable unique-cell survey. A future repair must persist accepted per-player/site cell evidence atomically with contribution, preserve historical totals, bound it, and avoid consuming cells when contribution fails. No historical cell identities can be reconstructed. This known issue is not claimed fixed here.

The installed Iron 3.16.3 API audit found pre-application spell damage/heal events, no exact spell/book identity on generic healing events, and no originating physical-book nonce on delayed spell damage sources. A recent selected-spell/time-window guess could misattribute a foreign projectile. Therefore this release does not add purported successful-healing or strict Master-only hit trials from those incomplete signals. Original #3 remains unstarted pending truthful integrations.

## Verification

Targeted regressions cover cosmetic ownership/eligibility/clear/reload/capacity/future-data handling, packet selection, compact geometry, field root preservation/bounds/legacy compatibility and every service mutation guard. Thirty-five new cases: 13 title/preference, 20 field storage and two field status wire cases. After the fixture isolation repair below, final unchanged source passed **575/575 required GameTests twice**, both builds exited successfully. Earlier intermediate source passed once and then exposed the retained-world fixture failure; it was not deployed.

An intermediate repeat exposed a field-defense fixture assuming its new site was the only eligible nearest site. The dedicated world retains sites from previous launches, so an equal-position older site could correctly win the stable UUID tie. Event fixtures now choose a location outside all active site radii before creating their own sites. This changes the test isolation, not production nearest-site selection; final verification must pass repeated launches with retained world data.

Installed and SHA-256 verified in all three profiles: magic test, Yay Test Pack and Magic Play Test. Exactly one active Arcane Horizons jar per profile; 5.6.102 backups retained at `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.102-before-5.6.103.jar.disabled`. New SHA-256: `77B490D81A1C59776F112D29DAF01DFA203832A58072A6DF8B5D93894FAD5805`. Packaged cosmetic/persistence/wire test classes and version metadata verified. No production saves or unrelated mods modified. Both dependency-ID audits passed (Yay: 231 IDs/167 mandatory declarations; stress: 306 IDs/393 declarations), not version/mixin/gameplay certification. Dedicated harness retains Specs/Icy/Echo exclusions. Independent integration review found no concrete introduced header/correlation/wire/authorization blocker; it is not proof that all defects are absent.

Protocol **43** requires matching clients/server. Full-pack visual/gameplay acceptance remains pending in Yay Test Pack and Magic Play Test. Original roadmap remains **14/25 started, 11 not started; none feature-complete**. Future #26 storage and its merged workstations remain queued plans.
