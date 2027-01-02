# Unified Arcane Horizons + 387-JAR New Magic development — December 23

**Start with [the live unified tracker](docs/UNIFIED_DEVELOPMENT_STATUS_2026-12-23.md).** It preserves BOTH the latest VS Code Realm19 compatibility fixes and our Chapel/Chalk/Gateway/Wind runestone work. The frozen original-JAR research branch is `archive/new-magic-jar-reference-2026-12-23`; do not merge it into live pack metadata. **Build CI and the earlier user-tested Realm19 JAR are separate milestones**; no latest-commit 387-JAR gameplay acceptance is claimed. Outstanding work, verified defects, acceptance order, and preservation rules are tracked together there.

# December23: New Magic playtest handoff

Owner-authorized checkpoint:387 active jars, Realm19 artifact5603dc2e, completed candidate54 initialization/user play/save/exit0. Current priority is crash-free playtesting and conservative performance settings; further control features are paused. Read [the current handoff](docs/testing/NEW_MAGIC_PLAYTEST_HANDOFF_2026-12-23.md) for exact evidence, settings, files and remaining controlled tests. Older dated checkpoints below remain historical.

# December 17: Realm 19 expanded-pack runtime repair

**Candidate testing in progress, not a production release.** New Magic has 365 active jars; the installed profile still has Realm 18 pending acceptance. The isolated copy uses latest experimental source plus shared compatibility fixes and official Small Ships 2.0.2. [Current source, evidence, remaining tests](docs/testing/REALM19_PACK_RUNTIME_2026-12-17.md). [Draft integration PR #25](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/pull/25). The canonical [365-jar lock](modpack/new-magic/pack.lock.json) and [mod list](modpack/new-magic/MOD_LIST.md) now describe this candidate. All actual jar files will accompany the final handoff. Native verification: 33 Forge runs plus one separate algorithm fixture and 5,000 rune matches pass. The rebuilt candidate includes quest sync, YSM/Epic rendering coexistence and compact Lyra component-map capacities and native rune book-policy JEI indexing and parallel AutoConfig registration; its final play/memory check is pending. Historical Gateway 17 and Realm 18 receipts below are not current install instructions.

# Start here — current Arcane Horizons and modpack handoff

Updated December 15–16, 2026. **Read on `main`**; Gateway source, the latest GPT edit Grimoire and New Magic 0.10 were integrated through [PR #7](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/pull/7) and [PR #9](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/pull/9). The single source-of-truth for branch status, acceptance gates and outstanding prototypes is [the consolidation register](docs/CONSOLIDATION_STATUS.md). This is the current shared development handoff for Codex and ChatGPT.

## Latest GPT edit Grimoire restored

Gateway17 restores the **exact five physical-book assets from the latest installed GPT edit reference**, including its newer geometry/poses, physical texture and GUI icon, plus native equipped rendering. It preserves current crash fixes, Wind rune support, shop policy, research and Gateway travel. The owner clarified GPT edit is the reference location; only New Magic is updated. Both native runtimes passed 127 checks each, plus one targeted compatibility test (255 total). Exact packaged visual hashes match the reference. Restart Minecraft for the new model; graphical pose approval and broader gameplay acceptance remain separate. See [reconciliation](modpack/new-magic/LATEST_GPT_BOOK_RECONCILIATION.md).

## March stability update

**New Magic Mod Pack is the March end-goal profile.** Owner-added content is retained. The current repair adds missing Babel Core 2.0.0, retires only superseded duplicate copies, and adds an owned safe manuscript-colour adapter for Iron Restrictions / Origin and Finality. Forge profile and agent cache agree on 47.4.28. See [crash findings and exact scope](modpack/new-magic/MARCH_STABILITY_0_9.md). Current acceptance is in VERIFICATION.json; earlier dated receipts retain their original scope.

## Historical files and runtime

- **Our mod:** `arcane_horizons_equipment_and_grimoires-5.1.0-gateway.17-dev.jar`.
  SHA256: `c2ebcddb8cd4df380fb784f39e7a69d4dd51e8e2e784432fb80ada91d75ced58`.
- **Our pack:** `0.10.0-latest-gpt-book`, **234 jars in the repaired March roster**.
- **Runtime:** Minecraft 1.20.1 / Forge 47.4.28 / Iron Spells 3.16.4 /
  IronsLib 2.4.0. Other reference profiles keep their own pins.
- [Full installed list](modpack/new-magic/MOD_LIST.md).
- [Exact versions, original URLs and hashes](modpack/new-magic/pack.lock.json).
- [Verified results](modpack/new-magic/VERIFICATION.json) and
  [installation receipt](modpack/new-magic/INSTALLATION.json).
- [Actual jar bundle and individual mod artifact](handoff/2026-12-15-gateway17/README.md).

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
| Shared addon repairs through Gateway 16 | Cooperative armor, mana and Origin/Fortune rarity hooks; Bookbinder JEI adapter; Spirit renderer fallback; Osmium attribute curios; namespace-safe manuscript recipes. See [runtime repair](modpack/new-magic/RUNTIME_REPAIR_0_7.md). | Keep exact original-archive hashes and provider-specific acceptance. No patched foreign mod copies are installed. |

The current `OrbLimits` source defines mana investment as 7 steps of +50
(+350), school/general spell power as 20 steps of 5% (+100%), and utility as
70 steps of 5% (+350%). Those are rule ceilings for the applicable upgrade
category, not a promise that every addon item exposes every route. Preserve
base equipment stats, provider rules and saved investment when changing balance.

## Pack progress — done, started, held

**Done in 0.9:** installed the repaired 234-jar March roster, preserving the newer owner additions. Added official Babel Core 2.0.0 for Magic Team and shipped the manuscript null-colour repair inside Gateway 16. Backed up superseded duplicate copies and the previous owner jar. Forge profile and agent cache retain 47.4.28 after CurseForge reopened. The exact source passed 127 native tests, one targeted native compatibility test, six launcher tests and exact-original transform checks. The final jar passed check/build and input/resource validation. An isolated 234-jar client reached main menu, entered its world, completed JEI indexing in 7.281 minutes and rendered creative inventory without a new crash report. See VERIFICATION.json for exact-item, controlled combat and multiplayer acceptance still pending.

**Earlier evidence:** the 0.8 227-jar client completed JEI, inventory and merchant checks. Its 174 checks and previous source fingerprint remain historical evidence; the changed Gateway 16 source has its own new receipts.

**Started:** current full-pack spellcasting, familiar AI, equipment behavior, structure/loot balance, saved player-world migration and multiplayer. Prior JEI setup took about seven minutes. Somake 1.1.0 logs failed optional Born in Chaos effect-attribute adjustments; record separately from crashes. Thaumic's nonfatal resource metadata warning remains. The prior 55 optional recipe diagnostics are tracked in [recipe follow-up](modpack/new-magic/RECIPE_INTEGRATION_FOLLOWUP_0_8.md) until remeasured.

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
