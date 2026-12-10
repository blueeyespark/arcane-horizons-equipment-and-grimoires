# 5.6.190 ? ordinary item Buyback

Ordinary registered items now earn 1 Insight each. Rotten flesh, bones, string, blocks, logs, crops, dyes, food and ordinary modded materials use this baseline when no existing equipment or purchase-refund quote applies. Existing equipment prices and 50%-bounded receipt refunds remain unchanged. One Shift-click sells one item, not a whole stack.

Master Grimoires and Insight crystals are excluded; use the existing crystal redemption feature. Generic inventory-bearing containers and recognized filled inventory data are excluded from the ordinary fallback. Malformed or unknown purchase receipts remain ineligible. Pack authors can add exclusions using the school_equipment_complements:buyback_excluded item tag.

Eight new regressions cover common items, equipment pricing, zero/malformed receipts, proportional refunds, read-only named item quotes, filled containers, actual one-item sales, full Insight balances and stale fingerprints. Existing stone and appraisal expectations now reflect the requested ordinary-item eligibility. Full release results are recorded in VALIDATION.json.

Live checks: unlock Shop, carry rotten flesh and bones, open Relic Orders > Reclaim > Item Buyback, select an item, then Shift-click SELL 1. Verify the count falls by one and Insight rises by one. Verify inventory refresh after moving items, receipt prices, exclusion-tag reload followed by refresh, and native modded item behavior in both full test packs. Full-pack visual and multiplayer acceptance remain pending.

All original assets and storage layout classes remain unchanged. Protocol 88 and storage schema 3 remain unchanged. No user saves are modified.
