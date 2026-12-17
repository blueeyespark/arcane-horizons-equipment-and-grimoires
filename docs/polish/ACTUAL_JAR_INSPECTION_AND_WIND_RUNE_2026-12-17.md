# Actual original-JAR inspection: Occultism, Iron's Spells, Wind, Arcane Horizons

## Correction — these are real files available through the owner's Library

Do not say only manifests are available. At this checkpoint, the following
**actual archive bytes** were accessed, unpacked read-only, and inspected:

| Original Library JAR | Inspection findings |
|---|---|
| `occultism-1.20.1-1.158.0.jar` | 2,856 ZIP entries; item chalk uses separate generated-model PNG sprites for white, red, purple, gold and impure variants; ground glyph 0..12 templates use a very thin 16x16 cutout quad (Y=0.05) with distinct transparent glyph images. |
| `irons_spellbooks-1.20.1-3.16.4.jar` | 4,614 ZIP entries; real item models include `fire_rune`, `ice_rune`, `lightning_rune`, `holy_rune`, `blood_rune`, `evocation_rune`, `ender_rune`, `nature_rune`, and `blank_rune`. These are actual item ID/model references, not an assumed API contract. |
| `wind_spellbooks-1.20.1-1.0.3.jar` | 259 ZIP entries; SHA-256 `925189907f1f1a925751bf921685769e75c67d36d5ff46d12e2e774468865f61`, matching the exact `pack.lock.json` Wind addon record. Contains `assets/wind_spellbooks/models/item/wind_rune.json`, `data/wind_spellbooks/recipes/wind_rune.json`, a class `ModSchoolRegistry` with Wind school strings, and language identity `school.wind_spellbooks.wind`. |
| `ias_spellbooks-1.1.0-1.20.1.jar` | 121 ZIP entries; an actual Illage and Spell-age JAR. Not assumed to register any new school/rune. |
| `Arcane-Horizons-Gateway-Test-10.5-Rune-Revert-Circle-Polish.jar` | Actual old approved runestone-art reference. |
| `arcane-horizons-5.1.0-realm.18-dev-EXPERIMENTAL.jar` | Actual available previous compiled candidate, **not** the continuously updated GitHub HEAD. |

**Concrete art-parity finding:** All **27 of 27** block PNG textures across
the original nine school runestones at charges 0/1/2 match *byte for byte*
between the approved 10.5 JAR and the older available realm.18 experimental
JAR. The exact above comparison is binary, not a visual inference.

**Concrete source-vs-compiled difference:** The available realm.18
EXPERIMENTAL JAR still has chalk item models inheriting
`minecraft:item/generated` with 0 custom elements, and it has NO
`arcane_brush` item model. The newer 3D chalk and brush models were written
to the GitHub `experimental` source *after that previously compiled artifact*.
Until an exact-head JAR compiles and is inspected, screenshots from realm.18
CANNOT establish what the new models actually look like.

## Lessons from actual Occultism JAR

We now have concrete grounds to explain why their floor ink is easier to read:
transparent bespoke line-art PNGs on exceptionally thin quads rather than
our early full stone-face glyphs. Occultism's actual HELD chalk is a 2D
generated sprite, not a 3D item; our chosen custom 3D chalk is a DISTINCT
Arcane Horizons identity, which must be evaluated separately for hand scale.
Do not copy Occultism textures or code into our own mod; study silhouettes,
stroke spacing, cutout transparency and inventory readability only.

## Actual first supported optional school

**Wind** is now separately implemented as a dedicated optional
`school_equipment_complements:wind_runestone`, with 3 original charge states,
an original stone model, authentic offering item `wind_spellbooks:wind_rune`,
wind-cloud effects and a conditional recipe/Creative entry visible only with
`wind_spellbooks`. The original nine-story Gateway order is unchanged. The
generic `addon_runestone` remains the fallback for other live addon schools
whose official rune offering and registry identity have not yet both been
verified. No edits are made to Wind's own JAR.

The current source defaults may still use earlier Iron 3.15.6 / Forge 47.4.10;
the locked target pack uses Iron 3.16.4 / Forge 47.4.28 and has 234 archives.
The presence of 4 actual source JARs does NOT mean all 234 binaries are
available locally. Exact-head CI plus real owner pack smoke tests remain
mandatory. Preserve saves and the prior approved textures.
