"""Run the six selected native families sequentially; never equate fixtures to full-pack acceptance."""
from pathlib import Path
import argparse,json,subprocess,sys,time
from run_compatibility_profile import ROOT,PROFILES,source_hash
PROFILES_FOR_PACKS=['content-47.4.10','core-47.4.28','legacy-iron-3.15.6','legacy-iron-3.15.0','historical-full-3.4.0.11','historical-full-3.4.0']
def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--offline',action='store_true');args=parser.parse_args()
    before=source_hash();rows=[];out=ROOT/'build/six-pack-native-port-progress.json'
    for number,profile in enumerate(PROFILES_FOR_PACKS,1):
        matches=sorted((ROOT/'build/compatibility-runs').glob(profile+'-*/RESULT.json'),key=lambda p:p.stat().st_mtime,reverse=True)
        existing=next((r for p in matches if (r:=json.loads(p.read_text())).get('source_sha256')==before and r.get('passed') and r.get('expected_tests')==PROFILES[profile]['expected_tests']),None)
        if existing is None:
            log=ROOT/'build'/('six-pack-port-'+profile+'.log')
            print('Running pack',number,profile,flush=True)
            command=[sys.executable,str(ROOT/'tools/run_compatibility_profile.py'),profile]
            if args.offline:command.append('--offline')
            with log.open('w',encoding='utf-8') as stream:process=subprocess.run(command,cwd=ROOT,stdout=stream,stderr=subprocess.STDOUT)
            matches=sorted((ROOT/'build/compatibility-runs').glob(profile+'-*/RESULT.json'),key=lambda p:p.stat().st_mtime,reverse=True)
            existing=json.loads(matches[0].read_text()) if matches else dict(profile=profile,passed=False)
        rows.append(dict(pack=number,**existing))
        record=dict(source_sha256=before,source_unchanged=before==source_hash(),native_fixture_results=rows,all_six_native_fixtures_passed=len(rows)==6 and all(r['passed'] for r in rows),full_six_pack_ready=False,scope='Native-family full-mod fixtures; curated addons only in pack 1 fixture. Installed full-pack addon combinations and client gameplay are not certified.')
        out.write_text(json.dumps(record,indent=2)+'\n')
        print('Pack',number,'PASS' if existing['passed'] else 'FAIL',flush=True)
        if not existing['passed'] or before!=source_hash():raise SystemExit(1)
if __name__=='__main__':main()
