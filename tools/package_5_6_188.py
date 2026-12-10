from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile
root=Path(__file__).resolve().parents[1]
version='5.6.188';oldversion='5.6.187'
jar=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{version}.jar';old=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{oldversion}.jar'
oldsha='384A6BB2527574A6F5A4292F0028E564B0D94A80EF3C66F01317A1EAC9034143'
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
for src,dest in [('docs/testing/BOOK_POLISH_5.6.188.md','BOOK_POLISH.md'),('docs/research/completion_status_5.6.188.md','BUILD_STATUS.md'),('docs/research/BOOK_VISUAL_STANDARD.md','BOOK_VISUAL_STANDARD.md'),('docs/research/book_visual_migration.json','BOOK_VISUAL_MIGRATION.json')]:shutil.copy2(root/src,handoff/dest)
for script,name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt'),('check_book_visual_contract.py','BOOK_VISUAL_AUDIT.json')]:
    result=subprocess.run(['python',str(root/'tools'/script)],cwd=root,capture_output=True,text=True,check=True)
    (handoff/name).write_text(result.stdout,encoding='utf-8')
visual=json.loads((root/'build/book-visual-contract.json').read_text())
validation={'version':version,'protocol':88,'storage_schema':3,'required_tests_passed':1777,'build_successful':True,'compact_screens':len(visual['compact_book_screens']),'pending_wide_screens':len(visual['remaining_wide_book_screens']),'pending_original_sections':visual['master_legacy_index_sections_pending'],'literal_controls_checked':visual['literal_controls_checked'],'assets_unchanged':len(assets),'storage_classes_unchanged':len(storage),'entire_book_converted':visual['entire_book_converted'],'live_client_acceptance':'pending','sha256':sha}
assert validation['compact_screens']==48 and validation['pending_wide_screens']==0 and validation['pending_original_sections']==[] and validation['entire_book_converted']
(handoff/'VALIDATION.json').write_text(json.dumps(validation,indent=2)+'\n',encoding='utf-8')
(handoff/'PRODUCTION_AUDIT.txt').write_text(production.stdout,encoding='utf-8');(handoff/'SHA256SUMS.txt').write_text(f'{sha}  {jar.name}\n',encoding='utf-8')
(handoff/'README.md').write_text("""# Arcane Horizons 5.6.188

Restart Minecraft to load this build. Main Insight Shop is now a compact facing-page book: four offers per right page, explicit selected-offer payments left. All six modes, filters, journal, wishlist, reputation, special orders, barter, currency and storage upgrades remain accessible.

The structural conversion is complete: 48 compact screens, no pending wide Index sections. Final live typography, input, recipe-overlay and multiplayer acceptance remain pending. Storage remains the sole layout exception. BOOK_POLISH.md lists exact shop checks; BUILD_STATUS.md contains the numbered 1-25 supported-core status and storage limitations.

All 1,777 required server regressions passed. Original assets and storage layout classes remain unchanged. Protocol 88 and storage schema 3 are unchanged. No saves or foreign jars are included.
""",encoding='utf-8')
notes="""## 5.6.188

- Converted the final wide Index section: Insight Shop now uses Archive-sized facing pages, four offers per catalogue page, explicit selected-offer checkout and a separate options/services spread.
- Retained inscriptions, relics, commissions, buyback, slot undo, native villager inputs and the Insight alternative, with original server validation and quote identities. Added generation/revision/painted-row guards in the compact client.
- Routed catalog, market, slot, wishlist and book replies to the compact shop; child services return to their original shop. Returning refreshes quotes, selected offers pause automatic refresh, and book replies preserve the browsed school.
- Native item tooltips, stack counts, filters, denominations, journal, wishlist, reputation, special orders, barter and storage-upgrade access remain available. Direct planned-item and Archive checkout links open the compact shop.
- Structural book conversion is complete: 48 compact screens with no pending wide book routes. Final rendered polish/input/multiplayer acceptance remains pending; storage alone is exempt.
- All 1,777 required server regressions passed. Original artwork and storage layout classes compare unchanged. Protocol 88 and storage schema 3 are unchanged.

"""
p=root/'CHANGELOG.md'
if not p.read_text(encoding='utf-8').startswith('## '+version):p.write_text(notes+p.read_text(encoding='utf-8'),encoding='utf-8')
(handoff/'RELEASE_NOTES.md').write_text(notes,encoding='utf-8')
installer=(root/'tools/install_5_6_187.ps1').read_text()
installer=installer.replace('5.6.187','NEW_VERSION').replace('5.6.186','5.6.187').replace('NEW_VERSION',version)
installer=installer.replace('384A6BB2527574A6F5A4292F0028E564B0D94A80EF3C66F01317A1EAC9034143','NEW_HASH').replace('4165C93D7B7D4DEE8D1F8B7D11E3240F4EF30716775A3BDA7C305FE24563BF9B',oldsha).replace('NEW_HASH',sha)
installer=installer[installer.index('$ErrorActionPreference'):]
(root/'tools/install_5_6_188.ps1').write_text(installer,encoding='utf-8')
bundle=root/f'build/Arcane-Horizons-Tester-{version}.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as out:
    for file in sorted(handoff.iterdir()):out.write(file,file.name)
with zipfile.ZipFile(bundle) as out:assert out.testzip() is None and hashlib.sha256(out.read(jar.name)).hexdigest().upper()==sha
print(json.dumps(validation,indent=2))
