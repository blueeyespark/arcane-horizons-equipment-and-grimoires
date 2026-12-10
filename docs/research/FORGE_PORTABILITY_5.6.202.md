# Shared native orb-definition reader

The live orb benchmark now consumes detached native metadata through `NativeOrbDefinitions`. Modern Iron exposes a datapack registry with holder-based attributes and double amounts; historical Iron 3.4 exposes a Java registry with direct attributes and float amounts. The adapter preserves the actual native ID, registered attribute ID, signed amount and modifier operation. Legacy float values are promoted without decimal rounding.

Snapshots are immutable and sorted. Missing modern registry access yields empty evidence, never a compatibility-cache fallback. Legacy keys must match the registered object's own native ID. Unregistered attributes, foreign objects, unbound holders, nonfinite amounts and invalid operations are excluded with explicit rejected IDs; one unsafe definition does not suppress valid entries. The reader does not mutate native registries, templates, item data or compatibility caches.

`AdaptiveBalanceProfile.refreshOrbProfile` uses the same reader for its live-registry benchmark. Existing ceilings and category calculations remain in place. This is a step toward historical portability, not a claim that the complete mod loads on Iron 3.4: other modern-only APIs and mixin targets still require adaptation.

Release verification requires fresh source-matched modern fixtures (26 native integration tests per core target and 1,832 tests in the primary content fixture), plus fresh eleven-test isolated backends on Iron 3.4.0/Forge 47.2.20 and Iron 3.4.0.11/Forge 47.4.0. Modern exact-value checks include installed addon definitions; isolation tests verify nonfinite metadata cannot hide a valid modifier. Historical tests compare every real native modifier and reject a deliberately mismatched registry key without modifying valid registrations.

The previous reagent and optional crypt-reward fixes remain covered. Full mod minimum stays Iron 3.15.0. Third-party jars are unchanged. Full-pack client gameplay/rendering and multiplayer acceptance remain pending. Protocol 88, storage schema 3, artwork and storage UI are unchanged.

## Verified November 6, 2026

| Iron | Forge | Fixture | Required tests passed |
| --- | --- | --- | --- |
| 3.15.0 | 47.4.0 | Native integration | 26/26 |
| 3.15.2 | 47.4.0 | Native integration | 26/26 |
| 3.15.6 / IronsLib 1.1.0 | 47.4.0 | Native integration | 26/26 |
| 3.16.3 / IronsLib 2.2.0 | 47.4.10 | Curated addon content | 1,832/1,832 |
| 3.16.3 / IronsLib 2.2.0 | 47.4.28 | Native integration | 26/26 |
| 3.4.0 | 47.2.20 | Isolated shared backend only | 11/11 |
| 3.4.0.11 | 47.4.0 | Isolated shared backend only | 11/11 |

All modern results match product source hash `b9809bf911da942bc4addf847b160eda21e6c6d7f58d6727810f1b5ee0301d54`; both historical results match backend fingerprint `0aeb1edfffb7481d1985e763aebfc2f3ff02138fbd9e9f81db126c393f7350fb`. The primary fixture reports 37 registered orb types. These server fixtures do not certify every spell effect or the complete client packs.
