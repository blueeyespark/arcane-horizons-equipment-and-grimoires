# Forgotten Realm — Visual Playtest Feedback (2026-12-12)

Status: design feedback and proposed next phase, NOT implemented.

## Observed
The owner successfully entered the Forgotten Realm using Gateway 13. The screenshot shows the entry message and a nearby return gateway, a conventional-looking snowy spruce forest, ordinary blue sky and a grey gateway platform. Owner verdict: 'it works but it doesnt look like a magical dimension.' This is evidence of arrival, not yet proof of return/reload/multiplayer or all nine biomes.

## Design goal
Make the dimension identifiable as an ancient magical realm at first sight, through terrain, vegetation, lighting, atmospheric effects, ruins and skyline. Renaming biomes and adding fog alone are insufficient. Preserve existing portal safety and reliable return.

## Proposed identities for existing nine biome IDs (not implemented or finally approved)
- pyromancer_highlands: glowing fissures, fire-touched rock spires, ash and basalt.
- frozen_dominion: icy crystalline ridges, cold blue luminescence, eerie mist.
- storm_peaks: dramatic peaks, charged crystals, thunder-lit stone.
- radiant_lands: warm gold/white luminescence, sacred-looking vegetation and ruins.
- crimson_expanse: crimson earth, alien plant silhouettes and ancient ruins.
- arcane_plains: violet/cyan enchanted plants, stones, floating arcane fragments.
- astral_frontier: surreal Ender-inspired formations, astral crystals and fractured land.
- verdant_wilds: huge mystical trees, glowing fungi, giant roots.
- forbidden_wastes: warped eldritch forms, corrupted ground, unnerving glow.

## Prioritized implementation plan
1. Audit the exact current biome JSON, dimension/noise resources, surface rules, placed/configured features and gateway arrival builder in the active branch. Do not assume prototype assets already provide magical terrain.
2. Build one playable visual vertical slice: improve the actual arrival region into a magical sanctuary with rune-inlaid stone, arch or crystal silhouettes, clear navigable safe landing and a distinctive landmark visible nearby.
3. Add genuinely non-vanilla ground/vegetation/geological features to a chosen biome, then distinct features across all nine. Favor coherent palettes and silhouettes over particle overload.
4. Add biome-aware fog/sky/water colors, ambient audio and optional particles, with correct Forge client/server boundaries and shader compatibility.
5. Test *new chunks in a fresh test world* before considering existing saves: existing generated chunks will not be repainted by biome JSON changes.
6. Capture player-level and aerial screenshots for every biome, with and without shaders; verify performance, portal activation/return, restart persistence and multiplayer.

## Scope and safeguards
No unrelated rewrite of runestone art; retain approved Test 10.5 blocks and ongoing glyph-circle polish. Keep registered IDs, existing world saves, safe return and existing build records. Do not say this visual update is built or tested just because it was documented. Trials, chapel/city, mobs and bosses remain subsequent phases.

## Open acceptance
Owner has confirmed dimension entry works. Visual identity is currently rejected. Explicit return/reload and full biome visual verification still pending.