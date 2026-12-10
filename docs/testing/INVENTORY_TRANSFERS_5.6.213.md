# Inventory controls — 5.6.213-dev

Open Arcane Storage, then open the **compass / Terminal tools** side tab (Ctrl+1). Its movable card now contains Quick Stack, Shift: Deposit, Upgrade Storage and Reset Tab Layout. Sorting remains beside the search field.

**Quick Stack** moves items from the 27 main-inventory slots only when an exact matching variant was already present anywhere in storage. Names, item tags and provider metadata participate in identity matching. It does not seed new variants. Search filtering does not limit this operation.

**Hold Shift and click Deposit** to deposit the main inventory, including new supported variants. The hotbar, worn equipment, offhand and cursor are excluded. An occupied cursor blocks the operation. Grimoire books and unsupported items remain in their original slots. Items that cannot fit also remain in place, including the exact remainder of a partially accepted stack. Individual Shift-click transfers remain available.

Both actions use the existing server-owned menu/session/revision checks. Duplicate and stale requests cannot replay a transfer. Bulk actions have a short server cooldown; the client disables their buttons while waiting. This adds no storage capacity, changes no unlock costs and does not migrate saved storage data. Network protocol is **89**; clients and server must use the matching release.

The terminal header briefly displays transfer feedback. Hover it for the full message and storage totals. Ctrl+F focuses search; Escape clears a focused nonempty search before closing the terminal or a nonmodal card. Modal workspaces continue to block interaction with the terminal behind them.

## Focused tester pass

1. Store a named paper variant. Put the exact variant, differently named paper and an unrelated item in the main inventory; put another matching stack in the hotbar. Quick Stack should move only the exact main-inventory match.
2. Hold Shift and click Deposit. Supported main-inventory items should move, while hotbar items and a spare Grimoire remain. Verify armor, offhand and Curios are unchanged.
3. Leave four item spaces in storage and deposit a larger stack. Four items should move; the exact remainder must stay in its original inventory slot. Try a full variant limit and a full metadata budget separately.
4. Repeat quickly, hold items on the cursor, close the book, reopen from a lectern and reconnect. Check custody and quantities each time. Test inventory synchronization with another player/server before multiplayer sign-off.
5. Search, press Escape, sort, scroll, resize and move the tools card. Verify no controls overlap slots and the feedback remains readable at your GUI scale. Live visual acceptance remains separate from automated server tests.

The compatibility work documented for 5.6.212-dev remains relevant. This inventory release does not claim to fix its remaining quarantined mods or addon resource errors.
