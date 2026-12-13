# Forgotten Realm — First In-World Visual Prototype

**Branch:** `feature/forgotten-realm-visual-prototype`
**Status:** Experimental data-only worldgen additions. **Not built, client-tested, or safe for a main save until verified.** Based on the user's first successful enter/return test and feedback that the destination copied the visual language of the Overworld.

## Confirmed technical diagnosis
`data/school_equipment_complements/dimension/forgotten_realm.json` currently uses **`type: minecraft:overworld` AND `generator.settings: minecraft:overworld`**. The dimension therefore inherits vanilla Overworld terrain/surface behavior. Its nine separate biome files also largely reference vanilla forests, grass and flowers. For example, Frozen Dominion explicitly used `minecraft:trees_taiga`, reproducing the regular spruce-tree appearance in the screenshot. Different biome IDs and colored fog do not magically create distinctive terrain.

**This branch is a small vegetation-landmark prototype, not a final dimension overhaul.** The dimension generator remains vanilla and will require custom surface rules/noise/terrain and authored vegetation/tree features later.

## Source changes
Nine unique custom *configured features* of type `minecraft:block_column`, nine *placed features*, and an added reference in each biome's vegetation feature list:

| Biome | Prototype landmark | Block material |
|---|---|---|
| Pyromancer Highlands | ember_spire | magma block |
| Frozen Dominion | frozen_crystal_spire | blue ice |
| Storm Peaks | storm_conductor | oxidized copper |
| Radiant Lands | radiant_obelisk | calcite |
| Crimson Expanse | crimson_monolith | nether wart block |
| Arcane Plains | arcane_amethyst_spire | amethyst block |
| Astral Frontier | astral_column | purpur block |
| Verdant Wilds | verdant_lantern_column | moss block |
| Forbidden Wastes | forbidden_obelisk | crying obsidian |

Placed features use rare surface positions, a matching-air check, approved supporting blocks and biome filtering. Their rarity/height/support restrictions are **hypotheses until verified by Minecraft 1.20.1 Forge runtime**. Some may not appear in every existing biome due to surface composition; any data codec failure or bad placement should be corrected before promoting.

## Test before reuse
1. Do not merge into main, publish, or replace the regular Clockwork SMP mod with this experiment until its resource parsing and build are verified.
2. Run the repo's existing Gradle checks and Gateway tests with Java 17, plus a fresh-world dedicated server datapack/registry parse.
3. Launch a **new test world**, not the owner's main world. Existing chunks are not retroactively changed.
4. Locate all nine biomes with actual registry IDs, fly 5+ new chunks in each, and verify the unique surface markers appear without unsupported placement, excessive counts or crashes.
5. Capture screenshots **without shaders** and **with shaders**. Keep screenshots from player-level and aerial views; inspect silhouettes and performance.
6. Confirm entering, leaving, re-entering, and world reload do not break Gateway 13 travel, terrain or return ticket safety.
7. After this proof of concept, do not simply add more single-block pillars. Replace prototypes with high-quality authored multi-block crystal/rock/plant features, a magical arrival sanctuary, distinctive custom tree shapes, custom surface palettes and finally a genuinely unique noise/surface generator. Avoid excessive visual clutter.

## Roadmap for real overhaul
- **World foundation:** author `school_equipment_complements` noise settings and a custom dimension type where needed rather than directly reusing Overworld defaults; investigate deterministic worldgen and compatibility before migration.
- **Biome form:** unique terrain/surface materials and large-scale landform silhouettes for each biome, not only differing color or decoration.
- **Vegetation:** custom magic tree foliage/trunks, luminous flora, crystals, ruins, hazards, ambient particles and sounds; prioritize performance and clear exploration paths.
- **Arrival:** ritualized sanctuary with striking sightlines and safe return; preserve any existing player-built portal area.
- **Existing worlds:** never claim changes retroactively repaint old chunks or reset saves. Provide fresh-world test and migration instructions.

## Evidence
The owner's two screenshots show successful Gateway round-trip messaging: entering the Forgotten Realm, then **'Returned from the Forgotten Realm'** near the full original nine-runestone Overworld circle. This validates at least one live enter/return path. It does **not** establish multiplayer/restart reliability, portal-return edge cases or the nine biome visuals.
