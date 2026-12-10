"""Read-only inventory of active workstation/enchantment integration surfaces.
Presence is evidence for a runtime test target, never a compatibility certification.
"""
from pathlib import Path
import hashlib,json,zipfile,tomllib,argparse
ROOT=Path(__file__).resolve().parents[1]
INSTANCES=ROOT.parents[2]
PROFILES=['magic test','magic play test',*[f'magic play test {i}' for i in range(2,7)],'yay']
def scan(evidence_directory="storage-workstations-228"):
 profiles=[];cache={}
 for name in PROFILES:
  folder=INSTANCES/name/'mods';entries=[];count=0
  for path in sorted(folder.glob('*.jar')):
   count+=1;sha=hashlib.sha256(path.read_bytes()).hexdigest()
   if sha not in cache:
    try:
     with zipfile.ZipFile(path) as z:
      names=z.namelist();meta=tomllib.loads(z.read('META-INF/mods.toml').decode('utf-8-sig')) if 'META-INF/mods.toml' in names else {}
      surfaces=[n for n in names if n.endswith('.class') and any(word in n.lower() for word in ('enchant','grindstone','anvil','brewing','smithing','stonecut','loommenu','cartographytable'))]
      cache[sha]=dict(mods=[dict(id=m['modId'],version=m.get('version','')) for m in meta.get('mods',[])],surfaces=surfaces,scope='archive surfaces only; exact installed client gameplay unverified')
    except (OSError,ValueError,KeyError,zipfile.BadZipFile) as e:cache[sha]=dict(error=str(e))
   record=cache[sha]
   if record.get('surfaces') or 'error' in record:entries.append(dict(file=path.name,sha256=sha,**record))
  profiles.append(dict(profile=name,path=str(folder),active_jar_count=count,relevant_archives=entries))
 result=dict(profiles=profiles,profile_count=len(profiles),unique_relevant_hashes=len({e['sha256'] for p in profiles for e in p['relevant_archives']}),scope='Seven development profiles plus Yay. No foreign archives changed. Bytecode inventory is not proof that arbitrary menu replacements or third-party take handlers work.')
 out=ROOT/'build'/evidence_directory;out.mkdir(parents=True,exist_ok=True);(out/'ENCHANTMENT_INVENTORY.json').write_text(json.dumps(result,indent=2)+'\n')
 print(json.dumps({k:v for k,v in result.items() if k!='profiles'},indent=2));print('\n'.join(f"{p['profile']}: {p['active_jar_count']} jars; {len(p['relevant_archives'])} workstation/enchantment targets" for p in profiles))
if __name__=='__main__':
 parser=argparse.ArgumentParser();parser.add_argument('--evidence-directory',choices=['storage-workstations-228','storage-polish-229'],default='storage-workstations-228');scan(parser.parse_args().evidence_directory)
