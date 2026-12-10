from pathlib import Path
import hashlib,json,shutil,subprocess,zipfile

root=Path(__file__).resolve().parents[1];jar=root/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.176.jar'
digest=hashlib.sha256(jar.read_bytes()).hexdigest().upper()
raw=(root/'build/verification-5.6.176-release.log').read_bytes();log=raw.decode('utf-16' if raw.startswith(b'\xff\xfe') else 'utf-8')
assert 'All 1731 required tests passed' in log and 'BUILD SUCCESSFUL' in log and 'if 0 EQU 0' in log
mc=r'C:\Users\YOUR_USERNAME\curseforge\minecraft\Install\libraries\net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar'
production=subprocess.run(['python',str(root/'tools/verify_production_mixins.py'),str(jar),mc],cwd=root,capture_output=True,text=True,check=True)
with zipfile.ZipFile(jar) as new,zipfile.ZipFile(root/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.175.jar') as old:
    assets=[name for name in old.namelist() if name.startswith('assets/') and not name.endswith('/')];assert all(new.read(name)==old.read(name) for name in assets)
api=json.loads((root/'build/storage-reference-api-176/manifest.json').read_text());assert len(api)==26 and not any(row['errors'] for row in api)
notes='''## 5.6.176

- Indexed metadata and public/protected API signatures across all 26 reference jars: 15,329 classes / 93,969 members with zero parse errors. Detailed behavior review remains the prior 51 selected classes; API breadth is not behavioral certification.
- Added recipe-position/next-choice control below the live crafting result. Compatible matching previews cycle without assembling output or spending ingredients; choices are bounded at 64.
- Alternatives must have the same native leftovers, including counts/tags. Pickup and Shift output revalidate the current recipe, enabled output and native remainder compatibility before native ResultSlot consumption.
- Native recipe-unlock rules, crafting events, remainders, input recovery and menu access remain enforced. Unsupported custom remainder behavior requires explicit integration.
- All 1,731 required GameTests passed. Protocol 88 is required for recipe-position synchronization; Archive schema 3 and the 19 repeatable capacity purchases remain unchanged. Live client and full-pack multiplayer acceptance remain pending.

'''
guide='''# Native recipe choices - 5.6.176

Restart Minecraft. Client and server both require protocol 88. This update adds two synchronized recipe counters to the existing live Crafting menu; storage schemas, quantities, paid capacity and upgrade prices are unchanged.

Open Arcane Storage and expand the Crafting mini-tab. Put real ingredients in the 3x3 grid. The small position control below the result shows current choice / compatible choices. When more than one choice is available, click it to preview the next output. Taking the output uses the ordinary native crafting operation. Changing the preview alone consumes nothing and grants no item.

Choices are capped at 64 and reset/revalidate as ingredients change or crafting closes. Native recipe unlock restrictions and enabled-feature checks still apply. Alternatives with different custom leftovers are excluded: the native result slot independently resolves remainders, so exposing incompatible alternatives could return incorrect containers or tagged items. Full Polymorph/custom-provider integration is not claimed. The game still decides the native remainders and executes crafting events/recipe awards.

## Tester checks

1. Use ingredients with several matching recipes in a stress pack. Click the position control and inspect each output before crafting. Inputs/cursor must remain unchanged while cycling.
2. Take one result, then Shift-craft, and verify exact input consumption, output counts and returned containers. Try closing/collapsing crafting with ingredients still present; inputs must return normally.
3. Change ingredients so the selected recipe no longer matches. The preview must refresh, with no stale output claim. Try locked crafting, missing book access, rapid cycling and reopening.
4. Check the mini-tab at different GUI scales, including moved/modal cards, shaders and recipe overlays. The position control must not cover input/result slots or RETURN INPUTS.
5. Retest partial Shift-withdraw, exact metadata variants, storage limits and repeat capacity purchases using the existing guides.

All 1,731 required tests passed, including seven new matching/remainder/access/recovery regressions. Production checks passed four selectors/four direct calls. Live full-pack client/input and multiplayer acceptance still need testing. Recipe transfer, automatic storage ingredients, external links, crafting jobs, fluids and additional workstation systems remain unfinished.
'''
(root/'docs/testing/STORAGE_RECIPES_5.6.176.md').write_text(guide,encoding='utf-8')
changelog=root/'CHANGELOG.md'
if not changelog.read_text(encoding='utf-8').startswith('## 5.6.176'):changelog.write_text(notes+changelog.read_text(encoding='utf-8'),encoding='utf-8')
status=(root/'docs/research/completion_status_5.6.175.md').read_text(encoding='utf-8').replace('build 5.6.175','build 5.6.176')+'\n\n## Native recipe-choice and reference breadth\n\n'+notes+f'\nSHA-256: `{digest}`. #26/#27 remain partial. See storage_reference_map_5.6.176.md for reference coverage and current implementation boundaries.\n'
(root/'docs/research/completion_status_5.6.176.md').write_text(status,encoding='utf-8')
with (root/'docs/research/storage_service_progress_26_27.md').open('a',encoding='utf-8') as out:out.write('\n\n'+notes+'Recipe transfer and automatic ingredient sourcing are still future steps.\n')
installer=(root/'tools/install_5_6_175.ps1').read_text(encoding='utf-8').replace('5.6.175','5.6.176').replace('5.6.174','5.6.175')
installer=installer.replace('05DEBEA5029520514E026B2B6242375D331DCA97C5C480BBBFA9F8B883FF4EE2',digest).replace('F426F53454CA5C61EF5B4ED766DDA0EB29AACFABAC1FAC0992B8D7DB0FD2166E','05DEBEA5029520514E026B2B6242375D331DCA97C5C480BBBFA9F8B883FF4EE2')
(root/'tools/install_5_6_176.ps1').write_text(installer,encoding='utf-8')
handoff=root/'build/tester-handoff-5.6.176';handoff.mkdir(exist_ok=True);shutil.copy2(jar,handoff/jar.name)
for name in ['STORAGE_CAPACITY.md','STORAGE_CRAFTING.md','STORAGE_POLISH.md','STORAGE_TRANSFERS.md','DEEP_STORAGE_COMPARISON.md','TESTER_GUIDE.md','BUG_REPORT_TEMPLATE.md','UNLOCK_SYSTEM.md','INDEX_UNLOCK_COVERAGE.md','REFERENCE_AUDIT.json']:
    shutil.copy2(root/'build/tester-handoff-5.6.175'/name,handoff/name)
for source,dest in [('docs/testing/STORAGE_RECIPES_5.6.176.md','STORAGE_RECIPES.md'),('docs/research/storage_reference_map_5.6.176.md','REFERENCE_MAP.md'),('docs/research/completion_status_5.6.176.md','BUILD_STATUS.md')]:shutil.copy2(root/source,handoff/dest)
(handoff/'API_AUDIT_SUMMARY.json').write_text(json.dumps(api,indent=2),encoding='utf-8')
(handoff/'README.md').write_text('''# Arcane Horizons 5.6.176 - native recipe choices

Restart Minecraft. Client/server must both use protocol 88, with one active Arcane Horizons jar. Previous installed builds are backed up. This package contains our mod/documentation only, with no foreign jars, implementation source or worlds.

Start with STORAGE_RECIPES.md. A position control below the live Crafting result cycles compatible matching recipes without spending ingredients or granting items. Native crafting still owns consumption, remainders and unlock rules. Alternatives whose custom remainders disagree with native consumption are excluded until explicitly integrated. This is not full Polymorph/provider compatibility.

REFERENCE_MAP.md maps all 26 reference jars to book systems. Public API signatures were indexed across 15,329 classes and 93,969 members; 51 selected classes received detailed bytecode inspection. These counts do not mean all behavior or every integration has been certified.

The prior catalog, repeatable capacity purchases, schema 3, fixed prices and partial transfer improvements remain unchanged. This README/current recipe guide supersede earlier protocol statements and earlier claims that explicit recipe choice was entirely absent. Recipe transfer, automatic ingredient sourcing, job queues, external links, resource types and further workstations remain unfinished.

All 1,731 required tests passed; production checks passed four selectors/four direct calls. Live rendered/input, shader/recipe-overlay and multiplayer acceptance remain pending. Use BUG_REPORT_TEMPLATE.md for reports.
''',encoding='utf-8')
(handoff/'RELEASE_NOTES.md').write_text(notes,encoding='utf-8');(handoff/'PRODUCTION_AUDIT.txt').write_text(production.stdout,encoding='utf-8')
for script,name in [('check_release_wiring.py','WIRING_AUDIT.json'),('check_index_unlock_coverage.py','INDEX_UNLOCK_AUDIT.txt')]:
    run=subprocess.run(['python',str(root/'tools'/script)],cwd=root,capture_output=True,text=True,check=True);(handoff/name).write_text(run.stdout,encoding='utf-8')
(handoff/'VALIDATION.json').write_text(json.dumps({'version':'5.6.176','protocol':88,'archive_schema':3,'required_tests_passed':1731,'build_successful':True,'gradle_exit_zero_log_confirmed':True,'unchanged_asset_files':len(assets),'reference_jars':26,'classes_api_indexed':15329,'public_protected_members':93969,'reference_classes_bytecode_inspected':51,'production_selectors':4,'production_direct_calls':4,'live_client_acceptance':'pending','sha256':digest},indent=2),encoding='utf-8')
(handoff/'SHA256SUMS.txt').write_text(f'{digest}  {jar.name}\n',encoding='utf-8')
bundle=root/'build/Arcane-Horizons-Tester-5.6.176.zip'
with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as out:
    for file in sorted(handoff.iterdir()):out.write(file,file.name)
with zipfile.ZipFile(bundle) as out:assert out.testzip() is None and hashlib.sha256(out.read(jar.name)).hexdigest().upper()==digest
print(json.dumps({'sha256':digest,'tests':1731,'tester_zip':str(bundle)},indent=2))
