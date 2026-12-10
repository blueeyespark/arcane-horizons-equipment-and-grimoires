# Yay Test Pack deep compatibility batch 08 — 2026-10-20

## Progress after this batch

- Installed pack: **154 jars / 171 declared mod IDs**
- Deep-scanned IDs: **55**
- Raw declared IDs awaiting individual inspection: **116**
- Remaining actionable gameplay/content jars: **about 27**
- Estimated remaining ten-mod batches: **about 3**
- Dedicated adapters: **3**
- Explicit catalog/ownership policies: **67**
- Generic registry-safe IDs: **101**

All detected IDs continue to receive baseline registry-safe behavior. Libraries, APIs, client/performance utilities, duplicated bundled IDs and Arcane Horizons itself are excluded from the actionable estimate.

## Completed providers

### Biomes O' Plenty 19.0.0.96

- 4,646 entries, 325 classes, 616 recipes, 401 loot tables, 311 advancements and 907 world resources.
- Overworld/Nether biome placement, vegetation, fluids, loot and acquisition remain world/datapack-owned.

### Oh The Biomes We've Gone 1.7.4

- 9,599 entries, 254 classes, 1,550 recipes, 940 loot tables, 790 advancements and 1,703 world resources.
- Biomes, structures, creatures, crops and configured villager/Wandering Trader offers remain provider-owned. Registered offers are listed independently and recreated on the server.

### Immersive Aircraft 1.4.1

- 550 entries, 199 classes and 27 recipes. Aircraft, cargo, fuel, upgrades, passengers, weapons and flight controls remain entity-owned.

### Simple Planes 5.3.3

- 403 entries, 155 classes, 24 recipes and 2 loot tables. Plane inventory, Iron Chests storage, energy, fuel, upgrades and charging remain provider-owned.

### Small Ships 2.0.0-b1.4

- 453 entries, 110 classes, 77 recipes and 38 advancements. Ship cargo, sails, passengers, leashes, damage and cannons remain entity-owned.

### Trotting Wagons 1.0.4 and Trotting Wagon Compat 1.1.0

- 171 combined entries and 43 classes. Wagon storage, towing and steering remain entity-owned; Recruit leader/target/control state remains bridge-owned.

### Wormhole 1.1.16

- 396 entries, 80 classes, 18 recipes and 8 loot tables. Portal groups, targets, colors, energy cells and teleport routing remain server-authoritative.

### Gamma Creatures 1.2.1

- 4,797 entries, 2,581 classes, 136 recipes and 128 world resources. Gamma dimension, structures, raids, creatures, equipment and rewards remain provider-owned.

### The Abyssal Leviathan 1.0.5

- 61 entries and 18 classes. Leviathan AI, animation, encounter state, balance and boss rewards remain provider-owned.

## Compatibility result

No hard dependencies were added. Arcane Horizons recognizes registered trade additions while leaving world generation, vehicles, cargo, passengers, portals, stored energy and encounter rewards with their providers.
