"""Publish the current six-pack review without promoting static checks to gameplay certification."""
from pathlib import Path
import argparse,datetime,hashlib,json
from audit_six_pack_addon_linkage import ROOT

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--date',type=datetime.date.fromisoformat,default=datetime.date.today())
    options=parser.parse_args()
    out=ROOT/'build/current-compatibility-review';out.mkdir(parents=True,exist_ok=True)
    inputs={
        'quarantine':ROOT/'build/disabled-compatibility-status/AUDIT.json',
        'parity':ROOT/'build/disabled-compatibility-status/ONE_PRODUCT_PARITY.json',
        'native':ROOT/'build/six-pack-addon-linkage/SUMMARY.json',
        'instructions':out/'INSTRUCTION_TRIAGE.json',
        'active_mixin_warnings':ROOT/'build/disabled-compatibility-status/ACTIVE_MIXIN_WARNINGS.json',
        'new_candidates':ROOT/'build/addon-discovery-2026-11-16/DEEP_CONTENT_CANDIDATES.json',
        'new_candidate_reviews':ROOT/'build/addon-discovery-2026-11-16/DEEP_CONTENT_REVIEW.json',
        'runtime_trials':ROOT/'build/addon-discovery-2026-11-16/CONTENT_RUNTIME_TRIALS.json'}
    data={k:json.loads(p.read_text()) for k,p in inputs.items()}
    quarantine=data['quarantine'];parity=data['parity'];profiles=[]
    scroll_path=ROOT/'build/shoulder-scroll-refmap/ACCEPTANCE.json'
    scroll=json.loads(scroll_path.read_text()) if scroll_path.exists() else None
    installed_versions={r['identity'][0][1] for r in parity['installed']}
    scroll_accepted=scroll is not None and installed_versions=={scroll['version']} and scroll['result']['status'] in ('title_screen_confirmed','new_world_data_screen_confirmed')
    if scroll_accepted:
        inputs['scroll_runtime_repair']=scroll_path
    ink_paths={n:ROOT/f'build/ink-constructor-bridge/PACK{n}_ACCEPTANCE.json' for n in (1,3,4)}
    ink_records={n:json.loads(p.read_text()) for n,p in ink_paths.items() if p.exists()}
    ink_accepted=(len(ink_records)==3 and all(installed_versions=={r['version']}
        and r['result']['status']=='new_world_data_screen_confirmed'
        and (n==1 or r['installed']) for n,r in ink_records.items()))
    if ink_accepted:
        inputs.update({f'ink_runtime_pack_{n}':p for n,p in ink_paths.items()})
    assert len(data['native']['profiles'])==len(data['instructions']['profiles'])==6
    assert all(r['inventory_unchanged'] for r in data['native']['profiles'])
    for n,(native,instructions) in enumerate(zip(data['native']['profiles'],data['instructions']['profiles']),1):
        assert instructions['pack']==n
        profiles.append(dict(pack=n,**native,quarantined_copies=len(quarantine['profiles'][n-1]['quarantined']),
            instruction_linkage_findings=sum(bool(f['instruction_sites']) for a in instructions['archives'] for f in a['findings']),
            gameplay_certified=False))
    report=dict(date=options.date.isoformat(),fully_compatible=False,
        installed_product_parity_passed=not parity['unexpected_differences'],
        original_aether_beyond_ink_registration_accepted=ink_accepted,
        profiles=profiles,quarantined_copies=quarantine['remaining_copies'],quarantined_groups=quarantine['remaining_groups'],
        evidence_inputs={k:dict(path=str(p.relative_to(ROOT)),sha256=hashlib.sha256(p.read_bytes()).hexdigest()) for k,p in inputs.items()},
        acceptance_gaps=[f"Repair or version-route the {quarantine['remaining_groups']} remaining quarantined groups.",
            'Review actual instruction references against runtime bridges and exercise affected spell/entity paths.',
            ('Repair the Esoteric/Restrictions null-slot integration conflict. Shoulder Surfing scroll injection now has exact-product runtime reachability proof; live camera behavior still needs testing.' if scroll_accepted else 'Repair the recorded Esoteric/Restrictions and Shoulder Surfing integration defects.'),
            'Repair the separately recorded pack-1 recipe, advancement, tag and loot-data failures. The two verified cooking migrations cover only their exact inputs.',
            'Finish original-addon casting, time-stop, spell-effect and summon behavior plus multiplayer acceptance; restored startup is not behavior certification.',
            'Test casts, mastery, learning rules, spellbook absorption and orb application in the intended pack inventories.'],
        scope='Static inventory/API audits, exact-input isolated startup records and shared-product byte parity. Findings are review targets; optional/data-generation paths and runtime transformers can change their impact. No universal compatibility or gameplay certification.')
    (out/'READINESS.json').write_text(json.dumps(report,indent=2)+'\n')
    text=['# Compatibility readiness: '+options.date.strftime('%B %d, %Y'),'','**The six-pack compatibility build is not complete.** The same installed product passes byte parity across all six environments; that does not establish full addon behavior.','',
        '| Pack | Forge | Iron | Active jars | Iron-related archives | Archives with API findings | Quarantined copies |',
        '| --- | --- | --- | ---: | ---: | ---: | ---: |']
    for p in profiles:text.append(f"| {p['pack']} | {p['forge']} | {p['iron']} | {p['jars']} | {p['iron_related_archives']} | {p['archives_needing_review']} | {p['quarantined_copies']} |")
    if ink_accepted:
        text+=['','Aether Chronicles 1.0.1 and Beyond Legendary 1.2.2 are restored in packs 3 and 4. The shared native ink constructor preserves supplied item properties, rarity and lazy fluids. All eight original ink identities match the primary pack in full startup/fresh-world-setup trials. This verifies registration; ink use, spell gameplay and multiplayer remain pending.']
    text+=['','No explicit dependency range conflict or top-level duplicate ID was found. Nested dependency/version selection remains unresolved in the metadata audit; zero declared conflicts is not an all-clear.','',
        'Raw instruction findings describe original addon references before Arcane Horizons runtime transformations. The new shared bridge handles 23 reviewed native API calls in nine ADV Spell Arts, Power of the Void and IAS classes. Actual runtime and gameplay acceptance must be checked separately; do not treat a raw count as either confirmed crashes or confirmed repairs. Packs 5–6 also retain quarantined mods and gameplay gaps.','',
        'Travel Optics has a packaged runtime remapping bridge, so its old class reference needs transformed-bytecode/behavior review rather than automatic removal. Create Wizardry findings occur in a data-generation provider. Other references occur in spell effects and summoned-entity goal registration; reaching a title screen does not exercise those paths.','',
        '## Work before compatibility sign-off','']
    text += [f'{i}. {gap}' for i,gap in enumerate(report['acceptance_gaps'],1)]
    text+=['','## Additional content review','',
        'Blue Skies Spellbooks 1.0.0-beta adds four boss-book declarations but needs the absent Blue Skies mod. Kaelo’s Gems 1.3.0 adds Apotheosis gem definitions and needs absent Apotheosis; its gems are not Iron upgrade orbs. Iron & Nouveau 0.17.46 needs Ars Conflux 0.1.47+ while these packs have 0.1.27. Eclipse Arcana 1.5.1 passed an isolated pack-2 title-screen trial: 114 registered spells, 10 schools and 9 native spellbooks; all 114 spells passed the actual Grimoire catalog eligibility check. Casting, mastery, save/world loading and multiplayer remain unverified for this release. None of these four releases has been installed in an active pack.','',
        'Exact candidate hashes, dependency ranges and author file URLs: `build/addon-discovery-2026-11-16/DEEP_CONTENT_CANDIDATES.json`. Actual completed trials: `CONTENT_RUNTIME_TRIALS.json`.','',
        'Keep the current inventory stable while repairing these targets. Resume feature expansion and broad visual polish after the compatibility acceptance gaps are resolved. Research-only entries must never appear as functioning integrations in the book.','']
    (ROOT/'docs/testing/CURRENT_COMPATIBILITY_READINESS.md').write_text('\n'.join(text),encoding='utf-8')
    print(json.dumps(dict(fully_compatible=False,installed_product_parity_passed=report['installed_product_parity_passed'],
        quarantined_copies=report['quarantined_copies'],quarantined_groups=report['quarantined_groups'],profiles=6)))

if __name__=='__main__':main()
