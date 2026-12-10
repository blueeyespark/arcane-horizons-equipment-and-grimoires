from pathlib import Path
import sys,json,shutil,zipfile,tomllib
from apply_client_crash_repairs import closed,sha,BASE,OUT
def apply(rows):
 closed()
 for row in rows:
  p=(BASE/row['profile']).resolve();assert p.parent==BASE
  for name in row['jars']:
   src=p/'mods'/name;assert src.is_file();h=sha(src);backup=p/'arcane-horizons-pack-backups/client-crash-repair-2026-11-10';dest=backup/(name+'.disabled');assert not dest.exists()
   with zipfile.ZipFile(src) as z:ids={m['modId'] for m in tomllib.loads(z.read('META-INF/mods.toml').decode('utf-8-sig'))['mods']}
   for other in (p/'mods').glob('*.jar'):
    if other.name in row['jars']:continue
    with zipfile.ZipFile(other) as z:
     if 'META-INF/mods.toml' not in z.namelist():continue
     d=tomllib.loads(z.read('META-INF/mods.toml').decode('utf-8-sig'));assert not any(dep.get('mandatory') and dep['modId'] in ids for deps in d.get('dependencies',{}).values() for dep in deps),('dependent',other.name)
   shutil.copy2(src,dest);assert sha(dest)==h;src.unlink()
   m=p/'ARCANE_HORIZONS_TEST_PACK.json';d=json.loads(m.read_text());d['files']=[f for f in d['files'] if f['name']!=name];d.setdefault('crash_repair_quarantine',[]).append(dict(name=name,sha256=h,reason=row['reason']));m.write_text(json.dumps(d,indent=2)+'\n');print('Isolated',p.name,name,flush=True)
if __name__=='__main__':apply(json.loads(Path(sys.argv[1]).read_text()))
