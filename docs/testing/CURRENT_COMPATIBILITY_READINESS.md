# Compatibility readiness: November 18, 2026

**Historical inventory snapshot.** The November 20 user direction prioritizes Yay and resumes shared feature work while deferring 13 unresolved copies. Current installed release is 5.6.218-dev in Yay and all six test packs. For the current content counts, optional-addon scope, integrity checks and discovery queue, see [Yay magic readiness](../compatibility/YAY_MAGIC_CONTENT_READINESS_2026_11_20.md). Counts below describe November 18 and are not the current quarantine total.

**The six-pack compatibility build is not complete.** The same installed product passes byte parity across all six environments; that does not establish full addon behavior.

| Pack | Forge | Iron | Active jars | Iron-related archives | Archives with API findings | Quarantined copies |
| --- | --- | --- | ---: | ---: | ---: | ---: |
| 1 | 47.4.10 | 1.20.1-3.16.3 | 409 | 174 | 5 | 2 |
| 2 | 47.4.28 | 1.20.1-3.16.3 | 406 | 171 | 5 | 2 |
| 3 | 47.4.0 | 1.20.1-3.15.6 | 348 | 114 | 10 | 5 |
| 4 | 47.4.0 | 1.20.1-3.15.0 | 334 | 101 | 13 | 5 |
| 5 | 47.4.0 | 1.20.1-3.4.0.11 | 272 | 39 | 0 | 2 |
| 6 | 47.2.20 | 1.20.1-3.4.0 | 250 | 32 | 0 | 3 |

Aether Chronicles 1.0.1 and Beyond Legendary 1.2.2 are restored in packs 3 and 4. The shared native ink constructor preserves supplied item properties, rarity and lazy fluids. All eight original ink identities match the primary pack in full startup/fresh-world-setup trials. This verifies registration; ink use, spell gameplay and multiplayer remain pending.

No explicit dependency range conflict or top-level duplicate ID was found. Nested dependency/version selection remains unresolved in the metadata audit; zero declared conflicts is not an all-clear.

Raw instruction findings describe original addon references before Arcane Horizons runtime transformations. The new shared bridge handles 23 reviewed native API calls in nine ADV Spell Arts, Power of the Void and IAS classes. Actual runtime and gameplay acceptance must be checked separately; do not treat a raw count as either confirmed crashes or confirmed repairs. Packs 5–6 also retain quarantined mods and gameplay gaps.

Travel Optics has a packaged runtime remapping bridge, so its old class reference needs transformed-bytecode/behavior review rather than automatic removal. Create Wizardry findings occur in a data-generation provider. Other references occur in spell effects and summoned-entity goal registration; reaching a title screen does not exercise those paths.

## Work before compatibility sign-off

1. Repair or version-route the 7 remaining quarantined groups.
2. Review actual instruction references against runtime bridges and exercise affected spell/entity paths.
3. Repair the Esoteric/Restrictions null-slot integration conflict. Shoulder Surfing scroll injection now has exact-product runtime reachability proof; live camera behavior still needs testing.
4. Repair the separately recorded pack-1 recipe, advancement, tag and loot-data failures. The two verified cooking migrations cover only their exact inputs.
5. Finish original-addon casting, time-stop, spell-effect and summon behavior plus multiplayer acceptance; restored startup is not behavior certification.
6. Test casts, mastery, learning rules, spellbook absorption and orb application in the intended pack inventories.

## Additional content review

Blue Skies Spellbooks 1.0.0-beta adds four boss-book declarations but needs the absent Blue Skies mod. Kaelo’s Gems 1.3.0 adds Apotheosis gem definitions and needs absent Apotheosis; its gems are not Iron upgrade orbs. Iron & Nouveau 0.17.46 needs Ars Conflux 0.1.47+ while these packs have 0.1.27. Eclipse Arcana 1.5.1 passed an isolated pack-2 title-screen trial: 114 registered spells, 10 schools and 9 native spellbooks; all 114 spells passed the actual Grimoire catalog eligibility check. Casting, mastery, save/world loading and multiplayer remain unverified for this release. None of these four releases has been installed in an active pack.

Exact candidate hashes, dependency ranges and author file URLs: `build/addon-discovery-2026-11-16/DEEP_CONTENT_CANDIDATES.json`. Actual completed trials: `CONTENT_RUNTIME_TRIALS.json`.

Keep the current inventory stable while repairing these targets. Resume feature expansion and broad visual polish after the compatibility acceptance gaps are resolved. Research-only entries must never appear as functioning integrations in the book.
