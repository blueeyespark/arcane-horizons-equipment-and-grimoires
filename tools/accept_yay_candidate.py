"""Record an exact Yay client trial; optionally install that tested shared product with guards."""
from pathlib import Path
import argparse,hashlib,json,shutil,time
from run_compatibility_profile import ROOT,source_hash

def sha(path):
    with path.open('rb') as stream:return hashlib.file_digest(stream,'sha256').hexdigest()

def inventory(folder):return {p.name:sha(p) for p in folder.glob('*.jar')}

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('probe',type=Path);parser.add_argument('--apply',action='store_true');args=parser.parse_args()
    out=ROOT/'build/yay-target';target=ROOT.parents[2]/'yay';probe=args.probe.resolve()
    assert target.resolve().parent==ROOT.parents[2].resolve() and target.is_dir()
    assert probe.is_relative_to((ROOT/'build/production-client-probes').resolve())
    result=json.loads((probe/'RESULT.json').read_text());frozen=json.loads((probe/'INPUT_HASHES.json').read_text())
    assert result['source_profile']=='yay' and Path(result['source_profile_directory']).resolve()==target.resolve()
    assert result['status']=='new_world_data_screen_confirmed' and result['runtime_registry_census_captured']
    assert result['forge']=='47.4.10' and inventory(probe/'mods')==frozen['archives']
    current=source_hash();candidate=json.loads((ROOT/'build/native-port-candidates.json').read_text())
    matrix=json.loads((ROOT/'build/six-pack-native-port-progress.json').read_text());native=json.loads((ROOT/json.loads((out/'TARGET.json').read_text())['native_fixture']).read_text())
    assert current==candidate['source_sha256']==matrix['source_sha256']==native['source_sha256']
    assert matrix['all_six_native_fixtures_passed'] and native['passed'] and native['expected_tests']==51
    artifact=next(row for row in candidate['artifacts'] if row['family']=='modern');source=Path(artifact['artifact'])
    assert sha(source)==artifact['sha256']==frozen['archives'][source.name]
    overrides=json.loads((probe/'CANDIDATE_OVERRIDES.json').read_text())
    assert len(overrides)==1
    entry=overrides[0];replaced=entry.get('replaces',[])
    assert {k:v for k,v in entry.items() if k!='replaces'}==dict(name=source.name,source=str(source),sha256=artifact['sha256'])
    assert len(replaced)<=1
    for old in replaced:
        assert Path(old['name']).name==old['name'] and old['name'].startswith('arcane_horizons_equipment_and_grimoires-') and old['name'].endswith('.jar')
    wanted={n:h for n,h in frozen['archives'].items() if n not in {'ah-startup-observer.jar',source.name}}
    census=json.loads((probe/'AH_RUNTIME_REGISTRY_CENSUS.json').read_text())
    assert census['selected_mod_versions']['irons_spellbooks']=='1.20.1-3.15.6'
    assert census['selected_mod_versions']['irons_lib']=='1.20.1-1.0.2'
    for row in native['native_preflight']['archives']:
        assert sha(target/'mods'/Path(row['path']).name)==row['sha256'],'Yay native dependency changed'
    baseline={**wanted,**{r['name']:r['sha256'] for r in replaced}}
    final={**wanted,source.name:artifact['sha256']}
    live=inventory(target/'mods');already=live==final
    assert already or live==baseline,'Yay changed since the isolated trial'
    report=dict(version=candidate['version'],source_sha256=current,profile='yay',probe=str(probe.relative_to(ROOT)),artifact=artifact,
        native_tests=51,shared_native_tests=sum(row['expected_tests'] for row in matrix['native_fixture_results']),
        client_result=result,installed=already,original_inventory=wanted,
        scope='Exact Yay inventory startup, registry capture and native fresh-world setup screen; no saved world opened, world created, gameplay or multiplayer verified.')
    if args.apply and not already:
        # Keep the six existing product installations synchronized before adding Yay.
        for number in range(1,7):
            folder=ROOT.parents[2]/('magic play test'+(' '+str(number) if number>1 else ''))/'mods'
            row=next(a for a in candidate['artifacts'] if a['family']==('modern' if number<=4 else 'iron34'))
            active=list(folder.glob('arcane_horizons_equipment_and_grimoires-*.jar'))
            assert len(active)==1 and sha(active[0])==row['sha256'],'Distribute the shared release to all six mirrors first'
        backup=target/'arcane-horizons-pack-backups'/('yay-product-'+candidate['version']+'-'+str(time.time_ns()));backup.mkdir(parents=True)
        metadata=target/'ARCANE_HORIZONS_BUILD.json';before=metadata.read_bytes() if metadata.exists() else None
        if before is not None:(backup/metadata.name).write_bytes(before)
        (backup/'BEFORE.json').write_text(json.dumps(baseline,indent=2)+'\n')
        for old in replaced:
            shutil.copy2(target/'mods'/old['name'],backup/(old['name']+'.disabled'))
            assert sha(backup/(old['name']+'.disabled'))==old['sha256']
        destination=target/'mods'/source.name;temporary=destination.with_suffix('.jar.installing')
        assert not destination.exists() and not temporary.exists()
        try:
            shutil.copy2(source,temporary);assert sha(temporary)==artifact['sha256'];temporary.replace(destination)
            for old in replaced:
                if old['name']!=source.name:(target/'mods'/old['name']).unlink()
            assert inventory(target/'mods')==final
            report.update(installed=True,backup=str(backup));metadata.write_text(json.dumps(report,indent=2)+'\n')
        except Exception:
            if temporary.exists():temporary.unlink()
            if destination.exists() and sha(destination)==artifact['sha256']:destination.unlink()
            for old in replaced:shutil.copy2(backup/(old['name']+'.disabled'),target/'mods'/old['name'])
            if before is not None:metadata.write_bytes(before)
            elif metadata.exists():metadata.unlink()
            raise
    (out/'ACCEPTANCE.json').write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(dict(profile='yay',version=report['version'],installed=report['installed'],status=result['status'],native_tests=51)))

if __name__=='__main__':main()
