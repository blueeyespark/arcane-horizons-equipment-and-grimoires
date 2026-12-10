"""Package native orb application fixes with source-hashed modern and historical checks."""
from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile
from run_compatibility_profile import source_hash
from run_legacy_container_probe import fingerprint
ROOT=Path(__file__).resolve().parents[1];VERSION='5.6.203'
def digest(p):return hashlib.sha256(p.read_bytes()).hexdigest().upper()
def latest(folder,pattern):
    files=sorted(folder.glob(pattern),key=lambda p:p.stat().st_mtime);assert files,pattern
    return json.loads(files[-1].read_text())
matrix=[]
for profile in ['legacy-iron-3.15.0','content-47.4.10','legacy-iron-3.15.2','legacy-iron-3.15.6','core-47.4.28']:
    r=latest(ROOT/'build/compatibility-runs',profile+'-*/RESULT.json')
    assert r['passed'] and r['source_unchanged'] and r['source_sha256']==source_hash() and r['native_preflight']['passed'],profile
    matrix.append(r)
probes=[]
for iron in ['1.20.1-3.4.0','1.20.1-3.4.0.11']:
    r=latest(ROOT/'build/legacy-container-runs',iron+'-*/RESULT.json')
    assert r['passed'] and r['required_tests']==13 and r['source_sha256']==fingerprint(),iron
    probes.append(r)
log=(ROOT/'build/verification-5.6.203-primary-package.log').read_bytes()
assert 'BUILD SUCCESSFUL' in log.decode('utf-16' if log.startswith(b'\xff\xfe') else 'utf-8',errors='replace')
jar=ROOT/f'build/libs/arcane_horizons_equipment_and_grimoires-{VERSION}.jar'
old=ROOT/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.202.jar'
assert digest(old)=='F3E044DBB2E11F37E936ECB543C244846D66049221B755064C4AEB0BC7EE478F'
with zipfile.ZipFile(jar) as z,zipfile.ZipFile(old) as prior:
    assert z.testzip() is None
    assert VERSION in z.read('META-INF/mods.toml').decode('utf-8')
    assets=[n for n in prior.namelist() if n.startswith('assets/') and not n.endswith('/')]
    prefixes=tuple('com/blueeyespark/schoolequipment/client/'+n for n in ['BookArchiveScreen','GrimoireVaultScreen','BookStorageScreen','ArchiveCapacityScreen'])
    storage=[n for n in prior.namelist() if n.endswith('.class') and n.startswith(prefixes)]
    assert all(z.read(n)==prior.read(n) for n in assets+storage)
handoff=ROOT/f'build/tester-handoff-{VERSION}';handoff.mkdir(exist_ok=True);shutil.copy2(jar,handoff/jar.name)
for script,name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt'),('check_book_visual_contract.py','BOOK_VISUAL_AUDIT.json')]:
    r=subprocess.run(['python',str(ROOT/'tools'/script)],cwd=ROOT,capture_output=True,text=True,check=True);(handoff/name).write_text(r.stdout,encoding='utf-8')
mc=r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Install/libraries/net/minecraft/client/1.20.1-20230612.114412/client-1.20.1-20230612.114412-srg.jar'
r=subprocess.run(['python',str(ROOT/'tools/verify_production_mixins.py'),str(jar),mc],cwd=ROOT,capture_output=True,text=True,check=True);(handoff/'PRODUCTION_AUDIT.txt').write_text(r.stdout)
for src,name in [('docs/research/FORGE_PORTABILITY_5.6.203.md','FORGE_PORTABILITY.md'),('docs/research/completion_status_5.6.195.md','BUILD_STATUS.md'),('docs/testing/SIX_PACK_TEST_GUIDE_5.6.203.md','SIX_PACK_TEST_GUIDE.md'),('docs/research/BOOK_VISUAL_STANDARD.md','BOOK_VISUAL_STANDARD.md')]:shutil.copy2(ROOT/src,handoff/name)
for name in ['content-195-coverage.json','new-addon-coverage.json','buyback-runtime-audit.json']:shutil.copy2(Path(matrix[1]['fixture'])/name,handoff/name)
shutil.copy2(ROOT/'build/compatibility-libs/iron-api-family-audit-203.json',handoff/'IRON_API_FAMILY_AUDIT.json')
shutil.copy2(ROOT/'build/compatibility-libs/native-profile-preflight-203.json',handoff/'NATIVE_PROFILE_PREFLIGHT.json')
shutil.copy2(ROOT/'build/magic-addon-audit-203/CURRENT_PACKS.json',handoff/'CURRENT_PACKS.json')
validation=dict(version=VERSION,sha256=digest(jar),matrix=matrix,historical_backend_probes=probes,assets_unchanged=len(assets),storage_classes_unchanged=len(storage),protocol=88,storage_schema=3,full_pack_client_startup='pending',historical_full_mod_support=False)
(handoff/'VALIDATION.json').write_text(json.dumps(validation,indent=2)+'\n')
notes='''## 5.6.203

- Observe every registered native school through a shared older/newer Iron metadata adapter, including actual power/resistance attributes, focus tags, damage type IDs and exposed learning/loot flags.
- Replace hardcoded school attribute-name guesses with registry observations. Preserve registered IDs and native aliases separately; unknown historical flags remain unknown.
- Expose read-only native school diagnostics through /arcane_horizons compatibility schools <school_id>, protected by the existing Index access rule. Native casting hooks and server/player progression remain authoritative.
- Add shared cross-version school identity, unusual naming, immutable snapshot and broken-field isolation checks.
- Fresh modern verification: 1,834 content tests and 28 native tests on each of four other targets. Historical backend-only probes: 13 tests on each 3.4 release. Full historical mod support and client/multiplayer acceptance remain pending.
- Native addon jars, artwork, storage UI, protocol 88 and schema 3 are preserved.

'''
changelog=ROOT/'CHANGELOG.md'
if not changelog.read_text(encoding='utf-8').startswith('## '+VERSION):changelog.write_text(notes+changelog.read_text(encoding='utf-8'),encoding='utf-8')
(handoff/'RELEASE_NOTES.md').write_text(notes,encoding='utf-8');(handoff/'SHA256SUMS.txt').write_text(digest(jar)+'  '+jar.name+'\n')
with zipfile.ZipFile(ROOT/f'build/Arcane-Horizons-Tester-{VERSION}.zip','w',zipfile.ZIP_DEFLATED) as z:
    for p in sorted(handoff.iterdir()):z.write(p,p.name)
print(json.dumps(validation,indent=2))
