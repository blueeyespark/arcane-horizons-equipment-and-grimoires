# Arcane Horizons 5.6.235-beta â€” storage tester guide

Minecraft Forge 1.20.1. Main acceptance target: Yay, Forge 47.4.10, Iron's Spellbooks 1.20.1-3.15.6, IronsLib 1.20.1-1.0.2. Yay uses REI 12.1.785 and REI Plugin Compatibilities 12.0.93. Keep the pack's existing dependencies. Install this jar in place of the previous Arcane Horizons jar, not alongside it. Back up your test world first. Client and server must both use this beta (protocol 98).

## Storage changes

- Crafting, Uncrafting and Terminal Tools have an explicit RECIPE: CRAFT / RECIPE: UNCRAFT button. Changing the target does not move or spend items.
- With UNCRAFT selected, open a crafting recipe in REI and use transfer. The book opens Uncrafting and loads real output items from inventory and storage into a recovery preview. Choose RECOVER to exchange one recipe output batch for its displayed materials.
- Maximum transfer loads complete output batches within the input stack limit. Leftover partial batches stay in inventory/storage. Recovery remains a deliberate separate action.
- Craft mode retains recipe transfer to crafting, smithing, stonecutting, furnace, blast furnace, smoker and campfire. Native costs, fuel, enchantment data and progression locks remain enforced.
- Recovery material and enchantment previews now show normal item tooltips. Empty core-workstation slots explain what belongs there. Preview cells remain non-pickup cells.
- Expanded cards reserve room for their new controls, preserve the storage grid, and use a modal when the window cannot fit the card. Opening a recipe selects the relevant tab page. Smithing's input heading fits its card.

## Reverse-recipe limits

REI also displays recipes that cannot be reversed reliably. This beta supports exact-material ordinary shaped/shapeless crafting recipes. It refuses ambiguous tag alternatives, container leftovers, special/custom reverse rules and named/tagged output items instead of manufacturing guessed materials or stripping item data. Seeing a recipe in REI does not make it safely reversible.

For an initial positive test, use the polished-andesite crafting recipe with four polished andesite: Uncraft transfer previews four andesite, then RECOVER exchanges those four polished blocks. Try nine polished andesite with maximum transfer: eight load and one remains in storage. Each RECOVER processes four.

## Beta checks and feedback

1. Search/filter storage and scroll through more than 54 item variants. Move, close and reopen workstation tabs; test GUI scales and the REI overlay.
2. Test normal recipe transfer for a chest, smithing upgrade, selected stonecutting output and cooking recipes. Verify costs, fuel and item data.
3. Test Uncraft transfer with inventory-only, storage-only and split stacks. Check maximum transfer, missing items, occupied input, locked tab, filled cursor, closing the preview and reopening.
4. Check recovery previews' item tooltips and empty-slot help. Confirm preview items cannot be taken directly.
5. Report recipe ID, input/output counts, recipe-target mode, any notice text, GUI scale, client/server versions and repeatable steps. Include logs for crashes.

The final package is gated by the exact-source 91-check native Yay fixture, browser API reference checks and an own-product package comparison. These checks cover item conservation, unlocks, stale requests, native workstation costs, layout bounds and queued transfer intent. They do not replace live REI discovery, rendered-client, full-pack or multiplayer beta testing. No foreign mod jars, configs or saves are modified. The six experimental compatibility packs remain deferred.

## December main-target delivery

5.6.235-beta is installed in Yay only, with a verified backup and unchanged foreign mod inventory. Its exact Forge 47.4.10 / Iron 3.15.6 fixture passed 91 checks. Earlier mirror results are historical evidence, not certification of this release across all six packs. The user deferred that sweep and wider book polish to a later update. Live GUI/JEI and multiplayer acceptance remain pending.
