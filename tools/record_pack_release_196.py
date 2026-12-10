"""Reconcile pack manifests after a verified 5.6.196 install; native jars must be unchanged."""
from pathlib import Path
import hashlib,json,shutil
ROOT=Path(__file__).resolve().parents[1];BASE=Path(r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Instances')
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest().upper()
def write(p,d):p.write_text(json.dumps(d,indent=2)+'\n',encoding='utf-8')
validation=json.loads((ROOT/'build/tester-handoff-5.6.196/VALIDATION.json').read_text())
old='arcane_horizons_equipment_and_grimoires-5.6.195.jar';new=old.replace('195','196')
plans=[]
for i in range(1,7):
    name='magic play test'+(' '+str(i) if i>1 else '')
    profile=BASE/name;p=profile/'ARCANE_HORIZONS_TEST_PACK.json';manifest=json.loads(p.read_text())
    files={f['name']:f['sha256'].upper() for f in manifest['files']}
    if i<=4:
        if old in files:assert files.pop(old)=='EFDC9A4FA8C83FE4AC06AC15E2874D250175A5664639FB14D5FD2485D66FE5EE'
        else:assert files[new]==validation['sha256']
        files[new]=validation['sha256']
    actual={f.name:sha(f) for f in (profile/'mods').glob('*.jar')}
    assert actual==files,'Unexpected addon or installed build change: '+name
    meta=json.loads((profile/'minecraftinstance.json').read_text(encoding='utf-8-sig'))
    manifest['configured_forge']=meta['baseModLoader']['forgeVersion']
    manifest['loader_assignment_pending']=manifest['configured_forge']!=manifest['forge']
    manifest['target_memory_mb']=10240 if manifest['iron']=='3.16.3' else 8192
    manifest['configured_memory_mb']=meta['allocatedMemory']
    manifest['memory_assignment_pending']=not meta['isMemoryOverride'] or meta['allocatedMemory']!=manifest['target_memory_mb']
    plans.append((profile,p,manifest,files))
rows=[]
for profile,p,manifest,files in plans:
    backup=profile/'arcane-horizons-pack-backups/release-5.6.196';backup.mkdir(exist_ok=True)
    if not (backup/p.name).exists():shutil.copy2(p,backup/p.name)
    readme=profile/'ARCANE_HORIZONS_README.txt'
    if not (backup/readme.name).exists():shutil.copy2(readme,backup/readme.name)
    if manifest['full_arcane_horizons']:
        manifest['arcane_horizons_build']='5.6.196'
        manifest['files']=[dict(name=n,sha256=h.lower()) for n,h in sorted(files.items())]
        readme.write_text(readme.read_text().replace('Full Arcane Horizons 5.6.195 included.','Full Arcane Horizons 5.6.196 included.'),encoding='utf-8')
    else:manifest['arcane_horizons_build']=None
    lines=[line for line in readme.read_text().splitlines() if not line.startswith('LOADER REPAIR PENDING:')]
    if manifest['loader_assignment_pending']:lines.append('LOADER REPAIR PENDING: launcher currently selects '+manifest['configured_forge']+'; assigned test target is '+manifest['forge']+'.')
    readme.write_text('\n'.join(lines)+'\n',encoding='utf-8')
    manifest['release_evidence']=str(ROOT/'build/tester-handoff-5.6.196/VALIDATION.json')
    write(p,manifest)
    shutil.copy2(ROOT/'docs/testing/SIX_PACK_TEST_GUIDE_5.6.196.md',profile/'ARCANE_HORIZONS_TEST_GUIDE.md')
    rows.append(dict(profile=profile.name,forge=manifest['forge'],configured_forge=manifest['configured_forge'],loader_assignment_pending=manifest['loader_assignment_pending'],memory_assignment_pending=manifest['memory_assignment_pending'],iron=manifest['iron'],jars=len(files),arcane_horizons=manifest['arcane_horizons_build'],native_addon_hashes_preserved=True,client_startup='pending'))
out=ROOT/'build/pack-release-196';out.mkdir(exist_ok=True);write(out/'VERIFIED_PACKS.json',rows)
print(json.dumps(rows,indent=2))
