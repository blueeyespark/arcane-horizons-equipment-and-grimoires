# Yay Test Pack deep compatibility batch 03 — 2026-10-20

## Progress after this batch

- Installed pack: **154 jars / 171 declared mod IDs**
- Deep-scanned IDs: **15**
- IDs awaiting individual deep inspection: **156**
- Dedicated adapters: **3**
- Explicit catalog/ownership policies: **37**
- Generic registry-safe IDs: **131**

All 171 IDs continue to receive baseline registry-safe behavior. The 156 awaiting deep inspection include libraries and client utilities that are unlikely to require dedicated compatibility code.

## Botania 451 — deep integration complete

- 9,502 entries, 1,369 classes, 2,100 recipes, 827 loot resources, 857 advancements, 284 tags and 83 world signals.
- Public integration surfaces include ManaItemHandler, mana items/pools/bursts/sparks, mana discount/proficiency events, botanical recipe families and accessory rendering.
- Arcane Horizons observes registry content but never converts pool or item mana into Insight. Relic binding, Gaia progression and live mana networks remain Botania-owned.
- Conventional armor can be returned using the exact-stack resale path; mana items, relics and Curios are not inferred as ordinary equipment.

## The Aether 1.5.2 — deep integration complete

- 4,948 entries, 977 classes, 683 recipes, 191 loot resources, 343 advancements, 299 tags and 162 world signals.
- Owns AetherPlayer, accessory, time, lightning, dropped-item and arrow capabilities plus a separate accessory inventory UI.
- Arcane Horizons never scans or removes equipped accessories. Conventional armor/tools are eligible only as submitted main-inventory stacks.
- Altar, Freezer, Incubator, dungeon, boss and dimension progression remain provider-owned.

## The Undergarden 0.8.14 — deep integration complete

- 3,397 entries, 391 classes, 578 recipes, 215 loot resources, 319 advancements, 220 tags and 215 world signals.
- Stoneborn use a custom merchant system with Buy/Sell-for-Regalium listings and a dedicated trade trigger; they are not VillagerProfession tables.
- The Villager Market therefore does not fabricate Stoneborn offers. Portal capability, Stoneborn state and boss progression remain authoritative.
- Ancient and other conventional armor uses exact-stack conservative resale.

## Voidscape 1.5.389 — deep integration complete

- 1,284 entries, 279 classes, 72 recipes, 28 loot resources, 17 advancements, 30 tags and 108 world signals.
- Owns Insanity, DonatorData, VoidicArrow and related sub-capabilities, Spell Tome actions and spell entities.
- Arcane Horizons does not translate insanity/exposure into mana or Insight and does not reward spell-created actors.
- Conventional equipment resale ignores capability values and verifies the complete submitted stack.

## Create 6.0.8 — deep integration complete

- 12,338 entries, 2,687 classes, 2,782 recipes, 640 loot resources, 1,118 advancements, 173 tags and 95 world signals.
- Owns kinetic graphs, contraptions, trains, mounted storage, package inventories, tanks and all processing recipe families.
- Backtanks are conventional armor but contain provider air/capacity state. Exact-stack fingerprint validation prevents state changes between quote and sale; the quote does not monetize stored air.
- Toolboxes, contraptions, packages, tanks and train cargo remain opaque. Create's own Curios goggles bridge remains authoritative.

## Concrete compatibility change

Create is now an explicit optional-provider profile rather than relying only on generic registry boundaries. No hard dependency was added.
