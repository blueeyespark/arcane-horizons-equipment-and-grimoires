# Yay Test Pack deep compatibility batch 04 — 2026-10-20

## Progress after this batch

- Installed pack: **154 jars / 171 declared mod IDs**
- Deep-scanned IDs: **20**
- Raw declared IDs awaiting individual inspection: **151**
- Remaining actionable gameplay/content jars: **about 62**
- Estimated remaining five-mod batches: **12–13**
- Dedicated adapters: **3**
- Explicit catalog/ownership policies: **37**
- Generic registry-safe IDs: **131**

The actionable count removes obvious libraries, APIs, duplicated bundled IDs, performance/client utilities and the mod itself. It may shrink further as each jar proves to need only generic behavior.

## Custom Villager Trades 20.25.0 — deep integration complete

- 39 entries and 23 classes; it is code/config driven rather than datapack recipe content.
- Owns configured item, enchantment, effect and converted trades plus profession and Wandering Trader mixins.
- Arcane Horizons already recreates profession factories and preserves both inputs plus complete result NBT.
- Added a `minecraft:wandering_trader` market category backed by the registered normal/rare wandering tables, so configured wandering offers are separate deterministic transactions and are revalidated by the server.

## Villager Recruits 1.15.2 — deep integration complete

- 1,026 entries and 692 classes with extensive recruit, faction, diplomacy, claim, siege, hiring, command and inventory systems.
- Recruit hiring and Noble trading are entity/state-specific systems, not global VillagerProfession tables.
- Arcane Horizons does not expose recruit equipment/inventories or fabricate hiring offers. Recruit actors receive no duplicate generic rewards.

## Villager Workers 2.0.3 — deep integration complete

- 466 entries, 284 classes and 65 world/structure signals.
- Owns farmers, miners, builders, cooks, couriers, fishermen, lumberjacks, animal farmers, work areas, storage interaction and configurable MerchantEntity offers.
- Merchant configuration and inventories remain entity-owned; the global profession market does not copy them.

## Sophisticated Backpacks 3.24.27.1580 — deep integration complete

- 852 entries, 325 classes, 143 recipes, 15 loot resources and 71 advancements.
- Owns backpack UUIDs, nested inventory, inception nesting, upgrades, fluids, energy, settings, templates and UUID deduplication.
- Backpacks are not conventional armor and remain excluded from generic salvage. Arcane Horizons never opens or prices their contents.

## Deeper and Darker 1.3.3 — deep integration complete

- 2,459 entries, 180 classes, 618 recipes, 149 loot resources, 253 advancements, 138 tags and 219 world signals.
- Owns Otherside progression, sculk actors and Resonarium/Warden equipment.
- Conventional armor is eligible for capped exact-stack resale; portal progression, actors, recipes and loot remain provider-owned.

## Concrete compatibility change

The Villager Market now includes registered Wandering Trader listings as an entity-free, deterministic category. Each offer variant remains an independent transaction and is recreated on the server before Insight is spent.
