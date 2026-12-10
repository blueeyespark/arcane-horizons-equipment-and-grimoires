"""Stage exact author releases for content-focused research. Never installs or executes addons."""
from pathlib import Path
from concurrent.futures import ThreadPoolExecutor
import hashlib,json,tomllib,urllib.request,zipfile
from build_iron_addon_knowledge import declared_content
from audit_six_pack_addon_linkage import class_shape

ROOT=Path(__file__).resolve().parents[1];OUT=ROOT/'build/addon-discovery-2026-11-16'
CF=[
    ('order-quarter-spell','oqs-order-quarter-spell-irons-spells-addon',1804386,9631469,'order_quarter_spell-1.0.3.jar'),
    ('unholyhexcraft','unholyhexcraft',1797503,9622608,'unholyhexcraft-forge-1.2.0.jar'),
    ('universal-spell','us-universal-spell-irons-spells-addon',1576010,9622827,'universal_spell-1.0.6-all.jar')]
MR=['bielggs-spells-addon','unraveling-the-spells','dark-doppelganger','elder-tales']

def stage(spec):
    slug,file,url,hashes,page,version,source=spec
    folder=OUT/'staged'/slug;folder.mkdir(parents=True,exist_ok=True);path=folder/Path(file).name
    if not path.exists():
        request=urllib.request.Request(url,headers={'User-Agent':'ArcaneHorizons-LocalCompatibilityResearch/1.0'})
        with urllib.request.urlopen(request,timeout=90) as response:data=response.read()
        path.write_bytes(data)
    data=path.read_bytes()
    for algorithm,expected in hashes.items():assert hashlib.new(algorithm,data).hexdigest()==expected,(slug,algorithm)
    with zipfile.ZipFile(path) as jar:
        assert jar.testzip() is None
        meta=tomllib.loads(jar.read('META-INF/mods.toml').decode('utf-8-sig'))
        classes={}
        for n in jar.namelist():
            if n.endswith('.class') and not n.startswith('META-INF/'):
                shape=class_shape(jar.read(n));classes[shape['name']]=shape
        def extends(name,target,seen=None):
            if name==target:return True
            seen=set() if seen is None else seen
            if name in seen or name not in classes:return False
            seen.add(name)
            return any(extends(p,target,seen) for p in classes[name]['parents'])
        spells=sorted(n for n in classes if extends(n,'io/redspace/ironsspellbooks/api/spells/AbstractSpell'))
        books=sorted(n for n in classes if any(extends(n,t) for t in ['io/redspace/ironsspellbooks/item/SpellBook','io/redspace/ironsspellbooks/item/UniqueSpellBook']))
    return dict(slug=slug,file=file,version=version,source=source,project_url=page,download_url=url,
        sha256=hashlib.sha256(data).hexdigest(),sha512=hashlib.sha512(data).hexdigest(),
        verified_author_hashes=sorted(hashes),mods=meta.get('mods',[]),dependencies=meta.get('dependencies',{}),
        declared_content=declared_content(path),spell_subclasses=spells,spellbook_subclasses=books,
        registry_candidates=sorted(n for n in classes if 'registr' in n.lower() and any(s in n.lower() for s in ['school','spell','orb','item'])),
        installed=False,runtime_verified=False,
        scope='Published Forge 1.20.1 research input. Class/resource declarations are not live registration. CDN-only inputs have local integrity hashes, not independently published author hashes.')

def main():
    specs=[]
    for slug,project,project_id,file_id,file in CF:
        url=f'https://edge.forgecdn.net/files/{file_id//1000}/{file_id%1000}/{file}'
        specs.append((slug,file,url,{},f'https://www.curseforge.com/minecraft/mc-mods/{project}/files/{file_id}',None,'author CurseForge file listing/CDN'))
    for slug in MR:
        versions=json.loads((OUT/(slug+'-versions.json')).read_text())
        v=max(versions,key=lambda r:r['date_published']);f=next((f for f in v['files'] if f.get('primary')),v['files'][0])
        assert 'forge' in v['loaders'] and '1.20.1' in v['game_versions']
        specs.append((slug,f['filename'],f['url'],f['hashes'],'https://modrinth.com/mod/'+slug+'/version/'+v['id'],v['version_number'],'author Modrinth version API'))
    def safe(spec):
        try:return stage(spec)
        except Exception as error:return dict(slug=spec[0],error=str(error),installed=False,runtime_verified=False)
    with ThreadPoolExecutor(max_workers=3) as pool:results=list(pool.map(safe,specs))
    (OUT/'CONTENT_REFRESH_CANDIDATES.json').write_text(json.dumps(results,indent=2)+'\n')
    print(json.dumps([dict(slug=r['slug'],file=r.get('file'),mods=[m['modId'] for m in r.get('mods',[])],spell_classes=len(r.get('spell_subclasses',[])),error=r.get('error')) for r in results],indent=2))

if __name__=='__main__':main()
