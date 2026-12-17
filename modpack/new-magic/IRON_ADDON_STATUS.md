# Iron content — Done / Started / New

December 17 current installed state: **365 archives, Realm 18 unchanged, startup blocked**. See [current repair snapshot](snapshots/2026-12-17-startup-repair/README.md) for installed hashes and the Runic Skills / Unholyhexcraft conflict. Spell Recycling is owner-rejected: do not restore or recommend it. DragonMineZ and its two required spellbook addons, Artu's Arcana and Touhou are inactive under the recorded owner decisions. The older locked roster below is historical.

Current locked roster: **0.10.0-latest-gpt-book**, **234 archives**, Gateway17. [December17 spelling/dependency discovery](IRON_SEARCH_VARIANTS_2026_12_17.md) searches both owner spellings and ten other variants, deduplicates official project IDs, and records two uncatalogued Forge1.20.1 leads, update checks and cross-host/version holds. These are research candidates, not installed or compatibility-certified additions. Current installed hashes and exact acceptance remain in `pack.lock.json`, `INSTALLATION.json` and `VERIFICATION.json`. The following research summary describes the preceding **0.6.0-reference-addons** roster of 115 archives, including 33 direct
Iron content addons. The [reference build plan](REFERENCE_ADDON_BUILD_PLAN.md)
accounts for 196 review rows and 175 collected original archives from all 13
reference packs; rows include support libraries, excluded content and leads.
The [native equipment rule](MEDIEVAL_EQUIPMENT_RULE.md) implements the owner's
reversible Cataclysm weapon restriction inside Arcane Horizons. Current receipts
are `VERIFICATION.json` and `INSTALLATION.json`. Client/casting/rune/multiplayer
acceptance remains pending.

## Preceding 0.5.0 batch

December 14, 2026; this preceding table applies to the **exact 0.5.0 pack lock**, Iron 3.15.6,
IronsLib 1.0.2 and Arcane Horizons Gateway 13. It does not replace the wider six-pack
compatibility history. Presence in a reference pack alone is not acceptance here.

## Done: originals, dependency checks and common/server boot

| Integration | Locked version | Remaining player acceptance |
|---|---|---|
| Wind's Spellbooks | 1.0.3 | Casting and both ritual attunement paths; issue #5 still open/deferred |
| An Assortment of Spells / Sarp's | 0.0.2-beta | Casting, acquisition and any school/rune integration |
| Spells Gone Wrong | 2.0.2 | Casting, acquisition and any school/rune integration |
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
| Eclipse Arcana | 1.2.0 | School/rune discovery, acquisition and actual casts |
| Order Quarter Spell | 1.0.4 | Temporal casts, cleanup and multiplayer |
| Universal Spell | 1.0.4 | Acquisition, actual utility casts and balance |
| Hyper 'N Hiei's Shenanigans | 1.0.1 | Spellbook/cast behavior and balance |
| Pact Arcana | 1.0.0 | Pact effects/constraints, persistence and balance |
| Ice and Fire: Spellbooks | 2.3.2 | Dragon spellbooks, summons, loot and casting |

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

Frozen Dominion 1.0.4 is now held for two absent animation fields and backed up.
See `PRE_RETIREMENT_IRON_SYMBOL_REVIEW.json`. The current 19 content-addon
originals have zero direct native findings in `INSTALLED_IRON_SYMBOL_REVIEW.json`.
The [full inventory](ALL_IRON_ADDON_REVIEW.md) and [Iron-first roadmap](IRON_FOCUS_ROADMAP.md)
retain every source row, unconfirmed relationship, partner and future gate.
