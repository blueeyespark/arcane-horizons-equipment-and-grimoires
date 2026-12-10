# Personal notebook annotations - 5.6.107

Continues original #5 Spell Combination Notebook. Original roadmap remains 14/25 started, eleven not started, none feature-complete. #26 storage/workstations remain queued.

## Scope and safety

In Casting Loadout > NOTEBOOK, select a SAVED observation and add a private single-line note of up to 160 characters. Save explicitly; an empty note clears it. This is player-authored commentary, not a provider-confirmed interaction or new cast evidence. Notes cannot grant mastery, items, Insight or native research.

The server resolves the sender's saved pattern and requires both the exact historical pattern snapshot and the expected prior note. A missing/changed saved pattern, differing current note, another player's records or read-only storage cannot authorize an overwrite. This compares current values, not a separate permanent edit-history revision. Book ownership remains required. New pins retain their original observation evidence, and annotations never enter the Research Ledger or count as casts.

Bookmark schema 2 migrates version-1 snapshots with empty notes. No historical commentary is invented. Current-format missing/wrong-typed/oversized/unsafe note data preserves the whole saved root read-only rather than dropping records. Protocol 47 requires matching clients/server; other progression formats are unchanged. Preserve matching world backups before downgrading; older bookmark readers retain version 2 read-only.

The SAVED editor has a separate band above paging controls, with compact selectable rows in short viewports. Selection/search/page/view changes discard an unsaved draft with a notice rather than retargeting it. Pending and read-only states disable edits; timeouts invalidate the snapshot. Explicit saves normalize surrounding spaces and pasted formatting/control characters before strict packet validation, display the normalized draft and skip canonical no-ops. Confirmed notes are searchable and shown in details/hover text; raw drafts never become confirmed annotations locally.

Related repair: optional-provider failures during book lookup or notebook bookkeeping now produce an empty unavailable response rather than escaping onto the server thread. No observations or changes are confirmed by that response; it does not falsely promise rollback if an error occurred after a mutation.

## Full-pack acceptance still required

In both Yay Test Pack and Magic Play Test: pin an observed sequence, select it in SAVED, enter a note and save. Reopen/relog/restart and verify it remains personal. Clear it with an empty note; verify no history/mastery change. Use two stale views to test expected-note rejection, and remove/re-pin a newer observation to verify an older edit cannot change it. Test search/paging/view switches, long notes, compact GUI scales, pending/timeout controls and read-only storage notices. Dedicated tests and dependency-ID audits are not full-pack gameplay/visual acceptance.

## Verification and delivery

Three agents implemented storage, packets and UI, with independent authority review. Root integrated protocol/version, reviewed migration and caught a client crash path where raw trailing spaces/pasted controls reached strict request validation. The editor now canonicalizes at explicit save, skips unchanged normalized values, and constructs the validated request before entering pending state. Initial source passed 745/745 tests; seven draft-normalization cases were then added. Final unchanged source passed **752/752 required GameTests twice** (17:08:45 and 17:10:26 execution-host log timestamps), both Gradle processes exited 0. Added 43 cases: 14 storage, 18 packet/action, four layout and seven draft tests.

Dedicated flags remain `-PincludeSpecs=false -PincludeIcy=false -PincludeEcho=false`; expected optional-provider warnings and negative fixtures do not certify full-pack gameplay. Both dependency-ID audits passed: Yay 154 top-level/155 nested jars, 231 IDs/167 mandatory declarations; stress 283 top-level/149 nested jars, 306 IDs/393 declarations. These are ID-presence checks only.

Inspected packaged annotation classes and version metadata. Installed/hash-verified one active 5.6.107 jar in magic test, Yay Test Pack and Magic Play Test. SHA-256: `8D10EF0542DFA2B95EF4760718E5B69E9675F4CA8DFB6BA96EDEFEA67F388730`. Each retains a hash-verified `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.106-before-5.6.107.jar.disabled` backup. No production saves or unrelated mods were edited. Restart clients and update any remote server separately to protocol 47. Bookmark schema 2 migrates on normal play; preserve matching world backups before downgrade. Original 25 are not declared complete.
