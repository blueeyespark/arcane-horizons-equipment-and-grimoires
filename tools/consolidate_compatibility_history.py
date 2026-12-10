"""Preserve all six profiles in a deduplicated, hash-verified local archive.

Never deletes profiles or changes the primary pack's active mod selection.
Historical addon versions remain recoverable inputs, not combined live jars.
"""
from pathlib import Path
import argparse,datetime,hashlib,json,os,shutil,tomllib,zipfile
from run_compatibility_profile import ROOT,source_hash

BASE=ROOT.parents[2]

def digest(path):
    with path.open('rb') as stream:return hashlib.file_digest(stream,'sha256').hexdigest()

def files(root):
    if not root.exists():return
    for folder,dirs,names in os.walk(root,followlinks=False):
        here=Path(folder)
        for name in dirs+names:
            path=here/name
            if path.is_symlink() or path.stat().st_file_attributes & 0x400:
                raise RuntimeError('Linked filesystem entry requires explicit preservation: '+str(path))
        for name in sorted(names):yield here/name

def metadata(path):
    try:
        with zipfile.ZipFile(path) as jar:
            data=tomllib.loads(jar.read('META-INF/mods.toml').decode('utf-8-sig'))
            return [dict(id=m['modId'],version=m.get('version'),name=m.get('displayName')) for m in data.get('mods',[])]
    except (KeyError,ValueError,zipfile.BadZipFile):return []

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--date',required=True);parser.add_argument('--verify',action='store_true')
    args=parser.parse_args();datetime.date.fromisoformat(args.date)
    archive=ROOT/'compatibility-archive'/('six-pack-'+args.date)
    objects=archive/'objects';manifests=archive/'manifests'
    if args.verify:
        report=json.loads((archive/'REPORT.json').read_text());checked=set();total=0
        for manifest in report['manifests']:
            data=json.loads((archive/manifest).read_text())
            for row in data['files']:
                key=row['sha256'];blob=objects/key[:2]/key
                if key not in checked:
                    assert blob.is_file() and blob.stat().st_size==row['bytes'] and digest(blob)==key,blob
                    checked.add(key)
                total+=1
        result=dict(verified=True,files=total,unique_objects=len(checked),scope='Re-read archived content; no source profile is needed to restore the files.')
        (archive/'VERIFICATION.json').write_text(json.dumps(result,indent=2)+'\n')
        print(json.dumps(result),flush=True);return
    objects.mkdir(parents=True,exist_ok=True);manifests.mkdir(exist_ok=True)
    checked=set();jar_cache={};rows=[];all_mods=[]
    def preserve(path,relative):
        before=path.stat();key=digest(path);dest=objects/key[:2]/key
        if key not in checked:
            dest.parent.mkdir(parents=True,exist_ok=True)
            if not dest.exists():
                assert shutil.disk_usage(archive).free>before.st_size+1024**3,'Insufficient archive space'
                temporary=dest.with_suffix('.copying');shutil.copyfile(path,temporary)
                assert digest(temporary)==key,'Source changed during archive copy: '+str(path)
                temporary.replace(dest)
            assert dest.stat().st_size==before.st_size and digest(dest)==key,dest
            checked.add(key)
        after=path.stat();assert (before.st_size,before.st_mtime_ns)==(after.st_size,after.st_mtime_ns),'Source changed: '+str(path)
        row=dict(path=relative,sha256=key,bytes=before.st_size)
        if '.jar' in path.name.lower():
            if key not in jar_cache:jar_cache[key]=metadata(dest)
            row['mods']=jar_cache[key]
        return row
    for pack in range(1,7):
        name='magic play test'+(' '+str(pack) if pack>1 else '')
        profile=BASE/name;assert profile.is_dir(),profile
        entries=[]
        for path in files(profile):
            rel=path.relative_to(profile).as_posix();row=preserve(path,rel);entries.append(row)
            if rel.startswith('mods/') and rel.count('/')==1 and rel.endswith('.jar'):
                all_mods.append(dict(pack=pack,**row))
        manifest=manifests/f'pack-{pack}.json'
        manifest.write_text(json.dumps(dict(profile=name,files=entries),indent=2)+'\n')
        rows.append(dict(pack=pack,profile=name,files=len(entries),bytes=sum(r['bytes'] for r in entries),manifest=manifest.relative_to(archive).as_posix()))
        print('Preserved pack',pack,len(entries),'files',flush=True)
    # Keep the shared implementation and compatibility knowledge alongside packs.
    knowledge=[];selected=[]
    for folder in ['src','tools','docs','build/addon-backports','build/addon-discovery-2026-11-12',
                   'build/disabled-compatibility-status','build/shared-casting-bridge','build/bard-shared-bridge','build/libs']:
        selected.extend(files(ROOT/folder) or [])
    for pattern in ['build/*.json','build/production-client-probes/*/RESULT.json',
                    'build/production-client-probes/*/INPUT_HASHES.json','build/production-client-probes/*/CANDIDATE_OVERRIDES.json']:
        selected.extend(ROOT.glob(pattern))
    selected.extend(ROOT/name for name in ['build.gradle','gradle.properties','settings.gradle'] if (ROOT/name).is_file())
    for path in sorted(set(selected)):knowledge.append(preserve(path,path.relative_to(ROOT).as_posix()))
    km=manifests/'shared-project-and-evidence.json'
    km.write_text(json.dumps(dict(files=knowledge),indent=2)+'\n')
    primary_ids={m['id'] for r in all_mods if r['pack']==1 for m in r.get('mods',[])}
    additions=[r for r in all_mods if r['pack']>1 and any(m['id'] not in primary_ids for m in r.get('mods',[]))]
    manifest_paths=[r['manifest'] for r in rows]+[km.relative_to(archive).as_posix()]
    report=dict(date=args.date,source_sha256=source_hash(),profiles=rows,manifests=manifest_paths,
        archived_project_files=len(knowledge),unique_objects=len(checked),
        unique_bytes=sum((objects/key[:2]/key).stat().st_size for key in checked),
        active_addon_ids_not_in_primary=additions,all_active_jars=all_mods,
        primary_pack_changed=False,profiles_deleted=False,
        scope='All files in six profiles plus shared project and selected compatibility evidence. Archive preserves historical versions; it does not certify their simultaneous runtime compatibility.')
    (archive/'REPORT.json').write_text(json.dumps(report,indent=2)+'\n')
    lines=['# Six-pack consolidation archive','',f'Client-local date: {args.date}.','',
        'All six profiles are preserved by original relative path and SHA-256 content. The shared project, repair tools, addon research and acceptance records are retained in the same archive. No profile was deleted or changed.','',
        '| Pack | Files preserved | Original bytes |','| --- | ---: | ---: |']
    lines.extend(f"| {r['pack']} | {r['files']} | {r['bytes']:,} |" for r in rows)
    lines+=['',f"Deduplicated content: {report['unique_objects']:,} objects, {report['unique_bytes']:,} bytes.",'',
        'A file is restored by reading its manifest entry and copying `objects/<first two SHA characters>/<SHA-256>` to the recorded relative path. `--verify` independently re-reads all archived objects.','',
        'Addons absent from pack 1 are listed in REPORT.json. Their versions and dependencies must be reviewed before activation. Historical Iron and Forge versions are reference inputs, not extra mods to place together in pack 1.','',
        'Archive presence proves preservation, not gameplay completion or universal version support. Empty directories are not represented; all regular file contents are retained.']
    (archive/'README.md').write_text('\n'.join(lines)+'\n')
    print(json.dumps(dict(archive=str(archive),profiles=6,unique_bytes=report['unique_bytes'],additional_active_jars=len(additions))),flush=True)

if __name__=='__main__':main()
