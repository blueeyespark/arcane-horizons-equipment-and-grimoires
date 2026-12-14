# Iron content — Done / Started / New

December 14, 2026; this table applies to the **exact 0.4.0 pack lock**, Iron 3.15.6,
IronsLib 1.0.2 and Arcane Horizons Gateway 13. It does not replace the wider six-pack
compatibility history. Presence in a reference pack alone is not acceptance here.

## Done: originals, dependency checks and common/server boot

| Integration | Locked version | Remaining player acceptance |
|---|---|---|
| Wind's Spellbooks | 1.0.3 | Casting and both ritual attunement paths; issue #5 still open/deferred |
| An Assortment of Spells / Sarp's | 0.0.2-beta | Casting, acquisition and any school/rune integration |
| Spells Gone Wrong | 2.0.2 | Casting, acquisition and any school/rune integration |
| Frozen Dominion Spells | 1.0.4 | Casting, acquisition and any school/rune integration |
| Iron's Spells Enchantments | 1.0.6 | Enchantment availability, stacking and balance |
| Spell Actionbar | 1.1.7 | Client HUD/readability; server boot does not exercise HUD rendering |
| [Paladin Spells](https://www.curseforge.com/minecraft/mc-mods/paladin-spells-irons-spells-addon) | 1.1.1 | Actual casts, armor/holy scaling and balance |
| [Elegant Spells](https://www.curseforge.com/minecraft/mc-mods/elegant-spells) | 1.0.0 | Actual casts, effects/rendering and balance |
| [Acolyte](https://www.curseforge.com/minecraft/mc-mods/acolyte) | filename 1.0.0; metadata 1.0.3 | Companion recruitment, AI/casting, entity rendering and multiplayer |
| [Eldritch Arcana](https://www.curseforge.com/minecraft/mc-mods/eldritch-arcana-irons-spells-n-spellbooks-addon) | 1.0.0 | Mind control/possession behavior, cleanup, server authority and balance |
| Draconic Spells | 1.6 | Acquisition, casting and dragon effects |
| CodinGlitch's Sorcery | 1.0.0 | Taunt targeting, tank role and multiplayer |
| Iron's Spells Delight | 1.1.41 | Food recipes, acquisition and effects |
| Cataclysm: Spellbooks (+ Cataclysm) | 1.2.9 (+ 3.31) | Boss fights, summons/spells, drops and progression |
| Esoteric Spells | 1.3.71 | School recognition, spells, dimension content and rune attunement |

## Started

The pack is installed for owner playtesting. Graphical startup, per-spell tests,
Grimoire learning, existing-book and creation-time addon rune attunement,
save/reload and multiplayer remain pending. Server boot/registry/data loading and
world generation do not exercise every lazily loaded spell method or renderer.
Keep each failed item ID and exact provider version in the next test receipt.

## New / held

Review the held-input table in [EVENING_UPDATE.md](EVENING_UPDATE.md) before
selecting the next batch. Do not count these as completed or silently upgrade
Iron to satisfy them. Additional candidates in the broader
[version matrix](../../docs/testing/IRON_ADDON_VERSION_MATRIX.md) and
[candidate list](../../docs/compatibility/NEW_IRON_ADDON_CANDIDATES.md) retain their
own native-family evidence and outstanding acceptance; select and test small
original-archive batches in this pack. Do not restore quarantined foreign patches.

The latest [theme selection](THEME_SELECTION_2026-12-14.md) explains accepted
roles and concrete reasons for holding otherwise thematic candidates. The new
batch also has a direct Iron symbol review in `FANTASY_SYMBOL_REVIEW.json`;
zero static findings do not prove all casting or client behavior.
