# Relic orders and returns journal - 5.6.108

Continues original #14 Trade History / Price Journal. Original roadmap remains 14/25 started, eleven not started and none feature-complete. #26 storage/workstations remain queued.

## Player flow and limits

The Trade Journal now offers MARKET, RELIC ORDERS and INSIGHT LOG views. RELIC ORDERS shows successful catalog purchases, commission results, exchange returns and found-equipment salvage: order/item subject, actual Insight debit/credit, item IDs/counts, opaque per-unit variant digests, observation UUID and game tick. Search applies to the grouped record. Market purchase comparisons remain separate; unlike variants and transaction types are not treated as comparable prices.

New observations retain at most 24 records, each with up to 16 item lines and bounded nonzero Insight deltas/counts. Native receipt-marked outputs are captured before delivery changes stack counts; successful delivery is followed by best-effort append. Returns capture the exact one sold item before shrinking and append only after credit. Failed/replayed transactions add no observations. Catalog/commission revision touching remains exactly once, including delivery exceptions; history is not appended after a failed delivery return. This is not a crash-atomic financial audit or a repair of uncertain native delivery.

The separate book-owned `BookShopJournal` schema 1 retains no raw item NBT. It is never used for prices, refund eligibility, rewards, balance reconstruction or checkout authorization. Copied/transferred books retain their observations but gain no financial rights. Unsupported/malformed journal or parent data is preserved unchanged and pauses this log, while ordinary transaction validation remains independent. Earlier purchases/returns, inscriptions, installed-slot undo and other uninstrumented services are not reconstructed or falsely claimed as covered. Counts and deltas beyond the observation safety limit can be omitted rather than changing checkout behavior.

The screen consumes exact pending response UUIDs and invalidates them on timeout/refresh/close. Unavailable/provider-failed/throttled responses are explicitly unconfirmed: they do not display a fabricated zero balance or empty confirmed history. Read-only requests do not initialize or repair logs. Protocol 48 requires matching clients/server; existing storage formats are unchanged.

## Financial-state preservation repair

Review found that the central Insight debit method could return success even when `root()` rejected an unsupported book and returned a detached compound. Its write did not then change the real balance. Debit now validates a supported book before reporting success. Relic catalog/commission checkout and item buyback also explicitly guard the financial state before delivery, charge or consumption; unsupported/malformed books remain unchanged. Snapshot requests return an unconfirmed unavailable reply instead of interpreting wrong-typed/future data as a confirmed zero balance.

The read-only gate validates known financial scalar types/ranges, bounded Insight history shape and copy-based legacy migration support. Valid legacy history beyond the twelve displayed entries remains supported up to the safety bound of 256 stored rows. This guard is distinct from the new shop journal: malformed observational shop history still cannot block an otherwise valid payment. Other currency-credit callers and uncertain native delivery are not claimed to have received a complete financial audit.

## Related arithmetic repair

Catalog salvage multiplication now widens before division and the existing cap. Conventional enchantment quote accumulation uses bounded long arithmetic and ignores nonpositive invalid levels, including their per-enchantment bonus. Positive legitimate quotes and the existing 300 cap remain unchanged; no new reward rate is introduced. Reports and item NBT are not modified by quoting.

## Full-pack acceptance still required

In Yay Test Pack and Magic Play Test: purchase a catalog item and commission, inspect actual delivered IDs/counts and Insight debits in RELIC ORDERS, return one purchased item, salvage one found eligible item, then refresh/relog/restart. Compare one-item quotes with stack counts and verify failed/stale actions add nothing. Verify malformed/unsupported logs pause recording without affecting independently valid transactions. Test copied-book history without financial authority, long IDs, search/paging/GUI scales, timeout/late replies and provider-failure notices. Confirm normal salvage values and no unexpected item, balance or native-progression changes.

## Verification and delivery (2026-10-24)

Three agents implemented storage, transaction instrumentation and UI; root integrated packets and central debit protection, reviewed delivery ordering and financial preservation, and added wire/debit tests. An initial 809-test run caught an overstrict fixture assuming new books had no provider-created tags. The fixture now checks unchanged pre-existing tag presence and serialized state. Final source adds 72 cases: 21 storage, 15 transaction, three layout, ten packet, eight quote-overflow, eleven financial-state and four central-debit tests.

The completed 824-test source passed before the interrupted handoff. On resumption, two fresh unchanged-source builds both exited 0 and passed **824/824 required GameTests**, at 00:42:03 and 00:43:35 execution-host log timestamps on 2026-10-24. Dedicated flags remain `-PincludeSpecs=false -PincludeIcy=false -PincludeEcho=false`; optional-provider warnings and negative fixtures are not full-pack acceptance.

Both dependency-ID audits passed again: Yay 154 top-level/155 nested jars, 231 IDs/167 mandatory declarations; stress 283 top-level/149 nested jars, 306 IDs/393 declarations. These are ID-presence checks only, not version/mixin/gameplay certification. Packaged journal/financial-safety/test classes and version metadata were inspected.

Installed/hash-verified one active 5.6.108 jar in magic test, Yay Test Pack and Magic Play Test. SHA-256: `A5F72A7EDFD06CABD18C01751BC0E08DBD26B4DF4FE66D3A2689F7D7230FCDC4`. Each retains a hash-verified `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.107-before-5.6.108.jar.disabled` backup. No production saves or unrelated mods were edited. Restart clients and update remote servers separately to matching protocol 48. Full-pack graphical/gameplay acceptance remains pending; malformed-data checks should use disposable fixtures/worlds rather than production-save edits. Original 25 are not declared complete.
