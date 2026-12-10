"""Test candidate combinations sequentially; never installs or changes profile metadata."""
from pathlib import Path
import argparse,json,subprocess,sys

ROOT=Path(__file__).resolve().parents[1]

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('packs',type=int,nargs='+');parser.add_argument('--timeout',type=int,default=900)
    parser.add_argument('--export-living-entity',action='store_true')
    args=parser.parse_args();results=[]
    for n in args.packs:
        plan=ROOT/f'build/addon-backports/PACK{n}_OVERRIDES.json';assert plan.is_file()
        print('Testing isolated restoration combination, Pack',n,flush=True)
        command=[sys.executable,str(ROOT/'tools/probe_production_client.py'),str(n),'--timeout',str(args.timeout),'--candidate-overrides',str(plan)]
        if args.export_living_entity:command.append('--export-living-entity')
        run=subprocess.run(command,cwd=ROOT,capture_output=True,text=True)
        if run.returncode:
            print(run.stdout,run.stderr,flush=True);raise SystemExit(run.returncode)
        result=json.loads(run.stdout);results.append(result)
        print('Pack',n,result['status'],result['seconds'],'seconds',flush=True)
        out=ROOT/'build/addon-backports/RESTORATION_PROBES.json'
        old=json.loads(out.read_text()) if out.exists() else []
        old.append(result);out.write_text(json.dumps(old,indent=2)+'\n')
        if result['status']!='title_screen_confirmed':
            print('Restoration queue paused for repair:',result['directory'],flush=True);break

if __name__=='__main__':main()
