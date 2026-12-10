# Preserve unresolved anvil investment

Orb recipes now validate a copy of the base item's saved upgrade data at the start of native Arcane Anvil result creation, before a native decoder can discard an unknown definition or coerce malformed counts. The guard applies to native orb components and compatibility-resolved orb reagents. Other native anvil operations retain their original path.

Malformed roots/maps, negative or non-integer counts, total overflow, more than 256 definitions, and removed native/addon definitions cancel the orb preview. The guard clears output, preserves both inputs, and prevents the compatibility fallback from rebuilding a partial investment. Its rejection flag resets on each preview so replacing the base with a valid item restores normal output.

Four real-menu regressions cover six malformed encodings, a mixed live/removed investment, invalid-to-valid replacement in one menu, and valid investment with Iron's compatibility cache cleared. Existing registry-wide anvil tests continue exercising actual native/addon orb results. No foreign cache is repaired or filled by these checks in production.

Fresh source-matched verification passed: 1,827 required tests in the content fixture on Forge 47.4.10 / Iron 3.16.3; 1,823 in the different expanded fixture on Forge 47.4.28 / Iron 3.16.3; and six core portability tests on Forge 47.4.0 / Iron 3.15.0. The fixtures are curated subsets with documented exclusions, not certification of the complete client profiles.

These are modern supported-version anvil protections. Full mod minimum remains Iron 3.15.0. The historical shared backend remains unchanged; its isolated checks are not full historical mod support. Protocol 88, storage schema 3, artwork and storage UI remain unchanged. Client-pack gameplay and multiplayer acceptance remain pending.
