# Recovered spell and equipment backlog — January 1–2, 2027

This is a reconstruction of **the owner's previously requested concepts** from August–December 2026, not a finished implementation specification. Earlier planning inventory distinguishes the separate "Iron Spells Missing Books & Armor" / pinnacle spell expansion track from Equipment & Grimoires. The owner asked us to remember these now; confirm scope before merging new spell content into the current mod. Keep the original names, revisions, balance unknowns and optional compatibility. Do not invent missing effects or IDs.

## Recovered Master Armor / historical Pinnacle implementation (January 1–2 addendum)

The owner provided the original armor and trial design sheets plus `SEC-3.2.0.jar`. See the [archived visual references, binary evidence and reuse gates](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/tree/5dcd87f30679d21700f705062f1d7f000f3859e8/docs/equipment/archive/2027-01-02-master-armor) on `scrap`. Static inspection confirms 11 historical Pinnacle school sets, 44 armor pieces and 44 accompanying staff/blade/book/relic items with item model/texture/recipe files, 11 worn armor geometry/texture pairs, 22 fallback layer textures, school-specific Trialbound/keeper assets and progression classes. This corrects the earlier uncertainty: we **did attempt and package** school-themed armor, equipment and trials, rather than only proposing it. No separately master-named armor set was identified. The old archive is not proof of current feature availability, successful gameplay or final approved design. Some ideas were scrapped; exact selection deferred to owner. Do not reintroduce them automatically. Current experimental convergence and addon rune development stays unchanged.

## Pinnacle spell names and recovered design intent

| School | Original name | Recovered design direction (not a current implementation specification) |
|---|---|---|
| Blood | Necromantic Wrath (later rename/idea: **Army of Darkness**) | Earlier design: sacrifice health, summon blood-bound undead, collapse summons onto marked target; expanded summoning. Final values and exact revised naming need confirmation. |
| Ender | Dimensional Shift | Intangible, no weapon damage while shifted; remove portal cooldown and grant portal-explosion immunity. Older fracture/detonation idea needs confirmation; must not depend on the now-scrapped Forgotten Realm. |
| Evocation | Hollow Voice | Poison, silence and spectral fangs; **remove** delayed giant attack. |
| Fire | Burning Soul | Mobile inferno / empowered fire spells; previous soul-fire burst concept; ends with Weakness and Slowness. Exact balance TBD. |
| Holy | God's Judgement | Earlier design: targeted delayed divine-light pillars, damage hostiles/undead, heal/cleanse allies. Final mechanics TBD. |
| Nature | Gaia's Call | Summon three mossy golems with 250 health each (historical request), roots/slows enemies. Balance and visual original assets TBD. |
| Eldritch | They Look Back | Void Madness, glowing ground eyes, ghosts and one original stalker-like entity. Respect optional provider and forbidden-learning requirements; no copied boss/creature assets or forced unlock. |
| Lightning | Raging Maelstrom | Storm follows caster, lightning hits enemies, strengthens Lightning spells. |
| Ice | Frozen Eclipse | Darken/freeze/slow, grant ice armor; frozen enemy kills shatter nearby foes. |
| Aqua (optional) | Ocean's Depths | Drowning effect; underwater, hostile entities in water within 10 blocks take damage. Resolve actual provider identity; multiple Aqua school namespaces exist. |
| Wind (optional) | Eye of the Storm | Storm spell that **cannot grief blocks**; exact mechanics TBD. |

These eleven names were recovered from the owner's past spell design conversation. Spell levels, mana, cooldown, damage, charge times, boss/ritual requirements, multiplayer checks, provider-specific implementations and artwork are not finalized here. User wants progression past old original level limits and support for Mythic/Ancient/Divine tier inks; preserve native and addon rarity, learning, research, crafting, cap and unlock rules. Observed example: Dark Lightning (Lightning, Legendary, 15/15) and Finality Bolt (Finality, Legendary, 14/18) with native research gating. Do not create global unlocking, forced research or third-party patches.

## Existing authored gear (confirmed in source and 187a2b1 archive)
- **Stormbound Codex**: 12 slots, Lightning identity; current Java: +10% Lightning power, +10% spell resistance, +200 mana (historic initial figures were different; current source wins).
- **Forbidden Grimoire**: 12 slots, Eldritch, +10% Eldritch power, +200 mana in current Java.
- **Eldritch Seer armor**: hood, robes/chestplate, leggings, boots registered in `ModItems.java`, all four recipes in JAR, native imbuable armor and GeckoLib renderer. Preserve recognizable working texture/model. No new armor stat changes authorized here.
- Master Grimoire, accessory slot upgrade, twelve Insight crystal denominations present in `ModItems.java`.
- Base provider already includes named sets such as Pyromancer, Cryomancer, Electromancer, Priest, Cultist, Archevoker, Shadow-Walker and other mage sets. Audit actual affinities and installed addon equipment before adding duplicate sets. Item names alone are not proof of school coverage.

## Original equipment direction (owner requested, not all designs finalized)
- Missing high-level school spellbooks and armor first; theme each school, cover all applicable installed schools using stable namespaced registry IDs and school-equivalent variants. Keep the same school parity standard established for Grimoire pages, runestones and chalk. New equipment should reinforce discovery, crafting, combat and exploration, not make the Master Grimoire the only important item.
- Original custom armor, weapons, shields, tools, Elytra, horse armor, staffs, mobs and bosses are future directions. Fully custom Master Staff uses compatible staff base + elemental school gems/sockets + meaningful ritual to ascend to Master Staff; final acquisition and balance TBD. No requirement to overwrite other mods' armor or staff items.
- Prior proposed armor themes (not owner-approved final item names): Pyromancer, Frozen Sovereign, Stormcaller, Radiant Guardian, Bloodbound, Arcane Battlemage, Astral Knight, Verdant Warden, Forbidden Eldritch. Some overlap native item names; verify and rename original sets only when user approves.
- Historical upgrade orb proposals: stacking by school and resistance milestones, +100% power / +50% matching resistance and +350% mana/protection were discussed; do not change current live cap formulas just from historical notes. Verify actual latest native behavior and user intent before implementation.
- Tie future acquisition to **Overworld** school ruins, chapel, trials, crafting and rituals, not Forgotten Realm progression (now scrapped). Potential lore bosses and unique drops are not a license to bypass the native learning rules.

## Engineering order proposal, pending scope confirmation
1. Inventory actual registered schools, their books, native armor and orb recipes; distinguish existing vs missing vs addon absent. Use the live audit report and source verification rather than assuming every school needs a new set.
2. Design reusable school-affinity/upgrade architecture for gear and one complete set of variants per applicable school. Keep models and textures original and distinguish quality/behavior acceptance. No placeholder claim of full coverage.
3. Approve spell mechanics, effects, names and balance per school, then implement an original Pinnacle progression with native research constraints, no destructive block grief, multiplayer, persistence and optional provider tests.
4. Implement the Master Staff and later school-themed mobs/bosses once equipment and Overworld discovery are stable. Do not silently merge the separate old project into this mod.
