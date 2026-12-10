"""Synchronize only our outdated Magic Test product after an isolated exact-inventory trial."""
from pathlib import Path
import argparse,hashlib,json,shutil,time
from run_compatibility_profile import ROOT,source_hash

OUT=ROOT/'build/magic-test-target'
TARGET=ROOT.parent
MOWZIE_SHA='e8ce1768cda6f1e1fadd2321c92921b473bd0cee45ba4b8387fb30f8326cb31c'
def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def sha(p):
    with p.open('rb') as s:return hashlib.file_digest(s,'sha256').hexdigest()
def inventory(p):return {f.name:sha(f) for f in p.glob('*.jar')}
def write(p,v):p.write_text(json.dumps(v,indent=2)+'\n',encoding='utf-8')

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--prepare',action='store_true');parser.add_argument('--probe',type=Path);parser.add_argument('--apply',action='store_true');args=parser.parse_args()
    OUT.mkdir(parents=True,exist_ok=True)
    assert TARGET.resolve()==(ROOT.parents[2]/'magic test/mods').resolve()
    candidate=read(ROOT/'build/native-port-candidates.json');matrix=read(ROOT/'build/six-pack-native-port-progress.json')
    assert candidate['source_sha256']==matrix['source_sha256']==source_hash() and matrix['all_six_native_fixtures_passed']
    product=next(r for r in candidate['artifacts'] if r['family']=='modern');assert sha(Path(product['artifact']))==product['sha256']
    if args.prepare:
        assert not args.apply and args.probe is None
        live=inventory(TARGET);old=[n for n in live if n.startswith('arcane_horizons_equipment_and_grimoires-')];assert len(old)==1
        override=dict(name=Path(product['artifact']).name,source=product['artifact'],sha256=product['sha256'],replaces=[dict(name=old[0],sha256=live[old[0]])])
        # Geomancy Plus references EntityFissure but omits Mowzie's Mobs in its dependency metadata.
        # Add the already-reviewed whole reference archive, never synthetic foreign classes.
        dependencies=[]
        if 'gtbcs_geomancy_plus-2.0.0-1.20.1.repaired.jar' in live and not any(n.startswith('mowziesmobs-') for n in live):
            source=ROOT.parents[2]/'magic play test/mods/mowziesmobs-1.8.2.jar';assert sha(source)==MOWZIE_SHA
            dependencies=[dict(name=source.name,source=str(source),sha256=MOWZIE_SHA)]
        write(OUT/'CANDIDATE_OVERRIDES.json',[override,*dependencies]);write(OUT/'PLAN.json',dict(source_sha256=source_hash(),version=candidate['version'],inventory=live,override=override,dependencies=dependencies))
        print(json.dumps(dict(profile='magic test',old=old[0],candidate=override['name'],installed=False)));return
    assert args.probe is not None
    plan=read(OUT/'PLAN.json');assert plan['source_sha256']==source_hash() and plan['version']==candidate['version']
    probe=args.probe.resolve();assert probe.is_relative_to((ROOT/'build/production-client-probes').resolve())
    result=read(probe/'RESULT.json');assert result['source_profile']=='magic test' and Path(result['source_profile_directory']).resolve()==TARGET.parent.resolve()
    assert result['status']=='new_world_data_screen_confirmed' and result['runtime_registry_census_captured'] and result['forge']=='47.4.10'
    census=read(probe/'AH_RUNTIME_REGISTRY_CENSUS.json');assert census['selected_mod_versions']['irons_spellbooks']=='1.20.1-3.16.3'
    dependencies=plan.get('dependencies',[])
    assert read(probe/'CANDIDATE_OVERRIDES.json')==[plan['override'],*dependencies]
    for dep in dependencies:assert dep['name']=='mowziesmobs-1.8.2.jar' and dep['sha256']==MOWZIE_SHA==sha(Path(dep['source']))
    expected=dict(plan['inventory']);old=plan['override']['replaces'][0];expected.pop(old['name']);expected[plan['override']['name']]=product['sha256']
    expected.update({d['name']:d['sha256'] for d in dependencies})
    assert inventory(probe/'mods')==read(probe/'INPUT_HASHES.json')['archives']=={**expected,'ah-startup-observer.jar':sha(ROOT/'build/startup-observer/ah-startup-observer.jar')}
    actual=inventory(TARGET);already=actual==expected
    assert already or actual==plan['inventory'],'Magic Test inventory changed'
    report=dict(version=candidate['version'],source_sha256=source_hash(),profile='magic test',probe=str(probe.relative_to(ROOT)),sha256=product['sha256'],status=result['status'],installed=already,
        added_dependencies=dependencies,
        scope='Our product synchronized; missing reviewed upstream dependency added when recorded. Existing addon bytes/configs/saves unchanged; startup/registry/fresh-world setup passed, gameplay pending.')
    if args.apply and not already:
        backup=ROOT/'backups'/('magic-test-shared-product-'+candidate['version']+'-'+str(time.time_ns()));backup.mkdir(parents=True)
        assert backup.resolve().is_relative_to(ROOT.resolve())
        saved=backup/(old['name']+'.disabled');shutil.copy2(TARGET/old['name'],saved);assert sha(saved)==old['sha256']
        dest=TARGET/plan['override']['name'];staged=dest.with_name(dest.name+'.installing')
        try:
            shutil.copy2(product['artifact'],staged);assert sha(staged)==product['sha256'];staged.replace(dest)
            for dep in dependencies:
                target=TARGET/dep['name'];temp=target.with_name(target.name+'.installing')
                assert not target.exists() and not temp.exists()
                shutil.copy2(dep['source'],temp);assert sha(temp)==dep['sha256'];temp.replace(target)
            if old['name']!=dest.name:(TARGET/old['name']).unlink()
            assert inventory(TARGET)==expected
        except Exception:
            if dest.exists() and dest.name!=old['name'] and sha(dest)==product['sha256']:dest.unlink()
            if staged.exists():staged.unlink()
            for dep in dependencies:
                target=TARGET/dep['name'];temp=target.with_name(target.name+'.installing')
                if target.exists() and sha(target)==dep['sha256']:target.unlink()
                if temp.exists():temp.unlink()
            shutil.copy2(saved,TARGET/old['name']);raise
        report.update(installed=True,backup=str(backup))
    write(OUT/'ACCEPTANCE.json',report);print(json.dumps(report))

if __name__=='__main__':main()
