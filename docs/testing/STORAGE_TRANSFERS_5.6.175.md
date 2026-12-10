# Storage transfer acceptance - 5.6.175

Restart Minecraft with one active Arcane Horizons jar. Clients/server use protocol 87; Archive schema 3, prices, upgrade sizes and visual layout are unchanged.

## What changed

Shift-clicking a storage entry now moves what fits, rather than requiring room for the entire requested stack. Example: 32 diamonds in storage and an inventory stack of 60 diamonds with everything else full will move four diamonds; 28 remain in storage. A full inventory moves nothing. Exact item metadata and native stack limits remain enforced; different names/provider data do not merge.

Partial deposits leave the remaining items in their original inventory slot or on the cursor. Rejected deposits now identify item-capacity, exact-variant, metadata-budget, unsupported-data, stale or read-only conditions. Hover the terminal header to read the server notice. Increasing item capacity does not remove independent metadata/variant limits.

A server-side deposit simulation now shares the same acceptance planning as actual deposits. It makes no reservation and changes no archive counts/revisions/source items. Preplanned inventory withdrawal uses an exact commit: if the required amount cannot be legally extracted, stock is not debited. These are internal storage primitives, not completed recipe transfer, automated crafting or external inventory links.

## Tester checklist

1. Fill inventory except for a partially filled stack matching an archive entry. Shift-withdraw and verify only the available room is filled. Repeat with native-16 items such as snowballs.
2. Place similarly named or differently tagged copies in inventory; only exact matching variants may merge. Empty slots may receive separate variants normally.
3. Try a completely full inventory, repeat/stale requests and loss of book access. Rejected transfers must preserve archive quantities and cursor contents.
4. Deposit when only a few item spaces remain, then verify the exact remainder stayed in inventory/on the cursor. Try full variant/metadata conditions and inspect the header notice.
5. Check the existing live crafting card and upgrade catalog. All 19 additions remain repeatable and existing stored quantities/metadata must survive save/reload.

All 1,724 required tests passed in the isolated release fixture, including eight new simulation/partial-transfer regressions. Packaged production checks passed four selectors/four direct calls. Live shader/recipe-overlay, GUI/input and multiplayer acceptance are still pending.

DEEP_STORAGE_COMPARISON.md documents the reference scan and gaps. Recipe transfer, storage-fed crafting, recipe-choice integration, job queues, external inventories, shared storage permissions, fluids and automation remain unfinished. The native 54-slot Vault remains separate.
