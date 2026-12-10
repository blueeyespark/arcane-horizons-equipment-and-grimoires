# Yay Test Pack deep compatibility batch 01 — 2026-10-20

This batch inspects complete packaged resources and relevant public bytecode. “Complete” below means Arcane Horizons now covers every useful integration boundary identified in that installed jar without assuming ownership of the provider's systems. Runtime play testing is still required before release certification.

## Aether Villages 1.0.7 — integration complete

- 81 jar entries and one implementation class.
- 57 structure/world-generation resources, four biome tags and three chest loot tables.
- The Olympic Citadel structure embeds villager entities, but the mod registers no profession and no trade factory.
- Policy corrected: preserve structures, loot and residents; do not invent an Aether Villages market category. Offers appear only when an actual provider registers them.

## Elytra Slot 6.4.4 — integration complete

- 83 entries and 36 classes; no recipes or loot tables.
- Owns the Curios `back` slot, its elytra tag, equip checks, tick behavior and flight state.
- Arcane Horizons scans only ordinary player inventory for resale, never the equipped Curios slot.
- Buyback now verifies a SHA-256 fingerprint of the exact serialized stack so all damage, enchantment and provider NBT is preserved between quote and sale.

## Arda's Uncrafting Table 1.1 — integration complete

- 89 entries, 27 classes, one recipe, one block loot table and four tags.
- Owns recipe selection, ghost previews, recipe counter, autocraft state, server button handling and its block-entity inventory.
- Arcane Horizons never reads or changes its block entity and keeps unordered salvage conservative. Exact-stack fingerprint validation prevents changing an item after a quote.

## Herbalist 2.5.0 — integration complete

- 850 entries, 173 classes, 27 recipes and 18 loot resources.
- Owns herbs, mushrooms, brewing/extraction and the `herbalistmod:trip` dimension.
- Registers `herbalistmod:herbalist_master` with the Extraction Stand POI and exactly sixteen offer factories across its levels.
- The Villager Market discovers the registered profession dynamically and represents every distinct factory result as its own deterministic, server-recreated transaction.

## Spore 2.2.0j — integration complete, runtime verification pending

- 3,850 entries, 1,350 classes, 177 recipes, 74 loot resources, 96 advancements and 33 tags.
- Owns infection/evolution, actors, surgery, injection, grafting, womb recipes, encounters and loot.
- Spore armor stores mutation, protection, toughness, maximum/extra durability and enchanting state in stack NBT. Exact-stack buyback validation preserves this complete state.
- Infected villagers/traders are hostile provider actors, not registered villager professions, so the market does not enumerate them.
- `SporeBaseArmor#getAttributeModifiers` uses a vanilla-only armor UUID map. A soft `@Pseudo` boundary now returns no attributes for foreign synthetic slots while leaving all four vanilla armor slots untouched.

## Batch status

- Deep scans completed: 5
- Implemented compatibility policies: 5
- Concrete code safeguards added: exact-stack resale fingerprint; Spore synthetic-slot containment
- Remaining requirement: launch and exercise creative inventory, Spore armor, Herbalist Market, buyback and world load in the assembled pack.
