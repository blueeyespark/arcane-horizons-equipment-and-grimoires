"""Apply checksum-locked additions and explicitly named, backed-up retirements."""
from pathlib import Path
import argparse,datetime,hashlib,json,shutil,zipfile
from install_locked_pack import KEYS

def digest(path):return hashlib.sha512(path.read_bytes()).hexdigest()

def main():
 p=argparse.ArgumentParser();p.add_argument('--target',type=Path,required=True);p.add_argument('--staging',type=Path,required=True);p.add_argument('--previous-lock',type=Path,required=True);p.add_argument('--lock',type=Path,required=True);p.add_argument('--export',type=Path,required=True);p.add_argument('--retire',action='append',default=[],help='Exact incompatible archive name to move into the profile backup; must match the entire lock removal set');p.add_argument('--overrides',type=Path);p.add_argument('--guide',type=Path,help='Guide for this exact expansion; defaults to the original player guide');p.add_argument('--replace-default-sha512',help='Explicit previous pack-authored default hash; never permits replacement of an unrecognized custom file');a=p.parse_args()
 target=a.target.resolve();mods=(target/'mods').resolve();assert mods.parent==target
 old=json.loads(a.previous_lock.read_text(encoding='utf8'));new=json.loads(a.lock.read_text(encoding='utf8'))
 guide=(a.guide or Path(__file__).with_name('PLAYER_GUIDE.md')).read_text(encoding='utf8')
 metadata=json.loads((target/'minecraftinstance.json').read_text(encoding='utf-8-sig'))
 assert metadata['gameVersion']==new['minecraft'] and metadata['baseModLoader']['forgeVersion']==new['forge']
 before={r['filename']:r['sha512'] for r in old['mods']};wanted={r['filename']:r['sha512'] for r in new['mods']}
 removed=before.keys()-wanted.keys();assert removed==set(a.retire),'Lock removals require exact explicit retirement names'
 assert len(wanted)==len(new['mods']) and all(wanted.get(k)==v for k,v in before.items() if k not in removed),'Expansion changes retained archives'
 assert {f.name:digest(f) for f in mods.glob('*.jar')}==before,'Profile differs from accepted prior lock'
 added=[r for r in new['mods'] if r['filename'] not in before]
 for r in new['mods']:
  name=r['filename'];assert Path(name).name==name and name.endswith('.jar')
  assert digest(a.staging/name)==r['sha512'],'Staging checksum mismatch'
  assert r['source']=='owner-development' or (r.get('official_hash_verified') and r.get('downloads')),'Export requires verified original provenance'
 # Only our optional server-rule default is deployable here. Never replace an
 # existing custom config, world serverconfig, provider file, or arbitrary path.
 authored=[];authored_previous={}
 if a.overrides:
  root=a.overrides.resolve()
  for source in root.rglob('*'):
   if not source.is_file():continue
   assert source.resolve().is_relative_to(root)
   relative=source.relative_to(root)
   assert relative.as_posix()=='defaultconfigs/school_equipment_complements-medieval-server.toml'
   destination=(target/relative).resolve();assert destination.is_relative_to(target)
   if destination.exists() and digest(destination)!=digest(source):
    assert a.replace_default_sha512 and digest(destination)==a.replace_default_sha512,'Existing custom default config differs; preserve it'
    authored_previous[relative.as_posix()]=destination.read_bytes()
   authored.append((source,destination,relative.as_posix(),digest(source)))
 backup=(target/'pack-backups'/('evening-'+datetime.datetime.now().strftime('%Y%m%d-%H%M%S'))).resolve();assert backup.is_relative_to(target);backup.mkdir(parents=True,exist_ok=False)
 for name in ['pack.lock.json','pack-installation-receipt.json','PACK_README.md','MEDIEVAL_EQUIPMENT_RULE.md','options.txt']:
  if (target/name).exists():shutil.copy2(target/name,backup/name)
 for relative,raw in authored_previous.items():
  saved=(backup/relative).resolve();assert saved.is_relative_to(backup);saved.parent.mkdir(parents=True,exist_ok=True);saved.write_bytes(raw)
 staged=[];installed=[];retired=[];authored_added=[];authored_replaced=[]
 try:
  for r in added:
   temp=mods/(r['filename']+'.pending');assert not temp.exists();shutil.copy2(a.staging/r['filename'],temp);staged.append(temp)
   assert digest(temp)==r['sha512']
  for name in sorted(removed):
   assert Path(name).name==name and name.endswith('.jar')
   original=(mods/name).resolve();saved=(backup/'retired-mods'/name).resolve()
   assert original.parent==mods and saved.is_relative_to(backup)
   saved.parent.mkdir(exist_ok=True);assert not saved.exists()
   original.rename(saved);retired.append((original,saved));assert digest(saved)==before[name]
  for r,temp in zip(added,staged):
   final=mods/r['filename'];assert not final.exists();temp.rename(final);installed.append(final)
  assert {f.name:digest(f) for f in mods.glob('*.jar')}==wanted
  for source,destination,relative,expected in authored:
   if not destination.exists():
    destination.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(source,destination);authored_added.append(destination)
   elif digest(destination)!=expected:
    assert relative in authored_previous and digest(destination)==a.replace_default_sha512,'Authored default changed during installation'
    authored_replaced.append((destination,relative));shutil.copy2(source,destination)
   assert digest(destination)==expected
  (target/'pack.lock.json').write_text(json.dumps(new,indent=2)+'\n',encoding='utf8')
 except Exception:
  for destination,relative in authored_replaced:shutil.copy2(backup/relative,destination)
  for destination in authored_added:destination.unlink()
  for f in installed:f.unlink()
  for f in staged:
   if f.exists():f.unlink()
  for original,saved in reversed(retired):
   assert not original.exists();saved.rename(original)
  if (backup/'pack.lock.json').exists():shutil.copy2(backup/'pack.lock.json',target/'pack.lock.json')
  raise
 (target/'PACK_README.md').write_text(guide,encoding='utf8')
 rule_guide=Path(__file__).with_name('MEDIEVAL_EQUIPMENT_RULE.md').read_text(encoding='utf8');(target/'MEDIEVAL_EQUIPMENT_RULE.md').write_text(rule_guide,encoding='utf8')
 receipt={'profile':target.name,'pack_version':new['version'],'minecraft':new['minecraft'],'forge':new['forge'],'iron':new['iron'],
  'previous_archives':len(before),'installed_mod_archives':len(wanted),'added_archives':len(added),'added_files':[r['filename'] for r in added],
  'previous_archive_hashes_unchanged':not removed,'retained_archive_hashes_unchanged':True,
  'retired_archives':len(removed),'retired_files':sorted(removed),'all_installed_hashes_match_lock':True,'player_saves_and_existing_world_configs_modified':False,'custom_controls_modified':False,
  'replaced_pack_authored_defaults':[relative for _,relative in authored_replaced],
  'authored_defaults':{relative:expected for _,_,relative,expected in authored},'existing_custom_configs_preserved':True,
  'backup_directory':backup.relative_to(target).as_posix(),'live_client_acceptance':'pending','pack_lock_sha256':hashlib.sha256(a.lock.read_bytes()).hexdigest()}
 (target/'pack-installation-receipt.json').write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf8')
 a.export.parent.mkdir(parents=True,exist_ok=True);index={'formatVersion':1,'game':'minecraft','versionId':new['version'],'name':new['name'],'summary':new['theme'],'dependencies':{'minecraft':new['minecraft'],'forge':new['forge']},'files':[]}
 with zipfile.ZipFile(a.export,'w',zipfile.ZIP_DEFLATED) as z:
  z.writestr('overrides/MEDIEVAL_EQUIPMENT_RULE.md',rule_guide)
  for source,_,relative,_ in authored:z.write(source,'overrides/'+relative)
  for r in new['mods']:
   if r['source']=='owner-development':z.write(a.staging/r['filename'],'overrides/mods/'+r['filename'])
   else:index['files'].append({'path':'mods/'+r['filename'],'hashes':{'sha1':r['sha1'],'sha512':r['sha512']},'env':{'client':r['client'],'server':r['server']},'downloads':r['downloads'],'fileSize':r['size']})
  z.writestr('modrinth.index.json',json.dumps(index,indent=2));z.writestr('overrides/PACK_README.md',guide);z.writestr('overrides/options.txt','\n'.join(k+':'+v for k,v in KEYS.items())+'\n')
 (a.export.parent/'EVENING_INSTALLATION.json').write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf8');print(json.dumps(receipt,indent=2));print('LOCAL_EXPORT',a.export)
if __name__=='__main__':main()
