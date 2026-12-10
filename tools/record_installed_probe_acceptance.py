"""Attach isolated startup evidence only when every installed archive matches its frozen inputs."""
from pathlib import Path
import argparse,hashlib,json,shutil
from run_compatibility_profile import ROOT

def digest(path):
    with path.open('rb') as stream:return hashlib.file_digest(stream,'sha256').hexdigest()

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('probe',type=Path)
    parser.add_argument('--apply',action='store_true')
    args=parser.parse_args()
    probe=args.probe.resolve();assert probe.is_relative_to((ROOT/'build/production-client-probes').resolve())
    result=json.loads((probe/'RESULT.json').read_text())
    assert result['status'] in ('title_screen_confirmed','new_world_data_screen_confirmed')
    number=result['pack'];assert number in range(1,7)
    profile=(ROOT.parents[2]/('magic play test'+(' '+str(number) if number>1 else ''))).resolve()
    frozen=json.loads((probe/'INPUT_HASHES.json').read_text())
    expected={name:value for name,value in frozen['archives'].items() if name!='ah-startup-observer.jar'}
    assert all(digest(probe/'mods'/name)==value for name,value in frozen['archives'].items()),'Probe input bytes changed'
    actual={p.name:digest(p) for p in (profile/'mods').glob('*.jar')}
    assert actual==expected,'Installed inventory differs from accepted trial'
    manifest_path=profile/'ARCANE_HORIZONS_TEST_PACK.json'
    manifest=json.loads(manifest_path.read_text())
    assert {row['name']:row['sha256'] for row in manifest['files']}==actual
    assert manifest['forge']==frozen['forge']==result['forge']
    record=dict(status=result['status'],evidence=str(probe/'RESULT.json'),
        exact_archive_inventory=True,addon_api_confirmed=result.get('addon_api_confirmed',False),
        scope='Exact-archive isolated startup and optional default fresh-world screen. Runtime-generated config and datapack errors are recorded separately. No saved-world, spell gameplay or multiplayer acceptance.',
        gameplay_verified=False,multiplayer_verified=False)
    resource_path=ROOT/'build/current-compatibility-review'/f'PACK{number}_RESOURCE_LOAD_FAILURES.json'
    if resource_path.exists():
        resources=json.loads(resource_path.read_text())
        if resources['probe']==str(probe.relative_to(ROOT)):
            record['content_clean']=resources['content_clean']
            record['resource_error_message_counts']={key:len(rows) for key,rows in resources['failures'].items()}
    (ROOT/'build/installed-probe-acceptance-plan.json').write_text(json.dumps(dict(profile=str(profile),acceptance=record,applied=args.apply),indent=2)+'\n')
    if args.apply:
        backup=profile/'arcane-horizons-pack-backups'/('probe-acceptance-'+probe.name)
        backup.mkdir(parents=True,exist_ok=True)
        assert not (backup/manifest_path.name).exists(),'Acceptance already recorded; inspect existing proof'
        shutil.copy2(manifest_path,backup/manifest_path.name)
        manifest['client_startup']=record
        manifest_path.write_text(json.dumps(manifest,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(pack=number,status=record['status'],matching_archives=len(actual),applied=args.apply)))

if __name__=='__main__':main()
