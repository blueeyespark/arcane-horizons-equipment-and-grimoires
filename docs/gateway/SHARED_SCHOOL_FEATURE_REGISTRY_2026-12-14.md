# Shared School Feature Registry — phase 1

Development branch: `feature/shared-school-feature-registry`, stacked on the chalk + Forgotten Realm work. This branch changes the **Arcane Horizons mod source** only; no VS Code-owned modpack files, published JARs, other addon archives or player worlds are changed.

## Why this exists
The owner's product-wide parity rule uses the Master Grimoire's separate per-school pages as the model for all general school mechanics. The Grimoire uses stable namespaced school IDs and school-aware views instead of treating Fire as a unique special-case. Our chalk and Gateway prototypes previously each carried duplicate nine-school arrays. That would make addon parity expensive and error-prone.

## Implemented now
- `school/SchoolFeatureRegistry.java`: one shared catalogue preserving the nine **legacy** `irons_spellbooks:<school>` school IDs, their order, chalk blockstate index values, and display labels. `legacySchool(int)`, `legacyIndex(ResourceLocation)` and `legacyPath(int)` preserve existing chalk blockstates and item NBT.
- The catalogue enumerates addon school IDs observed by the existing `IronSpellBridge.INSTANCE.schools()` registry census **and** the live `SchoolRegistry.REGISTRY` on either logical side (including client tooltips). Each addon identity is namespaced rather than guessed from a mod file name.
- School capabilities are explicit: legacy nine have existing chalk glyph and rune block coverage; newly discovered addon schools are marked `DISCOVERED_NOT_IMPLEMENTED`. No invented addon rune items, fictitious glyphs, incomplete block registrations, or claim of 25 ready-to-use chalk glyphs.
- `ArcaneChalkItem` now uses the shared immutable mapping instead of its own array. It discloses pending addon schools in its tooltip.
- `GatewayRunestones` uses the shared legacy IDs to register the **same nine block and item resource locations**. Existing Gateway art, charge states and saved-world IDs are untouched.
- `ArcaneHorizons` reports discovered school coverage and the number of incomplete addon integrations at server startup.
- `tools/check_school_feature_registry.py` checks the stable legacy mapping, absence of the chalk duplicate array, Gateway source mapping and runtime registry discovery path. CI runs it before Java 17 build/Forge Gateway tests.

## Remaining work — do not misstate as implemented
The present `ChalkMarkBlock.SCHOOL` range remains 0–8, because changing that vanilla blockstate property could corrupt existing saves and require hundreds of assets. Full addon-school chalk placement requires a **new namespaced persistent inscription representation** (e.g. block entity + stable codec or palette mapping) plus specific fallback/unique art, client models, search/selection UI and multiplayer tests.

Likewise, the original nine rune blocks remain the only actual registered rune blocks. The Gateway Nine convergence ceremony is intentionally lore-specific; generic future rune and ritual families must use this catalogue and test all supported schools. An observed Iron school is **discovered**, not automatically chalk-enabled, ritual-enabled or released.

## Test and acceptance boundaries
Validate Java 17 compilation, existing Gateway GameTests, resource integrity checks, and standalone checks. Then test chalk school cycling and tooltip, legacy block save/reload, registered school enumeration on a complete server, absent-addon startup, and real client rendering/placement. School census figures in the separate pack were 25 registry schools/445 spells when last reviewed but must not be hardcoded as constants or equated with 25 accepted addon integrations.
