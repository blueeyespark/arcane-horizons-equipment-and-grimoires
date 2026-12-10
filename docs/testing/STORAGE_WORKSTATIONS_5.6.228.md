# Storage workstations - 5.6.228-dev

This candidate extends the shared product. The installed version and headless results are recorded in `build/storage-workstations-228/ACCEPTANCE.json` after delivery. Live client appearance and multiplayer acceptance remain pending.

## Using the tabs

Open Arcane Storage normally. The small page button beside search cycles three pages of workstation icons. Expanded movable cards stay open when changing icon pages. Ctrl+1 opens Terminal tools; the existing Ctrl+1 through Ctrl+9 shortcuts remain available.

There are 15 functional workstation tabs: Crafting, Furnace, Blast Furnace, Smoker, Campfire, Brewing, Enchanting, Anvil, Smithing, Grindstone, Stonecutter, Cartography, Loom, Composter and Uncrafting. Terminal tools and the separate legacy vault also retain their own cards. The book's regular pages keep the facing-leaf standard; storage and workstation screens are the layout exception.

Each new station requires Crafting access and its own permanent unlock, payable with materials or Insight. Requirements use the existing inventory-plus-archive material allocator. An occupied cursor prevents changing workspaces. Carry the addressed Grimoire or keep using its valid nearby lectern.

## What is native and what persists

Enchanting, Cartography and Loom open real native menus from movable storage cards. This preserves native registered content, Forge hooks, XP/fuel costs, banner patterns and map operations. Real transient inputs return through native close recovery. Use the Archive chest icon in the navigation dock to return directly to storage. These are working native workspace launchers; their inputs are not simultaneously embedded around the aggregate terminal.

Enchanting uses actual nearby bookshelf power and installed Forge enchanting-fuel tags. It does not invent free level-30 power or override another mod's enchantment rules. Storage Grindstone recovery keeps one book per removed registered enchantment, including curses. Stored levels above 255 are preserved without normalizing them through the native display/effect helper. XP still follows the native effective-level rules. Workstation XP is released as native XP orbs at the player, allowing Mending and Forge pickup hooks to run; like normal workstation orbs, they can be collected in the world. Curses give no XP; enchanted-book inputs remain blocked to prevent book duplication. Unrecognized or unsafe enchantment payloads remain unprocessed rather than being discarded. Recovery supports integral stored levels 1 through 32,767, up to 128 recovered books and a native minimum-cost sum up to 20,000; non-integral, non-finite or overflowing level data is retained untouched.

Blast Furnace and Smoker use distinct native recipe types and native half-duration fuel accounting. Their state, inputs, outputs, recipe progress and pending XP persist when menus close and across saves. Output collection grants accumulated cooking XP and recipes once. Take finished output before using recipe-book autofill; unsafe matching ingredient data and revoked access cannot bypass slot protections. Campfire cooks one input at a time using native campfire recipes without fuel. Composter consumes registered compostable items using native chances; seven successful layers and 20 ticks produce bone meal. It grants no XP.

Brewing uses Forge's brewing registry and brew attempt/completion hooks, native 400-tick batches and 20 operations per blaze powder. Hooks act on isolated stack copies; canceled or unsafe results cannot partially debit ingredient or bottle stacks (a native fuel credit is allocated at batch start). Native potion collection hooks run through the native Brewing Stand menu. A container-producing ingredient must be a single item so its remainder is retained safely. Brewing and processing continue while this world runs, not while the server is offline.

Long modded-fuel progress is normalized for native signed-short menu synchronization without shortening the saved burn time.

The new processes have a separate, strictly checked version-1 save. Unsupported future or malformed data is preserved read-only. The existing furnace save and schema-3 aggregate storage are unchanged. Bounds remain explicit: 128 owners, five persistent new process kinds per owner, cooking time up to 12,000 ticks, furnace fuel up to 120,000 native ticks before the double-speed adjustment, and at most 1,000,000 pending cooking XP.

## Compatibility evidence and limits

A read-only scan covers Magic Test, Magic Play Test 1 through 6 and Yay. It records 167 distinct active archives with enchantment/workstation class surfaces in `build/storage-workstations-228/ENCHANTMENT_INVENTORY.json`. Archive presence is a test target, not certification. Existing third-party jars, configurations and saves are not edited by this release.

The pack-1 curated runtime tests 96 registered enchantments at supported minimum levels through recovery. The same shared checks run on every selected native family and the exact Yay dependency baseline. The tests also check native recipe-book autofill, unsafe hotbar/shift transfers, pending-output preservation, native enchanting fuel/XP, station lock revocation, distinct cooking types, persistence, brewing, campfire/compost output, map/banner previews and malformed-save preservation. It does not certify every arbitrary installed addon combination or every enchantment level.

Menu replacements supplied by other mods, custom grindstone take-event semantics and arbitrary custom enchantment payload formats need their own integration acceptance. The previously deferred addon conflicts remain deferred. A vanilla Fletching Table has no player operation/menu in Minecraft 1.20.1; no fake workstation output is advertised. Lectern access already operates through the placed Grimoire. Cauldrons, barrels and job blocks are not invented as crafting menus.

## Tester checks

- Cycle all icon pages at your usual GUI scale; open, move, close and reopen cards without covering slots or losing access.
- Test a held book and a lectern book. Check revocation when access is removed, normal input return and direct Archive navigation.
- Enchant with registered addon enchantments and fuels; check XP/lapis costs and bookshelf effects. Apply resulting books in Anvil, then recover equipment enchantments and curses in storage Grindstone.
- Run brewing, blasting, smoking, campfire and composting; close the book, reopen, save/reload, then verify exact remaining inputs, output and XP.
- Test full inventories, full storage, custom NBT, an occupied cursor and two players. Report pack, versions, station, exact item ID and reproduction steps for any mismatch.
