from pathlib import Path
import json,hashlib,shutil,time
from run_compatibility_profile import ROOT,source_hash

def sha(p):
 with p.open('rb') as stream:return hashlib.file_digest(stream,'sha256').hexdigest()
def inventory(folder):return {p.name:sha(p) for p in folder.glob('*.jar')}
def main():
 out=ROOT/'build/release-5.0.1/workspace-check';proof=json.loads((out/'CLOCKWORK_ACCEPTANCE.json').read_text(encoding='utf-8'));profile=Path(proof['target']).resolve()
 assert profile.parent==ROOT.parents[2].resolve() and profile.name=='1.20.1 Clockwork Server SMP  edit'
 assert proof['source_sha256']==source_hash() and not proof['declared_conflicts']
 source=ROOT/'Arcane Horizons - Release - 5.0.1/arcane_horizons_equipment_and_grimoires-5.0.1.jar';assert sha(source)==proof['artifact_sha256']
 mods=profile/'mods';before=inventory(mods);own=[n for n in before if n.startswith('arcane_horizons_equipment_and_grimoires-')];assert len(own)==1
 old=mods/own[0];target=mods/source.name
 if old==target:assert sha(target)==proof['artifact_sha256'];print('Verified existing 5.0.1');return
 assert old.name=='arcane_horizons_equipment_and_grimoires-5.0.0.jar' and before[old.name]=='61b2bb8c0f978aeb0735b6dd1deef2ed9f5eb1003faabb5f312cd39290bc87ae'
 backup=profile/'arcane-horizons-pack-backups'/('recipe-5.0.1-'+str(time.time_ns()));backup.mkdir(parents=True,exist_ok=False);saved=backup/(old.name+'.disabled');shutil.copy2(old,saved);assert sha(saved)==before[old.name]
 stage=mods/(source.name+'.installing');assert not stage.exists() and not target.exists()
 try:
  shutil.copy2(source,stage);assert sha(stage)==proof['artifact_sha256'];stage.replace(target);old.unlink()
  expected=dict(before);expected.pop(old.name);expected[target.name]=proof['artifact_sha256'];assert inventory(mods)==expected
 except Exception:
  if target.exists() and sha(target)==proof['artifact_sha256']:target.unlink()
  if stage.exists():stage.unlink()
  if not old.exists():shutil.copy2(saved,old)
  raise
 receipt=dict(version='5.0.1',profile=profile.name,jar=str(target),sha256=sha(target),source_sha256=source_hash(),backup=str(saved),foreign_inventory_unchanged=True,all_150_top_level_jars_preserved_except_own_version=True,live_client_multiplayer='pending')
 (out/'CLOCKWORK_DELIVERY.json').write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf-8')
 print(json.dumps(receipt,indent=2))
if __name__=='__main__':main()
