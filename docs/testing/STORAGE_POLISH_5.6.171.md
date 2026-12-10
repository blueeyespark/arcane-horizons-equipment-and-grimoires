# Storage visual/entry polish - 5.6.171

This pass targets the provided screenshots: the large stalled Ready-to-open dialog, ambiguous A/R buttons overlapping the item row, and scattered side icons.

## Changes

- Storage entry sends one existing OPEN_ARCHIVE intent. If unlocked, the server sends access information and opens the actual terminal; if locked, the same response supplies requirements without spending resources. No second automatic request is needed merely to enter an owned terminal.
- Server pacing has separate bounded VIEW / UPDATE / OPEN lanes. A preview or unlock no longer throttles the next legitimate open; repeated station opens still share one cooldown.
- The pending entry is a small 238x64 GUI-unit status card. The requirements dialog is 264x174, with a separate area for three materials, payment choice, status and confirmation. Failed owned entry has a small retry card instead of a full Ready page. No automatic purchase retry occurs.
- Search and sort controls end before the item grid. Sorting uses BY NAME / BY AMOUNT / BY MOD; SYNC and close are in the header. Slot surfaces, card headers and capacity meter follow the book palette.
- Automatic side tabs form one contiguous rail and reflow as a group. User-placed closed-tab positions are separate from expanded-card positions. Open cards have the same purple/gold header and X treatment as the book.
- Tools includes RESET TAB LAYOUT. This clears session-local layout preferences and closes cards; closing a live crafting card returns its real inputs as before. It does not change stored contents, unlocks or capacity.
- Failed native workstation opens now show their notice in the side card. Existing live crafting, native custody and payment rules remain in place.

## Acceptance checks

1. Open owned Arcane Storage from the Index, hotkey and lectern. It should enter storage after server confirmation, without the large Ready screen or another required click. Rapidly preview, unlock and open to check the former self-throttle case.
2. With Storage locked, inspect item and Insight routes. Counts/payment must remain server-confirmed; opening/closing the popup must not spend anything. Shift confirmation remains required. Verify prerequisites and the original 10-spell/four-Rank-5 Index requirement.
3. Check search, all sort modes, SYNC and close. The controls must not cover the first row at GUI sizes such as 320x240, 480x258 and a large window. Stored count and bottom capacity bar must agree with actual contents.
4. Open several side cards; remaining automatic tabs should stay together in a rail. Move open cards and closed tabs independently, resize, reopen, then reset the layout. Check no inaccessible icons or slot overlap. Small windows may use the existing explicit modal.
5. With ingredients/output on the cursor or in the crafting card, move/collapse/reset and reopen. Inputs must return correctly; unclaimed output must not be granted, and mouse release outside the central frame must not drop the cursor stack.
6. Try a locked/failed Anvil or Smithing open and check readable feedback. Test both carried-book and nearby lectern access, then leave range/remove the book.
7. Repeat storage conservation, variant metadata and native crafting-remainder checks from STORAGE_CRAFTING.md. Also check the recipe overlay does not steal clicks on side tabs.

Protocol remains **85**; persistent storage schemas, capacity, unlock prices and the separate 54-slot Vault are unchanged. Anvil/Smithing remain separate native menus. Capacity-shop upgrades, enchanting/furnaces, recipe-overlay transfer, automatic ingredient sourcing and automation remain unfinished.

Automated tests cover lane pacing and rail placement/occlusion alongside existing storage/crafting regressions. Final visual/input, shader/recipe-overlay and multiplayer acceptance still requires live client testing.
