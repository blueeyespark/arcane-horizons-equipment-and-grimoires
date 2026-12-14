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

## Playable Convergence Ward extension (2026-12-14)

A completed nine-mark school formation now supports one genuine, server-authoritative ritual with an immediate cooperative benefit.

- Leave **main hand empty** and hold **one amethyst shard in the offhand**; click the completed central **Evocation chalk glyph**.
- Requires **75 mana** from the caster through Iron's Spells `MagicData` (creative players exempt).
- Server validates all nine correctly oriented chalk markings and the caster's ingredient/mana before applying an effect.
- Consumes **one amethyst shard** on success (unless creative).
- Gives **Absorption II for 45 seconds** to players within **8 blocks** of the center, not mobs.
- Plays enchantment/end-rod particles and beacon sound; the same formation has a **60-second cooldown**.
- Clicking the central inscription with empty hands and no offhand catalyst still **inspects** it without charging mana or ingredients.
- This only affects `chalk_mark` formations; it **does not alter or automatically activate the Gateway portal**.
- Known V1 limitation: cooldowns exist in memory per loaded server level, so restarting the server resets them; ritual consumptions and buffs are not saved as a separate ritual ledger. This is acceptable for this small prototype but warrants persistent anti-abuse controls for future major ceremonies.
- A successful CI build and existing Gateway tests do **not** prove actual spell mana transaction acceptance, catalyst offhand interaction, multiplayer range, correct block visuals or survival effects. Validate with live players before release.

### Ward smoke-test
1. Assemble and verify nine chalk marks (Evocation center; properly oriented cardinal connectors; Fire north, Ice east, Lightning south, Holy west).
2. With no catalyst, inspect: completion reported, but no effect or material consumed.
3. With an amethyst shard in **offhand** and empty main hand, activate. Verify **75 mana**, **1 shard**, particle and sound feedback, and 45-second Absorption II for nearby players.
4. Try insufficient mana, missing chalk line, wrong glyph and no ingredient: verify no free effect or consumed shard.
5. Try within 60 seconds: verify cooldown, no extra cost and no re-application. Try after cooldown: ensure it reactivates.
6. Have a player stand >8 blocks away; confirm they get no new effect. Repeat on a dedicated server and after reconnect.

## Missing-mark particle guidance (2026-12-14)

The inspection now records exact missing world positions for each required school glyph and connecting line. Right-clicking an incomplete Evocation center shows a short burst of pale End Rod particles **at the missing positions**, in addition to the diagnostic message. This does not place or alter blocks, copy Occultism assets or spend ingredients/mana. The preview only highlights positions in already-loaded chunks; a missing/unloaded region is reported but not force-loaded. Live multiplayer and client-render tests are still required to confirm legibility and particle density.

## Second real ritual and reusable school formation validator — 2026-12-14

This branch now uses a single `ChalkRitualPattern.Pattern` enum for multiple nine-mark formations, instead of assuming every circle is an Evocation Ward. The inspector validates the selected center, each of the four directional glyphs and each connecting line (including orientation). The block interaction automatically selects the ritual by the central glyph, so each formation can display the exact missing strokes.

| Ritual | Center | North | East | South | West | Offhand catalyst | Mana | Effect | Cooldown |
|---|---|---|---|---|---|---|---|---|---|
| Convergence Ward | Evocation | Fire | Ice | Lightning | Holy | Amethyst shard | 75 | Nearby players: Absorption II for 45s | 60s |
| Restoration Bloom | Nature | Holy | Nature | Ice | Evocation | Emerald | 90 | Nearby players: Regeneration II for 25s | 75s |

Four **straight** chalk lines must connect each cardinal glyph to the center, properly aligned north/south vs east/west. These are compact **5×5 test patterns**, not completed full-size circles. Both use the existing nine rune symbols and the same chalk items, and neither requires a Master Grimoire.

Shared casting pipeline:
- Validates a completed formation, the correct offhand catalyst, distance to center, no spectator casting, required Iron mana and a per-circle cooldown.
- Debits the caster's mana before consuming one catalyst in survival. No effect is awarded on insufficient mana or failed debit.
- Applies area buffs only to non-spectator players within eight blocks; it does not modify player saves or existing Gateway runestones.
- All effects use server-side particles and sound. Missing-mark hints work for both central glyphs.
- Existing 1-minute shared cooldown still resets after server restart. More elaborate rituals will require persistent ledger/cooldown storage.
- Tests must explicitly exercise both centers, catalysts, patterns and 60/75s cooldowns; the existing Gateway GameTests alone don't demonstrate correct runtime casting.

The modpack branch is maintained separately by the owner's VS Code workflow. Its pinned pack is 0.5.0-iron-schools, 97 installed archives, Minecraft 1.20.1 / Forge 47.4.10 / Iron's Spells 3.15.6, 25 observed schools and 445 enabled spells at its last dedicated server verification. These are **external pack facts**, not proof that the current chalk branch has been integrated or game-tested in that pack. The second ritual supports the nine original Gateway schools; integration with all 25 addon schools is **not implemented** yet.
