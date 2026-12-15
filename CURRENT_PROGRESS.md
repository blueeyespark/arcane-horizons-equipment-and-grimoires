# Start here — current Arcane Horizons and modpack handoff

Updated December 15, 2026. Read this on **`feature/new-magic-pack-foundation`**
([PR #9](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/pull/9)).
This is the current shared development handoff for Codex and ChatGPT.

## Current files and runtime

- **Our mod:** `arcane_horizons_equipment_and_grimoires-5.1.0-gateway.15-dev.jar`.
  SHA256: `07824ee725fe674374ea3e370f0b6704266dd982ac11ecb97ae156b75c388fe8`.
- **Our pack:** `0.8.0-medieval-iron-expansion`, **227 actual installed jars**.
- **Runtime:** Minecraft 1.20.1 / Forge 47.4.28 / Iron Spells 3.16.4 /
  IronsLib 2.4.0. Other reference profiles keep their own pins.
- [Full installed list](modpack/new-magic/MOD_LIST.md).
- [Exact versions, original URLs and hashes](modpack/new-magic/pack.lock.json).
- [Verified results](modpack/new-magic/VERIFICATION.json) and
  [installation receipt](modpack/new-magic/INSTALLATION.json).
- [Actual jar bundle and individual mod artifact](handoff/2026-12-15/README.md).

The jar contains the shared native policy engine. The pack export also carries
our authored configuration enabling the medieval rule and excluding five item
IDs, including Born in Chaos' Pumpkin Pistol. That pack setting is separate from
the standalone mod's default settings. Existing per-world settings remain
authoritative. The operator can reverse the rule with `/arcane-medieval off`.

## Mod systems and upgrades

| System | Current source / progress | Further acceptance or work |
|---|---|---|
| Equipment and orb upgrades | [Orb upgrades](src/main/java/com/blueeyespark/schoolequipment/upgrade/OrbUpgrades.java), [limits](src/main/java/com/blueeyespark/schoolequipment/upgrade/OrbLimits.java), [saved native investment](src/main/java/com/blueeyespark/schoolequipment/bridge/iron/NativeUpgradeState.java), [relic provenance](src/main/java/com/blueeyespark/schoolequipment/upgrade/RelicProvenance.java). Shared code preserves provider investment and earned item history. | Check actual addon equipment/orbs, stacking, tooltips and multiplayer. Older dated upgrade reports describe their own historical snapshots. |
| Master Grimoire progression | [Grimoire data](src/main/java/com/blueeyespark/schoolequipment/grimoire/GrimoireData.java) and [Convergence ritual](src/main/java/com/blueeyespark/schoolequipment/recipe/GrimoireConvergenceRitual.java). The ritual is 900 ticks / 45 seconds, 600 total mana and 11 named core runes excluding blank. Repeated qualifying books remain allowed. | Preserve earned scroll/book absorption and school attunement. Rune count must not be confused with the live school registry count. |
| Third-ring addon attunement | Creation-time offerings and later attunement are represented in the shared ritual implementation. | Wind's two-path acceptance remains [issue #5](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/issues/5). Installing an addon is not proof that its rune path is complete. |
| Arcane Storage and workshop | Shared [storage source](src/main/java/com/blueeyespark/schoolequipment/storage). Continue the single-main-storage design and its crafting/anvil/smithing/workshop flows. | Keep the storage polish and gameplay acceptance queue visible; preserve saved contents. |
| Gateway travel | Shared [Gateway source](src/main/java/com/blueeyespark/schoolequipment/gateway), including safe arrival, original-dimension return and persistent links. See [Gateway 13 handoff](docs/gateway/BUILD_13_HANDOFF.md). | Continue actual travel, save/reload and multiplayer checks. |
| Native medieval equipment rule | Shared [policy](src/main/java/com/blueeyespark/schoolequipment/policy/MedievalEquipmentPolicy.java) and [pack rule settings](modpack/new-magic/MEDIEVAL_EQUIPMENT_RULE.md). Native recipe/use/loot/shop/client filtering is configurable and reversible. | Pistol-specific live-use acceptance is still recorded separately from generic rule checks. |
| Current addon repairs in Gateway 15 | Cooperative armor, mana and Origin/Fortune rarity hooks; Bookbinder JEI adapter; Spirit renderer fallback; Osmium attribute curios; namespace-safe manuscript recipes. See [runtime repair](modpack/new-magic/RUNTIME_REPAIR_0_7.md). | Keep exact original-archive hashes and provider-specific acceptance. No patched foreign mod copies are installed. |

The current `OrbLimits` source defines mana investment as 7 steps of +50
(+350), school/general spell power as 20 steps of 5% (+100%), and utility as
70 steps of 5% (+350%). Those are rule ceilings for the applicable upgrade
category, not a promise that every addon item exposes every route. Preserve
base equipment stats, provider rules and saved investment when changing balance.

## Pack progress — done, started, held

**Done:** the 40 dependency loading failures were repaired; the pack grew from
212 to 227 verified original inputs while preserving all prior 212 jar hashes.
The 15 additions passed direct Iron API checks with zero findings and zero new
recipe-loading diagnostics. A full 227-jar client generated a disposable world,
completed JEI indexing, opened inventory and merchant screens, saved and exited.
The unchanged shared mod jar retains its source-matched 174 native checks from
the preceding build; those were not rerun merely for a pack-only expansion.

**Started:** actual spellcasting, familiar AI, equipment behavior, structure/loot
balance, saved player-world migration and multiplayer. JEI took about seven
minutes to index; Somake weapon-balance lookup participates in Almanac salvage
refresh. Two optional Tensura charge-tooltip hooks lose precedence to Somake's
safe tooltips. Thaumic's nonfatal resource metadata warning remains. The 55
remaining baseline recipe diagnostics are listed in the
[recipe follow-up](modpack/new-magic/RECIPE_INTEGRATION_FOLLOWUP_0_8.md).

**Held:** Atlas Additions and Wizard Samurai need their own missing
`SimpleAttributeCurio` integration. Arcanist's Equipage has four recipes referring
to unregistered old item IDs. Exact selections and holds are in the
[candidate sheet](modpack/new-magic/MEDIEVAL_IRON_CANDIDATES_0_8.json) and
[expansion plan](modpack/new-magic/MEDIEVAL_IRON_EXPANSION_0_8.md).

## Approved future ideas

Keep Iron Spells as the primary magic system and medieval/fantasy as the theme.
Preserve progression, absorption, research, rune attunement and earned upgrades.
Continue the third ring, Wind acceptance, storage/workshop polish and compatible
schools, spellbooks, spells and orbs. Keep guns/industrial additions out of the
curation or suppress selected equipment through our own reversible rule.

Forgotten Realm terrain and its nine themed biomes come before the larger
chapel/academy settlement, sanctuary trials, lore/secrets, Grand Convergence,
Master Staff rituals/gem sockets and original equipment/mobs/bosses. These remain
plans until implemented and accepted. See the
[complete planning inventory](docs/gateway/COMPLETE_PLANNING_INVENTORY.md) and
[future phases](docs/gateway/FUTURE_PLANS.md).

Use the current source branch and dated receipts when continuing work. Historical
version labels, older recovered jars and earlier testing counts are preserved as
history, rather than treated as the current delivery.
