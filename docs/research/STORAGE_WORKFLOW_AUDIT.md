# Arcane Storage as one workflow

Current implementation review: November 25, 2026. Use the current release receipts for tested/installed status; this review is not a full-client acceptance certificate.

| Flow | Shared implementation | Current behavior / remaining work |
|---|---|---|
| Find and withdraw | BookArchiveScreen, ArchiveGrid, ArchiveMenu | Aggregate exact variants, search/sort, scroll and bounded native-stack withdrawals. Item tooltips explain click controls. Search is a view filter, not a transfer authority. |
| Deposit carried supplies | ArchiveMenu.depositInventory | Quick Stack matches existing exact variants. Full inventory deposit requires deliberate Shift input. Both keep hotbar/equipment and retain unsupported or excess items. Direct tools access and shortcuts reduce navigation. |
| Craft beside storage | ArchiveSidePanels, ArchiveMenu | Native 3x3 grid and result, compatible recipe choices, single-set and maximum-complete-set restock. No ghost recipe, implicit crafting or automatic ingredient substitution. |
| Recover crafting inputs | ArchiveMenu.closeCrafting | Native input recovery on RETURN/card close/menu close. Cursor-aware RETURN control. Crafting inputs are real transient items, not another persistent store. |
| Unlock book/workshop pages | UnlockMaterials, IndexFeatureUnlocks, BookServices | Eligible inventory and personal aggregate storage count together. Exact staged payment uses inventory first. Insight route remains separate; parent and mastery requirements remain mandatory. |
| Expand storage | ArchiveCapacityShop, ArchiveCapacityScreen | Same archive account, 19 repeatable expansion sizes, server quotes and explicit confirmation. Item capacity, variant count and metadata budget remain separate limits. |
| Arrange workspaces | ArchiveSidePanels, TerminalPanelLayout | Collapsible movable cards, gold drag handles, reset layout. Explicit small-window modal blocks background search/keyboard input. Layout is client session state; not a server permission. |
| Use anvil / smithing | BookWorkshopMenus / native menus | Native costs, XP, recipes and input recovery retained. These still open separate native menus; aggregate storage does not yet automatically fill their inputs. |
| Access from a lectern | Existing book/workshop access and return context | Same owner-scoped archive. Rendering, retrieval and full interaction still need live regression checks after updates. |
| Old 54-slot vault | Existing BookVaults legacy service | Remains explicitly separate for custody preservation. No silent migration/merge into aggregate storage. |

## Current priorities after this pass

1. Live usability and custody acceptance at normal/small GUI scales, held and lectern access, reconnects and two-player isolation.
2. A verified recipe-selection/transfer flow that fills the existing native grid without granting outputs, substituting tagged variants or bypassing recipe unlocks.
3. A shared storage/workstation presentation for additional native services with explicit input ownership and recovery; enchanting/furnaces remain unbuilt.
4. A deliberate legacy-vault migration flow with preview and exact custody checks before reducing the number of persistent stores.
5. Crafting queues and external automation only after their transaction and permission model is implemented and tested.

RS/AE2 reference inventories and earlier storage design scans remain design evidence under the existing research records. They do not imply feature parity with those mods, a new dependency, or permission to alter their jars. Our storage improvements stay in the single shared Arcane Horizons product.
