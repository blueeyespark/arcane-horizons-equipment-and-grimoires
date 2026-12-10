from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile

root=Path(__file__).resolve().parents[1]
jar=root/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.175.jar'
digest=hashlib.sha256(jar.read_bytes()).hexdigest().upper()
raw=(root/'build/verification-5.6.175-release.log').read_bytes()
log=raw.decode('utf-16' if raw.startswith(b'\xff\xfe') else 'utf-8')
assert 'All 1724 required tests passed' in log and 'BUILD SUCCESSFUL' in log and 'if 0 EQU 0' in log
mc=r'C:\Users\YOUR_USERNAME\curseforge\minecraft\Install\libraries\net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar'
production=subprocess.run(['python',str(root/'tools/verify_production_mixins.py'),str(jar),mc],cwd=root,capture_output=True,text=True,check=True)
with zipfile.ZipFile(jar) as new,zipfile.ZipFile(root/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.174.jar') as old:
    assets=[name for name in old.namelist() if name.startswith('assets/') and not name.endswith('/')]
    assert all(new.read(name)==old.read(name) for name in assets)
manifest=json.loads((root/'build/storage-deep-reference-175/manifest.json').read_text())
assert len(manifest['jars'])==26 and sum(len(row['selected']) for row in manifest['jars'])==51
assert not manifest['missing_candidates'] and all(c['exit']==0 for row in manifest['jars'] for c in row['selected'])

notes='''## 5.6.175

- Expanded the read-only storage reference scan to all 26 jars/2,071 recipes and 51 selected storage, crafting, security, terminal and addon classes.
- Fixed Shift-withdraw to move the exact amount that fits native inventory, retaining remaining quantity and metadata in the archive.
- Added shared deposit acceptance planning and a trusted no-change simulation API. Deposit feedback distinguishes quantity, exact variety, metadata, unsupported data, stale revision and read-only storage.
- Added exact extraction commit for preplanned inventory delivery; short/oversized extraction cannot debit stock as a successful full plan.
- Partial deposits keep remaining cursor/inventory items. Empty quick-move slots do not trigger a misleading rejection.
- All 1,724 required GameTests passed. Existing visual catalog, repeatable upgrade prices, protocol 87 and Archive schema 3 remain unchanged. Live client/input and multiplayer acceptance remain pending.

'''
changelog=root/'CHANGELOG.md'
if not changelog.read_text(encoding='utf-8').startswith('## 5.6.175'):
    changelog.write_text(notes+changelog.read_text(encoding='utf-8'),encoding='utf-8')
guide='''# Storage transfer acceptance - 5.6.175

Restart Minecraft with one active Arcane Horizons jar. Clients/server use protocol 87; Archive schema 3, prices, upgrade sizes and visual layout are unchanged.

## What changed

Shift-clicking a storage entry now moves what fits, rather than requiring room for the entire requested stack. Example: 32 diamonds in storage and an inventory stack of 60 diamonds with everything else full will move four diamonds; 28 remain in storage. A full inventory moves nothing. Exact item metadata and native stack limits remain enforced; different names/provider data do not merge.

Partial deposits leave the remaining items in their original inventory slot or on the cursor. Rejected deposits now identify item-capacity, exact-variant, metadata-budget, unsupported-data, stale or read-only conditions. Hover the terminal header to read the server notice. Increasing item capacity does not remove independent metadata/variant limits.

A server-side deposit simulation now shares the same acceptance planning as actual deposits. It makes no reservation and changes no archive counts/revisions/source items. Preplanned inventory withdrawal uses an exact commit: if the required amount cannot be legally extracted, stock is not debited. These are internal storage primitives, not completed recipe transfer, automated crafting or external inventory links.

## Tester checklist

1. Fill inventory except for a partially filled stack matching an archive entry. Shift-withdraw and verify only the available room is filled. Repeat with native-16 items such as snowballs.
2. Place similarly named or differently tagged copies in inventory; only exact matching variants may merge. Empty slots may receive separate variants normally.
3. Try a completely full inventory, repeat/stale requests and loss of book access. Rejected transfers must preserve archive quantities and cursor contents.
4. Deposit when only a few item spaces remain, then verify the exact remainder stayed in inventory/on the cursor. Try full variant/metadata conditions and inspect the header notice.
5. Check the existing live crafting card and upgrade catalog. All 19 additions remain repeatable and existing stored quantities/metadata must survive save/reload.

All 1,724 required tests passed in the isolated release fixture, including eight new simulation/partial-transfer regressions. Packaged production checks passed four selectors/four direct calls. Live shader/recipe-overlay, GUI/input and multiplayer acceptance are still pending.

DEEP_STORAGE_COMPARISON.md documents the reference scan and gaps. Recipe transfer, storage-fed crafting, recipe-choice integration, job queues, external inventories, shared storage permissions, fluids and automation remain unfinished. The native 54-slot Vault remains separate.
'''
(root/'docs/testing/STORAGE_TRANSFERS_5.6.175.md').write_text(guide,encoding='utf-8')
status=(root/'docs/research/completion_status_5.6.174.md').read_text(encoding='utf-8').replace('build 5.6.174','build 5.6.175')
status+='\n\n## Deep storage comparison and transfer repair\n\n'+notes+f'\nSHA-256: `{digest}`. See storage_deep_comparison_5.6.175.md for current supported scope and missing systems. #26/#27 remain partial.\n'
(root/'docs/research/completion_status_5.6.175.md').write_text(status,encoding='utf-8')
with (root/'docs/research/storage_service_progress_26_27.md').open('a',encoding='utf-8') as out:out.write('\n\n'+notes+'Recipe transfer/selection and storage-fed crafting are the next implementation priorities, not completed by this release.\n')
installer=(root/'tools/install_5_6_174.ps1').read_text(encoding='utf-8').replace('5.6.174','5.6.175').replace('5.6.173','5.6.174')
installer=installer.replace('F426F53454CA5C61EF5B4ED766DDA0EB29AACFABAC1FAC0992B8D7DB0FD2166E',digest).replace('60DBAA0C2A34901C4CA71BB4B3D50FF9087BD13F180D29711BC8A91B262A0ECF','F426F53454CA5C61EF5B4ED766DDA0EB29AACFABAC1FAC0992B8D7DB0FD2166E')
(root/'tools/install_5_6_175.ps1').write_text(installer,encoding='utf-8')
handoff=root/'build/tester-handoff-5.6.175';handoff.mkdir(exist_ok=True)
shutil.copy2(jar,handoff/jar.name)
for name in ['STORAGE_CAPACITY.md','STORAGE_CRAFTING.md','STORAGE_POLISH.md','TESTER_GUIDE.md','BUG_REPORT_TEMPLATE.md','UNLOCK_SYSTEM.md','INDEX_UNLOCK_COVERAGE.md']:
    shutil.copy2(root/'build/tester-handoff-5.6.174'/name,handoff/name)
for source,dest in [('docs/testing/STORAGE_TRANSFERS_5.6.175.md','STORAGE_TRANSFERS.md'),('docs/research/storage_deep_comparison_5.6.175.md','DEEP_STORAGE_COMPARISON.md'),('docs/research/completion_status_5.6.175.md','BUILD_STATUS.md')]:shutil.copy2(root/source,handoff/dest)
shutil.copy2(root/'build/storage-deep-reference-175/manifest.json',handoff/'REFERENCE_AUDIT.json')
(handoff/'README.md').write_text('''# Arcane Horizons 5.6.175 - storage transfer accuracy

Restart Minecraft; client/server use protocol 87 with one active Arcane Horizons jar. Previous installed builds are backed up. This package contains our mod and documentation only; no reference jars, foreign code or worlds are included.

Start with STORAGE_TRANSFERS.md. Shift-withdraw now moves the amount that fits and leaves the remainder in storage. Deposit feedback distinguishes the actual limit or unsupported-data condition; hover the terminal header to read the notice. Exact metadata and native stack sizes are preserved. A shared no-change insertion simulation and exact extraction commit provide a safer foundation for later recipe transfer.

The full 19-size repeatable upgrade catalog and storage styling remain unchanged. Protocol 87, schema 3, existing paid capacity, fixed prices, 1T item capacity and independent variant/metadata limits are unchanged. Older arrow/shortcut instructions are superseded by the catalog in STORAGE_POLISH.md.

DEEP_STORAGE_COMPARISON.md and REFERENCE_AUDIT.json describe all 26 inventoried jars, 2,071 recipes and 51 successful selected class inspections. This is not a claim that every addon method or live gameplay path was tested. Recipe transfer, storage-fed crafting, recipe alternatives, job queues, external links, shared storage permissions, fluids and automation remain unfinished.

All 1,724 required isolated GameTests passed; production checks passed four selectors/four direct calls. Live full-pack GUI/input, shaders, recipe overlays and multiplayer acceptance remain pending. Use BUG_REPORT_TEMPLATE.md for reports.
''',encoding='utf-8')
(handoff/'RELEASE_NOTES.md').write_text(notes,encoding='utf-8')
(handoff/'PRODUCTION_AUDIT.txt').write_text(production.stdout,encoding='utf-8')
for script,name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt')]:
    output=subprocess.run(['python',str(root/'tools'/script)],cwd=root,capture_output=True,text=True,check=True)
    (handoff/name).write_text(output.stdout,encoding='utf-8')
(handoff/'VALIDATION.json').write_text(json.dumps({'version':'5.6.175','protocol':87,'archive_schema':3,'required_tests_passed':1724,'build_successful':True,'gradle_exit_zero_log_confirmed':True,'unchanged_asset_files':len(assets),'reference_jars_inventoried':26,'reference_classes_inspected':51,'production_selectors':4,'production_direct_calls':4,'live_client_acceptance':'pending','sha256':digest},indent=2),encoding='utf-8')
(handoff/'SHA256SUMS.txt').write_text(f'{digest}  {jar.name}\n',encoding='utf-8')
bundle=root/'build/Arcane-Horizons-Tester-5.6.175.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as output:
    for file in sorted(handoff.iterdir()):output.write(file,file.name)
with zipfile.ZipFile(bundle) as output:
    assert output.testzip() is None
    assert hashlib.sha256(output.read(jar.name)).hexdigest().upper()==digest
print(json.dumps({'sha256':digest,'unchanged_assets':len(assets),'tests':1724,'tester_zip':str(bundle)},indent=2))
