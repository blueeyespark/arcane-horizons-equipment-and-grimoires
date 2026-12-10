# Yay Test Pack deep compatibility batch 02 — 2026-10-20

## Progress after this batch

- Installed pack: **154 jars / 171 declared mod IDs**
- Deep-scanned IDs: **10**
- IDs awaiting individual deep inspection: **161**
- Dedicated adapters: **3**
- Explicit catalog/ownership policies: **36**
- Generic registry-safe IDs: **132**

The 161 remaining IDs include APIs, libraries, rendering/client utilities and small content mods. They are not all candidates for custom code. All 171 retain baseline registry, NBT, recipe, loot and server-validation boundaries.

## Biomancy 2.9.8.1 alpha — deep integration complete

- 4,552 entries, 1,096 classes, 1,543 recipes, 390 loot resources, 795 advancements, 93 tags and 128 world/dimension signals.
- Adds offers to vanilla Cleric and Butcher tables plus wandering-trader offers and organ-trade tracking.
- Owns Bio Forge, Bio Lab, Decomposer, Digester, Cradle and other living machines.
- Storage Sac and Injector expose nested inventory capabilities; Arcane Horizons never traverses or values their contents.
- Living/Acolyte/Warrior armor is now eligible for conservative type-based salvage with exact NBT validation.

## Blue Skies 1.3.31 — deep integration complete

- 10,305 entries, 1,040 classes, 1,390 recipes, 641 loot resources, 738 advancements, 299 tags and 1,156 world signals.
- Registers six professions: Stargazer, Wrangler, Shoveler, Nightwatcher, Summoner and Alchemist.
- Also owns a custom Gatekeeper merchant, biome-dependent offer replacement, dungeon keys, SkiesPlayer capability and ArcInventory. These remain provider-owned and are not fabricated by the profession market.
- Conventional armor and tools receive conservative exact-stack resale; dungeon keys and progression objects do not.

## The Deep Void 1.96.13.2 — deep integration complete

- 11,152 entries, 3,973 classes, 811 recipes, 507 loot resources, 59 advancements, 109 tags and 769 world signals.
- Contains extensive armor/wing equipment, dimensions, bosses, traps and Soul Forge systems.
- The Necrosed Skin Backpack has a 36-slot item capability. It remains excluded from generic salvage so nested contents cannot be duplicated or independently priced.
- Conventional armor and wings are preserved by exact serialized-stack validation.

## Arda's Sculks 1.4.3.5 — deep integration complete

- 3,474 entries, 881 classes, 217 recipes, 252 loot resources, 91 tags and 217 world signals.
- Registers `sculks_of_arda:dark_villager` and 39 distinct offer factories across levels.
- Owns Sculk/Warden armor, brewing, spawners, bosses and an inventory-bearing Arda book.
- The registered profession is dynamically indexed; the book inventory is never traversed or sold as conventional equipment.

## Alex's Caves 2.0.2 — deep integration complete

- 8,454 entries, 1,303 classes, 467 recipes, 407 loot resources, 146 advancements, 213 tags and 353 world signals.
- Adds an underground-cabin map listing to an ordinary villager trade table; the server market can recreate that listing with the player as world context.
- Deep One trading is a distinct reputation/bartering system and remains provider-owned.
- Cave maps, biome discovery, conversion machinery, bosses and entity rewards are not converted into Arcane Horizons progression.

## Concrete compatibility change

Unordered salvage now recognizes any registered conventional `ArmorItem`, `TieredItem`, bow, crossbow, shield or elytra. Quotes remain capped and durability-adjusted. Arbitrary mod items, nested inventories, books, keys, currencies and progression objects remain ineligible unless they carry an Arcane Horizons exchange-order marker.
