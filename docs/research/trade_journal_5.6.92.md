# Trade History and Price Journal: first slice (5.6.92)

Roadmap **#14** starts at **Insight Shop > Villager Market > JOURNAL**. The journal is part of the Master Grimoire, not a world block. It offers searchable/paged MARKET TRADES and INSIGHT LOG views, REFRESH, Ctrl-F, result-area-only wheel scrolling, selected tabs, parchment input and full status hover text.

## What is recorded

Completed book-market purchases made with this build retain at most 24 observations per physical book, newest first when viewed. Records contain game tick (not real-world date), profession/tier, result ID/count, original input IDs/counts, selected payment, quoted whole-trade Insight alternative, and a native trade-variant digest. The digest includes normalized unit-stack data for result and required inputs, plus result count and profession/tier. Required input quantities and prices are excluded so changes can be compared. Raw item NBT, original enchantment details and names are not retained.

Native-item trades record zero Insight paid; Insight purchases record the complete paid price without claiming the quoted native items were consumed. Terms are captured before output receipts, usage increments and sellout replacement modify state. Recording occurs only after a successful result delivery/drop. Failed payments and rejected old tokens never append observations. Recording is best-effort descriptive evidence, not an atomic financial audit; unsupported capture/data or an unavailable journal cannot block or replay an otherwise valid trade.

The prior retained purchase of the same profession/tier/native variant and explicit result/input IDs is used for comparisons. Display input A/B quantity changes and Insight-quote change, or say unavailable when one observation was items-only. This is **purchase-to-purchase evidence**, not a complete history of every restock, a universal currency valuation or a forecast. A different tagged/enchantment variant or result count is not the same price group. Missing earlier observations mean unknown, not unchanged prices.

Legacy purchases cannot be reconstructed. Relic orders, commissions, other shops and ordinary villager transactions are not added to this market-trade list in this first slice. The separate Insight view may contain their existing book deltas/reasons, as well as research/refunds; it is not a native-barter log.

## Rolling Insight repair

The existing Insight history retains twelve recent entries, not lifetime earnings/spending. Statistics now says RECENT INSIGHT and shows the retained count alongside current balance. Long arithmetic handles accumulated signed integer extremes without wrapping. The reader examines only the latest twelve candidate entries, validates field types and never rewrites legacy/malformed history on read. Old out-of-window entries are not pulled forward to replace malformed recent candidates.

The journal shows those bounded Insight deltas newest first, with overflow-safe earned/spent sums and a current server balance. The limited log need not reconcile to the balance; older entries age out and administrative balance assignments are not reconstructed.

## Data/authority boundaries

`BookTradeJournal` is a separate version-1 field under the existing book root, capped at 24 records with bounded IDs/counts/prices. Reads do not initialize journals or migrate data. Unknown versions/fields, invalid root/list shapes or malformed records are preserved unchanged; malformed journals decline further appends rather than rewriting history. Copying a book can copy its descriptive history but grants no claim, refund, currency, mastery, stock or progression. This log is not an authenticity proof or a security receipt.

A new read-only packet pair looks up the requesting player's owned Master Grimoire. Responses contain only the bounded entries, bounded/sanitized Insight reasons and notice, current balance, book ID and request UUID. The client rejects unrelated/stale request IDs. Request throttling does not mutate book data. Journal refresh does not run book repair, trade factories, restock, materialization or purchases.

Protocol is **34** on both client and server; old protocol-33 builds must restart/update together. Overall book format remains 3 and contract storage remains 5. Ordinary villagers, native currencies/progression, purchase receipts and refund values are unchanged.

Fifteen regressions cover successful native/Insight purchases, failed/replayed requests, retention and serialization, quantity/price grouping, native NBT separation, explicit item-term separation, future/malformed preservation, journal failure isolation, absent/copied read-only behavior, signed-integer extremes, bounded legacy reads, packet identity/terms and text/list safety.

Roadmap is **9/25 started, 16 not started; none declared feature-complete**. Manual acceptance in both full packs: make native-item and Insight trades, open JOURNAL, compare actual paid terms and alternative quotes, repeat an identical variant at changed prices, inspect distinct enchanted variants, search/filter/page and resize, refresh after purchases, check recent statistics, and confirm no earlier or foreign trades are invented. Actual rendering and full-pack gameplay need client acceptance separately from headless tests/dependency-ID audits.

## Final verification and installation (2026-10-22)

The final source built/reobfuscated and passed **323/323 required GameTests on two fresh dedicated-server launches**, including fifteen new journal/statistics/packet regressions. An earlier intermediate build passed 321 tests before failure-isolation and explicit item-term comparison coverage were added. Packaged model, totals, screen, request/response and test classes plus version metadata were inspected. SHA-256: `DF71B111DB3A3E327CDDFE8EF563F387DD7721BBE2EDD74FD01556B96F539ED8`.

Installed/hash-verified **5.6.92** in Magic Test, Yay Test Pack and Magic Play Test, one active Equipment & Grimoires jar per profile. Previous jars remain recoverable in each profile at `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.91-before-5.6.92.jar.disabled`. No player saves or unrelated mods were changed during deployment; new journal records persist through normal in-game saves after successful trades.

Both dependency-ID audits passed: Yay 231 IDs / 167 mandatory declarations; Magic Play 306 IDs / 393. These checks do not certify dependency versions, mixins, gameplay or rendering. The dedicated harness retains its documented Specs/Icy/Echo exclusions and unrelated Iron's Botany loot-modifier warnings. Actual client/full-pack acceptance remains pending.

Restart and update matching clients/server to **protocol 34**. Installing these three local profiles does not update a friend's remote server. Journal records begin with this build; prior trades cannot be reconstructed.
