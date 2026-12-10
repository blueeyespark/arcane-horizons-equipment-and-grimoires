"""Exercise each original workstation provider alone and together; isolated disposable worlds only."""
from pathlib import Path
import argparse,hashlib,json,os,shutil,subprocess,time
from run_compatibility_profile import ROOT,PROFILES,source_hash,evidence,native_preflight

def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()
def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--mode',choices=['mundo','more','both','all'],default='all');parser.add_argument('--offline',action='store_true');args=parser.parse_args()
    audit=json.loads((ROOT/'build/disabled-compatibility-status/AUDIT.json').read_text());originals=[]
    libs=ROOT/'build/compatibility-libs';libs.mkdir(exist_ok=True)
    for mid in ('mundomagis','more_magic'):
        row=next(q for p in audit['profiles'] for q in p['quarantined'] if mid in q['mod_ids']);original=Path(row['original']);assert sha(original)==row['sha256']
        target=libs/row['name']
        if target.exists():assert sha(target)==row['sha256']
        else:shutil.copy2(original,target)
        originals.append(dict(mod=mid,path=str(target),sha256=sha(target)))
    spec=dict(forge='47.4.10',iron='1.20.1-3.16.3',lib='1.20.1-2.2.0');native=native_preflight(spec);assert native['passed']
    gradle=next((Path.home()/'.gradle/wrapper/dists/gradle-8.8-bin').glob('*/gradle-8.8/bin/gradle.bat'))
    java=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/java.exe'))
    before=source_hash();results=[]
    out=ROOT/'build/shared-workstation/real-providers';out.mkdir(exist_ok=True)
    modes=['mundo','more','both'] if args.mode=='all' else [args.mode]
    for mode in modes:
        folder=out/(mode+'-'+str(time.time_ns()));folder.mkdir()
        argv=[str(gradle),'runGameTestServer','-Pforge_version='+spec['forge'],'-PironSpellsVersion='+spec['iron'],
            '-PironLibVersion='+spec['lib'],'-PportableRuntime=true','-PgameTestNamespaces=school_equipment_portability',
            '-PgameTestWorkDir='+str(folder),'-PworkstationProviders='+mode]
        if args.offline:argv.append('--offline')
        print('Running original providers:',mode,flush=True)
        with (folder/'gradle.log').open('w',encoding='utf-8') as log:run=subprocess.run(argv,cwd=ROOT,env=dict(os.environ,JAVA_HOME=str(java.parent.parent)),stdout=log,stderr=subprocess.STDOUT)
        text=(folder/'gradle.log').read_text(errors='replace');expected=PROFILES['core-47.4.28']['expected_tests']
        passed=evidence(text,run.returncode,expected) and source_hash()==before
        row=dict(mode=mode,passed=passed,source_sha256=before,expected_tests=expected,gradle_exit_code=run.returncode,
            directory=str(folder.relative_to(ROOT)),original_archives=[r for r in originals if mode=='both' or r['mod']==('mundomagis' if mode=='mundo' else 'more_magic')],
            native_preflight=native,scope='Original dedicated-server providers, disposable GameTest world and native work/restock path; automatic daily scheduling, client rendering, saves and multiplayer need separate acceptance.')
        assert all(sha(Path(r['path']))==r['sha256'] for r in originals)
        (folder/'RESULT.json').write_text(json.dumps(row,indent=2)+'\n');results.append(row)
        (out/'RESULTS.json').write_text(json.dumps(dict(source_sha256=before,results=results,all_three_original_modes_passed=len(results)==3 and all(r['passed'] for r in results)),indent=2)+'\n')
        print(mode,'PASS' if passed else 'FAIL',str(folder.relative_to(ROOT)),flush=True)
        if not passed:raise SystemExit(1)
if __name__=='__main__':main()
