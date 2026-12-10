from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile
root=Path(__file__).resolve().parents[1]
version='5.6.183'
jar=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{version}.jar'
oldjar=root/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.182.jar'
oldsha='07FC654B71B02EC5C2A8A912D78F8AAB43302E900071675E16FFEF4B6D746B0F'
raw=(root/f'build/verification-{version}-release.log').read_bytes()
log=raw.decode('utf-16' if raw.startswith(b"\xff\xfe") else 'utf-8')
assert 'All 1775 required tests passed' in log and 'BUILD SUCCESSFUL' in log
assert hashlib.sha256(oldjar.read_bytes()).hexdigest().upper()==oldsha
sha=hashlib.sha256(jar.read_bytes()).hexdigest().upper()
with zipfile.ZipFile(jar) as new,zipfile.ZipFile(oldjar) as old:
    assets=[name for name in old.namelist() if name.startswith('assets/') and not name.endswith('/')]
    assert all(new.read(name)==old.read(name) for name in assets)
    assert new.testzip() is None
mc=r'C:\Users\YOUR_USERNAME\curseforge\minecraft\Install\libraries\net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar'
production=subprocess.run(['python',str(root/'tools/verify_production_mixins.py'),str(jar),mc],cwd=root,capture_output=True,text=True,check=True)
notes="""## 5.6.183

- Rebuilt Grimoire Chapters, Relic Appraisal, Artifact Restoration and the shared full-report reader inside the same compact Archive book frame and display scale.
- Chapter selection, cross-chapter search and contextual copy occupy the left leaf. Four icon links at a time occupy the right leaf, with bounded page turns and retained chapter position.
- Appraisal separates gear search/instructions from a four-item facing-page catalog. Original server row identifiers and painted catalog tokens remain required for selection; searching/turning clears stale hit areas.
- Restoration separates preparation and live payment summary from paged requirements. Original exact-item quote, expiry, balance/material and Shift-confirmation checks remain.
- Frozen full reports flow across both leaves. Whole-spread turns replace line scrolling, including a short final spread that does not repeat earlier text. All text remains reachable through arrows, keyboard and wheel.
- Eight new regressions cover report/catalog coverage, shrinking lists, leaf/control boundaries, restoration instruction reachability, scaled pointers and large pagination. Structural unlock audit now includes screens inheriting the compact base.
- Protocol 88, storage schema 3 and original assets unchanged. Other dense editors still need compact redesign. Live rendered/input and multiplayer acceptance remain pending.

"""
changelog=root/'CHANGELOG.md'
if not changelog.read_text(encoding='utf-8').startswith('## '+version):changelog.write_text(notes+changelog.read_text(encoding='utf-8'),encoding='utf-8')
installer=(root/'tools/install_5_6_182.ps1').read_text(encoding='utf-8').replace('5.6.182','5.6.183').replace('5.6.181','5.6.182')
installer=installer.replace(oldsha,sha).replace('9B422B17C81E5850EE0288BC90B72EFB6238CCB78177F6C9FE04C4A45C35D2DD',oldsha)
(root/'tools/install_5_6_183.ps1').write_text(installer,encoding='utf-8')
handoff=root/f'build/tester-handoff-{version}';handoff.mkdir(exist_ok=True)
for source in (root/'build/tester-handoff-5.6.182').iterdir():
    if source.is_file() and source.suffix!='.jar':shutil.copy2(source,handoff/source.name)
shutil.copy2(jar,handoff/jar.name)
for source,dest in [('docs/testing/BOOK_POLISH_5.6.183.md','BOOK_POLISH.md'),('docs/research/completion_status_5.6.183.md','BUILD_STATUS.md'),('docs/research/books_reference_map_5.6.183.md','REFERENCE_BOOKS.md')]:shutil.copy2(root/source,handoff/dest)
(handoff/'README.md').write_text("""# Arcane Horizons 5.6.183 - deeper compact book polish

Restart Minecraft. One active jar per profile; the installer preserves 5.6.182 backups. Client/server remain on protocol 88 and storage schema 3.

Index retains four contents pages. This release rebuilds Chapters, Appraisal, Restoration and frozen report reading inside the Archive-sized book. Read context on the left, turn catalogs on the right, and turn full reports across facing leaves. BOOK_POLISH.md contains the specific input and gameplay checks.

All 1,775 required tests passed, plus production, wiring and unlock audits. These automated checks do not certify live rendered typography, mouse behavior, shaders, recipe overlays or multiplayer; acceptance remains pending. Build Planning, equipment comparison details, Notebook and other dense book editors still use wider layouts and need further visual work. Storage intentionally retains its inventory terminal and movable workstation tabs; its Index entry and requirements dialog follow the book navigation.

BUILD_STATUS.md records the original 25 supported cores with their limits. #26/#27 remain partial: automatic ingredient sourcing, recipe transfer, crafting queues, further workstations, fluids and external automation/networks are unfinished. Capacity upgrades and existing transaction rules are unchanged.

The local books profile supplied references for facing leaves, context, icon links and page turns. No foreign artwork, classes, dependencies or player saves are in this handoff. Use BUG_REPORT_TEMPLATE.md for reports.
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
assert len(readers)==19 and len(footers)==24
compact=['CompactGrimoireIndexScreen','ResearchToolsScreen','OwnedAppraisalScreen','ArtifactRestorationScreen','GrimoireReadingScreen']
(handoff/'POLISH_COVERAGE.json').write_text(json.dumps({'compact_pages':compact,'reading_rails':readers,'bounded_full_message_footers':footers,'rendered_client_acceptance':'pending'},indent=2),encoding='utf-8')
(handoff/'VALIDATION.json').write_text(json.dumps({'version':version,'protocol':88,'archive_schema':3,'required_tests_passed':1775,'build_successful':True,'unchanged_asset_files':len(assets),'reading_rails':19,'footer_pages':24,'compact_deeper_screens':4,'production_selectors':4,'production_direct_calls':4,'compact_index_destinations':27,'compact_contents_pages':4,'copied_foreign_assets':0,'live_client_acceptance':'pending','sha256':sha},indent=2),encoding='utf-8')
(handoff/'SHA256SUMS.txt').write_text(f'{sha}  {jar.name}\n',encoding='utf-8')
bundle=root/f'build/Arcane-Horizons-Tester-{version}.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as out:
    for file in sorted(handoff.iterdir()):out.write(file,file.name)
with zipfile.ZipFile(bundle) as out:
    assert out.testzip() is None and hashlib.sha256(out.read(jar.name)).hexdigest().upper()==sha
print(json.dumps({'sha256':sha,'tests':1775,'tester_zip':str(bundle)},indent=2))
