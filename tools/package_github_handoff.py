"""Package actual installed jars and readable progress for an owner GitHub handoff.

Writes workspace artifacts only. Network upload is a separate operation.
"""
import argparse,csv,hashlib,json,shutil,zipfile
from pathlib import Path

def digest(path,algorithm='sha256'):
 h=hashlib.new(algorithm)
 with path.open('rb') as stream:
  for chunk in iter(lambda:stream.read(4*1024*1024),b''):h.update(chunk)
 return h.hexdigest()

def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--mods',type=Path,required=True);p.add_argument('--out',type=Path,required=True);p.add_argument('--export',type=Path);p.add_argument('--source-commit',default='working-tree');a=p.parse_args()
 lock=json.loads(Path('modpack/new-magic/pack.lock.json').read_text());records=lock['mods'];expected={r['filename']:r for r in records}
 actual={f.name:f for f in a.mods.glob('*.jar')};assert actual.keys()==expected.keys(),'Installed roster differs from lock'
 assert a.out.resolve().is_relative_to(Path('build').resolve()),'Use an owned build directory';a.out.mkdir(parents=True,exist_ok=True)
 for name,file in actual.items():assert digest(file,'sha512')==expected[name]['sha512'],name
 owner=next(r for r in records if r['source']=='owner-development');shutil.copy2(actual[owner['filename']],a.out/owner['filename'])
 pack=a.export or Path('build/new-magic-0.8/New-Magic-Mod-Pack-0.8.0-medieval-iron-expansion.mrpack');shutil.copy2(pack,a.out/pack.name)
 manifest=dict(date='2026-12-15',source_commit=a.source_commit,branch='feature/new-magic-pack-foundation',pack_version=lock['version'],mod_version=owner['mods'][0]['version'],minecraft=lock['minecraft'],forge=lock['forge'],iron=lock['iron'],jar_count=len(records),actual_installed_jars=True,archives=records)
 (a.out/'ACTUAL_JARS.json').write_text(json.dumps(manifest,indent=2)+'\n')
 with (a.out/'MOD_JARS.tsv').open('w',encoding='utf8',newline='') as stream:
  w=csv.writer(stream,delimiter='\t');w.writerow(['filename','mod_ids','versions','bytes','sha256','sha512','official_download'])
  for r in records:w.writerow([r['filename'],','.join(m['modId'] for m in r['mods']),','.join(m['version'] for m in r['mods']),r['size'],r['sha256'],r['sha512'],' | '.join(r.get('downloads',[]))])
 archive=a.out/('New-Magic-'+lock['version']+'-ALL-'+str(len(records))+'-ACTUAL-JARS.zip')
 with zipfile.ZipFile(archive,'w',zipfile.ZIP_STORED,allowZip64=True) as z:
  for name,file in sorted(actual.items()):z.write(file,'mods/'+name)
  for name in ['ACTUAL_JARS.json','MOD_JARS.tsv']:z.write(a.out/name,name)
  z.write('CURRENT_PROGRESS.md','progress/CURRENT_PROGRESS.md')
  for name in ['MOD_LIST.md','VERIFICATION.json','INSTALLATION.json','pack.lock.json','MEDIEVAL_IRON_EXPANSION_0_8.md','MEDIEVAL_EQUIPMENT_RULE.md','RECIPE_INTEGRATION_FOLLOWUP_0_8.md','MARCH_STABILITY_0_9.md','LAUNCHER_RUNTIME_REPAIR.json','LATEST_GPT_BOOK_RECONCILIATION.md','GPT_LATEST_MODEL_INPUT.json']:
   z.write(Path('modpack/new-magic')/name,'progress/'+name)
  z.write('modpack/new-magic/overrides/defaultconfigs/school_equipment_complements-medieval-server.toml','defaultconfigs/school_equipment_complements-medieval-server.toml')
 with zipfile.ZipFile(archive) as z:
  jar_names=[n for n in z.namelist() if n.startswith('mods/') and n.endswith('.jar')];assert len(jar_names)==len(records)
  for name in jar_names:
   h=hashlib.sha512()
   with z.open(name) as stream:
    for chunk in iter(lambda:stream.read(4*1024*1024),b''):h.update(chunk)
   assert h.hexdigest()==expected[Path(name).name]['sha512'],name
 files=[a.out/owner['filename'],a.out/pack.name,archive,a.out/'ACTUAL_JARS.json',a.out/'MOD_JARS.tsv']
 receipt=dict(jars=len(records),jar_bytes=sum(f.stat().st_size for f in actual.values()),all_archived_jar_hashes_match_installed_lock=True,files=[dict(filename=f.name,bytes=f.stat().st_size,sha256=digest(f)) for f in files])
 (a.out/'BUNDLE_VERIFICATION.json').write_text(json.dumps(receipt,indent=2)+'\n')
 (a.out/'SHA256SUMS.txt').write_text(''.join(f"{r['sha256']}  {r['filename']}\n" for r in receipt['files']))
 print(json.dumps(receipt,indent=2))

if __name__=='__main__':main()
