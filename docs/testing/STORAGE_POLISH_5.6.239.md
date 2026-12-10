# Arcane Horizons 5.6.239-beta â€” one storage terminal

Main target: Yay. Other test profiles and foreign mods are unchanged.

## Changes

- Removed the separate Legacy Vault card from the terminal rail, named chooser and shortcuts. Sixteen tools/workspaces remain accessible through TABS.
- Existing former vault stacks import automatically into the main terminal the next time storage opens. Exact metadata and quantities are preserved; identical variants merge while existing main-storage entry IDs stay stable.
- The import receipt and imported entries save together in archive schema 5. Reopening, withdrawing items and reloading cannot repeat that import.
- The old payload remains sealed recovery data, with no player-accessible second inventory. It is not deleted or consumed across a separate save file. Existing crafting/smithing/anvil unlocks remain.
- A nonempty former vault receives one 4K allowance to retain its previously owned space. Empty sources grant no extra space. If an import cannot fit the hard safety budgets or either source is unsupported/read-only, it makes no partial transfer; the old source remains protected and the player gets a notice.
- All public workshop links now enter the storage terminal with their matching embedded card. Anvil, Smithing and Crafting no longer replace the terminal with standalone screens. Earlier station button IDs also use embedded station controls.
- Corrected terminal return-context handling and stopped resize/reinitialization from reopening a deliberately closed initial card.
- Retired source references reject insertion, removal, clearing and sorting. Previous Insight, recipe transfer, uncrafting, workstation XP and custody checks remain included.

Protocol: 100. Archive schema: 5 (reads 1â€“4). Older jars intentionally preserve schema 5 as read-only. Do not downgrade a used world without its matching world-data backup.

## Live tester checklist

1. Back up the test world; restart Yay with only the new Arcane Horizons jar active.
2. Open storage on a world with former vault items. Verify every exact variant/count appears in the main grid. There must be no Legacy Vault tab.
3. Withdraw an imported item, close storage, save/restart, then reopen. It must stay withdrawn. Capacity must not grow again.
4. Open Anvil, Smithing and Crafting from book links, storage tabs and return links. The main grid should remain visible; drag/drop, recipe transfers, native costs and results should work normally.
5. Close a card, resize/change GUI scale and verify it stays closed. Check the named chooser, all 16 entries, lock prerequisites and clear input labels.
6. Check full storage, modded enchanted gear, separate recovered enchantment books/curses, uncrafting recipe selection, Shift results and closing with unfinished inputs.
7. Check REI transfers for crafting, smithing, stonecutting and cooking; check cursor items and browser overlays around open cards.
8. Test lectern access, book removal, another player, and reconnect. Ownership and locks must remain enforced.

Headless test receipts and packaged API checks are evidence for the specified contracts; live appearance, full installed-pack gameplay and multiplayer still require these tester checks. The reference pack remains read-only; no external storage mod code is copied.

## December main-target delivery

5.6.239-beta is installed in Yay only, with a verified backup and unchanged foreign mod inventory. Its exact Forge 47.4.10 / Iron 3.15.6 fixture passed 116 checks. Earlier mirror results are historical evidence, not certification of this release across all six packs. The broader compatibility sweep remains deferred; this release includes targeted Index unlock polish. Live GUI/JEI and multiplayer acceptance remain pending.
