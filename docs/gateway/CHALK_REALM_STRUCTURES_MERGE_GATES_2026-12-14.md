# Arcane Horizons: Chalk + Forgotten Realm + Structures — merge acceptance plan
Date: 2026-12-14. Owner priority: **finish these three systems before integration into main**. Keep the separate VS Code New Magic Mod Pack branch and its general bug fixes independent.

This is a **release gate**, not a declaration that everything below is completed.

## Actual dependency chain, verified from PR metadata

| PR | Feature | Base | Current status |
|---|---|---|---|
| #7 | Gateway travel and saved return | main | open; currently reports not mergeable — resolve and retest against current main before merging |
| #8 | Nine biome visual prototype | gateway-safe-travel | draft; 9 biomes registered, underlying noise still Overworld-style |
| #10 | Ruins, magical crystals and trees | forgotten-realm-visual-prototype | draft; generation and screenshots still need review |
| #11 | Chalk drawing and first two rituals | forgotten-realm-ancient-ruins | draft; server build doesn't prove client casting |
| #12 | Chalk inspection and themed ground patches | arcane-chalk-ritual-writing | draft; no finished noise/surface rules yet |
| #14 | Shared school identity/coverage registry | chalk-realm-surface-phase | draft; addon chalk not yet functional |
| New chapel PR | Dedicated Forgotten Chapel hall worldgen | shared-school-feature-registry | experimental; a **first building**, not the complete academy settlement |
| #13 | School feature parity policy | main | open; review and merge policy separately after approval |
| #9 | New Magic Mod Pack | gateway-safe-travel | separate VS Code ownership; do not merge its changes into our mod work accidentally |

The feature chain is stacked. Tests on a child branch do not automatically mark its parent PR merged or accepted. Review/rebase into the latest `main` **without losing current main functionality**, then verify the exact final merge commit.

## 1. Chalk system — completion gates

- [x] Craftable three-tier drawing tools, glyph/line/erase, in-world inspections.
- [x] Two functional ritual definitions (Convergence Ward, Restoration Bloom) in source, with mana, catalysts, cooldown and area effects.
- [x] Base-nine rune identities shared with the new school catalogue.
- [ ] Move freeform/addon glyph inscriptions to **stable namespaced school IDs** without destroying worlds containing V1 blockstates (0..8). Add migrations and serialization tests.
- [ ] Make visual chalk strokes transparent, properly connected, school-colored **original line art**; keep approved 10.5 runestone texture unmodified.
- [ ] Establish all applicable discovered-school glyphs/icons and robust addon-installed/absent fallback based on the parity policy. Do not claim all 25 discovered schools already have assets.
- [ ] Replace fixed 5×5 pattern-only definitions with bounded, data-driven pattern recipes, costs, role requirements and previews.
- [ ] Persist cooldowns and handle conflicting buffs, transaction rollback and multiplayer concurrency safely.
- [ ] Run real dedicated server + survival multiplayer + save/reload tests for drawing, catalyst use, Iron mana, rituals, and addon availability.

## 2. Forgotten Realm — completion gates

- [x] Nine named school biomes and a safe-travel Gateway source branch (separate PRs; actual live acceptance pending).
- [x] Nine school-themed surface **patch** generators, biome fog colors and prototype vegetation/crystals/ruins.
- [ ] Author realm-specific noise settings/surface rules; avoid duplicating the overworld's terrain. Validate worldgen codecs on the pinned Forge 1.20.1 runtime.
- [ ] Ensure all nine biomes remain large, recognizable, traversable and worldgen-safe, with distinct contours, caves, resources and adequate density.
- [ ] Create and test arrival sanctuary: safe landings, protected return anchor, fallback if portal missing, revisit/restart/multiplayer.
- [ ] Confirm old worlds are not automatically rewritten. Test in disposable worlds/new chunks first.
- [ ] Complete visual acceptance: aerial/day/night screenshots for every biome, portal-to-return round trip and a sustained server performance pass.

## 3. Structures — completion gates

- [x] Small `forgotten_ruin` court prototype with school-specific palette.
- [x] New `forgotten_chapel` **first chapel/library hall** generator (new chunks only), with a broken original-nine Convergence Ward inscription: find the central Evocation rune and repair the missing east connecting line using chalk. This is **not yet the full complex**.
- [ ] Expand into the actual discoverable multi-building Forgotten Chapel settlement: library, academy, houses, forge, alchemy hall, dormitories, dining, gardens, courtyard/ritual rooms and catacombs.
- [ ] Add structure-set spacing and piece/terrain adaptation so the full settlement isn't a random clipped feature. Confirm loot tables, protection from repeated terrain edits and reproducible seeds.
- [ ] Implement nine school sanctuary trials as authored content; decide individual dungeon puzzles/guardians/progression. School parity applies to the entire trial family.
- [ ] Add school-specific exploration rewards, validated creature spawns and meaningful research/ritual connections. Keep hidden Index lore secret in release notes.
- [ ] Validate structure spawn density, pathing, entrances, lighting, spawn safety, loot balance and compatibility in nine biome variants.

## Merge procedure and scope

1. Merge/reconcile policy PR #13 to current main after review if desired. Do not assume policy merged merely because this checklist references it.
2. Resolve PR #7's current `mergeable=false` conflict against main while preserving newer changes; run exact Gateway travel regression and **live** entry/return. Do not overwrite main with an older feature snapshot.
3. Finish and validate dimension and structure source first, because they determine arrival/structure terrain contracts.
4. Finish and verify chalk, data-driven school parity and ritual integration on top of the accepted worldgen code.
5. Rebase or otherwise integrate the stacked PRs **in dependency order**, inspect the combined diff for foreign modpack changes, then run Java 17 build, provenance/resource checks, Forge headless tests, client visual and multiplayer save/restart tests.
6. Merge only with owner acceptance of final screenshots and test results; produce one normal shared Arcane Horizons candidate JAR. No silent installation, publishing, modpack changes, or deletion of existing worlds.

**Definition of done:** all above mandatory gates checked with linked evidence and a verified release candidate; not simply a green compile, an image mockup or a small generated ruin. When a gate is deferred, the PR remains draft or that feature is explicitly excluded from the proposed main merge.

## New chapel interaction smoke test

- Generate disposable new Arcane Plains chunks with the Chapel candidate; confirm the chapel **actually appears**, has a dry accessible floor, a roof, book shelves and usable entrance. The static generation source check alone cannot prove density or visual quality.
- Inspect the intentionally incomplete **Evocation** central glyph: Fire is north, Ice east, Lightning south, Holy west; the **east connection is absent**. The inspection tooltip and particles must mark only that missing link.
- Draw the east-west linking line at (center + 1 east) using chalk, inspect 9/9 completion, then activate with an amethyst shard in the offhand and enough Iron mana.
- Verify existing Gateway return, save/reload, single-player and dedicated server multiplayer; test that line drawing and worldgen respect protected locations. No owner world is generated or replaced by this branch.
