# Curios Slot Undo repair — 5.6.65

## Why installed slots disappeared

`SlotUpgradeReclamation.entries` previously ran directly on the client and inspected `getPermanentModifiers()`. Curios 5.14.1 sends its active modifiers through `getSyncTag`, but `applySyncTag` clears the client permanent-modifier set and reapplies every received modifier as transient. Server ownership therefore existed while the GUI reported no upgrades.

Verified against the installed 5.14.1 jar and the upstream [CurioStacksHandler source](https://github.com/TheIllusiveC4/Curios/blob/1.20.x/src/main/java/top/theillusivec4/curios/common/inventory/CurioStacksHandler.java), specifically `getSyncTag`, `applySyncTag`, and `update`.

## Repair and safeguards

- The server sends a bounded, display-only list of slot types, capacities, owned upgrade counts, exact selected installation IDs, eligibility, and buyback prices. The client never infers ownership from its Curios capability.
- All slot types with capacity, plus any suppressed owned upgrades, are visible. Groups without permanent Arcane Horizons/SEC +1 upgrades are protected rather than hidden.
- Each group offers physical-item return or Shift-click Insight sell-back. A sale removes one owned upgrade and credits Insight without also returning an item.
- New installations retain the consumed item's one-item purchase receipt in the player's persisted Forge data. Item returns preserve the receipt. Purchased upgrades retain the existing 50% order refund. Crafted, traded, and old untracked installations receive 60 Insight salvage; missing historic receipts are not invented.
- Transactions check the exact installation ID and quoted value. New installations use fresh UUIDs so a delayed sale cannot target a replacement installed after an earlier sale.
- Capacity reduction follows Curios 5.14.1's additive/base/total multiplier rules. Every equipment and cosmetic position that would disappear must be empty. Base, transient equipment, and other-mod modifiers are never removed.
- Rejected transactions refresh both Grimoire and slot snapshots. The Slot Undo page refreshes every 40 client ticks and on entry.
- Network protocol 20 requires matching client/server builds. No world files or Curios configuration are rewritten.

## Verification

Seven additional Forge GameTests cover the actual Curios sync distinction, snapshot and transaction serialization, all-slot visibility, current/legacy ownership, protection of foreign/transient/base slots, replay rejection, price changes, preserved purchase receipts, real upgrade-item use, replaced installations, occupied multiplied equipment/cosmetic slots, full Insight balances, and packet count limits.

Result: production build/reobfuscation succeeded; all **56 required Forge GameTests passed** on 2026-10-20. The earlier six-new-test pass also completed successfully (55/55) before the real-installation regression was added.

Run with:

```text
gradle build runGameTestServer -PincludeSpecs=false -PincludeIcy=false -PincludeEcho=false
```

These three existing harness exclusions isolate addons that cannot initialize on a dedicated GameTest server. They are not removed from the playable profiles. Server integration tests do not establish visual correctness in the user's running client.

Client check after restarting: open Insight Shop → Relic Orders → Reclaim → Slot Undo; inspect total/upgrade counts, clear any search query, return an empty upgraded slot, and Shift-click another slot's Insight button. Confirm the total decreases, the Insight increases only on sale, and occupied/protected slots cannot be removed.
