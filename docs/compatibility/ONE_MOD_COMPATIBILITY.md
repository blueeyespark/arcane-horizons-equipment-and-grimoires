# One Arcane Horizons mod, six compatibility environments

All six packs test the same product: `school_equipment_complements`. They are not six mod forks.

The current 5.6.228-dev packaged candidates share 1177 byte-identical non-test files, including all 153 assets/data files. Exact archive hashes are verified before comparison.

Only the Iron dependency declaration and six native bridge/mixin classes differ between modern and historical candidates. Native-family-specific test fixtures are excluded from this gameplay parity comparison. No other non-test file differs or exists in only one candidate.

Two version-targeted artifacts currently exist because native Iron constructor and hook signatures changed. This report does not claim a single universal jar has been implemented. Both artifacts use the same mod ID, version, features and persistence code; install only the matching family in a pack.

## Reusing compatibility data

`IRON_ADDON_KNOWLEDGE.json` records actual addon IDs, exact releases and hashes, author-source locations, dependency declarations, missing API symbols, asset findings and startup evidence. Research stays separate from runtime support claims.

Use this evidence to improve dynamic school discovery, indirect-cast mastery attribution, spellbook/Curios bridges, orb and learning-rule preservation, equipment comparison, acquisition routes and diagnostics. New tests and fixes belong in the shared product; only native-signature differences belong in family bridges.

The six-pack trial queue remains in `build/addon-discovery-2026-11-12/SIX_PACK_ROTATION.json`. `ROTATION_RESULTS.json` records completed trials. Gameplay, save migration, dedicated-server and multiplayer acceptance are separate from reaching a title screen.
