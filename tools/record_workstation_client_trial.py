"""Record exact client evidence; optionally restore only its original workstation addon."""
from pathlib import Path
import argparse,json,shutil,subprocess
from plan_workstation_client_trials import ROOT,source_hash,sha,trial_output

OUT=ROOT/'build/shared-workstation/client-trials'
def inventory(folder):return {p.name:sha(p) for p in folder.glob('*.jar')}
def profile(number):return ROOT.parents[2]/('magic play test'+(' '+str(number) if number>1 else ''))

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('probe',type=Path);parser.add_argument('--apply',action='store_true');args=parser.parse_args()
    candidate=json.loads((ROOT/'build/native-port-candidates.json').read_text());out=trial_output(candidate['version']);plan=json.loads((out/'PLAN.json').read_text())
    assert candidate['source_sha256']==plan['source_sha256']==source_hash()
    matrix=json.loads((ROOT/'build/six-pack-native-port-progress.json').read_text())
    assert matrix['source_sha256']==source_hash() and matrix['all_six_native_fixtures_passed']
    probe=args.probe.resolve();assert probe.is_relative_to((ROOT/'build/production-client-probes').resolve())
    result=json.loads((probe/'RESULT.json').read_text());number=result['pack'];assert number in range(1,7)
    row=next(r for r in plan['trials'] if r['pack']==number)
    assert result['status']=='new_world_data_screen_confirmed' and result['runtime_registry_census_captured']
    overrides=json.loads(Path(row['overrides']).read_text());assert overrides==json.loads((probe/'CANDIDATE_OVERRIDES.json').read_text())
    frozen=json.loads((probe/'INPUT_HASHES.json').read_text())['archives']
    assert inventory(probe/'mods')==frozen,'Frozen trial input changed'
    wanted={n:h for n,h in frozen.items() if n!='ah-startup-observer.jar'}
    addon=row.get('addon') or overrides[1];needs_restoration=row.get('needs_restoration',True)
    assert sha(Path(addon['source']))==addon['sha256']==wanted[addon['name']]
    console=(probe/'console.log').read_text(errors='replace')
    assert 'AH_WORKSTATION_APPLIED' in console,'Actual workstation transformation not observed'
    if number<=5:assert 'AH_MUNDO_SERVER_WAND_APPLIED' in console,'Original wand class not transformed'
    if candidate['version']!='5.6.216-dev':
        assert 'AH_BEREZKA_WORLDGEN_APPLIED' in console and 'AH_BEREZKA_RESOURCE_FACTORIES_APPLIED' in console,'Actual Berezka transformations not observed'
        for filename in ('citadel.json','ice_spider_den.json'):
            warning='Berezka Iron worldgen: '+filename+' needs a structure pool'
            assert (warning in console)==(number>=5),'Native structure capability boundary differs from the selected Iron family'
    acceptance=dict(version=candidate['version'],source_sha256=source_hash(),pack=number,probe=str(probe.relative_to(ROOT)),result=result,
        original_addon=addon,installed=False,scope='Original full client inventory and fresh-world setup; native job/ticket/work checks separately recorded. Saved worlds, automatic daily scheduling, spell gameplay and multiplayer remain pending.')
    if args.apply:
        if number!=1:
            primary=json.loads((out/'PACK1_ACCEPTANCE.json').read_text());assert primary['source_sha256']==source_hash()
        running=subprocess.run(['powershell','-NoProfile','-Command',"@(Get-Process '*CurseForge*' -ErrorAction SilentlyContinue).Count"],capture_output=True,text=True,check=True)
        assert running.stdout.strip()=='0','Exit CurseForge before original-addon restoration'
        for k in range(1,7):
            artifact=next(a for a in candidate['artifacts'] if a['family']==('modern' if k<=4 else 'iron34'))
            active=list((profile(k)/'mods').glob('arcane_horizons_equipment_and_grimoires-*.jar'))
            assert len(active)==1 and sha(active[0])==artifact['sha256'],'Shared release must be installed in all six first'
        folder=profile(number);path=folder/'ARCANE_HORIZONS_TEST_PACK.json';before=path.read_bytes();manifest=json.loads(before)
        expected={n:h for n,h in wanted.items() if not needs_restoration or n!=addon['name']}
        assert inventory(folder/'mods')==expected=={r['name']:r['sha256'] for r in manifest['files']}
        q=next((r for r in manifest['crash_repair_quarantine'] if r['name']==addon['name']),None)
        if needs_restoration:assert q and q['sha256']==addon['sha256']
        else:assert q is None
        backup=folder/('arcane-horizons-pack-backups/shared-workstation-'+candidate['version']);backup.mkdir(parents=True,exist_ok=True)
        saved=backup/path.name
        if saved.exists():assert saved.read_bytes()==before
        else:shutil.copy2(path,saved)
        target=folder/'mods'/addon['name'];temporary=target.with_suffix('.jar.restoring')
        assert not temporary.exists() and target.exists()!=needs_restoration
        installed=False
        try:
            if needs_restoration:
                shutil.copy2(probe/'mods'/addon['name'],temporary);assert sha(temporary)==addon['sha256'];temporary.replace(target);installed=True
            assert inventory(folder/'mods')==wanted
            manifest['files']=[dict(name=n,sha256=h) for n,h in sorted(wanted.items())]
            if needs_restoration:
                manifest['crash_repair_quarantine']=[r for r in manifest['crash_repair_quarantine'] if r['name']!=addon['name']]
                manifest.setdefault('compatibility_restorations',[]).append(dict(name=addon['name'],sha256=addon['sha256'],source=str(probe/'mods'/addon['name']),restored_quarantine=[q],evidence=str(probe/'RESULT.json'),acceptance=acceptance['scope']))
            manifest['client_startup']=dict(status=result['status'],evidence=str(probe/'RESULT.json'),scope=acceptance['scope'])
            stage=path.with_suffix('.restoring');assert not stage.exists();stage.write_text(json.dumps(manifest,indent=2)+'\n');stage.replace(path)
        except Exception:
            if installed:target.unlink()
            if temporary.exists():temporary.unlink()
            path.write_bytes(before);raise
        acceptance['installed']=True
    (out/f'PACK{number}_ACCEPTANCE.json').write_text(json.dumps(acceptance,indent=2)+'\n')
    print(json.dumps(dict(pack=number,version=candidate['version'],original_addon=addon['name'],accepted_install=args.apply,restored=args.apply and needs_restoration)))
if __name__=='__main__':main()
