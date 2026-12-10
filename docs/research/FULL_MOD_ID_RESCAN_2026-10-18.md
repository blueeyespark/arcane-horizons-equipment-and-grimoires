# Full installed-mod ID rescan — 2026-10-18

## Scope

- Forge 1.20.1 / Forge 47.4.10.
- Read every installed jar in `magic play test` and extracted the owning `modId` from `META-INF/mods.toml`.
- Found 297 distinct mod IDs. This is an inventory count, not a magic-provider count: it includes APIs, libraries, base content, rendering helpers and unrelated gameplay mods.
- Compared discovered IDs with the server-safe `MagicCompatibilityCatalog` and the explainable `CompatibilityIntegrationProfiles` registry.

## Newly audited in 5.6.15

Acolyte, Alignments, Alshanex Familiars, As You Wish, Beyond Legendary, Construct's Casting, Sanctified Legacy, Dark Doppelganger, Demonology & Me, Elder Tales, Frieren - Singularity and Geomancy X Alignment.

## Audited in 5.6.16

Actionbar, Arcane Model Bridge, Berezka API for Iron's Spells, Epic Dungeons 'n Combat, Dungeons and Combat x Iron's Spells, Iron's Spells x Wizardry Redux, EFIS First-Person Casting, Epic Fight/Iron Animation Compat, Epic Fight Skill/Iron Spells, EMF Compat, Gold Crown Recipe and Apex Arcana.

## Audited in 5.6.17

Grimoire of Malice, Grounded Electroblob's Wizardry, Geomancy Plus, GTBC's Spell Library, Iron's Chronomancy, Iron's Spells Mob Type Fix, ISS CSW, ISS Elden Ring, ISS Ink Upgrade Recipes, ISS Ponder, ISS/RZR Link and Magic Schools. Each now has explicit system ownership, capability declarations, conflict policy, provenance behavior and a dormant-safe integration profile.

## Audited in 5.6.18

MineColonies Mages, PMMO Skill Books, Scroll Shelf, Simply Enemy, Stones/Iron Bridge, Terra Curio, Wizard Terra Curios and Wynn Casting. Installed jar classes, recipes, tags and language assets were inspected to distinguish actor AI, progression, storage, equipment, combat and input ownership.

## Remaining high-confidence magic-facing candidates

These were discovered by actual embedded mod ID and still require the same per-jar behavioral audit:

- `myspellsaddon`
- `wd`
- `wizandfire`
- `wre`
- `wyse`
- `zhongguodaojiao`

This candidate list is intentionally broader than the prior 27-item estimate. Entries will only be promoted after their installed jar establishes what systems they actually own.

## Pack blockers found again

- `ars_extensions` has both 1.1.9 and 1.2.4 installed.
- `covenant_of_the_seven` has both 1.0.3 and 2.2.6-hotfix installed.
- `voicecastaddon` has both 1.0.0 and 1.0.3 installed.
- These duplicate providers must be reduced to one version each before the broad profile can be treated as a valid launch test. Arcane Horizons remains optional and guarded around all three.

## Exclusions

Forge, Minecraft, rendering libraries, configuration libraries, animation APIs, dependency libraries and unrelated content mods are retained in the census but are not advertised as Arcane Horizons magic integrations unless they expose a relevant bridge or ownership boundary.
