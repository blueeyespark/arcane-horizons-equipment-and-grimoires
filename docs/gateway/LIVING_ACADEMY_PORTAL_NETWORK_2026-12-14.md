# Forgotten Realm — Portal Network & Navigation Polish
**2026-12-14 — in-development test slice on `feature/living-academy-playtest-01`**

## Owner decisions integrated

1. **A portal is a shared place.** Two players stepping through the **same physical source Gateway** arrive in the same saved Academy arrival chamber. The source Gateway's dimension and connected veil position identify its destination; a player's identity does not.
2. **Different entrances may link to different Academy chambers.** A random first assignment is made once **per physical source Gateway**, then saved in realm `AcademyPortalLinks`; multiple visitors share it. The four-room first Gateway Ward limits current distinct destinations, so different source portals *may share* one chamber until the Academy expands.
3. **No player should become permanently stranded in the enormous branching school.** A free test command `/arcane_horizons academy recall` safely returns them to the central Academy court, and `/arcane_horizons academy leave` uses their own persisted return ticket to safely leave the realm. Both are intentionally accessible to non-operators in the test slice.
4. **Discoverable portals lead into the Overworld.** An ancient Forgotten Crypt portal within the generated Academy serves as a first actual example. On first crossing it resolves a safe Overworld surface location from a deterministic portal-specific set and persists that landing. Anyone who enters **that same discovered portal** later shares its destination. It never destroys blocks to make a landing. If unsafe/unavailable, it refuses to teleport and players can still use recall/leave.
5. Existing original Academy Gateway/arrival wards and per-player **return tickets** remain intact. The portable travel ticket is distinct from shared portal links: it is only used for the usual Gateway return/leave action.

## Exact first playtest behavior

- Activate a Gateway in the Overworld. The Realm stores the gateway's physical identity and its assigned wing; party members entering this source portal reach the same chamber. Existing pre-v1 saved worlds keep their original public hub.
- Reaching the Forgotten Crypt (fourth generated sector of the introductory exploration sequence) reveals a small return veil. Crossing it selects and saves a safe *portal-specific* Overworld landing and sends the player there.
- Before entering that hidden veil, record the Overworld coordinates and test with a second player: both should exit at the same location once the link exists.
- Run `/arcane_horizons academy links` in the realm to check number of saved source and exit links. Run `/arcane_horizons academy chamber` for your last linked chamber.
- From anywhere in the Academy, `/arcane_horizons academy recall` goes to the public court, and `/arcane_horizons academy leave` returns through the player's independent departure ticket, finding safe nearby landing or Overworld spawn fallback.
- The route stays stable across logout, server restart, separate gateway entries and multiplayer. This is an expected **acceptance test**, not yet confirmed in a live multiplayer server.

## Final worldbuilding direction (planned, not fully implemented)

Make the portal network an intentional feature of the ever-growing campus:
- **Public Gateway Stations:** signposted stable travel hubs in grand halls and courtyards, like stations in a magical city. Every school sector needs an unbroken route back to at least one hub.
- **Return Markers / Academy Compass:** a crafted or discoverable magical item that offers a clear path back to the central Chapel, with the current recall command as test harness. Do not require operators or slash commands in final survival gameplay.
- **Ancient Forgotten Gates:** rare hidden one-way exits in dungeons, towers, gardens, rooftops, overgrown research stations or catacombs. Their destinations are deterministic and shared by source identity.
- **Linked Overworld Anchors:** later create a recognizable return gate/waystone near a safe Overworld destination with consent-safe, chunk-aware placement (not built in current slice). Distinguish one-way exits from intentional two-way gateways.
- **Wayfinding:** chapel compass heading, academy maps, carved directional plaques, colored district sigils, illuminated paths, retreat/respawn mechanisms, and signposted shortcut passages. Do not rely solely on portal teleportation for navigation.
- **No accidental hostile teleport traps:** show destination identity before crossing, retain cooldowns, never accept unsafe landings, and do not allow missing addon blocks to invalidate the core return network.
- **Persistent identity migration:** if a realm already saved an `AssignedGatewayChamberId` per player, keep that historical value for diagnostics, but the new source-keyed portal map becomes authoritative. Different historic personal rooms entering via one Gateway cannot both remain authoritative; preserve legacy data rather than silently deleting it.

## Major limits and known work remaining

- The first crypt portal is a **functional block-pair prototype**; a full hand-built exit arch, discovered destinations/waystones, proper in-game destination preview, and item-based recall are **not yet implemented**.
- Overworld destinations are persistent **safe landing positions**, not necessarily a matching built portal in the Overworld. The player may need to build their own nearby return portal.
- The worldgen still has a **48-sector test cap** and temporary main-thread placement, not true infinite chunk-safe procedural districts. Nine unique full dungeons, narrative secrets, addon-world structure placement and mature navigation UI remain forthcoming.
- A source Gateway that is rebuilt in a different location receives a new identity. Changing its veil geometry can alter its canonical connected-component key. Long-term portal-core block entity IDs should eventually replace coordinate-derived keys.
- Strict world save safety: no automatic modification of old saves, no unapproved main merges or CurseForge publishing. Live game client and dedicated-server acceptance is required beyond CI.

## Acceptance matrix

| Scenario | Expected outcome |
|---|---|
| Players A and B use the same Overworld source Gateway | Same Academy wing, even if one player enters later |
| Players A and B use distinct Overworld Gateways | Stable per-gateway mapping; may share wing under limited four-wing prototype |
| Player travels several academy districts away | Recall returns safely to shared court; leave returns to their own Overworld ticket |
| Players A and B find the same crypt gate | Same fixed Overworld landing; persisted across restart |
| Exit portal's chosen Overworld spot becomes unsafe | Refuse invalid teleport or safe nearby fallback; do not overwrite Overworld |
| Logout, death, server restart | Preserved source links and independent personal tickets |
| Existing historic realm | No forced new Academy Ward or retroactive rebuild |
| Removed addon | Normal base campus and Gateway return functions still usable |

**Verification status:** source committed with static CI contracts. Client-side, dedicated-server and add/remove-mod tests have not been performed in this chat. Do not call this a fully tested or final released dimension.

## Final safety and save-compatibility refinements in this slice

- The original Overworld `Mana Focus` is now the preferred **stable physical identity** for a crafted Gateway. Simply reactivating the same ritual veil should not reroll its destination; naturally generated gates with no focus still use connected veil-block coordinates.
- A party returning through a standard Academy Gateway first targets the **shared physical source gate** (within a validated world border), then falls back to its original personal return coordinates if that source was removed or damaged. The source chunk is loaded safely when checking the return, because players can be far away for hours.
- The portal-link registry has an explicit capacity guard: if no new persistent link can be saved, arrival falls back to the stable public court, while discovered exits reject an unrecordable new link rather than silently sending people to different random Overworld locations.
- The survival **Academy Recall Sigil** exists with a temporary vanilla-item icon and a recipe using paper, amethyst shards and an ender pearl. Final custom art is an open polish task.
- The updated Forge Gateway GameTest fixture checks same-source group entry/return, lost-player recall, serialized discovered exit links, source-focus identity across portal reactivation and broken-anchor refusal. CI verification does not replace real multiplayer playtesting.

