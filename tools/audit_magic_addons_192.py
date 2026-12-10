"""Inventory every active jar and declared Jar-in-Jar dependency; inspect Iron API references."""
from pathlib import Path
import io,json,re,zipfile,hashlib,tomllib
from collections import defaultdict
ROOT=Path(__file__).resolve().parents[1];PACK=Path(r"C:\Users\YOUR_USERNAME\curseforge\minecraft\Instances\magic play test\mods")
OUT=ROOT/'build/magic-addon-audit-192';OUT.mkdir(exist_ok=True)
source=(ROOT/'src/main/java/com/blueeyespark/schoolequipment/compat/MagicCompatibilityCatalog.java').read_text()
explicit=set(re.findall(r'entry\("([a-z0-9_]+)"',source));records=[];errors=[]
def scan(blob,label,depth=0):
 with zipfile.ZipFile(io.BytesIO(blob)) as z:
  names=z.namelist();meta={}
  if 'META-INF/mods.toml' in names:
   try:
    raw=z.read('META-INF/mods.toml')
    try:text=raw.decode('utf-8-sig')
    except UnicodeDecodeError:
     text=raw.decode('cp1252');errors.append({'jar':label,'warning':'Metadata is not UTF-8; decoded as Windows-1252 for inventory only'})
    meta=tomllib.loads(text)
   except Exception as e:errors.append({'jar':label,'error':str(e)})
  mods=[{'id':m.get('modId'),'name':m.get('displayName'),'version':m.get('version')} for m in meta.get('mods',[])]
  deps=[dict(d,owner=owner) for owner,ds in meta.get('dependencies',{}).items() for d in ds]
  refs=[];spells=[];events=[]
  for name in names:
   if not name.endswith('.class'):continue
   b=z.read(name)
   if b'io/redspace/ironsspellbooks' in b:
    refs.append(name)
    if b'io/redspace/ironsspellbooks/api/spells/AbstractSpell' in b:spells.append(name)
    if b'SpellOnCastEvent' in b or b'SpellPreCastEvent' in b or b'SpellSelectionEvent' in b:events.append(name)
  direct=any(d.get('modId')=='irons_spellbooks' for d in deps)
  record={'jar':label,'sha256':hashlib.sha256(blob).hexdigest(),'mods':mods,'dependencies':deps,'iron_dependency':direct,'iron_api_classes':refs,'abstract_spell_reference_classes':spells,'spell_event_reference_classes':events,'mixins':[n for n in names if n.endswith('.json') and 'mixin' in n.lower() and 'refmap' not in n.lower()],'catalog_disposition':{m['id']:('explicit_catalog' if m['id'] in explicit else 'registry_observation_only') for m in mods}}
  records.append(record)
  if depth<8 and 'META-INF/jarjar/metadata.json' in names:
   try:nested=json.loads(z.read('META-INF/jarjar/metadata.json')).get('jars',[])
   except Exception as e:errors.append({'jar':label,'error':str(e)});nested=[]
   for entry in nested:
    path=entry.get('path')
    if path in names:scan(z.read(path),label+' -> '+path,depth+1)
snapshot=sorted(PACK.glob('*.jar'))
for f in snapshot:scan(f.read_bytes(),f.name)
changed=sorted(f.name for f in PACK.glob('*.jar'))!=sorted(f.name for f in snapshot)
ids=defaultdict(list)
for r in records:
 for m in r['mods']:ids[m['id']].append(r['jar'])
candidates=[r for r in records if r['iron_dependency'] or r['iron_api_classes']]
missing=[{'jar':r['jar'],'owner':d['owner'],'dependency':d.get('modId'),'range':d.get('versionRange')} for r in records for d in r['dependencies'] if d.get('mandatory') and d.get('modId') not in ids and d.get('modId') not in ('minecraft','forge')]
summary={'active_physical_jars':len(snapshot),'filenames_changed_during_scan':changed,'declared_archives_including_nested':len(records),'declared_mod_ids':len(ids),'iron_related_archives':len(candidates),'duplicate_mod_ids':{k:v for k,v in ids.items() if len(v)>1},'top_level_duplicate_mod_ids':{k:[p for p in v if ' -> ' not in p] for k,v in ids.items() if len([p for p in v if ' -> ' not in p])>1},'missing_required_ids':missing,'parse_errors':errors,'scope':'Metadata and constant-pool reference census; references are not proof of active spells or tested behavior.'}
(OUT/'all_archives.json').write_text(json.dumps(records,indent=2));(OUT/'iron_candidates.json').write_text(json.dumps(candidates,indent=2));(OUT/'summary.json').write_text(json.dumps(summary,indent=2))
print(json.dumps(summary,indent=2))
for r in candidates:
 uncovered=[m['id'] for m in r['mods'] if m['id'] not in explicit]
 print(r['jar'],len(r['abstract_spell_reference_classes']),'spell refs; uncovered:',','.join(uncovered))
