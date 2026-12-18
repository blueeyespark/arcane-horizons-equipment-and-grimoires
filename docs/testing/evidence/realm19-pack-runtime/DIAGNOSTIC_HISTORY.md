# Realm 19: expanded New Magic pack runtime integration

Status: candidate under full-pack testing. No completed gameplay acceptance yet.

Source base: latest fetched experimental `625c6e5acfdd305ca738497aae8112bda53c1fca`. Candidate `5.1.0-realm.19-dev`. Installed Realm 18 remains the rollback reference. All five physical Master Grimoire model/icon/texture assets are byte-identical; newer experimental source's documented Wind/chalk work is retained. Foreign archives are unmodified.

## Shared repairs

- Runic Skills 2.4.8 / Unholyhexcraft 1.2.7: compose the inspected creative-stack constant modifiers with MixinExtras. Preserve both original handler bodies and inventory/count serialization hooks. Runic's real slot-capacity check runs last so the packet limit cannot multiply an already enlarged slot limit. Exact instruction fingerprints/signatures reject changed inputs. Native inventory and creative-packet gameplay checks remain required.
- Casting: extend our existing operation adapters for Tempo Not Time, Magic Team, WS Effect Lib, Star Guardians, Bielgg Spells, Stormbringer, Forgotten Legends and Apprentice Codex. Preserve original handler policies, including intentionally replaced/suppressed operations. Zero-fallback handlers explicitly declare invocation kind. Cross-addon precedence and spell-cost behavior require gameplay acceptance.
- Atlas Additions 1.3: when Iron lacks SimpleAttributeCurio, adapt the inspected superclass/constructor references to our LegacyAttributeCurio on Iron's retained CurioBaseItem. Preserve the provided attribute, modifier UUID, amount, operation and Atlas tooltip. No replacement classes are placed in Iron's namespace.
- Eclipse Arcana 1.8.0: with the checksum-reviewed Apoli renderer, shift four tint arguments to account for its explicit model receiver. Companion-absent behavior remains identical.
- SafeFall 0.0.1: with checksum-reviewed Iron 3.16.4 Starfall, replace the obsolete four-argument overwrite with a tag-only spawn-argument adapter on the native five-argument method. Iron retains aim, trajectory, damage, radius, spawn and sound. SafeFall's protection tag is added before spawn. Older/unreviewed APIs keep the original path.
- Candidate pack uses official Small Ships 2.0.2 instead of the old beta, removing its camera-constant collision with Modular Golems.

## Evidence and boundaries

`tools/check_pack_runtime_adapters.py` runs Forge's real sandbox on original addon classes and records archive hashes. **30 native script runs and one separate discovery-index algorithm fixture pass**: 19 casting/input/HUD classes and nine focused fixtures for stack limits, native APIs, coral projectiles, namespace mappings, ink constructors, mana overlays, raid registration, scroll-forge filters and unknown-school catalog snapshots. Fixtures check relevant original policy preservation, frames, idempotence and unsupported-input controls. Native class checks are separate from full client/gameplay acceptance.

Gradle `check build` passed. Book layout validation and Gateway resources pass (nine reviewed biomes, 853 pinned assets). These are separate from client acceptance.

The full-pack client cleared the original stack-limit failure, followed by the first Atlas/rendering/casting/camera failures. Its next attempt exposed SafeFall and continuous-casting collisions; the current candidate includes their fixes. Final client/gameplay status will be appended after testing.

The older 365-jar installed snapshot and draft actual-jar release remain historical inputs. The final handoff must include source, exact candidate/installed hashes, actual jar assets and unresolved work. DragonMineZ and its two mandatory addons, Artu's Arcana and Touhou remain inactive per owner decisions. Spell Recycling is owner-rejected. Keep Epic Fight and Better Combat.


## Further registry-stage repairs

After constructor acceptance, the client exposed stale TravelOptics attributes/school packages in Elemental Synergies, Gaia Spells and an optional Bielgg integration, plus SBFC's old Iron explosion-particle packet class. The shared adapter now maps these seven exact caller classes to the installed native registry and packet classes, including nested injection annotation targets. It is conditional on the reviewed native APIs and preserves caller instructions and packet constructor arguments.

The complete suite now has **21 native Forge script runs**: 17 casting/input/focus classes, one stack fixture, one five-class pack-API fixture, one four-color projectile fixture, and one seven-caller namespace fixture. Original archive SHA256 inputs and results are in `evidence/realm19-pack-runtime/ADAPTER_CHECKS.json`. The two siren adapters are also tested together in both orders, with identical output and verified frames (`CORAL_COMPOSITION.txt`).

Project-input validation passes: 689 JSON resources, three dependency profiles and portable paths. The dependency-manifest check passes. Current full-pack startup has reached registry setup; the next attempt includes the repaired namespace references. Installed profile still retains Realm 18 until candidate acceptance.


## Ink and overlay follow-up

The repaired registry namespaces eliminated the cascading missing-item failures. Moyan then exposed a missing legacy two-argument InkItem constructor. The shared bridge now delegates that overload to the native modern constructor with native material properties, retaining every existing method and the supplied rarity/fluid. It preserves the preceding forward adapter as well. Original Iron 3.16.4 and the reference pack's 3.16.3 inputs pass method preservation, frame checks, idempotence and unsupported-field rejection.

The next client attempt passed registry/common setup and reached GUI overlay registration. Recolor Tablet's four ModifyArg hooks conflicted with redirected GuiGraphics calls that expose the receiver as argument zero. The owned adapter retains the original policy methods and supplies four typed WrapOperation wrappers that preserve original argument positions. Its native class fixture checks original bodies, generated frames, idempotence and unsupported signatures. These changes bring the reproducible suite to 23 runs; final full-client/gameplay acceptance is still pending.

The tested Forge loader could not load the synthetic Args classes produced by the first GUI prototype. The candidate uses typed MixinExtras operation wrappers instead, matching the proven casting adapter mechanism. Original Recolor policy bodies are retained; no generated argument-array classes or client helper are needed.

The typed mana operation wrappers cleared the preceding GUI modifier/class-loader failures. Startup then exposed competing Tempo and Pathbound spell-bar list/index redirects. Both are composed; Pathbound intentionally keeps its global compact presentation (priority 900), while Tempo retains its independent casting/slot-management hooks. This is a presentation precedence rule, not an own-book gate. The suite includes both original spell-bar classes.


## Raid and scroll-forge composition

The full client confirmed Monster Spellbooks' three original raid mobs register through Forge's native enum API at distinct ordinals 5, 6 and 7. The adapter replaces the mixin's mutable enum backing-array manipulation, preserving the original entity types, public registration fields and wave counts. Original-jar checks cover the guarded transformation, frames and idempotence.

The next client attempt reached sided setup and exposed Fortune Spells and Moyan competing for Stream.toList in ScrollForgeScreen. Both policies are filters: the adapter preserves their instructions, supplies each the preceding collected result as a stream, and composes their intersection through ModifyExpressionValue. Neither policy is disabled. Original-class tests check both policy bodies, frames, idempotence and rejection of unsupported signatures. A new full-client attempt is in progress; no gameplay pass is claimed.


A complete scan found four scroll-forge collection hooks. Forgotten Legends' Guardian focus and Spell Research's report focus are now included in the same adapter. Report and Guardian spell providers run before Fortune/Moyan restrictions. Native school foci are retained alongside report detection, and the report list replaces the native list only when a report with spells is present. All four original policy method bodies remain; generated wrappers provide the composition. Their native fixture passes. Full-client acceptance remains pending.


## First world-creation check

The complete client reached TitleScreen with all 365 jars; selecting world creation then failed on Elven Realms 1.0.0's three jigsaw structures, each missing the required spawn_overrides setting. A scan of every installed jigsaw structure found exactly those three affected resources. The owned ElvenStructureCompatibility built-in resource layer adds an empty spawn_overrides object to the original JSON only when absent, preserving every existing field and reference. It is conditional on the addon and does nothing when upstream fixes the files. The addon jar is unchanged. Retest is in progress.

Remaining warning: YSM 2.6.5 declares Epic Fight incompatible. This warning has not been suppressed; reaching the menu is not evidence that player-model/combat rendering works. There are also nonfatal optional recipe, model/animation and compatibility warnings to review after world acceptance.


## First integrated-server startup

The Elven repair passed native world-registry loading: CreateWorldScreen opened and an isolated new world began server startup. SigilCast 1.1.3 then crashed in SpellCatalog.rebuild because its schoolOf helper deliberately returns null for addon school IDs outside its own enum, while Map.copyOf rejects null values. The owned adapter changes only the schoolById snapshot call to an immutable detached map that retains null values. All spell IDs, registry filtering, tier maps, codex, chant generation and original classification behavior remain unchanged. Distinct addon IDs are retained, not aliased to a core school. SigilCast-specific school bonuses for schools outside its enum remain unsupported; Arcane Horizons' school pages retain their separate native IDs. The original-class fixture verifies the one-call change, original instruction equivalence, frames, idempotence and immutable snapshot behavior with two distinct unknown-school IDs. A further client/world test is in progress.


## Current acceptance: world startup blocked by SigilCast capacity

The school-snapshot adapter passed the next native server-start attempt. SigilCast then throws `Rune library exhausted for COMMON: 683 spells, 189 shapes` in RuneCodex.of. Its original code requires a unique native shape for every spell in each tier and explicitly rejects overflow. No spells have been dropped, no duplicate glyphs assigned, and no whole-addon startup hook suppressed. A safe expansion needs native drawing/recognition and uniqueness tests; limiting SigilCast bindings changes feature coverage. The owner has been asked which approach to take. The candidate remains draft and **fresh-world acceptance has not passed**. Actual New Magic retains Realm 18; the guarded installer rejects this incomplete playcheck.

The GitHub handoff includes all 365 actual candidate jar archives and the standalone Realm 19 artifact, with server SHA256 verification. It is a diagnostic development handoff, not an accepted playable pack. `modpack/new-magic/snapshots/2026-12-17-realm19/playcheck.json` records the exact artifact and remaining checks.


## Owner-approved native rune-capacity expansion

The owner chose to expand the rune library and retain every spell. SigilRuneCapacity appends native RuneGlyph/Stroke objects through the addon's own factories, obeys every native tier's stroke range and reuses its original global shape-similarity rejection. Existing glyph IDs, geometry and packed IDs remain unchanged. Every growth round appends one glyph to each native tier in stable order, so staged versus direct catalog rebuilds retain identical ID prefixes. No spells, tiers or school identities are discarded or merged. The 16-bit native index boundary is enforced. The shared RuneCodex hook supplies capacity before the original allocation algorithm; the original one-to-one allocation and rejection checks remain.

The first native functional run passed 5,000 assignments (1,000 per tier), original glyph preservation, unique shape/ID checks, native packing round trips, deterministic staged/direct rebuilds and 25 full-tier gesture-recognition samples. Exhaustive recognition of all 5,000 glyphs plus perturbed sample drawings is now running. Full client/world retesting of the expanded candidate is also in progress. The preceding capacity blocker and unaccepted snapshots remain historical evidence. No fresh-world pass is claimed yet.


## Exhaustive rune acceptance and discovery-scan performance

All 5,000 native glyph-recognition checks passed (1,000 assignments in each native tier), along with 25 perturbed drawing samples, immutable original glyph IDs/shapes, native packed-ID round trips, shape/ID uniqueness and staged/direct rebuild parity. These are native template-recognition tests, not a human drawing or multiplayer acceptance claim. Original SigilCast allocation still depends on the active spell roster; preserving glyph geometry does not establish migration of prepared spell bindings across different mod lists.

The expanded full pack passed SigilCast's prior blocker and compiled its actual 2,512 enabled spells: Common 683, Uncommon 343, Rare 541, Epic 401, Legendary 544. World loading then spent many minutes in MineColonies 1.1.1318's temporary creative-discovery HashSet comparing scroll variants with item-only hashes. The owned adapter changes only that local seen-set constructor. Its indexed set retains native equals checks; unknown/wildcard modes use full matching, and registered CheckedNbtKey items avoid full-NBT hashing to preserve partial-tag semantics. Native discovery limits, creative-tab classification and global ItemStorage matching are unchanged.

The original-class constructor transform passes frame, idempotence, exact-policy preservation and unknown-layout checks. A separate generic algorithm fixture retains/deduplicates 50,000 tagged variants with 50,000 comparisons and covers checked-tag, wildcard, mutation and iteration cases. The complete reproducible script suite passes **29 original-archive Forge runs plus this separate algorithm fixture**. Full client/world acceptance of the performance adapter is in progress.


## December 18: player login, quest sync and avatar rendering

The previous world attempt completed MineColonies discovery (31,593 items, 1,074 compostables, 170 flowers), then rejected login because FTB Quests' sync exceeded vanilla's 1 MiB custom-payload limit. The shared repair registers Architectury's native splitter for only `ftbquests:sync_quests`, preserves FTB's original codec/receiver and collects native fragments into a vanilla bundle for Architectury's single-packet caller. Four exact native class hashes gate the transport adapter. Unreviewed inputs retain the original path. The owned network protocol advances to 103; clients and server must use matching builds.

The same attempt exposed Epic Fight assuming every player renderer is a vanilla PlayerRenderer, while YSM emits a nested render event for its own wrapper. The shared guard leaves that YSM player pass to YSM before Epic mutates or cancels the event. Epic's original event body handles other passes unchanged. This is rendering coexistence, not a completed YSM-to-Epic custom animation bridge. YSM's upstream compatibility warning remains visible.

All three original native classes pass frame analysis, idempotence and original-policy preservation. The reproducible suite now passes 30 native Forge script runs plus one distinct discovery-index algorithm fixture. Gradle check/build pass. Full client/world acceptance of these latest adapters is in progress; no production acceptance or installed-profile update is claimed yet.

The owner requested memory investigation without removing mods. ModernFix 5.26.2 and FerriteCore 6.0.1 are already retained. Record live class counts across disposable world unload/reload before inferring a leak. Do not equate a loading allocation peak with retained memory or change foreign archives/config defaults without evidence.
