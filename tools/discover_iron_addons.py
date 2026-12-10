"""Research current Forge 1.20.1 addons against all six packs; no installations."""
from pathlib import Path
from concurrent.futures import ThreadPoolExecutor
import argparse,datetime,json,re,sys,time,tomllib,urllib.parse,urllib.request,zipfile

ROOT=Path(__file__).resolve().parents[1]
BASE=ROOT.parents[2]
OUT=ROOT/'build/addon-discovery-2026-11-12'
API='https://api.modrinth.com/v2/'
HEADERS={'User-Agent':'ArcaneHorizons-LocalCompatibilityResearch/1.0'}

def fetch(path):
    request=urllib.request.Request(API+path,headers=HEADERS)
    with urllib.request.urlopen(request,timeout=40) as response:return json.load(response)

def local_inventory():
    archives=[]
    for pack in range(1,7):
        profile=BASE/('magic play test'+(' '+str(pack) if pack>1 else ''))
        for state,folder,pattern in [('active',profile/'mods','*.jar'),('disabled_in_mods',profile/'mods','*.disabled'),
             ('preserved_crash_original',profile/'arcane-horizons-pack-backups/client-crash-repair-2026-11-10','*.disabled')]:
            archives.extend((pack,state,p) for p in folder.glob(pattern))
    def read(entry):
        pack,state,path=entry
        try:
            with zipfile.ZipFile(path) as jar:
                if 'META-INF/mods.toml' not in jar.namelist():return dict(pack=pack,state=state,file=path.name,mod_ids=[])
                meta=tomllib.loads(jar.read('META-INF/mods.toml').decode('utf-8-sig'))
                return dict(pack=pack,state=state,file=path.name,mod_ids=[m['modId'] for m in meta.get('mods',[])],
                            mods=meta.get('mods',[]),dependencies=meta.get('dependencies',{}))
        except Exception as error:return dict(pack=pack,state=state,file=path.name,error=str(error))
    with ThreadPoolExecutor(max_workers=4) as pool:rows=list(pool.map(read,archives))
    (OUT/'LOCAL_INVENTORY.json').write_text(json.dumps(rows,indent=2)+'\n')
    return rows

def main():
    global OUT
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--date',default='2026-11-12',help='Client-local research date; preserve earlier scans separately')
    options=parser.parse_args();datetime.date.fromisoformat(options.date)
    OUT=ROOT/('build/addon-discovery-'+options.date)
    sys.stdout.reconfigure(encoding='utf-8');OUT.mkdir(parents=True,exist_ok=True)
    inventory=local_inventory();active={r['file'] for r in inventory if r['state']=='active'}
    projects={};searches=[]
    for prior in ['2026-11-11','2026-11-12']:
        seed=ROOT/('build/addon-discovery-'+prior)/'PROJECTS.json'
        if seed.exists():projects.update({r['project_id']:r for r in json.loads(seed.read_text())})
    queries=['iron spells','spellbooks','irons spells','ISAS','iron spell addon','magic school',
             'upgrade orb','spell school','unholyhexcraft','universal spell','spirit mediumship','order quarter spell']
    facets=json.dumps([['project_type:mod'],['categories:forge'],['versions:1.20.1']])
    for query in queries:
        offset=0
        while True:
            result=fetch('search?'+urllib.parse.urlencode(dict(query=query,facets=facets,limit=100,offset=offset)))
            searches.append(dict(query=query,offset=offset,total_hits=result['total_hits'],returned=len(result['hits'])))
            for hit in result['hits']:
                text=hit['title']+' '+hit['description']
                if re.search(r'iron.?s?.*(spell|magic)|spellbooks|\bISAS\b|\bISSB\b',text,re.I):projects[hit['project_id']]=hit
            offset+=len(result['hits'])
            if not result['hits'] or offset>=min(result['total_hits'],300):break
    (OUT/'SEARCHES.json').write_text(json.dumps(searches,indent=2)+'\n')
    (OUT/'PROJECTS.json').write_text(json.dumps(list(projects.values()),indent=2)+'\n')
    def inspect(project):
        try:
            id=project['project_id'];detail=fetch('project/'+id)
            versions=fetch('project/'+id+'/version?'+urllib.parse.urlencode(dict(loaders=json.dumps(['forge']),game_versions=json.dumps(['1.20.1']))))
            (OUT/(project['slug']+'-project.json')).write_text(json.dumps(detail,indent=2)+'\n')
            (OUT/(project['slug']+'-versions.json')).write_text(json.dumps(versions,indent=2)+'\n')
            names={f['filename'] for v in versions for f in v['files']}
            return dict(project_id=id,slug=project['slug'],title=project['title'],description=project['description'],
                        forge_1201_versions=len(versions),active_filename_matches=sorted(names&active),
                        latest_version=versions[0]['version_number'] if versions else None,
                        latest_date=versions[0]['date_published'] if versions else None,
                        url='https://modrinth.com/mod/'+project['slug'])
        except Exception as error:return dict(slug=project['slug'],error=str(error))
    with ThreadPoolExecutor(max_workers=5) as pool:results=list(pool.map(inspect,projects.values()))
    (OUT/'VERSION_CENSUS.json').write_text(json.dumps(results,indent=2)+'\n')
    print(json.dumps(dict(projects=len(results),local_archives=len(inventory),local_mod_ids=len({id for r in inventory for id in r.get('mod_ids',[])}),
                         projects_with_forge_1201=sum(bool(r.get('forge_1201_versions')) for r in results),
                         no_active_filename_match=sum(bool(r.get('forge_1201_versions')) and not r.get('active_filename_matches') for r in results),
                         errors=[r for r in results if 'error' in r]),indent=2),flush=True)

if __name__=='__main__':main()
