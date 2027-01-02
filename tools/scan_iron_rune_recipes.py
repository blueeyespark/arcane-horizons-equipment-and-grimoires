"""Read-only recipe evidence from SHA-256-locked mod archives, including optional packs."""
import json,zipfile,hashlib,collections,sys
from pathlib import Path
if len(sys.argv)!=2:raise SystemExit('Usage: python tools/scan_iron_rune_recipes.py /path/to/mods')
root=Path(sys.argv[1])
repo=Path(__file__).resolve().parents[1]
pack=repo/'modpack/new-magic'
lock=json.load(open(pack/'pack.lock.json'))['mods']
catalog=json.load(open(pack/'addon-rune-audit.json'))['profiles']
import re
stencils=(repo/'src/main/java/com/blueeyespark/schoolequipment/gateway/NativeRuneGlyphs.java').read_text()
profiles=re.findall(r'entry\("([^"]+)",',stencils)
known=set(profiles)|{p['rune'] for p in catalog}|{'irons_spellbooks:'+x+'_rune' for x in 'fire ice lightning holy blood evocation ender nature arcane cooldown protection'.split()}
BLANK='irons_spellbooks:blank_rune';ORB='irons_spellbooks:upgrade_orb'
recipes=[];tags=collections.defaultdict(set); inspected=0;missing=[]
def fields(o):
 if isinstance(o,dict):
  for k,v in o.items():
   if k in ('item','tag','id') and isinstance(v,str):yield ('tag' if k=='tag' else 'item',v)
   else:yield from fields(v)
 elif isinstance(o,list):
  for v in o:yield from fields(v)
def result(o):
 if isinstance(o,str):return o
 if isinstance(o,dict):return o.get('item',o.get('id'))
 return None
for m in lock:
 f=root/m['filename']
 if not f.exists():missing.append(m['filename']);continue
 assert hashlib.sha256(f.read_bytes()).hexdigest()==m['sha256'],f
 inspected+=1
 with zipfile.ZipFile(f) as z:
  for n in z.namelist():
   if not n.endswith('.json') or not ('/recipes/' in n or '/tags/items/' in n):continue
   try:d=json.loads(z.read(n))
   except (ValueError,UnicodeDecodeError):continue
   if not isinstance(d,dict):continue
   if '/tags/items/' in n and n.startswith('data/'):
    ns,tail=n[5:].split('/tags/items/',1)
    for v in d.get('values',[]):
     v=v.get('id') if isinstance(v,dict) else v
     if isinstance(v,str):tags[ns+':'+tail[:-5]].add(v)
   if '/recipes/' in n and '/advancements/' not in n:
    r=result(d.get('result',d.get('output')))
    if not r:continue
    source={k:v for k,v in d.items() if k not in ('result','output','conditions','type','category','group','pattern')}
    inp=set(fields(source))
    recipes.append((r,inp,{'archive':f.name,'recipe':n,'result':r,'optional_pack':not n.startswith('data/'),'conditional':bool(d.get('conditions'))}))
def resolve(tag,seen=()):
 if tag in seen:return set()
 result=set()
 for v in tags.get(tag,()):
  if v.startswith('#'):result.update(resolve(v[1:],(*seen,tag)))
  else:result.add(v)
 return result
def inputs(inp):
 out=set()
 for k,v in inp:
  if k=='item':out.add(v)
  else:out.update(resolve(v))
 return out
tagged=resolve('irons_spellbooks:inscribed_rune')
known.update(tagged)
rows=collections.defaultdict(lambda:{'blank_recipes':[],'orb_recipes':[],'rune_derivation_recipes':[]})
orb_only={}
blank_nonrune=[]
for r,inp,e in recipes:
 items=inputs(inp)
 if BLANK in items:
  if r in known:rows[r]['blank_recipes'].append(e)
  elif r!=BLANK:blank_nonrune.append(e)
 if r in known and (items & (known-{r})) and BLANK not in items:
  rows[r]['rune_derivation_recipes'].append(e)
 if ORB in items and r!=ORB:
  for i in sorted(items-{ORB}):
   if i in known:rows[i]['orb_recipes'].append(e)
   elif i.startswith('botania:rune_'):orb_only.setdefault(i,[]).append(e)
for i in known:rows[i]
out={'locked_archives':len(lock),'sha256_verified_archives':inspected,'unavailable_archives':len(missing),'recipe_jsons_with_item_output':len(recipes),'notes':['Recipe evidence is not a guarantee of active conditional recipes or runtime orb class. Optional pack recipes are labeled.','Blank-consuming non-rune results and Botania cross-mod ingredients are separated; neither is automatically eligible.','Direct or tag inputs are resolved from available archive tags; runtime datapacks can differ.','The custom Arcane Horizons Eldritch rune is outside this foreign-provider scan.'],'runes':[dict(item=i,iron_tag=i in tagged,school_profile=next((p['school'] for p in catalog if p['rune']==i),None),**rows[i]) for i in sorted(known)],'cross_mod_orb_ingredients':orb_only,'blank_consuming_non_runes':blank_nonrune}
json.dump(out,open(pack/'iron-rune-recipe-evidence.json','w'),indent=2)
print('archives',inspected,'missing',len(missing),'recipes',len(recipes),'runes',len(known))
for d in out['runes']:print(d['item'], 'blank',len(d['blank_recipes']),'orb',len(d['orb_recipes']),'derived',len(d['rune_derivation_recipes']),'tag',d['iron_tag'])
print('both',sum(bool(d['blank_recipes']) and bool(d['orb_recipes']) for d in out['runes']),'blank any',sum(bool(d['blank_recipes']) for d in out['runes']),'orb any',sum(bool(d['orb_recipes']) for d in out['runes']))
print('Botania cross-mod',list(orb_only));print('blank non-runes',sorted(set(e['result'] for e in blank_nonrune)))
