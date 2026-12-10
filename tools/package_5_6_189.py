from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile
root=Path(__file__).resolve().parents[1]
version='5.6.189';oldversion='5.6.188'
jar=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{version}.jar';old=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{oldversion}.jar'
oldsha='18365C7C28B9DED0F82741F3E5F531207E8420020F3FAF9DFFF313A0E17A7D7F'
raw=(root/f'build/verification-{version}-release.log').read_bytes();log=raw.decode('utf-16' if raw.startswith(b"\xff\xfe") else 'utf-8')
assert 'All 1783 required tests passed' in log and 'BUILD SUCCESSFUL' in log
final_raw=(root/'build/verification-5.6.189-finalbuild.log').read_bytes();final_log=final_raw.decode('utf-16' if final_raw.startswith(b"\xff\xfe") else 'utf-8');assert 'BUILD SUCCESSFUL' in final_log
sha=hashlib.sha256(jar.read_bytes()).hexdigest().upper();assert hashlib.sha256(old.read_bytes()).hexdigest().upper()==oldsha
with zipfile.ZipFile(jar) as new,zipfile.ZipFile(old) as prior:
    assert new.testzip() is None
    assets=[n for n in prior.namelist() if n.startswith('assets/') and not n.endswith('/')]
    assert all(new.read(n)==prior.read(n) for n in assets)
    prefix=tuple('com/blueeyespark/schoolequipment/client/'+n for n in ['BookArchiveScreen','GrimoireVaultScreen','BookStorageScreen','ArchiveCapacityScreen'])
    storage=[n for n in prior.namelist() if n.endswith('.class') and n.startswith(prefix)]
    assert len(storage)>=4 and all(new.read(n)==prior.read(n) for n in storage)
mc=r'C:\Users\YOUR_USERNAME\curseforge\minecraft\Install\libraries\net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar'
production=subprocess.run(['python',str(root/'tools/verify_production_mixins.py'),str(jar),mc],cwd=root,capture_output=True,text=True,check=True)
handoff=root/f'build/tester-handoff-{version}';handoff.mkdir(exist_ok=True);shutil.copy2(jar,handoff/jar.name)
for src,dest in [('docs/testing/BOOK_POLISH_5.6.189.md','BOOK_POLISH.md'),('docs/research/completion_status_5.6.189.md','BUILD_STATUS.md'),('docs/research/BOOK_VISUAL_STANDARD.md','BOOK_VISUAL_STANDARD.md'),('docs/research/book_visual_migration.json','BOOK_VISUAL_MIGRATION.json')]:shutil.copy2(root/src,handoff/dest)
for script,name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt'),('check_book_visual_contract.py','BOOK_VISUAL_AUDIT.json')]:
    result=subprocess.run(['python',str(root/'tools'/script)],cwd=root,capture_output=True,text=True,check=True)
    (handoff/name).write_text(result.stdout,encoding='utf-8')
visual=json.loads((root/'build/book-visual-contract.json').read_text())
validation={'version':version,'protocol':88,'storage_schema':3,'required_tests_passed':1783,'build_successful':True,'compact_screens':len(visual['compact_book_screens']),'pending_wide_screens':len(visual['remaining_wide_book_screens']),'pending_original_sections':visual['master_legacy_index_sections_pending'],'literal_controls_checked':visual['literal_controls_checked'],'assets_unchanged':len(assets),'storage_classes_unchanged':len(storage),'entire_book_converted':visual['entire_book_converted'],'live_client_acceptance':'pending','sha256':sha}
assert validation['compact_screens']==48 and validation['pending_wide_screens']==0 and validation['pending_original_sections']==[] and validation['entire_book_converted']
(handoff/'VALIDATION.json').write_text(json.dumps(validation,indent=2)+'\n',encoding='utf-8')
(handoff/'PRODUCTION_AUDIT.txt').write_text(production.stdout,encoding='utf-8');(handoff/'SHA256SUMS.txt').write_text(f'{sha}  {jar.name}\n',encoding='utf-8')
(handoff/'README.md').write_text("""# Arcane Horizons 5.6.189

Restart Minecraft to load this build. Buyback now refreshes changed inventory and disables stale sale selections. FIND IN SHOP returns to the originating build plan, including the feature-unlock cancellation route. Shop mode filters show only applicable controls and sorting changes only the active catalogue.

All 1,783 required regressions passed, including six new inventory cases. The compact layout audit remains complete: 48 screens and no pending wide book routes. Original art and storage layouts remain unchanged, as do protocol 88 and storage schema 3. Live visual/input, full-pack and multiplayer acceptance remain pending.

BUILD_STATUS.md retains the numbered 1-25 supported-core status and storage limitations. BOOK_POLISH.md describes exact changes and live checks. No user saves or foreign jars are included. No new modpack is created by this release.
""",encoding='utf-8')
notes="""## 5.6.189

- Buyback refreshes on native inventory changes and clears the old selection. Local exact-stack preflight disables missing, moved or changed items before checkout; original server financial checks remain authoritative.
- Planned-item shopping retains its originating plan as the return destination, including locked-feature cancellation. Returning refreshes plan counts.
- Sorting changes only the active catalogue. Type/provider/sort controls appear only in modes that use them; native row order is explained elsewhere.
- Added six regression cases for copied/moved/counted/damaged/renamed/NBT-mutated stacks and exact local sale preflight. All 1,783 required regressions passed.
- Shared book layout remains complete at 48 compact screens. Original artwork and storage layout classes, protocol 88 and storage schema 3 are unchanged. Live rendered and multiplayer acceptance remain pending.

"""
p=root/'CHANGELOG.md'
if not p.read_text(encoding='utf-8').startswith('## '+version):p.write_text(notes+p.read_text(encoding='utf-8'),encoding='utf-8')
(handoff/'RELEASE_NOTES.md').write_text(notes,encoding='utf-8')
installer=(root/'tools/install_5_6_188.ps1').read_text()
installer=installer.replace('5.6.188','NEW_VERSION').replace('5.6.187','5.6.188').replace('NEW_VERSION',version)
installer=installer.replace('18365C7C28B9DED0F82741F3E5F531207E8420020F3FAF9DFFF313A0E17A7D7F','NEW_HASH').replace('384A6BB2527574A6F5A4292F0028E564B0D94A80EF3C66F01317A1EAC9034143',oldsha).replace('NEW_HASH',sha)
installer=installer[installer.index('$ErrorActionPreference'):]
(root/'tools/install_5_6_189.ps1').write_text(installer,encoding='utf-8')
bundle=root/f'build/Arcane-Horizons-Tester-{version}.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as out:
    for file in sorted(handoff.iterdir()):out.write(file,file.name)
with zipfile.ZipFile(bundle) as out:assert out.testzip() is None and hashlib.sha256(out.read(jar.name)).hexdigest().upper()==sha
print(json.dumps(validation,indent=2))
