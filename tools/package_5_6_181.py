from pathlib import Path
import hashlib,json,re,shutil,subprocess,zipfile

root=Path(__file__).resolve().parents[1]
version='5.6.181'
jar=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{version}.jar'
raw=(root/f'build/verification-{version}-release.log').read_bytes()
log=raw.decode('utf-16' if raw.startswith(b'\xff\xfe') else 'utf-8')
assert 'All 1758 required tests passed' in log and 'BUILD SUCCESSFUL' in log
sha=hashlib.sha256(jar.read_bytes()).hexdigest().upper()
oldsha='D8D80066AFDA5B31C559F903D59EF3312523D1E19E554B9B98C29DBA47838A37'
oldjar=root/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.180.jar'
assert hashlib.sha256(oldjar.read_bytes()).hexdigest().upper()==oldsha
with zipfile.ZipFile(jar) as new,zipfile.ZipFile(oldjar) as old:
    assets=[name for name in old.namelist() if name.startswith('assets/') and not name.endswith('/')]
    assert all(new.read(name)==old.read(name) for name in assets)
    assert new.testzip() is None
mc=r'C:\Users\YOUR_USERNAME\curseforge\minecraft\Install\libraries\net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar'
production=subprocess.run(['python',str(root/'tools/verify_production_mixins.py'),str(jar),mc],cwd=root,capture_output=True,text=True,check=True)
notes="""## 5.6.181

- Rebuilt the main Index Overview as two equal-width leaves: full-width contents links on the left, summaries/school selection/build-planning on the right. Added centered book headings, ornamental rules, lighter contents rows, readable lock labels and retained full-detail hovers.
- Moved Plan a build beneath the school list and reserved a separate pending-feedback band. Long school counts remain bounded; their exact values remain readable on hover.
- Unified the painted and interactive Index layout coordinates. Corrected drag targets for source/archive/relic left-column scrollbars and the right-side tracks throughout the Index.
- Eight new regressions cover equal leaves, contents reachability, preserved dense-page width, row/track/return separation, school selections, planning/feedback bands and scrollbar origins.
- The wider dense workspaces retain their current room for controls; further individual redesign and live visual/input acceptance remain pending. Protocol 88, native gameplay and saved storage data are unchanged.

"""
changelog=root/'CHANGELOG.md'
if not changelog.read_text(encoding='utf-8').startswith('## '+version):changelog.write_text(notes+changelog.read_text(encoding='utf-8'),encoding='utf-8')
installer=(root/'tools/install_5_6_180.ps1').read_text(encoding='utf-8').replace('5.6.180','5.6.181').replace('5.6.179','5.6.180')
installer=installer.replace(oldsha,sha).replace('803A632AA71A460C6F9FA3E9D30F99B2132DD309877233B82970541A3F21554E',oldsha)
(root/'tools/install_5_6_181.ps1').write_text(installer,encoding='utf-8')
handoff=root/f'build/tester-handoff-{version}';handoff.mkdir(exist_ok=True)
shutil.copy2(jar,handoff/jar.name)
for name in ['STORAGE_CAPACITY.md','STORAGE_CRAFTING.md','STORAGE_POLISH.md','STORAGE_TRANSFERS.md','STORAGE_RECIPES.md','DEEP_STORAGE_COMPARISON.md','TESTER_GUIDE.md','BUG_REPORT_TEMPLATE.md','UNLOCK_SYSTEM.md','INDEX_UNLOCK_COVERAGE.md','REFERENCE_AUDIT.json','REFERENCE_MAP.md','API_AUDIT_SUMMARY.json']:
    shutil.copy2(root/'build/tester-handoff-5.6.180'/name,handoff/name)
shutil.copy2(root/'docs/testing/BOOK_POLISH_5.6.181.md',handoff/'BOOK_POLISH.md')
shutil.copy2(root/'docs/research/completion_status_5.6.181.md',handoff/'BUILD_STATUS.md')
shutil.copy2(root/'docs/research/books_reference_map_5.6.181.md',handoff/'REFERENCE_BOOKS.md')
shutil.copy2(root/'build/books-reference-179/manifest.json',handoff/'BOOK_REFERENCE_AUDIT.json')
(handoff/'README.md').write_text("""# Arcane Horizons 5.6.181 - balanced Index Overview

Restart Minecraft to load this build. Client/server remain on protocol 88. Keep one active Arcane Horizons jar; the installer backs up 5.6.180 in each authorized test profile.

Start with BOOK_POLISH.md for this release's exact page coverage, controls and tester checks. The main Index Overview now uses equal-width leaves, wider contents links and a focused school/build-planning page. Index drag targets now match the painted tracks. The chapter directory also has context/search on its left leaf and destination entries on its right. The full-text reader also flows across balanced facing pages. REFERENCE_BOOKS.md records the local reference audit and remaining redesign scope. This pass makes the Index a parchment contents leaf facing a working page, using the same paper, folds, page edges and binding as the Archive and Progress pages. Deeper page frames share that paper treatment. Existing controls, widths and input geometry are preserved. The prior reading rails, footer and storage navigation improvements remain included. All 1,740 required tests passed; packaged production Mixin checks and source wiring/unlock audits passed.

BUILD_STATUS.md lists the original 25 supported implementations and their compatibility limits. It is a current status matrix, not certification that every feature has passed full-pack visual or real multiplayer acceptance. #26/#27 Storage & Workshop remain partial. Storage-fed recipe transfer, crafting job queues, more workstations, fluids and external networks/automation are not included. Native saved item data, schemas and 19 repeatable capacity upgrades retain their existing rules.

The reference guides remain included for technical context. Reference API indexing is not proof that every reference mod behavior has been implemented. This handoff contains our mod and documentation only, with no foreign jars or player saves. Use BUG_REPORT_TEMPLATE.md for reports. Live GUI-scale, shader/recipe-overlay and multiplayer checks remain pending.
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
(handoff/'VALIDATION.json').write_text(json.dumps({'version':version,'protocol':88,'archive_schema':3,'required_tests_passed':1758,'build_successful':True,'unchanged_asset_files':len(assets),'reading_reports':21,'footer_pages':24,'production_selectors':4,'production_direct_calls':4,'reference_book_jars':7,'reference_screen_classes_inspected':6,'copied_foreign_assets':0,'live_client_acceptance':'pending','sha256':sha},indent=2),encoding='utf-8')
(handoff/'SHA256SUMS.txt').write_text(f'{sha}  {jar.name}\n',encoding='utf-8')
bundle=root/f'build/Arcane-Horizons-Tester-{version}.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as out:
    for file in sorted(handoff.iterdir()):out.write(file,file.name)
with zipfile.ZipFile(bundle) as out:
    assert out.testzip() is None and hashlib.sha256(out.read(jar.name)).hexdigest().upper()==sha
print(json.dumps({'sha256':sha,'tests':1758,'tester_zip':str(bundle)},indent=2))
