# Storage reference scan and terminal polish - 5.6.169

Scanned the read-only `storage` CurseForge profile on 2026-10-28. This updates the previous AE2 15.4.11 audit: installed AE2 is now **15.4.12**, alongside **Refined Storage 1.12.4**. No reference mod was installed into our test profiles as a dependency, and no reference code/assets were copied into the mod.

## What was actually inspected

Inventoried all **26 jars**, **15,329 top-level classes**, **2,071 recipes**, English localization catalogs and SHA-256 identities. Inspected disassembled bytecode for **16 core classes** covering the AE2 terminal, repository, scrollbar, menu, inventory intent packet, cell storage, storage service and crafting calculation; and RS grid, filtered view, item disks, cache, storage tracker, external storage, security and crafting manager. Full inventories and exact signatures are under `build/storage-reference-169/`. This is a subsystem audit and pack-wide inventory, not a claim to have verified every method or playtested every addon.

| Reference evidence | Useful pattern | Arcane Horizons application |
| --- | --- | --- |
| AE2 MEStorageScreen / Repo / Scrollbar | Search and sorting operate on a storage view; scrolling does not add storage capacity | Central aggregate grid; corrected thumb grab calculation; existing bounded server views retained |
| RS GridScreen / GridViewImpl | Entries and sorters are distinct from storage custody | Keep stable server-owned entry IDs; panel clicks cannot become item operations |
| AE2 BasicCellInventory | Key quantities, insert/extract and simulation are storage operations | Retain our exact-metadata records, limits and revision checks; never invent native stack slots with large counts |
| RS ItemStorageDisk / ItemStorageCache | Storage capacity and aggregate item totals are separate from visible rows | Preserve current 4,096-item / 128-variant archive; capacity-shop services remain future scope |
| RS ItemStorageTracker | Inventory change attribution is useful when diagnosing missing items | Candidate: bounded deposit/withdraw journal, separate from market history |
| RS ExternalStorageNetworkNode | External storage has its own network/access rules | Future explicit loaded-chunk chest links; no automatic access to arbitrary inventories |
| RS SecurityManager | Permissions are checked against the acting player | Keep player/world ownership and nearby lectern checks; moving a UI card grants nothing |
| AE2 CraftingCalculation / RS CraftingManager | Crafting jobs require planning, ingredients and execution | Storage-fed recipes and job queues are separate future features, not fake output previews |
| Installed disk/cell addons: MEGA/ExtraDisks/Quantum/AE2 Things | Large capacity tiers are independent progression | Candidate permanent shop capacity upgrades, with bounded metadata and no physical disks required |
| Installed wireless addons | Portable access is a useful interface to the same storage | The carried book and lectern continue to access the player's owned archive |
| Installed Polymorph integrations | Ambiguous recipes need an explicit result selection | Candidate explicit recipe choice when storage-fed crafting is implemented |
| Installed Requestify / crafter proxy | Requests and machine execution are distinct jobs | Candidate later bounded job queue; no automation claimed by this build |

The official RS grid documentation and AE2 source guide also describe unified browsing, search/sort/filtering and crafting terminals. Current RS documentation may describe RS 2, so local **1.12.4 bytecode** is the version-specific evidence here.

Sources: https://refinedmods.com/refined-storage/viewing-resources/grid.html ; https://github.com/AppliedEnergistics/Applied-Energistics-2/blob/main/guidebook/items-blocks-machines/terminals.md

## Implemented in this build

- Arcane Storage entry uses a **compact requirements popup over the current page**, not a full workshop chapter. Already-unlocked storage opens the aggregate terminal automatically after server confirmation.
- The popup shows the Index milestone first when needed, otherwise exact server-confirmed materials or Insight. Existing prerequisite rules, Shift confirmation and one selected payment remain enforced by the server.
- The main terminal is centered around the scrolling 9-column grid with native player inventory underneath. Search, sort and refresh remain available.
- Five independent mini tabs: terminal tools, Crafting, Anvil, Smithing and legacy Vault. Click to expand, use X/Escape to collapse, drag a gold grip/header to move. Ctrl+1 through Ctrl+5 toggle the same cards.
- Open cards choose clear space on either side; collapsed cards reflow around them. Dragging cannot cover live inventory or another expanded card. Narrow windows use an explicit modal that consumes clicks and inventory hotkeys.
- Card positions/open state are presentation state scoped to the connection; they never grant access. Existing 54-slot Vault contents remain accessible in their own card.
- Native workspaces still open their **own server menus**, recover real inputs/cursor stacks, and enforce native recipe/XP rules. This is a navigation/presentation step toward the user's sketch: **live crafting/anvil/smithing slots simultaneously embedded beside the storage grid are not implemented here**.
- Scrollbar dragging now honors the actual thumb size and grab offset, including both ends of the track.

## Current boundaries and next priorities

The archive remains 4,096 items / 128 exact variants. The 54-slot Vault is separate; no migration or merge occurs. Enchanting, furnace family, storage-fed crafting, simultaneous live station panels, fluids, external automation and capacity-shop upgrades are not implemented by this release.

Recommended next sequence from the reference scan: (1) a combined native crafting-and-storage menu with actual ingredient custody; (2) shop capacity tiers and a visible upgrade route; (3) explicit storage ingredient sourcing and recipe alternatives; (4) further native stations; (5) bounded job/history tools. Preserve exact item data and ordinary villager/native-provider authority throughout.

## Pack inventory

| Jar | Top-level classes | Recipes |
| --- | ---: | ---: |
| AE2-Things-1.2.1.jar | 13 | 11 |
| AE2_generators-0.2.0-beta-forge-1.20.1.jar | 47 | 5 |
| AE2Growth Forge1.20.1 2.3.0.jar | 30 | 4 |
| ae2insertexportcard-1.20.1-1.3.0.jar | 20 | 2 |
| AE2MEGAThings-1.20.1-1.0.8.jar | 38 | 88 |
| ae2wtlib-15.3.3-forge.jar | 116 | 21 |
| appliedenergistics2-forge-15.4.12.jar | 1875 | 869 |
| architectury-9.2.14-forge.jar | 382 | 0 |
| bigger_ae2-1.20.1-20.2.1.jar | 24 | 32 |
| cabletiers-1.20.1-1.2.2.jar | 82 | 21 |
| cloth-config-11.1.136-forge.jar | 633 | 0 |
| crazyae2addons-3.2.5-all.jar | 476 | 54 |
| curios-forge-5.14.1+1.20.1.jar | 143 | 0 |
| ExtraDisks-1.20.1-3.0.3.jar | 38 | 112 |
| guideme-20.1.15.jar | 5093 | 0 |
| kotlinforforge-4.12.0-all.jar | 4312 | 0 |
| ldlib-forge-1.20.1-1.0.52.a.jar | 922 | 0 |
| me_refined_interface-1.2.2-forge-1.20.1.jar | 18 | 1 |
| megacells-forge-2.4.6-1.20.1.jar | 77 | 170 |
| polymorph-forge-0.49.11+1.20.1.jar | 93 | 0 |
| QuantumStorageDisks-1.20.1.jar | 31 | 8 |
| refinedcrafterproxy-4.1.2.jar | 41 | 4 |
| refinedpolymorph-0.1.1-1.20.1.jar | 13 | 0 |
| refinedstorage-1.12.4.jar | 783 | 666 |
| refinedstorageaddons-0.10.0.jar | 14 | 1 |
| rsrequestify-1.20.1-2.3.3.jar | 15 | 2 |
