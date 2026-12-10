from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile
root=Path(__file__).resolve().parents[1]
version='5.6.184'
jar=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{version}.jar'
oldjar=root/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.183.jar'
oldsha='0933C40D2E0C5EF6983B07B6FDB02FCF577BDD674CFBE84E689E3D649E38907D'
raw=(root/f'build/verification-{version}-release.log').read_bytes()
log=raw.decode('utf-16' if raw.startswith(b"\xff\xfe") else 'utf-8')
assert 'All 1775 required tests passed' in log and 'BUILD SUCCESSFUL' in log
assert hashlib.sha256(oldjar.read_bytes()).hexdigest().upper()==oldsha
sha=hashlib.sha256(jar.read_bytes()).hexdigest().upper()
with zipfile.ZipFile(jar) as new,zipfile.ZipFile(oldjar) as old:
    assets=[name for name in old.namelist() if name.startswith('assets/') and not name.endswith('/')]
    assert all(new.read(name)==old.read(name) for name in assets)
    assert new.testzip() is None
    storage_prefixes=tuple('com/blueeyespark/schoolequipment/client/'+name for name in ['BookArchiveScreen','GrimoireVaultScreen','BookStorageScreen','ArchiveCapacityScreen'])
    storage_classes=[name for name in old.namelist() if name.endswith('.class') and name.startswith(storage_prefixes)]
    assert len(storage_classes)>=4 and all(new.read(name)==old.read(name) for name in storage_classes)

mc=r'C:\Users\YOUR_USERNAME\curseforge\minecraft\Install\libraries\net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar'
production=subprocess.run(['python',str(root/'tools/verify_production_mixins.py'),str(jar),mc],cwd=root,capture_output=True,text=True,check=True)
notes="""## 5.6.184

- Converted Spell Notebook, Native Reactions, Shared Library, received-observation reader, Index milestone and feature-unlock checkout to the shared compact Archive frame.
- Four-entry facing catalogs and whole-page report turns keep all records reachable without shrinking a wide dashboard. Search and editing controls remain on the contextual left leaf.
- Retained exact painted selection IDs, snapshot/revision checks, note normalization/conflict handling, sharing quota, Shift confirmation and prerequisite/payment rules. Native reaction discovery stays separate from observed cast sequences.
- Shared purple/gold selected-tab rendering now covers Chapters, Notebook and Library. Paging/search/view changes invalidate stale row actions; dirty Notebook notes block shortcuts to other readers.
- Added the mandatory book visual standard and a Gradle check audit. It inventories 11 compact screens, 29 unfinished wide editors and eight legacy Index sections, and checks 60 literal control rectangles. Storage is the sole intentional layout exception.
- All 1,775 required regressions passed. Protocol 88, storage schema 3, original assets and storage layout classes remain unchanged. Whole-book visual conversion and live input/multiplayer acceptance remain unfinished.

"""
changelog=root/'CHANGELOG.md'
if not changelog.read_text(encoding='utf-8').startswith('## '+version):changelog.write_text(notes+changelog.read_text(encoding='utf-8'),encoding='utf-8')
installer=(root/'tools/install_5_6_183.ps1').read_text(encoding='utf-8').replace('5.6.183','5.6.184').replace('5.6.182','5.6.183')
installer=installer.replace(oldsha,sha).replace('07FC654B71B02EC5C2A8A912D78F8AAB43302E900071675E16FFEF4B6D746B0F',oldsha)
(root/'tools/install_5_6_184.ps1').write_text(installer,encoding='utf-8')
handoff=root/f'build/tester-handoff-{version}';handoff.mkdir(exist_ok=True)
for source in (root/'build/tester-handoff-5.6.183').iterdir():
    if source.is_file() and source.suffix!='.jar':shutil.copy2(source,handoff/source.name)
shutil.copy2(jar,handoff/jar.name)
for source,dest in [('docs/testing/BOOK_POLISH_5.6.184.md','BOOK_POLISH.md'),('docs/research/completion_status_5.6.184.md','BUILD_STATUS.md'),('docs/research/books_reference_map_5.6.184.md','REFERENCE_BOOKS.md')]:shutil.copy2(root/source,handoff/dest)
(handoff/'README.md').write_text("""# Arcane Horizons 5.6.184 - compact book rules and deeper polish

Restart Minecraft. One active jar per profile; installation preserves 5.6.183 backups. Protocol 88 and storage schema 3 remain unchanged.

Notebook, Native Reactions, Shared Library, received-observation reading, first Index milestone and feature unlocks now share the compact Archive book. Chapter, Notebook and Library tabs share selected purple/gold styling. BOOK_POLISH.md describes input, saved-note, unlock and two-player checks.

The compact book standard is mandatory for every non-storage section. BOOK_VISUAL_STANDARD.md states the rule, and the Gradle-enforced BOOK_VISUAL_AUDIT.json inventories 11 compact screens, 29 older editors and eight legacy Index sections still needing conversion. Unfinished book layouts are not exceptions. Storage alone retains its terminal, capacity controls and native workstation tabs, reached through its compact book entry/access dialog.

All 1,775 required tests and production/wiring/unlock/visual-structure audits passed. These checks do not certify live rendered typography, mouse input, shaders, recipe overlays or multiplayer. Those remain pending. BUILD_STATUS.md describes the 25 supported cores and their limits. Storage/Workshop #26/#27 remain partial; automatic ingredient sourcing, recipe transfer, queues, further workstations, fluids and external networks/automation remain unfinished.

References informed book layout, without copied foreign artwork/classes/dependencies. This handoff contains no user saves or foreign jars. Use BUG_REPORT_TEMPLATE.md for feedback.
""",encoding='utf-8')
(handoff/'RELEASE_NOTES.md').write_text(notes,encoding='utf-8')
(handoff/'PRODUCTION_AUDIT.txt').write_text(production.stdout,encoding='utf-8')
for script,name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt'),('check_book_visual_contract.py','BOOK_VISUAL_AUDIT.json')]:
    result=subprocess.run(['python',str(root/'tools'/script)],cwd=root,capture_output=True,text=True,check=True)
    (handoff/name).write_text(result.stdout,encoding='utf-8')
readers=[];footers=[]
for path in sorted((root/'src/main/java/com/blueeyespark/schoolequipment/client').glob('*Screen.java')):
    text=path.read_text(encoding='utf-8')
    if 'readingScrollbar(g,' in text:readers.append(path.stem)
    if 'GrimoirePageStyle.status(g,font,' in text:footers.append(path.stem)
assert len(readers)==17 and len(footers)==27
visual=json.loads((root/'build/book-visual-contract.json').read_text())
compact=visual['compact_book_screens']
shutil.copy2(root/'docs/research/BOOK_VISUAL_STANDARD.md',handoff/'BOOK_VISUAL_STANDARD.md')
shutil.copy2(root/'docs/research/book_visual_migration.json',handoff/'BOOK_VISUAL_MIGRATION.json')
(handoff/'POLISH_COVERAGE.json').write_text(json.dumps({'compact_pages':compact,'reading_rails':readers,'bounded_full_message_footers':footers,'rendered_client_acceptance':'pending'},indent=2),encoding='utf-8')
(handoff/'VALIDATION.json').write_text(json.dumps({'version':version,'protocol':88,'archive_schema':3,'required_tests_passed':1775,'build_successful':True,'unchanged_asset_files':len(assets),'reading_rails':17,'footer_pages':27,'compact_deeper_screens':10,'compact_screens_total':11,'new_compact_screens':6,'pending_wide_editors':29,'pending_master_index_sections':8,'literal_controls_checked':60,'production_selectors':4,'production_direct_calls':4,'compact_index_destinations':27,'compact_contents_pages':4,'copied_foreign_assets':0,'live_client_acceptance':'pending','sha256':sha},indent=2),encoding='utf-8')
(handoff/'SHA256SUMS.txt').write_text(f'{sha}  {jar.name}\n',encoding='utf-8')
bundle=root/f'build/Arcane-Horizons-Tester-{version}.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as out:
    for file in sorted(handoff.iterdir()):out.write(file,file.name)
with zipfile.ZipFile(bundle) as out:
    assert out.testzip() is None and hashlib.sha256(out.read(jar.name)).hexdigest().upper()==sha
print(json.dumps({'sha256':sha,'tests':1775,'tester_zip':str(bundle)},indent=2))
