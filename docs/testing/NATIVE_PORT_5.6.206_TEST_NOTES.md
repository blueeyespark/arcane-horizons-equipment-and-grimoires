# Native-family test build 5.6.206-dev

This candidate closes the historical full-mod compile and native upgrade-operation gap. It is not a certificate for every installed addon combination.

- Packs 1-4 use the modern Iron adapter artifact.
- Packs 5-6 use the separate iron34 adapter artifact.
- Never install both artifacts together, or substitute the modern artifact into historical Iron.
- Native orb definitions, IDs, reagent templates, operations and signed strengths remain owned by Iron/addons. AH views never enter their registry.
- Native writes are staged and checked for exact investment before committing. Invalid saved investment cannot become fresh capacity.
- The actual anvil, commission writer and effective attribute caps are tested; inspecting/capping attributes does not rewrite saved investment.
- Historical Oakskin uses its real damage-stage event; modern Iron retains its hurt-stage hook.

The runner records source hashes and requires the exact completed GameTest count. A successful Gradle exit without tests is rejected. Pack 1 is a curated addon fixture, packs 2-4 core portability fixtures, and packs 5-6 historical full-mod native-family fixtures. Full client, multiplayer and installed-addon gameplay remain separate acceptance work.

Known addon version-chain findings remain recorded in SIX_PACK_CURRENT_STATUS.md and the six-pack addon native API audit. In particular, Travel Optics 7.1.0 plus installed Elemental Synergies was rejected by an actual startup test; this candidate does not hide or override that failure.
