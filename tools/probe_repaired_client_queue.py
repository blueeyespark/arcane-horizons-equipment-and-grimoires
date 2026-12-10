"""Run isolated production clients serially, respecting the native-memory lock."""
from pathlib import Path
import argparse,json,msvcrt,subprocess,sys,time
ROOT=Path(__file__).resolve().parents[1]

def wait_for_client():
 path=ROOT/'build/production-client-probes/active-client.lock'
 while path.exists():
  with path.open('r+b') as stream:
   try:msvcrt.locking(stream.fileno(),msvcrt.LK_NBLCK,1)
   except OSError:time.sleep(5);continue
   msvcrt.locking(stream.fileno(),msvcrt.LK_UNLCK,1);return

def main():
 parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('packs',type=int,nargs='+');parser.add_argument('--timeout',type=int,default=900);args=parser.parse_args()
 for pack in args.packs:
  wait_for_client();print('Starting sequential client probe',pack,flush=True)
  subprocess.run([sys.executable,str(ROOT/'tools/probe_production_client.py'),str(pack),'--timeout',str(args.timeout)],cwd=ROOT,check=True)
  result=max((ROOT/'build/production-client-probes').glob(f'pack-{pack}-*/RESULT.json'),key=lambda p:p.stat().st_mtime)
  state=json.loads(result.read_text())
  subprocess.run([sys.executable,str(ROOT/'tools/record_client_repair_status.py')],cwd=ROOT,check=True)
  if state.get('status')!='title_screen_confirmed':
   print('Queue paused for review:',pack,state.get('status','probe infrastructure incomplete'),flush=True);return
if __name__=='__main__':main()
