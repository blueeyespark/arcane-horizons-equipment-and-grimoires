"""Read-only installed jar/hash census across the six Iron compatibility profiles."""
from pathlib import Path
import hashlib,json,tomllib,zipfile
ROOT=Path(__file__).resolve().parents[1]
BASE=ROOT.parents[2]
rows=[]
for i in range(1,7):
    profile=BASE/('magic play test'+(' '+str(i) if i>1 else ''))
    manifest=json.loads((profile/'ARCANE_HORIZONS_TEST_PACK.json').read_text())
    expected={f['name']:f['sha256'].lower() for f in manifest['files']}
    actual={};candidates=[];errors=[]
    for path in sorted((profile/'mods').glob('*.jar')):
        with path.open('rb') as stream:actual[path.name]=hashlib.file_digest(stream,'sha256').hexdigest()
        try:
            with zipfile.ZipFile(path) as z:
                if 'META-INF/mods.toml' not in z.namelist():continue
                raw=z.read('META-INF/mods.toml')
                try:metadata=tomllib.loads(raw.decode('utf-8-sig'))
                except UnicodeDecodeError:metadata=tomllib.loads(raw.decode('cp1252'))
                for mod in metadata.get('mods',[]):
                    deps=metadata.get('dependencies',{}).get(mod['modId'],[])
                    if mod['modId']=='irons_spellbooks' or any(d.get('modId')=='irons_spellbooks' for d in deps):
                        candidates.append(dict(jar=path.name,id=mod['modId'],declared_version=mod.get('version'),dependencies=deps))
        except (ValueError,KeyError,zipfile.BadZipFile) as e:errors.append(dict(jar=path.name,error=str(e)))
    row=dict(profile=profile.name,jars=len(actual),added=sorted(actual.keys()-expected.keys()),
        removed=sorted(expected.keys()-actual.keys()),changed=sorted(k for k in actual.keys()&expected.keys() if actual[k]!=expected[k]),
        iron_declared_candidates=candidates,metadata_errors=errors,
        scope='Physical jars and native metadata only; nested library selection and active registrations require runtime checks.')
    rows.append(row)
    print(profile.name, 'jars',len(actual),'added',row['added'],'removed',row['removed'],'changed',row['changed'],flush=True)
out=ROOT/'build/magic-addon-audit-203';out.mkdir(exist_ok=True)
(out/'CURRENT_PACKS.json').write_text(json.dumps(rows,indent=2)+'\n',encoding='utf-8')
