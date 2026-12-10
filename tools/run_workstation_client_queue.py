"""Test pending original workstation providers sequentially; restore only accepted inventories."""
from pathlib import Path
import argparse,json,subprocess,sys
from run_compatibility_profile import ROOT,source_hash
from plan_workstation_client_trials import trial_output

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--apply',action='store_true');parser.add_argument('--timeout',type=int,default=1200,help='Seconds allowed for each large full-pack resource reload');args=parser.parse_args()
    assert 60<=args.timeout<=3600,'Client timeout must be between 60 and 3600 seconds'
    candidate=json.loads((ROOT/'build/native-port-candidates.json').read_text());out=trial_output(candidate['version']);plan=json.loads((out/'PLAN.json').read_text());current=source_hash();assert plan['source_sha256']==current
    results=[]
    for row in plan['trials']:
        pack=row['pack'];accepted=out/f'PACK{pack}_ACCEPTANCE.json'
        if accepted.exists():
            previous=json.loads(accepted.read_text())
            if previous['source_sha256']==current and previous.get('installed'):
                results.append(dict(pack=pack,status='already_restored',probe=previous['probe']));continue
            if previous['source_sha256']==current and previous['result']['status']=='new_world_data_screen_confirmed':
                command=[sys.executable,str(ROOT/'tools/record_workstation_client_trial.py'),str(ROOT/previous['probe'])]
                if args.apply:command.append('--apply')
                checked=subprocess.run(command,cwd=ROOT,capture_output=True,text=True)
                (out/f'PACK{pack}_RECORD.log').write_text(checked.stdout+checked.stderr)
                assert checked.returncode==0,checked.stdout+checked.stderr
                results.append(dict(pack=pack,status='reused_exact_accepted_trial',probe=previous['probe'],restored=args.apply and row.get('needs_restoration',True)));continue
        assert source_hash()==current
        probes=ROOT/'build/production-client-probes';before={p.name for p in probes.glob(f'pack-{pack}-*')}
        print('Starting exact original workstation client trial:',pack,flush=True)
        command=[sys.executable,str(ROOT/'tools/probe_production_client.py'),str(pack),'--timeout',str(args.timeout),'--candidate-overrides',row['overrides'],'--verify-new-world-data','--capture-registries']
        with (out/f'PACK{pack}_QUEUE.log').open('w',encoding='utf-8') as log:run=subprocess.run(command,cwd=ROOT,stdout=log,stderr=subprocess.STDOUT)
        fresh=[p for p in probes.glob(f'pack-{pack}-*') if p.name not in before]
        assert len(fresh)==1,'Ambiguous or missing isolated trial';probe=fresh[0]
        if not (probe/'RESULT.json').exists():
            results.append(dict(pack=pack,status='probe_infrastructure_failed',probe=str(probe.relative_to(ROOT)),passed=False,restored=False,exit_code=run.returncode,log=str((out/f'PACK{pack}_QUEUE.log').relative_to(ROOT))))
            (out/'QUEUE.json').write_text(json.dumps(dict(source_sha256=current,results=results,scope='Exact client trials; infrastructure failures are not startup acceptance.'),indent=2)+'\n')
            raise SystemExit('Client probe failed before producing a result; inspect its preserved queue log')
        result=json.loads((probe/'RESULT.json').read_text())
        success=run.returncode==0 and result['status']=='new_world_data_screen_confirmed' and current==source_hash()
        record=dict(pack=pack,status=result['status'],probe=str(probe.relative_to(ROOT)),passed=success,restored=False)
        results.append(record)
        if success:
            command=[sys.executable,str(ROOT/'tools/record_workstation_client_trial.py'),str(probe)]
            if args.apply:command.append('--apply')
            checked=subprocess.run(command,cwd=ROOT,capture_output=True,text=True)
            (out/f'PACK{pack}_RECORD.log').write_text(checked.stdout+checked.stderr)
            success=checked.returncode==0;record['recorded']=success;record['restored']=success and args.apply and row.get('needs_restoration',True)
        (out/'QUEUE.json').write_text(json.dumps(dict(source_sha256=current,results=results,scope='Exact client startup/default fresh-world setup and original-archive restoration only; no gameplay certification.'),indent=2)+'\n')
        print('Pack',pack,'PASS' if success else 'FAIL',record['status'],'restored:',record['restored'],flush=True)
        if not success:raise SystemExit(1)
if __name__=='__main__':main()
