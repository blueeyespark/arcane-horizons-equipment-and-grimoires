"""Inspect actual Iron references in every top-level jar of explicitly named packs.

No foreign code is loaded. Reuse scanning by ZIP entry index only for speed;
every matching physical archive still receives its own SHA-256. Index reuse is
not original provenance or installation acceptance. Nested declared jars are
inspected too, but embedded content is never selected for separate installation.
"""
import argparse, collections, hashlib, io, json, re, tomllib, zipfile
from pathlib import Path

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--reference',type=Path,action='append',required=True)
    parser.add_argument('--lock',type=Path,required=True)
    parser.add_argument('--out',type=Path,required=True)
    a=parser.parse_args();cache={};variants={};profiles=[];errors=[]
    lock=json.loads(a.lock.read_text(encoding='utf8'))
    installed={m['modId']:m['version'] for r in lock['mods'] for m in r['mods']}
    def inspect(z,depth=0):
        signature=hashlib.sha256(json.dumps([(i.filename,i.CRC,i.file_size,i.compress_size) for i in z.infolist()]).encode()).hexdigest()
        if signature in cache:return cache[signature]
        mods=[];deps={}
        if 'META-INF/mods.toml' in z.namelist():
            t=tomllib.loads(z.read('META-INF/mods.toml').decode('utf-8-sig'));deps=t.get('dependencies',{})
            manifest=z.read('META-INF/MANIFEST.MF').decode('utf8',errors='replace') if 'META-INF/MANIFEST.MF' in z.namelist() else ''
            for m in t.get('mods',[]):
                version=m.get('version','')
                if version=='${file.jarVersion}':version=next((s.split(': ',1)[1] for s in manifest.splitlines() if s.startswith('Implementation-Version: ')),version)
                mods.append(dict(id=m['modId'],version=version,name=m.get('displayName',m['modId']),description=m.get('description','')))
        classes=[];data=[]
        for name in z.namelist():
            if name.endswith('.class'):
                if b'io/redspace/ironsspellbooks/' in z.read(name):classes.append(name)
            elif name.endswith('.json') and name.startswith(('data/','assets/')):
                if b'irons_spellbooks:' in z.read(name):data.append(name)
        nested=[]
        if 'META-INF/jarjar/metadata.json' in z.namelist():
            if depth>=8:raise ValueError('Declared nested archive depth exceeds eight')
            for entry in json.loads(z.read('META-INF/jarjar/metadata.json')).get('jars',[]):
                path=entry.get('path')
                if path:
                    with zipfile.ZipFile(io.BytesIO(z.read(path))) as child:
                        result=inspect(child,depth+1)
                        if result['matches']:nested.append(dict(path=path,**result))
        declared=any(d['modId']=='irons_spellbooks' for ds in deps.values() for d in ds)
        claimed=any(re.search(r"iron.{0,20}spell|\bISS\b",m['description']+' '+m['name'],re.I) for m in mods)
        result=dict(mods=mods,dependencies=deps,explicit_iron_dependency=declared,description_claim=claimed,
            iron_class_references=len(classes),class_examples=classes[:5],iron_data_references=len(data),data_examples=data[:5],
            embedded_matches=nested,matches=bool(declared or claimed or classes or data or nested))
        cache[signature]=result;return result
    for profile in a.reference:
        folder=profile/'mods';assert folder.is_dir(),str(folder)
        paths=sorted(folder.glob('*.jar'));matches=0
        for path in paths:
            try:
                with zipfile.ZipFile(path) as z:r=inspect(z)
                if not r['matches']:continue
                matches+=1;sha=hashlib.sha256(path.read_bytes()).hexdigest()
                row=variants.setdefault(sha,dict(filename=path.name,sha256=sha,size=path.stat().st_size,**r,profiles=[]))
                row['profiles'].append(profile.name)
            except Exception as error:errors.append(dict(profile=profile.name,filename=path.name,error=str(error)))
        profiles.append(dict(profile=profile.name,top_level_jars=len(paths),iron_reference_archives=matches))
        print(json.dumps(profiles[-1]),flush=True)
    rows=sorted(variants.values(),key=lambda r:r['filename'].lower())
    for r in rows:
        r['installed_id_versions']={m['id']:installed[m['id']] for m in r['mods'] if m['id'] in installed}
        r['relationship']='Declared Iron integration' if r['explicit_iron_dependency'] else 'Direct Iron code reference; optional integration/content role needs review' if r['iron_class_references'] else 'Data-only/embedded/source claim; not established as standalone Iron content'
    result=dict(date='2026-12-14',pack_version=lock['version'],profiles=profiles,physical_archives=sum(p['top_level_jars'] for p in profiles),
        matching_physical_archives=sum(p['iron_reference_archives'] for p in profiles),unique_matching_sha256=len(rows),
        errors=errors,variants=rows,
        scope='Read-only full class/data reference census of actual top-level jars and declared embedded jars in explicit profiles. References can be optional bridges, not standalone content. Matching physical archive hashes identify inputs, not official provenance. Disabled/quarantine history remains in existing evidence; no backups or player worlds modified.')
    a.out.mkdir(parents=True,exist_ok=True);(a.out/'REFERENCE_PACK_IRON_SCAN.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf8')
    lines=['# Actual reference-pack jar census','',f"{result['physical_archives']} physical active jars inspected in {len(profiles)} profiles; {result['matching_physical_archives']} physical matches, {len(rows)} distinct matching SHA-256 inputs. These are reference matches, not that many compatible Iron addons.",'',
        '| Profile | Active jars | Iron reference matches |','|---|---|---|']
    lines += [f"| {p['profile']} | {p['top_level_jars']} | {p['iron_reference_archives']} |" for p in profiles]
    lines += ['','Every class and data JSON was searched, including declared embedded jars. Metadata, code and data-only matches are distinguished. No foreign code was executed. Existing saved-list review and exact-version acceptance remain separate.','',
        '| Actual archive | Mod IDs / versions | Relationship | Present in |','|---|---|---|']
    for r in rows:lines.append('| '+' | '.join(v.replace('|','/').replace('\n',' ') for v in [r['filename'],', '.join(m['id']+' '+m['version'] for m in r['mods']),r['relationship'],', '.join(r['profiles'])])+' |')
    (a.out/'REFERENCE_PACK_IRON_SCAN.md').write_text('\n'.join(lines).rstrip()+'\n',encoding='utf8')
    print(json.dumps({k:result[k] for k in ['physical_archives','matching_physical_archives','unique_matching_sha256']}),flush=True)
    if errors:print(json.dumps({'errors':errors}),flush=True);raise SystemExit(1)

if __name__=='__main__':main()
