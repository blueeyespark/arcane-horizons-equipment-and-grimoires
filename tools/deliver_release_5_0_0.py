"""Own-mod release handoff and guarded Yay installation; never uploads externally."""
from pathlib import Path
import argparse,hashlib,json,shutil,time,zipfile
from run_compatibility_profile import ROOT,source_hash
OUT=ROOT/'build/release-5.0.0'
def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def write(p,v):p.write_text(json.dumps(v,indent=2)+'\n',encoding='utf-8')
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def inventory(folder):return {p.name:sha(p) for p in folder.glob('*.jar')}
def finish(receipt,scope,browser,fixture,jar,target,current):
 artifact={'sha256':receipt['artifact_sha256']}
 checks=dict(**receipt,book_visual_contract=read(OUT/'BOOK_VISUAL_CONTRACT.json'),optional_recipe_browser_api=browser,production_scope=scope,development_tests_excluded=True,internal_filename_and_manifest_version_match=True)
 write(OUT/'RELEASE-CHECKS.json',checks)
 folder=ROOT/'Arcane Horizons - Release - 5.0.0';folder.mkdir(exist_ok=False)
 for source in [jar,OUT/'CHANGELOG.md',OUT/'INSTALL.txt',OUT/'RELEASE-CHECKS.json']:shutil.copy2(source,folder/source.name)
 (folder/'SHA256.txt').write_text(artifact['sha256']+'  '+jar.name+'\n',encoding='utf-8')
 assert sha(folder/jar.name)==sha(target)==artifact['sha256']
 archive=ROOT/'build/releases/Arcane-Horizons-5.0.0.zip';archive.parent.mkdir(parents=True,exist_ok=True)
 with zipfile.ZipFile(archive,'w',zipfile.ZIP_DEFLATED) as z:
  for p in folder.iterdir():z.write(p,p.name)
 with zipfile.ZipFile(archive) as z:assert z.testzip() is None
 write(OUT/'HANDOFF.json',dict(jar=str(folder/jar.name),folder=str(folder),zip=str(archive),sha256=artifact['sha256'],source_sha256=current,installed=str(target),all_match=True,published_to_curseforge=False))
 state=ROOT/'docs/testing/PRIMARY_BUILD_AND_DISTRIBUTION.md';text=state.read_text(encoding='utf-8');start=text.index('## Current state\n');end=text.index('### Previous compatibility baseline',start)
 new='## Current state\n\nDecember 1: public-numbered **5.0.0** is packaged and installed in Yay, with the previous 5.6.241-beta backed up. Internal 5.6.x development numbering is replaced by the public release number following CurseForge 4.0.0-rc.5. Exact-source native checks passed 118/118. Shared book polish, unified storage, native stored-item tooltips, independent school controls and previous fixes are included. Test classes are excluded from the release jar. Protocol 101 and archive schema 5 are preserved. Client visual/full-pack/multiplayer acceptance remains pending; this does not certify the six deferred compatibility mirrors. No upload to CurseForge was performed. See build/release-5.0.0/HANDOFF.json and the release folder.\n\n'
 state.write_text(text[:start]+new+text[end:],encoding='utf-8')
 targetfile=ROOT/'build/yay-target/TARGET.json'
 if targetfile.exists():
  t=read(targetfile);t.update(installed_version='5.0.0',source_sha256=current,native_fixture=str(fixture.relative_to(ROOT)),native_tests_passed=118,native_fixture_passed=True,acceptance_receipt='build/release-5.0.0/YAY_DELIVERY.json');write(targetfile,t)
 print(json.dumps(read(OUT/'HANDOFF.json'),indent=2))

def main():
 parser=argparse.ArgumentParser();parser.add_argument('--prepare',action='store_true');parser.add_argument('--apply',action='store_true');parser.add_argument('--finish',action='store_true');args=parser.parse_args()
 candidate=read(OUT/'YAY_CANDIDATE.json');scope=read(OUT/'RELEASE_SCOPE.json');browser=read(OUT/'BROWSER_API_CHECKS.json');current=source_hash()
 assert candidate['version']=='5.0.0' and current==candidate['source_sha256']==scope['source_sha256']==browser['source_sha256']
 assert len(candidate['artifacts'])==1
 artifact=candidate['artifacts'][0];jar=Path(artifact['artifact']);assert sha(jar)==artifact['sha256']
 with zipfile.ZipFile(jar) as z:
  assert z.testzip() is None
  assert 'version="5.0.0"' in z.read('META-INF/mods.toml').decode('utf-8')
  assert 'Implementation-Version: 5.0.0' in z.read('META-INF/MANIFEST.MF').decode('utf-8')
  assert not any('/gametest/' in n or 'GameTests' in n for n in z.namelist())
  assert not any(n.startswith('io/redspace/') for n in z.namelist())
 fixtures=[]
 for p in (ROOT/'build/compatibility-runs').glob('yay-47.4.10-iron-3.15.6-*/RESULT.json'):
  r=read(p)
  if r.get('passed') and r.get('source_unchanged') and r.get('source_sha256')==current and r.get('reported_pass_counts')==[118]:fixtures.append(p)
 assert fixtures
 fixture=max(fixtures,key=lambda p:p.stat().st_mtime)
 profile=(ROOT.parents[2]/'yay').resolve();assert profile.parent==ROOT.parents[2].resolve() and profile.name=='yay'
 mods=profile/'mods';planfile=OUT/'DELIVERY_PLAN.json'
 if args.finish:
  receipt=read(OUT/'YAY_DELIVERY.json');plan=read(planfile);target=mods/jar.name
  assert receipt['source_sha256']==current and sha(target)==artifact['sha256']
  expected=dict(plan['inventory']);expected.pop(plan['previous']);expected[jar.name]=artifact['sha256'];assert inventory(mods)==expected
  finish(receipt,scope,browser,fixture,jar,target,current);return
 if args.prepare:
  files=inventory(mods);own=[n for n in files if n.startswith('arcane_horizons_equipment_and_grimoires-')];assert len(own)==1 and own[0]!=jar.name
  write(planfile,dict(source_sha256=current,inventory=files,previous=own[0]));print('Release install plan prepared.');return
 assert args.apply
 plan=read(planfile);assert plan['source_sha256']==current and plan['inventory']==inventory(mods)
 previous=mods/plan['previous'];backup=profile/'arcane-horizons-pack-backups'/('release-5.0.0-'+str(time.time_ns()));backup.mkdir(parents=True)
 saved=backup/(previous.name+'.disabled');shutil.copy2(previous,saved);assert sha(saved)==plan['inventory'][previous.name]
 metadata=profile/'ARCANE_HORIZONS_BUILD.json';metadata_before=metadata.read_bytes() if metadata.exists() else None
 if metadata_before is not None:(backup/metadata.name).write_bytes(metadata_before)
 target=mods/jar.name;stage=mods/(jar.name+'.installing');assert not target.exists() and not stage.exists()
 receipt=dict(version='5.0.0',source_sha256=current,artifact_sha256=artifact['sha256'],native_fixture=str(fixture.relative_to(ROOT)),headless_tests=118,protocol=101,archive_schema=5,release_type='Release',profile='yay',installed=True,backup=str(backup),foreign_inventory_unchanged=True,live_client_full_pack_multiplayer='pending',published_to_curseforge=False)
 try:
  shutil.copy2(jar,stage);assert sha(stage)==artifact['sha256'];stage.replace(target);previous.unlink()
  expected=dict(plan['inventory']);expected.pop(previous.name);expected[jar.name]=artifact['sha256'];assert inventory(mods)==expected
  write(metadata,receipt)
 except Exception:
  if target.exists() and sha(target)==artifact['sha256']:target.unlink()
  if stage.exists():stage.unlink()
  shutil.copy2(saved,previous)
  if metadata_before is not None:metadata.write_bytes(metadata_before)
  elif metadata.exists():metadata.unlink()
  raise
 write(OUT/'YAY_DELIVERY.json',receipt)
 finish(receipt,scope,browser,fixture,jar,target,current)
if __name__=='__main__':main()
