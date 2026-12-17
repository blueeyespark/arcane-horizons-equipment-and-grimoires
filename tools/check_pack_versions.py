"""Read-only Forge metadata preflight. No mod code is loaded, no jars are changed.

Examples:
 python tools/check_pack_versions.py --pack "../mods" --forge 47.4.10 --out build/preflight.json
 Forge ranges use Maven's actual VersionRange implementation, not guessed numeric comparison.
 This cannot certify APIs, effects, mixins, saves or Jar-in-Jar version negotiation.
"""
from pathlib import Path
import argparse,io,json,os,shutil,subprocess,tomllib,zipfile
from collections import defaultdict
ROOT=Path(__file__).resolve().parents[1]

def scan(pack):
    records=[];warnings=[]
    def archive(blob,label,depth=0):
        try:
            with zipfile.ZipFile(io.BytesIO(blob)) as z:
                if "META-INF/mods.toml" in z.namelist():
                    raw=z.read("META-INF/mods.toml")
                    try: text=raw.decode("utf-8-sig")
                    except UnicodeDecodeError:
                        text=raw.decode("cp1252");warnings.append({"jar":label,"reason":"Non-UTF8 metadata; inventory fallback only"})
                    meta=tomllib.loads(text)
                    manifest={}
                    if "META-INF/MANIFEST.MF" in z.namelist():
                        raw_manifest=z.read("META-INF/MANIFEST.MF").decode("utf-8",errors="replace").replace("\r\n ","").replace("\n ","")
                        for line in raw_manifest.splitlines():
                            if ": " in line:
                                k,v=line.split(": ",1);manifest[k]=v
                    for mod in meta.get("mods",[]):
                        version=str(mod.get("version",""))
                        if version=="${file.jarVersion}": version=manifest.get("Implementation-Version",version)
                        records.append({"jar":label,"depth":depth,"id":mod.get("modId",""),"version":version,"dependencies":meta.get("dependencies",{}).get(mod.get("modId"),[])})
                if "META-INF/jarjar/metadata.json" in z.namelist():
                    if depth>=8: warnings.append({"jar":label,"reason":"Nested depth limit; selection unresolved"});return
                    for nested in json.loads(z.read("META-INF/jarjar/metadata.json")).get("jars",[]):
                        path=nested.get("path")
                        if path: archive(z.read(path),label+" -> "+path,depth+1)
        except (ValueError,KeyError,UnicodeError,zipfile.BadZipFile) as e:
            warnings.append({"jar":label,"reason":str(e)})
    before=sorted(p.name for p in pack.glob("*.jar"))
    for name in before: archive((pack/name).read_bytes(),name)
    if before!=sorted(p.name for p in pack.glob("*.jar")):warnings.append({"reason":"Pack filenames changed during scan; rerun"})
    return records,warnings,len(before)

def maven_probe(pairs,java=None):
    cache=Path.home()/".gradle/caches/modules-2/files-2.1"
    def library(group,name):
        files=sorted(p for p in (cache/group/name).glob("*/*/*.jar") if not p.name.endswith(("-sources.jar","-javadoc.jar")))
        if not files:raise RuntimeError("Local Maven range library missing: "+name)
        return str(files[-1])
    if not java:
        java=os.environ.get("JAVA_HOME")
        java=str(Path(java)/"bin/java.exe") if java else shutil.which("java")
    if not java:
        candidates=sorted((Path.home()/".gradle/jdks").glob("*/*/bin/java.exe"))
        java=str(candidates[0]) if candidates else None
    if not java:raise RuntimeError("Java 17+ is required for Maven range checking")
    cp=os.pathsep.join([library("org.apache.maven","maven-artifact"),library("org.apache.commons","commons-lang3")])
    for r,v in pairs:
        if any(c in r+v for c in "\t\r\n"):raise ValueError("Invalid control character in metadata range/version")
    result=subprocess.run([java,"-cp",cp,str(ROOT/"tools/compatibility/VersionRangeProbe.java")],input="".join(r+"\t"+v+"\n" for r,v in pairs),encoding="utf-8",capture_output=True,check=True)
    answers=result.stdout.splitlines()
    if len(answers)!=len(pairs) or any(a not in {"true","false","unknown"} for a in answers):raise RuntimeError("Invalid Maven probe response")
    return answers

def evaluate(records,forge,minecraft,side,probe=maven_probe):
    by_id=defaultdict(list)
    for r in records:by_id[r["id"]].append(r)
    conflicts=[];unknown=[];checks=[];pairs=[]
    for id,rs in sorted(by_id.items()):
        if len([r for r in rs if r["depth"]==0])>1:conflicts.append({"mod":id,"reason":"Duplicate top-level mod ID","jars":[r["jar"] for r in rs if r["depth"]==0]})
    for owner in records:
        # Nested candidates are not necessarily selected by Forge; do not assert their requirements.
        if owner["depth"]:continue
        for d in owner["dependencies"]:
            dep_side=d.get("side","BOTH").upper()
            if side!="both" and dep_side not in {"BOTH",side.upper()}:continue
            id=d["modId"];mandatory=d.get("mandatory",False);installed=by_id.get(id,[])
            # Forge leaves an omitted range empty; Maven rejects present versions.
            row={"owner":owner["id"],"jar":owner["jar"],"dependency":id,"range":d.get("versionRange",""),"mandatory":mandatory}
            if id in {"forge","minecraft"}:versions={forge if id=="forge" else minecraft}
            elif not installed:
                if mandatory:conflicts.append(dict(row,reason="Required dependency absent"))
                continue
            else:versions={r["version"] for r in installed}
            if len(versions)!=1 or any(not v or "${" in v for v in versions):unknown.append(dict(row,reason="Version unresolved or nested selection ambiguous",candidates=sorted(versions)));continue
            row["installed"]=next(iter(versions));checks.append(row);pairs.append((row["range"],row["installed"]))
    for row,answer in zip(checks,probe(pairs)):
        if answer=="false":conflicts.append(dict(row,reason="Declared version range rejects installed version"))
        elif answer=="unknown":unknown.append(dict(row,reason="Invalid/unrecognized version range"))
    return {"forge":forge,"minecraft":minecraft,"side":side,"declared_conflicts":conflicts,"unresolved":unknown,"version_checks":len(checks),"declared_constraints_satisfied":not conflicts and not unknown,"runtime_compatible":"not established by metadata"}

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument("--pack",type=Path,required=True);parser.add_argument("--forge",required=True);parser.add_argument("--minecraft",default="1.20.1");parser.add_argument("--side",choices=["both","client","server"],default="both");parser.add_argument("--out",type=Path,required=True);a=parser.parse_args()
    pack=a.pack.resolve()
    if not pack.is_dir():parser.error("Pack mods directory does not exist")
    records,warnings,count=scan(pack);report=evaluate(records,a.forge,a.minecraft,a.side);report.update(pack=str(pack),active_top_level_jars=count,metadata_warnings=warnings,scope="Static declared metadata only. Does not solve nested selection, verify code APIs, execute foreign mods or certify gameplay.")
    if warnings:report["declared_constraints_satisfied"]=False
    a.out.parent.mkdir(parents=True,exist_ok=True);a.out.write_text(json.dumps(report,indent=2)+"\n",encoding="utf-8")
    print(json.dumps({k:report[k] for k in ["forge","active_top_level_jars","version_checks","declared_constraints_satisfied","runtime_compatible"]},indent=2));print("Declared conflicts:",len(report["declared_conflicts"]),"Unresolved:",len(report["unresolved"]),"Metadata warnings:",len(warnings))
if __name__=="__main__":main()
