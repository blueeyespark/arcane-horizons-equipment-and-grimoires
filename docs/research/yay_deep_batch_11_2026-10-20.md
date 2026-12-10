# Yay Test Pack Deep Compatibility Batch 11 — 2026-10-20

## Scope

This batch inspected the actual Forge 1.20.1 jars for ten remaining gameplay providers rather than relying on filenames. It reviewed class ownership and registered recipes, loot, advancements, tags and world resources.

| Mod ID | Provider | Compatibility result |
|---|---|---|
| `clockwork` | Clockwork | Protect loaded crossbows, potion sprayers, flamethrowers, drill inventories, wings and actors; exact-stack resale is limited to conventional unloaded equipment. |
| `creategbd` | Guardian Beam Defense | Protect turret targeting, contraption state, capacitors, reactor energy, laser entities and helmet NBT. |
| `mcreator_create_mod` | Create: Jade Quartz | Preserve Jade Sugar fluid, Jade Poisoning, brewing, Create recipes and world acquisition without duplicating effects. |
| `ironchest` | Iron Chests | Treat tiered storage, upgrades and every contained stack as opaque provider state. |
| `ironfurnaces` | Iron Furnaces | Protect inventories, burn progress, upgrades, wireless heaters, energy and player-furnace capabilities. |
| `simpleores` | Simple Ores | Preserve ores, worldgen, equipment, Mythril/Onyx bows, recipes, loot and advancement provenance. |
| `fusion` | SimpleOres Fusion | Protect alloy-furnace inventories, fuel and progress while permitting exact-stack conventional alloy equipment resale. |
| `slavic_delight` | Slavic Delight | Preserve cooking, brewing and jar processing inventories plus food-effect ownership. |
| `supplementaries` | Supplementaries | Protect containers, soft fluids, moving blocks and selectable-item state; keep Red Merchant offers entity-owned. |
| `vanillabackport` | VanillaBackport | Respect feature flags and preserve backported entities, randomizable containers, chest boats, worldgen and progression. |

## Result

- Ten new explicit integration profiles and ten server-safe catalog entries.
- Gameplay/content providers deep-scanned so far: **85**.
- Nature's Compass received a final standalone gameplay profile during the whole-pack census, bringing the total to **86**.
- Every trade remains an independent server-recreated transaction; no custom merchant or container inventory is flattened into the Villager Market.
- A complete 171-ID census follows this batch to distinguish deep integrations, bundled aliases and infrastructure-only providers.
