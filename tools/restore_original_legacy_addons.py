"""Restore preserved, unmodified upstream jars only after the shared AH candidate passes exact startup.

This retires earlier addon-side patches; it never writes new patched addon archives.
"""
from pathlib import Path
import argparse,hashlib,json,shutil,time,zipfile
from run_compatibility_profile import ROOT, source_hash

OUT=ROOT/'build/shared-legacy-forge'
PROFILE=ROOT.parents[2]/'magic play test 6'

def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def sha(p):
    with p.open('rb') as s:return hashlib.file_digest(s,'sha256').hexdigest()
def inventory(p):return {f.name:sha(f) for f in p.glob('*.jar')}
def write(p,v):p.write_text(json.dumps(v,indent=2)+'\n',encoding='utf-8')

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--prepare',action='store_true');parser.add_argument('--probe',type=Path);parser.add_argument('--apply',action='store_true');args=parser.parse_args()
    assert PROFILE.resolve().parent==ROOT.parents[2].resolve()
    candidate=read(ROOT/'build/native-port-candidates.json');checks=read(OUT/'SCRIPT_CHECKS.json')
    assert candidate['source_sha256']==source_hash()
    assert checks['script_sha256']==sha(ROOT/'src/main/resources/coremods/arcane_horizons_legacy_forge_addons.js')
    assert len(checks['original_archives'])==27 and checks['classes']==341 and len(checks['engines'])==2
    artifact=next(a for a in candidate['artifacts'] if a['family']=='iron34')
    assert sha(Path(artifact['artifact']))==artifact['sha256']
    with zipfile.ZipFile(artifact['artifact']) as jar:
        assert json.loads(jar.read('META-INF/coremods.json'))['arcane_horizons_legacy_forge_addons']=='coremods/arcane_horizons_legacy_forge_addons.js'
        assert hashlib.sha256(jar.read('coremods/arcane_horizons_legacy_forge_addons.js')).hexdigest()==checks['script_sha256']
    manifest=PROFILE/'ARCANE_HORIZONS_TEST_PACK.json'
    if args.prepare:
        assert not args.apply and args.probe is None
        live=inventory(PROFILE/'mods');record=read(manifest)
        assert live=={r['name']:r['sha256'] for r in record['files']},'Profile changed since inventory'
        originals=[]
        for r in checks['original_archives']:
            assert sha(Path(r['original']))==r['sha256']
            assert live[r['original_name']]==r['previous_patch_sha256']
            originals.append(dict(name=r['original_name'],source=r['original'],sha256=r['sha256'],replaces=[dict(name=r['original_name'],sha256=r['previous_patch_sha256'])]))
        old=[n for n in live if n.startswith('arcane_horizons_equipment_and_grimoires-')];assert len(old)==1
        product=dict(name=Path(artifact['artifact']).name,source=artifact['artifact'],sha256=artifact['sha256'],replaces=[dict(name=old[0],sha256=live[old[0]])])
        write(OUT/'CANDIDATE_OVERRIDES.json',[product,*originals])
        write(OUT/'PLAN.json',dict(version=candidate['version'],source_sha256=source_hash(),inventory=live,product=product,originals=originals,installed=False))
        print(json.dumps(dict(profile=PROFILE.name,original_addons=len(originals),version=candidate['version'],installed=False)));return
    assert args.probe is not None,'Provide an accepted isolated probe after --prepare'
    plan=read(OUT/'PLAN.json');assert plan['source_sha256']==source_hash() and plan['version']==candidate['version']
    probe=args.probe.resolve();assert probe.is_relative_to((ROOT/'build/production-client-probes').resolve())
    result=read(probe/'RESULT.json');assert result['source_profile']==PROFILE.name and Path(result['source_profile_directory']).resolve()==PROFILE.resolve()
    assert result['status']=='new_world_data_screen_confirmed' and result['runtime_registry_census_captured']
    preservation=read(OUT/'REGISTRY_PRESERVATION.json')
    assert preservation['preserved'] and preservation['candidate_sha256']==sha(probe/'AH_RUNTIME_REGISTRY_CENSUS.json')
    assert not any(r['removed'] for r in preservation['changes'].values()),'Original addon trial lost registry content'
    assert read(probe/'CANDIDATE_OVERRIDES.json')==read(OUT/'CANDIDATE_OVERRIDES.json')==[plan['product'],*plan['originals']]
    wanted=dict(plan['inventory']);wanted.pop(plan['product']['replaces'][0]['name']);wanted[plan['product']['name']]=plan['product']['sha256']
    expected=dict(wanted)
    for r in plan['originals']:expected[r['name']]=r['sha256']
    assert inventory(probe/'mods')==read(probe/'INPUT_HASHES.json')['archives']=={**expected,'ah-startup-observer.jar':sha(ROOT/'build/startup-observer/ah-startup-observer.jar')}
    actual=inventory(PROFILE/'mods')
    assert actual==wanted,'Install the tested shared product first; addon inventory must still match the plan'
    assert read(manifest)['files']==[dict(name=n,sha256=h) for n,h in sorted(actual.items())]
    for r in plan['originals']:assert sha(Path(r['source']))==r['sha256']
    acceptance=dict(version=candidate['version'],source_sha256=source_hash(),probe=str(probe.relative_to(ROOT)),
        original_addons=len(plan['originals']),restored=[dict(name=r['name'],sha256=r['sha256']) for r in plan['originals']],
        registry_preservation=preservation,
        status=result['status'],installed=False,scope='Original archive restoration with shared hooks; startup/registry/fresh-world setup only. Gameplay pending.')
    if args.apply:
        backup=PROFILE/'arcane-horizons-pack-backups'/('retire-addon-side-patches-'+candidate['version']+'-'+str(time.time_ns()))
        assert backup.resolve().is_relative_to((PROFILE/'arcane-horizons-pack-backups').resolve())
        backup.mkdir(parents=True);before=manifest.read_bytes();(backup/manifest.name).write_bytes(before)
        for r in plan['originals']:
            shutil.copy2(PROFILE/'mods'/r['name'],backup/(r['name']+'.patched-backup'))
            assert sha(backup/(r['name']+'.patched-backup'))==actual[r['name']]
        try:
            for r in plan['originals']:
                target=PROFILE/'mods'/r['name'];staged=target.with_name(target.name+'.restoring')
                shutil.copy2(r['source'],staged);assert sha(staged)==r['sha256'];staged.replace(target)
            assert inventory(PROFILE/'mods')==expected
            record=read(manifest);record['files']=[dict(name=n,sha256=h) for n,h in sorted(expected.items())]
            history=record.setdefault('compatibility_restorations',[])
            history.extend(dict(name=r['name'],sha256=r['sha256'],source=r['source'],restored_quarantine=[],evidence=str(probe/'RESULT.json'),
                acceptance='Original upstream archive restored; compatibility behavior is in Arcane Horizons. Startup passed, gameplay pending.') for r in plan['originals'])
            record['client_startup']=dict(status=result['status'],evidence=str(probe/'RESULT.json'),scope=acceptance['scope'])
            record['shared_legacy_forge_original_restoration']=dict(version=candidate['version'],original_addons=27,evidence=str(probe/'RESULT.json'))
            write(manifest,record)
        except Exception:
            for r in plan['originals']:
                shutil.copy2(backup/(r['name']+'.patched-backup'),PROFILE/'mods'/r['name'])
                staged=PROFILE/'mods'/(r['name']+'.restoring')
                if staged.exists():staged.unlink()
            manifest.write_bytes(before);raise
        acceptance.update(installed=True,backup=str(backup));plan['installed']=True;write(OUT/'PLAN.json',plan)
    write(OUT/'ACCEPTANCE.json',acceptance);print(json.dumps({k:v for k,v in acceptance.items() if k!='restored'}))

if __name__=='__main__':main()
