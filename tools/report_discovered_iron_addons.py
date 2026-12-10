"""Build the evidence-backed discovery shortlist; never activates candidates."""
from pathlib import Path
import json

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'build/addon-discovery-2026-11-12'
# Content descriptions come from cached author project pages. Routes are our test recommendations.
NOTES={
 'arcanists-equipage':('First batch','1 first; then 2–5; not 6 with this release',
    'Magic armor and weapons, including an imbued hammer. Strong coverage for Build Planning, comparison, appraisal and native attributes.',
    'Requires Forge 47.4+. Verify chestplate imbuement, Curios, repair and upgrade capacity; no new school is claimed.'),
 'chixozhmixs-bard-armor':('First batch','2 first; then 1; other packs need a matching Familiars release',
    'Bard armor and Heart of a Bard strengthen Alshanex’s sound-school and cooperative support coverage.',
    'Author requires Alshanex’s Familiars although the jar omits that requirement. Current armor references are absent in Iron 3.4.'),
 'flowery-spells':('First batch','1 first; expand only after casting and balance checks',
    'Attack, ally-buff and enemy-debuff spells provide varied mastery, targeting, healing and bestiary cases.',
    'Author lists transformation and AI-control mechanics, including a projectile still in testing. No dedicated new school is inferred from the theme.'),
 'create-enhanced-mastery':('First batch','2 first, with its installed Create version verified',
    'Create recipes automate essence, salvage, runes and upgrade orbs; useful acquisition-route and economy coverage.',
    'New spells and spell groups are FUTURE PLANS, not implemented features. Verify recipe serializers and ingredients against actual Create releases.'),
 'iss-food-spelling':('First batch','1 first; expand after indirect-casting checks',
    'Arcane-Anvil-imbued food casts its spell when consumed. Useful coverage for alternative casting and item data.',
    'Check one meal produces one successful cast/mastery event, real mana/cooldown rules, stack variants, inventory recovery and no refund loop.'),
 'atlas-additions':('Legacy-content priority','5 first; modern 1–4 require adapter review; 6 has an author Forge-floor mismatch',
    'School-themed spellbooks, staves, weapons and a Curio fill equipment gaps.',
    'Latest jar references removed SimpleAttributeCurio in modern Iron. Author says Forge 47.4.0 despite looser jar metadata. This is unrelated to Spell’s Atlas.'),
 'osmiums-magic':('Legacy-content priority','5 first; 6 exploratory; modern 1–4 require adapter review',
    'Tiered ring reinforcement, ring synthesis and a curse spell deepen equipment and crafting routes.',
    'Latest jar references removed SimpleAttributeCurio in modern Iron. Keep its reinforcement and synthesis rules authoritative; inspect balance before shop valuation.'),
 'ima':('Legacy-content priority','5 first; 6 exploratory; modern 1–4 require adapter review',
    'Party-support spells are useful for healing, ally targeting, practical trials, mentorship and multiplayer records.',
    'References old CastTargetingData absent in modern Iron. Verify its unusual dependency ranges and installed animation/library versions.'),
 'wizard-samurai-irons-spells-addon':('Legacy-content priority','5 first; modern 1–4 require adapter review; 6 fails declared Iron minimum',
    'Samurai spellbook, katanas and mage armor connect spellblade equipment with Samurai Dynasty.',
    'Requires Samurai Dynasty and Iron 3.4.0.4+. Latest jar references removed SimpleAttributeCurio in modern Iron.'),
 'magic-circles-isas-addon':('Visual test candidate','latest 1.2.2 for 1–4; separately staged 1.0.0 for 5–6',
    'Client-only casting circles add visual feedback with school-derived colors.',
    'No new spells or schools. Current release requires Iron 3.15+. Author identifies 1.0.0 for older Iron; its native static scan is clear for 5 and 6. Check Oculus, rendering and FPS.'),
 'woodwalkers-spellbooks':('Conditional mechanic','1–3 exploratory; install required Woodwalkers only in an isolated test',
    'An XP-costed Shapeshifting spell records and uses creature forms.',
    'Woodwalkers is missing in all six. Latest jar requires Iron 3.15.6+. Author only claims Forge 47.3.33, which none of the six currently uses; loader adaptation remains unverified.'),
 'irons-hexes':('Experimental bridge','1–3 exploratory; not current 4–6',
    'Hex Casting patterns can drive Iron spell mechanics; useful cross-magic integration coverage.',
    'Author labels it alpha and unbalanced. Requires Hex Casting and Iron 3.15.1+. Do not equate pattern execution with a valid native cast without proof.'),
 'mobbility-addon-irons-spells-n-spellbooks':('Conditional AI stress test','2 first after adding required Mobbility in isolation',
    'Player-style spellcasting mobs exercise animations, mana, cooldowns and combat AI.',
    'Mobbility is missing in all packs. Four missing native references in each Iron 3.4 lane. Check interactions with existing caster AI and summon ownership.'),
 'arknights-origins-originium-arts':('Conditional Origins integration','2 first; possible 1–5; current 6 fails Forge minimum',
    'Origins-linked magic pairings exercise player ability restrictions and school specialization.',
    'Requires Origins and Forge 47.4+. Origins powers are not automatically new Iron schools; preserve their casting restrictions.'),
 'spelltrigger':('Conditional alternative-casting bridge','2 first; current release targets only 1–2',
    'Arcane-Anvil-imbued TaCZ guns trigger spells on hits, including sustained spell mechanics.',
    'Requires Iron 3.16.2+ and TaCZ 1.1.8-hotfix+; author tested hotfix-r3. Test pellets, piercing, sustained casts, ammo, mana and cooldowns. Do not initially combine with IronsArms.'),
 'ironsarms':('Conditional alternative-casting bridge','1 first separately from Spell Trigger; possible 1–3',
    'Spell-imbued ammo boxes store mana and provide a separate gun casting path.',
    'Author requires CastLib and ArmsLib beyond the visible top-level mandatory declarations. Check their resolved versions and nested libraries. Latest release requires Iron 3.15.6+.'),
 'elemental-attack-damage-compat-for-irons-spells-and-spellbooks':('Controlled damage-pipeline test','2 first with baseline damage measurements',
    'Elemental weapon/spell attributes, crits and resistance interactions exercise equipment comparison and damage reporting.',
    'Changes damage arithmetic. Test stacking against Apotheosis, Mine and Slash and Arcane Horizons; retain native vs added bonuses separately.'),
 'unraveling-the-spells':('Controlled progression test','2 first; latest release only 1–4',
    'School/spell learning and configurable conflicts test whether Grimoire discovery respects native unlock rules.',
    'Not a default second progression system for all packs. Author recommends/requires AnimLib 1.0.2 for current operation while jar marks it optional. No Grimoire path may bypass learning restrictions.'),
 'astralrail-cube':('Experimental content','2 isolated first; current Iron requirement excludes 5–6',
    'Magic gear, custom crafting, blocking and health mechanics broaden recipe and combat coverage.',
    'Kotlin for Forge is missing in all six. Powerful block-breaking and damage-negation mechanics need save-safe gameplay and balance tests.'),
 'bio-add':('Conditional equipment integration','2 only after selecting required parent-mod integrations',
    'Sculk materials and optional Biomancy, Tetra, SlashBlade and Tinkers integrations provide acquisition and gear routes.',
    'Broad sparse metadata is not evidence all optional content loads safely. Only expose acquisition paths with their real parent mods and recipes available.'),
 'aces-spell-utils':('Developer dependency','1–2 when an addon actually needs it',
    'Library for addon authors; potentially useful passive spellbook abstractions.',
    'Not a standalone content recommendation. Current release requires Iron 3.16; missing API references were found in older lanes.'),
}


def main():
    staged=json.loads((OUT/'STAGED_CANDIDATES.json').read_text())
    native=json.loads((OUT/'STATIC_NATIVE_API_REVIEW.json').read_text())
    ranges=json.loads((OUT/'DECLARED_RANGE_REVIEW.json').read_text())
    inventory=json.loads((OUT/'LOCAL_INVENTORY.json').read_text())
    report=['# Iron addon discovery and six-pack test plan — 2026-11-12','',
      'Research completed; candidates staged outside all profiles. No new candidate was installed, no existing addon disabled, and no Forge assignment changed by this run.', '',
      '## Evidence and scope','',
      '- Surveyed 88 Modrinth projects with Forge 1.20.1 releases, plus targeted author/CurseForge checks and a separate Iron’s Restrictions lookup.',
      '- Compared 2,090 local archive observations across active jars, disabled files and preserved crash originals: 413 distinct local mod IDs.',
      '- Downloaded 24 latest candidate jars plus one historical Magic Circles release. All 25 match author-published hashes and pass ZIP integrity checks.',
      '- Of the 24 latest candidates, 21 have mod IDs absent from that local inventory. Three are already known: Obsidian Arsenal, More Interaction and Iron’s Restrictions.',
      '- Checked 462 declared mandatory requirements against six pack inventories; 419 had resolvable versions for Maven evaluation, 31 checks rejected the installed version, and 19 requirements were absent. Remaining checks have unresolved manifest versions. Counts overlap candidate/pack pairs and are not unique broken mods.',
      '- Inspected native Iron class/method/field references across all six lanes without executing addon code. This identifies concrete API review targets; a clear result is NOT runtime compatibility certification.',
      '- This is a bounded search, not proof that every public, private or unindexed addon has been discovered.', '',
      '## Existing six-pack lanes','',
      '| Pack | Forge | Iron | Latest staged jars without static native findings |','|---|---|---|---|']
    for lane in native:
        clear=sum(not r['review_findings'] and not r['parse_errors'] for r in lane['candidates'])
        report.append(f"| {lane['pack']} | {lane['forge']} | {lane['iron']} | {clear}/24 (not a runtime pass) |")
    report+=['','## Prioritized new identities','',
      'Pack destinations below are proposed isolated test order, not authorization evidence that an untested jar already works. Preserve existing modern and historical baselines.', '',
      '| # | Addon / exact staged release | Priority and proposed destination | What it contributes | Required review |',
      '|---|---|---|---|---|']
    machine=[]
    for index,(slug,notes) in enumerate(NOTES.items(),1):
        candidate=next(r for r in staged if r['slug']==slug)
        priority,route,benefit,caution=notes
        project=json.loads((OUT/(slug+'-project.json')).read_text())
        report.append(f"| {index} | [{project['title']}]({candidate['version_url']}) — {candidate['version']} | {priority}; {route} | {benefit} | {caution} |")
        lane_summary=[]
        for lane in native:
            check=next(r for r in lane['candidates'] if r['slug']==slug)
            checks=[r for r in ranges if r['pack']==lane['pack'] and r['slug']==slug]
            lane_summary.append(dict(pack=lane['pack'],native_findings=len(check['review_findings']),
                                     parse_errors=len(check['parse_errors']),
                                     declared_requirement_issues=[r for r in checks if r['result']!='declared_range_satisfied']))
        machine.append(dict(slug=slug,priority=priority,proposed_test_route=route,benefit=benefit,
                            review=caution,installed=False,runtime_verified=False,lanes=lane_summary))
    report+=['','## Concrete API repair opportunities','',
      'Atlas’ Additions, Osmium’s Magic and Wizard Samurai reference `item/curios/SimpleAttributeCurio`, which is absent in the four modern Iron lanes. IMA references the old `capabilities/magic/CastTargetingData`, also absent there. Their older API surface is present in the legacy lanes; dependency floors and native behavior still need separate review.', '',
      'Bard Armor references `AttributeContainer` and an armor constructor absent in both Iron 3.4 lanes. Mobbility uses newer AI/SummonManager APIs. Ace’s Spell Utils references `ARCANE_SHACKLE_SPELL` absent in 3.15 and several missing 3.4 types. These are adapter/backport targets, not reasons to remove unrelated addons.', '',
      'Several jars declare only Forge/Minecraft while their author pages describe additional required mods. The saved dependency-presence lists are therefore incomplete by design; author requirements and runtime class linkage take precedence over an empty metadata conflict list.', '',
      '## New schools and orbs: avoid duplicate discoveries','',
      'The packs already contain major high-value school expansions: Eclipse Arcana, Cursed School, Curse Spells, Esoteric Spells, Geomancy Plus, Wind Spellbooks and Chronomancy. Re-audit their actual registries and Grimoire integration before mistaking a missing book entry for a missing addon. Cursed School and Curse Spells are distinct projects.', '',
      'Obsidian Arsenal is already present. Its newly researched published release advertises Obsidian, Hellfire and Plasma schools, but it is a VERSION REVIEW, not a new installation. Do not replace a repaired local copy based only on a matching version label or filename.', '',
      'Create: Enhanced Mastery offers orb crafting routes, not new orb mechanics. Iron’s Restrictions is already known locally and adds learning/rarity-orb progression; keep those orb semantics separate from equipment-upgrade capacity.', '',
      'Tunes n’ Tomes / Melodic School was rejected for this batch because the inspected author listing targets NeoForge 1.21.1. An attractive school name is insufficient without an actual Forge 1.20.1 release.', '',
      '## First compatibility batch after discovery','',
      '1. Arcanist’s Equipage in an isolated pack-1 copy: equipment, imbuement, native attributes and shop valuation.',
      '2. Bard Armor in an isolated pack-2 copy with the installed Familiars build: sound attributes and ally buffs.',
      '3. Flowery Spells in an isolated pack-1 copy: successful-cast mastery, healing attribution and transformations.',
      '4. Create: Enhanced Mastery in an isolated pack-2 copy: recipe validity, orb provenance and acquisition routes.',
      '5. Food Spelling in an isolated pack-1 copy: indirect casting, one-event accounting, food variants and consumption.', '',
      'In parallel test planning (not new agent work), prioritize Atlas, Osmium and IMA in the legacy lanes. They specifically strengthen old-addon support rather than turning every profile into the same modern pack.', '',
      'Every candidate must pass dependency resolution, full native startup, world load/reload, dedicated-server startup where applicable, representative casting/equipment/recipe behavior, and save/reconnect checks before being called compatible. Then verify Grimoire registry discovery, school grouping, mastery, provenance, item appraisal, economy and unlock enforcement. Check client-only cosmetics separately.', '',
      '## Evidence files','',
      'All JSON and staged jars: `build/addon-discovery-2026-11-12/`.',
      'Core reports: `STAGED_CANDIDATES.json`, `STATIC_NATIVE_API_REVIEW.json`, `DECLARED_RANGE_REVIEW.json`, `LEGACY_MAGIC_CIRCLES_API_REVIEW.json`, `RECOMMENDATIONS.json`.',
      'Author descriptions, release histories, URLs and hashes are cached per project. Static findings include exact source classes and missing API symbols.', '']
    target=ROOT/'docs/testing/IRON_ADDON_DISCOVERY_2026_11_12.md'
    target.write_text('\n'.join(report),encoding='utf-8')
    (OUT/'RECOMMENDATIONS.json').write_text(json.dumps(machine,indent=2)+'\n')
    assert len(machine)==21
    assert all(next(r for r in staged if r['slug']==x['slug'])['new_mod_identity'] for x in machine)
    assert len(inventory)==2090
    print(str(target))


if __name__=='__main__':main()
