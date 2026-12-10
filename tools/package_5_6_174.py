from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile

root=Path(__file__).resolve().parents[1]
jar=root/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.174.jar'
digest=hashlib.sha256(jar.read_bytes()).hexdigest().upper()
raw=(root/'build/verification-5.6.174-final.log').read_bytes()
log=raw.decode('utf-16' if raw.startswith(b'\xff\xfe') else 'utf-8')
assert 'All 1716 required tests passed' in log and 'BUILD SUCCESSFUL' in log and 'if 0 EQU 0' in log
mc=r'C:\Users\YOUR_USERNAME\curseforge\minecraft\Install\libraries\net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar'
production=subprocess.run(['python',str(root/'tools/verify_production_mixins.py'),str(jar),mc],cwd=root,capture_output=True,text=True,check=True)
with zipfile.ZipFile(jar) as new,zipfile.ZipFile(root/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.173.jar') as old:
    assets=[name for name in old.namelist() if name.startswith('assets/') and not name.endswith('/')]
    assert all(new.read(name)==old.read(name) for name in assets)

notes='''## 5.6.174

- Rebuilt the storage expansion popup as a book-styled catalog showing all 19 repeatable sizes, selected-size highlighting and a separate server-quoted purchase preview.
- Clear current/after capacity, per-purchase price and available Insight; focused limits help and compact small-screen text keep details readable without obscuring the preview.
- Restyled terminal border, paper/slot surfaces, alternating rows, hover, scrollbar and inventory. Separate item/variant meters and result-range tooltips explain storage limits.
- Workspace card buttons now use shared Grimoire controls, centered labels, hover and gold drag handles. Click regions match painted controls and respect pending/disabled states.
- Nine disk/drive classes from installed RS, AE2, AE2 Things and ExtraDisks were inspected as design references. No foreign code/assets or runtime dependency was added.
- Existing additive pricing, saved capacity, item custody, protocol 87 and Archive schema 3 remain unchanged. All 1,716 required tests passed; live client visual/input and multiplayer acceptance remain pending.

'''
changelog=root/'CHANGELOG.md'
if not changelog.read_text(encoding='utf-8').startswith('## 5.6.174'):
    changelog.write_text(notes+changelog.read_text(encoding='utf-8'),encoding='utf-8')
guide='''# Storage catalog and visual acceptance - 5.6.174

Restart Minecraft. Client and server use protocol 87. Prices, repeatable additive capacity, Archive schema 3 and the separate native Vault are unchanged from 5.6.173.

## New catalog

Open Storage Tools > UPGRADE STORAGE or the Insight Shop storage shortcut. All 19 additions appear in one grid. Click a size, or scroll over the size catalog, then inspect current capacity, capacity after the addition, price per purchase and available Insight. Hold Shift and buy once. The selected size stays available for another purchase.

Hover `?` for exact item/variant counts, metadata budget and repeat-purchase details. Status text has its own strip; hover it for the complete notice. Pending requests disable purchase. Missing Shop access offers its existing unlock flow; the server still checks Index, Storage, Shop and the addressed payment book. Hovering the purchase preview itself does not cover it with a tooltip.

## Terminal and mini cards

The central terminal uses the Grimoire's framed paper, purple/gold header, softer alternating item rows and slot hover. Inventory inputs keep their native positions and custody. The scrollbar has a clear thumb when scrolling is possible; hover shows the visible match range. Bottom meters separate quantity from exact item variety; hover for exact counts and the metadata budget.

Workspace mini cards share bordered book buttons, centered labels and hover states. Gold grips have visible handles. Drag the gold edge of a collapsed tab, or an open card's header; X/Escape closes cards. Tools buttons now only activate in their painted area and respect pending requests. Native Crafting remains live in its card; Anvil/Smithing still open separate native menus. The native 54-slot Vault remains separate storage.

## Tester checklist

1. Check the terminal and catalog at multiple GUI scales/window sizes. All 19 sizes, the preview, status and confirmation should remain reachable without overlap.
2. Select small and large sizes, buy the same size twice, then buy a smaller one. Verify one fixed charge/addition per fresh confirmation. Inspect the readout after closing the catalog, then after save/reload.
3. Try insufficient funds, missing Shop/Index access, a stale quote and lectern-only payment. Confirm readable feedback and no rejected-request debit.
4. Move/reset/expand mini cards; test button edges, hover states, gold grips, search and scrollbar at both ends. Hover quantity/type meters to inspect the separate limits.
5. Keep ingredients or an item on the cursor while opening/closing the catalog. Verify normal crafting and ingredient recovery, with no accidental drops or duplicated output. Repeat with recipe overlays and shaders.

All 1,716 required GameTests passed in the final isolated fixture. Two new layout tests cover selector reachability, control separation and unique click targets. Production audit passed four selectors/four direct calls. These checks do not replace live rendered client/input and multiplayer acceptance.

See STORAGE_CAPACITY.md for unchanged per-size prices and migration behavior; its older arrow/shortcut description is superseded by the full catalog above. Enchanting, furnace workspaces, automatic storage ingredients, fluids and automation remain unfinished.
'''
(root/'docs/testing/STORAGE_POLISH_5.6.174.md').write_text(guide,encoding='utf-8')
status=(root/'docs/research/completion_status_5.6.173.md').read_text(encoding='utf-8').replace('build 5.6.173','build 5.6.174')
status+='\n\n## Storage catalog and presentation pass\n\n'+notes+f'\nSHA-256: `{digest}`. #26/#27 remain partial. Live rendered acceptance is not certified by geometry tests.\n'
(root/'docs/research/completion_status_5.6.174.md').write_text(status,encoding='utf-8')
with (root/'docs/research/storage_service_progress_26_27.md').open('a',encoding='utf-8') as out:out.write('\n\n'+notes+'The remaining storage/workstation implementation scope is unchanged.\n')

installer=(root/'tools/install_5_6_173.ps1').read_text(encoding='utf-8').replace('5.6.173','5.6.174').replace('5.6.172','5.6.173')
installer=installer.replace('60DBAA0C2A34901C4CA71BB4B3D50FF9087BD13F180D29711BC8A91B262A0ECF',digest).replace('368E875AEEAFFA38F4CD8232A9E33CACCF25721B25B8F639DF6361A9DE69400B','60DBAA0C2A34901C4CA71BB4B3D50FF9087BD13F180D29711BC8A91B262A0ECF')
(root/'tools/install_5_6_174.ps1').write_text(installer,encoding='utf-8')
handoff=root/'build/tester-handoff-5.6.174';handoff.mkdir(exist_ok=True)
shutil.copy2(jar,handoff/jar.name)
for name in ['STORAGE_CAPACITY.md','STORAGE_CRAFTING.md','TESTER_GUIDE.md','BUG_REPORT_TEMPLATE.md','UNLOCK_SYSTEM.md','INDEX_UNLOCK_COVERAGE.md']:
    shutil.copy2(root/'build/tester-handoff-5.6.173'/name,handoff/name)
for source,dest in [('docs/testing/STORAGE_POLISH_5.6.174.md','STORAGE_POLISH.md'),('docs/research/storage_disks_and_drives_5.6.174.md','DISK_DRIVE_RESEARCH.md'),('docs/research/completion_status_5.6.174.md','BUILD_STATUS.md')]:shutil.copy2(root/source,handoff/dest)
(handoff/'README.md').write_text('''# Arcane Horizons 5.6.174 - storage catalog and visual polish

Restart Minecraft; client/server require matching protocol 87 builds with one active Arcane Horizons jar. Previous installed builds are backed up. This ZIP contains our mod and documentation only.

Start with STORAGE_POLISH.md. The storage upgrade popup now shows every repeatable size in a book-styled grid, beside a server-quoted purchase preview. The terminal, scrollbar, paper/slot surfaces, quantity/type meters and mini-card buttons have also been restyled to match the Grimoire.

Repeatable purchases, fixed prices, 1T item limit, independent 2,048-variant/2 MiB bounds and schema-3 persistence are unchanged. The new catalog supersedes earlier arrow/shortcut instructions. See STORAGE_CAPACITY.md for prices and migration, and DISK_DRIVE_RESEARCH.md for the targeted local reference scan. Reference jars/code/assets are not included.

All 1,716 required tests passed and the production audit passed four selectors/four direct calls. Geometry checks do not replace actual client acceptance: test GUI scales, cursor/crafting recovery, moved cards, shaders, recipe overlays and multiplayer. Enchanting, furnaces, automatic ingredient sourcing, fluids and automation remain unfinished. Use BUG_REPORT_TEMPLATE.md for reports.
''',encoding='utf-8')
(handoff/'RELEASE_NOTES.md').write_text(notes,encoding='utf-8')
(handoff/'PRODUCTION_AUDIT.txt').write_text(production.stdout,encoding='utf-8')
for script,name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt')]:
    run=subprocess.run(['python',str(root/'tools'/script)],cwd=root,capture_output=True,text=True,check=True)
    (handoff/name).write_text(run.stdout,encoding='utf-8')
(handoff/'VALIDATION.json').write_text(json.dumps({'version':'5.6.174','protocol':87,'archive_schema':3,'required_tests_passed':1716,'build_successful':True,'gradle_exit_zero_log_confirmed':True,'unchanged_asset_files':len(assets),'disk_drive_classes_inspected':9,'production_selectors':4,'production_direct_calls':4,'live_client_acceptance':'pending','sha256':digest},indent=2),encoding='utf-8')
(handoff/'SHA256SUMS.txt').write_text(f'{digest}  {jar.name}\n',encoding='utf-8')
bundle=root/'build/Arcane-Horizons-Tester-5.6.174.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as output:
    for file in sorted(handoff.iterdir()):output.write(file,file.name)
with zipfile.ZipFile(bundle) as output:
    assert output.testzip() is None
    assert hashlib.sha256(output.read(jar.name)).hexdigest().upper()==digest
print(json.dumps({'sha256':digest,'unchanged_assets':len(assets),'tests':1716,'tester_zip':str(bundle)},indent=2))
