# Storage recipe transfer â€” 5.6.234-dev

Yay is the main target. This release repairs storage recipe transfer for its installed REI 12.1.785 / Plugin Compatibilities 12.0.93 setup. SEC remains our own product identity. Other compatibility packs and foreign jars are unchanged.

From Arcane Storage, search REI, view a recipe, and press its transfer button. Supported registered recipe types open their matching unlocked side tab and place real ingredients from inventory and storage:

- Crafting
- Smithing, including template/base/addition and equipment enchantments
- Stonecutting, preserving the selected output recipe
- Furnace, blast furnace, smoker and campfire cooking

Take or process the result normally. Cooking still needs fuel where the normal workstation requires it. Transfers respect progression locks and refuse to overwrite existing inputs or a held cursor stack. Maximum transfer fills complete sets within native stack limits. No result items are granted by the browser adapter.

Anvil, enchanting, loom, cartography, brewing and other interactive operations retain their existing storage tabs and normal controls. They are not falsely presented as registered crafting recipes. Custom recipe types need an explicit adapter; they fail without moving stock.

## Implementation and checks

The direct optional REI adapter resolves native recipe IDs instead of casting REI displays to JEI recipe objects. The JEI transfer adapter handles the same seven routes when standalone JEI is active; REI uses its direct handler. Transfer intents wait through the browser's screen return and storage synchronization, execute once, and expire after a bounded wait.

The exact Yay Forge 47.4.10 / Iron 3.15.6 dedicated fixture passed 85/85 checks, including smithing enchantment retention and native consumption, all four cooking routes, stonecutting selection and locked-transfer rejection, and queue synchronization/expiry. Exact browser API descriptor checks and package scope evidence are stored under `build/storage-polish-234`.

Protocol is 97: client and server require matching Arcane Horizons versions. Archive schema 3 and processing schema 1 are unchanged. Optional browser classes and APIs are not bundled into the product.

## Client acceptance still needed

Restart Yay. Check the REI transfer button for a chest, a netherite upgrade, a chosen stonecutting output and each cooking type. Check missing ingredients, locked tabs, occupied inputs, maximum transfer and returning from REI repeatedly. Live REI discovery, rendered GUI behavior, full-pack gameplay and multiplayer remain pending; the dedicated tests do not certify these.

## December main-target delivery

5.6.234-dev is installed in Yay only, with a verified backup and unchanged foreign mod inventory. Its exact Forge 47.4.10 / Iron 3.15.6 fixture passed 85 checks. Earlier mirror results are historical evidence, not certification of this release across all six packs. The user deferred that sweep and wider book polish to a later update. Live GUI/JEI and multiplayer acceptance remain pending.
