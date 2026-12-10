"""Guarded own-mod-only Yay delivery for December storage polish."""
from pathlib import Path
import argparse,hashlib,json,shutil,time,zipfile
from run_compatibility_profile import ROOT,source_hash
OUT=ROOT/'build/storage-polish-240'
def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def write(p,v):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(v,indent=2)+'\n',encoding='utf-8')
def sha(p):
 with p.open('rb') as f:return hashlib.file_digest(f,'sha256').hexdigest()
def inventory(p):return {f.name:sha(f) for f in p.glob('*.jar')}
def main():
 parser=argparse.ArgumentParser();parser.add_argument('--prepare',action='store_true');parser.add_argument('--apply',action='store_true');args=parser.parse_args()
 candidate=read(OUT/'YAY_CANDIDATE.json');scope=read(OUT/'RELEASE_SCOPE.json');current=source_hash()
 assert candidate['version']=='5.6.240-beta' and candidate['source_sha256']==scope['source_sha256']==current
 assert [r['family'] for r in candidate['artifacts']]==['modern']
 browser=read(OUT/'BROWSER_API_CHECKS.json');assert browser['source_sha256']==current and len(browser['optional_api_checks'])==3 and browser['native_rei_api']['matched_references']>10
 artifact=candidate['artifacts'][0];source=Path(artifact['artifact']);assert sha(source)==artifact['sha256']
 matches=[]
 for p in (ROOT/'build/compatibility-runs').glob('yay-47.4.10-iron-3.15.6-*/RESULT.json'):
  r=read(p)
  if r.get('passed') and r.get('source_unchanged') and r.get('source_sha256')==current and r.get('reported_pass_counts')==[118]:matches.append((p,r))
 assert matches,'Exact-source Yay fixture required'
 evidence,fixture=max(matches,key=lambda pair:pair[0].stat().st_mtime)
 profile=(ROOT.parents[2]/'yay').resolve();assert profile.parent==ROOT.parents[2].resolve() and profile.name=='yay'
 folder=profile/'mods';planpath=OUT/'YAY_DELIVERY_PLAN.json'
 if args.prepare:
  before=inventory(folder);own=[n for n in before if n.startswith('arcane_horizons_equipment_and_grimoires-')];assert len(own)==1 and own[0]!=source.name
  write(planpath,dict(version=candidate['version'],source_sha256=current,inventory=before,previous=own[0]));print('Prepared Yay-only storage polish; compatibility mirrors unchanged.');return
 assert args.apply
 plan=read(planpath);assert plan['source_sha256']==current and plan['inventory']==inventory(folder)
 previous=folder/plan['previous'];backup=profile/'arcane-horizons-pack-backups'/('storage-polish-5.6.240-beta-'+str(time.time_ns()));backup.mkdir(parents=True)
 saved=backup/(previous.name+'.disabled');shutil.copy2(previous,saved);assert sha(saved)==plan['inventory'][previous.name]
 metadata=profile/'ARCANE_HORIZONS_BUILD.json';metadata_before=metadata.read_bytes() if metadata.exists() else None
 if metadata_before is not None:(backup/metadata.name).write_bytes(metadata_before)
 destination=folder/source.name;stage=folder/(source.name+'.installing');assert not destination.exists() and not stage.exists()
 try:
  shutil.copy2(source,stage);assert sha(stage)==artifact['sha256'];stage.replace(destination);previous.unlink()
  expected=dict(plan['inventory']);expected.pop(previous.name);expected[source.name]=artifact['sha256'];assert inventory(folder)==expected
  receipt=dict(version=candidate['version'],source_sha256=current,profile='yay',artifact_sha256=artifact['sha256'],installed=True,backup=str(backup),native_fixture=str(evidence.relative_to(ROOT)),headless_tests=118,protocol=101,foreign_inventory_unchanged=True,compatibility_mirrors='unchanged; deferred by user',client_visual_gameplay_multiplayer='pending')
  write(metadata,receipt)
 except Exception:
  if destination.exists() and sha(destination)==artifact['sha256']:destination.unlink()
  if stage.exists():stage.unlink()
  shutil.copy2(saved,previous)
  if metadata_before is not None:metadata.write_bytes(metadata_before)
  elif metadata.exists():metadata.unlink()
  raise
 write(OUT/'YAY_DELIVERY.json',receipt);write(OUT/'ACCEPTANCE.json',receipt)
 candidate.update(installed=True,installed_profiles=['yay']);write(OUT/'YAY_CANDIDATE.json',candidate)
 targetpath=ROOT/'build/yay-target/TARGET.json';target=read(targetpath);write(OUT/'PREVIOUS_YAY_TARGET.json',target)
 target.update(installed_version=candidate['version'],source_sha256=current,native_fixture=str(evidence.relative_to(ROOT)),native_tests_passed=118,native_fixture_passed=True,acceptance_receipt='build/storage-polish-240/YAY_DELIVERY.json',scope='December main-target storage polish. Compatibility mirrors deferred by user; current client acceptance pending.');write(targetpath,target)
 broadpath=ROOT/'build/native-port-candidates.json';broad=read(broadpath)
 broad.update(installed=False,installed_profiles=[n for n in broad.get('installed_profiles',[]) if n!='yay'],scope='Previous broad compatibility reference; Yay uses user-directed 240 storage polish.',yay_current_delivery='build/storage-polish-240/YAY_DELIVERY.json');write(broadpath,broad)
 guide=ROOT/'docs/testing/STORAGE_POLISH_5.6.240.md'
 text=guide.read_text(encoding="utf-8");text+='\n## December main-target delivery\n\n5.6.240-beta is installed in Yay only, with a verified backup and unchanged foreign mod inventory. Its exact Forge 47.4.10 / Iron 3.15.6 fixture passed 118 checks. Earlier mirror results are historical evidence, not certification of this release across all six packs. The broader compatibility sweep remains deferred; this release adds the separate previous-school gameplay key. Live GUI/JEI and multiplayer acceptance remain pending.\n';guide.write_text(text,encoding='utf-8')
 primary=ROOT/'docs/testing/PRIMARY_BUILD_AND_DISTRIBUTION.md';text=primary.read_text(encoding="utf-8");start=text.index('## Current state\n');end=text.index('### Previous compatibility baseline',start)
 current_state='''## Current state

December 1 user-directed December scope: **5.6.240-beta is installed in Yay**, the main gameplay target. Previous School now has a separate rebindable gameplay key (default left bracket). Existing G/Next School stays forward-only. Both directions target the exact carried/equipped book and synchronize the native casting page; reverse wraps from the first school to the last. Tooltips show both current keybindings. Storage consolidation and embedded workstations from 239 remain included. The exact Yay Forge 47.4.10 / Iron 3.15.6 fixture passed 118 checks. Release scope comparison checks for unrelated code and resource changes. Protocol is 101; archive schema 5 migrates existing schemas 1 through 4 without changing stored entry identities. Saved processing schema is unchanged.

Magic Test and the six compatibility mirrors retain 5.6.228-dev as prior references. Their broader compatibility sweep is deferred; this release adds the separate previous-school gameplay key. This remains one shared codebase. Current client appearance, full installed-pack gameplay and multiplayer are pending. See `STORAGE_POLISH_5.6.240.md` and `build/storage-polish-240/ACCEPTANCE.json`.

'''
 primary.write_text(text[:start]+current_state+text[end:],encoding='utf-8')
 browser=read(OUT/'BROWSER_API_CHECKS.json');assert len(browser['optional_api_checks'])==3
 payload={source.name:source.read_bytes(),guide.name:guide.read_bytes(),'ACCEPTANCE.json':json.dumps(receipt,indent=2).encode(),'RELEASE_SCOPE.json':(OUT/'RELEASE_SCOPE.json').read_bytes(),'YAY_FIXTURE.json':evidence.read_bytes()}
 payload['BROWSER_API_CHECKS.json']=(OUT/'BROWSER_API_CHECKS.json').read_bytes();payload['YAY_INVENTORY_REVIEW.json']=(OUT/'YAY_INVENTORY_REVIEW.json').read_bytes()
 bundle=ROOT/'build/tester-handoff/5.6.240-beta/Arcane-Horizons-5.6.240-beta-Yay-storage.zip';bundle.parent.mkdir(parents=True,exist_ok=True)
 with zipfile.ZipFile(bundle,'w',zipfile.ZIP_DEFLATED) as z:
  for name,data in payload.items():z.writestr(name,data)
 with zipfile.ZipFile(bundle) as z:assert z.testzip() is None
 write(OUT/'TESTER_BUNDLE.json',dict(bundle=str(bundle.relative_to(ROOT)),sha256=sha(bundle),profile='yay',version=candidate['version']))
 print(json.dumps(dict(**receipt,tester_bundle=str(bundle.relative_to(ROOT))),indent=2))
if __name__=='__main__':main()
