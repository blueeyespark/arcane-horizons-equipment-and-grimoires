"""Package installed-upgrade evidence only with fresh source-hashed modern and historical checks."""
from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile
from run_compatibility_profile import source_hash
from run_legacy_container_probe import fingerprint
ROOT=Path(__file__).resolve().parents[1];VERSION='5.6.198'
def digest(p):return hashlib.sha256(p.read_bytes()).hexdigest().upper()
def latest(folder,pattern):
    files=sorted(folder.glob(pattern),key=lambda p:p.stat().st_mtime);assert files,pattern
    return json.loads(files[-1].read_text())
matrix=[]
for profile in ['legacy-iron-3.15.0','content-47.4.10']:
    r=latest(ROOT/'build/compatibility-runs',profile+'-*/RESULT.json')
    assert r['passed'] and r['source_unchanged'] and r['source_sha256']==source_hash(),profile
    matrix.append(r)
probes=[]
for iron in ['1.20.1-3.4.0','1.20.1-3.4.0.11']:
    r=latest(ROOT/'build/legacy-container-runs',iron+'-*/RESULT.json')
    assert r['passed'] and r['required_tests']==9 and r['source_sha256']==fingerprint(),iron
    probes.append(r)
log=(ROOT/'build/verification-5.6.198-primary-package.log').read_bytes()
assert 'BUILD SUCCESSFUL' in log.decode('utf-16' if log.startswith(b'\xff\xfe') else 'utf-8',errors='replace')
jar=ROOT/f'build/libs/arcane_horizons_equipment_and_grimoires-{VERSION}.jar'
old=ROOT/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.197.jar'
assert digest(old)=='BFE1FF0BC1B74BF7F2821EA6C86DADA437AF1FE75CE7B74FEC0AF72E8F084C7F'
with zipfile.ZipFile(jar) as z,zipfile.ZipFile(old) as prior:
    assert z.testzip() is None
    assets=[n for n in prior.namelist() if n.startswith('assets/') and not n.endswith('/')]
    prefixes=tuple('com/blueeyespark/schoolequipment/client/'+n for n in ['BookArchiveScreen','GrimoireVaultScreen','BookStorageScreen','ArchiveCapacityScreen'])
    storage=[n for n in prior.namelist() if n.endswith('.class') and n.startswith(prefixes)]
    assert all(z.read(n)==prior.read(n) for n in assets+storage)
handoff=ROOT/f'build/tester-handoff-{VERSION}';handoff.mkdir(exist_ok=True);shutil.copy2(jar,handoff/jar.name)
for script,name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt'),('check_book_visual_contract.py','BOOK_VISUAL_AUDIT.json')]:
    r=subprocess.run(['python',str(ROOT/'tools'/script)],cwd=ROOT,capture_output=True,text=True,check=True);(handoff/name).write_text(r.stdout,encoding='utf-8')
mc=r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Install/libraries/net/minecraft/client/1.20.1-20230612.114412/client-1.20.1-20230612.114412-srg.jar'
r=subprocess.run(['python',str(ROOT/'tools/verify_production_mixins.py'),str(jar),mc],cwd=ROOT,capture_output=True,text=True,check=True);(handoff/'PRODUCTION_AUDIT.txt').write_text(r.stdout)
for src,name in [('docs/research/FORGE_PORTABILITY_5.6.198.md','FORGE_PORTABILITY.md'),('docs/research/completion_status_5.6.195.md','BUILD_STATUS.md'),('docs/testing/SIX_PACK_TEST_GUIDE_5.6.198.md','SIX_PACK_TEST_GUIDE.md'),('docs/research/BOOK_VISUAL_STANDARD.md','BOOK_VISUAL_STANDARD.md')]:shutil.copy2(ROOT/src,handoff/name)
for name in ['content-195-coverage.json','new-addon-coverage.json','buyback-runtime-audit.json']:shutil.copy2(Path(matrix[1]['fixture'])/name,handoff/name)
shutil.copy2(ROOT/'build/compatibility-libs/iron-api-family-audit-198.json',handoff/'IRON_API_FAMILY_AUDIT.json')
validation=dict(version=VERSION,sha256=digest(jar),matrix=matrix,historical_backend_probes=probes,assets_unchanged=len(assets),storage_classes_unchanged=len(storage),protocol=88,storage_schema=3,full_pack_client_startup='pending',historical_full_mod_support=False)
(handoff/'VALIDATION.json').write_text(json.dumps(validation,indent=2)+'\n')
notes='''## 5.6.198

- Added bounded immutable installed-orb evidence across native modern and historical Iron API families, retaining exact addon definition IDs and counts.
- Connected Relic Appraisal to this reader after existing serialized-data validation. Unknown identities, negative counts and total overflow are rejected without rewriting item data or foreign caches.
- Added modern registry-wide and historical installed-orb tests. Full historical mod support remains unfinished; minimum Iron stays 3.15.0.
- Full-pack client gameplay, spell effects and multiplayer acceptance remain pending. Artwork and storage layout are unchanged.

'''
changelog=ROOT/'CHANGELOG.md'
if not changelog.read_text(encoding='utf-8').startswith('## '+VERSION):changelog.write_text(notes+changelog.read_text(encoding='utf-8'),encoding='utf-8')
(handoff/'RELEASE_NOTES.md').write_text(notes,encoding='utf-8');(handoff/'SHA256SUMS.txt').write_text(digest(jar)+'  '+jar.name+'\n')
with zipfile.ZipFile(ROOT/f'build/Arcane-Horizons-Tester-{VERSION}.zip','w',zipfile.ZIP_DEFLATED) as z:
    for p in sorted(handoff.iterdir()):z.write(p,p.name)
print(json.dumps(validation,indent=2))
