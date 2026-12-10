"""Read-only installed pack and candidate compatibility checks; never loads foreign code."""
import hashlib,json,zipfile,sys,collections
from pathlib import Path
from check_pack_versions import scan,evaluate
from audit_six_pack_addon_linkage import native_types,inspect_addon
from run_compatibility_profile import ROOT,source_hash
OUT=ROOT/'build/release-5.0.1/workspace-check';OUT.mkdir(parents=True,exist_ok=True)
def sha(p):
 with p.open('rb') as f:return hashlib.file_digest(f,'sha256').hexdigest()
def write(p,v):p.write_text(json.dumps(v,indent=2)+'\n',encoding='utf-8')
def main():
 candidate=json.loads((ROOT/'build/release-5.0.1/YAY_CANDIDATE.json').read_text(encoding='utf-8'));product=Path(candidate['artifacts'][0]['artifact']);assert sha(product)==candidate['artifacts'][0]['sha256'];assert candidate['source_sha256']==source_hash()
 candidate_records,_,_=scan(ROOT/'Arcane Horizons - Release - 5.0.1')
 candidate_records=[r for r in candidate_records if r['id']=='school_equipment_complements']
 summaries=[];cache={};native_cache={}
 profiles=sys.argv[1:] or ['yay','magic test','magic play test',*[f'magic play test {i}' for i in range(2,7)]]
 for name in profiles:
  profile=ROOT.parents[2]/name;mods=profile/'mods'
  setting=json.loads((profile/'minecraftinstance.json').read_text(encoding='utf-8-sig'));loader=setting.get('baseModLoader') or {};forge=loader.get('forgeVersion') or str(loader.get('name','')).removeprefix('forge-')
  before={p.name:sha(p) for p in mods.glob('*.jar')};records,warnings,count=scan(mods)
  installed=evaluate(records,forge,'1.20.1','both')
  effective=[r for r in records if r['id']!='school_equipment_complements']+candidate_records
  proposed=evaluate(effective,forge,'1.20.1','both')
  iron=[r for r in records if r['id']=='irons_spellbooks' and r['depth']==0];addons=[]
  if len(iron)==1:
   native=mods/iron[0]['jar'];native_sha=before[native.name]
   if native_sha not in native_cache:native_cache[native_sha]=native_types(native)
   types=native_cache[native_sha]
   filenames={r['jar'] for r in records if r['depth']==0 and r['id'] not in ('irons_spellbooks','school_equipment_complements')}
   for filename in sorted(filenames):
    key=(native_sha,before[filename])
    if key not in cache:cache[key]=inspect_addon(mods/filename,types)
    result=cache[key];owners=[r for r in records if r['depth']==0 and r['jar']==filename]
    if not result['native_class_references'] and not result['parse_errors'] and not any(d['modId']=='irons_spellbooks' for r in owners for d in r['dependencies']):continue
    addons.append(dict(jar=filename,sha256=before[filename],mods=[r['id'] for r in owners],**result))
  own=[dict(jar=r['jar'],version=r['version'],sha256=before[r['jar']],matches_501=before[r['jar']]==sha(product)) for r in records if r['id']=='school_equipment_complements' and r['depth']==0]
  after={p.name:sha(p) for p in mods.glob('*.jar')};assert before==after,'Inventory changed: '+name
  report=dict(profile=name,forge=forge,jars=count,iron=iron,own=own,installed_metadata=installed,candidate_metadata=proposed,metadata_warnings=warnings,addons=addons,inventory_unchanged=True,scope='Static metadata and Iron API references; optional/unreachable references need review. No runtime gameplay certification.')
  write(OUT/(name.replace(' ','_')+'.json'),report)
  summary=dict(profile=name,forge=forge,jars=count,iron=[r['version'] for r in iron],own=own,declared_conflicts=len(installed['declared_conflicts']),candidate_conflicts=len(proposed['declared_conflicts']),unresolved=len(proposed['unresolved']),warnings=len(warnings),iron_related_archives=len(addons),api_review_archives=sum(bool(r['review_findings'] or r['parse_errors']) for r in addons));summaries.append(summary);print(json.dumps(summary),flush=True)
 write(OUT/'SUMMARY.json',dict(version='5.0.1',source_sha256=source_hash(),artifact_sha256=sha(product),profiles=summaries,runtime_certified=False))
if __name__=='__main__':main()
