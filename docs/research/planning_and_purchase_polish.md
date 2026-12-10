# Build Planning and purchase stacking (5.6.88)

## Picker follow-up (5.6.89)

The target browser now uses a parchment search field and framed controls matching Build Planning. Page buttons disable at the ends, empty searches explain the result, headings/counts stay within their columns, and wheel paging only responds over the results area.

CHOOSE resolves an immutable copy of the painted row, not a live index into mutable search results. Search changes, page navigation, resize/reinitialization and closing invalidate click bindings until the next draw. New tests cover invalidation, independent copied rows, and empty/out-of-range pages. The selector still records only a reference: adding the target remains an explicit server-validated action, not a grant, purchase or unlock. Protocol 33 and contract storage 5 are unchanged. Real client/GUI-scale acceptance remains pending.

Build Planning now opens in a compact target-first view. Use ADD TARGET/BROWSE to pick a target, EDIT PLAN for names/manual IDs/capture/pinning/deletion, and DONE to return to the larger target list. The editor keeps its values through toggles and target selection. Capture, deleting a plan and removing an item with linked orb goals still require Shift confirmation. Scroll the target list with the mouse wheel or use PREV/NEXT; REFRESH updates server evidence after inventory/gear changes.

The panel uses the Grimoire's purple/gold/parchment treatment, human-readable native spell names and available icons, smaller status-accented cards, bounded text/action columns and compact paging. At panel height 242 (the supplied high-GUI-scale screenshot), three rows fit rather than the former single row. At height 390, seven browsing rows or four editor-mode rows fit. At minimum supported panel height 224, the editor hides its secondary browse shortcut/help and list rows instead of overlapping the footer; the top browse control remains available. Original IDs and full route explanations remain in hover details. These are headlessly checked geometry rules, not a claim that an actual client screenshot has been reviewed.

## Why purchased bookshelves would not stack

Insight purchases carried an `ArcaneHorizonsExchangeOrder` compound with a fresh random `Order` UUID for every transaction. Minecraft only combines stacks with compatible item data, so otherwise-identical bookshelves from different purchases stayed separate.

Stackable items now use a canonical version-2 receipt containing their per-item Buyback value rather than a transaction UUID, original price or source. Same item/native data and same per-item refund can combine through normal inventory behavior. One-item buyback still consumes exactly one and preserves the original quote; stack splitting/merging does not multiply transaction or commission payouts. Ordinary nonstackable tools, enchanted/custom variants and different refund values remain separate.

After restarting, carry the affected old purchases in your main inventory/offhand and open the Master Grimoire. It normalizes only recognized legacy receipt shapes. It does not move items, merge slots for you, change quantities, edit native NBT or modify player save files offline. You can then manually combine compatible old stacks; newly bought compatible items also merge through normal inventory insertion. Items in chests/nested containers or functional/cosmetic Curios are not traversed. Move an affected stack into normal inventory and reopen the book if needed.

Limits are intentional: a refundable purchased block does **not** merge with an ordinary unreceipted found/crafted block, since that would erase or fabricate refund entitlement. Different per-item return values also cannot merge without changing someone’s payout. No refund value is silently reduced to make stacking possible. Unknown/future receipt versions, extra fields and malformed known receipt data are left untouched. Purchase history remains in the existing transaction/research records; nonstackable items retain their separate order identity.

## Source Library wording

Source records retain base item IDs, not each consumed source's full spell/container NBT. Generating a hover name from a newly constructed empty source could display misleading text like None Scroll. The library now uses the item's generic description and a provenance-aware tooltip, keeping the actually recorded taught-spell list separate. Missing providers get a readable reference fallback, without fabricated spell data.

Protocol remains 33; contract storage remains version 5. Restart matching clients/server. Full-pack gameplay, GUI-scale appearance and optional-provider acceptance still require real client checks in Yay Test Pack and Magic Play Test.
