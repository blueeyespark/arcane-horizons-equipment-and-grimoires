"""Verify original Aether/Beyond registration in primary and historical-modern lanes.

Restore only exact startup-tested archives after the shared candidate is installed.
"""
from pathlib import Path
import argparse,hashlib,json,shutil,subprocess,zipfile
from run_compatibility_profile import ROOT,source_hash

OUT=ROOT/'build/ink-constructor-bridge'
NAMES=['aether_chronicles-1.0.1.jar','beyond-legendary-1.20.1-1.2.2.jar']
INKS={f'aether_chronicles:{name}_ink' for name in ['amber','crystallized','floral','heroic','poisoned']}|{f'beyond_legendary:{name}_ink' for name in ['ancient','divine','mythic']}
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def profile(n):return ROOT.parents[2]/('magic play test'+(' '+str(n) if n>1 else ''))
def inventory(p):return {f.name:sha(f) for f in p.glob('*.jar') if f.name!='ah-startup-observer.jar'}
def product():
    p=json.loads((ROOT/'build/native-port-candidates.json').read_text());assert p['source_sha256']==source_hash();return p

def prepare():
    p=product();checks=json.loads((OUT/'SCRIPT_CHECKS.json').read_text())
    fixtures=json.loads((ROOT/'build/six-pack-native-port-progress.json').read_text())
    assert fixtures['source_sha256']==source_hash() and fixtures['all_six_native_fixtures_passed']
    resource='coremods/arcane_horizons_ink_constructor.js'
    for artifact in p['artifacts']:
        assert sha(Path(artifact['artifact']))==artifact['sha256']
        with zipfile.ZipFile(artifact['artifact']) as jar:
            assert hashlib.sha256(jar.read(resource)).hexdigest()==checks['script_sha256']
            assert resource in json.loads(jar.read('META-INF/coremods.json')).values()
    modern=next(r for r in p['artifacts'] if r['family']=='modern');rows=[]
    for n in [1,3,4]:
        folder=profile(n);manifest=json.loads((folder/'ARCANE_HORIZONS_TEST_PACK.json').read_text());live=inventory(folder/'mods')
        assert live=={r['name']:r['sha256'] for r in manifest['files']}
        installed=[name for name in live if name.startswith('arcane_horizons_equipment_and_grimoires-')];assert len(installed)==1
        overrides=[dict(name=Path(modern['artifact']).name,source=modern['artifact'],sha256=modern['sha256'],replaces=[dict(name=installed[0],sha256=live[installed[0]])])]
        originals=[]
        for name in NAMES:
            if n==1:
                assert name in live
            else:
                q=next(r for r in manifest['crash_repair_quarantine'] if r['name']==name)
                audit=json.loads((ROOT/'build/disabled-compatibility-status/AUDIT.json').read_text())
                source=Path(next(r['original'] for pr in audit['profiles'] for r in pr['quarantined'] if r['pack']==n and r['name']==name))
                assert sha(source)==q['sha256'] and name not in live
                overrides.append(dict(name=name,source=str(source),sha256=q['sha256']));originals.append(q)
        wanted=dict(live);del wanted[installed[0]]
        for row in overrides:wanted[row['name']]=row['sha256']
        rows.append(dict(pack=n,original_quarantine=originals,overrides=overrides,wanted=wanted))
        (OUT/f'PACK{n}_OVERRIDES.json').write_text(json.dumps(overrides,indent=2)+'\n')
    assert all(row['wanted'][name]==rows[0]['wanted'][name] for row in rows for name in NAMES),'Native lanes must use the exact original addons'
    (OUT/'RESTORATION_PLAN.json').write_text(json.dumps(dict(version=p['version'],source_sha256=source_hash(),packs=rows),indent=2)+'\n')
    print('Prepared primary and pack-3/4 original-addon trials; installed profiles unchanged.')

def record(n,probe,apply):
    p=product();plan=json.loads((OUT/'RESTORATION_PLAN.json').read_text());assert plan['source_sha256']==source_hash()
    row=next(r for r in plan['packs'] if r['pack']==n);probe=probe.resolve()
    assert probe.is_relative_to((ROOT/'build/production-client-probes').resolve())
    result=json.loads((probe/'RESULT.json').read_text());assert result['pack']==n and result['status']=='new_world_data_screen_confirmed' and result['runtime_registry_census_captured']
    assert json.loads((probe/'CANDIDATE_OVERRIDES.json').read_text())==row['overrides']
    frozen=json.loads((probe/'INPUT_HASHES.json').read_text())['archives']
    assert all(sha(probe/'mods'/name)==digest for name,digest in frozen.items())
    assert {name:digest for name,digest in frozen.items() if name!='ah-startup-observer.jar'}==row['wanted']
    inks=json.loads((probe/'AH_RUNTIME_REGISTRY_CENSUS.json').read_text())['reviewed_native_ink_items']
    assert set(inks)==INKS and all(r['rarity'] not in ('null','None','') and r['fluid_api_present'] and r['fluid_supplier_present'] and r['registered_fluid'] for r in inks.values()),'Original ink registration/rarity/fluid contract failed'
    if n!=1:
        baseline=json.loads((OUT/'PACK1_ACCEPTANCE.json').read_text());assert baseline['source_sha256']==source_hash() and baseline['inks']==inks,'Old native API changed original addon ink identities'
        assert 'AH_INK_CONSTRUCTOR_BRIDGE_APPLIED' in (probe/'console.log').read_text(errors='replace')
    acceptance=dict(version=p['version'],source_sha256=source_hash(),pack=n,probe=str(probe.relative_to(ROOT)),result=result,inks=inks,installed=False,
        scope='Exact original addons: startup, native ink registration/rarity/fluid identity and fresh-world setup; recipes, spell behavior, saves and multiplayer not certified.')
    if apply:
        assert n in (3,4)
        proc=subprocess.run(['powershell','-NoProfile','-Command',"@(Get-Process '*CurseForge*' -ErrorAction SilentlyContinue).Count"],capture_output=True,text=True,check=True)
        assert proc.stdout.strip()=='0','Exit CurseForge before addon restoration'
        # Install the tested shared product in all six before restoring callers of its API.
        for k in range(1,7):
            artifact=next(a for a in p['artifacts'] if a['family']==('modern' if k<=4 else 'iron34'))
            active=list((profile(k)/'mods').glob('arcane_horizons_equipment_and_grimoires-*.jar'))
            assert len(active)==1 and sha(active[0])==artifact['sha256']
        folder=profile(n);path=folder/'ARCANE_HORIZONS_TEST_PACK.json';before=path.read_bytes();manifest=json.loads(before)
        expected={name:digest for name,digest in row['wanted'].items() if name not in NAMES}
        assert inventory(folder/'mods')==expected=={r['name']:r['sha256'] for r in manifest['files']}
        for q in row['original_quarantine']:assert q in manifest['crash_repair_quarantine']
        backup=folder/('arcane-horizons-pack-backups/ink-shared-bridge-'+p['version']);backup.mkdir(parents=True,exist_ok=True)
        saved=backup/path.name
        if saved.exists():assert saved.read_bytes()==before
        else:shutil.copy2(path,saved)
        installed=[];temporary=None
        try:
            for name in NAMES:
                target=folder/'mods'/name;temporary=target.with_suffix('.jar.restoring');assert not target.exists() and not temporary.exists()
                shutil.copy2(probe/'mods'/name,temporary);assert sha(temporary)==row['wanted'][name];temporary.replace(target);installed.append(target)
            assert inventory(folder/'mods')==row['wanted']
            manifest['files']=[dict(name=name,sha256=digest) for name,digest in sorted(row['wanted'].items())]
            manifest['crash_repair_quarantine']=[q for q in manifest['crash_repair_quarantine'] if q['name'] not in NAMES]
            for name in NAMES:manifest.setdefault('compatibility_restorations',[]).append(dict(name=name,sha256=row['wanted'][name],source=str(probe/'mods'/name),restored_quarantine=[q for q in row['original_quarantine'] if q['name']==name],evidence=str(probe/'RESULT.json'),acceptance=acceptance['scope']))
            manifest['client_startup']=dict(status=result['status'],evidence=str(probe/'RESULT.json'),scope=acceptance['scope'])
            staged=path.with_suffix('.restoring');staged.write_text(json.dumps(manifest,indent=2)+'\n');staged.replace(path)
        except Exception:
            for target in installed:target.unlink()
            if temporary and temporary.exists():temporary.unlink()
            path.write_bytes(before);raise
        acceptance['installed']=True
    (OUT/f'PACK{n}_ACCEPTANCE.json').write_text(json.dumps(acceptance,indent=2)+'\n')
    print(json.dumps(dict(pack=n,version=p['version'],native_inks=len(inks),installed=apply)))

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('action',choices=['prepare','record']);parser.add_argument('--pack',type=int,choices=[1,3,4]);parser.add_argument('--probe',type=Path);parser.add_argument('--apply',action='store_true');args=parser.parse_args()
    if args.action=='prepare':prepare()
    else:
        assert args.pack and args.probe
        record(args.pack,args.probe,args.apply)
