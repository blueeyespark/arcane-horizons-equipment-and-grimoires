"""Install a fully locked foundation into an empty Forge profile and export a local .mrpack.
Never updates existing modpacks or edits third-party archives. Preserve the target's other files.
"""
from pathlib import Path
import argparse,datetime,hashlib,json,shutil,zipfile

KEYS={
 'key_key.school_equipment_complements.open_grimoire':'key.keyboard.h',
 'key_key.school_equipment_complements.open_storage':'key.keyboard.j',
 'key_key.school_equipment_complements.bind_book':'key.keyboard.g',
 'key_key.school_equipment_complements.cycle_page':'key.mouse.5',
 'key_key.school_equipment_complements.previous_page':'key.mouse.4'}

def main():
 p=argparse.ArgumentParser();p.add_argument('--staging',type=Path,required=True);p.add_argument('--lock',type=Path,required=True);p.add_argument('--target',type=Path,required=True);p.add_argument('--export',type=Path,required=True);a=p.parse_args()
 target=a.target.resolve();mods=(target/'mods').resolve();lock=json.loads(a.lock.read_text(encoding='utf8'))
 assert mods.parent==target and target.is_dir();mods.mkdir(exist_ok=True)
 if list(mods.glob('*.jar')):raise RuntimeError('Target mods folder is not empty; refuse to overwrite')
 metadata=json.loads((target/'minecraftinstance.json').read_text(encoding='utf-8-sig'))
 assert metadata['gameVersion']==lock['minecraft'] and metadata['baseModLoader']['forgeVersion']==lock['forge']
 assert len({r['filename'] for r in lock['mods']})==len(lock['mods'])
 for r in lock['mods']:
  if Path(r['filename']).name!=r['filename']:raise ValueError('Invalid archive name')
  if hashlib.sha512((a.staging/r['filename']).read_bytes()).hexdigest()!=r['sha512']:raise ValueError('Staging checksum differs from lock')
 backup=(target/'pack-backups'/('foundation-'+datetime.datetime.now().strftime('%Y%m%d-%H%M%S'))).resolve();assert backup.is_relative_to(target);backup.mkdir(parents=True,exist_ok=False)
 for name in ['minecraftinstance.json','options.txt']:
  if (target/name).exists():shutil.copy2(target/name,backup/name)
 copied=[]
 try:
  for r in lock['mods']:
   dest=mods/r['filename'];shutil.copy2(a.staging/r['filename'],dest);copied.append(dest)
   if hashlib.sha512(dest.read_bytes()).hexdigest()!=r['sha512']:raise RuntimeError('Installed checksum differs')
 except Exception:
  for dest in copied:dest.unlink()
  raise
 options=target/'options.txt';original=options.read_text(encoding='utf-8-sig') if options.exists() else ''
 lines=original.splitlines();existing={line.split(':',1)[0] for line in lines if ':' in line}
 defaults=[key+':'+value for key,value in KEYS.items() if key not in existing]
 options.write_text('\n'.join(lines+defaults)+'\n',encoding='utf8')
 (target/'pack.lock.json').write_text(json.dumps(lock,indent=2)+'\n',encoding='utf8')
 guide=Path(__file__).with_name('PLAYER_GUIDE.md').read_text(encoding='utf8');(target/'PACK_README.md').write_text(guide,encoding='utf8')
 installed={p.name:hashlib.sha512(p.read_bytes()).hexdigest() for p in mods.glob('*.jar')}
 assert installed=={r['filename']:r['sha512'] for r in lock['mods']}
 receipt={'profile':target.name,'pack_version':lock['version'],'minecraft':lock['minecraft'],'forge':lock['forge'],'iron':lock['iron'],
  'installed_mod_archives':len(installed),'all_installed_hashes_match_lock':True,'previous_mod_archives':0,'backup_directory':backup.relative_to(target).as_posix(),
  'existing_custom_keybindings_preserved':True,'new_defaults':dict(line.split(':',1) for line in defaults),'saves_modified':False,
  'live_client_acceptance':'pending','pack_lock_sha256':hashlib.sha256(a.lock.read_bytes()).hexdigest()}
 (target/'pack-installation-receipt.json').write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf8')
 a.export.parent.mkdir(parents=True,exist_ok=True)
 index={'formatVersion':1,'game':'minecraft','versionId':lock['version'],'name':lock['name'],'summary':lock['theme'],
  'dependencies':{'minecraft':lock['minecraft'],'forge':lock['forge']},'files':[]}
 with zipfile.ZipFile(a.export,'w',zipfile.ZIP_DEFLATED) as z:
  for r in lock['mods']:
   if r['source']=='owner-development':z.write(a.staging/r['filename'],'overrides/mods/'+r['filename'])
   else:
    if not r['downloads']:raise ValueError('Third-party archive has no official download URL')
    index['files'].append({'path':'mods/'+r['filename'],'hashes':{'sha1':r['sha1'],'sha512':r['sha512']},'env':{'client':r['client'],'server':r['server']},'downloads':r['downloads'],'fileSize':r['size']})
  z.writestr('modrinth.index.json',json.dumps(index,indent=2))
  z.writestr('overrides/PACK_README.md',guide)
  z.writestr('overrides/options.txt','\n'.join(k+':'+v for k,v in KEYS.items())+'\n')
 (a.export.parent/'INSTALLATION.json').write_text(json.dumps(receipt,indent=2)+'\n',encoding='utf8');print(json.dumps(receipt,indent=2));print('LOCAL_EXPORT',a.export)
if __name__=='__main__':main()
