"""Run isolated Order Quarter 1.0.4 content acceptance without changing a pack."""
from pathlib import Path
import hashlib,json,os,subprocess,time
from run_compatibility_profile import ROOT,PROFILES,native_preflight,source_hash,evidence

def main():
    spec=dict(PROFILES['core-47.4.0'],forge='47.4.10')
    native=native_preflight(spec)
    assert native['passed'],native['issues']
    addon=ROOT.parents[2]/'magic play test/mods/order_quarter_spell-1.0.4.jar'
    digest=hashlib.sha256(addon.read_bytes()).hexdigest()
    out=ROOT/'build/iron-content-batch-1'/('oqs-fixture-'+str(time.time_ns()));out.mkdir(parents=True)
    gradle=next((Path.home()/'.gradle/wrapper/dists/gradle-8.8-bin').glob('*/gradle-8.8/bin/gradle.bat'))
    java=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/java.exe'))
    args=[str(gradle),'runGameTestServer','--init-script','tools/order_quarter_fixture.gradle',
        '-Pforge_version=47.4.10','-PironSpellsVersion=1.20.1-3.16.3','-PironLibVersion=1.20.1-2.2.0',
        '-PportableRuntime=true','-PgameTestNamespaces=school_equipment_portability,school_equipment_oqs',
        '-PgameTestWorkDir='+str(out)]
    before=source_hash()
    with (out/'gradle.log').open('w',encoding='utf-8') as stream:
        run=subprocess.run(args,cwd=ROOT,env=dict(os.environ,JAVA_HOME=str(java.parent.parent)),stdout=stream,stderr=subprocess.STDOUT)
    log=(out/'gradle.log').read_text(encoding='utf-8',errors='replace')
    passed=evidence(log,run.returncode,130) and before==source_hash() and digest==hashlib.sha256(addon.read_bytes()).hexdigest()
    result=dict(passed=passed,expected_tests=130,source_sha256=before,addon_path=str(addon),addon_sha256=digest,
        native_preflight=native,log=str(out/'gradle.log'),fixture_exclusion='Addon-bundled development GameTest holders excluded from this official-mappings fixture; gameplay classes/resources unchanged.',scope='Installed Order Quarter 1.0.4: exact-tier import of every enabled registered spell, dynamic school and orb metadata plus core regression. Casting, visuals, acquisition, multiplayer and other versions pending.')
    (out/'RESULT.json').write_text(json.dumps(result,indent=2),encoding='utf-8')
    print(json.dumps(dict(passed=passed,receipt=str(out/'RESULT.json'),scope=result['scope'])))
    if not passed:raise SystemExit(1)

if __name__=='__main__':main()
