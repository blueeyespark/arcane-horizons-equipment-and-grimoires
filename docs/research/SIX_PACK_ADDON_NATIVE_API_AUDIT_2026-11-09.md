# Six-pack addon native API review — November 9, 2026

This is a bytecode and metadata review, not a claim that all six packs work in game. The full Arcane Horizons Iron 3.4 upgrade port remains unfinished. Existing installed 5.6.203 jars have not been replaced by this work.

## What was checked

All 2,033 active physical jars across the six profiles were inventoried, with declared nested dependencies included in the metadata review. Each top-level Iron consumer's symbolic native class and method references were compared with its profile's actual Iron jar. Constructor resolution does not inherit constructors. Calls whose superclass lies outside Iron remain unresolved rather than being rejected by guesswork. Optional integrations, Mixins and unused references can affect whether a flagged path executes; live reproduction is still needed.

| Pack | Forge | Iron | Physical jars | Iron API consumer archives | Archives with review findings | Declared orb JSON definitions |
| --- | --- | --- | ---: | ---: | ---: | ---: |
| Magic Play Test | 47.4.10 | 3.16.3 | 408 | 172 | 4 | 83 |
| Magic Play Test 2 | 47.4.28 | 3.16.3 | 408 | 172 | 4 | 83 |
| Magic Play Test 3 | 47.4.0 | 3.15.6 | 353 | 118 | 6 | 44 |
| Magic Play Test 4 | 47.4.0 | 3.15.0 | 339 | 105 | 13 | 44 |
| Magic Play Test 5 | 47.4.0 | 3.4.0.11 | 273 | 39 | 0 | 0 |
| Magic Play Test 6 | 47.2.20 | 3.4.0 | 252 | 32 | 0 | 0 |

Consumer archives include diagnostics/integrations and Arcane Horizons itself, not only spell-content addons. Zero datapack orb JSON in Iron 3.4 is expected: that API family uses Java registrations. It does not mean those packs have no orbs. All discovered orb-definition JSON parsed successfully; registry activation and recipes are separate runtime checks.

No declared version conflicts were found. Nested dependency selection remains unresolved in the metadata-only pass (130/130/94/89/61/57 dependency checks respectively). Multiple packaged library candidates are not automatically duplicate active mods; Forge must negotiate them. Do not delete nested jars or interpret these counts as confirmed failures.

## Concrete native differences

Fourteen distinct installed addon artifacts have review findings in at least one profile:

| Installed artifact | Recorded difference | Native API fit from this limited check |
| --- | --- | --- |
| ADV's Spell Arts 1.0.0 | `ClientboundParticleShockwave` missing on modern Iron | Referenced class exists on 3.4 |
| IAS Spellbooks 1.1.0 | Historical summon-goal constructor descriptors absent on modern Iron | Native calls match 3.4; its declared minimum is 3.4.0.10, so pack 6's 3.4.0 is insufficient |
| Power of the Void 0.3.4-BETA | Historical shockwave packet referenced by three spells | Referenced class exists on 3.4 |
| Travel Optics 6.3.0 | `DeadKingAnimatedWarlockAttackGoal` absent on 3.16.3 | Referenced native surface matches 3.15 |
| Aether Chronicles 1.0.1 | New `InkItem` constructor absent on 3.15 | Recorded constructor exists on 3.16.3 |
| Beyond Legendary 1.2.2 | Same new ink constructor | Recorded constructor exists on 3.16.3 |
| Iron Ponder 1.0.3 | New particle and other API references | Referenced surface matches 3.16.3 |
| CC Core SNG 3.0.7 | `AnimationHelper` missing on 3.15.0 | Referenced surface matches 3.15.6/3.16.3 |
| DNMMod 1.1.2 | `SwirlingParticleOptions` absent on 3.15.0 | Referenced surface matches 3.15.6/3.16.3 |
| Esoteric Spells 1.3.71 | Same newer particle reference | Referenced surface matches 3.15.6/3.16.3 |
| Icy Iron Spell 1.0.1 | `RaycastBuilder` absent on 3.15.0 | Referenced surface matches 3.15.6/3.16.3 |
| Interlace Spellweaves 0.3.7 | Same raycast API reference | Referenced surface matches 3.15.6/3.16.3 |
| Legendary Spellbooks 0.4.1 | New `SpinAttackType` constructor | Recorded constructor exists on 3.15.6/3.16.3 |
| Spell Actionbar 1.1.7 | `ExtendedKeyMapping` absent on 3.15.0 | Referenced surface matches 3.15.6/3.16.3 |

These are routing/reproduction candidates, not approved replacement versions. Preserve a copy and check all dependency ranges, native rules, world migration, addons' own optional integrations and full startup before changing a pack. Generic dummy classes or swallowed spell execution exceptions would conceal the incompatibility and are not repairs.

## Implemented diagnostics

`AddonNativeApiDiagnostics` checks 20 deduplicated, exact addon-version reference contracts using native class resources. It never loads or initializes an optional addon's classes. Missing symbols appear in the startup log and `/arcane_horizons compatibility audit`; successful probes do not upgrade support status to gameplay-certified. Absent addons and different addon versions are skipped. Existing registry discovery remains dynamic, including providers without a hardcoded catalog entry such as Power of the Void.

Checks preserve spell, school, loot, resource and progression ownership. They do not remove spells, grant unlocks, invent orb attributes, patch third-party classes or alter normal villagers.

## Evidence and reproduction

- `python tools/audit_six_pack_addon_linkage.py`: physical inventory, Maven ranges and native references; reports in `build/six-pack-addon-linkage/`.
- `python tools/build_addon_routing_review.py`: cross-version review of the flagged artifacts, not a runtime certificate.
- `python tools/audit_addon_registry_assets.py`: declared orb-definition JSON; native Java registrations require runtime inspection.
- `python -m unittest discover -s tools -p test_addon_linkage_audit.py`: inheritance, constructors, cycles and malformed-bytecode safeguards.
- Curated content regression: 1,845/1,845 passed on Forge 47.4.10 / Iron 3.16.3. Iron 3.15.0, 3.15.2, 3.15.6 and Forge 47.4.28 / Iron 3.16.3 each pass 39/39 portability tests. Source-matched record: `build/addon-linkage-progress.json`.

## Primary-source refresh

The public project pages were rechecked for relevant content and progression scope. They are discovery references, not evidence for a specific jar's binary compatibility: [Esoteric Spells](https://www.curseforge.com/minecraft/mc-mods/es-esoteric-spells-irons-spells-addon), [Iron's Spells Restrictions](https://www.curseforge.com/minecraft/mc-mods/irons-spells-n-spellbooks-restrictions), and [Iron's Spell's Enchantments](https://www.curseforge.com/minecraft/mc-mods/irons-spells-enchantments-irons-spells-addon).

The publisher's [Travel Optics 7.1.0 Forge 1.20.1 release](https://www.curseforge.com/minecraft/mc-mods/to-tweaks-irons-spells/files/9410896) was downloaded into `build/addon-candidates/` for isolated inspection. Native metadata requires Iron 3.16.2+ and GTBC SpellLib 2.2.0+. Its recorded native references have zero findings against installed Iron 3.16.3; the simulated replacement introduces no declared dependency conflicts in pack 1. It does reference a newer boss-goal path absent on Iron 3.15.6, so it must not replace the 6.3.0 line in historical-modern packs. This remains a candidate, with its isolated fixture result tracked separately; no active jar has been substituted.

Simply removing Travel Optics from packs 1/2 would break mandatory dependencies from Armor of Remnants, Cataclysm Magic Compat, Pandace Ratlantean and Spellranks. Removing Spell Actionbar from pack 4 would break Spell Codex's declared requirement. This is why the review does not blindly disable every flagged file.

## Candidate runtime rejection and cross-addon follow-up

The full 7.1.0 candidate fixture failed before running tests: Elemental Synergies `1.0.4-free-trial-edition-without-cs` calls `com.gametechbc.traveloptics.api.init.TravelopticsAttributes`, which the candidate moved to `com.gametechbc.traveloptics.init.TravelopticsAttributes`. Forge logged a registry/common-setup failure, despite Gradle returning exit code zero. The runner correctly required completed tests and recorded failure. Evidence: `build/addon-candidate-runs/traveloptics-7.1.0-1794287137634370700/RESULT.json`.

An isolation run without the conflicting Synergies addon started the server and reached the tests. It failed the content acceptance assertion that explicitly requires Synergies equipment, as expected for that excluded addon. That result is retained at `build/addon-candidate-runs/traveloptics-7.1.0-1794287288904856600/RESULT.json`; it is not a passing full-content certificate. A separately labelled base-suite fixture excludes the four content-batch tests requiring the omitted addon, while retaining all base regression tests. It does not establish Synergies compatibility.

That separately scoped base-suite run passed **1,841/1,841** required tests. Debug logging confirms the 7.1.0 candidate jar was selected. Evidence: `build/addon-candidate-runs/traveloptics-7.1.0-1794287452983886300/RESULT.json`. The report explicitly records the excluded Synergies version and `school_equipment_content` test namespace. Candidate SHA-256: `ad28dcdade811b2d040931887cafb3581448803d5d90124384fcf5b27b064465`. Both failed broader runs remain in the progress record alongside this narrower passing run.

The reusable reference checker now also accepts an addon namespace. `python tools/audit_traveloptics_consumers.py` reviewed eight installed consumers of Travel Optics against the candidate. Five artifacts have review findings: Armor of Remnants 1.0.6, Bielgg Spells 1.5 patchwork, DNMMod 1.1.2, Elemental Synergies 1.0.4 and Rats and Magic 1.0.7. Only Synergies' startup failure was reproduced here; the other paths remain static findings. This blocks a blanket pack upgrade to Travel Optics 7.1.0 even though its own native Iron references match.

## November 10 follow-up

The publisher [Elemental Synergies file list](https://www.curseforge.com/minecraft/mc-mods/elemental-synergies/files/all?page=1&pageSize=20&showAlphaFiles=hide) was rechecked. Its displayed Forge 1.20.1 releases still top out at the 1.0.4 Watered Down variants; the later 1.1.x releases are labelled NeoForge 1.21.1. They are not replacement candidates for these Forge 1.20.1 packs. The known 7.1.0 Travel Optics/Synergies startup conflict therefore remains unresolved by this publisher-version check.

A fresh physical census confirms all six pack manifests still match their installed jars (408, 408, 353, 339, 273, 252 respectively; no additions, removals or changed hashes). This preserves the relevance of the earlier reference findings. Current full-mod native-family port evidence is tracked separately in `build/six-pack-native-port-progress.json`; it must not be substituted for a full installed-addon startup certificate.
