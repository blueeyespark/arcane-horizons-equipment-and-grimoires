"""Isolated installed-addon acceptance; never modifies reference modpacks."""
import argparse,hashlib,json,os,re,subprocess,time
from pathlib import Path
from run_compatibility_profile import ROOT,PROFILES,native_preflight,source_hash,evidence

def main():
 p=argparse.ArgumentParser();p.add_argument('provider',choices=['ars','fungus']);a=p.parse_args()
 selected={'ars':['ars_nouveau-1.20.1-4.12.7-all.jar','ars_nouveau_spellbooks-1.0.4.jar'],
           'fungus':['spore_1.20.1_2.2.0j.jar','ff-fungus-1.7.1-forge-1.20.1.jar']}[a.provider]
 paths=[ROOT.parents[2]/'magic play test/mods'/n for n in selected]
 hashes={str(p):hashlib.sha256(p.read_bytes()).hexdigest() for p in paths}
 spec=dict(PROFILES['core-47.4.0'],forge='47.4.10');native=native_preflight(spec);assert native['passed']
 out=ROOT/'build/iron-content-batch-2'/(a.provider+'-'+str(time.time_ns()));out.mkdir(parents=True)
 gradle=next((Path.home()/'.gradle/wrapper/dists/gradle-8.8-bin').glob('*/gradle-8.8/bin/gradle.bat'))
 java=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/java.exe'))
 namespace='school_equipment_arsbatch' if a.provider=='ars' else 'school_equipment_fungusbatch'
 expected=130 if a.provider=='ars' else 129
 args=[str(gradle),'runGameTestServer','--init-script','tools/next_content_fixture.gradle','-PnextContentProvider='+a.provider,
  '-Pforge_version=47.4.10','-PironSpellsVersion=1.20.1-3.16.3','-PironLibVersion=1.20.1-2.2.0',
  '-PportableRuntime=true','-PgameTestNamespaces=school_equipment_portability,'+namespace,'-PgameTestWorkDir='+str(out)]
 before=source_hash()
 fixture_inputs=[ROOT/'tools/next_content_fixture.gradle',*sorted((ROOT/'tools/fixtures/next_content').rglob('*.java'))]
 fixtures={str(p.relative_to(ROOT)):hashlib.sha256(p.read_bytes()).hexdigest() for p in fixture_inputs}
 with (out/'gradle.log').open('w',encoding='utf-8') as stream:
  run=subprocess.run(args,cwd=ROOT,env=dict(os.environ,JAVA_HOME=str(java.parent.parent)),stdout=stream,stderr=subprocess.STDOUT)
 log=(out/'gradle.log').read_text(encoding='utf-8',errors='replace')
 fixtures_unchanged=all(hashlib.sha256((ROOT/p).read_bytes()).hexdigest()==v for p,v in fixtures.items())
 passed=evidence(log,run.returncode,expected) and before==source_hash() and fixtures_unchanged and all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==v for p,v in hashes.items())
 result=dict(provider=a.provider,passed=passed,expected_tests=expected,reported_pass_counts=[int(n) for n in re.findall(r'All (\d+) required tests passed',log)],
  gradle_exit_code=run.returncode,source_unchanged=before==source_hash(),fixture_inputs=fixtures,fixtures_unchanged=fixtures_unchanged,
  source_sha256=before,inputs=hashes,native_preflight=native,
  scope='Installed-archive headless content/import/persistence checks. Native casting costs, visuals and multiplayer pending.',log=str(out/'gradle.log'))
 (out/'RESULT.json').write_text(json.dumps(result,indent=2),encoding='utf-8');print(json.dumps(dict(passed=passed,receipt=str(out/'RESULT.json'))))
 if not passed:raise SystemExit(1)

if __name__=='__main__':main()
