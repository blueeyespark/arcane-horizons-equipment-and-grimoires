# Personal Research Cartography (5.6.94)

Roadmap **#18** starts at **Field Notes > Sites > MY MAP** inside the Master Grimoire. The map shows a north-up X/Z overview around the server's position snapshot, four selectable ranges (32/128/512/2048 blocks), personally contributed site records, pin markers and paged selection/details. Gold markers are bookmarked, purple is selected, green is active, and the plus marks the player's snapshot position. Altitude is not represented. Refresh after moving or changing dimensions; this is not per-tick GPS.

Only sites with the requesting player's positive persisted contribution are included in this personal view. Completing a site or later expiry does not erase that observation while the site record is retained. Merely opening the public world-site ledger, copying a book, or supplying a site UUID does not grant personal map coordinates. This first slice does not include every merely sighted place, arbitrary user notes or external waypoint integration. The existing world-owned/public Sites ledger keeps its separate behavior.

## Pins, bounds and authority

Select a row and PIN SITE or UNPIN. At most sixteen UUID references are stored in a separate version-1 book field; no site coordinates are saved in the book pins. Pinning revalidates actual personal contribution on the server. Coordinates always come from an authorized current site record, not a copied/stale bookmark. An unavailable reference is shown without coordinates/title and may still be removed.

At most 64 authorized personal sites are transported. Valid pins take priority, followed by current-dimension sites, active status and same-dimension distance with deterministic identity ties. Omitted sites are disclosed. Different-dimension sites remain in the list with explicit unknown direct distance; they are not plotted on the current dimension's map. Far-off-map sites remain in the list; use a larger range or compare the coordinates. No inferred portals, terrain, routes, chunk loading or teleports occur.

Owned-book authorization, independent pin revisions, exact request UUIDs, bounds and schema validation protect updates. Stale edits fail and refresh evidence; unknown/future/malformed data is preserved read-only. Reads do not initialize/migrate pins. Snapshot records/lists are immutable, response coordinates are contribution-gated, and negative wire revisions are rejected. Maps grant no rewards, items, casts, mastery, progression or research completion. They do not reserve or reactivate objectives.

## Repair/polish

The old general field snapshot sorted distances without first distinguishing dimensions, so an identically positioned site in another dimension could look nearest. Current-dimension sites now sort first; other dimensions never compare coordinate distances against the local origin. Active status and stable identities still determine remaining ordering. The Sites summary cards adapt to content width, and the heading leaves room for MY MAP.

The map uses code-native parchment/purple/gold panels with bounded list text, selected rows, status/detail hover, snapshot labels, disabled controls, range controls and area-only list scrolling. Projection uses double-precision differences before scaling, equal X/Z scale on nonsquare canvases and marker margins; extreme coordinates remain finite and outside the canvas rather than wrapping inward.

An agent implemented backend/storage/privacy/packets and fifteen tests; root reviewed/integrated the UI, ordering repair and ten projection/compact-footer/wire tests. Equal-width footer controls avoid overlap at compact GUI widths. Protocol is **36**, requiring matching client/server updates. Contract storage remains 5; map storage version 1 and existing field-site storage version 1 are separate.

Manual acceptance in both full packs: contribute to an actual objective, open MY MAP, select/pin/unpin sites, refresh after movement, zoom and page, complete/expire sites, inspect other dimensions, copy a pinned book to a noncontributor, test unavailable references, and change GUI scale. Confirm no terrain/chunks are loaded and no progress/reward changes originate from map actions. Actual graphical/full-pack acceptance is not inferred from dedicated tests or dependency-ID checks.

Roadmap: **11/25 started, 14 not started; none feature-complete**. All approved systems still require genuine implementation and acceptance before the user is told the full 25 are done.

## Verification and delivery

Final source passed **376/376 required GameTests twice**, with successful Gradle builds. Earlier 375-test runs preceded the final compact-footer regression. The dedicated harness excludes Specs, Icy and Echo because of known harness startup limitations; this is not a full-pack runtime certification.

Installed and SHA-256 verified in magic test, yay  test pack and magic play test. Each previous 5.6.93 jar is retained under `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.93-before-5.6.94.jar.disabled`. Installed 5.6.94 SHA-256: `21EB80B98F8A2655E4612670FA4AB0A868DDFCA6F3315CA5D43852C95475042A`.

Both dependency-ID audits passed (Yay: 231 IDs, 167 mandatory declarations; Magic Play: 306 IDs, 393 mandatory declarations). These checks establish ID presence only, not version, mixin or gameplay compatibility. Full-pack graphical/manual acceptance remains pending. Restart to load the new jar; clients and server must match protocol **36**.
