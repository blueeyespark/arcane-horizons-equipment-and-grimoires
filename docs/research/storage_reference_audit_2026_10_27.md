# Storage reference audit and book storage specification

Research date: 2026-10-27. Runtime baseline: Arcane Horizons 5.6.162.

This is a research and implementation specification. This document originally specified the implementation target from baseline 5.6.162. The first aggregate terminal slice is now built in 5.6.163; see [implemented scope and verification](completion_status_5.6.163.md). Capacity upgrades, automatic migration, fluids and autocrafting remain unimplemented. Proposed tier targets below remain design targets.

## Evidence and scope

Inspected the actual jars in the read-only `storage` CurseForge profile:

| Reference | Version | SHA-256 | Non-nested classes inventoried | JSON resources inventoried |
| --- | --- | --- | --- | --- |
| Applied Energistics 2 | 15.4.11, Forge | f2ff9ee5122b037d4e93537425ab9fbe49860fc9c3977db13b20a50ca7d30f9e | 1456 | 1942 |
| Refined Storage | 1.12.4 | d8ae3926c2121336efcd6956c43d91f21ce405b77ac7c7201c559d4c19f380d2 | 647 | 1956 |

Generated complete class/resource inventories and English item/block localization catalogs under `build/`. Inspected bytecode for 33 key implementations spanning terminal layout, scrolling, filtering, storage quantity/capacity, insertion/extraction, storage caches, crafting plans/jobs, external storage and permissions. These inspections completed successfully using extracted class files. Cross-checked RS's exact v1.12.4 public source and AE2's official Minecraft 1.20.1 guide. This is broad subsystem coverage, not a claim to have verified every method, addon or config combination or to have playtested either pack.

Do not infer RS 2 features from current online documentation: the installed reference is RS 1.12.4. Neither reference mod is a new runtime dependency. Assets, implementation code, cables and disk items are not being imported into Arcane Horizons.

## Capability map

| Subsystem | AE2 reference | RS 1.12.4 reference | Fit for the Grimoire |
| --- | --- | --- | --- |
| Large item storage | Item cells, drives/chests; byte and distinct-type limits | Item disks/storage blocks; item-count capacity | World/player-owned archive, increased by purchased permanent services |
| Large fluid storage | Fluid cells and terminals | Fluid disks/blocks and Fluid Grid | Later separate fluid ledger and fluid workspace; never represent a tank as invented item counts |
| Portable access | Portable cells and wireless terminals | Portable Grid and Wireless Grid | Held book already provides personal access; preserve nearby lectern access |
| Browsing | Shared terminal entries, quantity display, sorting, search and scrolling | Grid view separate from storage, sorting/filtering, variable visible rows | One continuous scrollable archive; search across all owned contents |
| View sizing | Terminal height settings | Small/medium/large/stretch grid sizes | Responsive visible-row count independent of purchased capacity |
| Variants | AEKey-based quantities; separate distinct data | Comparison-aware stack records and entry IDs | Exact item data defines identity, including enchantment, damage and provider capability data |
| Manual crafting | Crafting Terminal, return/clear grid, refill from network | Crafting Grid | Existing native Crafting tab plus a future explicit vault ingredient source |
| Recipes/patterns | Crafting, processing, smithing and stonecutting patterns | Crafting/processing patterns, Pattern Grid and Crafters | Saved book recipes with explicit supported station type and real native execution |
| Autocrafting | Calculation, plan, CPU/provider execution, job status | Calculation, tasks, Crafters and Crafting Monitor | Later book job queue with ingredient reservations, cancellation and retained receipts |
| External processing | Pattern providers dispatch inputs and await actual output | Processing patterns and external machines | Explicit adapters for supported machines; no generic generation of declared results |
| Import/export | Import/export buses, interfaces, formation/annihilation planes | Importers/exporters/interfaces, constructors/destructors | Optional later bound endpoints; private book storage remains useful without world machinery |
| Existing chest access | Storage Bus, priority and partitioning | External Storage, priority/filter/access mode | Optional later chest links with loaded-chunk/access checks and exact ownership rules |
| Stock control | Level emitters, crafting requests, interface stock settings | Detector, regulator/crafting upgrades, interfaces | Book stock goals tied to existing planner/wishlist; bounded opt-in replenishment |
| Upgrade progression | Larger cells, card slots, CPU expansion | Larger disks, speed/stack/range/crafting/regulator upgrades | Shop sections for archive capacity, workspaces and later automation capabilities |
| Tracking | Network/storage and crafting monitors | Storage Tracker metadata, Crafting Monitor | Readable book history of deposits, withdrawals, purchases and jobs |
| Permissions | Action sources, network-specific access rules | Security Manager and insert/extract permissions | Server actor-owned vault; lectern readership grants no other player's items |
| Networking | Controllers, channels, energy, cables, P2P, quantum bridges and subnetworks | Controllers, power, cables, relays and transmitter/receiver links | Architectural reference; physical network construction is not required for the requested portable base |
| Specialized world systems | Spatial cells/IO, spatial anchors, matter condenser | Block construction/destruction automation | Separate optional scope; not prerequisites for book storage |
| Resource progression | Certus/Fluix growth, meteorites, presses/processors, Inscriber and Charger | Quartz-enriched iron, processors, cores and machine components | Use our existing research, materials and shop economy rather than duplicate foreign progression |
| Utility/decor | Colored cable covers/facades, quartz/sky stone blocks, tools | Covers, hollow covers, wrench, portable tools | Keep our book theme and existing item icons; unrelated utility content need not be recreated |

The local reference catalogs include storage tiers, creative variants, crafting components, wireless tools, filters, monitors and utility blocks. Creative/infinite reference items are not survival upgrade targets.

## How the large scrolling grid actually works

Both references separate persistent storage from the collection shown by the terminal. Increasing visible rows is a layout choice, not a storage expansion. A terminal entry can represent thousands of identical items while its icon is rendered using an ordinary item sample. User actions resolve that entry back to authoritative storage.

AE2's inspected `BasicCellInventory` stores AEKey quantities with long counters and separately accounts for bytes and types. RS's inspected `ItemStorageDisk` uses item records, stored-item totals and a configured capacity; `GridViewImpl` builds a filtered/sorted view from entry IDs. RS 1.12.4 uses int counters in this storage implementation, so its representation is not a template for unlimited quantities.

AE2 bytes are not directly comparable to RS item-count tiers. For our book, show understandable item and distinct-variant counts. Internal metadata and packet limits should be explicit implementation bounds, not a hidden AE2-style byte tax.

RS source also documents handling delayed updates from a previous grid session. Our future terminal must bind snapshots and operations to the current container/session and revision. A scrolled row number alone is not a safe identity for extraction.

## Current Arcane Horizons gaps, confirmed in source

| Current code | Finding | Required change |
| --- | --- | --- |
| `storage/BookVaults.java` | Schema 3, `SLOTS=54`, `SimpleContainer`, each stack remains a normal native stack | New versioned archive representation with exact sample data and a separate quantity |
| `storage/BookVaultMenu.java` | Native six-row ChestMenu, directly exposes 54 persistent slots | A dedicated terminal protocol/menu; native chest slots cannot become aggregate item entries by repainting |
| `client/GrimoireVaultScreen.java` | Search highlights visible native slots; occupied count is hard-coded to /54 | Actual global filtering, stable entry selection, scrollbar and capacity/type indicators |
| `network/BookStorageSnapshotPacket.java` | Occupied-count validation is bounded by 54; capacity is not a wire field | New tier/capacity/variant metadata and bounded terminal snapshots |
| `client/BookStorageScreen.java` | Description, occupancy and progress denominator assume 54 | Server-supplied capacity/status with no remaining fixed-capacity text |
| `storage/BookWorkshopMenus.java` | Tab switches replace native menus; inputs are returned | Retain safe native workspace use; build storage-fed operations separately |
| `storage/BookServices.java` | Material unlocks exist for Vault/Crafting/Smithing/Anvil | Keep workspace prerequisites; add a separate capacity service path |
| `grimoire/GrimoireRelicShop.java` | Catalog services presently deliver physical item offers | Permanent archive services need dedicated world-owned checkout handling |
| `grimoire/GrimoireShopTransactions.java` | Price/token checks, staged financial book and receipt handling exist | Reuse those principles, but reconcile the new world upgrade and financial change together |
| `storage/VaultSearch.java` | All-word name/ID matching only | Indexed name/ID/mod/tag search across the aggregate archive |

These are capability limitations, not evidence that current native storage is duplicating items. Existing custody, access revocation, native recovery and metadata preservation are valuable behavior to retain.

## Proposed storage experience

The main page becomes an Archive terminal: search and sorting above a scrolling item grid, a visible scrollbar on its right, exact amounts on icons, and capacity/variant meters below. Player inventory stays visually distinct. The existing movable gold-grip dock remains available for workspaces. No paging through separate chests to find an item.

Search covers every owned entry, not only the currently rendered rows. Start with names, registry IDs and `@mod`; add tag search with a clearly stated syntax. Do not silently use RS's `$tag` and `#tooltip` conventions while labeling them otherwise. Cache search display data; evaluate unstable provider tooltips defensively.

Default sorting: name, then stable exact-variant identity; allow quantity and mod sorting. Preserve the hovered entry while amounts update, or show a brief stable update boundary, to prevent a resort from moving a different item under the pointer during extraction.

Deposit/withdraw whole legal stacks, one item or a chosen bounded quantity. Native inventory limits still apply to delivered stacks. Match exact metadata; never consolidate different named books, damaged armor, enchantments, installed upgrades or capability state. Unsupported or unstable provider data stays in the legacy native vault until explicitly supported.

Show exact quantity on hover when an icon uses abbreviated numbers. Empty results say "No matching items"; locked, full, offline, read-only and awaiting-server states have distinct messages.

## Shop upgrades instead of disks

Add **Insight Shop > Storage & Workshop**. Each offer is a permanent service owned by the purchasing player in that world. Books and lecterns are access points to the same entitlement; copying/trading a book does not transfer or duplicate it. Capacity upgrades preserve all existing contents and never require moving them onto another disk.

Proposed tier targets, subject to metadata/performance and economy testing:

| Tier | Total item units | Distinct exact variants | Availability |
| --- | ---: | ---: | --- |
| Existing native vault | Up to 54 legal stacks | Up to 54 | Implemented today; remains migration source/fallback |
| Archive I | 4,096 | 128 | First purchased archive upgrade |
| Archive II | 16,384 | 256 | Requires Archive I |
| Archive III | 65,536 | 512 | Requires Archive II |
| Archive IV | 262,144 | 1,024 | Requires Archive III |
| Archive V | 1,048,576 | 2,048 | Requires Archive IV |

The native vault is not precisely 3,456 item units when storing unstackable/16-stack items; keep its existing legal-stack semantics. Proposed aggregate tiers count an unstackable item as one item unit and one exact variant. All legal contents of a 54-slot legacy vault fit the first proposed tier, but migration still validates each provider variant.

Capacity and exact-variant limits both matter: a million stone items are one variant; hundreds of differently enchanted/damaged swords are many variants. Show both limits before purchase and deposit. Never sell a capacity increase that the server cannot safely retain under its metadata budget.

Offer cards show current -> resulting capacity, exact Insight charge, prerequisites and an Upgrade action. Default progression is sequential. Prices remain configurable and must be balanced against legitimate earnings, existing service prices and any refund/salvage paths; this research pass does not publish invented final prices. No recurring storage fee and no mandatory energy/cable system are proposed.

Capacity, workspace unlocks, fluid storage and automation are separate offers. Buying a larger archive does not silently unlock enchanting, smithing, processing or recipes. Automatic collection and stocking require deliberate opt-in permissions.

## Implementation contract

1. **Persistent archive:** world + player ownership, versioned exact-variant records, ordinary count-one sample metadata and separately checked long quantities. No oversized native ItemStack Count payload. Enforce tier item/type limits, per-record metadata limits and per-owner serialized-data budgets before accepting deposits.
2. **Migration:** stage copies from schema-3 vaults, verify all quantities/data, then mark the source transferred in one retained migration record. Never expose both stores as spendable copies. Preserve unknown versions and missing-provider entries for recovery; do not erase or coerce them.
3. **Terminal protocol:** server-issued session/entry IDs and revisions; bounded initial/view snapshots and deltas. Client sends operation intent plus entry identity and expected state, never trusted output stacks or owner IDs. Reject delayed packets after menu changes. Scrolling/searching changes the view, not custody.
4. **Transfers:** simulate against current owned quantities and real player inventory; commit once on the server thread; retain exact remainders. Handle a full inventory, cursor, changed search, double-click, drag, disconnect, death and lectern removal. No generated preview item becomes real custody.
5. **Shop checkout:** bind quote to actor, world, book, expected tier/revision, price/rules and expiry. Stage the financial change, tier change and receipt before committing. Replayed/already-owned upgrades do not charge again. No physical capacity token can be sold, duplicated or refunded for Insight.
6. **Save consistency:** current financial Insight state and world vault data live in different save domains. An upgrade must include durable reconciliation/receipt logic for interrupted saves; an in-memory token check alone is not proof of crash-atomic payment. Review this explicitly before selling upgrades.
7. **Workspaces:** keep native recipe, XP, lapis, template, reagent, fuel, remainder and provider-hook behavior. Future source toggles select inventory/vault/combined. Material allocation must share one reservation model with the planner and job system so two operations cannot spend the same item.
8. **Jobs:** separate preview from execution. Confirm real recipe IDs and prerequisites; report missing materials, real duration and fuel. Reserve inputs, bound work per tick, retain job state and recover exact remainders after cancel/reload. Never award modded processing output from a declared pattern alone.
9. **References and access:** preserve current held-book and lectern behavior. No foreign disk import/export, external chest scanning, shared access or remote machine authority is implied. Such integrations need explicit adapters and permissions.
10. **Presentation:** one parchment/purple/gold design, reserved header/footer/tab rectangles, responsive rows, readable count badges and tooltip layering. Remember view preferences by owner/session, not as transferable storage permissions.

## Build order and completion gates

| Slice | Deliverable | Required acceptance |
| --- | --- | --- |
| A | Exact-variant archive backend + migration | Save/reload, full quantity conservation, metadata/capability variants, unavailable-provider preservation, bounded data |
| B | Scrollable terminal + global search/sorting | More than 54 distinct entries, bottom-row access, search finding offscreen entries, stale-session rejection, bounded sync and safe native stack withdrawal |
| C | Shop capacity services | Quote/replay/concurrent purchase, insufficient funds, max tier, tier prerequisite, receipt/journal and interrupted-save reconciliation |
| D | Storage-fed native Crafting/Smithing/Anvil | Native ingredients/costs/hooks, exact remainders, output-space and shared reservation behavior; existing dock/input recovery retained |
| E | Enchanting and furnace-family workspaces | Real enchant options/XP/lapis and unlocks; real recipes/fuel/time/XP, persistent progress/cancellation |
| F | Saved recipes, processing and job monitor | Valid supported recipes, job queue/reservation/reload/cancel, no duplication or imaginary provider outputs |
| G | Optional fluids, chest/machine links and stock goals | Separate custody, permissions, chunk unload/reload, exact simulation/remainders, bounded update work |

Test both `yay  test pack` and `magic play test`, plus focused `magic test`. The new `storage` profile is a read-only reference pack, not an extra install target. Retain the packaged production Mixin gate before any release installation. Live pointer, recipe-overlay, shader and two-player acceptance remain separate from automated server regression.

## Primary sources and local evidence

- [AE2 Minecraft 1.20.1 guide and subsystem index](https://guide.appliedenergistics.org/1.20.1/)
- [AE2 terminals](https://guide.appliedenergistics.org/1.20.1/items-blocks-machines/terminals/)
- [AE2 bytes and types](https://guide.appliedenergistics.org/1.20.1/ae2-mechanics/bytes-and-types/)
- [AE2 autocrafting](https://guide.appliedenergistics.org/1.20.1/ae2-mechanics/autocrafting/)
- [AE2 storage/import/export](https://guide.appliedenergistics.org/1.20.1/ae2-mechanics/import-export-storage/)
- [AE2 channels](https://guide.appliedenergistics.org/1.20.1/ae2-mechanics/channels/)
- [RS v1.12.4 repository](https://github.com/refinedmods/refinedstorage/tree/v1.12.4)
- [RS v1.12.4 GridScreen](https://github.com/refinedmods/refinedstorage/blob/v1.12.4/src/main/java/com/refinedmods/refinedstorage/screen/grid/GridScreen.java)
- [RS v1.12.4 GridViewImpl](https://github.com/refinedmods/refinedstorage/blob/v1.12.4/src/main/java/com/refinedmods/refinedstorage/screen/grid/view/GridViewImpl.java)
- [RS v1.12.4 ItemStorageDisk](https://github.com/refinedmods/refinedstorage/blob/v1.12.4/src/main/java/com/refinedmods/refinedstorage/apiimpl/storage/disk/ItemStorageDisk.java)
- [RS v1.12.4 ItemGridHandler](https://github.com/refinedmods/refinedstorage/blob/v1.12.4/src/main/java/com/refinedmods/refinedstorage/apiimpl/network/grid/handler/ItemGridHandler.java)
- [RS v1.12.4 ItemStorageCache](https://github.com/refinedmods/refinedstorage/blob/v1.12.4/src/main/java/com/refinedmods/refinedstorage/apiimpl/storage/cache/ItemStorageCache.java)
- [RS v1.12.4 CraftingManager](https://github.com/refinedmods/refinedstorage/blob/v1.12.4/src/main/java/com/refinedmods/refinedstorage/apiimpl/autocrafting/CraftingManager.java)

Local generated evidence: `build/*-reference-inventory.txt`, `build/ae2-reference-item-catalog.json`, `build/refinedstorage-reference-item-catalog.json`, and `build/reference-scan/*.txt`. These are inspection outputs, not redistributed reference code/assets or a substitute for full runtime tests.
