"""Read-only archive-history comparison across all mirrors, Magic Test and Yay.

A missing reference means unverified provenance, never 'pristine'. A same-version
difference means review is needed, not automatic permission to replace the jar.
"""
from collections import defaultdict
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import hashlib,json,zipfile,tomllib
from urllib.parse import unquote
from audit_shared_compatibility_delivery import ROOT,load,sha,repair_lineage

OUT=ROOT/'build/shared-compatibility-delivery'

def name_key(name):
    pos=name.lower().find('.jar')
    return name[:pos+4].replace('.repaired.jar','.jar').lower() if pos>=0 else None

def identity(path):
    try:
        with zipfile.ZipFile(path) as jar:
            data=tomllib.loads(jar.read('META-INF/mods.toml').decode('utf-8-sig'))
            return sorted((r['modId'],r.get('version','')) for r in data.get('mods',[]))
    except (OSError,KeyError,ValueError,zipfile.BadZipFile):return None

def entry_hashes(path):
    with zipfile.ZipFile(path) as jar:
        return {n:hashlib.sha256(jar.read(n)).hexdigest() for n in jar.namelist() if not n.endswith('/')}

def main():
    inventory=load(OUT/'ACTIVE_INVENTORY.json');profiles={r['profile'] for r in inventory}
    assert profiles=={'magic test','magic play test',*[f'magic play test {n}' for n in range(2,7)],'yay'}
    rows=[r for r in inventory if not any(m['modId']=='school_equipment_complements' for m in r['mods'])]
    groups={};names=defaultdict(set)
    for r in rows:
        groups.setdefault(r['sha256'],dict(representative=r,copies=[]))['copies'].append(dict(profile=r['profile'],name=r['name']))
        names[name_key(r['name'])].add(r['sha256'])
    patches=load(ROOT/'build/addon-backports/CANDIDATES.json');by_hash=defaultdict(list)
    for p in patches:by_hash[p['candidate_sha256']].append(p)
    recorded_originals={p['source_sha256'] for p in patches if p['source_sha256'] not in by_hash}
    launcher_hashes=defaultdict(list)
    for profile in sorted(profiles):
        metadata=ROOT.parents[2]/profile/'minecraftinstance.json'
        if not metadata.exists():continue
        for addon in load(metadata).get('installedAddons',[]):
            file=addon.get('installedFile',{}) or {};name=file.get('fileNameOnDisk') or file.get('fileName') or ''
            for h in file.get('hashes',[]):
                if h.get('type')==1:
                    launcher_hashes[(profile,name_key(unquote(name)))].append(dict(sha1=h['value'].lower(),file_id=file.get('id'),metadata=str(metadata)))
    paths={}
    def add(path,kind):
        key=name_key(path.name)
        if key not in names or path.name.startswith('arcane_horizons_equipment_and_grimoires-') or not path.is_file():return
        paths.setdefault(str(path.resolve()),dict(path=str(path.resolve()),kind=kind,name_key=key))
    for group in groups.values():add(Path(group['representative']['path']),'active-peer')
    for profile in sorted(profiles):
        root=ROOT.parents[2]/profile/'arcane-horizons-pack-backups'
        if root.is_dir():
            for path in root.rglob('*'):
                if '.jar' in path.name.lower():add(path,'preserved-profile-history')
    for p in patches:add(Path(p['source']),'recorded-repair-input')
    for folder in sorted((ROOT/'build').glob('addon-discovery-*')):
        staged=folder/'staged'
        if staged.is_dir():
            for path in staged.rglob('*.jar'):add(path,'staged-reference')
    def inspect(ref):
        try:return dict(**ref,sha256=sha(Path(ref['path'])),identity=identity(Path(ref['path'])))
        except OSError as error:return dict(**ref,error=str(error))
    with ThreadPoolExecutor(max_workers=4) as pool:references=list(pool.map(inspect,paths.values()))
    lookup=defaultdict(list)
    for r in references:
        if 'sha256' in r:lookup[r['name_key']].append(r)
    comparisons=[];reports=[];cache={}
    for digest,group in groups.items():
        row=group['representative'];active=Path(row['path']);assert sha(active)==digest,'Active input changed during audit'
        with active.open('rb') as stream:actual_sha1=hashlib.file_digest(stream,'sha1').hexdigest()
        cached=[]
        for copy in group['copies']:
            for h in launcher_hashes[(copy['profile'],name_key(copy['name']))]:
                cached.append(dict(profile=copy['profile'],**h,matches=actual_sha1==h['sha1']))
        ident=identity(active);refs=lookup[name_key(row['name'])]
        identical=[r for r in refs if r['sha256']==digest and r['kind']!='active-peer']
        different={r['sha256']:r for r in refs if r['sha256']!=digest and r['identity']==ident and ident}
        changes=[]
        for other,ref in different.items():
            pair=tuple(sorted((digest,other)))
            if pair not in cache:
                left=entry_hashes(active);right=entry_hashes(Path(ref['path']))
                cache[pair]=dict(active_sha256=digest,reference_sha256=other,active=str(active),reference=ref,
                    changed=sorted(n for n in left.keys()&right.keys() if left[n]!=right[n]),
                    only_active=sorted(left.keys()-right.keys()),only_reference=sorted(right.keys()-left.keys()))
            changes.append(pair)
        known=digest in by_hash
        layers,originals=repair_lineage(digest,by_hash) if known else ([],[])
        status='recorded-own-addon-patch-still-active' if known else ('matches-launcher-file-hash' if any(h['matches'] for h in cached) else ('recorded-original-input' if digest in recorded_originals else ('differs-from-launcher-file-hash-review' if cached else ('same-version-differences-review' if changes else ('matches-preserved-reference' if identical else 'no-independent-reference')))))
        reports.append(dict(name=row['name'],sha256=digest,copies=group['copies'],status=status,
            actual_sha1=actual_sha1,cached_launcher_file_hashes=cached,
            identical_preserved_references=[r['path'] for r in identical],comparison_keys=changes,
            historical_repair_modes=sorted({m for p in layers for m in p['modes']}),recorded_original_inputs=originals))
    comparisons=list(cache.values())
    report=dict(scope='All active third-party jars compared with available same-name/version peers, preserved pack history and staged references. References are local evidence, not author signature verification.',
        no_game_launched=True,no_installed_archives_modified=True,profiles=sorted(profiles),
        active_foreign_copies=len(rows),active_distinct_hashes=len(groups),reference_files=len(references),
        known_patch_variants=sum(r['status']=='recorded-own-addon-patch-still-active' for r in reports),
        status_counts={s:sum(r['status']==s for r in reports) for s in sorted({r['status'] for r in reports})},
        archives=reports,comparisons=comparisons,reference_errors=[r for r in references if 'error' in r])
    (OUT/'FOREIGN_ARCHIVE_HISTORY.json').write_text(json.dumps(report,indent=2)+'\n')
    lines=['# Foreign archive history audit','',report['scope'],'',
        'Unverified provenance is not proof of an alteration. Same-version differences require provenance review before attributing or restoring them.','',
        '| Archive | Profiles | Status |','| --- | --- | --- |']
    for r in sorted(reports,key=lambda x:(x['name'],x['sha256'])):
        lines.append(f"| {r['name']} | {', '.join(c['profile'] for c in r['copies'])} | {r['status']} |")
    lines+=['','Full entry differences and exact hashes: `build/shared-compatibility-delivery/FOREIGN_ARCHIVE_HISTORY.json`. No Minecraft launch or installed archive modification occurred in this audit.']
    (ROOT/'docs/testing/FOREIGN_ARCHIVE_HISTORY.md').write_text('\n'.join(lines)+'\n')
    print(json.dumps({k:v for k,v in report.items() if k not in {'archives','comparisons','reference_errors'}},indent=2))

if __name__=='__main__':main()
