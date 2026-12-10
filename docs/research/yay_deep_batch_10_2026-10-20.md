# Yay Test Pack deep compatibility batch 10 — 2026-10-20

## Progress after this batch

- Installed pack: **154 jars / 171 declared mod IDs**
- Deep-scanned IDs: **75**
- Raw declared IDs awaiting individual inspection: **96**
- Remaining actionable gameplay/content jars: **about 7**
- Estimated remaining batches: **one final gameplay batch**
- Dedicated adapters: **3**
- Explicit catalog/ownership policies: **86**
- Generic registry-safe IDs: **82**

All detected IDs retain baseline registry-safe behavior. The remaining raw IDs are predominantly libraries, APIs, client/performance tools and bundled identifiers.

## Completed providers

- **Advanced Chimneys 10.1.33:** 378 entries, 108 classes, 24 recipes and 12 loot tables. Smoke routing, pumps, soot and source bridges remain provider-owned.
- **Amendments 2.2.6:** 805 entries, 254 classes and 13 world resources. Enhanced block entities, soft fluids and cauldron behavior remain provider-owned.
- **Anvil Restoration 2.4:** 31 entries and 10 classes. Its interaction consumes resources and repairs anvils only through the provider event.
- **Ashenwheat 7.0.0.4:** 507 entries, 40 classes, 73 recipes, 32 loot tables and 16 world resources. Crops, foods, fuels and effects remain provider-owned.
- **Botanic Additions 20.1.3:** 395 entries and 128 classes. Custom mana pools, tesseracts, flowers, Gaia Plate and dynamic Botania recipes remain authoritative.
- **Bugs Aplenty:** 1,646 entries, 804 classes and 42 world resources. Insects, nests, spawning and rewards remain provider-owned.
- **Cocktails Delight 1.3.1:** 398 entries, 31 classes and 107 recipes. Drinks, fluids, crops and effect-bearing consumption remain provider-owned.
- **Cheesus 1.2.2:** 303 entries, 43 classes and 71 recipes. Cheese strainers, covers, aging, foods and triggers remain provider-owned.
- **Create: Sound of Steam 0.8.2:** 1,402 entries, 234 classes, 29 recipes and 38 loot tables. MIDI data, music rolls, sequencers and machine inventories remain opaque.
- **Universal Sawmill 1.4.11:** 168 entries, 34 classes and 13 world resources. Generated recipes and Carpenter offers remain provider-owned and server-validated.

## Compatibility result

No hard dependencies were added. Registered trades remain deterministic while mana, fluids, smoke, processing inventories, crop state, effects and music data stay with their source providers.
