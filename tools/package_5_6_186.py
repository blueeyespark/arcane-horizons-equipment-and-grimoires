from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile
root=Path(__file__).resolve().parents[1]
version='5.6.186';oldversion='5.6.185'
jar=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{version}.jar';old=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{oldversion}.jar'
oldsha='B614635BABDD45CCC5902DB6D78F03BA534E6BDA23404D5CCD61C61C5428A736'
raw=(root/f'build/verification-{version}-release.log').read_bytes();log=raw.decode('utf-16' if raw.startswith(b"\xff\xfe") else 'utf-8')
assert 'All 1777 required tests passed' in log and 'BUILD SUCCESSFUL' in log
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
for src,dest in [('docs/testing/BOOK_POLISH_5.6.186.md','BOOK_POLISH.md'),('docs/research/completion_status_5.6.186.md','BUILD_STATUS.md'),('docs/research/BOOK_VISUAL_STANDARD.md','BOOK_VISUAL_STANDARD.md'),('docs/research/book_visual_migration.json','BOOK_VISUAL_MIGRATION.json')]:shutil.copy2(root/src,handoff/dest)
for script,name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt'),('check_book_visual_contract.py','BOOK_VISUAL_AUDIT.json')]:
    result=subprocess.run(['python',str(root/'tools'/script)],cwd=root,capture_output=True,text=True,check=True)
    (handoff/name).write_text(result.stdout,encoding='utf-8')
visual=json.loads((root/'build/book-visual-contract.json').read_text())
validation={'version':version,'protocol':88,'storage_schema':3,'required_tests_passed':1777,'build_successful':True,'compact_screens':len(visual['compact_book_screens']),'pending_wide_screens':len(visual['remaining_wide_book_screens']),'pending_original_sections':visual['master_legacy_index_sections_pending'],'literal_controls_checked':visual['literal_controls_checked'],'assets_unchanged':len(assets),'storage_classes_unchanged':len(storage),'entire_book_converted':False,'live_client_acceptance':'pending','sha256':sha}
assert validation['compact_screens']==33 and validation['pending_wide_screens']==11 and validation['pending_original_sections']==[4,5,7,8]
(handoff/'VALIDATION.json').write_text(json.dumps(validation,indent=2)+'\n',encoding='utf-8')
(handoff/'PRODUCTION_AUDIT.txt').write_text(production.stdout,encoding='utf-8');(handoff/'SHA256SUMS.txt').write_text(f'{sha}  {jar.name}\n',encoding='utf-8')
(handoff/'README.md').write_text("""# Arcane Horizons 5.6.186

Restart Minecraft to load this build. This continues the required compact two-page book conversion; whole-book visual completion is still pending. Storage is the sole layout exception.

Casting Loadout, Equipment Planning, Saved Plan Gear, Research Trophies, Showcase, Research Leads and Personal Places now use the compact book. Overview shortcuts return to the compact schools page. Casting profiles have explicit selection, apply and confirmed deletion with every saved profile reachable through page turns. BOOK_POLISH.md contains specific live checks.

All 1,777 required regressions passed. The structural audit checks 201 literal controls and inventories 33 compact screens, 11 deeper wide screens and four legacy Index sections still needing conversion. Original artwork and storage layout classes are unchanged; protocol 88 and storage schema 3 are unchanged.

Live typography, input, shader/resource-pack and recipe-overlay behaviour, full-pack gameplay and two-player acceptance remain pending. This archive includes no user saves or foreign jars. BUILD_STATUS.md distinguishes supported feature cores from remaining integrations and visual work.
""",encoding='utf-8')
notes="""## 5.6.186

- Rebuilt Casting Loadout with compact profile/available/equipped views, all 12 saved profiles, explicit apply and confirmed deletion, server snapshot refresh and original packet/revision validation.
- Converted Equipment Planning, Saved Plan Gear, Research Trophies, Showcase, Research Leads and Personal Places into bounded facing pages. Personal Places keeps a separate map view; Lead and report text uses full page turns.
- Overview shortcuts now use the compact schools page. Research Leads resolves its owning book through compact parents for Build Planning links.
- Strengthened route/snapshot wiring audits. Structural coverage is 33 compact screens; 11 deeper screens and four legacy Index sections remain required work. Storage alone is exempt. Live rendered acceptance remains pending.
- All 1,777 required tests passed. Protocol 88, storage schema 3, original assets and storage layout classes remain unchanged.

"""
p=root/'CHANGELOG.md'
if not p.read_text(encoding='utf-8').startswith('## '+version):p.write_text(notes+p.read_text(encoding='utf-8'),encoding='utf-8')
(handoff/'RELEASE_NOTES.md').write_text(notes,encoding='utf-8')
installer=(root/'tools/install_5_6_185.ps1').read_text().replace('5.6.185','5.6.186').replace('5.6.184','5.6.185').replace(oldsha,sha).replace('48807F86C224DF5D1767802F7BFE9D50E5CAC2745D5A37C85A41A5D64D9BF4B3',oldsha)
installer=installer[installer.index('$ErrorActionPreference'):]
(root/'tools/install_5_6_186.ps1').write_text(installer,encoding='utf-8')
bundle=root/f'build/Arcane-Horizons-Tester-{version}.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as out:
    for file in sorted(handoff.iterdir()):out.write(file,file.name)
with zipfile.ZipFile(bundle) as out:assert out.testzip() is None and hashlib.sha256(out.read(jar.name)).hexdigest().upper()==sha
print(json.dumps(validation,indent=2))
