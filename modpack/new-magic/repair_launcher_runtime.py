"""Repair one stopped CurseForge profile and its matching persisted agent-cache record."""
import argparse,csv,datetime,hashlib,json,os,subprocess
from pathlib import Path

def sha(raw):return hashlib.sha256(raw).hexdigest()

def require_launcher_closed():
 if os.name!='nt':return
 result=subprocess.run(['tasklist','/FO','CSV','/NH'],capture_output=True,text=True,errors='replace',check=True)
 active=[row[0] for row in csv.reader(result.stdout.splitlines()) if row and 'curseforge' in row[0].lower()]
 if active:raise RuntimeError('Close CurseForge completely before repairing its profile cache: '+', '.join(sorted(set(active))))

def patch_agent_cache(raw,guid,profile,loader):
 """Preserve all bytes outside the one matched profile record; reject ambiguity."""
 bom=b'\xef\xbb\xbf' if raw.startswith(b'\xef\xbb\xbf') else b''
 text=raw[len(bom):].decode('utf8');decoder=json.JSONDecoder();cursor=0
 while cursor<len(text) and text[cursor].isspace():cursor+=1
 if cursor>=len(text) or text[cursor]!='[':raise ValueError('Unsupported CurseForge cache schema; expected profile array')
 cursor+=1;matches=[];count=0
 while True:
  while cursor<len(text) and text[cursor].isspace():cursor+=1
  if cursor>=len(text):raise ValueError('Truncated agent cache')
  if text[cursor]==']':break
  start=cursor;entry,end=decoder.raw_decode(text,cursor);count+=1
  if not isinstance(entry,dict):raise ValueError('Unsupported agent profile entry')
  if str(entry.get('guid','')).lower()==str(guid).lower():
   if Path(entry.get('installPath','')).resolve()!=Path(profile).resolve():raise ValueError('Cached profile path does not match requested profile')
   replacement=dict(entry,baseModLoader=loader)
   assert {k:v for k,v in entry.items() if k!='baseModLoader'}=={k:v for k,v in replacement.items() if k!='baseModLoader'}
   matches.append((start,end,json.dumps(replacement,separators=(',',':'),ensure_ascii=False),entry['baseModLoader'].get('forgeVersion')))
  cursor=end
  while cursor<len(text) and text[cursor].isspace():cursor+=1
  if cursor<len(text) and text[cursor]==',':cursor+=1
  elif cursor<len(text) and text[cursor]==']':continue
  else:raise ValueError('Invalid agent cache array separator')
 if len(matches)!=1:raise ValueError('Expected exactly one cached profile GUID; found '+str(len(matches)))
 start,end,replacement,previous=matches[0]
 updated=bom+(text[:start]+replacement+text[end:]).encode('utf8')
 return updated,dict(cache_profiles=count,other_cache_records_unchanged=count-1,before_cache_forge=previous,cache_target_non_loader_fields_preserved=True,other_cache_record_bytes_preserved=True)

def atomic_write(path,raw):
 pending=path.with_name(path.name+'.forge-repair.pending')
 if pending.exists():raise RuntimeError('Pending repair file already exists; inspect it before retrying')
 try:
  with pending.open('wb') as f:f.write(raw);f.flush();os.fsync(f.fileno())
  os.replace(pending,path)
 finally:
  if pending.exists():pending.unlink()

def validate_loader(loader,install,forge,minecraft):
 assert loader['forgeVersion']==forge and loader['minecraftVersion']==minecraft and loader['name']=='forge-'+forge
 encoded=json.loads(loader['versionJson']);installed_path=install/'versions'/('forge-'+forge)/('forge-'+forge+'.json')
 installed=json.loads(installed_path.read_text())
 for version in [encoded,installed]:
  assert version['id']=='forge-'+forge
  args=version['arguments']['game'];assert args[args.index('--fml.forgeVersion')+1]==forge and args[args.index('--fml.mcVersion')+1]==minecraft
 installer=json.loads(loader['installProfileJson']);assert installer['minecraft']==minecraft and forge in installer['version']
 required=[]
 for library in installed['libraries']:
  artifact=library.get('downloads',{}).get('artifact',{})
  if artifact.get('path'):
   path=(install/'libraries'/artifact['path']).resolve();assert path.is_relative_to((install/'libraries').resolve()) and path.is_file(),str(path)
   required.append(path)
 return dict(installed_launcher_version_validated=True,installed_forge_library_files=len(required))

def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--profile',type=Path,required=True);p.add_argument('--agent-cache',type=Path,required=True);p.add_argument('--loader-json',type=Path,required=True);p.add_argument('--install',type=Path,required=True);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
 require_launcher_closed();profile=a.profile.resolve();cache=a.agent_cache.resolve();metadata=profile/'minecraftinstance.json';lock=json.loads((profile/'pack.lock.json').read_text());loader=json.loads(a.loader_json.read_text())
 runtime=validate_loader(loader,a.install.resolve(),lock['forge'],lock['minecraft'])
 originals={metadata:metadata.read_bytes(),cache:cache.read_bytes()};state=json.loads(originals[metadata].decode('utf-8-sig'));assert state['gameVersion']==lock['minecraft']
 for path in originals:
  if path.with_name(path.name+'.forge-repair.pending').exists():raise RuntimeError('Inspect pending launcher repair files before changing either record')
 guid=state['guid'];before=state['baseModLoader']['forgeVersion'];state['baseModLoader']=loader
 new_metadata=(json.dumps(state,indent=2)+'\n').encode('utf8');new_cache,details=patch_agent_cache(originals[cache],guid,profile,loader)
 expected={r['filename']:r['sha512'] for r in lock['mods']}
 def inventory():return {f.name:hashlib.sha512(f.read_bytes()).hexdigest() for f in (profile/'mods').glob('*.jar')}
 assert inventory()==expected,'Installed mods differ from current pack lock'
 backup=(profile/'pack-backups'/('launcher-runtime-'+datetime.datetime.now().strftime('%Y%m%d-%H%M%S'))).resolve();assert backup.is_relative_to(profile);backup.mkdir(parents=True,exist_ok=False)
 (backup/'minecraftinstance.json').write_bytes(originals[metadata]);(backup/'curseforge-agent-MinecraftGameInstance.json').write_bytes(originals[cache])
 require_launcher_closed();assert all(path.read_bytes()==raw for path,raw in originals.items()),'Launcher state changed during preparation'
 changed=[]
 try:
  for path,raw in [(metadata,new_metadata),(cache,new_cache)]:changed.append(path);atomic_write(path,raw)
  assert json.loads(metadata.read_text())['baseModLoader']==loader
  entries=json.loads(cache.read_text(encoding='utf-8-sig'));selected=[r for r in entries if str(r.get('guid','')).lower()==str(guid).lower()];assert len(selected)==1 and selected[0]['baseModLoader']==loader
  assert inventory()==expected
 except Exception:
  for path in reversed(changed):
   if path.read_bytes()!=originals[path]:atomic_write(path,originals[path])
  raise
 receipt=dict(profile=profile.name,forge=lock['forge'],minecraft=lock['minecraft'],before_profile_forge=before,**details,**runtime,after_profile_forge=loader['forgeVersion'],after_cache_forge=loader['forgeVersion'],installed_archives=len(expected),all_mod_hashes_unchanged=True,player_saves_configs_controls_untouched=True,curseforge_stopped_during_write=True,backup_directory=backup.relative_to(profile).as_posix(),launcher_reopen_acceptance='pending',profile_after_sha256=sha(new_metadata),cache_after_sha256=sha(new_cache))
 a.out.parent.mkdir(parents=True,exist_ok=True);a.out.write_text(json.dumps(receipt,indent=2)+'\n');print(json.dumps(receipt,indent=2))

if __name__=='__main__':main()
