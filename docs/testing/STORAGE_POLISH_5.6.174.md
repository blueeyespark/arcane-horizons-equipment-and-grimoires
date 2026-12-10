# Storage catalog and visual acceptance - 5.6.174

Restart Minecraft. Client and server use protocol 87. Prices, repeatable additive capacity, Archive schema 3 and the separate native Vault are unchanged from 5.6.173.

## New catalog

Open Storage Tools > UPGRADE STORAGE or the Insight Shop storage shortcut. All 19 additions appear in one grid. Click a size, or scroll over the size catalog, then inspect current capacity, capacity after the addition, price per purchase and available Insight. Hold Shift and buy once. The selected size stays available for another purchase.

Hover `?` for exact item/variant counts, metadata budget and repeat-purchase details. Status text has its own strip; hover it for the complete notice. Pending requests disable purchase. Missing Shop access offers its existing unlock flow; the server still checks Index, Storage, Shop and the addressed payment book. Hovering the purchase preview itself does not cover it with a tooltip.

## Terminal and mini cards

The central terminal uses the Grimoire's framed paper, purple/gold header, softer alternating item rows and slot hover. Inventory inputs keep their native positions and custody. The scrollbar has a clear thumb when scrolling is possible; hover shows the visible match range. Bottom meters separate quantity from exact item variety; hover for exact counts and the metadata budget.

Workspace mini cards share bordered book buttons, centered labels and hover states. Gold grips have visible handles. Drag the gold edge of a collapsed tab, or an open card's header; X/Escape closes cards. Tools buttons now only activate in their painted area and respect pending requests. Native Crafting remains live in its card; Anvil/Smithing still open separate native menus. The native 54-slot Vault remains separate storage.

## Tester checklist

1. Check the terminal and catalog at multiple GUI scales/window sizes. All 19 sizes, the preview, status and confirmation should remain reachable without overlap.
2. Select small and large sizes, buy the same size twice, then buy a smaller one. Verify one fixed charge/addition per fresh confirmation. Inspect the readout after closing the catalog, then after save/reload.
3. Try insufficient funds, missing Shop/Index access, a stale quote and lectern-only payment. Confirm readable feedback and no rejected-request debit.
4. Move/reset/expand mini cards; test button edges, hover states, gold grips, search and scrollbar at both ends. Hover quantity/type meters to inspect the separate limits.
5. Keep ingredients or an item on the cursor while opening/closing the catalog. Verify normal crafting and ingredient recovery, with no accidental drops or duplicated output. Repeat with recipe overlays and shaders.

All 1,716 required GameTests passed in the final isolated fixture. Two new layout tests cover selector reachability, control separation and unique click targets. Production audit passed four selectors/four direct calls. These checks do not replace live rendered client/input and multiplayer acceptance.

See STORAGE_CAPACITY.md for unchanged per-size prices and migration behavior; its older arrow/shortcut description is superseded by the full catalog above. Enchanting, furnace workspaces, automatic storage ingredients, fluids and automation remain unfinished.
