"""Recreate an archived pack as workspace test inputs, without registering a launcher profile."""
from pathlib import Path,PurePosixPath
import argparse,json,shutil
from consolidate_compatibility_history import ROOT,digest

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--date',required=True);parser.add_argument('--pack',type=int,choices=range(1,7),required=True)
    args=parser.parse_args();archive=ROOT/'compatibility-archive'/('six-pack-'+args.date)
    assert json.loads((archive/'VERIFICATION.json').read_text())['verified']
    manifest=json.loads((archive/'manifests'/f'pack-{args.pack}.json').read_text())
    parent=(ROOT/'build/restored-compatibility-profiles').resolve();target=(parent/f'pack-{args.pack}').resolve()
    assert target.is_relative_to(parent) and parent.is_relative_to(ROOT.resolve())
    for row in manifest['files']:
        rel=PurePosixPath(row['path'])
        assert not rel.is_absolute() and '..' not in rel.parts and all(':' not in s and '\\' not in s for s in rel.parts)
        dest=target.joinpath(*rel.parts)
        assert dest.resolve().is_relative_to(target),'Restore path escaped workspace'
        key=row['sha256'];source=archive/'objects'/key[:2]/key
        assert digest(source)==key
        if dest.exists():assert digest(dest)==key,'Refusing to overwrite changed test inputs: '+str(dest)
        else:
            dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(source,dest)
        assert dest.stat().st_size==row['bytes'] and digest(dest)==key
    report=dict(pack=args.pack,archive=str(archive),directory=str(target),files=len(manifest['files']),
        restored_and_hash_verified=True,launcher_profile_created=False,
        scope='Exact file recovery only; no Minecraft launch or gameplay acceptance.')
    (target/'ARCHIVE_RESTORE_VERIFICATION.json').write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(report))

if __name__=='__main__':main()
