# Storage pack deep comparison - 5.6.175

This pass inventories every jar in the read-only `storage` profile and traces selected version-specific implementations against Arcane Storage. It is a targeted subsystem audit, not certification of every addon method or live pack behavior.

## Evidence

- 26 jars inventoried, with exact SHA-256 identities, 9,355 top-level class names and 2,071 recipe paths. Class counting excludes nested `$` classes and `META-INF` classes; counts from earlier inventories using different filters are not directly comparable.
- 51 selected classes disassembled successfully with Java 17 `javap -p -c -constants`. Targets include AE2 15.4.12, RS 1.12.4, AE2 Things, AE2MEGAThings, Mega Cells, ExtraDisks, QuantumStorageDisks, Bigger AE2, Cable Tiers, wireless crafting, Requestify, crafter proxies, the ME/RS bridge and recipe-selection integrations.
- Reproducible inventory/audit script: `tools/scan_storage_pack_175.py`. Manifest, per-jar inventories/localization/recipes and bytecode text: `build/storage-deep-reference-175/`. Reference jars are inspection inputs only and are not included in our mod or tester ZIP.
- The selected RS grid-view path was checked against the actual jar inventory rather than assuming an older package name. The final manifest has no missing selected candidates and every selected javap process exited 0.

## Findings and implementation comparison

| Reference mechanism | Version-specific evidence | Arcane Storage status |
| --- | --- | --- |
| Simulate before committing transfers | AE2 `Actionable.SIMULATE/MODULATE`, BasicCellInventory insert/extract and MEStorageMenu simulation paths; RS `Action.SIMULATE/PERFORM`, CraftingGridBehavior and Requestify insertion simulation | Added a server-side deposit preview using the same acceptance planning as real deposit. Preview leaves account creation, item counts, IDs, revision and source stack untouched. It is a trusted backend primitive, not a client permission or automatic crafting system. |
| Partial insertion/extraction | AE2 insertion/extraction returns actual quantities; RS grid/network operations distinguish requested amounts from remainder stacks | Fixed Shift-withdraw to move the amount that fits existing exact stacks and empty inventory slots. The remaining quantity stays in the archive. Full inventories still debit nothing. |
| Exact item keys and native stack delivery | AEItemKey, RS disk/cache/external storage implementations, native menu intent handlers | Existing exact serialized item identity remains separate from aggregate long counts. Added exact extraction commit for a preplanned inventory delivery; a short or oversized extraction is rejected before changing stock. Ordinary cursor withdrawal retains its normal partial-stack behavior. |
| Capacity, type and byte accounting | AE2 BasicCellInventory uses stored quantities, bytes and type overhead; AE2 Things/AE2MEGAThings expose different disk abstractions; Mega Cells BulkCellInventory has specialized large-quantity handling | Existing book item capacity, exact-variant count and metadata budgets stay separate and explicit. 19 repeatable permanent additions are supported. We do not label item capacity as AE2 bytes or claim arbitrary-precision/infinite storage. |
| Multiple storage providers behind one browsing view | AE2 StorageService and DriveBlockEntity; RS ItemStorageCache and DiskDriveNetworkNode | Book and lectern access the same acting player's world-owned archive. Permanent upgrades extend that account. No physical removable disks, drive slot/electrical system or shared network is claimed. The native 54-slot Vault remains separate. |
| Search/filter/sort are projections | AE2 Repo/MEStorageScreen and RS GridViewImpl/GridScreen | Already supported with stable server entry IDs, bounded 54-entry pages and independent sort/search state. Scrolling never increases capacity. |
| Recipe transfer into the actual crafting grid | AE2 FillCraftingGridFromRecipePacket handles recipe identity, requested grid contents and displaced items | Still missing. Existing native 3x3 inputs/result remain manual. Next work must plan exact ingredient variants and recover displaced items before any recipe-overlay integration is enabled. |
| Explicit recipe alternatives | Polymorph RecipeSelection plus Refined Polymorph recipe-data/select-message classes | No compatibility claim. Ambiguous recipes still need an explicit supported selection adapter. A search result or remembered cast is not a verified recipe choice. |
| Crafting planning and execution are separate | AE2 CraftingCalculation; RS CraftingManager/CraftingTask; Requestify and CrafterProxyNetworkNode; ME/RS crafting submission | Not implemented as book automation. A proper bounded job planner must show missing ingredients, native recipe/remainder rules, cancellation and recovery before automatic storage-fed crafting or machine jobs are added. |
| External storage/machine interfaces | RS external storage and Cable Tiers disk manipulators; ME/RS bridge storage; AE2 provider service | Not implemented. No arbitrary inventory/chunk/other-player access is granted by a book tab. Future links need loaded-location, dimension, owner/claim and simulate/commit checks. |
| Permissions and wireless access | RS SecurityManager/permission checks, wireless crafting network item; AE2 authenticated inventory packet/menu paths | Current Index, service, book ownership/payment and lectern-range checks remain enforced on the server. Current storage is personal, not a multiplayer shared network. Sharing research notes never shares storage contents. |
| Specialized storage resources and compression | ExtraDisks fluid classes, Mega Cells radioactive/bulk/compression services, AE2MEGAThings cell backend and Quantum/Bigger cells | Not implemented: fluid/chemical/energy stores, automatic compression/decompression and infinite cells. They require resource-specific quantities, validation, persistence and UI; they are not covered by increasing the item counter. |
| Clear transfer rejection reasons | Separate reference capacity/filter/access/quantity checks | Deposit failures now distinguish item capacity, exact variety, metadata budget, unsupported item data, stale revision and read-only storage. Partial deposits preserve and explain remaining inventory/cursor items. |

## Concrete flaws repaired

1. **All-or-nothing Shift withdrawal.** Before, an archive stack of 32 diamonds would not move if only four fit in inventory. Now four move and 28 remain, preserving the entry's exact metadata and the empty cursor.
2. **Ambiguous deposit failures.** Before, quantity-full, variant-full and unsupported metadata all appeared as the same generic no-space message. Server-side preview now reports the actual blocking class without reserving space or spending source items.
3. **Exact delivery assumption.** Inventory delivery now requires the storage extraction to commit precisely the planned amount. A short extraction cannot be applied as if the whole plan succeeded.

Regression coverage includes simulation/commit agreement, source preservation, quantity/type/metadata distinctions, stale/read-only previews, partial native-64 and native-16 transfers, metadata variants and short exact extraction. Existing capacity purchases, migrations, access gates, cursor recovery and crafting remain covered by the full suite.

## Recommended next build order

1. Explicit recipe transfer / ingredient sourcing: server-validated single craft, exact variant choice, full remainder/displaced-item recovery, recipe ambiguity support and no automatic execution on merely viewing a recipe.
2. Bounded deposit/withdraw history and recovery diagnostics, separate from financial trade history.
3. Storage-fed single-craft execution before any background multi-craft jobs; retain native recipe outputs/events and per-action conservation checks.
4. Further native workstations and explicit recipe-selection integration, with real slots and recovery rather than decorative previews.
5. Only then consider linked external inventories, shared permissions, automation and resource types. Do not promise those features on the basis of the current item-capacity upgrades.

Protocol 87, Archive schema 3, fixed expansion prices, 1T item maximum, 2,048-variant/2 MiB bounds and the existing visual catalog remain unchanged. Live rendered, shader/recipe-overlay, multiplayer and full-pack stress acceptance still need tester verification.
