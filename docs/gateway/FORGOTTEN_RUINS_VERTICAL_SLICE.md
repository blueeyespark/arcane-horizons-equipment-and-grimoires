# Forgotten Realm — procedural Ancient Ruins vertical slice

**Status:** experimental source, requires Forge runtime and owner in-game visual acceptance. Branch `feature/forgotten-realm-ancient-ruins` extends the nine-biome visual-prototype branch.

## What is genuinely implemented
- A new integrated Forge `Feature<NoneFeatureConfiguration>` called `school_equipment_complements:forgotten_ruin`, registered with the existing Arcane Horizons/Gateway feature registry. It is **not a new mod**.
- A rare placed feature is referenced from all nine Forgotten Realm biomes at the vegetation generation step.
- The feature attempts to place an **11x11 partially broken paved ring**, four asymmetrical ruined columns, perimeter fragments, and a lit central focus, using **different stone and accent blocks based on the biome**.
- Checks flat natural support, fluids, build height and a clear footprint before placement. It does not modify existing game saves or the Gateway return ticket logic.
- No generated chests, loot tables, quest triggers, magical enemies, active crafting stations or Chapel village yet. This is a small atmospheric encounter landmark, **not** the full Forgotten Chapel or completed sanctuary trial.

## Quality caveats and next implementation
The current landmarks are made from vanilla blocks. Real original assets, architected ruined arch meshes, lore/reward placements and more complex multi-building structures will need dedicated work and tests. The Overworld noise generator is still present; the whole dimension is **not** visually complete.

### Required testing
1. Verify `tools/check_gateway_resources.py` and `tools/check_forgotten_realm_prototype.py` alongside a Java 17 Gradle build, gateway GameTests and actual Forge registry datapack load.
2. Start a **fresh disposable world** with the exact integrated JAR. Locate the nine biomes and visually check generation in fresh chunks. The flat 11x11 support check may cause very sparse ruins; adjust terrain feasibility and rare chance after observing results.
3. Test worldgen while exploring borders and restarting; verify the feature does not hang chunk generation, erase the Gateway structure, spawn above liquids or interfere with return travel.
4. Check screenshot acceptance with and without shaders. Preserve save safety. Nothing is installed into the owner's working modpack by committing these sources.
5. Next: obtain approved magical vegetation and surface palette; create real resource/loot progression and the multi-building Forgotten Chapel/academy with a dedicated structure pipeline, followed by an actual playable trial.

**Design principle:** the realm must become a real magical environment and explorable adventure, not just the Overworld with randomly scattered ordinary pillars.

## Second slice — branching crystal outcrops (2026-12-13)
- Added and registered `ForgottenCrystalClusterFeature` with rare placed/configured resources across all nine biomes.
- Each cluster has a 4–8-block vertical core, angled fragments and rough mineral skirt. Material palette depends on biome: blue ice/packed ice (Frozen), magma/blackstone (Pyromancer), oxidized copper/tuff (Storm), sea lantern/calcite (Radiant), redstone/nether wart (Crimson), purpur/end stone (Astral), moss/mossy cobblestone (Verdant), crying obsidian/sculk (Forbidden), amethyst/calcite (Arcane).
- Features use bounded positions and preflight clearance. These are **prototype vanilla-block formations, not final artist-approved crystal meshes or custom material blocks**. They don't yet grant unique equipment ingredients.
- Updated strict Gateway resource provenance allowlist and static prototype checks without disabling original asset integrity protection.
- Automated GitHub CI and *real fresh-world in-game feature visibility* remain distinct requirements. The dimension still uses Overworld noise settings.
