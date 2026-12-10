# Iron addon discovery and six-pack test plan — 2026-11-12

Research completed; candidates staged outside all profiles. No new candidate was installed, no existing addon disabled, and no Forge assignment changed by this run.

## Evidence and scope

- Surveyed 88 Modrinth projects with Forge 1.20.1 releases, plus targeted author/CurseForge checks and a separate Iron’s Restrictions lookup.
- Compared 2,090 local archive observations across active jars, disabled files and preserved crash originals: 413 distinct local mod IDs.
- Downloaded 24 latest candidate jars plus one historical Magic Circles release. All 25 match author-published hashes and pass ZIP integrity checks.
- Of the 24 latest candidates, 21 have mod IDs absent from that local inventory. Three are already known: Obsidian Arsenal, More Interaction and Iron’s Restrictions.
- Checked 462 declared mandatory requirements against six pack inventories; 419 had resolvable versions for Maven evaluation, 31 checks rejected the installed version, and 19 requirements were absent. Remaining checks have unresolved manifest versions. Counts overlap candidate/pack pairs and are not unique broken mods.
- Inspected native Iron class/method/field references across all six lanes without executing addon code. This identifies concrete API review targets; a clear result is NOT runtime compatibility certification.
- This is a bounded search, not proof that every public, private or unindexed addon has been discovered.

## Existing six-pack lanes

| Pack | Forge | Iron | Latest staged jars without static native findings |
|---|---|---|---|
| 1 | 47.4.10 | 3.16.3 | 20/24 (not a runtime pass) |
| 2 | 47.4.28 | 3.16.3 | 20/24 (not a runtime pass) |
| 3 | 47.4.0 | 3.15.6 | 19/24 (not a runtime pass) |
| 4 | 47.4.0 | 3.15.0 | 19/24 (not a runtime pass) |
| 5 | 47.4.0 | 3.4.0.11 | 15/24 (not a runtime pass) |
| 6 | 47.2.20 | 3.4.0 | 14/24 (not a runtime pass) |

## Prioritized new identities

Pack destinations below are proposed isolated test order, not authorization evidence that an untested jar already works. Preserve existing modern and historical baselines.

| # | Addon / exact staged release | Priority and proposed destination | What it contributes | Required review |
|---|---|---|---|---|
| 1 | [Arcanist's Equipage](https://modrinth.com/mod/arcanists-equipage/version/hCy7gEuT) — 1.0.2-20.1 | First batch; 1 first; then 2–5; not 6 with this release | Magic armor and weapons, including an imbued hammer. Strong coverage for Build Planning, comparison, appraisal and native attributes. | Requires Forge 47.4+. Verify chestplate imbuement, Curios, repair and upgrade capacity; no new school is claimed. |
| 2 | [Chixozhmix's Bard Armor](https://modrinth.com/mod/chixozhmixs-bard-armor/version/S7Jyyl3d) — 0.5.0-1.20.1 | First batch; 2 first; then 1; other packs need a matching Familiars release | Bard armor and Heart of a Bard strengthen Alshanex’s sound-school and cooperative support coverage. | Author requires Alshanex’s Familiars although the jar omits that requirement. Current armor references are absent in Iron 3.4. |
| 3 | [flowery spells](https://modrinth.com/mod/flowery-spells/version/HTfXsnjN) — 1.0.0 | First batch; 1 first; expand only after casting and balance checks | Attack, ally-buff and enemy-debuff spells provide varied mastery, targeting, healing and bestiary cases. | Author lists transformation and AI-control mechanics, including a projectile still in testing. No dedicated new school is inferred from the theme. |
| 4 | [Create: Enhanced Mastery](https://modrinth.com/mod/create-enhanced-mastery/version/uCI0GdFn) — 1.0.0 | First batch; 2 first, with its installed Create version verified | Create recipes automate essence, salvage, runes and upgrade orbs; useful acquisition-route and economy coverage. | New spells and spell groups are FUTURE PLANS, not implemented features. Verify recipe serializers and ingredients against actual Create releases. |
| 5 | [ISS: Food Spelling](https://modrinth.com/mod/iss-food-spelling/version/itqDAw8T) — 1.0.1 | First batch; 1 first; expand after indirect-casting checks | Arcane-Anvil-imbued food casts its spell when consumed. Useful coverage for alternative casting and item data. | Check one meal produces one successful cast/mastery event, real mana/cooldown rules, stack variants, inventory recovery and no refund loop. |
| 6 | [Atlas' Additions](https://modrinth.com/mod/atlas-additions/version/6p4UKcRE) — 1.3 | Legacy-content priority; 5 first; modern 1–4 require adapter review; 6 has an author Forge-floor mismatch | School-themed spellbooks, staves, weapons and a Curio fill equipment gaps. | Latest jar references removed SimpleAttributeCurio in modern Iron. Author says Forge 47.4.0 despite looser jar metadata. This is unrelated to Spell’s Atlas. |
| 7 | [Osmium's Magic](https://modrinth.com/mod/osmiums-magic/version/wOcg3P1f) — 1.0.5 | Legacy-content priority; 5 first; 6 exploratory; modern 1–4 require adapter review | Tiered ring reinforcement, ring synthesis and a curse spell deepen equipment and crafting routes. | Latest jar references removed SimpleAttributeCurio in modern Iron. Keep its reinforcement and synthesis rules authoritative; inspect balance before shop valuation. |
| 8 | [IMA](https://modrinth.com/mod/ima/version/puYuSlVz) — 1.20.1-1.0.0 | Legacy-content priority; 5 first; 6 exploratory; modern 1–4 require adapter review | Party-support spells are useful for healing, ally targeting, practical trials, mentorship and multiplayer records. | References old CastTargetingData absent in modern Iron. Verify its unusual dependency ranges and installed animation/library versions. |
| 9 | [Wizard Samurai - Iron's Spells Addon](https://modrinth.com/mod/wizard-samurai-irons-spells-addon/version/Uk2HLdUj) — 1.5 | Legacy-content priority; 5 first; modern 1–4 require adapter review; 6 fails declared Iron minimum | Samurai spellbook, katanas and mage armor connect spellblade equipment with Samurai Dynasty. | Requires Samurai Dynasty and Iron 3.4.0.4+. Latest jar references removed SimpleAttributeCurio in modern Iron. |
| 10 | [Magic Circles - ISAS Addon](https://modrinth.com/mod/magic-circles-isas-addon/version/QYfxeQKa) — 1.2.2-1.20.1 | Visual test candidate; latest 1.2.2 for 1–4; separately staged 1.0.0 for 5–6 | Client-only casting circles add visual feedback with school-derived colors. | No new spells or schools. Current release requires Iron 3.15+. Author identifies 1.0.0 for older Iron; its native static scan is clear for 5 and 6. Check Oculus, rendering and FPS. |
| 11 | [Woodwalkers Spellbooks](https://modrinth.com/mod/woodwalkers-spellbooks/version/jsL2DH9l) — 0.3.2-BETA | Conditional mechanic; 1–3 exploratory; install required Woodwalkers only in an isolated test | An XP-costed Shapeshifting spell records and uses creature forms. | Woodwalkers is missing in all six. Latest jar requires Iron 3.15.6+. Author only claims Forge 47.3.33, which none of the six currently uses; loader adaptation remains unverified. |
| 12 | [Iron's Hexes](https://modrinth.com/mod/irons-hexes/version/2VqwI0Eu) — 0.1-1.20.1 | Experimental bridge; 1–3 exploratory; not current 4–6 | Hex Casting patterns can drive Iron spell mechanics; useful cross-magic integration coverage. | Author labels it alpha and unbalanced. Requires Hex Casting and Iron 3.15.1+. Do not equate pattern execution with a valid native cast without proof. |
| 13 | [Mobbility [Addon: Iron's Spells 'n Spellbooks]](https://modrinth.com/mod/mobbility-addon-irons-spells-n-spellbooks/version/yT1Z6eeH) — 1.0.1 | Conditional AI stress test; 2 first after adding required Mobbility in isolation | Player-style spellcasting mobs exercise animations, mana, cooldowns and combat AI. | Mobbility is missing in all packs. Four missing native references in each Iron 3.4 lane. Check interactions with existing caster AI and summon ownership. |
| 14 | [Arknights origins originium arts](https://modrinth.com/mod/arknights-origins-originium-arts/version/WNJeWipJ) — 1.0.2-1.20.1 | Conditional Origins integration; 2 first; possible 1–5; current 6 fails Forge minimum | Origins-linked magic pairings exercise player ability restrictions and school specialization. | Requires Origins and Forge 47.4+. Origins powers are not automatically new Iron schools; preserve their casting restrictions. |
| 15 | [SpellTrigger](https://modrinth.com/mod/spelltrigger/version/Dmiyxsyq) — 1.2.0 | Conditional alternative-casting bridge; 2 first; current release targets only 1–2 | Arcane-Anvil-imbued TaCZ guns trigger spells on hits, including sustained spell mechanics. | Requires Iron 3.16.2+ and TaCZ 1.1.8-hotfix+; author tested hotfix-r3. Test pellets, piercing, sustained casts, ammo, mana and cooldowns. Do not initially combine with IronsArms. |
| 16 | [[TaCZ] IronsArms - Iron's Spells & Timeless and Classics Zero](https://modrinth.com/mod/ironsarms/version/vCgTgKQC) — 3.0.6 | Conditional alternative-casting bridge; 1 first separately from Spell Trigger; possible 1–3 | Spell-imbued ammo boxes store mana and provide a separate gun casting path. | Author requires CastLib and ArmsLib beyond the visible top-level mandatory declarations. Check their resolved versions and nested libraries. Latest release requires Iron 3.15.6+. |
| 17 | [Elemental Attack Damage Compat For Iron's Spells and Spellbooks](https://modrinth.com/mod/elemental-attack-damage-compat-for-irons-spells-and-spellbooks/version/rcjRZAlt) — 1.2.5-1.20.1 | Controlled damage-pipeline test; 2 first with baseline damage measurements | Elemental weapon/spell attributes, crits and resistance interactions exercise equipment comparison and damage reporting. | Changes damage arithmetic. Test stacking against Apotheosis, Mine and Slash and Arcane Horizons; retain native vs added bonuses separately. |
| 18 | [Spellbooks: Unraveling the Spells](https://modrinth.com/mod/unraveling-the-spells/version/C7qoUTkm) — 1.3.0a | Controlled progression test; 2 first; latest release only 1–4 | School/spell learning and configurable conflicts test whether Grimoire discovery respects native unlock rules. | Not a default second progression system for all packs. Author recommends/requires AnimLib 1.0.2 for current operation while jar marks it optional. No Grimoire path may bypass learning restrictions. |
| 19 | [Astralrail Cube](https://modrinth.com/mod/astralrail-cube/version/rkE1E8fj) — 2.4 | Experimental content; 2 isolated first; current Iron requirement excludes 5–6 | Magic gear, custom crafting, blocking and health mechanics broaden recipe and combat coverage. | Kotlin for Forge is missing in all six. Powerful block-breaking and damage-negation mechanics need save-safe gameplay and balance tests. |
| 20 | [bio add](https://modrinth.com/mod/bio-add/version/ADJA6Kph) — 0.0.6 | Conditional equipment integration; 2 only after selecting required parent-mod integrations | Sculk materials and optional Biomancy, Tetra, SlashBlade and Tinkers integrations provide acquisition and gear routes. | Broad sparse metadata is not evidence all optional content loads safely. Only expose acquisition paths with their real parent mods and recipes available. |
| 21 | [Ace's Spell Utils](https://modrinth.com/mod/aces-spell-utils/version/1UVDd67n) — 1.1.0-1.20.1 | Developer dependency; 1–2 when an addon actually needs it | Library for addon authors; potentially useful passive spellbook abstractions. | Not a standalone content recommendation. Current release requires Iron 3.16; missing API references were found in older lanes. |

## Concrete API repair opportunities

Atlas’ Additions, Osmium’s Magic and Wizard Samurai reference `item/curios/SimpleAttributeCurio`, which is absent in the four modern Iron lanes. IMA references the old `capabilities/magic/CastTargetingData`, also absent there. Their older API surface is present in the legacy lanes; dependency floors and native behavior still need separate review.

Bard Armor references `AttributeContainer` and an armor constructor absent in both Iron 3.4 lanes. Mobbility uses newer AI/SummonManager APIs. Ace’s Spell Utils references `ARCANE_SHACKLE_SPELL` absent in 3.15 and several missing 3.4 types. These are adapter/backport targets, not reasons to remove unrelated addons.

Several jars declare only Forge/Minecraft while their author pages describe additional required mods. The saved dependency-presence lists are therefore incomplete by design; author requirements and runtime class linkage take precedence over an empty metadata conflict list.

## New schools and orbs: avoid duplicate discoveries

The packs already contain major high-value school expansions: Eclipse Arcana, Cursed School, Curse Spells, Esoteric Spells, Geomancy Plus, Wind Spellbooks and Chronomancy. Re-audit their actual registries and Grimoire integration before mistaking a missing book entry for a missing addon. Cursed School and Curse Spells are distinct projects.

Obsidian Arsenal is already present. Its newly researched published release advertises Obsidian, Hellfire and Plasma schools, but it is a VERSION REVIEW, not a new installation. Do not replace a repaired local copy based only on a matching version label or filename.

Create: Enhanced Mastery offers orb crafting routes, not new orb mechanics. Iron’s Restrictions is already known locally and adds learning/rarity-orb progression; keep those orb semantics separate from equipment-upgrade capacity.

Tunes n’ Tomes / Melodic School was rejected for this batch because the inspected author listing targets NeoForge 1.21.1. An attractive school name is insufficient without an actual Forge 1.20.1 release.

## First compatibility batch after discovery

1. Arcanist’s Equipage in an isolated pack-1 copy: equipment, imbuement, native attributes and shop valuation.
2. Bard Armor in an isolated pack-2 copy with the installed Familiars build: sound attributes and ally buffs.
3. Flowery Spells in an isolated pack-1 copy: successful-cast mastery, healing attribution and transformations.
4. Create: Enhanced Mastery in an isolated pack-2 copy: recipe validity, orb provenance and acquisition routes.
5. Food Spelling in an isolated pack-1 copy: indirect casting, one-event accounting, food variants and consumption.

In parallel test planning (not new agent work), prioritize Atlas, Osmium and IMA in the legacy lanes. They specifically strengthen old-addon support rather than turning every profile into the same modern pack.

Every candidate must pass dependency resolution, full native startup, world load/reload, dedicated-server startup where applicable, representative casting/equipment/recipe behavior, and save/reconnect checks before being called compatible. Then verify Grimoire registry discovery, school grouping, mastery, provenance, item appraisal, economy and unlock enforcement. Check client-only cosmetics separately.

## Evidence files

All JSON and staged jars: `build/addon-discovery-2026-11-12/`.
Core reports: `STAGED_CANDIDATES.json`, `STATIC_NATIVE_API_REVIEW.json`, `DECLARED_RANGE_REVIEW.json`, `LEGACY_MAGIC_CIRCLES_API_REVIEW.json`, `RECOMMENDATIONS.json`.
Author descriptions, release histories, URLs and hashes are cached per project. Static findings include exact source classes and missing API symbols.
