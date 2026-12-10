"""Categorize installed, restored, quarantined and newly researched addon evidence."""
from pathlib import Path
import hashlib,json
from run_compatibility_profile import source_hash
from check_pack_versions import scan
ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'build/current-compatibility-review'

def read(path):return json.loads((ROOT/path).read_text(encoding='utf-8'))
def main():
    identities=read('build/current-compatibility-review/ACTIVE_MOD_IDENTITIES.json')
    names={row['id']:row.get('name',row['id']) for row in identities}
    identities=[]
    for number in range(1,7):
        profile=ROOT.parents[2]/('magic play test'+(' '+str(number) if number>1 else ''))
        records,_,_=scan(profile/'mods')
        identities.extend(dict(pack=number,id=row['id'],name=names.get(row['id'],row['id']),version=row['version'],file=row['jar'])
            for row in records if row['depth']==0)
    (OUT/'ACTIVE_MOD_IDENTITIES.json').write_text(json.dumps(identities,indent=2)+'\n')
    native=[read('build/six-pack-addon-linkage/magic_play_test'+('_'+str(n) if n>1 else '')+'.json') for n in range(1,7)]
    audit=read('build/disabled-compatibility-status/AUDIT.json')
    ledger=read('build/addon-backports/RESTORATION_LEDGER.json')
    installed_versions={str(n):json.loads((ROOT.parents[2]/('magic play test'+(' '+str(n) if n>1 else ''))/'ARCANE_HORIZONS_TEST_PACK.json').read_text())['arcane_horizons_build'] for n in range(1,7)}
    installed_label=', '.join(sorted(set(installed_versions.values())))
    aggregate={}
    for n,pack in enumerate(native,1):
        for addon in pack['addons']:
            for mod in addon['mods']:
                if mod['id']=='school_equipment_complements':continue
                key=(mod['id'],mod['version'],addon['sha256'])
                row=aggregate.setdefault(key,dict(id=mod['id'],version=mod['version'],sha256=addon['sha256'],file=addon['jar'],packs=[],
                    native_findings_by_pack={},reference_categories=[],gameplay_verified=False))
                row['packs'].append(n)
                row['native_findings_by_pack'][str(n)]=len(addon['review_findings'])
                row['reference_categories']=sorted(set(row['reference_categories'])|{label for field,label in [('spell_reference_classes','spells'),('school_reference_classes','schools'),('orb_reference_classes','orbs')] if addon[field]})
    restored=[dict(file=r['jar'],packs=r.get('startup_verified_installed_packs',[]),status='startup-verified installed restoration; gameplay pending') for r in ledger if r.get('startup_verified_installed_packs')]
    researched=read('build/current-compatibility-review/NEWLY_FOUND_ADDONS.json')
    active_ids={x['id'] for x in identities}
    quarantined_ids={mod_id for group in audit['groups'] for mod_id in group['mod_ids']}
    for row in researched:
        assert not set(row['mod_ids'])&(active_ids|quarantined_ids),'Existing active or quarantined addon must not be listed as new: '+row['name']
    variants={}
    for row in aggregate.values():variants.setdefault(row['id'],[]).append(row)
    variants={key:rows for key,rows in variants.items() if len({r['version'] for r in rows})>1}
    fixture_path=ROOT/'build/six-pack-native-port-progress.json'
    fixtures=json.loads(fixture_path.read_text()) if fixture_path.exists() else {}
    fixtures_current=fixtures.get('source_sha256')==source_hash() and fixtures.get('all_six_native_fixtures_passed',False)
    candidate_path=ROOT/'build/native-port-candidates.json'
    candidate=json.loads(candidate_path.read_text()) if candidate_path.exists() else {}
    trials=[]
    if candidate.get('source_sha256')==source_hash():
        hashes={row['sha256'] for row in candidate['artifacts']}
        for path in (ROOT/'build/production-client-probes').glob('pack-*/RESULT.json'):
            inputs=path.parent/'CANDIDATE_OVERRIDES.json'
            if inputs.exists() and any(row.get('sha256') in hashes for row in json.loads(inputs.read_text())):
                trials.append(dict(path=str(path.relative_to(ROOT)),result=json.loads(path.read_text())))
    record=dict(date='2026-11-16',fully_gameplay_certified_addons=[],installed_multi_version_targets=variants,
        installed_arcane_horizons_versions=installed_versions,
        current_source_six_native_fixtures_passed=fixtures_current,
        current_source_candidate=candidate if candidate.get('source_sha256')==source_hash() else None,
        current_candidate_production_trials=trials,
        fully_done_scope='No blanket addon gameplay certification. Completed inventory, byte-parity and fixture checks are documented separately.',
        inventory_profiles=[dict(pack=n,profile=p['profile'],forge=p['forge'],iron=p['iron'],active_jars=p['jars']) for n,p in enumerate(native,1)],
        restored_startup_verified=restored,remaining_groups=audit['groups'],newly_found_not_installed=researched,
        installed_iron_related=sorted(aggregate.values(),key=lambda r:(r['id'],r['version'])),
        static_scope='Reference categories indicate native API usage, not proven registration of new content. Each release/hash remains separate. Nested selection and full gameplay require runtime acceptance.')
    (OUT/'MOD_STATUS.json').write_text(json.dumps(record,indent=2)+'\n')
    text=['# Six-pack mod status — November 16, 2026','','## Completed checks, not blanket gameplay certification','',
        f'All six inventories were scanned. Installed Arcane Horizons release(s): {installed_label}. Five native Iron versions are covered by the selected regression environments. No addon is labeled fully gameplay certified merely because startup or static checks passed. Arcane Horizons itself is tracked separately from the external addon-release rows.','',
        '| Pack | Forge | Iron | Active jars |','| --- | --- | --- | ---: |']
    for p in record['inventory_profiles']:text.append(f"| {p['pack']} | {p['forge']} | {p['iron']} | {p['active_jars']} |")
    if fixtures_current:
        count=sum(row['expected_tests'] for row in fixtures['native_fixture_results'])
        text+=['',f'Current source passed all six native regression fixtures: {count:,} tests. This is candidate-source evidence; it does not update the installed profiles or certify full-pack gameplay.', '']
    if record['current_source_candidate']:
        text+=['',f"Packaged shared release: {candidate['version']}. Installed release(s): {installed_label}.", '']
        for trial in trials:text.append(f"- Candidate production trial: {trial['result']['status']} ({trial['path']}).")
    census_candidates=[p for p in (ROOT/'build/production-client-probes').glob('pack-1-*/AH_RUNTIME_REGISTRY_CENSUS.json') if (p.parent/'RESULT.json').exists() and json.loads((p.parent/'RESULT.json').read_text()).get('runtime_registry_census_captured')]
    census_path=max(census_candidates,key=lambda p:p.stat().st_mtime) if census_candidates else None
    if census_path:
        census=json.loads(census_path.read_text())
        excluded=sorted(set(census['spells'])-set(census['grimoire_catalog_eligible_spells']))
        text+=['', '## Live registry inventory from the isolated pack-1 trial', '',
            f"Registered spell keys: {len(census['spells']):,}; schools: {len(census['schools'])}; native spellbook items: {len(census['native_spellbook_items'])}. Catalog-eligible spells at title screen: {len(census['grimoire_catalog_eligible_spells']):,}.", '',
            'These counts describe the most recent completed isolated pack-1 census, not every installed pack. Original Magic Team and TempoNotTime are now restored in pack 1. No player unlocks were granted. World upgrade-orb data and gameplay were not tested.', '',
            'Current catalog exclusions: '+', '.join(key+' ('+census.get('catalog_exclusion_reasons',{}).get(key,'reason requires follow-up')+')' for key in excluded)+'. Native disablement is preserved.', '']
    text+=['', '## Goety and Iron integrations already installed', '',
        'Installed presence is an inventory result, not a claim that every cross-mod spell or rule has passed gameplay testing.', '',
        '| Mod ID | Recorded version | Packs |', '| --- | --- | --- |']
    for mod_id in ['goety', 'goetyiron', 'goetyironlink', 'goetytwilight', 'goety_invasion']:
        grouped={}
        for row in identities:
            if row['id']==mod_id:grouped.setdefault(row['version'],[]).append(row['pack'])
        for version,packs in grouped.items():text.append(f"| {mod_id} | {version} | {', '.join(map(str,packs))} |")
    text+=['', 'Unholyhexcraft is a separately staged discovery below; it is not counted as an installed Goety bridge.', '']
    text+=['','## Restored: startup verified, gameplay pending','','The accepted restorations include Magic Team and TempoNotTime restored in pack 1 on November 16. Exact installed hashes are checked by the disabled-mod audit; gameplay remains pending.','', '| Archive | Accepted packs |','| --- | --- |']
    for r in restored:text.append(f"| {r['file']} | {', '.join(map(str,r['packs']))} |")
    text+=['','## Disabled / compatibility repair required','', '| Mod IDs | Packs | Recorded blocker |','| --- | --- | --- |']
    for g in audit['groups']:text.append(f"| {', '.join(g['mod_ids'])} | {', '.join(map(str,g['packs']))} | {'; '.join(g['reasons']).replace('|','/')} |")
    text+=['','## New discoveries absent from all six inventories','','These have their own list. Author-declared features are research evidence; staged archives and runtime acceptance are separate.','', '| Addon | Useful content | Status |','| --- | --- | --- |']
    for r in researched:text.append(f"| [{r['name']}]({r['source_url']}) | {r['content']} | {r['status']} |")
    discoveries=['# Newly found Iron addon candidates', '',
        'Inventory comparison and author research: November 16, 2026. These are separate from installed mods and updates to installed identities. No candidate below is installed or gameplay certified by this report. Modular Staffs still requires exact archive/mod-ID inspection.', '',
        '| Addon | Useful content | Review status |', '| --- | --- | --- |']
    for r in researched:discoveries.append(f"| [{r['name']}]({r['source_url']}) | {r['content']} | {r['status']} |")
    discoveries+=['', 'Eclipse Arcana, Universal Spell, Order Quarter, T.O Magic, Apex Arcana and Almanac updates belong in the update queue. Goety Iron, Goety Iron Link, Acolyte, Curse Spells, Geomancy Plus and the other installed identities are not new discoveries.', '']
    (ROOT/'docs/compatibility/NEW_IRON_ADDON_CANDIDATES.md').write_text('\n'.join(discoveries),encoding='utf-8')
    text+=['','## Updates to installed addons — separate from new discoveries','',
        '- Eclipse Arcana 1.2.0 → 1.5.1: isolated startup/catalog pass; 114 spells, 10 schools, 9 books. Not installed.',
        '- Iron & Nouveau 0.17.22 → 0.17.46: requires newer Ars Conflux; no runtime pass for this update.',
        '- T.O Magic 6.3.0 → author-listed 7.2.0, Apex Arcana 1.4.0 → 1.6.0, and Artificer’s Almanac 1.0.1 → 1.0.2 are research/update targets, not installed or certified updates.',
        '- Universal Spell and Order Quarter Spell are already present under older/different releases. Their isolated candidate trials do not make them newly discovered mod identities. Order Quarter 1.0.3 and 1.0.4 each have an exact-input scheduled-tick collision with Tensho 3.1.0. The 5.6.211-dev bridge passes both Forge script engines, and both 1.0.4/Tensho handlers are reachable in the native transformed ServerLevel. Full-pack gameplay acceptance remains pending.',
        '', '## Active conflicts under repair', '',
        '- Order Quarter 1.0.4 / Tensho 3.1.0: reproduced startup failure with 5.6.210-dev. Candidate 5.6.211-dev gets past that injection failure and preserves both native tick-handler paths. Original addon archives remain unchanged; pause/resume behavior and multiplayer remain untested. This is separate from the remaining quarantined groups.',
        '- Galosphere / Create silver-to-palladium cooking migration: 17 focused checks, all native fixtures and two actual RecipeManager cooking outputs verified with 5.6.211-dev. Other stale tag references and world-level recipe acceptance remain follow-up work.',
        '', '## Multiple native versions and shared compatibility repairs','',
        'The shared product has modern and iron34 native adapters. Selected fixture targets are Iron 3.16.3, 3.15.6, 3.15.0, 3.4.0.11 and 3.4.0; this does not prove every intermediate version. Bard Armor 0.5.0 with Familiars 4.1.0/FamiliarsLib 1.9 has an original-addon startup and registry-identity proof in the candidate. Magic Team 2.3.1, TempoNotTime 1.4.1 and Apprentice Codex 1.0.0 have shared casting composition/class-loading proof; Magic Team and TempoNotTime are restored in pack 1. Apprentice Codex remains quarantined in pack 2; behavior acceptance remains pending. Travel Optics has a packaged namespace migration bridge, with affected spell/entity gameplay still pending.',
        '', '## Original-addon API migrations', '',
        'The shared bridge repairs 23 reviewed call sites in nine original ADV Spell Arts, Power of the Void and IAS classes: native particle suppliers, shockwave packet migration and live summon-owner callbacks. Actual Forge script engines from packs 1 and 6 passed frame, idempotence and unsupported-signature checks. Native fixtures verify actual Iron goals and owner changes across the selected releases. See `build/iron-addon-api-bridge/SCRIPT_CHECKS.json`; full spell/summon gameplay remains pending.',
        '', '## Default fresh-world datapack errors', '',
        'The native fresh-world screen opens, but its reload still reports recipe, advancement and tag errors in the addon combination. These are unresolved content failures, not a clean datapack pass. See `PACK1_RESOURCE_LOAD_REVIEW.md` for the measured failures and repair boundaries.',
        '', '### Installed addon version rotations','',
        'These different releases are present across the packs. Presence records a test target, not completed behavior acceptance for every release.', '',
        '| Addon | Version and pack targets |','| --- | --- |']
    for id,rows in sorted(variants.items()):
        text.append(f"| {id} | "+'; '.join(f"{r['version']}: packs {', '.join(map(str,r['packs']))}" for r in rows)+' |')
    text += ['', '## Installed Iron-related releases','',
        'API-reference categories below are discovery signals, not assertions that every mod registers its own spell, school or orb. Libraries and integration utilities are included. Zero static findings is not gameplay certification. Different hashes/versions are retained as separate rows.', '',
        '| Mod ID | Version | Packs | API references | Native findings per pack |','| --- | --- | --- | --- | --- |']
    for r in record['installed_iron_related']:
        text.append(f"| {r['id']} | {r['version']} | {', '.join(map(str,r['packs']))} | {', '.join(r['reference_categories']) or 'other Iron API'} | {r['native_findings_by_pack']} |")
    text+=['','Machine-readable exact hashes, categories and source reports: `build/current-compatibility-review/MOD_STATUS.json`. The original six-pack API audit and instruction triage remain the detailed evidence for unresolved calls.','']
    (ROOT/'docs/compatibility/SIX_PACK_MOD_STATUS.md').write_text('\n'.join(text),encoding='utf-8')
    print(json.dumps(dict(iron_related_release_rows=len(aggregate),new_discoveries=len(researched),restored_archive_groups=len(restored),remaining_groups=len(audit['groups']))))

if __name__=='__main__':main()
