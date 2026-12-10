# Storage workstations 5.6.231-dev

All fifteen existing workstation tabs now operate inside the storage terminal. Search, stored items and player inventory stay in the same menu; cards expand, collapse and move beside the grid. Locked tabs retain their existing item/Insight requirements.

## New cards

- Enchanting: equipment/book and native enchanting fuel; three server-calculated offers. Nearby bookshelf power, Forge enchantment hooks, native level requirements and charged XP/fuel remain in effect. Hover an offer for its enchantment clue. Enchanted gear stays in its input until taken or returned.
- Cartography: filled map plus paper, glass pane or empty map. Native scaling, locking and copying operate on the real map data. Click the result to take it; Shift-click moves it to inventory. Deposit it into the storage grid normally.
- Loom: banner, dye and optional pattern item. The Pattern button cycles native selectable patterns; the result icon renders the banner. Native material costs and pattern data remain intact.
- Blast Furnace and Smoker: input, fuel and finished output. Processing continues when the card closes. STORE OUTPUT deposits the complete finished stack and claims cooking XP once.
- Brewing: three bottle slots, ingredient and blaze powder fuel. STORE BOTTLES deposits all three together when idle. Brewing recipes, time, hooks, fuel and advancement triggers are retained.
- Campfire and Composter: input, progress and real output. Saved jobs continue after closing; STORE OUTPUT deposits the finished stack.

Empty-slot hints explain accepted materials. Closing Enchanting/Cartography/Loom or choosing RETURN INPUTS recovers unfinished inputs through native inventory recovery. Closing a processing card retains its saved inputs, fuel and progress. Full storage does not consume rejected outputs. Items may be withdrawn to the cursor before opening a card.

Crafting, Furnace, Uncrafting, Grindstone, Stonecutter, Anvil and Smithing retain the embedded workflows from the previous build. The legacy vault remains a separate migration store, not a workstation.

## Scope and testing

Yay is the main December target. Protocol 95 requires matching client/server product versions; persistence schemas and existing recipe/processing backends are unchanged. The six compatibility mirrors and Magic Test remain earlier references. No foreign mods are edited. Automated native fixture acceptance, release-content comparison and installation are recorded separately under build/storage-polish-231. Live GUI, JEI, resource-pack appearance and multiplayer remain pending.

Suggested live check: open storage, withdraw input, expand a workstation, complete one operation and deposit/take its result; verify the grid remains accessible. Test enchanting near bookshelves, a scaled/copied map, a patterned banner and one saved processing job across closing/reopening the book.

## December main-target delivery

5.6.231-dev is installed in Yay only, with a verified backup and unchanged foreign mod inventory. Its exact Forge 47.4.10 / Iron 3.15.6 fixture passed 74 checks. Earlier mirror results are historical evidence, not certification of this release across all six packs. The user deferred that sweep and wider book polish to a later update. Live GUI/JEI and multiplayer acceptance remain pending.
