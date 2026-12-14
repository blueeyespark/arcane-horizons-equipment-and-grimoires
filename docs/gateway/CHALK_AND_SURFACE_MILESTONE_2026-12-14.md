# Arcane Horizons — Chalk + Forgotten Realm surface milestone
Date: 2026-12-14
Branch: `feature/chalk-realm-surface-phase` (stacked on experimental Chalk V1, NOT the modpack branch).

## Separation from VS Code modpack work
The separate `feature/new-magic-pack-foundation` branch currently records pack
`0.5.0-iron-schools`, 97 active archives, Minecraft 1.20.1 / Forge 47.4.10 /
Iron's Spells 3.15.6, and a headless census of 25 school identities with 445
enabled spells. These are pack **registry and server** observations; they are not
a complete inspectable index of every addon’s item assets, NPC AI, UI, spell
mechanics or client rendering. We have not modified any `modpack/new-magic/` file.

## Chalk improvement: inspect without damaging work
- `ArcaneChalkItem` supports **sneak + right-click on an existing chalk mark**
  to inspect the ritual **with chalk still equipped**, without overwriting,
  erasing or consuming chalk durability.
- The interaction identifies the center as Evocation (Convergence Ward) or
  Nature (Restoration Bloom) and reports exact missing glyphs/lines.
- End Rod hint particles highlight missing glyph sockets/connections.
- Does not spend mana or the catalyst; actual casting remains the separate
  empty-main-hand, correct-catalyst-offhand activation flow.
- Existing 9-school chalk identities and approved runestone art remain untouched.
- School addon discovery remains a future implementation milestone: the
  pack's 25 registered schools do NOT imply all 25 automatically support chalk.

## Surface generation: all nine biome palettes
This update adds seven separate **disk-patch** configured and placed features,
one each for Pyromancer, Storm, Radiant, Crimson, Astral, Verdant and Forbidden
biomes. Frozen and Arcane already had snow/ice and calcite disk patches from the
earlier visual branch. The combined nine palettes are:

| Biome | Registered configured feature | Worldgen material |
|---|---|---|
| Pyromancer Highlands | scorched_ground | blackstone |
| Frozen Dominion | frostglass_ground | packed ice |
| Storm Peaks | stormrock_ground | tuff |
| Radiant Lands | sunlit_ground | calcite |
| Crimson Expanse | crimson_ground | crimson nylium |
| Arcane Plains | amethyst_ground | calcite |
| Astral Frontier | astral_ground | end stone |
| Verdant Wilds | verdant_ground | moss block |
| Forbidden Wastes | forbidden_ground | sculk |

- Each new patch is bounded to a radius of 3–6 blocks and height 1.
- Each uses a surface heightmap, biome restriction and conservative placement
  count. Patch target only replaces common terrain (grass/dirt/stone/snow).
- Original recovered Gateway files are **still provenance-hash checked**;
  only explicitly enumerated feature additions on the nine biomes are allowed.
- These are **patches**: the dimension still references
  `minecraft:overworld` noise settings and is NOT a finished replacement
  terrain generator. Full terrain/noise customization must be developed and
  tested separately, particularly to protect player saves.
- Existing generated chunks will not be repainted; visual checks require
  fresh test chunks/world. Do not reset or overwrite player worlds.
- Crystalline plants/ruins/tree branches remain experimental and require
  screenshot-based client evaluation.

## Test gates
Static: `tools/check_forgotten_surface_palette.py`,
`tools/check_forgotten_realm_prototype.py`,
`tools/check_gateway_resources.py`, and
`tools/check_arcane_chalk.py`.
CI: Gradle Java 17 portable `check build`, Gateway Forge headless GameTests
and candidate JAR. CI green is not multiplayer casting or every biome's client
render proof. The modpack workstream should integrate only after later owner
playtest approval, not as an automatic installation.
