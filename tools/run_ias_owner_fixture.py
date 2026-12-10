"""Test actual patched IAS summon constructors, native goals and persistence; no pack installation."""
from pathlib import Path
import argparse,hashlib,json,os,shutil,subprocess,time
from run_compatibility_profile import ROOT,PROFILES,source_hash,evidence

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--profile',choices=['expanded-47.4.10','core-47.4.28','legacy-iron-3.15.6','legacy-iron-3.15.0'],default='expanded-47.4.10')
    args=parser.parse_args();spec=PROFILES[args.profile]
    record=next(r for r in json.loads((ROOT/'build/addon-backports/CANDIDATES.json').read_text()) if 'summon-owner-supplier' in r['modes'])
    candidate=Path(record['candidate'])
    assert hashlib.sha256(candidate.read_bytes()).hexdigest()==record['candidate_sha256']
    libs=ROOT/'build/compatibility-libs';libs.mkdir(exist_ok=True)
    shutil.copy2(candidate,libs/'ias_spellbooks-ahowner-1.1.0.jar')
    dependency=next(r for r in json.loads((ROOT/'build/addon-backports/CANDIDATES.json').read_text()) if 'illage-dist-factory' in r['modes'])
    dependency_path=Path(dependency['candidate'])
    assert hashlib.sha256(dependency_path.read_bytes()).hexdigest()==dependency['candidate_sha256']
    shutil.copy2(dependency_path,libs/'illageandspillagerespillaged-ahdist-1.2.8.jar')
    fixture=ROOT/'build/addon-candidate-runs'/('ias-owner-'+str(time.time_ns()));fixture.mkdir(parents=True)
    gradle=next((Path.home()/'.gradle/wrapper/dists/gradle-8.8-bin').glob('*/gradle-8.8/bin/gradle.bat'))
    java=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/java.exe'))
    script=ROOT/'tools/ias_owner_fixture.gradle';test=ROOT/'tools/fixtures/ias_owner/IasOwnerGameTests.java'
    before=source_hash();inputs={str(p.relative_to(ROOT)):hashlib.sha256(p.read_bytes()).hexdigest() for p in [script,test]}
    command=[str(gradle),'runGameTestServer','--offline','-I',str(script),'-Pforge_version='+spec['forge'],
             '-PironSpellsVersion='+spec['iron'],'-PportableRuntime=true',
             '-PgameTestNamespaces=ah_ias_owner_fixture','-PgameTestWorkDir='+str(fixture)]
    command.append('-PironLibVersion='+spec['lib'] if spec.get('lib') else '-PincludeIronLib=false')
    with (fixture/'gradle.log').open('w',encoding='utf-8') as stream:
        result=subprocess.run(command,cwd=ROOT,env=dict(os.environ,JAVA_HOME=str(java.parent.parent)),stdout=stream,stderr=subprocess.STDOUT)
    log=(fixture/'gradle.log').read_text(errors='replace')
    passed=evidence(log,result.returncode,1) and source_hash()==before and all(hashlib.sha256((ROOT/p).read_bytes()).hexdigest()==v for p,v in inputs.items())
    report={'passed':passed,'profile':args.profile,'forge':spec['forge'],'iron':spec['iron'],
            'gradle_exit_code':result.returncode,'source_sha256':before,'candidate_sha256':record['candidate_sha256'],
            'dependency_candidate_sha256':dependency['candidate_sha256'],
            'fixture_inputs':inputs,'fixture':str(fixture),'required_tests':1,'installed':False,'scope':__doc__}
    (fixture/'RESULT.json').write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(report,indent=2),flush=True)
    if not passed:raise SystemExit(1)

if __name__=='__main__':main()
