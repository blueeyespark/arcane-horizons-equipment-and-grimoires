"""Map declared Forge/Iron version intersections for the installed content candidates.
This is not startup, combat or full dependency-solver certification.
"""
from pathlib import Path
from collections import Counter
import argparse,json,sys,zipfile,tomllib,csv
from check_pack_versions import maven_probe
ROOT=Path(__file__).resolve().parents[1]
FORGES=["47.1.3","47.2.20","47.3.0","47.4.0","47.4.10","47.4.23","47.4.28"]
IRONS=["1.20.1-3.4.0","1.20.1-3.4.0.11","1.20.1-3.15.0","1.20.1-3.15.2","1.20.1-3.15.6","1.20.1-3.16.3"]
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument("--inventory",type=Path,default=ROOT/"build/multi-pack-195/PACK_MATRIX.json");p.add_argument("--out",type=Path,default=ROOT/"build/multi-pack-195");a=p.parse_args()
 inv=json.loads(a.inventory.read_text(encoding="utf-8"));rows=[dict(r,pack=pack["pack"]) for pack in inv["packs"] for r in pack["content_candidates"] if r["id"] not in {"irons_spellbooks","school_equipment_complements"}]
 native={}
 for file in list((ROOT/"build/compatibility-libs").glob("irons_spellbooks-*.jar"))+list((ROOT.parent).glob("irons_spellbooks-*.jar")):
  with zipfile.ZipFile(file) as z:
   t=tomllib.loads(z.read("META-INF/mods.toml").decode());m=next(x for x in t["mods"] if x["modId"]=="irons_spellbooks")
   native[m["version"]]=[d.get("versionRange","[0,)") for d in t["dependencies"]["irons_spellbooks"] if d["modId"]=="forge"]
 pairs=set()
 for row in rows:
  row["forge_ranges"]=[d.get("versionRange","[0,)") for d in row["dependencies"] if d["modId"]=="forge"]
  row["iron_ranges"]=[d.get("versionRange","[0,)") for d in row["dependencies"] if d["modId"]=="irons_spellbooks"]
  for r in row["forge_ranges"]:pairs.update((r,f) for f in FORGES)
  for r in row["iron_ranges"]:pairs.update((r,i) for i in IRONS)
 for ranges in native.values():
  for r in ranges:pairs.update((r,f) for f in FORGES)
 pairs=sorted(pairs);answers=dict(zip(pairs,maven_probe(pairs)))
 def accepted(ranges,value):return all(answers.get((r,value))=="true" for r in ranges)
 def native_ok(iron,forge):return iron in native and accepted(native[iron],forge)
 for row in rows:
  row["declared_forge_candidates"]=[f for f in FORGES if accepted(row["forge_ranges"],f)]
  row["declared_iron_candidates"]=[i for i in IRONS if accepted(row["iron_ranges"],i)]
 summary=[]
 for iron in IRONS:
  for forge in FORGES:
   if not native_ok(iron,forge):continue
   selected=[r for r in rows if forge in r["declared_forge_candidates"] and iron in r["declared_iron_candidates"]]
   summary.append(dict(forge=forge,iron=iron,declared_eligible_archives=len(selected),eligible_ids=sorted(set(r["id"] for r in selected))))
 out=dict(scope=__doc__,candidates=len(rows),forge_range_distribution=dict(Counter(" & ".join(r["forge_ranges"]) or "not declared" for r in rows)),iron_range_distribution=dict(Counter(" & ".join(r["iron_ranges"]) or "not declared" for r in rows)),cohorts=summary,rows=rows)
 a.out.mkdir(parents=True,exist_ok=True);(a.out/"CONTENT_FORGE_COHORTS.json").write_text(json.dumps(out,indent=2),encoding="utf-8")
 with (a.out/"CONTENT_FORGE_COHORTS.csv").open("w",encoding="utf-8",newline="") as f:
  w=csv.writer(f);w.writerow(["pack","id","version","jar","forge_ranges","iron_ranges","forge_candidates","iron_candidates"])
  for r in rows:w.writerow([r["pack"],r["id"],r["version"],r["jar"]," & ".join(r["forge_ranges"])," & ".join(r["iron_ranges"])," | ".join(r["declared_forge_candidates"])," | ".join(r["declared_iron_candidates"])])
 print("Candidate archives:",len(rows));print("Forge ranges:",out["forge_range_distribution"])
 for r in summary:
  if r["forge"] in {"47.2.20","47.4.0","47.4.10","47.4.28"}:print(r["forge"],r["iron"],r["declared_eligible_archives"])
if __name__=="__main__":main()
