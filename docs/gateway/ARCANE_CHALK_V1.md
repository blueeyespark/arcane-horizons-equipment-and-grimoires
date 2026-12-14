# Arcane Horizons — Chalk Writing V1 (experimental source)

## Purpose and inspiration
The owner requested a functioning magical floor-writing system inspired by **Occultism**. Occultism uses chalk marks of different colors/tiers, pentacle formations, preview guides and ritual component bowls. Its pattern recognition primarily evaluates glyph **position and chalk type/color**; aesthetic glyph variations don't determine an additional school-specific effect. Arcane Horizons instead **assigns a school to each actual inscription**, validates line orientation and allows repair of missing glyphs/links. Do not import Occultism's textures, source or assets; the two mods remain separate.

Source study references:
- https://github.com/klikli-dev/occultism
- https://www.minecraft-guides.com/mod/occultism/
- https://minecraftoccultism.fandom.com/wiki/Chalk

## Implemented in this first source slice
- Three **craftable** tools with a single interface: `arcane_chalk` (128 uses), `infused_chalk` (512 uses) and `ancient_chalk` (2048 uses). The tiers currently affect **drawing durability only**. Later advanced ritual gates are not implemented.
- Nine school choices: Fire, Ice, Lightning, Holy, Blood, Evocation, Ender, Nature and Eldritch. They follow the existing Gateway school IDs, not a competing magic-class taxonomy.
- One real placed floor block `chalk_mark` with persisted block states: selected school, glyph vs straight line, and line facing. Drawing/erasing is **server-authoritative** with build permission, floor support, height and air/replacement checks.
- **Right-click air** with chalk: change school. **Sneak + right-click air:** cycle Glyph → Line → Erase. **Right-click top of a solid floor:** inscribe. With Erase selected, right-click a chalk mark directly. Drawing and erasing have durability cost except in creative.
- A tiny non-consuming **ritual repair puzzle**: place **Evocation** at center, draw North→South and East→West connector lines on the four blocks touching it, then Fire at North 2, Ice at East 2, Lightning at South 2, Holy at West 2. Right-click the *central Evocation mark with an empty hand* to inspect missing marks or watch the complete circle sparkle. This does **not** consume mana, open a portal, produce loot or activate an actual major ritual yet.
- Mark has zero collision, drops no items, and breaks if its supporting floor is removed. Same registered block and client resources for both multiplayer and local worlds.
- A minimalist blockstate and model resource for each school. At this stage the glyphs **reference approved runestone texture resources**, rather than importing Occultism art. Those textures include underlying stone and are **visual placeholders**; extracting and polishing rune-symbol-only transparent line art is still necessary. Line model and the three item icons also use placeholder vanilla textures. Do **not** call the visual treatment finished or claim official chalk art already exists.

## Design priorities and guardrails
1. Preserve Gateway 13's existing `arcane_glyph` and the owner's approved Test 10.5 runestone blocks and outer circle. Do not modify legacy glyph texture hashes, charging, portal opening or return ticket logic.
2. Do not require owning the Master Grimoire to draw chalk.
3. Treat Occultism as a design reference, not a code dependency or an asset source.
4. Follow server permission checks; no unbounded drawing operations or expensive chunk scans. No auto-generation in existing player worlds.
5. Add richer ritual logic via data-defined pattern graphs, dynamic school registry integration, visible formation previews, multiplayer casting, infusion properties and cancelable casting **after** a tested base. The current sample validator is deliberately fixed to one 5×5 pattern.
6. Ensure optional Iron addons remain optional. The nine Gateway schools are a v1 list; addon schools require later plugin registration, not silent assumptions.

## In-game test recipe
1. Build the native integrated Forge 1.20.1 candidate from the `feature/arcane-chalk-ritual-writing` branch, not a copy of the existing published JAR.
2. Obtain each chalk tier through JEI or vanilla crafting; verify recipes, inventory icons and durability.
3. Draw and erase marks on stone brick, dirt and ritual tiles. Verify marks do not clip into floors or float on removed floors, and cannot place through other players' protected blocks.
4. Place the 5×5 pattern described above and right-click the center bare-handed. Deliberately erase one line and replace one school glyph; inspection should specify exactly what is missing. Repair it and verify completion particles.
5. Test multiplayer observers, rejoin, restart/save reload, offhand usage, survival durability and creative no-cost. Verify the Gateway circle works unchanged.
6. Visual review is mandatory. The early models reuse complete rune-face textures and are not equivalent to pure glowing chalk strokes.

## Test boundaries
CI static validation checks JSON and expected registered resource names, then Java 17 `check build` and existing Gateway headless GameTests. The V1 repair pattern still requires dedicated runtime interaction tests. A passing compilation is not proof of all rituals or completed visual assets. No experimental JAR is installed into the owner's modpack or main SMP automatically.
