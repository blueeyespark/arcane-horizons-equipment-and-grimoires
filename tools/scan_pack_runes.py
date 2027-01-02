#!/usr/bin/env python3
"""Read-only offline audit of exact locked mod JARs (never loads Java).
On the owner's PC: python tools/scan_pack_runes.py --mods "C:/path/to/mods" --output rune-scan.json
Only metadata goes into the report; no JAR content is redistributed.
"""
import argparse, hashlib, io, json, re, zipfile
from pathlib import Path

def sha256(path):
    h=hashlib.sha256()
    with path.open("rb") as f:
        for block in iter(lambda:f.read(1024*1024),b""):
            h.update(block)
    return h.hexdigest()

def scan_zip(z, prefix="", depth=0):
    schools, recipes, models, tags = [], [], [], []
    for n in z.namelist():
        full=prefix+n
        if n.endswith(".class"):
            # School registrations may be declared outside a class named Registry.
            content=z.read(n)
            if b"io/redspace/ironsspellbooks/api/spells/SchoolType" in content:
                for key in sorted(set(re.findall(rb"school\.[a-z0-9_]+\.[a-z0-9_.-]+",content))):
                    schools.append({"translation_key":key.decode("ascii"),"class":full})
        elif re.fullmatch(r"data/[^/]+/recipes/.*\.json",n):
            try:
                r=json.loads(z.read(n))
                result=r.get("result",{})
                value=result.get("item",result.get("id","")) if isinstance(result,dict) else result
                if isinstance(value,str) and "rune" in value.lower():
                    recipes.append({"path":full,"result":value,"blank_ingredient":"irons_spellbooks:blank_rune" in json.dumps(r)})
            except (ValueError,TypeError,AttributeError):
                pass
        elif re.fullmatch(r"assets/[^/]+/models/item/.*rune.*\.json",n):
            parts=n.split("/")
            models.append(parts[1]+":"+parts[-1][:-5])
        elif re.fullmatch(r"data/[^/]+/tags/items/.*rune.*\.json",n):
            try:
                t=json.loads(z.read(n))
                tags.append({"path":full,"values":t.get("values",[])})
            except (ValueError,TypeError,AttributeError):
                pass
        elif depth<2 and n.endswith(".jar") and n.startswith("META-INF/jarjar/") and z.getinfo(n).file_size<128*1024*1024:
            try:
                with zipfile.ZipFile(io.BytesIO(z.read(n))) as nested:
                    s,r,m,t=scan_zip(nested,full+"!/",depth+1)
                    schools.extend(s);recipes.extend(r);models.extend(m);tags.extend(t)
            except zipfile.BadZipFile:
                pass
    return schools,recipes,sorted(set(models)),tags

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--mods",required=True,type=Path)
    parser.add_argument("--lock",type=Path,default=Path(__file__).resolve().parents[1]/"modpack/new-magic/pack.lock.json")
    parser.add_argument("--output",type=Path,default=Path("rune-scan.json"))
    args=parser.parse_args()
    lock=json.loads(args.lock.read_text(encoding="utf-8"))["mods"]
    result=[]
    for row in lock:
        filename=row["filename"]
        if Path(filename).name!=filename:
            raise ValueError("Unsafe lock filename")
        p=args.mods/filename
        item={"archive":filename,"sha256":row["sha256"]}
        if not p.is_file():
            item["status"]="missing_archive"
        elif sha256(p)!=row["sha256"]:
            item["status"]="hash_mismatch"
        else:
            try:
                with zipfile.ZipFile(p) as z:
                    schools,recipes,models,tags=scan_zip(z)
                item.update(status="inspected",school_candidates=schools,rune_recipe_outputs=recipes,
                            rune_item_models=models,rune_tags=tags)
            except (zipfile.BadZipFile,OSError,RuntimeError) as e:
                item.update(status="unreadable",error=type(e).__name__)
        result.append(item)
    summary={k:sum(x["status"]==k for x in result) for k in ("inspected","missing_archive","hash_mismatch","unreadable")}
    args.output.write_text(json.dumps({"locked_count":len(result),"summary":summary,"archives":result},indent=2)+"\n",encoding="utf-8")
    print(summary)
if __name__=="__main__":
    main()
