from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile
root=Path(__file__).resolve().parents[1]
version='5.6.187';oldversion='5.6.186'
jar=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{version}.jar';old=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{oldversion}.jar'
oldsha='4165C93D7B7D4DEE8D1F8B7D11E3240F4EF30716775A3BDA7C305FE24563BF9B'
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
for src,dest in [('docs/testing/BOOK_POLISH_5.6.187.md','BOOK_POLISH.md'),('docs/research/completion_status_5.6.187.md','BUILD_STATUS.md'),('docs/research/BOOK_VISUAL_STANDARD.md','BOOK_VISUAL_STANDARD.md'),('docs/research/book_visual_migration.json','BOOK_VISUAL_MIGRATION.json')]:shutil.copy2(root/src,handoff/dest)
for script,name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt'),('check_book_visual_contract.py','BOOK_VISUAL_AUDIT.json')]:
    result=subprocess.run(['python',str(root/'tools'/script)],cwd=root,capture_output=True,text=True,check=True)
    (handoff/name).write_text(result.stdout,encoding='utf-8')
visual=json.loads((root/'build/book-visual-contract.json').read_text())
validation={'version':version,'protocol':88,'storage_schema':3,'required_tests_passed':1777,'build_successful':True,'compact_screens':len(visual['compact_book_screens']),'pending_wide_screens':len(visual['remaining_wide_book_screens']),'pending_original_sections':visual['master_legacy_index_sections_pending'],'literal_controls_checked':visual['literal_controls_checked'],'assets_unchanged':len(assets),'storage_classes_unchanged':len(storage),'entire_book_converted':False,'live_client_acceptance':'pending','sha256':sha}
assert validation['compact_screens']==47 and validation['pending_wide_screens']==0 and validation['pending_original_sections']==[4]
(handoff/'VALIDATION.json').write_text(json.dumps(validation,indent=2)+'\n',encoding='utf-8')
(handoff/'PRODUCTION_AUDIT.txt').write_text(production.stdout,encoding='utf-8');(handoff/'SHA256SUMS.txt').write_text(f'{sha}  {jar.name}\n',encoding='utf-8')
(handoff/'README.md').write_text("""# Arcane Horizons 5.6.187

Restart Minecraft to load this build. Fourteen more book screens/sections now use Archive-sized facing leaves and numbered report pages. This includes the remaining eleven standalone wide editors plus Spell Archive, Field Notes and Relic Ledger. Full rules, evidence and actions remain available.

The structural audit inventories 47 compact screens and one remaining wide legacy section: the main Insight Shop, including catalog, commissions, reclaim and villager market. Whole-book conversion is not yet complete. Storage is the only intentional layout exception. BOOK_POLISH.md lists live checks for this batch; BUILD_STATUS.md retains the numbered 1-25 feature status.

All 1,777 required server regressions passed. Original assets and storage layout classes are unchanged. Protocol 88 and storage schema 3 are unchanged. Live visual/input, full-pack gameplay and two-player acceptance remain pending. No saves or external jars are included.
""",encoding='utf-8')
notes="""## 5.6.187

- Converted all eleven remaining standalone wide editors into Archive-sized facing pages: cases, bestiary, cartography, discovery library, cooperative contracts, mentorship, expedition journey, practical trials, support lessons, training chamber and research contracts.
- Added compact Field Notes, Relic Ledger and Index Spell Archive. Full records use numbered readers. Source provenance opens a school that actually recorded it. Concealed archive identities remain hidden; existing Archive handles casting, upgrades and refunds.
- Preserved original server requests, snapshot correlation, revisions, selection validation, consent, claim confirmation and payments. Repaired the Training Chamber reply receiver during conversion.
- The structural audit inventories 47 compact screens and 319 literal controls. Main Insight Shop is the final pending wide legacy section; storage alone is exempt. Whole-book/live visual completion is not claimed.
- All 1,777 required server regressions passed. Original assets and storage layout classes compare unchanged; protocol 88 and storage schema 3 are unchanged.

"""
p=root/'CHANGELOG.md'
if not p.read_text(encoding='utf-8').startswith('## '+version):p.write_text(notes+p.read_text(encoding='utf-8'),encoding='utf-8')
(handoff/'RELEASE_NOTES.md').write_text(notes,encoding='utf-8')
installer=(root/'tools/install_5_6_186.ps1').read_text()
installer=installer.replace('5.6.186','NEW_VERSION').replace('5.6.185','5.6.186').replace('NEW_VERSION',version)
installer=installer.replace('4165C93D7B7D4DEE8D1F8B7D11E3240F4EF30716775A3BDA7C305FE24563BF9B','NEW_HASH').replace('B614635BABDD45CCC5902DB6D78F03BA534E6BDA23404D5CCD61C61C5428A736',oldsha).replace('NEW_HASH',sha)
installer=installer[installer.index('$ErrorActionPreference'):]
(root/'tools/install_5_6_187.ps1').write_text(installer,encoding='utf-8')
bundle=root/f'build/Arcane-Horizons-Tester-{version}.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as out:
    for file in sorted(handoff.iterdir()):out.write(file,file.name)
with zipfile.ZipFile(bundle) as out:assert out.testzip() is None and hashlib.sha256(out.read(jar.name)).hexdigest().upper()==sha
print(json.dumps(validation,indent=2))
