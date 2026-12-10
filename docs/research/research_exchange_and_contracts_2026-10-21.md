# Research Exchange improvements and recommended next system

Date: 2026-10-21. Baseline: 5.6.70. Implementation target: 5.6.71.

## Recommendation: Research Contracts with an Acquisition Planner

The Grimoire already records spells, per-spell practice/mastery, source provenance, loadouts, Insight spending, relic/orb history, compatibility information and field evidence. The next useful system should connect these records to a player-chosen goal, rather than add a second currency or another general-purpose loot catalog.

The proposed loop is: choose a goal -> see missing requirements -> gather/practice/explore -> verify evidence on the server -> complete the goal and receive a clearly specified reward.

Example: **Prepare a fire spellblade loadout.** The player chooses compatible spells and equipment. The book shows known sources, remaining spell levels, native research requirements, materials and Insight costs. Study tasks use actual recorded casts; acquisition tasks identify craft/trade/loot routes where known. Exchange commissions/services help fill specific gaps, rather than replacing the entire exploration loop with random shopping.

Suggested first release of that feature:

1. Pin one active goal in the Overview, with explicit completed/missing requirements.
2. Support a small curated set of goals: learn a spell, prepare a school loadout, assemble equipment, or expand a Curios slot.
3. Display real known acquisition paths and an honest "native provider process/adapter required" state for custom rituals or machines that the book cannot inspect generically.
4. Verify new completion evidence on the server; never treat inventory possession alone as proof of crafting, or invent historical cast counts that were never recorded.
5. Give bounded, deterministic rewards, such as modest Insight, a named ordinary item, or a limited service voucher. Avoid mandatory daily timers and endless repeatable buy/sell reward loops.
6. Record each claim with a unique completion identity and define ownership before allowing repeated claims across copied/transferred books. Preserve each provider's research and casting restrictions.

This is a **recommendation**, not an implemented contract/reward system. No new native-mod progression locks, global reputation, currencies or contract payouts were added during this shop pass. Optional field expeditions can follow after basic goal tracking is verified; they should not be prerequisite work for ordinary book use.

## Implemented shop foundation

### Server quotes and exact checkout

Previously, villager offers and Slot Undo had server snapshots, but the relic/commission browser still built its own client catalogs. First-tier inscription prices also came from the client configuration. A client/server config or provider-discovery difference could therefore show an unavailable item or a price that the server did not agree with.

`GrimoireShopCatalog` now publishes the server's relic offers, commission list, and per-inscription price/native-research requirement. The client draws shop inscriptions directly from the server quote list, not the intersection with its local policy. Incoming catalog batches assemble completely before replacing the visible catalog.

`GrimoireShopTransactions` gives each book a persisted checkout token. Relic/service, commission, and inscription requests include that token and their displayed price. Success rotates the token; failed requests do not charge, deliver or rotate it. Existing known-spell/native-research guards remain in place. The purchase handlers return refreshed catalog and book state on both success and rejection.

This follows [Forge's distinction between local COMMON settings and synchronized server configuration](https://docs.minecraftforge.net/en/1.20.1/misc/config/), while using explicit [SimpleImpl server-thread packet handling](https://docs.minecraftforge.net/en/1.20.1/networking/simpleimpl/) rather than moving the entire existing configuration schema or changing its defaults. Both references are primary implementation documentation; the design recommendation above is our project-specific judgment.

Catalog transport uses batches of at most 128 entries from each category per packet, bounded part counts, metadata string limits, and a shared assembler. Read requests are lightly throttled; actual checkout responses are not delayed by that throttle. Catalogs are sent on opening/refreshing shop workspaces or checkout, not on every cast or render frame.

### Honest commission fulfillment

The previous Field Kit discovery rule could admit a provider without all advertised item categories. Some orb templates could also deliver unchanged equipment after an upgrade attempt applied nothing.

Now discovery checks category availability; fulfillment validates the actual full result before payment. Field Kit needs two armor positions, a spellbook, a weapon and an accessory. Armor set templates need distinct equipment positions. Provider identity and duplicate item IDs are checked. Orb templates use upgradeable pools and require at least one actual application on every advertised upgraded item. Higher counts are described as "up to" the native limit; upstream upgrade blacklists and caps are respected.

There is no fake fallback reward for a missing mod or incomplete kit. Such a request returns a no-charge explanation. The cached offer list may still include a kit made temporarily unavailable by a later native blacklist/config change; final checkout revalidates and keeps the payment if fulfillment fails.

### Browsing and existing systems

- Relics and commissions share readiness, ascending price, descending price, and name sorting.
- Commissions support provider filtering and full-description hover previews.
- Commission purchases require Shift-click to confirm their random contents. The displayed title identifies the provider; the description states the promised composition.
- Services remain under the catalog's service filter. Master Grimoires remain craft-only.
- Villager native-input/Insight options, book-only same-tier row rotation, item buyback and Slot Undo keep their existing safeguards.
- Relic lookup is indexed, avoiding repeated linear catalog scans during buyback/commission checks.

## Verification and remaining work

New tests exercise actual relic/service and commission checkout, quote changes, insufficient funds, replay rejection, read-only token access, live server catalog batching, out-of-order/partial assembly, server inscription pricing, incomplete kits, upgraded rewards and purchase packet round trips.

The normal dedicated test harness excludes Specs, Icy and Echo for their previously documented startup limitations. Passing that harness does not prove whole-pack compatibility or visual correctness in the user's client.

Verification completed: the production build/reobfuscation succeeded and two fresh dedicated-server runs passed all **91 required GameTests** (80 existing, 11 new shop tests). An earlier run exposed a test-isolation issue: the harness's saved native-only policy disabled Insight for the deterministic stone/dirt/cobblestone fixture. The server correctly refused the payment. The fixture now scopes and restores its own currency/native-only settings, while the native-only regression sets its restriction inside that scope. No production safeguard or test assertion was weakened.

The packaged 5.6.71 metadata, mixin resource and new shop/test classes were inspected. Release SHA-256: `D77F7895687539A2C41EBBED22054E35A2C690E27337ED6138B25A0FA89C1BFC`.

Installed and hash-verified in Magic Test, Yay Test Pack (`yay  test pack`) and Magic Play Test. Each directory has exactly one active Arcane Horizons jar. Each prior 5.6.70 jar is retained as `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.70-before-5.6.71.jar.disabled`. No player saves were edited. Protocol 23 requires matching 5.6.71 clients and servers; these local installs do not update the friend's remote server.

Manual acceptance: restart matching client/server builds, open each shop workspace, compare displayed prices against actual deductions, sort/filter commissions, inspect the full kit description, and Shift-click one affordable commission. Close/reopen and verify prices/catalog remain consistent. Ordinary villagers and provider-owned native progression must remain unaffected.
