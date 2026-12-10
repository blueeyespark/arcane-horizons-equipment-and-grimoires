"""Verify remaining native equipment API targets sequentially; main Gradle output is shared."""
from pathlib import Path
import subprocess,sys
root=Path(__file__).resolve().parents[1]
for profile in ['legacy-iron-3.15.2','legacy-iron-3.15.6','core-47.4.28']:
    print('START '+profile,flush=True)
    with (root/'build'/('native-equipment-'+profile+'.log')).open('w',encoding='utf-8') as log:
        result=subprocess.run([sys.executable,str(root/'tools/run_compatibility_profile.py'),profile],cwd=root,stdout=log,stderr=subprocess.STDOUT)
    print(('PASS ' if result.returncode==0 else 'FAIL ')+profile,flush=True)
    if result.returncode:raise SystemExit(result.returncode)
