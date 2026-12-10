# Additional Iron addon review — November 16, 2026

These exact Forge 1.20.1 releases were downloaded into research staging. None replaced an active pack jar. Archive hashes and dependency declarations are retained in `build/addon-discovery-2026-11-16/DEEP_CONTENT_CANDIDATES.json`.

| Release | Useful content | Current acceptance |
| --- | --- | --- |
| [Eclipse Arcana 1.5.1](https://www.curseforge.com/minecraft/mc-mods/eclipse-arcana-irons-spells-addon/files/9612915) | Spells, schools and spellbooks | Isolated pack 2 reached the title screen with 114 registered spells, 10 schools and 9 native spellbooks. All 114 spells passed our actual Grimoire catalog eligibility check. Gameplay remains pending. |
| [Blue Skies Spellbooks 1.0.0-beta](https://www.curseforge.com/minecraft/mc-mods/blue-skies-spellbooks-irons-spells-n-spellbooks) | Four boss spellbook declarations | Newly identified addon; needs Blue Skies, which is absent from the six current inventories. No runtime acceptance claimed. |
| [Kaelo's Gems 1.3.0](https://www.curseforge.com/minecraft/mc-mods/kaelos-gems-apotheosis-addon/files/9278607) | Socketable Apotheosis gem definitions for magic equipment | Needs absent Apotheosis. These are socket gems, not Iron upgrade orbs. No runtime acceptance claimed. |
| [Iron & Nouveau 0.17.46](https://www.curseforge.com/minecraft/mc-mods/irons-nouveau/files/9470021) | Ars Nouveau integration | Update candidate; requires Ars Conflux 0.1.47 or newer within its declared range. Current packs contain 0.1.27. Dependency repair precedes a runtime trial. |

The isolated Eclipse run used candidate Arcane Horizons 5.6.209-dev, Forge 47.4.28 and Iron 3.16.3. Its frozen inputs and registry census are under `build/production-client-probes/pack-2-1794853173265741000`. This proves startup and catalog inclusion for that exact combination; it does not establish casting, mastery attribution, book absorption, orb application, world/save loading or multiplayer behavior.

Four content trials are now recorded: three successful startups and one preserved failure. Universal Spell passed alone in pack 2, and Order Quarter Spell passed in pack 3. Order Quarter Spell with the installed Tensho release failed due to competing tick redirects. A successful test in another inventory does not resolve that conflict.

All six installed Arcane Horizons copies still pass shared-product parity. Full compatibility remains blocked by 26 quarantined copies across 12 mod groups, additional active integration defects and outstanding gameplay acceptance. The evidence and repair order are in [the current readiness report](../testing/CURRENT_COMPATIBILITY_READINESS.md).
