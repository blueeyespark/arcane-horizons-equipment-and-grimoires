"""Search official Modrinth metadata under multiple Iron spellings; no jars installed."""
import concurrent.futures,datetime,json,re,time,urllib.parse,urllib.request,urllib.error
from pathlib import Path
QUERIES=["iron spells","iron's spells","irons spells","iron spellbooks","Iron's Spells 'n Spellbooks","spellbooks","irons_spellbooks","ISS addon","iron?s spells","iron's spellbooks","irons spells and spellbooks","irons-spells-n-spellbooks"]
TODAY=datetime.date.today().isoformat()
OUT=Path('build')/('iron-search-'+TODAY);OUT.mkdir(parents=True,exist_ok=True)
def api(path):
 req=urllib.request.Request('https://api.modrinth.com/v2/'+path,headers={'User-Agent':'ArcaneHorizons-owner-addon-research/1.0'})
 for attempt in range(4):
  try:
   with urllib.request.urlopen(req,timeout=45) as f:return json.load(f)
  except Exception:
   if attempt==3:raise
   time.sleep(1+attempt)
def search(query):
 hits=[];total=0
 for offset in [0,100]:
  d=api('search?'+urllib.parse.urlencode(dict(query=query,facets=json.dumps([['project_type:mod']]),limit=100,offset=offset,index='relevance')));hits+=d['hits'];total=d['total_hits']
  if offset+100>=total:break
 return dict(query=query,total_hits=total,collected=len(hits),truncated=total>len(hits),hits=hits)
def normalize(s):return re.sub('[^a-z0-9]','',str(s).lower())
def main():
 with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:searches=list(pool.map(search,QUERIES))
 projects={}
 for search_result in searches:
  for hit in search_result['hits']:
   row=projects.setdefault(hit['project_id'],dict(hit=hit,queries=[]));row['queries'].append(search_result['query'])
 previous=json.loads(Path('modpack/new-magic/ALL_IRON_ADDON_REVIEW.json').read_text())['rows'];lock=json.loads(Path('modpack/new-magic/pack.lock.json').read_text());ids={str(r.get('project_id')) for r in lock['mods']};installed_names={normalize(m.get('displayName') or '') for r in lock['mods'] for m in r['mods']};installed_modids={normalize(m['modId']) for r in lock['mods'] for m in r['mods']}
 previous_names={normalize(r.get('name')):r for r in previous};previous_ids={normalize(r.get('identity')):r for r in previous}
 old_text='\n'.join(str(r.get('urls','')) for r in previous).lower();installed_urls='\n'.join(str(r.get('project_url','')) for r in lock['mods']).lower()
 rows=[]
 for pid,v in projects.items():
  h=v['hit'];slug=h['slug'];title=h['title'];key=normalize(slug);n=normalize(title);url='https://modrinth.com/mod/'+slug
  installed=pid in ids or url.lower() in installed_urls or n in installed_names or key in installed_modids
  known=installed or url.lower() in old_text or n in previous_names or key in previous_ids
  related=bool(re.search(r"iron[?']?s?[ _-]*(?:spells?|spellbooks?)|irons_spellbooks",title+' '+h.get('description',''),re.I))
  rows.append(dict(project_id=pid,slug=slug,name=title,url=url,description=h.get('description'),matched_queries=v['queries'],known_review=known,installed_lock_match=installed,explicit_iron_text=related,advertised_versions=h.get('versions',[]),advertised_loaders=h.get('display_categories',h.get('categories',[]))))
 def verify(row):
  try:
   versions=api('project/'+row['project_id']+'/version?'+urllib.parse.urlencode(dict(game_versions='["1.20.1"]',loaders='["forge"]')))
   row['forge_1_20_1_versions']=len(versions)
   if versions:
    releases=[v for v in versions if v['version_type']=='release'];v=(releases or versions)[0];row['latest_matching_file']=dict(version=v['version_number'],version_id=v['id'],date=v['date_published'],type=v['version_type'],files=[dict(filename=f['filename'],url=f['url'],hashes=f['hashes']) for f in v['files']],dependencies=v['dependencies'])
   return row
  except Exception as e:row['verification_error']=str(e);return row
 selected=[r for r in rows if r['explicit_iron_text']]
 with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:verified=list(pool.map(verify,selected))
 report=dict(date=TODAY,queries=[{k:v for k,v in q.items() if k!='hits'} for q in searches],unique_modrinth_projects=len(projects),explicit_iron_projects=len(selected),verified=verified,all_search_rows=rows,scope='Official metadata discovery only; joint Forge/1.20.1 version query verifies a published file, not runtime compatibility or medieval fit. Search caps and failed lookups are explicit.')
 (OUT/'MODRINTH_VARIANT_SEARCH.json').write_text(json.dumps(report,indent=2)+'\n')
 print(json.dumps({k:report[k] for k in ['queries','unique_modrinth_projects','explicit_iron_projects']},indent=2))
 new=[r for r in verified if not r['known_review'] and r.get('forge_1_20_1_versions')]
 print('NEW FORGE 1.20.1',len(new))
 for r in new:print(r['slug'],r['latest_matching_file']['version'],r['name'])
if __name__=='__main__':main()
