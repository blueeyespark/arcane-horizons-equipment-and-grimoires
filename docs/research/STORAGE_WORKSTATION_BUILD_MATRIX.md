# Storage workstation build matrix

User direction, November 25: Arcane Storage is one system with a searchable aggregate item pool and movable, collapsible workstation tabs. Preserve native recipes, item variants, fuel, experience and progression; storage is the exception to the compact facing-page book layout. The book entry and unlock pages retain book styling.

| Station | Current scope | Remaining work |
|---|---|---|
| Crafting table | Native 3x3 grid in a movable tab; storage restock and ingredient batches | Recipe-overlay transfer and explicit ghost patterns |
| Furnace | 227 installed: persistent personal input/fuel/output, smelting time and fuel, native recipe outputs/XP, archive restock/output transfer | Live input/layout acceptance; later process queues |
| Uncrafting | 227 installed: exact plain-item shaped/shapeless reversal, preview, recipe cycling, complete-batch deposit, authenticated confirmation | Explicit choices for ambiguous ingredients; supported custom reverse rules |
| Anvil | Existing unlock and native workspace | Embed complete controls and archive sourcing in the terminal |
| Smithing table | Existing unlock and native workspace | Embed complete controls and archive sourcing in the terminal |
| Grindstone | 227 installed: native cleaned preview/repair and non-curse XP; one book per removed enchantment including curses, atomically stored | Live checks; explicit third-party custom take-handler integration. Normal world Grindstones unchanged. |
| Stonecutter | 227 installed: native recipe choices/counts, one-input cost and atomic output deposit | Automatic input sourcing and live checks |
| Enchanting table | 228: native menu with Forge hooks, registered enchantments/fuels, real XP and nearby bookshelf power | Live addon replacement-menu acceptance, portable library upgrades and archive sourcing |
| Brewing stand | 228: persistent native five-slot menu, Forge recipe/hook path, blaze fuel and 400-tick batches | Live custom-provider acceptance and automatic archive sourcing |
| Blast furnace / Smoker | 228: distinct native recipes, double-speed fuel accounting, persistent inputs/output/XP | Embedded controls, queues and archive restock |
| Cartography table | 228: real native copying, scaling/locking menu and metadata | Embedded archive sourcing and live previews |
| Loom | 228: native banner patterns, dyes, recipes and output metadata | Embedded archive sourcing and live addon pattern checks |
| Composter / Campfire | 228: own compact real-slot menus; native compost chances/layers, campfire recipe/time, persistent state | Live controls; campfire currently cooks one input at a time |
| Fletching table | Vanilla has no player crafting interface in 1.20.1 | Keep profession/trade support; custom fletching would be a separate explicit design |

An icon alone is not a completed station. 228 implements the eight additional workspaces above; its delivery receipt determines the installed state. Several stations launch native menus from movable cards rather than simultaneously embedding all input grids around the aggregate terminal. Live installed-pack, custom-provider, visual and multiplayer acceptance remains pending. All 15 functional tabs are reachable through three icon pages; expanded cards remain open across page changes.
