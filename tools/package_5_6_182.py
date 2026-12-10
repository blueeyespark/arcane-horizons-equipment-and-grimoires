from pathlib import Path
import hashlib,json,re,shutil,subprocess,zipfile

root=Path(__file__).resolve().parents[1]
version='5.6.182'
jar=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{version}.jar'
raw=(root/f'build/verification-{version}-release.log').read_bytes()
log=raw.decode('utf-16' if raw.startswith(b'\xff\xfe') else 'utf-8')
assert 'All 1767 required tests passed' in log and 'BUILD SUCCESSFUL' in log
sha=hashlib.sha256(jar.read_bytes()).hexdigest().upper()
oldsha='9B422B17C81E5850EE0288BC90B72EFB6238CCB78177F6C9FE04C4A45C35D2DD'
oldjar=root/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.181.jar'
assert hashlib.sha256(oldjar.read_bytes()).hexdigest().upper()==oldsha
with zipfile.ZipFile(jar) as new,zipfile.ZipFile(oldjar) as old:
    assets=[name for name in old.namelist() if name.startswith('assets/') and not name.endswith('/')]
    assert all(new.read(name)==old.read(name) for name in assets)
    assert new.testzip() is None
mc=r'C:\Users\YOUR_USERNAME\curseforge\minecraft\Install\libraries\net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar'
production=subprocess.run(['python',str(root/'tools/verify_production_mixins.py'),str(jar),mc],cwd=root,capture_output=True,text=True,check=True)
notes="""## 5.6.182

- INDEX now opens inside the same compact 392x286 book shell and display scale as Archive/Progress. All three use one shared frame renderer.
- Added four actual contents pages for all 27 destinations, contextual left-page descriptions, lock status and previous/next controls. Arrow/Page keys, Home/End and wheel browsing turn the contents pages.
- Overview pages recorded schools four at a time. Selecting a school returns to its Archive through the existing class-selection path.
- Freshly unlocked books queue the compact Index until their Master screen is initialized. Existing wide editors retain their controls and return to the compact Index. Build Planning now separates its visual return screen from its owning Master screen; its shop shortcut still opens the intended catalog.
- Nine new regressions cover destination reachability, empty final rows, page clamps, leaf/control bounds, school pagination, Archive-matched viewport/pointers and the Index access map.
- Protocol 88 and gameplay/storage schemas are unchanged. Dense editors still need individual compact/paginated redesign. Live visual, input and multiplayer acceptance remain pending.

"""
changelog=root/'CHANGELOG.md'
if not changelog.read_text(encoding='utf-8').startswith('## '+version):changelog.write_text(notes+changelog.read_text(encoding='utf-8'),encoding='utf-8')
installer=(root/'tools/install_5_6_181.ps1').read_text(encoding='utf-8').replace('5.6.181','5.6.182').replace('5.6.180','5.6.181')
installer=installer.replace(oldsha,sha).replace('D8D80066AFDA5B31C559F903D59EF3312523D1E19E554B9B98C29DBA47838A37',oldsha)
(root/'tools/install_5_6_182.ps1').write_text(installer,encoding='utf-8')
handoff=root/f'build/tester-handoff-{version}';handoff.mkdir(exist_ok=True)
shutil.copy2(jar,handoff/jar.name)
for name in ['STORAGE_CAPACITY.md','STORAGE_CRAFTING.md','STORAGE_POLISH.md','STORAGE_TRANSFERS.md','STORAGE_RECIPES.md','DEEP_STORAGE_COMPARISON.md','TESTER_GUIDE.md','BUG_REPORT_TEMPLATE.md','UNLOCK_SYSTEM.md','INDEX_UNLOCK_COVERAGE.md','REFERENCE_AUDIT.json','REFERENCE_MAP.md','API_AUDIT_SUMMARY.json']:
    shutil.copy2(root/'build/tester-handoff-5.6.181'/name,handoff/name)
shutil.copy2(root/'docs/testing/BOOK_POLISH_5.6.182.md',handoff/'BOOK_POLISH.md')
shutil.copy2(root/'docs/research/completion_status_5.6.182.md',handoff/'BUILD_STATUS.md')
shutil.copy2(root/'docs/research/books_reference_map_5.6.182.md',handoff/'REFERENCE_BOOKS.md')
shutil.copy2(root/'build/books-reference-179/manifest.json',handoff/'BOOK_REFERENCE_AUDIT.json')
(handoff/'README.md').write_text("""# Arcane Horizons 5.6.182 - compact paginated Index

Restart Minecraft. Client/server remain on protocol 88. Keep one active Arcane Horizons jar; the installer backs up 5.6.181 in the authorized test profiles.

Open the base Grimoire and choose INDEX. It now uses the same physical book frame as Archive/Progress. The 27 destinations span four contents pages. Read context on the left, select a facing-page link, and use the bottom arrows or keyboard to turn pages. Overview pages the recorded schools; selecting one opens its Archive. Existing feature requirements remain enforced.

Start with BOOK_POLISH.md for the specific controls and navigation tests. Build Planning and the other editors keep their existing data/actions. Wider editors return to the compact Index, but they have not all been rebuilt into compact pages yet. This release does not claim the entire book is visually accepted. All 1,767 required tests passed, and production/wiring/unlock audits passed; live rendered/input and multiplayer acceptance remain pending.

BUILD_STATUS.md lists the original 25 supported implementations and their compatibility limits. #26/#27 remain partial. Storage-fed recipe transfer, job queues, further workstations, fluids and external networks/automation remain unfinished. Stored items, capacity upgrades and payment rules are unchanged.

REFERENCE_BOOKS.md records the local Patchouli/Modonomicon reference audit. No reference textures, classes or foreign dependencies are included. This handoff contains our mod and documentation only, with no player saves or foreign jars. Use BUG_REPORT_TEMPLATE.md for reports.
""",encoding='utf-8')
(handoff/'RELEASE_NOTES.md').write_text(notes,encoding='utf-8')
(handoff/'PRODUCTION_AUDIT.txt').write_text(production.stdout,encoding='utf-8')
for script,name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt')]:
    result=subprocess.run(['python',str(root/'tools'/script)],cwd=root,capture_output=True,text=True,check=True)
    (handoff/name).write_text(result.stdout,encoding='utf-8')
readers=[];footers=[]
for path in sorted((root/'src/main/java/com/blueeyespark/schoolequipment/client').glob('*Screen.java')):
    text=path.read_text(encoding='utf-8')
    if 'readingScrollbar(g,' in text:readers.append(path.stem)
    if 'GrimoirePageStyle.status(g,font,' in text:footers.append(path.stem)
assert len(readers)==21 and len(footers)==24
(handoff/'POLISH_COVERAGE.json').write_text(json.dumps({'reading_rails':readers,'bounded_full_message_footers':footers,'rendered_client_acceptance':'pending'},indent=2),encoding='utf-8')
(handoff/'VALIDATION.json').write_text(json.dumps({'version':version,'protocol':88,'archive_schema':3,'required_tests_passed':1767,'build_successful':True,'unchanged_asset_files':len(assets),'reading_reports':21,'footer_pages':24,'production_selectors':4,'production_direct_calls':4,'compact_index_destinations':27,'compact_contents_pages':4,'shared_archive_frame':True,'reference_book_jars':7,'reference_screen_classes_inspected':6,'copied_foreign_assets':0,'live_client_acceptance':'pending','sha256':sha},indent=2),encoding='utf-8')
(handoff/'SHA256SUMS.txt').write_text(f'{sha}  {jar.name}\n',encoding='utf-8')
bundle=root/f'build/Arcane-Horizons-Tester-{version}.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as out:
    for file in sorted(handoff.iterdir()):out.write(file,file.name)
with zipfile.ZipFile(bundle) as out:
    assert out.testzip() is None and hashlib.sha256(out.read(jar.name)).hexdigest().upper()==sha
print(json.dumps({'sha256':sha,'tests':1767,'tester_zip':str(bundle)},indent=2))
