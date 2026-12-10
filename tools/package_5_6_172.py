from pathlib import Path
import hashlib, json, re, shutil, subprocess, zipfile

root = Path(__file__).resolve().parents[1]
jar = root / 'build/libs/arcane_horizons_equipment_and_grimoires-5.6.172.jar'
digest = hashlib.sha256(jar.read_bytes()).hexdigest().upper()
log = (root / 'build/verification-5.6.172-final.log').read_bytes()
log = log.decode('utf-16' if log.startswith(b'\xff\xfe') else 'utf-8')
assert 'All 1708 required tests passed' in log and 'BUILD SUCCESSFUL' in log and 'if 0 EQU 0' in log
with zipfile.ZipFile(jar) as current, zipfile.ZipFile(root / 'build/libs/arcane_horizons_equipment_and_grimoires-5.6.171.jar') as previous:
    assets = [name for name in previous.namelist() if name.startswith('assets/') and not name.endswith('/')]
    assert all(current.read(name) == previous.read(name) for name in assets)

guide = '''# Storage capacity upgrades - 5.6.172

Open Arcane Storage, expand Storage Tools, then choose UPGRADE STORAGE. The Insight Shop also has a STORAGE UPGRADES shortcut. The compact panel keeps the live terminal underneath it. Select NEXT STEP, +4 TIERS or MAX TIER; inspect the server quote, then hold Shift and purchase. Closing the panel returns to storage.

Upgrades belong to the player in this world. Index access, unlocked Storage and owned Insight Shop access are required. Payment uses Insight from the addressed carried/equipped Grimoire; a lectern alone does not supply payment from an unrelated book. Server checks current capacity, revision, price, balance and access. Stale, duplicate, owned-tier and downgrade purchases do not charge.

All prices below are cumulative investment from the starter. A purchase costs only the difference from the owned tier. Small steps and one large jump to the same tier cost the same total. These permanent upgrades have no resale/refund or reputation discount.

| Tier | Item capacity | Exact variants | Metadata budget | Cumulative Insight |
| --- | ---: | ---: | ---: | ---: |
'''
tiers = [('4K',0),('8K',200),('16K',450),('32K',900),('64K',1800),('128K',3000),('256K',5000),('512K',8500),('1M',14000),('2M',24000),('4M',40000),('8M',65000),('16M',100000),('32M',160000),('64M',250000),('128M',450000),('256M',800000),('512M',1400000),('1G',2400000)]
for index, (label, price) in enumerate(tiers):
    guide += f'| {label} | {4096 << index:,} | {128 << min(index,4):,} | {(512 << min(index,2)):,} KiB | {price:,} |\n'
guide += '''
K/M/G use binary units. These are item counts, not AE2 cell bytes. Variant and metadata limits remain independent; an item-capacity upgrade does not permit unlimited unique NBT. The terminal still sends bounded 54-entry pages and withdraws ordinary legal stacks.

Archive schema 1 saves migrate to schema 2 at the existing 4K starter, preserving exact item samples, entry IDs, counts and revision. Unsupported or invalid data remains preserved read-only. This does not merge the separate native 54-slot Vault. Upgrades never erase or rewrite stored item metadata. Matching client/server protocol 86 is required. Ordinary save persistence is covered; hard-kill atomicity across independent game save files is not guaranteed.

## Tester checks

1. Try a small step and a larger jump; verify charged difference, displayed capacity, persistence after reload and unchanged exact item variants.
2. Test low funds, locked Shop, a lectern without a carried payment book, rapid repeat clicks and two concurrent sessions. No rejected request should spend Insight.
3. Open/close the upgrade panel with crafting ingredients or a carried cursor stack. Return to the same live terminal and verify conservation. Check small GUI scales, recipe overlays, moved tabs and shaders.
4. Confirm old 4K data and the separate Vault remain accessible. Test search, scrolling and legal withdrawals after upgrading.

Automated verification: 1,708 required GameTests passed in the final isolated fixture; production Mixin checks passed four selectors and four direct calls. Live client visuals, input and full-pack multiplayer acceptance remain pending. Anvil/Smithing still use separate native menus. Enchanting, furnaces, automatic storage-fed crafting, fluids and automation remain unfinished.
'''
(root / 'docs/testing/STORAGE_CAPACITY_5.6.172.md').write_text(guide, encoding='utf-8')
notes = '''## 5.6.172

- Permanent player/world Archive upgrades: 19 tiers from 4K to 1G items, with bounded variant/metadata growth. Small steps and large jumps charge the same cumulative difference.
- Compact server-quoted upgrade panel available through Storage Tools and Insight Shop, with Shift confirmation, current balance and replay/stale/access checks.
- Archive schema 2 preserves legacy schema 1 contents at starter capacity; unsupported data remains preserved read-only. Protocol 86 requires matching client/server builds.
- Opening capacity or service requirement overlays now preserves the underlying live crafting menu. Capacity labels and meter use the authoritative owned tier.
- Final isolated regression: all 1,708 required tests passed. Live GUI/input and multiplayer acceptance remain pending.

'''
changelog = root / 'CHANGELOG.md'
if not changelog.read_text(encoding='utf-8').startswith('## 5.6.172'):
    changelog.write_text(notes + changelog.read_text(encoding='utf-8'), encoding='utf-8')
status = (root / 'docs/research/completion_status_5.6.171.md').read_text(encoding='utf-8').replace('build 5.6.171', 'build 5.6.172')
status += '\n\n## Storage capacity release 5.6.172\n\n' + notes + f'\nSHA-256: `{digest}`. Capacity guide: docs/testing/STORAGE_CAPACITY_5.6.172.md. Original 25 supported cores retain their previous scope; #26/#27 remain partial.\n'
(root / 'docs/research/completion_status_5.6.172.md').write_text(status, encoding='utf-8')
progress = root / 'docs/research/storage_service_progress_26_27.md'
with progress.open('a', encoding='utf-8') as stream:
    stream.write('\n\n## 5.6.172 capacity upgrades\n\n19 permanent tiers (4K through 1G) now connect Storage Tools and Insight Shop with server-quoted cumulative-difference Insight purchases. Schema 1 migrates to schema 2 without changing stored item identity. Live crafting overlays preserve their underlying menu. All 1,708 required isolated tests passed. Storage/workshops remain partial: native Anvil/Smithing are separate menus; enchanting/furnaces, automatic storage ingredients, fluids and automation are unfinished. Live visual/input acceptance remains pending.\n')

installer = (root / 'tools/install_5_6_171.ps1').read_text(encoding='utf-8').replace('5.6.171','5.6.172').replace('5.6.170','5.6.171')
installer = installer.replace('07CF556540BAB56361C9829C3960DD4885991FA65AC146430C610D1F835F0395',digest).replace('CD67B3DC182E1805881092F1709EA92A36AE8D7315072CA840221C952877E6A8','07CF556540BAB56361C9829C3960DD4885991FA65AC146430C610D1F835F0395')
(root / 'tools/install_5_6_172.ps1').write_text(installer, encoding='utf-8')
handoff = root / 'build/tester-handoff-5.6.172'
handoff.mkdir(exist_ok=True)
shutil.copy2(jar, handoff / jar.name)
for source, dest in [('docs/testing/STORAGE_CAPACITY_5.6.172.md','STORAGE_CAPACITY.md'),('docs/testing/STORAGE_CRAFTING_5.6.170.md','STORAGE_CRAFTING.md'),('docs/testing/STORAGE_POLISH_5.6.171.md','STORAGE_POLISH.md'),('docs/testing/TESTER_GUIDE_5.6.165.md','TESTER_GUIDE.md'),('docs/testing/BUG_REPORT_TEMPLATE.md','BUG_REPORT_TEMPLATE.md'),('docs/testing/UNLOCK_SYSTEM_5.6.167.md','UNLOCK_SYSTEM.md'),('docs/testing/INDEX_UNLOCK_COVERAGE_5.6.168.md','INDEX_UNLOCK_COVERAGE.md'),('docs/research/completion_status_5.6.172.md','BUILD_STATUS.md')]:
    shutil.copy2(root / source,handoff / dest)
(handoff / 'RELEASE_NOTES.md').write_text(notes, encoding='utf-8')
(handoff / 'README.md').write_text('''# Arcane Horizons 5.6.172 - storage upgrades

Restart Minecraft. Client and server require protocol 86 and exactly one active Arcane Horizons jar. Previous installed jars are backed up locally. This package contains our mod and documentation only.

Start with STORAGE_CAPACITY.md: Storage Tools > UPGRADE STORAGE, or Insight Shop > STORAGE UPGRADES. Select a tier, inspect the server-confirmed quote and Shift-click purchase. Nineteen tiers run from the existing 4K starter to 1G items; small steps and large jumps pay the same cumulative difference. Unique variants grow to 2,048; metadata stays bounded at 2 MiB. The separate native 54-slot Vault remains separate.

Legacy Archive schema 1 migrates to schema 2 while preserving existing contents at 4K. Capacity upgrades require Index/Storage/Insight Shop access and Insight in the addressed carried/equipped book. They do not grant items or bypass native mod progression.

The capacity and requirement popups preserve the live terminal/crafting menu. Read STORAGE_CRAFTING.md for the existing real 3x3 crafting flow. Anvil/Smithing still open separate native menus. Enchanting, furnaces, automatic ingredient sourcing, fluids and automation remain unfinished.

All 1,708 required GameTests passed in the final isolated fixture; the build succeeded and production checks passed four selectors/four direct calls. Existing assets are unchanged. Live GUI/input, recipe overlays, shaders and multiplayer still need testing. Older guides describe their original releases; this README and STORAGE_CAPACITY.md supersede older capacity/protocol statements. Use BUG_REPORT_TEMPLATE.md for reports.
''', encoding='utf-8')
for script, name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt')]:
    result = subprocess.run(['python',str(root/'tools'/script)],cwd=root,capture_output=True,text=True,check=True)
    (handoff/name).write_text(result.stdout,encoding='utf-8')
(handoff / 'VALIDATION.json').write_text(json.dumps({'version':'5.6.172','protocol':86,'required_tests_passed':1708,'build_successful':True,'gradle_exit_zero_log_confirmed':True,'unchanged_asset_files':len(assets),'production_selectors':4,'production_direct_calls':4,'live_client_acceptance':'pending','sha256':digest},indent=2),encoding='utf-8')
(handoff / 'SHA256SUMS.txt').write_text(f'{digest}  {jar.name}\n',encoding='utf-8')
bundle = root / 'build/Arcane-Horizons-Tester-5.6.172.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as output:
    for file in sorted(handoff.iterdir()): output.write(file,file.name)
with zipfile.ZipFile(bundle) as output:
    assert output.testzip() is None
    assert hashlib.sha256(output.read(jar.name)).hexdigest().upper() == digest
print(json.dumps({'sha256':digest,'unchanged_assets':len(assets),'tester_zip':str(bundle),'tests':1708},indent=2))
