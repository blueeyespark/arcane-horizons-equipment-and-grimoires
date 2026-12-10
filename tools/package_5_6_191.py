from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile
root=Path(__file__).resolve().parents[1]
version='5.6.191';oldversion='5.6.190'
jar=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{version}.jar';old=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{oldversion}.jar'
oldsha='9A976A944246380611E64D19286000239831ED67213FDBB6A9B7C05E1E22D58E'
raw=(root/f'build/verification-{version}-release.log').read_bytes();log=raw.decode('utf-16' if raw.startswith(b"\xff\xfe") else 'utf-8')
assert 'All 1796 required tests passed' in log and 'BUILD SUCCESSFUL' in log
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
for src,dest in [('docs/testing/BOOK_POLISH_5.6.191.md','BOOK_POLISH.md'),('docs/research/completion_status_5.6.191.md','BUILD_STATUS.md'),('docs/research/BOOK_VISUAL_STANDARD.md','BOOK_VISUAL_STANDARD.md'),('docs/research/book_visual_migration.json','BOOK_VISUAL_MIGRATION.json')]:shutil.copy2(root/src,handoff/dest)
for script,name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt'),('check_book_visual_contract.py','BOOK_VISUAL_AUDIT.json')]:
    result=subprocess.run(['python',str(root/'tools'/script)],cwd=root,capture_output=True,text=True,check=True)
    (handoff/name).write_text(result.stdout,encoding='utf-8')
visual=json.loads((root/'build/book-visual-contract.json').read_text())
validation={'version':version,'protocol':88,'storage_schema':3,'required_tests_passed':1796,'build_successful':True,'compact_screens':len(visual['compact_book_screens']),'pending_wide_screens':len(visual['remaining_wide_book_screens']),'pending_original_sections':visual['master_legacy_index_sections_pending'],'literal_controls_checked':visual['literal_controls_checked'],'assets_unchanged':len(assets),'storage_classes_unchanged':len(storage),'entire_book_converted':visual['entire_book_converted'],'live_client_acceptance':'pending','sha256':sha}
assert validation['compact_screens']==48 and validation['pending_wide_screens']==0 and validation['pending_original_sections']==[] and validation['entire_book_converted']
(handoff/'VALIDATION.json').write_text(json.dumps(validation,indent=2)+'\n',encoding='utf-8')
(handoff/'PRODUCTION_AUDIT.txt').write_text(production.stdout,encoding='utf-8');(handoff/'SHA256SUMS.txt').write_text(f'{sha}  {jar.name}\n',encoding='utf-8')
shutil.copy2(root/'docs/testing/NATURAL_BOOK_VISUAL_ACCEPTANCE.md',handoff/'NATURAL_BOOK_VISUAL_ACCEPTANCE.md')
shutil.copy2(root/'docs/research/BUYBACK_PACK_BALANCING.md',handoff/'BUYBACK_PACK_BALANCING.md')
runtime=root/'build/game-test-runs/5_6_191/buyback-runtime-audit.json'
audit=json.loads(runtime.read_text());assert audit['items']>0
validation['runtime_quote_audit']={k:v for k,v in audit.items() if k!='rows'}
(handoff/'VALIDATION.json').write_text(json.dumps(validation,indent=2)+'\n',encoding='utf-8')
shutil.copy2(runtime,handoff/'BUYBACK_RUNTIME_AUDIT.json')
shutil.copy2(root/'docs/research/BUYBACK_FULL_PACK_REVIEW_2026-10-30.md',handoff/'BUYBACK_PACK_REVIEW.md')
(handoff/'README.md').write_text("""# Arcane Horizons 5.6.191

Restart Minecraft. Buyback protects explicitly reviewed operator items and Numismatics coins/cards. Ordinary loot such as rotten flesh still pays 1 Insight per item; equipment and purchase refunds keep their existing rules. Missing optional providers do not break tag loading.

All 1,796 regressions passed. The runtime quote audit covers loaded default stacks only; see its scope and unsupported native defaults. The separate full-pack static review is not a live registry test.

All 48 non-storage book screens use the shared facing-page layout. Original art and storage layouts remain unchanged. Natural-looking rendered presentation, typography/input and multiplayer acceptance remain pending. See BUILD_STATUS.md for the original 25 supported cores and remaining storage work.
""",encoding='utf-8')
notes="""## 5.6.191

- Applied 47 exact optional Buyback exclusions for reviewed operator controls and Numismatics currencies/account or identity cards.
- Preserved ordinary loot/material eligibility, equipment salvage and purchase refund values. No name-based blanket rule or speculative new prices.
- Added five regressions, including a loaded registry default-stack quote census with read-only NBT checks and retained runtime evidence.
- All 1,796 required tests passed. Shared facing-page layout remains at 48 non-storage screens; live rendered and multiplayer acceptance remain pending.

"""
p=root/'CHANGELOG.md'
if not p.read_text(encoding='utf-8').startswith('## '+version):p.write_text(notes+p.read_text(encoding='utf-8'),encoding='utf-8')
(handoff/'RELEASE_NOTES.md').write_text(notes,encoding='utf-8')
installer=(root/'tools/install_5_6_190.ps1').read_text()
installer=installer.replace('5.6.190','NEW_VERSION').replace('5.6.189','5.6.190').replace('NEW_VERSION',version)
installer=installer.replace('9A976A944246380611E64D19286000239831ED67213FDBB6A9B7C05E1E22D58E','NEW_HASH').replace('730CE9275C2C3017B9E2C89244E01E2096AA205B407B45BE03EAB55FAB4A7497',oldsha).replace('NEW_HASH',sha)
installer=installer[installer.index('$ErrorActionPreference'):]
(root/'tools/install_5_6_191.ps1').write_text(installer,encoding='utf-8')
bundle=root/f'build/Arcane-Horizons-Tester-{version}.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as out:
    for file in sorted(handoff.iterdir()):out.write(file,file.name)
with zipfile.ZipFile(bundle) as out:assert out.testzip() is None and hashlib.sha256(out.read(jar.name)).hexdigest().upper()==sha
print(json.dumps(validation,indent=2))
