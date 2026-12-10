# Disks, drives and book-storage polish - 5.6.174

Read-only inspection of the installed `storage` profile on 2026-10-28. This is a targeted disk/drive audit, extending the previous pack inventory; it is not a claim that every addon method was reviewed or playtested.

Disassembled nine classes from four installed jars with Java 17 `javap -p -c -constants`. Exact SHA-256 identities, classes, successful exit codes and output are in `build/storage-drive-reference-174/manifest.json` and adjacent text files. An initial sandboxed javap invocation returned a file-access error while completing the read; the final inspection succeeded with exit 0 for all nine classes. The reference profile was not modified. Workspace copies of reference jars are inspection inputs only and are excluded from our mod/tester package.

| Local reference | Inspected behavior | Application to our storage |
| --- | --- | --- |
| Refined Storage 1.12.4: DiskDriveNetworkNode | Eight disk positions, separate item/fluid storage wrappers, disk-change listeners, priority, compare/filter modes and insert/extract access settings | The browsing view must not become storage custody. Repeated capacity purchases add to the same owned archive; opening a side card cannot grant storage or payment authority. Disk slots and machine network configuration are not required in our portable book. |
| RS ItemStorageDisk, StorageDiskItem, DiskDriveContainerMenu | Disk identity/manager access and capacity/used storage are separate from a drive's GUI slots | Existing player/world archive records stay authoritative. Upgrades preserve item IDs, samples and amounts; terminal rows remain bounded. Show capacity separately from occupied entries. |
| AE2 15.4.12: DriveBlockEntity, DriveMenu | Drive reports ten cells; obtains storage through registered cell inventory handlers; changes invalidate/cache and persist through the storage provider | Keep the same storage account across held/lectern access and upgrades. No removable expansion object is introduced that could strand or erase existing book contents. |
| AE2 BasicCellInventory | Long stored quantities, byte accounting, bytes per type, distinct-key limits, partition/configuration and insertion/extraction paths | Item count, exact variants and serialized metadata are independent limits. Show these honestly instead of calling item count AE2 cell bytes. Keep long arithmetic and legal native withdrawal stacks. |
| AE2 Things 1.2.1 DISKDrive | Separate disk item stores capacity/idle-drain/configuration information and exposes its own cell interface | Addon storage abstractions differ. Our 19 additions are book services, not native cells or copied AE2 items. |
| ExtraDisks 3.0.3 ExtraStorageDiskItem | Delegates disk creation/identity and persistence to the RS disk manager | Retain server-managed ownership and persistence; no fake client-only capacity or copied item NBT. |

The installed pack also contains Mega Cells, AE2MEGAThings and QuantumStorageDisks. Their capacity catalogs were inventoried in the previous reference scan; this pass does not claim additional bytecode review of those addons. Official guide page requests were unavailable through the web tool during this pass, so version-specific findings above rely on the installed jars, not current online documentation.

## Built in this release

- Upgrade catalog exposes all 19 repeatable sizes at once. Selected size uses the same purple/gold control as other Grimoire pages.
- Separate purchase preview shows current capacity, after-purchase total, server price and available Insight. Pending, locked, insufficient-funds and read-only states remain explicit.
- A focused `?` tooltip explains item quantity, exact variant count and metadata budget. Merely hovering the preview no longer covers the entire panel with a tooltip.
- Main terminal frame, paper surfaces, alternating item rows, slot hover, scrollbar thumb and native inventory surfaces now share the book palette.
- Bottom meters distinguish item quantity from exact item variety. Hover reveals exact counts and the separate metadata budget. Scrollbar tooltip shows the currently visible result range.
- Mini-card buttons use shared book controls with borders, centered labels and hover treatment; gold drag grips have visible handles. Click regions now match their painted buttons and respect disabled/pending states.

Permanent additive purchases from 5.6.173 remain unchanged: fixed per-size prices, repeatable additions, existing paid capacity retained, 1T account maximum, independently bounded variants/metadata. Protocol 87 and Archive schema 3 remain unchanged. Native storage/crafting custody and the separate legacy Vault remain intact.

## Acceptance still needed

Geometry GameTests cover all selectors, quote/status/footer separation and click-target uniqueness at small and large GUI sizes. They do not render the real Minecraft client. Check the actual terminal, all catalog buttons, selection states, insufficient funds, repeat purchase, moved/expanded cards, cursor/input conservation, recipe overlays and shaders in both stress-test profiles. Further workspaces, automatic ingredient sourcing, fluids and automation are still unfinished.
