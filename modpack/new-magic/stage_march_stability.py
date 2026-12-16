import sys,json,pathlib,shutil,hashlib,argparse
sys.path.insert(0,'modpack/new-magic')
from assemble_foundation import Builder
parser=argparse.ArgumentParser();parser.add_argument('--profile',type=pathlib.Path,required=True);parser.add_argument('--out',type=pathlib.Path,required=True);parser.add_argument('--baseline',type=pathlib.Path,required=True);args=parser.parse_args()
root=args.out;assert root.resolve().is_relative_to(pathlib.Path('build').resolve());root.mkdir(parents=True,exist_ok=True)
profile=args.profile
base=json.loads(args.baseline.read_text())
retire={'alshanex_familiars-1.20.1_v4.1.0.jar','familiarslib-1.20.1-1.9.jar','somakespells-1.0.9-1.20.1.jar','hyper_n_hieis_shenanigans-forge-1.20.1-1.0.1.jar'}
if not (root/'pack.lock.json').exists():
 kept=[]
 for record in base['mods']:
  if record['filename'] in retire or record['source']=='owner-development':continue
  f=profile/'mods'/record['filename'];assert hashlib.sha512(f.read_bytes()).hexdigest()==record['sha512'],f.name
  (root/'mods').mkdir(exist_ok=True);shutil.copy2(f,root/'mods'/f.name);kept.append(record)
 initial=dict(base,mods=kept);(root/'pack.lock.json').write_text(json.dumps(initial,indent=2))
# Rehydrate evicted workspace cache only from checksum-matching installed bytes.
checkpoint=root/'pack.lock.json'
if checkpoint.exists():
 for record in json.loads(checkpoint.read_text())['mods']:
  destination=root/'mods'/record['filename']
  if not destination.exists():
   source=profile/'mods'/record['filename'];assert hashlib.sha512(source.read_bytes()).hexdigest()==record['sha512']
   destination.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(source,destination)
b=Builder([profile],root)
known={r['filename'] for r in b.records}
for f in sorted((profile/'mods').glob('*.jar')):
 if f.name in known or f.name in retire or f.name.startswith('arcane_horizons_'):continue
 if f.name=='familiarslib-1.20.1-1.11.jar':
  raw=b.request('https://edge.forgecdn.net/files/9762/521/'+f.name);assert raw==f.read_bytes(),'FamiliarsLib official mismatch'
  b.add(raw,f.name,'library',dict(source='curseforge',project_id=1316458,file_id=9762521,project_url='https://www.curseforge.com/minecraft/mc-mods/familiarslib/files/9762521',downloads=['https://edge.forgecdn.net/files/9762/521/'+f.name],official_hash_verified=True))
 else:b.local(f.name,'owner-added')
b.remote('babel-core','library',version_id='ViFuKzgF')
lock=json.loads((root/'pack.lock.json').read_text());lock.update({k:v for k,v in base.items() if k!='mods'});lock['version']='0.9.0-march-stability';(root/'pack.lock.json').write_text(json.dumps(lock,indent=2)+'\n')
print('STAGED',len(lock['mods']),'archives; owner jar must match the current verified build')
