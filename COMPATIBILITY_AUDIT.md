# Master Grimoire and Orb Compatibility Audit

Audit target: the `magic play test` profile on 2026-10-10.

## Policy

Arcane Horizons explicitly supports only Iron's Spells addons that provide at
least one of these:

- spells or spell schools registered with Iron's Spells;
- spellbooks, scrolls, or another valid Iron's spell container that the Master
  Grimoire can absorb;
- upgrade orb types registered through Iron's Spells' `UpgradeOrbType` API.

Other mods are not marked incompatible. Arcane Horizons does not patch, replace,
or integrate their unrelated systems.

## First-class Master Grimoire providers

These jars use the Iron's Spells API and contain spell implementations and/or
spellbook content. They are valid catalog, absorption, and casting test targets:

- ArcaneMag
- Arcane Ascension
- Ars Nouveau Spellbooks
- Artificer's Almanac
- Beyond Legendary
- Cataclysm: Spellbooks
- Iron's Chronomancy
- DAC x Iron's
- Dark Doppelganger
- Electroblob's/Iron's bridge (`ebw_iron`)
- Esoteric Spell
- Frieren: Singularity
- Goety Iron
- GTBC's Geomancy Plus
- Ironbound Ars
- Interlace SpellWeaves (`iss_csw`)
- ISS: Elden Ring
- ISS: Magic From the East
- Legendary Spellbooks
- Pact Arcana
- Paladin Spells
- Possession Addon
- SARP's Assortment of Spells
- SomakeSpells
- Stones Iron bridge
- T.O. Magic / Traveloptics
- Wind Spellbooks
- WYSE

## Container-focused Master Grimoire providers

These are relevant when their items expose valid Iron's spell containers, even
though they do not primarily add new spell implementations:

- Twilight Spellbooks
- ScrollShelf
- Ars Nouveau Spellbooks
- Legendary Spellbooks

## Automatic orb compatibility

These addons reference Iron's `UpgradeOrbType` or `UpgradeData`. Their registered
orb types/attributes are automatically processed by Arcane Horizons' generic orb
logic; they do not need per-mod patches:

- Ars Nouveau Spellbooks
- Artificer's Almanac
- Cataclysm: Spellbooks
- Iron's Chronomancy
- Esoteric Spell
- Goety Iron
- GTBC's Geomancy Plus
- ISS: Magic From the East
- Legendary Spellbooks
- SomakeSpells
- T.O. Magic / Traveloptics
- Wind Spellbooks
- Iron's Botany (currently disabled because its own dependencies do not match)

Items merely named `orb` in Alex's Caves, Ars Nouveau, Botania, ProjectE,
Cataclysm, Vampirism, and other standalone mods are not Iron's upgrade orbs and
are intentionally ignored.

## Iron's utility or behavior bridges: coexistence only

These do not provide the content the Master Grimoire or orb system needs. They
receive no explicit Arcane Horizons compatibility:

- Easy Villagers Iron's compatibility
- Expanded Combat Iron's plugin
- Elemental Reactions
- Iron's Spells EMC
- Iron's Restrictions
- Iron's Spells More Interaction
- Iron's Voicebound Spells
- PMMO Spellbooks Compat (disabled after its own data-reload crash)
- Iron's Scroll Ponder
- Vampire Spells Addon
- Iron's Spells x Rite of Returning

## Equipment-focused addon outside current scope

- Osmium's Magic is disabled. It mainly supplies equipment/curios and its old
  Iron's dependency API is incompatible with the installed version. Arcane
  Horizons no longer patches it.

## Libraries and required parent mods

These may remain installed when required by a first-class provider, but they are
not direct Master Grimoire/orb compatibility targets:

- Iron's Spells 'n Spellbooks, Iron's Lib, Curios, GeckoLib, playerAnimator
- AzureLib, Citadel, Lionfish API, Apothic Attributes, Placebo
- GTBC's SpellLib, Architectury, Cloth Config, CraftedCore, Expandability
- Patchouli, Caelus, Pehkui, Rhino, KubeJS, TerraBlender
- L_Ender's Cataclysm, Alex's Caves, Ars Nouveau, Goety, Botania
- Twilight Forest, Vampirism, Electroblob's Wizardry Redux
- Dungeons and Combat, Stones Core, Legendary Monsters, Mowzie's Mobs

## Unrelated mods: leave untouched

These do not expose relevant Iron's spell-container or upgrade-orb APIs:

- Reward Box, Actionbar, Artifacts, Easy Villagers
- Expanded Combat, ProjectE, PMMO
- REI and REI Plugin Compatibilities
- TACZ, DarkDoppelganger parent content where applicable
- standalone world, combat, mob, equipment, and rendering libraries

## Disabled version/dependency failures

These remain recoverable as `.jar.disabled` and are not compatibility promises:

- TerraCurio, MesdagPortLib, Wizard Terra Curios
- Iron's Botany, Iron's Nouveau, Iron's Scroll Ponder
- Walkers, Rite of Returning, Iron's Spells x Rite of Returning
- Osmium's Magic, PMMO Spellbooks Compat
- older Arcane Horizons and AzureLib builds

## Implementation consequence

The Master Grimoire should continue discovering content from the central Iron's
spell and school registries instead of maintaining addon-specific spell lists.
The orb system should continue processing registered `UpgradeOrbType` values by
their attributes. Per-mod code is justified only for a genuine API rename or a
spell-container identification edge case in a first-class provider.

## Spell Codex progression bridge

Spell Codex (`specs_irons_spellbooks`) keeps a second player capability for
spell discovery and unlocked tiers and cancels casts that exceed it. Arcane
Horizons now mirrors each successful Master Grimoire inscription and tier
upgrade into that capability, then asks Spell Codex to sync its own data to the
client. The bridge is reflective and guarded by the addon's mod ID, so Spell
Codex and Spell Actionbar remain optional and no foreign jar or save data is
patched. Spell Actionbar already marks and clears its cast gate around normal
spellbook casting, so no permanent gate bypass is installed.

Spell Codex's `Codex Page` is also supported as a discovery-only source. Its
validated `spell_id` metadata reveals the registered spell but does not grant a
free castable level; the normal Insight purchase remains authoritative.

On the final focused verification pass, the production build completed and all
21 required Forge GameTests passed. The dependency audit also passed for both
the 33-mod focused profile and the 97-mod full profile.

The Master Grimoire crafting recipe is likewise registry-driven. Any two real
Iron's `ISpellbook` items exposing at least eight spell slots qualify alongside
one Arcane Essence and one Nether Star. This removes the hard requirement for
Arcane Horizons' own two school books. The optional
`school_equipment_complements:master_grimoire_high_level_books` item tag lets a
pack explicitly admit an unusual addon book that does not expose the standard
capacity API. The live qualifying list is returned as recipe ingredients so REI
can display the recipe.

## Focused play-test cleanup

For the next compatibility test, 21 unrelated active jars were moved to
`.jar.disabled`. This is reversible and does not delete user files. The retained
profile contains the confirmed content providers, the borderline candidates
worth testing, and their complete mandatory dependency closure. A manifest scan
after cleanup found no missing declared mandatory dependencies.

Actionbar, KubeJS, and Rhino were restored after a corrected dependency scan:
the retained Stones Iron provider requires Stones Core, which requires
Actionbar and KubeJS, and KubeJS requires Rhino. They remain dependency-only,
not explicit Arcane Horizons integrations. The corrected scan distinguishes
installed mod IDs from IDs appearing inside dependency declarations and reports
no missing mandatory dependencies.

Mowzie's Mobs 1.8.2 was also restored as a dependency-only mod. GTBC's
Geomancy Plus directly loads Mowzie's
`com.bobmowzie.mowziesmobs.server.entity.effects.geomancy.EntityFissure`
class without declaring that relationship in its `mods.toml`; disabling Mowzie's
therefore causes Geomancy Plus to fail during mod construction. This is not an
Arcane Horizons integration or patch: it preserves the upstream provider's
required runtime class. Mowzie's declared GeckoLib requirement is already met.

Borderline candidates intentionally retained for the next test are Vampire
Spells Addon, Twilight Spellbooks, ScrollShelf, Ars Nouveau Spellbooks, and
Artificer's Almanac. Their actual absorption and orb behavior should determine
whether they remain in the supported test matrix.

Arcane Ascension 1.0.2 is temporarily disabled in the focused play-test profile.
It is a valid Iron's content provider, but its permanent profession and magical
class selection overlay obscures Grimoire/orb testing. No active mod declares it
as a mandatory dependency. This test exclusion is not an incompatibility claim;
the jar remains recoverable as `.jar.disabled` for its own isolated test pass.
# Casting gate audit

- `specs_irons_spellbooks` cancels normal Iron `SPELLBOOK` casts unless `spell_actionbar` has marked the player. Arcane Horizons now supplies a temporary marker around the existing event, then clears it at the lowest priority. Specs' own unlock/tier validation still runs.
- `stones_irons_bridge` was the source of the in-game `Missing reagents!` message. Its `SpellPreCastEvent` listener canceled casts whenever its generated reagent list was unmet. Arcane Horizons disables that single gate by default while retaining the bridge's other content and behavior.
- The standalone `actionbar` mod is a client key router, not the source of reagent checks. Class-selection keybinds should be placed in its bypass list rather than disabling the mod.

