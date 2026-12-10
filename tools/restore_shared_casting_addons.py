"""Restore only the two original pack-1 addons covered by native composition and datapack preflight."""
from pathlib import Path
import argparse,hashlib,json,shutil,subprocess
from run_compatibility_profile import ROOT,source_hash

def sha(path):
    with path.open('rb') as stream:return hashlib.file_digest(stream,'sha256').hexdigest()

def inventory(folder):return {p.name:sha(p) for p in folder.glob('*.jar')}

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--apply',action='store_true');args=parser.parse_args()
    acceptance=json.loads((ROOT/'build/shared-casting-bridge/ACCEPTANCE.json').read_text())
    assert acceptance['source_sha256']==source_hash() and acceptance['world_tick_handlers_reachable']
    assert acceptance['result']['status']=='new_world_data_screen_confirmed'
    probe=(ROOT/acceptance['probe']).parent
    tested=json.loads((probe/'INPUT_HASHES.json').read_text())['archives']
    assert all(sha(probe/'mods'/name)==digest for name,digest in tested.items())
    wanted={name:digest for name,digest in tested.items() if name!='ah-startup-observer.jar'}
    profile=ROOT.parents[2]/'magic play test';path=profile/'ARCANE_HORIZONS_TEST_PACK.json'
    before=path.read_bytes();manifest=json.loads(before);current=inventory(profile/'mods')
    assert current=={r['name']:r['sha256'] for r in manifest['files']}
    assert all(wanted.get(name)==digest for name,digest in current.items()),'Installed inputs differ from accepted trial'
    additions=set(wanted)-set(current)
    assert additions=={'magic_team-2.3.1.jar','temponottime-forge-1.20.1-1.4.1.jar'}
    quarantine=manifest['crash_repair_quarantine'];restored=[]
    for name in sorted(additions):
        original=next(row for row in quarantine if row['name']==name)
        assert original['sha256']==wanted[name]==acceptance['original_addon_sha256'][name]
        restored.append(dict(name=name,sha256=wanted[name],source=str(probe/'mods'/name),restored_quarantine=[original],
            evidence=str(probe/'RESULT.json'),acceptance='Startup, native handler reachability and new-world datapack screen verified; gameplay and multiplayer pending'))
    plan=dict(profile=profile.name,product=acceptance['version'],restore=restored,applied=args.apply,
        scope='Original archives only; no provider bytecode, configs, Forge assignment or saves changed. Other addon datapack errors remain documented separately.')
    if args.apply:
        count=subprocess.run(['powershell','-NoProfile','-Command',"@(Get-Process '*CurseForge*' -ErrorAction SilentlyContinue).Count"],capture_output=True,text=True,check=True)
        assert count.stdout.strip()=='0','Exit CurseForge before addon restoration'
        backup=profile/('arcane-horizons-pack-backups/shared-casting-'+acceptance['version']);backup.mkdir(parents=True,exist_ok=True)
        saved=backup/path.name
        if saved.exists():assert saved.read_bytes()==before
        else:shutil.copy2(path,saved)
        assert path.read_bytes()==before
        installed=[]
        try:
            for row in restored:
                target=profile/'mods'/row['name'];assert not target.exists()
                temporary=target.with_suffix('.jar.restoring');shutil.copy2(row['source'],temporary)
                assert sha(temporary)==row['sha256'];temporary.replace(target);installed.append(target)
            assert inventory(profile/'mods')==wanted
            manifest['files']=[dict(name=name,sha256=digest) for name,digest in sorted(wanted.items())]
            manifest['crash_repair_quarantine']=[row for row in quarantine if row['name'] not in additions]
            manifest.setdefault('compatibility_restorations',[]).extend(restored)
            manifest['client_startup']=dict(status='new_world_data_screen_confirmed',evidence=str(probe/'RESULT.json'),scope=plan['scope'])
            manifest['full_pack_acceptance']='Gameplay and multiplayer pending; recipe/tag/advancement errors recorded separately'
            temporary=path.with_suffix('.restoring');temporary.write_text(json.dumps(manifest,indent=2)+'\n');temporary.replace(path)
        except Exception:
            for target in installed:target.unlink()
            path.write_bytes(before)
            raise
    (ROOT/'build/shared-casting-bridge/RESTORATION.json').write_text(json.dumps(plan,indent=2)+'\n')
    print(json.dumps(plan,indent=2))

if __name__=='__main__':main()
