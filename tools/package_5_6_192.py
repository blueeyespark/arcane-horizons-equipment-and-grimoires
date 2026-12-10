from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile
root=Path(__file__).resolve().parents[1]
version='5.6.192';oldversion='5.6.191'
jar=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{version}.jar';old=root/f'build/libs/arcane_horizons_equipment_and_grimoires-{oldversion}.jar'
oldsha='DB3561B433E9A69B0F0B4625A13B8E53BA74CA1DC55B09AA074DF0C2A4A99044'
raw=(root/f'build/verification-{version}-release.log').read_bytes();log=raw.decode('utf-16' if raw.startswith(b"\xff\xfe") else 'utf-8')
assert 'All 1803 required tests passed' in log and 'BUILD SUCCESSFUL' in log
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
for src,dest in [('docs/testing/BOOK_POLISH_5.6.192.md','BOOK_POLISH.md'),('docs/research/completion_status_5.6.192.md','BUILD_STATUS.md'),('docs/research/BOOK_VISUAL_STANDARD.md','BOOK_VISUAL_STANDARD.md'),('docs/research/book_visual_migration.json','BOOK_VISUAL_MIGRATION.json')]:shutil.copy2(root/src,handoff/dest)
for script,name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt'),('check_book_visual_contract.py','BOOK_VISUAL_AUDIT.json')]:
    result=subprocess.run(['python',str(root/'tools'/script)],cwd=root,capture_output=True,text=True,check=True)
    (handoff/name).write_text(result.stdout,encoding='utf-8')
visual=json.loads((root/'build/book-visual-contract.json').read_text())
validation={'version':version,'protocol':88,'storage_schema':3,'required_tests_passed':1803,'build_successful':True,'compact_screens':len(visual['compact_book_screens']),'pending_wide_screens':len(visual['remaining_wide_book_screens']),'pending_original_sections':visual['master_legacy_index_sections_pending'],'literal_controls_checked':visual['literal_controls_checked'],'assets_unchanged':len(assets),'storage_classes_unchanged':len(storage),'entire_book_converted':visual['entire_book_converted'],'live_client_acceptance':'pending','sha256':sha}
assert validation['compact_screens']==48 and validation['pending_wide_screens']==0 and validation['pending_original_sections']==[] and validation['entire_book_converted']
(handoff/'VALIDATION.json').write_text(json.dumps(validation,indent=2)+'\n',encoding='utf-8')
(handoff/'PRODUCTION_AUDIT.txt').write_text(production.stdout,encoding='utf-8');(handoff/'SHA256SUMS.txt').write_text(f'{sha}  {jar.name}\n',encoding='utf-8')
shutil.copy2(root/'docs/testing/NATURAL_BOOK_VISUAL_ACCEPTANCE.md',handoff/'NATURAL_BOOK_VISUAL_ACCEPTANCE.md')
shutil.copy2(root/'docs/research/BUYBACK_PACK_BALANCING.md',handoff/'BUYBACK_PACK_BALANCING.md')
runtime=root/'build/game-test-runs/5_6_192_final/buyback-runtime-audit.json'
audit=json.loads(runtime.read_text());assert audit['items']>0
validation['runtime_quote_audit']={k:v for k,v in audit.items() if k!='rows'}
(handoff/'VALIDATION.json').write_text(json.dumps(validation,indent=2)+'\n',encoding='utf-8')
shutil.copy2(runtime,handoff/'BUYBACK_RUNTIME_AUDIT.json')
shutil.copy2(root/'docs/research/BUYBACK_FULL_PACK_REVIEW_2026-10-30.md',handoff/'BUYBACK_PACK_REVIEW.md')
native=root/'build/game-test-runs/5_6_192_final/new-addon-coverage.json'
coverage=json.loads(native.read_text());assert coverage['new_spell_rows']
validation['minecraft_version']='1.20.1'
validation['primary_forge']='47.4.10'
validation['native_enabled_spells']=sum(coverage['spells_by_namespace'].values())
validation['native_spell_namespaces']=len(coverage['spells_by_namespace'])
assert validation['native_enabled_spells']==475 and validation['native_spell_namespaces']==19 and not coverage['rejected_spells']
(handoff/'VALIDATION.json').write_text(json.dumps(validation,indent=2)+'\n',encoding='utf-8')
shutil.copy2(native,handoff/'NEW_ADDON_COVERAGE.json')
shutil.copy2(root/'build/magic-addon-audit-192/summary.json',handoff/'MOD_CENSUS_SUMMARY.json')
shutil.copy2(root/'docs/research/MAGIC_ADDON_AUDIT_5.6.192.md',handoff/'MAGIC_ADDON_AUDIT.md')
shutil.copy2(root/'build/magic-addon-audit-192/ADDON_COVERAGE_QUEUE.csv',handoff/'ADDON_COVERAGE_QUEUE.csv')
matrix=json.loads((root/'build/magic-addon-audit-192/FORGE_COMPATIBILITY_MATRIX.json').read_text())
assert sum(t['status']=='required_regressions_passed' for t in matrix['targets'])==2
shutil.copy2(root/'build/magic-addon-audit-192/FORGE_COMPATIBILITY_MATRIX.json',handoff/'FORGE_COMPATIBILITY_MATRIX.json')
validation['secondary_forge']='47.4.23'
validation['secondary_required_tests_passed']=1803
(handoff/'VALIDATION.json').write_text(json.dumps(validation,indent=2)+'\n',encoding='utf-8')
(handoff/'README.md').write_text("""# Arcane Horizons 5.6.192

Restart Minecraft. Previously unlisted native Iron spell namespaces now receive guarded catalog visibility automatically. Explicit integration policies retain priority. The expanded test runtime includes Eclipse Arcana, Eldritch Arcana, selected Covenant 1.0.3, Doom Arsenal, Frozen Dominion Spells, Refined Mod, Shadow Arsenal, Tensho, Mysterious Spells and updated Spell Atlas.

All 1,803 required regressions passed on both Forge 47.4.10 and 47.4.23 against the expanded native registry. The release jar is built on primary 47.4.10. Forge 47.4.0 is blocked by three installed addons requiring 47.4.10+. Scope and exact spell counts are in NEW_ADDON_COVERAGE.json. Actual spell effects, full-pack client/visual and multiplayer acceptance remain pending.

Void Manifestations 7.3.0 crashes dedicated common setup by loading HumanoidModel; it remains installed in the client pack but is excluded from this regression fixture. Existing Specs/Icy/Echo fixture exclusions remain. The growing full-pack census is separate from the runtime test matrix. Resolve reported duplicate top-level IDs and missing required dependencies before full-pack startup.

Book layout, artwork, protocol 88 and storage schema 3 remain unchanged. No foreign jars or user saves are included.
""",encoding='utf-8')
notes="""## 5.6.192

- Native Iron spell registry namespaces now receive conservative compatibility catalog visibility even without a hardcoded addon entry; explicit policies retain priority.
- Added explicit metadata/ownership policies for uncovered addons, including Eclipse/Eldritch Arcana and several equipment, casting and progression integrations. Policy-only entries do not claim full adapters.
- Expanded the local integration runtime with new native spell providers, Covenant 1.0.3/library and Spell Atlas 1.91.1. Existing all-spell-level, catalog, loadout, orb, recipe and equipment checks run against the expanded registry.
- Refreshed the native school census after Iron configuration handlers, audited Atlas 1.91.1 school alternatives, and made attribute previews respect installed native caps.
- Added seven targeted regression tests and retained native namespace coverage evidence. All 1,803 required tests passed.
- Retained Void Manifestations' dedicated-server client-class startup failure and isolated it only from the fixture; live full-pack/client/combat acceptance remains pending.
- The expanded suite also passed all 1,803 tests on Forge 47.4.23, with identical spell coverage. Forge 47.4.0 cannot load the selected Atlas, Tempest Almanac and Mysterious Spells versions because they require 47.4.10+.
- Original book artwork/storage layouts and protocol/schema remain unchanged.

"""
p=root/'CHANGELOG.md'
if not p.read_text(encoding='utf-8').startswith('## '+version):p.write_text(notes+p.read_text(encoding='utf-8'),encoding='utf-8')
(handoff/'RELEASE_NOTES.md').write_text(notes,encoding='utf-8')
installer=(root/'tools/install_5_6_191.ps1').read_text()
installer=installer.replace('5.6.191','NEW_VERSION').replace('5.6.190','5.6.191').replace('NEW_VERSION',version)
installer=installer.replace('DB3561B433E9A69B0F0B4625A13B8E53BA74CA1DC55B09AA074DF0C2A4A99044','NEW_HASH').replace('9A976A944246380611E64D19286000239831ED67213FDBB6A9B7C05E1E22D58E',oldsha).replace('NEW_HASH',sha)
installer=installer[installer.index('$ErrorActionPreference'):]
(root/'tools/install_5_6_192.ps1').write_text(installer,encoding='utf-8')
bundle=root/f'build/Arcane-Horizons-Tester-{version}.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as out:
    for file in sorted(handoff.iterdir()):out.write(file,file.name)
with zipfile.ZipFile(bundle) as out:assert out.testzip() is None and hashlib.sha256(out.read(jar.name)).hexdigest().upper()==sha
print(json.dumps(validation,indent=2))
