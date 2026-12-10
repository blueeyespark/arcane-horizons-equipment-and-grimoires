"""Run only the shared container/orb backend against historical Iron; NOT full-mod certification."""
import argparse,hashlib,json,os,subprocess,time
from pathlib import Path
from run_compatibility_profile import evidence
ROOT=Path(__file__).resolve().parents[1];PROBE=ROOT/"tools/legacy-container-probe"
def fingerprint():
 files=list((ROOT/"src/compat").rglob("*.java"))+list(PROBE.rglob("*.java"))+[PROBE/"build.gradle",PROBE/"gradle.properties",PROBE/"src/main/resources/META-INF/mods.toml"]
 files += [ROOT/"src/main/java/com/blueeyespark/schoolequipment/bridge/iron"/n for n in ["NativeSpellContainers.java","NativeOrbCatalog.java","NativeUpgradeEntries.java","NativeUpgradeView.java","NativeUpgradeState.java","NativeOrbDefinitions.java","NativeSchoolDefinitions.java","NativeSpellLearning.java","NativeSpellBook.java","NativeImbuableArmorItem.java","SpellbookBonus.java","IronSpellContainerAdapter.java","IronSpellSnapshot.java"]]
 files += [ROOT/"src/main/java/com/blueeyespark/schoolequipment/gametest"/n for n in ["NativeSchoolDefinitionChecks.java","NativeSpellLearningChecks.java","NativeEquipmentChecks.java","NativeEquipmentFixtures.java","NativeUpgradeStateChecks.java"]]
 h=hashlib.sha256()
 for p in sorted(files):h.update(str(p.relative_to(ROOT)).encode());h.update(p.read_bytes())
 return h.hexdigest()
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument("--forge",default="47.2.20");p.add_argument("--iron",default="1.20.1-3.4.0");p.add_argument("--offline",action="store_true");a=p.parse_args()
 gradle=next((Path.home()/".gradle/wrapper/dists/gradle-8.8-bin").glob("*/gradle-8.8/bin/gradle.bat"));java=next((Path.home()/".gradle/jdks").glob("*/jdk-17*/bin/java.exe"))
 dest=ROOT/"build/legacy-container-runs"/(a.iron+"-"+str(time.time_ns()));dest.mkdir(parents=True)
 cmd=[str(gradle),"-p",str(PROBE),"runGameTestServer","-Pforge_version="+a.forge,"-PironSpellsVersion="+a.iron,"-PgameTestWorkDir="+str(dest)]
 if a.offline:cmd.append("--offline")
 before=fingerprint()
 with (dest/"gradle.log").open("w",encoding="utf-8") as stream:r=subprocess.run(cmd,cwd=ROOT,env=dict(os.environ,JAVA_HOME=str(java.parent.parent)),stdout=stream,stderr=subprocess.STDOUT)
 unchanged=before==fingerprint();passed=unchanged and evidence((dest/"gradle.log").read_text(encoding="utf-8",errors="replace"),r.returncode,22)
 result=dict(forge=a.forge,iron=a.iron,required_tests=22,passed=passed,source_unchanged=unchanged,source_sha256=before,gradle_exit_code=r.returncode,fixture=str(dest),scope=__doc__)
 (dest/"RESULT.json").write_text(json.dumps(result,indent=2)+"\n",encoding="utf-8");print(json.dumps(result,indent=2))
 if not passed:raise SystemExit(1)
if __name__=="__main__":main()
