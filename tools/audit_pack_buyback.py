"""Read-only pack census. Asset candidates are not claimed as live registry entries."""
from pathlib import Path
import csv,hashlib,io,json,re,zipfile
from collections import defaultdict,Counter
ROOT=Path(__file__).resolve().parents[1]
BASE=Path(r"C:\Users\YOUR_USERNAME\curseforge\minecraft\Instances")
OUT=ROOT/'build/buyback-pack-audit';OUT.mkdir(exist_ok=True)
PROFILES=['magic play test','yay  test pack']
VANILLA=Path(r"C:\Users\YOUR_USERNAME\curseforge\minecraft\Install\versions\1.20.1\1.20.1.jar")
ID=re.compile(r'^[a-z0-9_.-]+:[a-z0-9_./-]+$')
cache={}
def scan(blob):
 key=hashlib.sha256(blob).hexdigest()
 if key in cache:return cache[key]
 rows={};recipes=[];tagdefs={};loot=set();errors=[];nested=[]
 def row(id,kind):
  if not ID.fullmatch(id):return
  r=rows.setdefault(id,{'evidence':set(),'labels':set(),'tags':set()});r['evidence'].add(kind)
 def itemrefs(obj):
  if isinstance(obj,dict):
   if isinstance(obj.get('item'),str) and ID.fullmatch(obj['item']):yield obj['item']
   for v in obj.values():yield from itemrefs(v)
  elif isinstance(obj,list):
   for v in obj:yield from itemrefs(v)
 with zipfile.ZipFile(io.BytesIO(blob)) as z:
  for name in sorted(z.namelist()):
   m=re.fullmatch(r'assets/([^/]+)/models/item/(.+)\.json',name)
   if m:row(m[1]+':'+m[2],'item_model')
   m=re.fullmatch(r'data/([^/]+)/loot_tables/blocks/(.+)\.json',name)
   isloot='/loot_tables/' in name and name.endswith('.json')
   istag=re.fullmatch(r'data/([^/]+)/tags/items/(.+)\.json',name)
   isrecipe=re.fullmatch(r'data/([^/]+)/recipes/(.+)\.json',name)
   islang=re.fullmatch(r'assets/([^/]+)/lang/en_us\.json',name)
   if not (isloot or istag or isrecipe or islang):continue
   try:o=json.loads(z.read(name))
   except (ValueError,UnicodeError) as e:errors.append(name+': '+str(e)[:100]);continue
   if islang and isinstance(o,dict):
    for k,v in o.items():
     if not isinstance(v,str):continue
     bits=k.split('.',2)
     if len(bits)==3 and bits[0] in ('item','block') and '.' not in bits[2]:
      id=bits[1]+':'+bits[2];row(id,'translation_'+bits[0]);rows.get(id,{}).get('labels',set()).add(v)
   if istag and isinstance(o,dict):tagdefs[istag[1]+':'+istag[2]]=o.get('values',[])
   if isrecipe and isinstance(o,dict):
    refs=set(itemrefs(o))
    for id in refs:row(id,'recipe_reference')
    result=o.get('result',o.get('results'))
    outputs=[]
    if isinstance(result,str) and ID.fullmatch(result):outputs=[(result,1)]
    for r in result if isinstance(result,list) else [result]:
     if isinstance(r,dict):
      id=r.get('item',r.get('id'))
      if isinstance(id,str) and ID.fullmatch(id):outputs.append((id,r.get('count',1)))
    for id,count in outputs:row(id,'recipe_output')
    recipes.append({'source':name,'type':o.get('type','unknown'),'definition':o,'outputs':outputs})
   if isloot:
    def walk(x):
     if isinstance(x,dict):
      if x.get('type') in ('minecraft:item','item') and isinstance(x.get('name'),str):
       id=x['name'];row(id,'loot_output');loot.add(id)
      for v in x.values():walk(v)
     elif isinstance(x,list):
      for v in x:walk(v)
    walk(o)
  for name in z.namelist():
   if name.startswith('META-INF/jarjar/') and name.endswith('.jar'):
    child=scan(z.read(name));nested.append({'path':name,'sha256':child['sha256']})
    for id,r in child['rows'].items():
     row(id,'bundled_jar');rows[id]['evidence'].update(r['evidence']);rows[id]['labels'].update(r['labels'])
    recipes.extend(child['recipes']);tagdefs.update(child['tagdefs']);errors.extend(child['errors'])
 # Resolve local tag membership. Cross-jar references are resolved again at pack level.
 result={'sha256':key,'rows':rows,'recipes':recipes,'tagdefs':tagdefs,'errors':errors,'nested':nested}
 cache[key]=result;return result

def ingredient(x,tags):
 if isinstance(x,str):return {x} if ID.fullmatch(x) else set()
 if isinstance(x,list):return set().union(*(ingredient(v,tags) for v in x)) if x else set()
 if isinstance(x,dict):
  if isinstance(x.get('item'),str):return {x['item']}
  if isinstance(x.get('tag'),str):return tags.get(x['tag'],set())
 return set()

def recommendations(id,r):
 namespace,path=id.split(':',1);t=' '.join(sorted(r['tags']))
 flags=[]
 # Name matches mean review, not automatic deny rules or a fabricated price.
 if any(w in path for w in ('creative','debug','command_block','structure_block','jigsaw','barrier','spawn_egg','test_item')):flags.append('operator_or_creative_review')
 if any(w in path for w in ('backpack','storage_cell','storage_disk','disk_drive','pouch','wallet','bundle','tank','canister')):flags.append('stored_contents_review')
 if (namespace=='numismatics' and (path in ('spur','bevel','sprocket','cog','crown','sun') or path.endswith('_card'))) or any(w in path for w in ('coin','currency','banknote','credit','token','insight_crystal')):flags.append('currency_review')
 if any(w in path for w in ('quest','research','knowledge','key','spell_book','spellbook','codex','grimoire','artifact','relic','tome','scroll')):flags.append('progression_or_variant_review')
 if any(w in path for w in ('sword','pickaxe','axe','shovel','hoe','helmet','chestplate','leggings','boots','shield','bow','elytra')):flags.append('existing_equipment_quote_review')
 if any(w in t for w in ('forge:ores','forge:raw_materials','forge:ingots','forge:nuggets','forge:gems','forge:dusts','forge:storage_blocks')) or (namespace=='minecraft' and path in ('iron_block','gold_block','copper_block','diamond_block','emerald_block','lapis_block','redstone_block','coal_block','netherite_block','iron_ingot','gold_ingot','iron_nugget','gold_nugget','diamond','emerald','netherite_ingot','netherite_scrap')):flags.append('material_conversion_review')
 if r.get('amplification'):flags.append('recipe_amplification')
 evidence=r['evidence']
 if evidence <= {'translation_block','translation_item','item_model','bundled_jar'}:flags.append('registry_confirmation_needed')
 action='keep_ordinary_baseline'
 if any(f in flags for f in ('stored_contents_review','currency_review','progression_or_variant_review','operator_or_creative_review')):action='manual_safety_review_before_extra_value'
 elif 'existing_equipment_quote_review' in flags:action='keep_existing_equipment_rules'
 elif 'material_conversion_review' in flags or 'recipe_amplification' in flags:action='keep_baseline_until_recipe_balance_verified'
 return action,flags

summaries=[]
for profile in PROFILES:
 pack=BASE/profile;items={};manifest=[];recipes=[];defs=defaultdict(list);errors=[]
 jars=sorted((pack/'mods').glob('*.jar'))
 for file in jars+[VANILLA]:
  if not file.exists():continue
  data=scan(file.read_bytes());manifest.append({'file':file.name,'sha256':data['sha256'],'nested':data['nested'],'candidate_ids':len(data['rows']),'recipes':len(data['recipes'])})
  for id,r in data['rows'].items():
   dest=items.setdefault(id,{'evidence':set(),'labels':set(),'tags':set(),'sources':set(),'amplification':[]})
   dest['evidence'].update(r['evidence']);dest['labels'].update(r['labels']);dest['sources'].add(file.name)
  for k,v in data['tagdefs'].items():defs[k].extend(v if isinstance(v,list) else [])
  recipes.extend(data['recipes']);errors.extend({'jar':file.name,'error':e} for e in data['errors'])
 # Include configured trades as separate evidence, without pretending emeralds are Insight.
 configured=[]
 trade_dir=pack/'config/custom trades'
 if trade_dir.exists():
  for file in sorted(trade_dir.glob('*.json')):
   try:
    data=json.loads(file.read_text(encoding='utf-8-sig'));configured.append({'path':str(file.relative_to(pack)),'definition':data})
    def add_config_refs(x):
     if isinstance(x,dict):
      id=x.get('itemKey')
      if isinstance(id,str) and ID.fullmatch(id):
       r=items.setdefault(id,{'evidence':set(),'labels':set(),'tags':set(),'sources':set(),'amplification':[]});r['evidence'].add('configured_trade_reference');r['sources'].add(str(file.relative_to(pack)))
      for v in x.values():add_config_refs(v)
     elif isinstance(x,list):
      for v in x:add_config_refs(v)
    add_config_refs(data)
   except (ValueError,UnicodeError) as e:errors.append({'jar':str(file.relative_to(pack)),'error':str(e)})
 tags={k:set() for k in defs}
 for _ in range(32):
  changed=False
  for tag,values in defs.items():
   before=len(tags[tag])
   for v in values:
    v=v.get('id') if isinstance(v,dict) else v
    if isinstance(v,str):
     if v.startswith('#'):tags[tag].update(tags.get(v[1:],set()))
     elif ID.fullmatch(v):tags[tag].add(v)
   changed|=len(tags[tag])!=before
  if not changed:break
 for tag,ids in tags.items():
  for id in ids:
   if id not in items:items[id]={'evidence':{'tag_reference'},'labels':set(),'tags':set(),'sources':set(),'amplification':[]}
   items[id]['tags'].add(tag)
 amplifications=[]
 for recipe in recipes:
  o=recipe['definition'];typ=recipe['type'];slots=[]
  if typ in ('minecraft:crafting_shapeless','crafting_shapeless'):slots=o.get('ingredients',[])
  elif typ in ('minecraft:crafting_shaped','crafting_shaped'):
   key=o.get('key',{});slots=[key.get(c) for line in o.get('pattern',[]) for c in line if c!=' ']
  else:continue
  if not slots:continue
  groups=[ingredient(x,tags) for x in slots]
  for output,count in recipe['outputs']:
   if not isinstance(count,int) or count<=len(slots) or not all(groups):continue
   entry={'recipe':recipe['source'],'output':output,'output_count':count,'ingredient_slots':len(slots),'ingredient_alternatives':[sorted(g) for g in groups],'note':'Count amplification only; not proof of a repeatable Insight profit loop.'}
   amplifications.append(entry)
   if output in items:items[output]['amplification'].append(recipe['source'])
 counts=Counter();csvrows=[]
 for id,r in sorted(items.items()):
  action,flags=recommendations(id,r);counts[action]+=1
  csvrows.append({'item_candidate':id,'labels':' | '.join(sorted(r['labels'])),'recommendation':action,'proposed_ordinary_floor':('1 Insight/item; verify live eligibility' if action.startswith('keep_') and action!='keep_existing_equipment_rules' else 'existing equipment quote' if action=='keep_existing_equipment_rules' else 'no automatic extra value; inspect native behavior'),'flags':' | '.join(flags),'tags':' | '.join(sorted(r['tags'])),'evidence':' | '.join(sorted(r['evidence'])),'sources':' | '.join(sorted(r['sources'])),'amplifying_recipes':' | '.join(sorted(set(r['amplification'])))})
 slug=profile.replace(' ','_');target=OUT/slug;target.mkdir(exist_ok=True)
 with (target/'item_review.csv').open('w',newline='',encoding='utf-8-sig') as f:
  w=csv.DictWriter(f,fieldnames=list(csvrows[0]));w.writeheader();w.writerows(csvrows)
 scripts=[]
 for folder in ('kubejs','scripts','datapacks','moonlight-global-datapacks','global_packs'):
  d=pack/folder
  if d.exists():
   for file in sorted(d.rglob('*')):
    if file.is_file() and file.suffix in ('.js','.zs','.json','.zip'):
     scripts.append({'path':str(file.relative_to(pack)),'sha256':hashlib.sha256(file.read_bytes()).hexdigest(),'bytes':file.stat().st_size})
 summary={'profile':profile,'physical_mod_jars':len(jars),'candidate_ids':len(items),'recipe_definitions':len(recipes),'resolved_item_tags':len(tags),'count_amplifying_crafting_recipes':len(amplifications),'recommendations':dict(counts),'parse_errors':len(errors),'configured_trade_files':len(configured),'pack_override_files':scripts,'limitations':['Static candidates include translations, model variants and unregistered references; this is not a live registry dump.','Resource conditions, tag replacement/load priority, world datapacks and dynamic registrations require live confirmation.','Custom recipe types and machine/loot yields are recorded as references but are not assigned speculative production costs.','No mod jars, saves, scripts, recipe rules or prices are modified.']}
 (target/'summary.json').write_text(json.dumps(summary,indent=2),encoding='utf-8')
 (target/'jar_manifest.json').write_text(json.dumps(manifest,indent=2),encoding='utf-8')
 (target/'configured_trades.json').write_text(json.dumps(configured,indent=2),encoding='utf-8')
 (target/'recipe_evidence.json').write_text(json.dumps(recipes,indent=2),encoding='utf-8')
 (target/'recipe_amplification.json').write_text(json.dumps(amplifications,indent=2),encoding='utf-8')
 (target/'parse_errors.json').write_text(json.dumps(errors,indent=2),encoding='utf-8')
 summaries.append(summary)
print(json.dumps(summaries,indent=2))
