"""Assemble the initial owner pack from verified local originals and official Modrinth releases.
Writes only the staging directory and lock file; installation is a separate guarded step.
"""
from __future__ import annotations
import argparse,hashlib,json,shutil,time,tomllib,urllib.request,urllib.parse,urllib.error,zipfile
from pathlib import Path

LOCAL = [
 ('irons_spellbooks-1.20.1-3.15.6.jar','magic'),('irons_lib-1.20.1-1.0.2.jar','library'),
 ('curios-forge-5.14.1+1.20.1.jar','library'),('geckolib-forge-1.20.1-4.8.4.jar','library'),
 ('caelus-forge-3.2.0+1.20.1.jar','library'),('player-animation-lib-forge-1.0.2-rc1+1.20.jar','library'),
 ('wind_spellbooks-1.20.1-1.0.3.jar','iron-addon'),('sarps_spells-0.0.2-beta.jar','iron-addon'),
 ('spells_gone_wrong-1.20.1-2.0.2.jar','iron-addon'),('JinxedLib-forge-1.20.1-1.0.3.jar','library'),
 ('Frozen_Dominion_Spells-forge-1.20.1-1.0.4.jar','iron-addon'),
 ('FarmersDelight-1.20.1-1.3.4.jar','farming'),('BiomesOPlenty-forge-1.20.1-19.0.0.96.jar','world'),
 ('TerraBlender-forge-1.20.1-3.0.1.10.jar','library'),('GlitchCore-forge-1.20.1-0.0.1.1.jar','library'),
 ('mowziesmobs-1.8.2.jar','encounters'),('supplementaries-1.20-3.1.43-forge.jar','building'),
 ('moonlight-1.20-2.16.34-forge.jar','library'),('smallships-forge-1.20.1-2.0.0-b1.4.jar','exploration'),
 ('sophisticatedbackpacks-1.20.1-3.24.27.1580.jar','inventory'),('sophisticatedcore-1.20.1-1.3.8.1524.jar','library'),
 ('Patchouli-1.20.1-84.1-FORGE.jar','library'),('architectury-9.2.14-forge.jar','library'),
 ('cloth-config-11.1.136-forge.jar','library'),('expandability-9.0.4.jar','library'),
 ('artifacts-forge-9.5.19.jar','exploration'),('appleskin-forge-mc1.20.1-2.5.1.jar','interface'),
 ('MouseTweaks-forge-mc1.20.1-2.25.1.jar','interface'),('embeddium-0.3.31+mc1.20.1.jar','client-performance'),
 ('modernfix-forge-5.26.2+mc1.20.1.jar','performance')]
REMOTE=[('jei','interface'),('jade','interface'),('waystones','exploration'),('balm','library'),
 ('guard-villagers','villages'),('lootr','exploration'),('ferrite-core','performance'),
 ('entityculling','client-performance'),('clumps','performance'),('controlling','interface'),
 ('searchables','library'),('xaeros-minimap','interface'),('xaeros-world-map','interface'),
 ('yungs-api','library'),('yungs-better-dungeons','structures'),('yungs-better-strongholds','structures'),
 ('yungs-better-mineshafts','structures'),('yungs-better-desert-temples','structures'),
 ('yungs-better-witch-huts','structures'),('towns-and-towers','villages'),
 ('handcrafted','building'),('macaws-roofs','building'),('macaws-bridges','building'),('corpse','recovery')]
CLIENT_ONLY={'embeddium','entityculling','xaerominimap','xaeroworldmap','controlling','searchables','jei','appleskin','mousetweaks'}

class Builder:
 def __init__(self,refs,out):
  self.refs=refs;self.out=out;self.mods=out/'mods';self.mods.mkdir(parents=True,exist_ok=True)
  self.records=[];self.ids={};self.projects=set();self.deferred=[];self.catalog={}
  checkpoint=out/'pack.lock.json'
  if checkpoint.exists():
   state=json.loads(checkpoint.read_text(encoding='utf8'));self.records=state['mods'];self.deferred=state.get('deferred',[])
   for record in self.records:
    if hashlib.sha512((self.mods/record['filename']).read_bytes()).hexdigest()!=record['sha512']:raise ValueError('Staging checkpoint mismatch')
    for mod in record['mods']:self.ids[mod['modId']]=record
    if record['source']=='modrinth':self.projects.add(record['project_id'])
  for ref in refs:
   data=json.loads((ref/'minecraftinstance.json').read_text(encoding='utf-8-sig'))
   for entry in data.get('installedAddons',[]):
    self.catalog.setdefault(entry.get('fileNameOnDisk',''),[]).append((ref,entry))
 def request(self,url):
  if not url.startswith('https://'):raise ValueError('HTTPS required')
  req=urllib.request.Request(url,headers={'User-Agent':'blueeyespark/new-magic-pack-foundation/0.1 (owner local build)'})
  for attempt in range(3):
   try:
    with urllib.request.urlopen(req,timeout=60) as stream:return stream.read()
   except Exception:
    if attempt==2:raise
    time.sleep(attempt+1)
 def api(self,path):return json.loads(self.request('https://api.modrinth.com/v2/'+path))
 def add(self,raw,filename,category,source):
  if Path(filename).name!=filename or not filename.endswith('.jar'):raise ValueError('Invalid archive filename')
  with zipfile.ZipFile(__import__('io').BytesIO(raw)) as z:
   meta=tomllib.loads(z.read('META-INF/mods.toml').decode('utf-8-sig')) if 'META-INF/mods.toml' in z.namelist() else {}
   mods=meta.get('mods',[]);manifest=z.read('META-INF/MANIFEST.MF').decode('utf8',errors='replace') if 'META-INF/MANIFEST.MF' in z.namelist() else ''
   for m in mods:
    if m.get('version')=='${file.jarVersion}':m['version']=next((line.split(': ',1)[1] for line in manifest.splitlines() if line.startswith('Implementation-Version: ')),m['version'])
  ids=[m['modId'] for m in mods]
  if any(i in self.ids for i in ids):return None
  record=dict(filename=filename,category=category,mods=[{k:m.get(k) for k in ['modId','version','displayName']} for m in mods],
   sha1=hashlib.sha1(raw).hexdigest(),sha512=hashlib.sha512(raw).hexdigest(),sha256=hashlib.sha256(raw).hexdigest(),size=len(raw),
   client='required',server='unsupported' if any(i in CLIENT_ONLY for i in ids) else 'required',**source)
  (self.mods/filename).write_bytes(raw);self.records.append(record)
  for i in ids:self.ids[i]=record
  self.checkpoint();print('STAGED',filename,flush=True);return record
 def local(self,filename,category):
  options=self.catalog.get(filename,[])
  if not options:
   path=next((ref/'mods'/filename for ref in self.refs if (ref/'mods'/filename).exists()),None)
   if path is not None:
    raw=path.read_bytes();digest=hashlib.sha1(raw).hexdigest()
    try:
     version=self.api('version_file/'+digest+'?algorithm=sha1')
     file=next(f for f in version['files'] if f['hashes'].get('sha1')==digest)
     if 'forge' not in version['loaders'] or '1.20.1' not in version['game_versions']:raise ValueError('Original version targets another loader/game')
     return self.add(raw,filename,category,dict(source='modrinth',project_id=version['project_id'],version_id=version['id'],project_url='https://modrinth.com/mod/'+version['project_id'],downloads=[file['url']],version_type=version['version_type'],official_hash_verified=True))
    except urllib.error.HTTPError as error:
     if error.code!=404:raise
   fallback={'BiomesOPlenty-forge-1.20.1-19.0.0.96.jar':'biomes-o-plenty','GlitchCore-forge-1.20.1-0.0.1.1.jar':'glitchcore'}
   if filename in fallback:return self.remote(fallback[filename],category)
   raise RuntimeError('Official provenance missing: '+filename)
  for ref,entry in options:
   installed=entry['installedFile'];sha1=next((h['value'].zfill(40) for h in installed.get('hashes',[]) if h['type']==1),None)
   if not sha1:continue
   path=ref/'mods'/filename;raw=path.read_bytes() if path.is_file() else b''
   if hashlib.sha1(raw).hexdigest()!=sha1:
    print('FETCH ORIGINAL',filename,flush=True);raw=self.request(installed['downloadUrl'])
   if hashlib.sha1(raw).hexdigest()!=sha1:raise ValueError('Official SHA-1 mismatch: '+filename)
   return self.add(raw,filename,category,dict(source='curseforge',project_id=entry['addonID'],file_id=installed['id'],
    project_url=entry.get('webSiteURL'),downloads=[installed['downloadUrl']],official_hash_verified=True))
  raise RuntimeError('No verified official input: '+filename)
 def remote(self,project,category='library',version_id=None):
  key=project or version_id
  if key in self.projects:return
  version=self.api('version/'+version_id) if version_id else None
  if version is None:
   detail=self.api('project/'+project);project=detail['id']
   if project in self.projects:return
   versions=self.api('project/'+project+'/version?'+urllib.parse.urlencode({'loaders':'["forge"]','game_versions':'["1.20.1"]'}))
   versions=[v for v in versions if v['version_type']=='release' or (key=='jei' and v['version_number']=='15.20.0.129')]
   # Keep the established API generation used by the shared mod and backpack integration.
   if key=='jei':versions=[v for v in versions if v['version_number'].startswith('15.20.')]
   if not versions:raise ValueError('No stable Forge 1.20.1 release for '+key)
   version=versions[0]
  if 'forge' not in version['loaders'] or '1.20.1' not in version['game_versions']:raise ValueError('Dependency targets another loader/game: '+key)
  self.projects.update([key,version['project_id']])
  files=[f for f in version['files'] if f['filename'].endswith('.jar')]
  file=next((f for f in files if f.get('primary')),files[0]);raw=self.request(file['url'])
  for algorithm,digest in file['hashes'].items():
   if hashlib.new(algorithm,raw).hexdigest()!=digest:raise ValueError('Download hash mismatch')
  record=self.add(raw,file['filename'],category,dict(source='modrinth',project_id=version['project_id'],version_id=version['id'],
   project_url='https://modrinth.com/mod/'+version['project_id'],downloads=[file['url']],version_type=version['version_type'],official_hash_verified=True))
  if record is None:return
  for dep in version['dependencies']:
   if dep['dependency_type']=='required':self.remote(dep.get('project_id'),version_id=dep.get('version_id'))
 def checkpoint(self):
  self.deferred=list({(x['project'],x['reason']):x for x in self.deferred}.values())
  lock=dict(name='New Magic Mod Pack',version='0.1.0-foundation',minecraft='1.20.1',forge='47.4.10',
   iron='1.20.1-3.15.6',theme='Medieval fantasy; Iron Spells is the primary magic system',mods=self.records,deferred=self.deferred)
  (self.out/'pack.lock.json').write_text(json.dumps(lock,indent=2)+'\n',encoding='utf8')

def main():
 ap=argparse.ArgumentParser();ap.add_argument('--reference',type=Path,action='append',required=True);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--own-jar',type=Path,required=True);args=ap.parse_args()
 b=Builder(args.reference,args.out)
 # Existing staged entries are checksum-verified checkpoints, never untracked inputs.
 if {p.name for p in b.mods.glob('*.jar')}!={r['filename'] for r in b.records}:raise RuntimeError('Untracked staging archive')
 for filename,category in LOCAL:
  if any(r['filename']==filename for r in b.records):continue
  try:b.local(filename,category)
  except Exception as e:
   if category in ['magic','library']:raise
   b.deferred.append(dict(project=filename,reason=str(e)));print('DEFER',filename,str(e),flush=True)
 for project,category in REMOTE:
  try:b.remote(project,category)
  except Exception as e:b.deferred.append(dict(project=project,reason=str(e)));print('DEFER',project,str(e),flush=True)
 own=args.own_jar.read_bytes();assert hashlib.sha256(own).hexdigest()=='1e58c6a60fdd9e95320d777697901d66cbde1ae57850c554f37c113638560595'
 b.add(own,args.own_jar.name,'arcane-horizons',dict(source='owner-development',project_url='https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/pull/7',downloads=[],official_hash_verified=True))
 b.deferred.extend([dict(project='Magic from the East 1.1.3 / Tempest Almanac 0.21.5',reason='Declared Iron dependency requires 3.16; preserve initial tested 3.15.6 target'),dict(project='Large competing magic/industrial systems and broad addon sweep',reason='Future curation; Iron remains the central progression system'),dict(project="Farmer's Spell 1.0.7",reason='Deferred: original lava_chicken recipe references a missing own item')]);b.checkpoint()
 print(json.dumps(dict(staged=len(b.records),deferred=b.deferred)),flush=True)
if __name__=='__main__':main()
