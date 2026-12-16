"""Run one isolated Forge compatibility profile and require completed GameTests.
A zero Gradle exit code without completed tests is NOT success.
"""
from pathlib import Path
import argparse,hashlib,json,os,re,subprocess,time,tomllib,zipfile
from check_pack_versions import maven_probe
ROOT=Path(__file__).resolve().parents[1]
PROFILES={
 "upgraded-47.4.28-iron-3.16.4":dict(forge="47.4.28",iron="1.20.1-3.16.4",lib="1.20.1-2.4.0",portable=True,iron_modrinth="cBUZsds9",lib_modrinth="GxKHQobH",expected_tests=127),
 "medieval-upgraded-47.4.28":dict(forge="47.4.28",iron="1.20.1-3.16.4",lib="1.20.1-2.4.0",portable=True,iron_modrinth="cBUZsds9",lib_modrinth="GxKHQobH",namespaces="school_equipment_medieval",expected_tests=1),
 "medieval-47.4.10-iron-3.15.6":dict(forge="47.4.10",iron="1.20.1-3.15.6",lib="1.20.1-1.0.2",portable=True,namespaces="school_equipment_medieval",expected_tests=1),
 "gateway-47.4.10-iron-3.15.6":dict(forge="47.4.10",iron="1.20.1-3.15.6",lib="1.20.1-1.0.2",portable=True,namespaces="school_equipment_gateway",init_script="tools/gateway_fixture.gradle",expected_tests=11),
 "yay-47.4.10-iron-3.15.6":dict(forge="47.4.10",iron="1.20.1-3.15.6",lib="1.20.1-1.0.2",portable=True,expected_tests=127),
 "historical-full-3.4.0":dict(forge="47.2.20",iron="1.20.1-3.4.0",lib=None,portable=True,historical=True,iron_modrinth="5N3s3wn6",caelus_modrinth="fs9CeXYZ",expected_tests=46),
 "historical-full-3.4.0.11":dict(forge="47.4.0",iron="1.20.1-3.4.0.11",lib=None,portable=True,historical=True,expected_tests=46),
 "core-47.4.28":dict(forge="47.4.28",iron="1.20.1-3.16.3",lib="1.20.1-2.2.0",portable=True,expected_tests=127),
 "expanded-47.4.28":dict(forge="47.4.28",iron="1.20.1-3.16.3",lib="1.20.1-2.2.0",portable=False,expected_tests=1962),
 "content-47.4.10":dict(forge="47.4.10",iron="1.20.1-3.16.3",lib="1.20.1-2.2.0",portable=False,content=True,expected_tests=1966),
 "legacy-iron-3.15.0":dict(forge="47.4.0",iron="1.20.1-3.15.0",lib=None,portable=True,expected_tests=127),
 "legacy-iron-3.15.2":dict(forge="47.4.0",iron="1.20.1-3.15.2",lib=None,portable=True,expected_tests=127),
 "core-47.4.0":dict(forge="47.4.0",iron="1.20.1-3.16.3",lib="1.20.1-2.2.0",portable=True,expected_tests=127),
 "legacy-iron-3.15.6":dict(forge="47.4.0",iron="1.20.1-3.15.6",lib="1.20.1-1.1.0",portable=True,expected_tests=127),
 "expanded-47.4.10":dict(forge="47.4.10",iron="1.20.1-3.16.3",lib="1.20.1-2.2.0",portable=False,expected_tests=1962),
 "expanded-47.4.23":dict(forge="47.4.23",iron="1.20.1-3.16.3",lib="1.20.1-2.2.0",portable=False,expected_tests=1962),
}

def native_preflight(spec):
 """Check the selected Iron/IronsLib native Forge, Minecraft and mutual ranges.
 Other addon dependencies and Jar-in-Jar selection remain runtime concerns.
 """
 folders=[ROOT.parent,ROOT.parents[2]/'magic play test/mods',ROOT/'build/compatibility-libs']
 selected=[('irons_spellbooks',spec['iron'])]
 if spec.get('lib'):selected.append(('irons_lib',spec['lib']))
 records=[];issues=[];versions={'forge':spec['forge'],'minecraft':'1.20.1'}
 for mod_id,requested in selected:
  filename=mod_id+'-'+requested+'.jar'
  path=next((folder/filename for folder in folders if (folder/filename).is_file()),None)
  if path is None:raise RuntimeError('Native profile archive missing: '+filename)
  with zipfile.ZipFile(path) as z:
   meta=tomllib.loads(z.read('META-INF/mods.toml').decode('utf-8-sig'))
   mod=next(m for m in meta['mods'] if m['modId']==mod_id)
   version=str(mod['version'])
   if version=='${file.jarVersion}':
    manifest=z.read('META-INF/MANIFEST.MF').decode('utf-8').replace('\r\n ','')
    version=next((line.split(': ',1)[1] for line in manifest.splitlines() if line.startswith('Implementation-Version: ')),'')
   if not version or '${' in version:issues.append(dict(mod=mod_id,reason='Native version unresolved'))
   versions[mod_id]=version
   records.append(dict(mod=mod_id,version=version,path=str(path),sha256=hashlib.sha256(path.read_bytes()).hexdigest(),dependencies=meta.get('dependencies',{}).get(mod_id,[])))
 checks=[]
 for record in records:
  for dep in record['dependencies']:
   id=dep['modId']
   if id not in {'forge','minecraft','irons_spellbooks','irons_lib'}:continue
   if id not in versions:
    if dep.get('mandatory',False):issues.append(dict(mod=record['mod'],dependency=id,reason='Required native dependency absent'))
    continue
   checks.append(dict(mod=record['mod'],dependency=id,range=dep.get('versionRange','[0,)'),installed=versions[id]))
 for check,accepted in zip(checks,maven_probe([(c['range'],c['installed']) for c in checks])):
  check['accepted']=accepted
  if accepted!='true':issues.append(dict(check,reason='Native declared range rejected or unresolved'))
 return dict(passed=not issues,archives=records,checks=checks,issues=issues,scope=native_preflight.__doc__)

def evidence(log,code,expected):
 counts=[int(n) for n in re.findall(r"All (\d+) required tests passed",log)]
 return code==0 and "BUILD SUCCESSFUL" in log and counts==[expected] and not re.search(r"\d+ required tests failed",log)

def source_hash():
 digest=hashlib.sha256()
 for p in sorted([ROOT/"build.gradle",ROOT/"gradle.properties",*list((ROOT/"src/main").rglob("*.java")),*list((ROOT/"src/compat").rglob("*.java")),*list((ROOT/"src/main/resources").rglob("*"))]):
  if p.is_file():digest.update(str(p.relative_to(ROOT)).encode());digest.update(p.read_bytes())
 return digest.hexdigest()

def main():
 parser=argparse.ArgumentParser(description=__doc__);parser.add_argument("profile",choices=PROFILES);parser.add_argument("--offline",action="store_true");a=parser.parse_args();spec=PROFILES[a.profile]
 native=native_preflight(spec)
 if not native['passed']:parser.error('Native profile rejected before Gradle launch: '+json.dumps(native['issues']))
 wrappers=sorted((Path.home()/".gradle/wrapper/dists/gradle-8.8-bin").glob("*/gradle-8.8/bin/gradle.bat"));jdks=sorted((Path.home()/".gradle/jdks").glob("*/jdk-17*/bin/java.exe"))
 if not wrappers or not jdks:parser.error("Local Gradle 8.8 and Java 17 are required")
 suffix=a.profile+"-"+str(time.time_ns());directory=ROOT/"build/compatibility-runs"/suffix;directory.mkdir(parents=True)
 argv=[str(wrappers[0]),"runGameTestServer","-Pforge_version="+spec["forge"],"-PironSpellsVersion="+spec["iron"],"-PgameTestWorkDir="+str(directory),"-PincludeSpecs=false","-PincludeIcy=false","-PincludeEcho=false","-PincludeVoidManifest=false"]
 if spec.get("iron_modrinth"):argv.append("-PironModrinthVersion="+spec["iron_modrinth"])
 if spec.get("caelus_modrinth"):argv.append("-PcaelusModrinthVersion="+spec["caelus_modrinth"])
 if spec.get("lib_modrinth"):argv.append("-PironLibModrinthVersion="+spec["lib_modrinth"])
 if spec.get("init_script"):argv.extend(["--init-script",spec["init_script"]])
 if spec["lib"]:argv.append("-PironLibVersion="+spec["lib"])
 else:argv.append("-PincludeIronLib=false")
 if spec.get("content"):argv.extend(["-PincludeContentBatch=true","-PgameTestNamespaces=school_equipment_complements,school_equipment_content"])
 if spec.get("historical"):argv.extend(["-PportableRuntime=true","-PgameTestNamespaces=school_equipment_iron34"])
 elif spec["portable"]:argv.extend(["-PportableRuntime=true","-PgameTestNamespaces="+spec.get("namespaces","school_equipment_portability")])
 if a.offline:argv.append("--offline")
 env=dict(os.environ,JAVA_HOME=str(jdks[0].parent.parent));before=source_hash()
 with (directory/"gradle.log").open("w",encoding="utf-8") as stream:run=subprocess.run(argv,cwd=ROOT,env=env,stdout=stream,stderr=subprocess.STDOUT)
 log=(directory/"gradle.log").read_text(encoding="utf-8",errors="replace");unchanged=before==source_hash();passed=evidence(log,run.returncode,spec["expected_tests"]) and unchanged
 failures=re.findall(r'LogTestReporter\]: (.+?) failed! (.*)',log)
 completed=re.findall(r'All (\d+) required tests passed',log)
 result=dict(profile=a.profile,**spec,passed=passed,reported_pass_counts=[int(n) for n in completed],test_failures=[dict(test=name,reason=reason) for name,reason in failures],gradle_exit_code=run.returncode,source_unchanged=unchanged,source_sha256=before,fixture=str(directory),native_preflight=native,scope="Historical full-mod fixture with native-family tests" if spec.get("historical") else "Core fixture only" if spec["portable"] else "Expanded curated addon fixture; documented exclusions apply",live_client_full_pack="pending")
 (directory/"RESULT.json").write_text(json.dumps(result,indent=2)+"\n",encoding="utf-8");print(json.dumps(result,indent=2))
 if not passed:raise SystemExit(1)
if __name__=="__main__":main()
