# Current build tester checklist

Target: **Yay**, Minecraft 1.20.1 / Forge 47.4.10 / Iron's Spells 3.15.6 / IronsLib 1.0.2, using **5.6.228-dev modern**. Clients and server must use matching Arcane Horizons builds. Do not install both native adapters. No Minecraft client was opened for the latest compatibility migration; the tests below still need actual acceptance.

Record your pack, full addon versions, GUI scale and screen resolution. For an issue, send the action sequence, expected result, actual result and relevant latest log/crash report. Separate a fresh-world reproduction from an existing-save reproduction.

## Book and progression

1. Open and close the held Grimoire using the configured controls. Archive and Progress should remain the base entry points. Check search typing, clearing and keyboard focus.
2. With a fresh test character, check the default Index requirement of ten learned spells and four spells at Mastery Rank 5. Cast supported spells successfully and verify counts persist after closing/reopening and reconnecting. Canceled or rejected casts must not produce duplicate progress.
3. Open locked Index features and inspect their prerequisites and item/Insight options. Failed unlock attempts must spend nothing. Successful unlocks should spend the chosen cost once, persist, and respect parent prerequisites. For PAY: ITEMS, test plain materials entirely in your Arcane Storage and split between inventory and storage; inventory should be spent first. A shortage or failed grant must leave both sources untouched. See `STORAGE_UNLOCKS_5.6.223.md`. A copied or replacement book must not create another player's storage or rewards.
4. Visit deeper planning, appraisal, restoration, notebook, research and market pages. Check facing leaves, page turns, readable text, selection and return paths at your normal GUI scale and a smaller window. Storage is the explicit terminal-layout exception. Static layout checks are not visual acceptance.

## Planning and loadouts

5. Create, rename, capture, browse and delete a saved plan/loadout. Reach entries beyond the first visible page. Confirm deletion affects only the selected record and no equipped items disappear.
6. Open a missing target's acquisition guide or shop search and return to the originating plan. Counts should refresh; a preview must not grant items, equip missing gear or spend resources.

## Shop and book market

7. Purchase a normal stackable item such as a plain bookshelf twice. Matching variants should combine normally. Verify inventory, price, Insight/material cost and trade-history changes once per confirmed transaction. Test full inventory and an occupied cursor.
8. Sell supported ordinary items, including rotten flesh when listed. Compare the displayed accepted quantity/payout with the actual inventory and balance change. Protected, equipped or unsupported items should remain in place.
9. Test both original-material and Insight options when offered. Use an offer until its stock is exhausted and verify the book's replacement/restock behavior and trade level. Ordinary world villagers must retain their native offers and progression.
10. Inspect slot undo using upgrades actually bought through our system. Confirm the exact supported modifier is listed, its stated return is correct, and repeating the request cannot return it twice. Native/provider-owned slots must not be silently removed.

## Storage, workspaces and lectern

11. Check unlock material counts with the required plain materials present. Unlock through the chosen available route, open the terminal, search/scroll/sort and reopen it. Capacity and stored counts should persist. Test capacity purchases more than once where marked repeatable.
12. Quick Stack should move exact matching variants from main inventory, without seeding unrelated variants. Shift-Deposit should leave hotbar, armor, offhand, Curios, Grimoire books and unsupported items untouched. Test a named/tagged variant separately from its plain equivalent.
13. Near capacity, deposit part of a stack and confirm the exact remainder stays in its original inventory slot. Repeat with a full variant limit and metadata budget. Close/reopen, reconnect and check totals. Retry or rapid clicks must not duplicate or lose items.
14. Try RESTOCK with actual ingredients in the Crafting grid and matching stock in Arcane Storage. The complete ingredient set must move or none of it; empty slots stay empty. See `STORAGE_UNLOCKS_5.6.223.md`. Open, close and move supported workspace cards. Interact with their native slots, outputs and return controls. The terminal behind a modal workspace must not receive unintended clicks. Check cursor/input/output custody when closing with a full inventory.
15. Place the book on a lectern and open its services. Retrieve it through the normal interaction in survival and creative. Distinguish intentional creative pick-block cloning from an unintended extra copy. Check for a temporary vanilla-book screen, lost book, doubled book or lost storage access.

## Native integration and shared play

16. With installed supported addons, learn/absorb spells, equip a loadout, cast, gain mastery and apply native supported orbs. Provider crafting, research and casting restrictions must remain authoritative. Missing integrations must not invent progress or bypass rules.
17. With a second player, verify personal vault isolation, consent for shared research/mentorship, independent contributions and once-only rewards. Replacing a book or reconnecting must not reset claims. Record this as multiplayer acceptance separately from single-player results.

## Report status honestly

Use **Pass**, **Fail**, **Not tested** or **Outside current scope** for each item. Include the exact supported action or item tested; one working spell or workspace is not acceptance of every addon mechanic. Deferred compatibility and storage expansion are listed in `DEFERRED_NEXT_UPDATE.md`.


## Storage workflow 224

See `STORAGE_WORKFLOW_5.6.224.md`. Test Shift-restock with repeated ingredients, nearly-full inputs and exact named variants; verify native crafting and returned inputs conserve items. Check direct tools/search controls, shortcuts with search focus, and modal input isolation at small GUI scales. Client/server must both use protocol 91. These live checks remain pending.


## Insight and page handoffs 225

See `INSIGHT_PAGES_5.6.225.md`. Check exact credit/refund preservation at the balance limit, the full workshop prerequisite chain, modal layering with expanded side cards and Archive heading/hover readability. Live visual and multiplayer checks remain pending.


## Storage workstations 227

See `STORAGE_WORKSTATIONS_5.6.227.md`. Test Furnace fuel/time, close/reopen/restart persistence, restock and complete output return. Test Uncrafting supported plain recipes, input batch counts, exact preview, full storage rejection, stale confirmation and cancellation. Test separate Grindstone enchantment/curse books, no curse XP, plain repair and full-storage preservation; test Stonecutter recipe choices and one-input output batches. Both sides require protocol 92. Live visual and multiplayer checks remain pending.


## Storage workstations 228

See `STORAGE_WORKSTATIONS_5.6.228.md`. Test every workstation icon page, permanent unlocks, native enchanting XP/fuels/bookshelf power, registered addon enchantment recovery, brewing, fast cooking, campfire and compost persistence. Verify real inputs, output and direct Archive return on held and lectern books. Matching protocol 93 is required. Full installed-pack visuals and multiplayer are pending.
