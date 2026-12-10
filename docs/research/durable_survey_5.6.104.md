# 5.6.104 - Durable survey evidence and Field Notes polish

Continues original #16 Expedition Chains and #24 Grimoire customization. Original roadmap remains 14/25 started, eleven not started, none feature-complete. #26 storage/workstations remain queued.

## Implementation

- Survey progress accepts a unique four-block cell once per player and site. Exact-position radius, dimension, deadline, participant capacity and bounded packed coordinates are validated before acceptance; no chunk loads are introduced. Only credited cells enter the persisted set. Session/logout caches no longer decide progress.
- Field SavedData schema 2 retains prior counts and reward receipts. Schema 1/missing-version saves migrate with empty known-cell history: historical visited locations cannot be reconstructed, so the guarantee applies to newly accepted evidence. Invalid evidence, duplicate cells/participants, excessive cell counts and missing schema-2 survey evidence preserve the whole root read-only. Maximum 100,000 known cells per site; no progress is invented when capacity is reached.
- Sites/Adversaries rows have separate clipped columns and full wrapped hover details. Summary cards use available logical width. Scrolling clamps when refreshed lists shrink. The open Sites view requests a read-only snapshot every 40 ticks, stopping when another view opens. This is not a claim of a responsive redesign of the fixed logical atlas.
- Trophy title actions return truthful server-confirmed success, rejection or read-only feedback. Bounded sanitized notices preserve exact request UUID checks and the authoritative prior selection after rejection. Titles remain cosmetic.
- Network protocol 44; field schema 2, contracts 7, cosmetics 1. Matching clients/server required. Restore matching saved-data backups before downgrading; older field readers preserve newer data read-only.

## Acceptance still required

In both Yay Test Pack and Magic Play Test: create a survey, visit A-B-A, reopen Field Notes, logout/rejoin and restart; verify no duplicate new progress and correct personal counts. Complete a chain and verify its separate explicit reward claim. Check long translated/provider labels, hover readability and GUI scales. Select/clear an earned title and check read-only/rejected feedback. Dedicated tests and dependency-ID audits do not replace these client/gameplay checks. Normal world villagers and foreign progression are unchanged.

## Verification and delivery

- Initial backend/title build passed 612/612 tests. Final unchanged source, including four layout tests, passed 616/616 required GameTests twice (08:42:12 and 08:43:34 execution-host log timestamps); both Gradle processes exited 0. Harness flags: `-PincludeSpecs=false -PincludeIcy=false -PincludeEcho=false`. Optional-provider warnings and negative-fixture errors remain expected; this is not a full-pack launch.
- Added 27 durable-survey tests, 10 title-feedback tests and four layout tests. Covers A-B-A/logout/reload, negative cells, separate players/sites, exact-radius boundary, expiry/dimension checks, malformed/oversized evidence, legacy receipts, packet bounds and UUID guards.
- Dependency-ID checks passed: Yay 154 top-level/155 nested jars, 231 IDs and 167 mandatory declarations; stress 283 top-level/149 nested jars, 306 IDs and 393 declarations. These are presence checks only.
- Installed/hash-verified one active 5.6.104 jar in magic test, Yay Test Pack and Magic Play Test. SHA-256: `71AB9DB38857FFBF047CE030708FE9D862AD70898E6FE6CDF961E16A10E9EAFB`.
- Each profile retains a hash-verified `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.103-before-5.6.104.jar.disabled` backup. No production saves or unrelated mods were changed. Restart profiles to load; matching remote servers need their own update.
