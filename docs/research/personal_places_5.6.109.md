# My Research Places - 5.6.109

Continues original #18 Research Cartography. Original roadmap remains 14/25 started, eleven not started, none feature-complete. #26 storage/workstations remain queued.

## Player flow

Open Field Notes > MY MAP > MY PLACES. Enter a name and use CAPTURE HERE to record the actual location where your living, non-spectator player stands when the server processes the request. Move to record another location. Search saved labels, dimensions or coordinates; use the overview map and hover details. Hold Shift and click REMOVE to confirm deleting the selected visible marker.

The overview uses the position/dimension from the last confirmed response, not live GPS. Distances are horizontal and only within the same dimension. No terrain is fetched, no chunks are loaded, no portals/paths are inferred and no teleport action exists. Saved personal labels are observations, not proof of discovering a hidden research site or completing an objective.

## Ownership, bounds and preservation

Saved places are keyed to the sender's player UUID in overworld SavedData, independent of the book copy. A possessed Master Grimoire is the access point; copying/transferring it does not copy someone else's personal coordinates. Capture requests contain book/request IDs, expected revision, action, reserved marker ID and label—never player IDs, dimensions or coordinates supplied by the client.

Each owner can retain sixteen places with plain labels up to 48 characters. Empty labels, duplicate exact blocks/dimensions, unsafe packed coordinate ranges, negative times and stale revisions are rejected. The world roster is bounded to 2,048 owners; empty-owner records retain their revision rather than making old capture requests valid again. Capacity exhaustion never evicts another player's markers. Older historical capture times remain history after world-time rollback.

Version-1 personal-place data has strict shapes, types, ID/coordinate bounds, unique IDs/locations and feasible revisions. Unknown/future/malformed data is copied and preserved whole-root read-only, with no decoded locations. No financial or spell progression formats change. Protocol 49 requires matching clients/server. This is separate personal-location storage, not future #26 item storage.

## Interface safety and polish

Exact pending request UUIDs are consumed on response and invalidated by timeout/close. Refresh/search/paging/replies clear stale painted selections. Shift removal uses the visible painted place and snapshot revision. Capture canonicalizes the name and validates the request before entering pending state; no local marker is shown as confirmed. Read-only/unavailable replies hide unconfirmed origins and locations. Compact views use a list without a map; tiny unsupported windows show a GUI-scale/resize message. The older research map now has three width-derived toolbar controls, including MY PLACES.

## Full-pack acceptance still required

In both Yay Test Pack and Magic Play Test: capture named places at distinct actual blocks/dimensions, search/select them and inspect map distances against the refreshed origin. Relog/restart and verify persistence; test another player with a copied book and confirm no coordinate leakage. Remove a visible selection with Shift; verify old revisions, timeouts and duplicate captures do not create/remove unintended markers. Test small GUI scales, long labels, all range settings, dead/spectator capture rejection and unsupported-data notices in disposable fixtures. Confirm no chunks, items, research, rewards, teleports or normal villagers are changed by these operations.

## Verification and delivery

Two agents implemented and reviewed storage and UI; root implemented request/snapshot transport, actor authorization, registration and packet tests. Independent review found no blocking owner/current-coordinate authority flaw. It prompted stricter saved/snapshot revision feasibility, duplicate locations and canonical dimension decoding. All capture owner/location values derive from the live server player; actual FakePlayer tests cover server-position capture and dead-player rejection.

Initial source passed 862/862 required tests. Final unchanged source passed **864/864 required GameTests twice**, at 00:57:19 and 00:59:00 execution-host log timestamps on 2026-10-24; both Gradle processes exited 0. Added 40 cases: 21 storage, 13 packet/actor and six layout tests. Harness exclusions remain Specs/Icy/Echo (`-PincludeSpecs=false -PincludeIcy=false -PincludeEcho=false`); expected optional-provider warnings and negative fixtures do not certify full-pack gameplay or actual rendered appearance.

Both dependency-ID audits passed: Yay 154 top-level/155 nested jars, 231 IDs/167 mandatory declarations; stress 283 top-level/149 nested jars, 306 IDs/393 declarations. These are ID-presence checks only. Packaged personal-place/storage/UI/packet/test classes and version metadata were inspected.

Installed/hash-verified one active 5.6.109 jar in magic test, Yay Test Pack and Magic Play Test. SHA-256: `9A8AD362840F94A53FFC3B60A5B779B68FE5126EE7C574B155C94039B8CEDB02`. Each retains a hash-verified `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.108-before-5.6.109.jar.disabled` backup. No production saves or unrelated mods were edited. Restart clients and update remote servers separately to protocol 49. Full-pack gameplay/visual acceptance remains pending; original 25 are not declared complete.
