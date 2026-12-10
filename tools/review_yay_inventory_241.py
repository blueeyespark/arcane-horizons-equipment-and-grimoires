"""Read installed top-level metadata without changing foreign archives."""
import collections,json,zipfile,tomllib
from run_compatibility_profile import ROOT
folder=ROOT.parents[2]/'yay/mods';rows=[];ids=collections.defaultdict(list)
for jar in sorted(folder.glob('*.jar')):
 with zipfile.ZipFile(jar) as z:
  mods=[]
  if 'META-INF/mods.toml' in z.namelist():
   for m in tomllib.loads(z.read('META-INF/mods.toml').decode('utf-8-sig')).get('mods',[]):
    mods.append(dict(id=m.get('modId'),version=m.get('version')));ids[m.get('modId')].append(jar.name)
  rows.append(dict(jar=jar.name,mods=mods))
duplicates={k:v for k,v in ids.items() if len(v)>1};assert not duplicates
own=[r['jar'] for r in rows if r['jar'].startswith('arcane_horizons_equipment_and_grimoires-')];assert len(own)==1
result=dict(profile='yay',top_level_jars=len(rows),metadata_archives=sum(bool(r['mods']) for r in rows),own_product=own,top_level_duplicate_ids=duplicates,archives=rows,scope='Read-only pre-delivery top-level metadata check. Nested libraries, runtime addon behavior, and full-pack gameplay are not certified.')
(ROOT/'build/storage-polish-241/YAY_INVENTORY_REVIEW.json').write_text(json.dumps(result,indent=2)+'\n')
print(json.dumps({k:v for k,v in result.items() if k!='archives'},indent=2))
