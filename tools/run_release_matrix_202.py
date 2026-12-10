"""Run remaining source-matched release fixtures sequentially (shared Gradle output)."""
from pathlib import Path
import subprocess,sys
ROOT=Path(__file__).resolve().parents[1]
for profile in ['content-47.4.10','legacy-iron-3.15.2','legacy-iron-3.15.6','core-47.4.28']:
    print('START '+profile,flush=True)
    log=ROOT/'build'/('release-202-'+profile+'.log')
    with log.open('w',encoding='utf-8') as out:
        result=subprocess.run([sys.executable,str(ROOT/'tools/run_compatibility_profile.py'),profile],cwd=ROOT,stdout=out,stderr=subprocess.STDOUT)
    print(('PASS ' if result.returncode==0 else 'FAIL ')+profile+' '+str(log),flush=True)
    if result.returncode:raise SystemExit(result.returncode)
