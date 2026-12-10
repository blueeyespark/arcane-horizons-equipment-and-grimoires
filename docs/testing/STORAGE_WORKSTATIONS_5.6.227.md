# Arcane Storage workstations ? 5.6.227

**Client and server both require protocol 92.** The two jar variants remain native adapters of one mod. Existing archive schema 3 is unchanged; personal Furnace jobs use a separate world save, format 1.

## Furnace

Open its movable tab (Ctrl+6). Crafting access is required; unlock Furnace with its item recipe OR 250 Insight. Put a smeltable item in the top input and native fuel in the lower input. The result uses the current native smelting recipe, cooking time, fuel hook and output identity. Progress and fuel are shown in the card.

RESTOCK fills the seeded input's exact variant and current fuel from aggregate storage; when fuel is empty it looks for coal. STORE moves the complete output stack into storage and claims accumulated smelting XP/recipe unlocks. Pickup/Shift-pickup can move output into your inventory instead. Full storage retains the finished stack. Inputs, fuel, output and progress persist and continue after closing the terminal while the server/world runs; there is no offline-time fast-forward. No world block is placed or replaced.

## Uncrafting

Open its movable tab (Ctrl+7). Crafting access is required; unlock with its item recipe OR 400 Insight. Put a plain supported crafted item in the input. The opposite grid is a read-only preview; its count below the input is the number of source items needed for one complete original recipe. Cycle compatible recipes, then RECOVER to deposit their exact ingredients into aggregate storage.

Only ordinary shaped/shapeless recipes with exact ingredient identities, a matching native forward result and no container leftovers are supported here. Tagged/damaged items, ambiguous ingredient alternatives and provider-specific/custom reverse rules are retained unchanged, requiring explicit integration. Arda's table in Yay was inspected as a reference; no foreign code/assets or altered third-party jars are shipped.

Recovery checks the addressed menu session, sequence, archive revision and complete displayed input/preview. Stale confirmations and replayed requests do not consume a different input or duplicate ingredients. Insufficient storage room keeps the source and every output unchanged. Closing the tab returns only its real input, never preview ingredients.

## Live checks still pending

- At each GUI scale, move/collapse/reopen all nine cards; make sure crafting, furnace and uncrafting slots match their painted positions and no card controls react behind modals.
- Process raw iron using coal. Close storage, wait, reopen, then restart the world and verify precise input/output/fuel/progress persistence. Test a lava bucket and its empty bucket.
- Fill or change the output slot; fresh fuel and input must remain until the result fits. Return finished output to full storage, then make room and retry; verify output and XP are claimed once.
- Recover an iron block, test source counts on multi-result recipes, full storage, named/damaged items, stale input changes and closing without confirming.
- Repeat from the held book and lectern, with both item and Insight unlock payments and two players with separate stores.

Enchanting, Brewing and other requested stations remain unbuilt. See `STORAGE_WORKSTATION_BUILD_MATRIX.md`; icons alone are not counted as implementations. Live visual, saved-world and multiplayer acceptance remains pending.

## Grindstone recovery

Open its movable tab (Ctrl+8). Requires Crafting and its own item recipe OR 500 Insight unlock. Put enchanted equipment in either input, or two matching damaged items for repair. Enchanted books remain untouched: reprocessing recovered books would create an unlimited-book/XP loop. The first ghost result is the cleaned item; remaining ghosts preview one book per removed enchantment, **including curses**. The left button pages books when there are more than eight. RECOVER returns the cleaned item to the empty cursor and deposits every book into Arcane Storage atomically. Make room before retrying if storage is full. Curses contribute no XP. The card shows the minimum XP for ordinary enchantments; the actual reward is selected within the native range. Ordinary world Grindstones keep their existing behavior.

Native output previews and normal non-curse XP rules are used; this storage-only recovery does not execute third-party custom Grindstone take-event handlers. Unsupported enchantment metadata is retained untouched rather than discarded. Test a curse-only item, mixed curse/ordinary enchantments, two-item repair, full storage and repeated requests.

## Stonecutter

Open its movable tab (Ctrl+9). Requires Crafting and its own item recipe OR 200 Insight unlock. Put a supported stonecutting input in the real slot; the other slot is a ghost result. Cycle recipes with the left button, then STORE consumes one input and deposits the complete native result. Full storage and stale previews retain the input. Closing returns the real input, never ghost results.

## Additional hardening acceptance

Recover a curse from equipment, withdraw that recovered book, and put it into either Grindstone input. There must be no recovery preview, no extra plain book, no XP and no storage change. Close the tab and confirm the original book returns intact. Repeat with an ordinary enchanted book. Apply a recovered curse through the native Anvil where permitted; ordinary world Grindstones retain their native behavior.

The Legacy vault tab still holds historical 54-slot data separately; this build does not migrate or merge that store into the aggregate terminal. Record visual layout acceptance independently from item/recipe behavior.

## Current processing bounds

The Furnace currently bounds fuel duration to 120,000 ticks and recipe cooking time to 1?12,000 ticks, with at most 1,000,000 pending XP and 256 pending recipe identities. Standard vanilla fuels and smelting recipes remain inside these limits. Custom providers outside these bounds do not have exact native duration fidelity in this build; report the item and recipe ID rather than treating them as certified integrations.
