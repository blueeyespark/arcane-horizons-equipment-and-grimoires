"""Prepare and record a focused inventory trial without claiming full-pack or visual acceptance."""
from pathlib import Path
import argparse,hashlib,json,zipfile
from run_compatibility_profile import ROOT,source_hash

OUT=ROOT/'build/inventory-213'
def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()
def candidate():
    proof=json.loads((ROOT/'build/native-port-candidates.json').read_text())
    assert proof['source_sha256']==source_hash()
    return proof

def prepare():
    proof=candidate();OUT.mkdir(exist_ok=True)
    modern=next(row for row in proof['artifacts'] if row['family']=='modern')
    artifact=Path(modern['artifact']);assert sha(artifact)==modern['sha256']
    profile=ROOT.parents[2]/'magic play test'
    installed=list((profile/'mods').glob('arcane_horizons_equipment_and_grimoires-*.jar'));assert len(installed)==1
    overrides=[dict(name=artifact.name,source=str(artifact),sha256=modern['sha256'],replaces=[dict(name=installed[0].name,sha256=sha(installed[0]))])]
    comparisons=[]
    for row,number in [(row,1 if row['family']=='modern' else 5) for row in proof['artifacts']]:
        old_profile=ROOT.parents[2]/('magic play test'+(' '+str(number) if number>1 else ''))
        old=next((old_profile/'mods').glob('arcane_horizons_equipment_and_grimoires-*.jar'))
        with zipfile.ZipFile(old) as before,zipfile.ZipFile(row['artifact']) as after:
            protected={name for name in before.namelist() if not name.endswith('/') and (name.startswith(('assets/','data/','coremods/')) or '/compat/' in name or name=='META-INF/coremods.json')}
            protected_after={name for name in after.namelist() if not name.endswith('/') and (name.startswith(('assets/','data/','coremods/')) or '/compat/' in name or name=='META-INF/coremods.json')}
            assert protected==protected_after and all(before.read(name)==after.read(name) for name in protected),'Existing compatibility/resource behavior changed; expand runtime acceptance'
            comparisons.append(dict(family=row['family'],previous=str(old),previous_sha256=sha(old),current_sha256=row['sha256'],unchanged_compatibility_and_resource_files=len(protected)))
    (OUT/'PACK1_CANDIDATE.json').write_text(json.dumps(overrides,indent=2)+'\n')
    (OUT/'PLAN.json').write_text(json.dumps(dict(version=proof['version'],source_sha256=source_hash(),comparisons=comparisons),indent=2)+'\n')
    print('Prepared exact inventory candidate; prior compatibility classes, coremods and gameplay resources are byte-identical.')

def record(probe):
    proof=candidate();plan=json.loads((OUT/'PLAN.json').read_text());assert plan['source_sha256']==source_hash()
    probe=probe.resolve();assert probe.is_relative_to((ROOT/'build/production-client-probes').resolve())
    result=json.loads((probe/'RESULT.json').read_text());assert result['status']=='native_inventory_classes_loaded_only' and result['inventory_classes_loaded']
    wanted=json.loads((OUT/'PACK1_CANDIDATE.json').read_text());assert json.loads((probe/'CANDIDATE_OVERRIDES.json').read_text())==wanted
    frozen=json.loads((probe/'INPUT_HASHES.json').read_text())['archives']
    assert all(sha(probe/'mods'/name)==digest for name,digest in frozen.items())
    for row in wanted:assert frozen[row['name']]==row['sha256']
    fixtures=json.loads((ROOT/'build/six-pack-native-port-progress.json').read_text())
    assert fixtures['source_sha256']==source_hash() and fixtures['all_six_native_fixtures_passed']
    report=dict(version=proof['version'],source_sha256=source_hash(),probe=str(probe.relative_to(ROOT)),result=result,
        native_fixture_tests=sum(row['expected_tests'] for row in fixtures['native_fixture_results']),
        previous_release_byte_identity=plan['comparisons'],
        full_pack_startup=False,live_visual_acceptance=False,multiplayer_acceptance=False,
        scope='Native server transfer tests across the required fixtures and focused changed-class loading in the full pack-1 addon inventory. Prior compatibility byte identity is evidence reuse, not new gameplay acceptance.')
    (OUT/'ACCEPTANCE.json').write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(dict(version=proof['version'],native_tests=report['native_fixture_tests'],inventory_class_loading=True,visual_acceptance=False)))

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('action',choices=['prepare','record']);parser.add_argument('--probe',type=Path)
    args=parser.parse_args()
    if args.action=='prepare':prepare()
    else:
        assert args.probe is not None,'--probe is required'
        record(args.probe)
