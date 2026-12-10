from pathlib import Path
import hashlib,json,shutil,subprocess
ROOT=Path(__file__).resolve().parents[1];BASE=Path(r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Instances').resolve();OUT=ROOT/'build/client-crash-repair-2026-11-10'
def sha(p):
 with p.open('rb') as f:return hashlib.file_digest(f,'sha256').hexdigest()
def closed():
 r=subprocess.run(['powershell','-NoProfile','-Command',"if (Get-Process -Name CurseForge -ErrorAction SilentlyContinue) { exit 1 }"],capture_output=True)
 assert r.returncode==0,'CurseForge reopened; stopped before mutation'
def main():
 rows=json.loads((OUT/'PLAN.json').read_text());results=[];closed()
 for row in rows:
  closed();profile=(BASE/row['profile']).resolve();assert profile.parent==BASE
  backup=profile/'arcane-horizons-pack-backups/client-crash-repair-2026-11-10';backup.mkdir(parents=True,exist_ok=True)
  meta=profile/'minecraftinstance.json';manifest=profile/'ARCANE_HORIZONS_TEST_PACK.json'
  for src in [meta,manifest]:
   assert not (backup/src.name).exists(),'Repair already applied: '+str(backup)
   shutil.copy2(src,backup/src.name)
  for log in ['stdout-logs.txt','latest.log']:
   src=profile/'logs'/log
   if src.is_file():shutil.copy2(src,backup/log)
  for item in row['quarantine']:
   src=profile/'mods'/item['name'];dest=backup/(item['name']+'.disabled')
   assert sha(src)==item['sha256'];shutil.copy2(src,dest);assert sha(dest)==item['sha256'];src.unlink()
  d=json.loads(meta.read_text(encoding='utf-8-sig'));d['baseModLoader']=row['loader'];d['isMemoryOverride']=True;d['allocatedMemory']=10240 if row['profile'] in ['magic play test','magic play test 2'] else 8192;d['cachedScans']=[]
  stage=profile/'minecraftinstance.json.ah-crash-repair';stage.write_text(json.dumps(d,indent=2)+'\n',encoding='utf-8');stage.replace(meta)
  m=json.loads(manifest.read_text());m['configured_forge']=row['forge'];m['loader_assignment_pending']=False;m['full_pack_acceptance']='pending repaired client startup';m['files']=[dict(name=f.name,sha256=sha(f)) for f in sorted((profile/'mods').glob('*.jar'))];m['crash_repair_quarantine']=row['quarantine'];manifest.write_text(json.dumps(m,indent=2)+'\n')
  assert json.loads(meta.read_text())['baseModLoader']['forgeVersion']==row['forge'];closed()
  result=dict(profile=row['profile'],forge=row['forge'],jars=len(m['files']),quarantined=[f['name'] for f in row['quarantine']],backup=str(backup));results.append(result);print(json.dumps(result),flush=True)
  (OUT/'APPLIED.json').write_text(json.dumps(results,indent=2)+'\n')
if __name__=='__main__':main()
