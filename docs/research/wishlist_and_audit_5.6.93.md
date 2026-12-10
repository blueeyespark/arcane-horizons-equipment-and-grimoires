# Wishlist and observed-stock notices (5.6.93)

Roadmap **#11** starts at **Insight Shop > Villager Market > WISHLIST**. Add an installed exact item ID, remove by exact saved row, page the saved references, and REFRESH server evidence. At most sixteen base item IDs are saved in the owned book. Missing providers remain references rather than becoming another item. This first slice does not specify enchantments/NBT variants or search every shop/provider.

Mutations validate the owned Master Grimoire and independent wishlist revision, use request-UUID-correlated responses, reject stale changes and preserve future/malformed/extra-field storage unchanged. Duplicate adds and absent removals are idempotent. Reading never initializes a wishlist or rewrites book data. Native page validation is performed on a copy before writes; malformed native book pages cannot produce a successful mutation into a detached compound. Unknown data remains read-only. No purchases, grants, refunds, unlocks or equipment movements occur.

The market marks saved result IDs with `*`. Session-local availability tracking observes the server snapshots already requested by the book UI. For each profession, the first snapshot establishes a baseline without notification. A later transition from no in-stock matching output to an in-stock output produces one chat notice; repeated available snapshots stay silent. Multiple matching rows count as one availability set, so rotating the available row is not a restock. Changed wishlist contents reset baselines; unchanged wishlist refreshes preserve them. Tracking retains at most 64 profession baselines per screen session.

These are **observed availability notices**, not a background worldwide/offline stock service. Only viewed/requested professions are observed; closing/reopening creates a new baseline. They do not guarantee price, desired enchantments or available stock at checkout. Stock is not reserved. Normal villagers and their native trades are untouched.

## Independent audit repairs

Two parallel agents handled backend/tests and independent review while the root integrated UI/notices and verified the combined source. The review identified two concrete selection/state issues:

- Build-plan snapshots previously had no request identity. A late equal-revision response could clear a later edit's pending state. Both plan and orb-goal-save acknowledgements now carry and validate a request UUID, consume accepted IDs and reject timed-out/unrelated replies. A consumed old equipment report cannot clear a new orb save. Valid-report picker returns do not auto-refresh and block saving; changed/timed-out reports retain explicit REFRESH requirements through rebuilds.
- Orb Goal Picker SAVE GOAL previously used a live filtered index. It now resolves an immutable painted ID/maximum and clears bindings on search, paging, scrolling, init, close and save. Parchment fields, framed controls and disabled end-page states match the planning workspace. Saving still applies no upgrades and the server revalidates the definition/limits.

Protocol **35** is required on both client and server. Contract storage remains 5; wishlist storage version 1 is independent of book format 3. No native providers, player saves or unrelated mods are edited by installation.

The combined suite adds 28 tests: fifteen wishlist, six availability-transition, four request-correlation and three orb-selection tests. An initial integrated run exposed one combined wishlist test failure; assertions were separated and mutation verification compares pre-existing item data instead of assuming no native NBT.

Manual acceptance in both full packs: save and reload wanted IDs, try duplicate/capacity/removed-provider/stale edits; observe sold-out to available transitions and repeated snapshots; check initial-view silence; filter/page orb goals before clicking, save then return, timeout/retry plan changes, and review GUI-scale appearance. Actual client/full-pack acceptance is separate from dedicated tests and dependency-ID audits.

Roadmap: **10/25 started, 15 not started; none feature-complete**. See [acceptance gaps](roadmap_acceptance_audit_2026-10-22.md). The user should only be told all 25 are done after implementation and meaningful acceptance of every system, not after creating 25 entry points or partial slices.

## Final verification and installation (2026-10-22)

Final source built/reobfuscated and passed **351/351 required GameTests on two fresh dedicated-server launches**. The earlier integrated run had one failed combined validation assertion; separate invalid-item/book checks and existing-NBT equality checks all pass on the final source. Twenty-eight added regressions supplement the previous 323. Packaged wishlist/model/notices/screen/packet/test classes and release metadata were inspected. SHA-256: `89D138251DF3C3CE2A6F68DCBC4BA993D0497309A49F21CD1F8D64B75765ACF7`.

Installed/hash-verified **5.6.93** in Magic Test, Yay Test Pack and Magic Play Test, exactly one active Equipment & Grimoires jar per profile. Each previous jar is recoverable at `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.92-before-5.6.93.jar.disabled`. No player saves or unrelated mods were edited during deployment; wishlist edits persist normally in game.

Both dependency-ID audits passed: Yay 231 IDs / 167 mandatory declarations; Magic Play 306 IDs / 393. They do not certify dependency versions, mixins, gameplay or actual rendering. Dedicated tests retain the documented Specs/Icy/Echo exclusions and unrelated provider warning limitations. Real client/full-pack acceptance remains pending. Restart/update matching clients and server to **protocol 35**; local installations do not update a friend's remote server.
