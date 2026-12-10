## Tester-readiness repairs: 5.6.164

Archive replies now retain an expiry floor and echo actual server query/sort state. The dock returns from native stations to the selected Archive, and unavailable archive access reports a reason. Network protocol 81 requires matching clients/server; storage schemas and capacity are unchanged. All 1,647 required tests and packaged production checks passed. All three local test-profile installs and prior-build backups were hash-verified. See [numbered status and tester scope](completion_status_5.6.164.md) and [tester guide](../testing/TESTER_GUIDE_5.6.164.md). Live gameplay/visual/multiplayer acceptance remains pending.

## Aggregate archive slice: 5.6.163

The ARCHIVE button in Storage & Workshop now opens a separate 4,096-item / 128-exact-variant personal archive with global search, sorting and scrolling. The legacy 54-slot vault stays intact; contents are not copied or moved automatically. Exact native cursor/inventory transfers use server menu/session/revision checks. See [numbered status and supported scope](completion_status_5.6.163.md).

Protocol 80; independent archive schema 1; legacy vault schema 3. Shop upgrades, migration, storage-fed workspaces and automation remain pending. The existing Vault unlock grants starter archive access; no new capacity payment exists yet. All 1,641 required tests passed; packaged production checks passed; all three test-profile installations and 5.6.162 backups were hash-verified. Live acceptance remains pending.

## Reference research: 2026-10-27

[AE2 / Refined Storage capability audit and archive upgrade specification](storage_reference_audit_2026_10_27.md) now records exact installed versions, 24 bytecode inspections, the current 54-slot limitations, and a build sequence for aggregate scrolling storage, shop-purchased capacity, native workspaces and later processing jobs. [Scan manifest](storage_reference_scan_manifest.json) retains class hashes and inventory counts. Proposed item/type capacities are design targets, not implemented upgrades. Runtime stays at 5.6.162; no new build was installed by this research pass.

## Mini-tab pass: 5.6.162

The combined Storage & Workshop now has a draggable icon dock in the native Vault, Crafting, Smithing and Anvil menus. The book icon returns to Workshop. Switching replaces the current native menu, returning unused inputs and cursor items through native cleanup; these are not simultaneous independent inventory windows. Drag the gold grip to reposition the dock. Its location is remembered in this client session only.

Reference: the local storage profile contains Applied Energistics 2 15.4.11 and Refined Storage 1.12.4. Inspected their TabButton/GridScreen widget structure for item-icon tabs and grid-tool organization. Our dock uses original code and existing Minecraft item icons; neither mod is a dependency. The reference profile was not modified.

All 1629 required tests passed, including real native station transitions, locked/lost-book rejection, geometry and hit mapping. Production packaged Mixin audit passed. Live visual, recipe-overlay, shader and pointer acceptance is pending. Enchanting, furnaces, expanded capacity and automatic vault ingredient workflows remain unimplemented; #26/#27 are still partial.

## Placement and vault usability: 5.6.161

Reviewed recording/screenshots. Changed Master Grimoire lectern rendering to Iron's supported open BookModel texture path, avoiding its held-item/HEAD display branch. Held item model/texture assets remain byte-identical. Added name/ID search highlights, live matching counts, Clear/Ctrl+F and a safe vault ? Workshop return route. Tools participate in native menu bounds; grid/slot indices and server custody rules stay unchanged. All 1624 required tests and the production-name gate passed; all three profile installs/backups verified. Live placed-book/shader and pointer acceptance remains pending. Enchanting, furnaces, capacity upgrades and automatic stock workflows remain unimplemented.

## Startup repair: 5.6.160

Fixed the production-name lectern injection that crashed the real test-pack startup while passing development tests. Also corrected the packaged client tooltip selector. A compiled release-jar/actual production-Minecraft audit is now mandatory before profile installation. All 1620 required tests passed in an isolated fixture world; all three profile installs and backups were hash-verified. Lectern/workshop functionality is retained; live full-pack startup acceptance remains pending.

## Visual pass: 5.6.159

Combined Storage & Workshop now shows all four implemented services in one responsive selector/detail layout. Clear loading/read-only/prerequisite/missing/ready states, visible material names and counts, occupancy, and disabled-action explanations replace station pagination. The native Personal Vault has a client-only book theme; native slot/cursor/transfer behavior is unchanged. Shared book header reservations, text budgets, summary fitting, typography and tooltip layering are improved. All 1620 required tests passed; all three test profile installs were hash-verified with disabled previous-build backups. Live visual acceptance remains pending. No new station or automation is claimed in this presentation pass.

## Current direction: unified Arcane Storage & Workshop, 5.6.158

User merged #26 and #27. Storage is the host system; crafting, smithing, anvil, future enchanting and furnaces are earned workspaces inside it.

- Added real lectern placement, exact retrieval and native save/render support for Master Grimoires.
- A nearby reader may use their own storage/workspaces without carrying the book. Placed book identity, loaded chunk, dimension and proximity are rechecked. Removing the book or walking away revokes access; no battle-casting entitlement is granted.
- Added native Anvil workspace after Crafting: 1 anvil + 8 iron + 8 amethyst. Native costs/recipes/hooks, input recovery; virtual effects do not damage a world anvil.
- Expanded workspace pages; Crafting/Smithing on page 1, Anvil on page 2, explicit development note for Enchanting/Furnaces.
- Schema 1/2 migrate to 3 without granting Anvil. Protocol 79.

## Latest build: 5.6.157

- Storage now separates Personal Vault and Workspaces, with clear material indicators, slot usage and unlock progression.
- Added explicit current-revision vault sorting. Exact variants and counts are retained without merging.
- Added native smithing, gated after crafting. Costs: 1 plain smithing table + 8 iron + 8 amethyst.
- Schema 1 migration preserves contents and crafting; new smithing stays locked. Schema 2 retains the new flag. Unknown/future records remain read-only.
- Protocol 78; clients and server must match.
- Both #26 and #27 remain in progress. Anvil, enchanting, more storage capacity, search and automation are not yet implemented.

## Latest repair: 5.6.156

- Reproduced missing materials from the saved test inventory: vanilla chest and amethyst stacks carried empty `tag: {}` compounds. Serialized equality against fresh stacks rejected this harmless representation.
- Normalize only empty top-level item-tag compounds in copied comparison data. Keep actual player items and their remaining stacks unchanged; retain nonempty tag/capability protection.
- Use the same predicate for the server material count and staged unlock debit.
- Arcane Storage is directly reachable by scrolling the Index sidebar. All former chapter destinations and Build Planning remain reachable; scrollbar, wheel and fixed footer have separate hit regions.
- #26 and #27 are still partial; this is a repair/navigation release, not completion of the remaining storage or workstations.
- Test/build and three-profile delivery evidence: see completion_status_5.6.156.md after verification.

# Storage / workspace progress

Current candidate: 5.6.158. The original 25 have supported core implementations; live acceptance/polish remains pending.

| Area | Implementation | Verification / remaining scope |
| --- | --- | --- |
| #26 personal item vault | Implemented starter: 54 slots, owner/world authority, exact native variants, native transfers | Dedicated regressions cover conservation, stacking, copies, access loss and serialized reload; live acceptance pending |
| #26 persistence and limits | Implemented starter bounds, no eviction, whole-store read-only preservation | Missing/future/malformed/non-round-tripping data covered; targeted recovery/crash journal not built |
| #26 indexed terminal | Partial: explicit server-side sort by item/name | Search, larger capacity views and custom book-native inventory screen pending |
| #26 Memory Crystals/networks/ACL | Not started | Controller/drives/custody/membership/security still planned |
| #26 fluids/logistics/power | Not started | No external inventory automation, fluid units, wireless energy or chunk loading |
| #26 ritual autocrafting | Not started | No patterns, reservations, scheduler or job recovery yet |
| #26 connected stock workflows | Not started | No silent remote stock spending; explicit planner/shop/crafting integration still planned |
| #27 owner unlock authority | Implemented starter: vault -> crafting, material costs, revisions, no grandfathering | Rule version 1 only; research objectives/datapack rules pending |
| #27 crafting workspace | Implemented native manual 3x3 grid, recipe book, outputs/remainders/close handling | Dedicated recipe and recovery regressions; live acceptance pending |
| Combined workshop stations | Crafting, Smithing and Anvil implemented | Enchanting and furnaces remain pending; native power/fuel/XP and persistent processing still need implementation |
| #27 book-market/villager progression | Not started | Existing book-market gates/recruitment/capture untouched; normal villagers unaffected |

Do not count either #26 or #27 complete. Native menus are functional, not placeholder grants. See [starter scope](storage_workspaces_5.6.155.md) for exact limits and save-boundary caveats.

Release verification: **1598/1598 required server tests passed**, final suite exit 0 and BUILD SUCCESSFUL (`build/verification-5.6.155-final.log`). Twenty new tests cover locked starts, resource/replay/prerequisite guards, exact persistence and normalization-safe quarantine, future/missing/duplicate data, capacity/no eviction, native stack conservation and variant identity, self/oversized-item rejection, copied-book/owner checks, access loss/close retention, stale revisions, native crafting/result/remainders/close/revocation, no silent remote-stock debit, packet validation and page geometry. Final packaging after display-only read-only/limit clarification also passed (`build/package-5.6.155-final.log`); backend/menu logic is unchanged from the full suite. Metadata/new classes verified. Protocol 77. SHA256: 3429B8A4B22B79644D4DB37D759A552A4049006D0B17AA0B1718D235C942F779. Live visual/input, full-pack gameplay and real two-player acceptance remain pending.

Delivery verified: 5.6.155 installed and SHA256-checked in Magic Test, Yay Test Pack and Magic Play Test. Exactly one active jar per profile; SHA256 3429B8A4B22B79644D4DB37D759A552A4049006D0B17AA0B1718D235C942F779. Previous 5.6.154 jars retained and hash-verified under disabled_previous_versions. Restart matching clients/server for protocol 77. #26/#27 remain in progress, not complete; original 25 retain supported-core status and pending live acceptance.

## 5.6.165 tester-feedback follow-up

Added optional direct Storage & Workshop key and live tooltip, suppressed gameplay key presses inside menus, clarified Archive versus 54-slot vault, consumed placed Grimoire offhand interactions and immediately synchronized retrieval inventory. Three new lectern regressions passed; full suite 1,650/1,650, production selector audit passed, all three test-profile installs verified. Creative duplication/transient reader need actual pack/client retest. Capacity, schemas and remaining #26/#27 scope unchanged.

## 5.6.166 Index milestone prerequisite

User-confirmed: unlock 10 distinct spells and fully master 4 at individual Rank 5 to unlock the Index. New per-player/world persistent grant; no grandfathering. The main Archive/Progress and source learning/practice stay available before the Index. Index-owned network requests, including Archive/workshop, are gated; native workstation material unlocks still apply afterward. Existing stores are not migrated/deleted. Full suite 1,656 required passes, production selector checks passed, 5.6.166 installed with backups in all three profiles. Higher capacity tiers, storage-fed crafting, enchanting, furnace-family processing and automation remain unfinished.

## 5.6.167 connected unlock payments

Current Index/workshop gates share BookUnlockRules: mandatory 10 spells/four Rank-5 Index milestone; then existing chest/amethyst Vault recipe OR 200 Insight; Crafting recipe OR 150; Smithing/Anvil recipes OR 400 each. The prerequisite chain is shared by server and UI. Only the addressed carried/equipped book can pay Insight; lectern access supports item payment. Staged validation, replay rejection, no fallback, canonical balance and one-time grants are implemented. All 1,664 required tests and production checks passed; all three installs with 5.6.166 backups verified. Future stations, capacity tiers, storage-fed crafting and independent paid locks on all chapters remain unfinished.

## 5.6.168 access integration
Storage inherits the earned Index; existing Vault/Crafting/Smithing/Anvil unlocks retain their item-or-Insight routes without another entry fee. This release does not add capacity tiers, enchanting, furnaces, storage-fed crafting or automation.

## 5.6.169 terminal presentation
The default owned-storage entry opens the aggregate terminal. Locked entry uses a compact requirements dialog. Five movable, collapsible side cards expose Tools, Crafting, Anvil, Smithing and the legacy Vault. Workstation cards launch native server menus; simultaneous live inputs beside the storage grid remain unfinished, as do storage-fed crafting, capacity-shop upgrades, enchanting/furnaces and automation. See storage_reference_and_terminal_5.6.169.md for updated 26-jar reference evidence and scope.

## 5.6.170 live crafting beside storage
Crafting now uses a real 3x3 native grid/result slot in the same Archive container, rendered within its movable side card. Native crafting consumption/remainders/Forge hooks, manual cursor transfers, Shift output and close recovery are supported. Anvil/Smithing remain separate native menus. No automatic storage ingredient sourcing, capacity tiers, enchanting/furnace, recipe-overlay transfer, drag-painting or automation is claimed. Protocol 85 requires matching client/server. Transient inputs are not persistent storage.

## 5.6.171 entry and visual polish
Owned entry now uses one open-or-requirements request; separate bounded pacing lanes remove preview/unlock self-throttle. Compact dialogs, clear toolbar labels with no grid overlap, aligned tab rails, separate moved tab/card positions, reset-layout control, shared card headers and capacity meter are in place. Existing custody, capacity and live Crafting remain unchanged. Anvil/Smithing and broader storage work remain partial.


## 5.6.172 capacity upgrades

19 permanent tiers (4K through 1G) now connect Storage Tools and Insight Shop with server-quoted cumulative-difference Insight purchases. Schema 1 migrates to schema 2 without changing stored item identity. Live crafting overlays preserve their underlying menu. All 1,708 required isolated tests passed. Storage/workshops remain partial: native Anvil/Smithing are separate menus; enchanting/furnaces, automatic storage ingredients, fluids and automation are unfinished. Live visual/input acceptance remains pending.


## 5.6.173

- All 19 storage expansion sizes are repeatable, including 4K and 1G. Every purchase adds capacity at its fixed listed price; smaller expansions remain available after larger ones.
- Panel shows the addition and resulting capacity; current terminal meter/counts use the full additive total. Variant/metadata allowances grow with aggregate capacity and remain bounded.
- Archive schema 3 preserves schema 1/2 storage and previous paid capacity. Capacity and wire quantities use long counts, with a 1T account limit checked before debit.
- Stale/replayed revisions, insufficient funds, missing access/payment book and over-limit purchases do not spend Insight. Protocol 87 requires matching client/server builds.
- All 1,714 required GameTests passed. Live GUI/input and full-pack multiplayer acceptance remain pending.

The original 25 supported core implementations retain their previously documented scope. #26/#27 remain partial.


## 5.6.174

- Rebuilt the storage expansion popup as a book-styled catalog showing all 19 repeatable sizes, selected-size highlighting and a separate server-quoted purchase preview.
- Clear current/after capacity, per-purchase price and available Insight; focused limits help and compact small-screen text keep details readable without obscuring the preview.
- Restyled terminal border, paper/slot surfaces, alternating rows, hover, scrollbar and inventory. Separate item/variant meters and result-range tooltips explain storage limits.
- Workspace card buttons now use shared Grimoire controls, centered labels, hover and gold drag handles. Click regions match painted controls and respect pending/disabled states.
- Nine disk/drive classes from installed RS, AE2, AE2 Things and ExtraDisks were inspected as design references. No foreign code/assets or runtime dependency was added.
- Existing additive pricing, saved capacity, item custody, protocol 87 and Archive schema 3 remain unchanged. All 1,716 required tests passed; live client visual/input and multiplayer acceptance remain pending.

The remaining storage/workstation implementation scope is unchanged.


## 5.6.175

- Expanded the read-only storage reference scan to all 26 jars/2,071 recipes and 51 selected storage, crafting, security, terminal and addon classes.
- Fixed Shift-withdraw to move the exact amount that fits native inventory, retaining remaining quantity and metadata in the archive.
- Added shared deposit acceptance planning and a trusted no-change simulation API. Deposit feedback distinguishes quantity, exact variety, metadata, unsupported data, stale revision and read-only storage.
- Added exact extraction commit for preplanned inventory delivery; short/oversized extraction cannot debit stock as a successful full plan.
- Partial deposits keep remaining cursor/inventory items. Empty quick-move slots do not trigger a misleading rejection.
- All 1,724 required GameTests passed. Existing visual catalog, repeatable upgrade prices, protocol 87 and Archive schema 3 remain unchanged. Live client/input and multiplayer acceptance remain pending.

Recipe transfer/selection and storage-fed crafting are the next implementation priorities, not completed by this release.


## 5.6.176

- Indexed metadata and public/protected API signatures across all 26 reference jars: 15,329 classes / 93,969 members with zero parse errors. Detailed behavior review remains the prior 51 selected classes; API breadth is not behavioral certification.
- Added recipe-position/next-choice control below the live crafting result. Compatible matching previews cycle without assembling output or spending ingredients; choices are bounded at 64.
- Alternatives must have the same native leftovers, including counts/tags. Pickup and Shift output revalidate the current recipe, enabled output and native remainder compatibility before native ResultSlot consumption.
- Native recipe-unlock rules, crafting events, remainders, input recovery and menu access remain enforced. Unsupported custom remainder behavior requires explicit integration.
- All 1,731 required GameTests passed. Protocol 88 is required for recipe-position synchronization; Archive schema 3 and the 19 repeatable capacity purchases remain unchanged. Live client and full-pack multiplayer acceptance remain pending.

Recipe transfer and automatic ingredient sourcing are still future steps.


## 5.6.223

- Our storage/workshop remains active development; external compatibility repairs are deferred separately.
- Index and workshop item unlocks recognize eligible inventory + personal aggregate Arcane Storage and pay inventory first. Complete-set validation, failed-grant protection, protected variants, owner isolation and replay checks remain enforced.
- Requirement pages identify their material sources and show bounded large counts with a plus. Crafting has explicit one-set storage restock, separate RETURN, readable labels and help only when native crafting controls are available.
- 2,150 final-source headless tests passed; all eight profiles have the same product release with matching native adapters. Live UI/gameplay/multiplayer remain pending.
- Recipe-overlay transfer, ghost patterns, crafting queues, additional workstations and external automation remain unfinished storage work, not completed claims.


## 5.6.224

Largest-complete-set Shift-restock connects aggregate storage to real native crafting. Direct tools/search controls and shortcuts reduce navigation; modal input and recovery controls are tightened. All eight profiles installed; 2,157 exact-source headless tests passed. Protocol 91, archive schema 3. Live UI/gameplay/multiplayer pending. Additional stations, recipe transfer, queues and automation remain unfinished active development.


## 5.6.225

Exact Insight crystal/refund custody and high-balance workshop payments verified. Requirements dialogs render above terminal items and navigate missing prerequisites without combining payments. All eight profiles installed; 2,165 exact-source headless tests passed. Protocol 91 and archive schema 3 unchanged. Live UI/gameplay/multiplayer pending. Whole-book integration gaps remain in BOOK_INTEGRATION_REPAIR_REVIEW.md.


## 5.6.227

Persistent Furnace, exact reverse-crafting Uncrafting, enchantment/curse recovery Grindstone and native Stonecutter connect the movable tabs to the shared item pool. Each station has a separate unlock and respects Crafting access. All eight profiles installed; 2,191 exact-source headless tests passed. Protocol 92, archive schema 3, independent furnace save format 1. Live UI/gameplay/multiplayer pending. Whole-book integration gaps remain in BOOK_INTEGRATION_REPAIR_REVIEW.md.


## 5.6.228

Fifteen functional workstation tabs, eight added workspaces and paged movable cards. All eight profiles installed; 2,275 exact-source headless tests passed. Protocol 93; archive schema 3; independent process save version 1. Native launchers and custom process menus are functional; simultaneous embedded native inputs and broader archive sourcing remain future work. Live installed-pack UI/gameplay/multiplayer pending.
