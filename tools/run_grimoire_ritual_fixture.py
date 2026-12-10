"""Native Yay-family ritual and core checks. Does not install or alter a pack."""
import hashlib,json,os,re,subprocess,time
from pathlib import Path
from run_compatibility_profile import ROOT,PROFILES,native_preflight,source_hash,evidence
def main():
 spec=PROFILES['yay-47.4.10-iron-3.15.6'];native=native_preflight(spec);assert native['passed']
 out=ROOT/'build/grimoire-ritual'/('fixture-'+str(time.time_ns()));out.mkdir(parents=True)
 gradle=next((Path.home()/'.gradle/wrapper/dists/gradle-8.8-bin').glob('*/gradle-8.8/bin/gradle.bat'))
 java=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/java.exe'))
 args=[str(gradle),'runGameTestServer','--offline','--init-script','tools/grimoire_ritual_fixture.gradle',
  '-Pforge_version='+spec['forge'],'-PironSpellsVersion='+spec['iron'],'-PironLibVersion='+spec['lib'],
  '-PportableRuntime=true','-PgameTestNamespaces=school_equipment_portability,school_equipment_ritual','-PgameTestWorkDir='+str(out)]
 before=source_hash()
 with (out/'gradle.log').open('w',encoding='utf-8') as stream:
  run=subprocess.run(args,cwd=ROOT,env=dict(os.environ,JAVA_HOME=str(java.parent.parent)),stdout=stream,stderr=subprocess.STDOUT)
 log=(out/'gradle.log').read_text(encoding='utf-8',errors='replace');unchanged=source_hash()==before
 result=dict(passed=evidence(log,run.returncode,140) and unchanged,expected_tests=140,core_tests=127,ritual_tests=13,
  source_sha256=before,source_unchanged=unchanged,reported_pass_counts=[int(n) for n in re.findall(r'All (\d+) required tests passed',log)],
  native_preflight=native,gradle_exit_code=run.returncode,log=str(out/'gradle.log'),scope='Yay native core plus actual pedestal ritual. Full client/REI visuals and installed-pack gameplay pending.')
 (out/'RESULT.json').write_text(json.dumps(result,indent=2),encoding='utf-8');print(json.dumps(dict(passed=result['passed'],receipt=str(out/'RESULT.json'))))
 if not result['passed']:raise SystemExit(1)
if __name__=='__main__':main()
