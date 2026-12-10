"""Synchronize only our product in Yay/Magic Test using current headless evidence.

Explicit no-client candidate workflow for shared builds. Previous
startup receipts remain historical and are never relabeled as current acceptance.
"""
from pathlib import Path
import argparse,hashlib,json,shutil,time
from run_compatibility_profile import ROOT,source_hash

OUT=ROOT/'build/shared-special-addons'
def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def sha(p):
    with p.open('rb') as s:return hashlib.file_digest(s,'sha256').hexdigest()
def inventory(p):return {f.name:sha(f) for f in p.glob('*.jar')}
def write(p,v):p.write_text(json.dumps(v,indent=2)+'\n',encoding='utf-8')

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--evidence-directory',choices=['shared-special-addons','shared-composition-addons','storage-restock-222','storage-unlocks-223','storage-workflow-224','insight-pages-225','storage-workstations-226','storage-workstations-227','storage-workstations-228','storage-polish-229'],default='shared-special-addons');parser.add_argument('--prepare',action='store_true');parser.add_argument('--apply',action='store_true');args=parser.parse_args()
    output=ROOT/'build'/args.evidence_directory;output.mkdir(parents=True,exist_ok=True)
    candidate=read(ROOT/'build/native-port-candidates.json');matrix=read(ROOT/'build/six-pack-native-port-progress.json')
    assert candidate['source_sha256']==matrix['source_sha256']==source_hash() and matrix['all_six_native_fixtures_passed']
    native_matches=[]
    for path in (ROOT/'build/compatibility-runs').glob('yay-47.4.10-iron-3.15.6-*/RESULT.json'):
        proof=read(path)
        if proof.get('source_sha256')==source_hash() and proof.get('passed') and proof.get('expected_tests')==63:native_matches.append((path,proof))
    assert native_matches,'Exact-source Yay headless fixture required'
    native_path,native=max(native_matches,key=lambda pair:pair[0].stat().st_mtime)
    artifact=next(a for a in candidate['artifacts'] if a['family']=='modern');source=Path(artifact['artifact']);assert sha(source)==artifact['sha256']
    planpath=output/'MAIN_DELIVERY_PLAN.json'
    if args.prepare:
        assert not args.apply;profiles=[]
        for name in ['magic test','yay']:
            profile=ROOT.parents[2]/name;live=inventory(profile/'mods');own=[n for n in live if n.startswith('arcane_horizons_equipment_and_grimoires-')];assert len(own)==1
            profiles.append(dict(profile=name,inventory=live,previous=own[0],previous_sha256=live[own[0]]))
        write(planpath,dict(version=candidate['version'],source_sha256=source_hash(),profiles=profiles));print('Prepared guarded main-profile candidate delivery');return
    plan=read(planpath);assert plan['source_sha256']==source_hash() and plan['version']==candidate['version']
    for number in range(1,7):
        folder=ROOT.parents[2]/('magic play test'+(' '+str(number) if number>1 else ''))/'mods'
        expected=next(a for a in candidate['artifacts'] if a['family']==('modern' if number<=4 else 'iron34'))
        own=list(folder.glob('arcane_horizons_equipment_and_grimoires-*.jar'));assert len(own)==1 and sha(own[0])==expected['sha256']
    receipt=dict(version=candidate['version'],source_sha256=source_hash(),artifact_sha256=artifact['sha256'],installed=False,minecraft_launched=False,
        yay_native_evidence=str(native_path.relative_to(ROOT)),yay_native_tests=63,
        scope='Headless-tested shared candidate. Existing foreign jars/configs/saves unchanged. Current client startup/gameplay pending; older receipts remain historical.',profiles=[])
    prepared=[]
    for row in plan['profiles']:
        profile=ROOT.parents[2]/row['profile'];assert profile.resolve().parent==ROOT.parents[2].resolve()
        assert inventory(profile/'mods')==row['inventory'],'Profile changed since prepared delivery'
        assert row['previous']!=source.name and row['previous'].startswith('arcane_horizons_equipment_and_grimoires-')
        prepared.append((profile,row))
    if args.apply:
        changed=[]
        try:
            for profile,row in prepared:
                backup=profile/'arcane-horizons-pack-backups'/('headless-product-'+candidate['version']+'-'+str(time.time_ns()));backup.mkdir(parents=True)
                saved=backup/(row['previous']+'.disabled');shutil.copy2(profile/'mods'/row['previous'],saved);assert sha(saved)==row['previous_sha256']
                metadata=profile/'ARCANE_HORIZONS_BUILD.json';before=metadata.read_bytes() if metadata.exists() else None
                if before is not None:(backup/metadata.name).write_bytes(before)
                destination=profile/'mods'/source.name;staged=destination.with_name(destination.name+'.installing');assert not destination.exists() and not staged.exists()
                changed.append((profile,row,saved,metadata,before,destination,staged))
                shutil.copy2(source,staged);assert sha(staged)==artifact['sha256'];staged.replace(destination);(profile/'mods'/row['previous']).unlink()
                expected=dict(row['inventory']);expected.pop(row['previous']);expected[source.name]=artifact['sha256'];assert inventory(profile/'mods')==expected
                data=dict(profile=profile.name,version=candidate['version'],source_sha256=source_hash(),artifact_sha256=artifact['sha256'],scope=receipt['scope'],backup=str(backup))
                write(metadata,data);receipt['profiles'].append(data)
        except Exception:
            for profile,row,saved,metadata,before,destination,staged in reversed(changed):
                if destination.exists() and sha(destination)==artifact['sha256']:destination.unlink()
                if staged.exists():staged.unlink()
                shutil.copy2(saved,profile/'mods'/row['previous'])
                if before is not None:metadata.write_bytes(before)
                elif metadata.exists():metadata.unlink()
            raise
        receipt['installed']=True
    write(output/'MAIN_DELIVERY.json',receipt);print(json.dumps(receipt,indent=2))

if __name__=='__main__':main()
