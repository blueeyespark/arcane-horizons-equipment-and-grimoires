"""Execute the publisher candidate in an isolated curated fixture. Never install it into a pack."""
from pathlib import Path
import argparse,hashlib,json,os,shutil,subprocess,time
from run_compatibility_profile import ROOT,PROFILES,source_hash,native_preflight,evidence

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--without-legacy-synergies',action='store_true')
    args=parser.parse_args()
    candidate=ROOT/'build/addon-candidates/traveloptics-7.1.0-1.20.1.jar'
    target=ROOT/'build/compatibility-libs'/candidate.name
    shutil.copy2(candidate,target)
    script=ROOT/'tools/traveloptics_71_fixture.gradle'
    spec=PROFILES['content-47.4.10'];preflight=native_preflight(spec)
    assert preflight['passed']
    before=source_hash();dest=ROOT/'build/addon-candidate-runs'/('traveloptics-7.1.0-'+str(time.time_ns()))
    dest.mkdir(parents=True)
    gradle=next((Path.home()/'.gradle/wrapper/dists/gradle-8.8-bin').glob('*/gradle-8.8/bin/gradle.bat'))
    java=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/java.exe'))
    cmd=[str(gradle),'runGameTestServer','-I',str(script),'-Pforge_version=47.4.10',
         '-PironSpellsVersion=1.20.1-3.16.3','-PironLibVersion=1.20.1-2.2.0',
         '-PincludeSpecs=false','-PincludeIcy=false','-PincludeEcho=false','-PincludeVoidManifest=false',
         '-PincludeContentBatch=true','-PgameTestNamespaces=school_equipment_complements,school_equipment_content',
         '-PgameTestWorkDir='+str(dest)]
    excluded=[]
    expected=spec['expected_tests']
    namespaces='school_equipment_complements,school_equipment_content'
    if args.without_legacy_synergies:
        cmd.append('-PcandidateExcludeLegacySynergies=true')
        excluded=['elemental_synergies 1.0.4-free-trial-edition-without-cs']
        # Four content-batch acceptance tests require the deliberately excluded addon.
        # Keep their failed full-batch run as evidence; this narrower run is the base suite only.
        cmd=[arg for arg in cmd if not arg.startswith('-PgameTestNamespaces=')]
        namespaces='school_equipment_complements'
        cmd.append('-PgameTestNamespaces='+namespaces)
        expected=PROFILES['expanded-47.4.10']['expected_tests']
    with (dest/'gradle.log').open('w',encoding='utf-8') as log:
        result=subprocess.run(cmd,cwd=ROOT,env=dict(os.environ,JAVA_HOME=str(java.parent.parent)),stdout=log,stderr=subprocess.STDOUT)
    log=(dest/'gradle.log').read_text(errors='replace')
    unchanged=before==source_hash()
    passed=unchanged and evidence(log,result.returncode,expected)
    report=dict(candidate=str(candidate),candidate_sha256=hashlib.sha256(candidate.read_bytes()).hexdigest(),
        fixture_override_sha256=hashlib.sha256(script.read_bytes()).hexdigest(),source_sha256=before,
        native_preflight=preflight,passed=passed,required_tests=expected,game_test_namespaces=namespaces,
        excluded_test_namespace='school_equipment_content' if args.without_legacy_synergies else None,
        gradle_exit_code=result.returncode,source_unchanged=unchanged,installed=False,excluded_addons=excluded,fixture=str(dest),scope=__doc__)
    (dest/'RESULT.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(report,indent=2),flush=True)
    if not passed:raise SystemExit(1)

if __name__=='__main__':main()
