"""Package the portability release only after exact-version evidence passes."""
from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile
from run_compatibility_profile import source_hash
root=Path(__file__).resolve().parents[1]
version="5.6.194"
oldsha="95717D911D517914435463DF64035C6CB946FBC648535D5C697D1B6B79412BA4"
jar=root/f"build/libs/arcane_horizons_equipment_and_grimoires-{version}.jar"
old=root/"build/libs/arcane_horizons_equipment_and_grimoires-5.6.193.jar"
assert hashlib.sha256(old.read_bytes()).hexdigest().upper()==oldsha
matrix=[]
for profile in ["legacy-iron-3.15.0","legacy-iron-3.15.2","expanded-47.4.10"]:
 files=sorted((root/"build/compatibility-runs").glob(profile+"*/RESULT.json"),key=lambda p:p.stat().st_mtime)
 assert files,profile
 result=json.loads(files[-1].read_text());assert result["passed"] and result["source_unchanged"],profile
 assert result["source_sha256"]==source_hash(),"Stale source evidence: "+profile
 matrix.append(result)
raw=(root/"build/verification-5.6.194-primary-package.log").read_bytes()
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
for src,name in [("docs/research/FORGE_PORTABILITY_5.6.194.md","FORGE_PORTABILITY.md"),("docs/research/completion_status_5.6.194.md","BUILD_STATUS.md"),("docs/research/BOOK_VISUAL_STANDARD.md","BOOK_VISUAL_STANDARD.md"),("docs/testing/NATURAL_BOOK_VISUAL_ACCEPTANCE.md","VISUAL_ACCEPTANCE.md")]:shutil.copy2(root/src,handoff/name)
primary=matrix[2]
for filename in ["new-addon-coverage.json","buyback-runtime-audit.json"]:
 src=Path(primary["fixture"])/filename;assert src.exists(),src
 shutil.copy2(src,handoff/filename)
shutil.copy2(root/"build/compatibility-libs/iron-api-family-audit.json",handoff/"IRON_API_FAMILY_AUDIT.json")
validation=dict(version=version,sha256=sha,primary_forge="47.4.10",matrix=matrix,protocol=88,storage_schema=3,assets_unchanged=len(assets),storage_classes_unchanged=len(storage),live_client_full_pack="pending")
(handoff/"VALIDATION.json").write_text(json.dumps(validation,indent=2)+"\n",encoding="utf-8")
(handoff/"PRODUCTION_AUDIT.txt").write_text(production.stdout,encoding="utf-8")
(handoff/"SHA256SUMS.txt").write_text(f"{sha}  {jar.name}\n",encoding="utf-8")
notes="""## 5.6.194

- Expanded the declared Iron minimum from 3.15.6 to 3.15.0 after successful isolated runtime tests.
- Six native interoperability checks passed separately on Iron 3.15.0 and 3.15.2 with Forge 47.4.0 and no IronsLib.
- Made the fixture's IronsLib dependency optional for releases that do not require it; modern defaults remain unchanged.
- All 1,803 expanded regressions passed on Forge 47.4.10 with Iron 3.16.3.
- Audited official Iron 3.4.0 and 3.4.0.11: eight directly imported newer API types are missing. These versions remain unsupported pending a separate legacy backend. Their Forge ranges are not new certified support.
- Artwork/storage layout, protocol 88 and schema 3 remain unchanged. Full-pack/client acceptance remains pending.

"""
changelog=root/"CHANGELOG.md"
if not changelog.read_text(encoding="utf-8").startswith("## "+version):changelog.write_text(notes+changelog.read_text(encoding="utf-8"),encoding="utf-8")
(handoff/"RELEASE_NOTES.md").write_text(notes,encoding="utf-8")
(handoff/"README.md").write_text("Restart Minecraft to load 5.6.194. See VALIDATION.json for the exact tested combinations and FORGE_PORTABILITY.md for unsupported combinations. No foreign jars or player saves are included.\n",encoding="utf-8")
installer=(root/"tools/install_5_6_193.ps1").read_text()
installer=installer.replace("5.6.193","NEW_VERSION").replace("5.6.192","5.6.193").replace("NEW_VERSION",version)
installer=installer.replace(oldsha,"NEW_HASH").replace("FA5122C4D60711ED7D1C7083F48E08ACD840B91DD748732E8738991DC49A57EA",oldsha).replace("NEW_HASH",sha)
(root/"tools/install_5_6_194.ps1").write_text(installer,encoding="utf-8")
bundle=root/f"build/Arcane-Horizons-Tester-{version}.zip"
with zipfile.ZipFile(bundle,"w",zipfile.ZIP_DEFLATED) as out:
 for file in sorted(handoff.iterdir()):out.write(file,file.name)
with zipfile.ZipFile(bundle) as out:assert out.testzip() is None and hashlib.sha256(out.read(jar.name)).hexdigest().upper()==sha
print(json.dumps(validation,indent=2))
