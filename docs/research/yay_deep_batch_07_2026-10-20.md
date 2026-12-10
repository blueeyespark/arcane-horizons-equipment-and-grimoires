# Yay Test Pack deep compatibility batch 07 — 2026-10-20

## Progress after this batch

- Installed pack: **154 jars / 171 declared mod IDs**
- Deep-scanned IDs: **45**
- Raw declared IDs awaiting individual inspection: **126**
- Remaining actionable gameplay/content jars: **about 37**
- Estimated remaining ten-mod batches: **about 4**
- Dedicated adapters: **3**
- Explicit catalog/ownership policies: **59**
- Generic registry-safe IDs: **109**

All detected IDs retain baseline registry-safe behavior. Counts exclude obvious libraries, client/performance utilities, duplicated bundled IDs and Arcane Horizons itself from the actionable queue.

## Completed providers

### Create Deco 2.0.3

- 6,448 entries, 68 classes, 3,448 recipes, 397 loot tables and 1,717 advancements.
- Decorative recipes and Item Vault behavior remain provider-owned; stored vault contents are never cataloged.

### Destroy 0.1.3

- 3,628 entries, 1,115 classes, 400 recipes, 104 loot tables and 63 advancements.
- Molecular structures, mixtures, phases, reactions, laboratory machinery and Create Big Cannons explosive payloads remain authoritative and opaque.

### Display Delight 1.7.0

- 1,776 entries, 43 classes, 2 recipes and 2 loot tables.
- Plated food state and interactions remain provider-owned. Registered villager food/drink listings use the existing independent server-validation path.

### Etched 3.0.4

- 488 entries, 227 classes, 18 recipes, 3 loot tables and 8 advancements.
- Record URLs, track metadata, labels, radios, album jukeboxes and streaming downloads are not sampled or valued by Arcane Horizons.

### Create: Steam 'n' Rails 1.7.1

- 24,229 entries, 949 classes, 4,148 recipes, 1,435 loot tables and 1,294 advancements.
- Trains, tracks, schedules, conductors, couplers, navigation and mounted storage remain provider-owned.

### Create: The Factory Must Grow 1.0.2f

- 6,548 entries, 653 classes, 1,148 recipes, 420 loot tables and 521 advancements.
- Industrial fluids, gases, acids, electricity networks, tanks and factory machines remain opaque and authoritative.

### Create: Biomass 1.0.0

- 75 entries, 14 classes, 6 recipes and 8 advancements.
- Biomass fluids and native processing routes retain provider provenance; stored fluid has no Insight value.

### Create Liquid Fuel 2.1.1

- 32 entries and 11 classes.
- Datapack fuel definitions, drain amounts, burn values and Blaze Burner state remain provider-owned.

### Create: Gunsmithing 1.4.2

- 780 entries, 122 classes, 145 recipes, 7 loot tables and 49 advancements.
- Weapons, loaded ammunition, fuel, attachments, animations and firing remain provider-owned and excluded from generic resale when stateful.

### Create Energy Cannons 0.1

- 258 entries, 87 classes, 7 recipes and 5 loot tables.
- Energy capabilities, mounts, laser burn data, magnetic projectiles and firing effects remain provider-owned.

## Compatibility result

No hard dependency was introduced. Arcane Horizons now explicitly recognizes the remaining major Create-adjacent state systems without inspecting or monetizing their live inventories, fluids, chemistry, energy, ammunition or network state.
