# Integrated storage crafting - 5.6.170

The Crafting side tab now contains real 3x3 input slots and a result slot inside the existing Archive container. It no longer launches a different menu when opened from storage. The normal standalone Crafting workspace remains available from legacy native navigation.

## Checks for the tester

1. Unlock Index, Storage and Crafting using existing requirements. With only Storage unlocked, a Crafting card must show REQUIREMENTS and reject slot manipulation. Unlock Crafting from that popup; returning should show the live card.
2. Open Arcane Storage, expand Crafting (table icon / Ctrl+2). Keep the main item grid visible. Move the Crafting card by its header; check the drawn slots and click targets move together at several GUI scales.
3. Withdraw a log from storage onto the cursor. Put it in a crafting input; take four planks from the result. Only that log should be consumed and archive counts should remain correct. This is a manual cursor transfer; automatic storage ingredient sourcing is not built.
4. Test left/right click in the grid and Shift-click the result with several logs. Outputs should go to inventory, never straight into hidden storage. Shift-click ordinary player inventory retains its existing deposit-to-Archive behavior.
5. Craft a cake and check all three bucket remainders. Also test a few modded recipes with container items. Native RecipeManager and ResultSlot handle recipes, enabled features, remainders and Forge crafting events; arbitrary mod-specific recipe systems are not inferred.
6. Place ingredients but do not take the output. Click RETURN INPUTS, X or Escape to collapse the card. Inputs must return to inventory or drop normally if inventory is full; no preview output may be granted. Reopen and close again to look for duplicates.
7. Close the terminal, switch to another workspace, remove the carried book, move out of lectern range, and disconnect with ingredients present. Check custody/recovery. Abrupt process termination is not guaranteed to save transient crafting inputs; the grid is not persistent storage.
8. Click an input/result on a card outside the main frame and release the mouse there: no cursor stack may be dropped into the world on release. Repeat with a cursor-held stack on other card controls. Try full inventory, a cursor-held result, moving/collapsing the card, and narrow-window modal mode. The cursor should stay visible above the card, hover tooltips should identify items, and the modal must isolate unrelated inventory keys/clicks.
9. Confirm existing 54-slot Vault and aggregate Archive contents are unchanged, and that Archive/Progress and Index unlocks behave as before.

Protocol **85** is required on clients and server because the combined menu adds ten native slots and synchronized crafting state. No storage schema/capacity migration occurs. Normal search/sort, item variants and archive request authentication remain in place.

Current limitations: single-slot left/right clicks and Shift-click crafting are supported; drag-painting ingredients and recipe-overlay transfer into the movable grid are not implemented. Anvil/Smithing cards still launch separate native menus. Enchanting/furnaces, capacity-shop upgrades, storage-fed crafting and automation remain unfinished. Live full-pack visual and multiplayer acceptance remain pending.
