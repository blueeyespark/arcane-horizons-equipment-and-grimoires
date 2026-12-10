# Storage comparison for the December Yay build

November 26, 2026. Main target: Yay, installed own-mod build 5.6.229-dev. This is a comparison and scoped recommendation, not a new feature release. No mod archives, configurations or saves were changed.

## Evidence

The current `storage/mods` directory contains 26 jars, including AE2 15.4.12 and Refined Storage 1.12.4. All 26 SHA-256 identities match the earlier complete API index, so its version-specific bytecode findings remain applicable. The fresh inventory is `build/storage-comparison-229/REFERENCE_INVENTORY.json`. The earlier review disassembled 51 selected classes and indexed public/protected APIs; neither archive indexing nor selected bytecode inspection proves every behavior or installed-pack compatibility.

Current Arcane Storage source was checked directly, especially ArchiveGrid, ArchiveRequestPacket, ArchiveMenu, BookArchiveData, BookVaults, BookWorkshopMenus, VaultSearch and the terminal/card screens. This avoids carrying forward old statements that crafting restock or additional workstations are still absent.

## What is already present

- Personal aggregate item storage shared between carried-book and valid lectern access.
- Scrollable 54-entry views, name/item-ID and @mod search, and name/quantity/mod sorting.
- Exact item metadata identities, partial transfers, Quick Stack, main-inventory deposit and server-confirmed actions.
- Nineteen repeatable item-capacity expansions, distinct variant/data limits and server-quoted purchases.
- Fifteen functional workstation tabs. Crafting, original Furnace, Grindstone, Stonecutter and Uncrafting have terminal-side controls; several other tabs launch native menus.
- Crafting restock from an already seeded exact grid, complete ingredient-set batching, supported native recipe cycling and original Furnace restock/output transfer.
- Persistent processing, native XP orbs, enchantment/curses-to-books recovery and archive-aware unlock-material allocation.

## Gaps that matter most

| Area | Current limitation | Useful improvement | Scope |
|---|---|---|---|
| Enchanted-book search | VaultSearch examines the item ID and hover name, not stored enchantment IDs/names/levels. Searching `mending` will not reliably find an ordinarily named Mending book. | Enchantment-aware search and readable book summaries, preserving distinct levels and curse flags. | High-value December candidate |
| Storage-fed workstations | Crafting/original Furnace have selected archive actions; native Anvil, Smithing, Brewing and others generally rely on player-inventory inputs. | Consistent choose-from-storage and return/store-output actions, preserving native costs and exact variants. Start with one workstation flow. | Highest functional priority; deliver incrementally |
| Recipe transfer | Existing restock requires real seed ingredients; no JEI recipe-to-grid transfer or saved ghost layout exists. | Choose a recipe, preview owned/missing ingredients, safely fill one complete set, recover displaced inputs. | Separate bounded implementation; no large automation promise |
| Quantity control | Current actions offer one item, a stack or Shift delivery; the packet has no arbitrary requested quantity. | Withdraw 1/16/64/custom amount with an accurate maximum that fits. | Useful after essential fixes |
| Capacity clarity | Quantity is prominent; variety and data limits are mostly secondary help. Item capacity can reach 1,099,511,627,776 while exact variants cap at 2,048 and metadata at 2 MiB; individual item data is bounded to 8 KiB. | Always-visible item/type/data status; explain the actual rejection and whether a proposed expansion increases the exhausted limit. Do not blindly raise safety bounds. | December polish priority |
| Two stores | Legacy Vault remains a separate 54-slot store, outside aggregate search. | Clear naming and custody explanation first; later a previewed, capacity-checked move into the archive that leaves anything that cannot fit untouched. | Labels now; migration only with dedicated validation |
| Saved views | Ad hoc search/sorting exists; persistent material groups, saved filters and storage favorites do not. | Saved Building/Magic/Equipment/Enchantments views and favorite items. | Later, or a small explicit subset |
| Station navigation | Three pages are reachable, but different stations still have different interaction flows. | Consistent station state, title, return action and concise missing-input message. Keep native rules. | December polish priority |
| Process visibility | Native/personal process state exists, but there is no unified running/blocked/finished monitor. | One small status list showing fuel/input/output problems and stored jobs. | Later; useful before job automation |
| Autocrafting | Manual crafting/restock exists; recursive planning, craft requests, reservations, cancellation and recovery do not. | Bounded craft planning and one requested batch before recursive/background jobs. | Later update |
| External automation | No general linked-chest import/export, hopper interface or machine network. | Explicit owned loaded-location links, directional filters and bounded transfers. | Later update |
| Fluids/resources | Stored filled containers are items; no separately counted fluid/chemical/energy archive exists. | Separate resource backend and tabs only when the item workflow is stable. | Later update |
| Shared access | Storage is personal; shared research does not share item inventories. | Explicit read/deposit/withdraw permissions before any shared archive. | Later update |

## What to borrow from the reference pack

- AE2 and RS: direct crafting from stored resources, consistent terminal interactions, clear sorting/settings and explicit limits.
- Polymorph/Refined Polymorph: visible recipe alternatives. Our supported recipe cycling is useful, but is not full integration with their custom providers.
- ExtraDisks, Mega Cells, AE2 Things/MEGAThings, Bigger AE2 and QuantumStorageDisks: upgrade progression and separating bulk quantity from variety/data constraints. Our permanent book upgrades can keep their own identity; physical disks are not required.
- Requestify and Crafter Proxy: requests and visible job state, after manual transfers are solid.
- Insert/export cards, Cable Tiers and the ME/RS interface: filtered, bounded automation for a later update.
- Wireless terminal libraries/addons: consistent portable access. We already have carried/lectern access; no separate wireless network dependency is needed just to copy their presentation.
- GuideME, LDLib, configuration libraries and runtimes are infrastructure references, not additional storage gameplay that must be recreated.

## December recommendation

Finish the item workflow before adding more systems: enchantment search; clearer item/type/data limits; consistent station return and input/output actions; then one safely scoped storage-fed workstation flow. Recipe transfer follows when exact ingredient choices and displaced-item recovery are designed and tested. Preserve the existing features and avoid new fluid networks, recursive autocrafting or six-pack compatibility work during this release push.

The wider book polish and compatibility sweep remain deferred under the user's November 26 direction. This comparison does not certify custom addon enchantment handlers or replacement menus.

## Official reference checks

AE2's 1.20.1 terminal documentation describes automatic crafting-grid refill, terminal settings and recipe interfaces: https://guide.appliedenergistics.org/1.20.1/items-blocks-machines/terminals/

AE2's 1.20.1 View Cell documentation describes saved display filtering: https://guide.appliedenergistics.org/1.20.1/items-blocks-machines/view_cell/

AE2's 1.20.1 Bytes and Types documentation distinguishes total quantities from distinct types: https://guide.appliedenergistics.org/1.20.1/ae2-mechanics/bytes-and-types/

AE2's 1.20.1 autocrafting documentation separates requests, calculation, patterns, execution and returned results: https://guide.appliedenergistics.org/1.20.1/ae2-mechanics/autocrafting/

Refined Storage claims in this comparison rely on the unchanged installed 1.12.4 archive and its recorded bytecode inspection, rather than assuming current RS2 documentation applies to this older version.
