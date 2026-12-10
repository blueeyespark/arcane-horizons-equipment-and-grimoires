# Full storage-pack reference map - 5.6.176

All 26 jars are available as references. This is an evidence map, not a claim that every method or gameplay path is understood or verified.

The 5.6.175 scan inventories all jar identities, class/resource names, localization and 2,071 recipe paths, with detailed bytecode inspection of 51 selected classes. This pass additionally indexes metadata and public/protected member signatures from **15,329 classes**, including nested classes, and **93,969 members**, with **zero parser errors**. Top-level-only counts in earlier reports use a different filter. Signatures describe structure; they do not establish behavioral correctness.

Reproduce the API index with `tools/index_reference_apis_176.py`. Per-jar API/metadata data and manifest are in `build/storage-reference-api-176/`. Detailed behavior evidence remains in `build/storage-deep-reference-175/`. Foreign jars, bytecode and implementation source are excluded from our release package.

| Reference jar | Role in this review | Application / current boundary | Detailed classes inspected |
| --- | --- | --- | ---: |
| AE2-Things-1.2.1.jar | Alternative item disks and cell configuration | Repeatable capacity/identity and explicit limits | 2 |
| AE2_generators-0.2.0-beta-forge-1.20.1.jar | Generator types and power infrastructure | Future optional operating budgets; no generator system added | 0 |
| AE2Growth Forge1.20.1 2.3.0.jar | Growth accelerators, modes and owned links | Optional field/research integration; no remote growth claimed | 0 |
| ae2insertexportcard-1.20.1-1.3.0.jar | Insert/export cards with whitelist/blacklist | Future filtered transfers with separate directions and limits | 0 |
| AE2MEGAThings-1.20.1-1.0.8.jar | Large item/fluid/chemical disk interfaces | Long quantities and explicit resource-specific boundaries | 4 |
| ae2wtlib-15.3.3-forge.jar | Wireless terminal infrastructure | Reference for carried/lectern access; no wireless-addon dependency added | 0 |
| appliedenergistics2-forge-15.4.12.jar | Storage service, cells, terminal actions and crafting | Simulation/commit, native custody and recipe transfer architecture | 12 |
| architectury-9.2.14-forge.jar | Cross-loader utility/API infrastructure | Reference infrastructure only | 0 |
| bigger_ae2-1.20.1-20.2.1.jar | Large cells and crafting accelerators | Capacity bounds and separate planning/execution | 1 |
| cabletiers-1.20.1-1.2.2.jar | Higher-throughput transfer and disk manipulation | Future bounded per-tick machine transfers | 2 |
| cloth-config-11.1.136-forge.jar | Configuration UI infrastructure | Reference for clear settings and defaults | 0 |
| crazyae2addons-3.2.5-all.jar | Pattern providers, display and assorted machine tools | Feature catalog for future book tools; no display system implemented | 0 |
| curios-forge-5.14.1+1.20.1.jar | Equipment slots and item capability lifecycle | Existing equipped-book integration; preserve native slot ownership | 0 |
| ExtraDisks-1.20.1-3.0.3.jar | Additional item/fluid disk capacities | Capacity progression and separate resource types | 3 |
| guideme-20.1.15.jar | Guidebook/navigation infrastructure | Book navigation/help reference; no dependency added | 0 |
| kotlinforforge-4.12.0-all.jar | Kotlin runtime infrastructure | API inventory only; no gameplay feature to clone | 0 |
| ldlib-forge-1.20.1-1.0.52.a.jar | UI and integration infrastructure | UI layout/interaction reference only | 0 |
| me_refined_interface-1.2.2-forge-1.20.1.jar | AE2/RS storage and crafting bridge | Future explicit linked storage with network/permission checks | 2 |
| megacells-forge-2.4.6-1.20.1.jar | Bulk cells and compression/decompression services | Large count bounds; compression remains future scope | 4 |
| polymorph-forge-0.49.11+1.20.1.jar | Recipe selection and recipe wrappers | Native-compatible recipe choices in this build; no full provider integration claimed | 1 |
| QuantumStorageDisks-1.20.1.jar | Extended item disks/capacity types | Capacity/overflow reference | 2 |
| refinedcrafterproxy-4.1.2.jar | Linked crafter targets and network execution | Future job interfaces with target validation | 1 |
| refinedpolymorph-0.1.1-1.20.1.jar | RS crafting recipe selection | Reference for explicit selection without consuming on preview | 2 |
| refinedstorage-1.12.4.jar | Disk/cache/terminal/security/crafting | Simulation, partial transfers, ownership and job boundaries | 13 |
| refinedstorageaddons-0.10.0.jar | Wireless crafting access | Portable workspace access reference | 1 |
| rsrequestify-1.20.1-2.3.3.jar | Stock requests and crafting demand | Future bounded request/job queue | 1 |

## Applied improvement: native crafting recipe choice

The live Crafting mini-tab now shows a recipe-position control below the result. When several compatible recipes match the current real ingredients, clicking it cycles the preview. Selection itself never crafts an item or spends ingredients. The server enforces the crafting unlock, acting player, live menu and a short request cooldown.

A critical native constraint was verified against ResultSlot: its leftover computation uses the native recipe manager independently of the preview. Alternatives therefore must have exactly matching native leftovers, including counts and serialized tags. Recipes with incompatible custom leftovers are excluded until an explicit integration can handle their consumption. Before pickup/Shift output, the selected recipe must still match the current grid, assemble the same enabled output and have matching native leftovers. Native ResultSlot continues to own ingredient consumption, remainders, crafting events and recipe awards; native RecipeHolder/setRecipeUsed keeps recipe-unlock restrictions.

Choices are bounded at 64, are recalculated when real inputs change, fall back when the selected ID disappears and clear when crafting closes. Unsupported matchers do not grant outputs. No Polymorph/RS/AE2 runtime dependency or copied code/assets is added. This is supported native recipe choice, not certification of every custom recipe/provider.

Seven new regressions cover no-consumption/no-assembly matching, incompatible remainders, exact leftover tags/counts, bounds/duplicate IDs, unsupported matchers, locked/foreign/closed menus and live input/cursor recovery. Full rendered interaction and ambiguous recipes from the stress packs still need tester acceptance.

## Next implementation priorities

1. Explicit recipe transfer with safe displaced-input handling and exact variant selection.
2. Storage-fed single crafting using the transfer simulation/commit foundation.
3. Additional native workstation panels and supported custom recipe integrations.
4. Bounded background job planning, cancellation and recovery before external automation.

Further reference systems remain candidates, not completed book features: external network bridges, resource types, compression, machine jobs, shared inventory permissions and remote growth. Archive schema 3 and all 19 repeatable capacity purchases remain unchanged. Protocol 88 is required for the new recipe-position synchronization.
