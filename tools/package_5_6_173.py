"""Package the verified repeatable-expansion build without touching user worlds."""
from pathlib import Path
import hashlib, json, shutil, subprocess, zipfile

root=Path(__file__).resolve().parents[1]
jar=root/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.173.jar'
digest=hashlib.sha256(jar.read_bytes()).hexdigest().upper()
raw=(root/'build/verification-5.6.173-release.log').read_bytes()
log=raw.decode('utf-16' if raw.startswith(b'\xff\xfe') else 'utf-8')
assert 'All 1714 required tests passed' in log and 'BUILD SUCCESSFUL' in log and 'if 0 EQU 0' in log
minecraft=Path(r'C:\Users\YOUR_USERNAME\curseforge\minecraft\Install\libraries\net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar')
production=subprocess.run(['python',str(root/'tools/verify_production_mixins.py'),str(jar),str(minecraft)],cwd=root,capture_output=True,text=True,check=True)
with zipfile.ZipFile(jar) as new,zipfile.ZipFile(root/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.172.jar') as old:
    assets=[name for name in old.namelist() if name.startswith('assets/') and not name.endswith('/')]
    assert all(new.read(name)==old.read(name) for name in assets)

guide='''# Repeatable storage expansions - 5.6.173

All 19 sizes can now be purchased multiple times. Each purchase adds its stated number of items to your current capacity; it does not replace your storage with that size. The original 4K starter is retained. Example: 4K starter + 16K + 16K = 36K capacity. You can buy a smaller expansion after a larger one.

Open Arcane Storage > Storage Tools > UPGRADE STORAGE, or use the Insight Shop shortcut. The arrows browse all 19 sizes; SMALL: 4K, MEDIUM: 1M and LARGE: 1G are shortcuts. The panel shows current capacity, selected addition, resulting capacity, server price and available Insight. Hold Shift and buy; the same size stays selected so you can buy it again. Each newly confirmed purchase is charged separately. A repeated stale request is rejected without charging.

| Expansion per purchase | Insight per purchase |
| --- | ---: |
'''
tiers=[('4K',100),('8K',200),('16K',450),('32K',900),('64K',1800),('128K',3000),('256K',5000),('512K',8500),('1M',14000),('2M',24000),('4M',40000),('8M',65000),('16M',100000),('32M',160000),('64M',250000),('128M',450000),('256M',800000),('512M',1400000),('1G',2400000)]
guide+=''.join(f'| +{name} | {price:,} |\n' for name,price in tiers)
guide+='''
K/M/G/T use binary item counts: 1K = 1,024 items. Account capacity is bounded at 1T (1,099,511,627,776 items). A purchase that would exceed that limit is refused before payment. These are direct permanent player/world expansions, not physical storage disks. Prices are fixed per size; the previous release's cumulative tier-difference pricing no longer applies. There is no resale, refund or reputation discount.

The exact-variant allowance grows with total capacity: 128 at 4K, 256 at 8K, 512 at 16K, 1,024 at 32K, then 2,048 at 64K and above. Metadata stays separately bounded at 512 KiB / 1 MiB / 2 MiB. Buying small expansions repeatedly also grows those allowances as total capacity crosses their thresholds. Item capacity does not remove the independent variant/metadata limits. Server pages remain bounded at 54 entries and withdrawals remain legal native stacks.

Index, Storage and Insight Shop access are still required. Insight comes from the addressed carried/equipped book; a lectern alone cannot charge an unrelated book. The Index still requires 10 distinct spells and four Rank-5 spells. Opening and quoting do not spend anything.

Archive schema 1 and 2 saves migrate to schema 3. Existing paid capacity, entry IDs, counts, item metadata and revisions are preserved. Purchases add capacity without changing contents. The separate native 54-slot Vault remains separate. Malformed/unsupported data is preserved read-only. Downgrading to an older jar after schema-3 saves is unsupported; keep ordinary world backups. Independent game-save files do not provide a hard-kill atomicity guarantee.

## Test focus

1. Buy each desired size twice. Verify one fixed debit and one capacity increase per fresh confirmation. Try a smaller size after buying a large expansion.
2. Check current/after-purchase counts, sort, search, scrolling, save/reload and ordinary 64-stack withdrawals. Existing metadata variants must stay separate.
3. Try insufficient funds, locked access, rapid duplicate clicks, an old quote, another player's account and lectern-only payment. Rejections must not spend Insight.
4. Open/close the popup with real crafting inputs and a cursor stack, then test moved tabs at several GUI scales. The original live menu must remain usable.

Automated verification: all 1,714 required tests passed, including every size bought twice, old upgraded-save migration, stale repeat requests, mixed expansions, the final 1T boundary, malformed saves and counts above signed-int range. Packaged production checks passed four vanilla selectors and four direct calls. Live full-pack GUI/input and multiplayer acceptance remain pending.

Anvil/Smithing still use separate native menus. Enchanting, furnaces, automatic storage-fed crafting, fluids and automation remain unfinished.
'''
(root/'docs/testing/STORAGE_CAPACITY_5.6.173.md').write_text(guide,encoding='utf-8')
notes='''## 5.6.173

- All 19 storage expansion sizes are repeatable, including 4K and 1G. Every purchase adds capacity at its fixed listed price; smaller expansions remain available after larger ones.
- Panel shows the addition and resulting capacity; current terminal meter/counts use the full additive total. Variant/metadata allowances grow with aggregate capacity and remain bounded.
- Archive schema 3 preserves schema 1/2 storage and previous paid capacity. Capacity and wire quantities use long counts, with a 1T account limit checked before debit.
- Stale/replayed revisions, insufficient funds, missing access/payment book and over-limit purchases do not spend Insight. Protocol 87 requires matching client/server builds.
- All 1,714 required GameTests passed. Live GUI/input and full-pack multiplayer acceptance remain pending.

'''
changelog=root/'CHANGELOG.md'
if not changelog.read_text(encoding='utf-8').startswith('## 5.6.173'):
    changelog.write_text(notes+changelog.read_text(encoding='utf-8'),encoding='utf-8')
status=(root/'docs/research/completion_status_5.6.172.md').read_text(encoding='utf-8').replace('build 5.6.172','build 5.6.173')
status+='\n\n## Repeatable storage release\n\n'+notes+f'\nSHA-256: `{digest}`. The previous 172 tier-difference pricing is superseded by repeatable additive expansions. #26/#27 remain partial; other unfinished work is unchanged.\n'
(root/'docs/research/completion_status_5.6.173.md').write_text(status,encoding='utf-8')
progress=root/'docs/research/storage_service_progress_26_27.md'
with progress.open('a',encoding='utf-8') as out:out.write('\n\n'+notes+'The original 25 supported core implementations retain their previously documented scope. #26/#27 remain partial.\n')

installer=(root/'tools/install_5_6_172.ps1').read_text(encoding='utf-8').replace('5.6.172','5.6.173').replace('5.6.171','5.6.172')
installer=installer.replace('368E875AEEAFFA38F4CD8232A9E33CACCF25721B25B8F639DF6361A9DE69400B',digest).replace('07CF556540BAB56361C9829C3960DD4885991FA65AC146430C610D1F835F0395','368E875AEEAFFA38F4CD8232A9E33CACCF25721B25B8F639DF6361A9DE69400B')
(root/'tools/install_5_6_173.ps1').write_text(installer,encoding='utf-8')
handoff=root/'build/tester-handoff-5.6.173';handoff.mkdir(exist_ok=True)
shutil.copy2(jar,handoff/jar.name)
for source,dest in [('docs/testing/STORAGE_CAPACITY_5.6.173.md','STORAGE_CAPACITY.md'),('docs/testing/STORAGE_CRAFTING_5.6.170.md','STORAGE_CRAFTING.md'),('docs/testing/STORAGE_POLISH_5.6.171.md','STORAGE_POLISH.md'),('docs/testing/TESTER_GUIDE_5.6.165.md','TESTER_GUIDE.md'),('docs/testing/BUG_REPORT_TEMPLATE.md','BUG_REPORT_TEMPLATE.md'),('docs/testing/UNLOCK_SYSTEM_5.6.167.md','UNLOCK_SYSTEM.md'),('docs/testing/INDEX_UNLOCK_COVERAGE_5.6.168.md','INDEX_UNLOCK_COVERAGE.md'),('docs/research/completion_status_5.6.173.md','BUILD_STATUS.md')]:shutil.copy2(root/source,handoff/dest)
(handoff/'README.md').write_text('''# Arcane Horizons 5.6.173 - repeatable storage expansions

Restart Minecraft. Clients and server require matching protocol 87 builds, with exactly one active Arcane Horizons jar. Previous installed jars are backed up. This ZIP contains our mod and documentation only.

All 19 expansion sizes can be bought repeatedly. Each purchase adds its stated capacity at a fixed price. Example: 4K starter + 16K + 16K = 36K. Open Storage Tools > UPGRADE STORAGE, or the Insight Shop shortcut. Browse with arrows or use 4K/1M/1G shortcuts, inspect the server quote and Shift-click to buy. Another fresh confirmation buys the selected size again.

Read STORAGE_CAPACITY.md for prices, limits, migration and tests. Total item capacity is bounded at 1T; variants remain independently capped at 2,048 and metadata at 2 MiB. Existing schema 1/2 saves retain contents and paid capacity under schema 3. Native 54-slot Vault stays separate. Older jars cannot use schema 3; keep world backups. This README and current capacity guide supersede older protocol, capacity and one-time-tier statements.

All 1,714 required isolated GameTests passed; build and production selector checks succeeded. Live GUI/input, shaders, recipe overlays and multiplayer still need tester acceptance. Enchanting, furnaces, automatic storage ingredients, fluids and automation remain unfinished. Use BUG_REPORT_TEMPLATE.md to report issues.
''',encoding='utf-8')
(handoff/'RELEASE_NOTES.md').write_text(notes,encoding='utf-8')
(handoff/'PRODUCTION_AUDIT.txt').write_text(production.stdout,encoding='utf-8')
for script,name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt')]:
    output=subprocess.run(['python',str(root/'tools'/script)],cwd=root,capture_output=True,text=True,check=True)
    (handoff/name).write_text(output.stdout,encoding='utf-8')
(handoff/'VALIDATION.json').write_text(json.dumps({'version':'5.6.173','protocol':87,'archive_schema':3,'required_tests_passed':1714,'build_successful':True,'gradle_exit_zero_log_confirmed':True,'unchanged_asset_files':len(assets),'production_selectors':4,'production_direct_calls':4,'live_client_acceptance':'pending','sha256':digest},indent=2),encoding='utf-8')
(handoff/'SHA256SUMS.txt').write_text(f'{digest}  {jar.name}\n',encoding='utf-8')
bundle=root/'build/Arcane-Horizons-Tester-5.6.173.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as out:
    for file in sorted(handoff.iterdir()):out.write(file,file.name)
with zipfile.ZipFile(bundle) as out:
    assert out.testzip() is None
    assert hashlib.sha256(out.read(jar.name)).hexdigest().upper()==digest
print(json.dumps({'sha256':digest,'unchanged_assets':len(assets),'tests':1714,'tester_zip':str(bundle)},indent=2))
