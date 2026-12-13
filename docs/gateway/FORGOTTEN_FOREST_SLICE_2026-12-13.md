# Forgotten Realm — authored magical forest slice (2026-12-13)

## What actually changed
- Introduced `ForgottenTreeFeature` in Arcane Horizons itself, registered as `school_equipment_complements:forgotten_tree`.
- Added configured and placed feature resources and wired the trees into the vegetation stage for all **nine Forgotten Realm biomes**.
- Removed the native Overworld-style tree generation references in eight of the nine biome files. Pyromancer Highlands did not previously have a tree feature. Ordinary spruce trees in Frozen Dominion, oak-style trees elsewhere and native dark/swamp woodlands no longer spawn from **those specific removed features** in newly generated chunks.
- All new trees have recognizable branching architecture, variant canopy or skeletal silhouettes, and different biome palettes. Each placement is bounded, checked for obstruction and only emitted during fresh world generation.
- Retained all previous creature spawns, caves, ores, Gateway arrival and return code, prior aesthetic features and original source identifiers.
- Expanded the provenance checker to **verify the exact displaced vanilla feature** against hash-pinned Gateway 13 and accept only the enumerated replacements; it does not disable resource safety.

## Palette / architectural intent (current prototype uses registered Minecraft blocks)
| School biome | Trunk structure | Branch/canopy language |
|---|---|---|
| Pyromancer Highlands | crimson stem | charred, skeletal branches with heated red tips |
| Frozen Dominion | spruce log | translucent pale blue crystal canopy, sea-lantern glints |
| Storm Peaks | dark oak | exposed dead limbs, grey stormglass and pale sparks |
| Radiant Lands | birch | luminous blooming azalea canopy |
| Crimson Expanse | crimson stem | scarlet skeletal growth |
| Arcane Plains | warped stem | suspended cyan panes and luminous tips |
| Astral Frontier | purpur pillars | purple astral glass canopy |
| Verdant Wilds | mossed stone growth | flowering overgrown branches |
| Forbidden Wastes | polished blackstone | leafless sculk-corrupted fragments |

**These are proof-of-concept block-built silhouettes, not hand-painted finished custom blocks or final approved art.** Biome colors, fog and partial original prototype formations already exist from earlier work, but the generator still references `minecraft:overworld` noise. Trees alone do not complete the dimension overhaul.

## Required tests and known limitations
- CI: static JSON and hash provenance -> Java 17 build -> Forge Gateway smoke tests -> candidate JAR. A green job confirms these automated scopes, not that every tree visually spawned in every biome.
- Need one separate disposable client world with the new candidate JAR: locate each school biome, generate multiple new chunks, take daytime/nighttime aerial and ground screenshots, confirm trees present and non-overlapping and portal return still works after save/restart.
- Density may initially be low: generator intentionally rejects obstructed crowns and only attempts a fraction of chunks. Check actual density before tuning.
- Glass/stone canopies are environmental magic, not standard sustainable wood sources. Separate normal survival forestry and gear materials must be considered at modpack-balance review.
- Only NEW chunks get changed; do not expect old Frozen Dominion spruce forests to disappear.
- No fully custom noise/surface settings or authored large settlements are claimed here. Next gates are realm-specific surface rules, arrival sanctuary, and the real Forgotten Chapel/academy structures.

This branch is not automatically installed into the modpack or production SMP; the owner must accept in-game visuals before promotion.
