# 5.6.195: native containers and additional magic content

The shared native reader no longer links modern-only SpellSlot. The writer selects Iron's real mutable legacy or modern immutable API. It stages on a copy, retains exact spell IDs/levels/locks and unrelated metadata, rejects stale destination changes and commits once. Grimoire loadout sanitation happens before staging, so cleanup is retained.

The isolated historical probe loads only three shared backend classes and diagnostic tests, with native Iron 3.4.0, Forge 47.2.20, Curios 5.14.1, GeckoLib 4.8.4, playerAnimator and Caelus. Its five completed tests exercise every enabled native spell level at slot nine, locks, metadata/count preservation, abandoned writes, clearing, writer reuse and stale-write rejection. This is NOT full-mod certification on Iron 3.4.x. Legacy orb, equipment and other APIs still require a backport. The full mod minimum remains Iron 3.15.0.

Fresh source-hashed core/current-content test results are in VALIDATION.json. Core fixtures do not certify arbitrary optional addons. The content fixture adds Geomancy Plus 2.0.0, Ashen Grimoire 0.3.1, Hazen watered-down 1.1.2, Elemental Synergies without-CS 1.0.4 and their native dependencies. The first attempt failed on an undeclared Familiars Lib reference during Elemental Synergies common setup; this was correctly marked failed despite Gradle exit zero. The subsequent fixture uses installed Familiars Lib 1.9. No foreign metadata was changed.

content-195-coverage.json retains native spell/school/orb identities. New checks cover registry presence, every-level imports, exact native loadout materialization and synthetic mastery recording, plus equipment policy honesty. Actual native casts, occult pacts/rituals, terrain effects, school echoes and conditional equipment/set bonuses still require provider-specific gameplay acceptance; they are not invented or certified by a catalog entry.

The expanded fixture still excludes Specs, Icy, Echo and Void Manifestations for the previously documented dedicated-server issues. Full-pack duplicate/missing/version conflicts remain independent. Full client, rendering, multiplayer and live effect acceptance is pending. Artwork, storage layout, protocol 88 and storage schema 3 remain unchanged.

The read-only Forge grouping report recommends targets for the five new empty packs; no Forge settings, foreign addon versions or player saves were changed.

The expanded item audit exposed Occultism dictionary capability inspection initializing item tags. Buyback quoting now inspects copies so opening valuation does not alter owned item data. The modern missing-container test also now accepts the native null representation instead of dereferencing it; stale-write rejection remains required.

On November 5, the corrected Forge 47.4.10 / Iron 3.16.3 expanded content fixture completed all 1,812 required tests with unchanged source. Its native registry contains 502 enabled spells across 21 spell namespaces, 32 schools and 37 orb types. These registry and synthetic transaction checks do not replace actual addon spell-effect or multiplayer acceptance. See PLAYTEST_EXPANSION.md for proposed additional test-pack assignments and per-build coverage rules.
