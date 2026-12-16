"""Add one curated evening batch without changing accepted foundation archives."""
import argparse,json
from pathlib import Path
from assemble_foundation import Builder,CLIENT_ONLY

LOCAL=[('irons_spells_enchantments-1.0.6.jar','iron-addon'),

 ('spell_actionbar-1.1.7-forge-1.20.1.jar','interface')]
REMOTE=[('simply-swords','equipment'),('dungeon-crawl','structures'),
 ('yungs-better-nether-fortresses','structures'),('yungs-better-ocean-monuments','structures'),
 ('yungs-better-jungle-temples','structures'),('yungs-bridges','structures'),
 ('natures-compass','exploration'),('explorers-compass','exploration'),
 ('brewin-and-chewin','farming'),
 ('decorative-blocks','building'),('macaws-doors','building'),('macaws-windows','building'),
 ('macaws-fences-and-walls','building'),('amendments','building'),
 ('enchantment-descriptions','interface'),('travelers-titles','interface')]

def main():
 p=argparse.ArgumentParser();p.add_argument('--reference',type=Path,action='append',required=True);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
 CLIENT_ONLY.update(['enchdesc','travelerstitles'])
 before=json.loads((a.out/'pack.lock.json').read_text(encoding='utf8'))
 snapshot=a.out/'before-evening.lock.json'
 if not snapshot.exists():snapshot.write_text(json.dumps(before,indent=2)+'\n',encoding='utf8')
 b=Builder(a.reference,a.out)
 for filename,category in LOCAL:
  try:b.local(filename,category)
  except Exception as e:b.deferred.append(dict(project=filename,reason=str(e)));print('HOLD',filename,str(e),flush=True)
 for project,category in REMOTE:
  try:b.remote(project,category)
  except Exception as e:b.deferred.append(dict(project=project,reason=str(e)));print('HOLD',project,str(e),flush=True)
 b.checkpoint();path=a.out/'pack.lock.json';lock=json.loads(path.read_text());lock['version']='0.2.0-evening';path.write_text(json.dumps(lock,indent=2)+'\n',encoding='utf8')
 original={r['filename']:r['sha512'] for r in json.loads(snapshot.read_text())['mods']}
 assert all(any(r['filename']==name and r['sha512']==sha for r in lock['mods']) for name,sha in original.items())
 print(json.dumps({'previous':len(original),'now':len(lock['mods']),'added':[r['filename'] for r in lock['mods'] if r['filename'] not in original],'held':lock['deferred']}),flush=True)
if __name__=='__main__':main()
