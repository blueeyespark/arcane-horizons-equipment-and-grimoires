"""Package the portability release only after exact-version evidence passes."""
from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile
from run_compatibility_profile import source_hash
root=Path(__file__).resolve().parents[1]
version="5.6.195"
oldsha="AAA406A4AEC50F4982461E5FBC7209B65D40CF39D6A9F87BFEAD938667372F76"
jar=root/f"build/libs/arcane_horizons_equipment_and_grimoires-{version}.jar"
old=root/"build/libs/arcane_horizons_equipment_and_grimoires-5.6.194.jar"
assert hashlib.sha256(old.read_bytes()).hexdigest().upper()==oldsha
matrix=[]
for profile in ["legacy-iron-3.15.0","content-47.4.10"]:
 files=sorted((root/"build/compatibility-runs").glob(profile+"*/RESULT.json"),key=lambda p:p.stat().st_mtime)
 assert files,profile
 result=json.loads(files[-1].read_text());assert result["passed"] and result["source_unchanged"],profile
 assert result["source_sha256"]==source_hash(),"Stale source evidence: "+profile
 matrix.append(result)
raw=(root/"build/verification-5.6.195-primary-package.log").read_bytes()
log=raw.decode("utf-16" if raw.startswith(b"\xff\xfe") else "utf-8",errors="replace")
assert "BUILD SUCCESSFUL" in log
sha=hashlib.sha256(jar.read_bytes()).hexdigest().upper()
with zipfile.ZipFile(jar) as new,zipfile.ZipFile(old) as prior:
 assert new.testzip() is None
 assets=[n for n in prior.namelist() if n.startswith("assets/") and not n.endswith("/")]
 assert all(new.read(n)==prior.read(n) for n in assets)
 prefix=tuple("com/blueeyespark/schoolequipment/client/"+n for n in ["BookArchiveScreen","GrimoireVaultScreen","BookStorageScreen","ArchiveCapacityScreen"])
 storage=[n for n in prior.namelist() if n.endswith(".class") and n.startswith(prefix)]
 assert all(new.read(n)==prior.read(n) for n in storage)
mc=r"C:\Users\YOUR_USERNAME\curseforge\minecraft\Install\libraries\net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar"
production=subprocess.run(["python",str(root/"tools/verify_production_mixins.py"),str(jar),mc],cwd=root,capture_output=True,text=True,check=True)
handoff=root/f"build/tester-handoff-{version}";handoff.mkdir(exist_ok=True);shutil.copy2(jar,handoff/jar.name)
for script,name in [("check_release_wiring.py","WIRING_AUDIT.json"),("check_index_unlock_coverage.py","INDEX_UNLOCK_AUDIT.txt"),("check_book_visual_contract.py","BOOK_VISUAL_AUDIT.json")]:
 result=subprocess.run(["python",str(root/"tools"/script)],cwd=root,capture_output=True,text=True,check=True)
 (handoff/name).write_text(result.stdout,encoding="utf-8")
for src,name in [("docs/research/FORGE_PORTABILITY_5.6.195.md","FORGE_PORTABILITY.md"),("docs/research/completion_status_5.6.195.md","BUILD_STATUS.md"),("docs/research/BOOK_VISUAL_STANDARD.md","BOOK_VISUAL_STANDARD.md"),("docs/testing/NATURAL_BOOK_VISUAL_ACCEPTANCE.md","VISUAL_ACCEPTANCE.md")]:shutil.copy2(root/src,handoff/name)
primary=matrix[1]
for filename in ["new-addon-coverage.json","buyback-runtime-audit.json"]:
 src=Path(primary["fixture"])/filename;assert src.exists(),src
 shutil.copy2(src,handoff/filename)
shutil.copy2(root/"build/compatibility-libs/iron-api-family-audit.json",handoff/"IRON_API_FAMILY_AUDIT.json")
from run_legacy_container_probe import fingerprint
probes=sorted((root/"build/legacy-container-runs").glob("*/RESULT.json"),key=lambda p:p.stat().st_mtime)
probe=json.loads(probes[-1].read_text());assert probe["passed"] and probe["required_tests"]==5 and probe["source_sha256"]==fingerprint()
(handoff/"LEGACY_CONTAINER_PROBE.json").write_text(json.dumps(probe,indent=2)+"\n",encoding="utf-8")
content=Path(primary["fixture"])/"content-195-coverage.json";assert content.exists();shutil.copy2(content,handoff/content.name)
for src,name in [("docs/research/CONTENT_FORGE_TARGETS_2026-10-31.md","CONTENT_FORGE_TARGETS.md"),("docs/research/PLAYTEST_EXPANSION_2026-11-05.md","PLAYTEST_EXPANSION.md"),("build/multi-pack-195/CONTENT_FORGE_COHORTS.json","CONTENT_FORGE_COHORTS.json"),("build/multi-pack-195/CONTENT_FORGE_COHORTS.csv","CONTENT_FORGE_COHORTS.csv")]:shutil.copy2(root/src,handoff/name)
validation=dict(version=version,sha256=sha,primary_forge="47.4.10",matrix=matrix,protocol=88,storage_schema=3,assets_unchanged=len(assets),storage_classes_unchanged=len(storage),live_client_full_pack="pending")
(handoff/"VALIDATION.json").write_text(json.dumps(validation,indent=2)+"\n",encoding="utf-8")
(handoff/"PRODUCTION_AUDIT.txt").write_text(production.stdout,encoding="utf-8")
(handoff/"SHA256SUMS.txt").write_text(f"{sha}  {jar.name}\n",encoding="utf-8")
notes="""## 5.6.195

- Added a native container reader/writer supporting both historical mutable SpellData containers and modern SpellSlot containers without directly linking modern-only slot classes.
- Staged native writes preserve exact levels, locks, count and unrelated item data; changed destinations reject stale commits. Loadout sanitation now happens before the writer snapshot.
- Fixed buyback inspection of native lazily initialized book capabilities by quoting copies rather than changing owned items.
- Added five native container transaction regressions, plus an isolated historical-backend probe. The full mod's Iron minimum remains 3.15.0: legacy orb/equipment APIs are not backported yet.
- Expanded the optional integration fixture with Geomancy Plus, Ashen Grimoire, Hazen N Stuff and Elemental Synergies and their native libraries. Elemental Synergies' undeclared Familiars Lib dependency is retained in the failure evidence.
- Added exact native content registration, every-level import/loadout, synthetic mastery record and native orb checks. These do not certify ritual/effect/set mechanics.
- Added guarded equipment ownership policies for Hazen and Elemental Synergies without inventing numerical conditional bonuses.
- Added read-only multi-pack Forge/Iron cohort reports. The five new profiles are empty; their Forge settings were not changed.
- Artwork, storage layouts, protocol 88 and schema 3 remain unchanged. Full client/multiplayer acceptance remains pending.

"""
changelog=root/"CHANGELOG.md"
if not changelog.read_text(encoding="utf-8").startswith("## "+version):changelog.write_text(notes+changelog.read_text(encoding="utf-8"),encoding="utf-8")
(handoff/"RELEASE_NOTES.md").write_text(notes,encoding="utf-8")
(handoff/"README.md").write_text("Restart Minecraft to load 5.6.195. See VALIDATION.json for the exact tested combinations and FORGE_PORTABILITY.md for unsupported combinations. No foreign jars or player saves are included.\n",encoding="utf-8")
installer=(root/"tools/install_5_6_194.ps1").read_text()
installer=installer.replace("5.6.194","NEW_VERSION").replace("5.6.193","5.6.194").replace("NEW_VERSION",version)
installer=installer.replace(oldsha,"NEW_HASH").replace("95717D911D517914435463DF64035C6CB946FBC648535D5C697D1B6B79412BA4",oldsha).replace("NEW_HASH",sha)
(root/"tools/install_5_6_195.ps1").write_text(installer,encoding="utf-8")
bundle=root/f"build/Arcane-Horizons-Tester-{version}.zip"
with zipfile.ZipFile(bundle,"w",zipfile.ZIP_DEFLATED) as out:
 for file in sorted(handoff.iterdir()):out.write(file,file.name)
with zipfile.ZipFile(bundle) as out:assert out.testzip() is None and hashlib.sha256(out.read(jar.name)).hexdigest().upper()==sha
print(json.dumps(validation,indent=2))
