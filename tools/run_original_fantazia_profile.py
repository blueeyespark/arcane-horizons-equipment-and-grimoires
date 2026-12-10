"""Run original Fantazia/Chronomancy native policy transactions in an isolated server."""
from pathlib import Path
import json,os,shutil,subprocess,time
from run_compatibility_profile import ROOT,source_hash,evidence
from check_shared_workstation_script import sha

def main():
    audit=json.loads((ROOT/'build/disabled-compatibility-status/AUDIT.json').read_text())
    row=next(q for p in audit['profiles'] for q in p['quarantined'] if 'fantazia' in q['mod_ids'])
    sources=[Path(row['original']),ROOT.parents[2]/'magic play test/mods/Chronomancy-forge-1.20.1-1.4.jar']
    names=['fantazia-1.5.0-1.20.1.jar',sources[1].name];libs=ROOT/'build/compatibility-libs';libs.mkdir(exist_ok=True)
    originals=[]
    for source,name in zip(sources,names):
        target=libs/name
        if target.exists():assert sha(target)==sha(source)
        else:shutil.copy2(source,target)
        originals.append(dict(original=str(source),sha256=sha(source),staged=str(target)))
    folder=ROOT/'build/fantazia-composition'/('native-'+str(time.time_ns()));folder.mkdir()
    gradle=next((Path.home()/'.gradle/wrapper/dists/gradle-8.8-bin').glob('*/gradle-8.8/bin/gradle.bat'));java=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/java.exe'))
    before=source_hash();command=[str(gradle),'runGameTestServer','-Pforge_version=47.4.10','-PironSpellsVersion=1.20.1-3.16.3','-PironLibVersion=1.20.1-2.2.0','-PportableRuntime=true','-PfantaziaProviders=both','-PgameTestNamespaces=school_equipment_fantazia','-PgameTestWorkDir='+str(folder),'--offline']
    print('Running original Fantazia + Chronomancy native healing policies',flush=True)
    with (folder/'gradle.log').open('w',encoding='utf-8') as log:run=subprocess.run(command,cwd=ROOT,env=dict(os.environ,JAVA_HOME=str(java.parent.parent)),stdout=log,stderr=subprocess.STDOUT)
    text=(folder/'gradle.log').read_text(errors='replace');passed=evidence(text,run.returncode,8) and source_hash()==before
    assert all(sha(Path(row['original']))==row['sha256']==sha(Path(row['staged'])) for row in originals)
    result=dict(passed=passed,source_sha256=before,expected_tests=8,gradle_exit_code=run.returncode,originals=originals,scope='Original native healing transactions, temporal amount composition, particle registry identities and server hatchet windup/release; render operation-chain and full client acceptance remain separate.')
    (folder/'RESULT.json').write_text(json.dumps(result,indent=2)+'\n');print(json.dumps(dict(passed=passed,directory=str(folder.relative_to(ROOT)))))
    if not passed:raise SystemExit(1)
if __name__=='__main__':main()
