# Native school metadata and rules

`NativeSchoolDefinitions` observes every installed native school registration, including unfamiliar addon namespaces. It preserves the registered ID and the school's own native ID separately. Aliases are descriptive evidence, not a reason to rename or mutate registrations. Actual registered power/resistance attribute IDs come from native metadata rather than constructing names such as `<school>_spell_power`.

The adapter handles historical LazyOptional-backed attributes and modern Supplier-backed attributes. It records focus tags, damage type IDs, exposed requiresLearning/allowLooting flags and unresolved fields. A broken attribute supplier leaves the rest of that school's evidence available. Missing historical flags stay unknown: they do not become inferred permissions or restrictions. Live damage-type lookup gaps are visible without deleting a native school.

The existing bridge stores immutable school metadata on refresh. Startup diagnostics now inspect all native schools instead of guessing names for Wind/Travel Optics only. `/arcane_horizons compatibility schools <school_id>` exposes the actual evidence under the existing Relic Ledger/Index command access check. Native casting hooks, player learning, config restrictions, reagents and conditional addon rules remain authoritative; declared metadata is not a universal simulator of foreign code.

The exact same two school checks compile and run against both Iron API families. They verify complete native school registration snapshots, unusual attribute names, registry/native aliases, immutable results, explicit historical unknowns and preservation of readable fields when another supplier throws. Modern content fixtures also exercise the real installed addon registrations.

All six installed compatibility profiles were rescanned before this build: 408, 408, 353, 339, 273 and 252 active jars. Their filenames and SHA-256 hashes matched the previous release manifests. The report inventories direct native Iron dependency declarations; it does not certify arbitrary addon combinations or nested-library negotiation.

The release requires fresh source-matched 1,834-test primary content evidence, four additional 28-test native integration fixtures, and 13-test historical backend evidence on each Iron 3.4 release. Full mod minimum remains Iron 3.15.0. Remaining modern-only APIs/mixin targets still prevent full historical support. Full-pack client gameplay, actual conditional spell effects and multiplayer acceptance remain pending. Artwork/storage UI, protocol 88 and schema 3 are preserved.

## Verified November 9, 2026

| Iron | Forge | Scope | Required tests passed |
| --- | --- | --- | --- |
| 3.15.0 | 47.4.0 | Native integration | 28/28 |
| 3.15.2 | 47.4.0 | Native integration | 28/28 |
| 3.15.6 / IronsLib 1.1.0 | 47.4.0 | Native integration | 28/28 |
| 3.16.3 / IronsLib 2.2.0 | 47.4.10 | Curated addon content | 1,834/1,834 |
| 3.16.3 / IronsLib 2.2.0 | 47.4.28 | Native integration | 28/28 |
| 3.4.0 | 47.2.20 | Isolated shared backend only | 13/13 |
| 3.4.0.11 | 47.4.0 | Isolated shared backend only | 13/13 |

Modern source hash: `02727085fcd1587de16c65259f13bc389e15447f2e2dec704ea7db707ca170f4`. Historical backend fingerprint: `ef45df43469dfff9e3d7aa1e4026d94b2b4470e5c6f48e00706488d91f1313c1`. The primary addon fixture observed 31 registered native school definitions at startup without unresolved metadata warnings. The bridge can additionally expose native aliases/spell-reported school identities; those are not fabricated extra native registrations.
