# Native installed-upgrade evidence

`NativeUpgradeEntries` reads decoded Iron upgrade data through the native API family present at runtime. Modern Iron provides a holder-keyed upgrades map; Iron 3.4 provides its original UpgradeType-keyed map. The reader contains no direct references to the modern-only upgrade classes.

The output is a sorted, detached immutable list of exact registered definition IDs and positive counts. Different definitions remain distinct even when they affect one attribute. The reader rejects foreign data objects, negative or non-integer counts, more than 256 definitions, duplicate resolved IDs, total integer overflow, and definitions absent from the authoritative installed registry. It never normalizes items, repairs foreign caches, awards upgrades, or guesses IDs from item names.

Relic Appraisal uses the reader after EquipmentPlanning's existing serialized-input validation and native decoding. Unresolved evidence follows the existing unavailable path rather than claiming no upgrades. Appraisal retains its separate bounds for display text and retained provenance.

Modern tests exercise every loaded native/addon orb definition, detached immutable results, foreign data rejection and missing-registry behavior. Historical backend tests apply each real registered native orb twice through the original native API and verify exact counts and unchanged serialized item data during inspection.

This is one further backport step, not full Iron 3.4 support. The modern full mod still requires Iron 3.15.0 or newer. Other equipment, application and mixin paths require further adaptation before changing that minimum. Packs 5 and 6 intentionally do not contain the full mod.

Protocol 88, storage schema 3, artwork and storage UI are unchanged. Isolated fixtures and manifest integrity do not certify complete client packs, native spell effects or multiplayer; those live checks remain pending.
