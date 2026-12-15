"""Stage an additive Iron-first medieval batch from published original releases."""
import argparse,json,shutil
from pathlib import Path
from assemble_foundation import Builder

CANDIDATES=[
 ('alshanexs-familiars','iron-addon'),
 ('somake-spells','iron-addon'),
 ('magic-from-the-east','iron-addon'),
 ('deeper-and-darker-spellbooks','iron-addon'),
 ('galosphere-spellbooks','iron-addon'),
 ('galosphere','world'),
 ('born-in-chaos','encounters'),
 ('medieval-buildings','structures'),
 ('medieval-buildings-nether-edition','structures'),
 ('medieval-buildings-end-edition','structures'),
 ('epic-knights-shields-armor-and-weapons','equipment'),
 ('medieval-paintings','building'),
 ('the-lost-castle','structures'),
]

def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--baseline',type=Path,required=True);p.add_argument('--out',type=Path,required=True);p.add_argument('--reference',type=Path,action='append',default=[]);a=p.parse_args()
 a.out.mkdir(parents=True,exist_ok=True);lock=a.out/'pack.lock.json';baseline=json.loads((a.baseline/'pack.lock.json').read_text())
 if not lock.exists():
  shutil.copy2(a.baseline/'pack.lock.json',lock);shutil.copytree(a.baseline/'mods',a.out/'mods',dirs_exist_ok=True)
 builder=Builder(a.reference,a.out);review=[dict(project=s,status='held',reason="Published input references absent Iron SimpleAttributeCurio; requires its own native adapter acceptance") for s in ['atlas-additions','wizard-samurai-irons-spells-addon']]
 review.append(dict(project='arcanists-equipage',status='held',reason='Published 1.0.2 recipes reference unregistered elementus_arcane item IDs; not installed'))
 local={'alshanexs-familiars':['alshanex_familiars-1.20.1_v4.1.0.jar','familiarslib-1.20.1-1.9.jar'], 'somake-spells':['somakespells-1.0.9-1.20.1.jar'], 'born-in-chaos':['born_in_chaos_[Forge]1.20.1_1.7.5.jar']}
 for slug,role in CANDIDATES:
  try:
   before={r['filename'] for r in builder.records}
   if slug in local:
    for filename in local[slug]:builder.local(filename,'library' if filename.startswith('familiarslib') else role)
    selected=[n for n in local[slug] if (builder.mods/n).exists()]
   else:
    detail=builder.api('project/'+slug)
    (a.out/'project-descriptions').mkdir(exist_ok=True)
    (a.out/'project-descriptions'/(slug+'.json')).write_text(json.dumps(detail,indent=2)+'\n')
    builder.remote(slug,role,version_id='9uwzhJXB' if slug=='galosphere' else None)
    selected=[r['filename'] for r in builder.records if str(r.get('project_id'))==detail['id']]
   review.append(dict(project=slug,role=role,status='staged',selected_archives=selected,added=sorted({r['filename'] for r in builder.records}-before)))
  except Exception as e:
   review.append(dict(project=slug,role=role,status='held',reason=str(e)))
   print('HELD',slug,str(e),flush=True)
 current=json.loads(lock.read_text())
 current.update({k:v for k,v in baseline.items() if k not in {'mods','deferred','version'}})
 current['version']='0.8.0-medieval-iron-expansion'
 for record in current['mods']:
  if any(m['modId'] in {'deeperdarker','galosphere'} for m in record['mods']):record['category']='world'
 expected={r['filename']:r['sha512'] for r in baseline['mods']};actual={r['filename']:r['sha512'] for r in current['mods']}
 assert all(actual.get(n)==v for n,v in expected.items())
 lock.write_text(json.dumps(current,indent=2)+'\n')
 (a.out/'CANDIDATE_REVIEW.json').write_text(json.dumps(review,indent=2)+'\n')
 print('STAGED_TOTAL',len(current['mods']))

if __name__=='__main__':main()
