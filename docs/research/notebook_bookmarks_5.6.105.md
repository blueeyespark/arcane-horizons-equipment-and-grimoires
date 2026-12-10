# Saved observed spell sequences - 5.6.105

Continues original #5 Spell Combination Notebook. Access: Casting Loadout > NOTEBOOK. The original roadmap remains 14/25 started, eleven not started and none feature-complete. Storage/workstations remain future #26 work.

## Scope and safety

The notebook distinguishes current OBSERVED groups from SAVED snapshots. A pin preserves the exact observation count, timing, sequence and dimension from the server's current personal history. It is a frozen reference, not lifetime progress, a fresh cast or verified synergy. Custom annotations and provider-confirmed interaction adapters remain future work.

Bookmarks are player/world-owned, not book-owned, with eight entries per player and 2,048 owners. Identical spell-order/dimension keys cannot consume duplicate slots or silently replace historical evidence. Removal is personal and does not alter the Research Ledger. An owned Master Grimoire is required for requests; no supplied player UUID, rewards or cast execution is accepted.

New pins must exactly match an observation freshly derived on the server. If retention, timing or counts changed since the displayed snapshot, refresh and select again. Mutation results return authoritative saved rows and a bounded sanitized notice. Unsupported/invalid bookmark data is preserved whole-root read-only, with no decoded rows or writes. Existing pins remain historical evidence even after time rolls backward; they are not fed into current observation counts.

Empty-path spell/dimension IDs are rejected. Malformed retained entries break the chronology chain instead of crashing the notebook response. Protocol 45 requires matching clients/server. Bookmark storage is separate version 1; other progression/storage schemas are unchanged.

## Interface

Observed and Saved views share searchable, selectable cards. Normal widths show a separate details pane; compact windows keep one list with full hover details, and unsupported tiny windows show a resize/GUI-scale message. PIN/REMOVE uses the exact last-painted selection and snapshot binding. Search, paging and view switches clear painted targets; pending actions disable mutations. Timeouts discard the snapshot and selection so refresh is required before another action. No local optimistic bookmark change is displayed as confirmed success.

## Full-pack acceptance still required

In both Yay Test Pack and Magic Play Test: cast two different supported Master spells with positive gaps under five seconds; open NOTEBOOK, select an observed sequence and PIN. Confirm it in SAVED, produce enough other activity to age the source out, then reconnect/restart and verify the frozen record. Remove it and confirm it stays removed. Check another player's/copy book cannot expose your saved records. Test stale-pin rejection, capacity, search, paging, compact GUI scales and long hover text. No power, Insight or native research should be granted.

## Verification and delivery

Three agents implemented bookmark persistence, networking and UI; root integrated strict evidence-ID repair, reviewed authority boundaries and verified the combined build. Added 54 tests: 27 storage, 18 packet/action, four evidence-safety and five layout tests. The first backend run had one outdated fixture constructing an invalid Pattern before its rejection assertion; this was repaired. Final unchanged source passed **670/670 required GameTests twice** (08:58:02 and 08:59:30 execution-host log timestamps), both Gradle processes exited 0. Harness exclusions remain Specs/Icy/Echo; provider warnings and negative-fixture errors are not full-pack acceptance.

Inspected packaged bookmark/layout/screen/test classes and version metadata. SHA-256: `E99E8D66248672AE90A470A4D7A52E5C68C8DD41AB248A49BB9619B0B5BD3585`. Installed/hash-verified one active 5.6.105 jar in magic test, Yay Test Pack and Magic Play Test. Each retains a hash-verified `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.104-before-5.6.105.jar.disabled` backup. No production saves or unrelated mods were edited. Restart clients and update matching remote servers separately; protocol 45.

Both dependency-ID audits passed: Yay 154 top-level/155 nested jars, 231 IDs/167 mandatory declarations; stress 283 top-level/149 nested jars, 306 IDs/393 declarations. These certify ID presence only, not version/mixin/gameplay compatibility. Original 25 are not declared complete.
