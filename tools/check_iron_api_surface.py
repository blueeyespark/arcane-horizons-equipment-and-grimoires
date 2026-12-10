"""Read-only direct-import surface audit; NOT runtime or method-linkage certification."""
import argparse,hashlib,json,re,tomllib,zipfile
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
def audit(jars):
 uses={};wild=[]
 for p in (ROOT/"src/main/java").rglob("*.java"):
  if "gametest" in p.parts:continue
  for name in re.findall(r"^import (io\.redspace\.ironsspellbooks\.[\w.*]+);",p.read_text(encoding="utf-8"),re.M):
   if name.endswith(".*"):wild.append(dict(source=str(p.relative_to(ROOT)),import_name=name));continue
   uses.setdefault(name,[]).append(str(p.relative_to(ROOT)))
 releases=[]
 for p in jars:
  with zipfile.ZipFile(p) as z:
   names=set(z.namelist());metadata=tomllib.loads(z.read("META-INF/mods.toml").decode("utf-8"))
   mod=next(m for m in metadata["mods"] if m["modId"]=="irons_spellbooks")
   missing=[dict(class_name=name,sources=sources) for name,sources in sorted(uses.items()) if name.replace(".","/")+".class" not in names]
   releases.append(dict(jar=p.name,sha256=hashlib.sha256(p.read_bytes()).hexdigest(),version=mod["version"],dependencies=metadata["dependencies"]["irons_spellbooks"],missing_direct_import_classes=missing))
 return dict(scope=__doc__,direct_imports=len(uses),wildcard_imports=wild,releases=releases)
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument("jars",nargs="+",type=Path);p.add_argument("--out",required=True,type=Path);a=p.parse_args()
 report=audit(a.jars);a.out.parent.mkdir(parents=True,exist_ok=True);a.out.write_text(json.dumps(report,indent=2)+"\n",encoding="utf-8")
 for r in report["releases"]:print(r["version"],len(r["missing_direct_import_classes"]),"missing direct-import classes")
if __name__=="__main__":main()
