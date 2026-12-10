# Cross-system usability fixes 5.6.189

The compact layout migration remains complete (48 screens). This pass repairs live-state and contextual-navigation gaps; actual rendered, shader/recipe-overlay and multiplayer acceptance remain pending.

## Changes

- Buyback observes native inventory snapshots every ten client ticks. Moving an item, changing its count, durability or NBT, or receiving/removing a stack refreshes the visible list and clears the old sale selection.
- The sale action explicitly says SELL 1; the report explains that one item is consumed from the validated stack.
- The local sale button compares the captured stack with the current exact inventory slot before enabling checkout. This is display preflight only: original server fingerprint, price, eligibility and credit/consume checks are unchanged.
- FIND IN SHOP from a saved equipment plan returns to that same plan instead of dropping the player into Contents. The plan refreshes its actual owned counts on return. Locked shop features use the same contextual return route.
- Sorting cycles only the current catalogue's order. Type filters appear only for relics, provider filters for relics/commissions, and sort filters for supported catalogues. Buyback, slot undo and market modes explain their native row order instead.
- Existing quote generation/revision checks, Shift sale/commission confirmation, native-input versus Insight payment, fresh-quote return flow and catalogue loading retry remain in place.

## Regression coverage

Six additional server-side regression cases exercise the inventory observation used by the client: unchanged copies, moving slots, changing stack counts, changing durability and names, mutation after baseline capture, and rejecting missing/changed stacks during local sale preflight. Full existing transaction, economy, storage, mastery and research regressions must also pass.

## Live checks

1. Open Buyback with two eligible items. Select one, then move/drop/replace it through a supported inventory action or external automation. The old sale must disable immediately and the list refresh within ten client ticks. Re-select before selling. Unchanged items must not churn the selection.
2. Test count, name, durability, enchantment and custom-NBT changes. Verify exact real inventory and Insight after selling one item. Full inventory, stale quotes and protected/equipped items retain original server behavior.
3. From Build Planning, inspect an item and choose FIND IN SHOP. Browse/buy or cancel, then RETURN. The same plan remains selected and refreshes owned counts. Repeat with Relic Orders locked: canceling its unlock prompt must return to the plan; unlocking then shopping must preserve that route.
4. In each shop mode, open OPTIONS & SERVICES. Check visible filters actually affect that mode. Inscriptions have their own sort; relic and commission sort do not change it. Buyback, slot undo and market do not expose ineffective filters.
5. Recheck all compact page edges, long labels, tooltips, keyboard text entry, final short pages and recipe overlays at supported GUI scales. Original storage layouts remain separate.
