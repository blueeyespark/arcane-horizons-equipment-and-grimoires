# Yay Test Pack deep compatibility batch 06 — 2026-10-20

## Progress after this batch

- Installed pack: **154 jars / 171 declared mod IDs**
- Deep-scanned IDs: **35**
- Raw declared IDs awaiting individual inspection: **136**
- Remaining actionable gameplay/content jars: **about 47**
- Estimated remaining ten-mod batches: **about 5**
- Dedicated adapters: **3**
- Explicit catalog/ownership policies: **49**
- Generic registry-safe IDs: **119**

All 171 detected IDs retain registry-safe baseline behavior. The actionable count excludes libraries, APIs, client/performance utilities, duplicated bundled IDs and Arcane Horizons itself.

## Ten-provider Create ecosystem review

### Create: Biotech 1.3.0 — complete

- 1,838 entries, 858 classes, 92 recipes, 53 loot tables and 39 advancements.
- Bio Packager capture/inventory, biological application, slime transformation, Squid Printer enchanting, creature machines and Sonic Dog Cannon behavior remain provider-owned.

### Create: Components and Additions 2.2 — complete

- 186 entries, 28 classes, 13 recipes and 6 loot tables.
- Components, kinetics and native recipe routes are indexed without generating competing conversions.

### Create: Connected 1.1.13 — complete

- 1,402 entries, 354 classes, 166 recipes, 65 loot tables and 84 advancements.
- Mounted fluid vessels, boiler data, inventory access, clutches and contraption menu/music behavior remain opaque and Create-owned.

### Create Factory Logistics 1.4.7 — complete

- 307 entries, 140 classes, 10 recipes and 3 loot tables.
- Network links, composite packages, generic represented fluids and routing state are never opened or converted into Insight.

### Create: Fuel Motor 1.2.2 — complete

- 118 entries, 34 classes and 13 recipes.
- Reloaded motor-fuel definitions, burn values, stress configuration and live kinetic state remain authoritative.

### Create: Crafts & More Additions 2.0.0 — complete

- 409 entries, 50 classes, 61 recipes and 23 loot tables.
- Electrum armor uses conservative exact-stack resale; material processing and tags retain provider provenance.

### Create: Pneumatic Equipment 0.2 — complete

- 258 entries, 103 classes, 13 recipes and 2 loot tables.
- Pneumatic armor/tools, air dispensers, vents and stored-air state remain provider-owned. Air is never monetized during resale.

### Create: Winery 2.0.1 — complete

- 382 entries, 153 classes, 28 recipes, 13 loot tables and 4 advancements.
- Grape stages, cellar inventories, fermentation, fluids and drink effects remain provider-owned.

### Create Big Cannons 5.11.2 — complete

- 3,280 entries, 909 classes, 222 recipes, 163 loot tables and 72 advancements.
- Cannon assemblies, ammunition, fuzes, propellants, block-armor data, partial damage and firing effects remain provider-owned.

### Create: Numismatics 1.0.15 — complete

- 624 entries, 196 classes, 74 recipes, 6 loot tables and 41 advancements.
- Bank accounts, cards, coin bags, depositors and vendor blocks are never debited by Arcane Horizons. Alternate-currency offers may be displayed with deterministic Insight pricing but are recreated and validated by the server.

## Compatibility result

No hard dependencies were added. Arcane Horizons recognizes all ten providers while preserving Create's live networks, inventories, fluids, equipment state, processing, currency and contraption authority.
