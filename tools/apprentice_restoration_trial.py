"""Verify and restore the original pack-2 Apprentice Codex through the shared bridge.

No foreign bytecode changes; exact installed inputs and native callback reachability required.
"""
from pathlib import Path
import argparse,hashlib,json,shutil,subprocess,zipfile
from run_compatibility_profile import ROOT,source_hash
from prepare_casting_composition_trial import JAVA,CP

OUT=ROOT/'build/apprentice-restoration'
PROFILE=ROOT.parents[2]/'magic play test 2'
NAME='apprentice_codex-1.0.0+mc1.20.1.jar'

def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()
def inventory(folder):return {p.name:sha(p) for p in folder.glob('*.jar') if p.name!='ah-startup-observer.jar'}
def manifest():return json.loads((PROFILE/'ARCANE_HORIZONS_TEST_PACK.json').read_text())

def prepare():
    OUT.mkdir(parents=True,exist_ok=True)
    current=manifest();live=inventory(PROFILE/'mods')
    assert live=={r['name']:r['sha256'] for r in current['files']}
    original=next(r for r in current['crash_repair_quarantine'] if r['name']==NAME)
    path=Path(original.get('original',original.get('path','')))
    if not path.is_file():
        audit=json.loads((ROOT/'build/disabled-compatibility-status/AUDIT.json').read_text())
        path=Path(next(r['original'] for p in audit['profiles'] for r in p['quarantined'] if r['pack']==2 and r['name']==NAME))
    assert sha(path)==original['sha256'] and NAME not in live
    proof=json.loads((ROOT/'build/six-pack-native-port-progress.json').read_text())
    candidate=json.loads((ROOT/'build/native-port-candidates.json').read_text())
    assert proof['all_six_native_fixtures_passed'] and proof['source_sha256']==candidate['source_sha256']==source_hash()
    product=next(r for r in candidate['artifacts'] if r['family']=='modern')
    assert live[Path(product['artifact']).name]==product['sha256']
    overrides=[dict(name=NAME,source=str(path),sha256=sha(path))]
    plan=dict(version=candidate['version'],source_sha256=source_hash(),installed_inventory=live,
              original_quarantine=original,overrides=overrides)
    (OUT/'PLAN.json').write_text(json.dumps(plan,indent=2)+'\n')
    (OUT/'PACK2_OVERRIDES.json').write_text(json.dumps(overrides,indent=2)+'\n')
    print('Prepared original pack-2 Apprentice Codex trial; installed pack unchanged.')

def verify(probe):
    plan=json.loads((OUT/'PLAN.json').read_text());assert plan['source_sha256']==source_hash()
    probe=probe.resolve();assert probe.is_relative_to((ROOT/'build/production-client-probes').resolve())
    result=json.loads((probe/'RESULT.json').read_text())
    assert result['pack']==2 and result['status']=='new_world_data_screen_confirmed' and result['casting_classes_loaded']
    assert json.loads((probe/'CANDIDATE_OVERRIDES.json').read_text())==plan['overrides']
    frozen=json.loads((probe/'INPUT_HASHES.json').read_text())['archives']
    assert all(sha(probe/'mods'/name)==digest for name,digest in frozen.items())
    wanted=dict(plan['installed_inventory']);wanted[NAME]=plan['overrides'][0]['sha256']
    assert {n:d for n,d in frozen.items() if n!='ah-startup-observer.jar'}==wanted
    classes=OUT/'classes';classes.mkdir(exist_ok=True)
    compiled=subprocess.run([str(JAVA.with_name('javac.exe')),'-cp',CP,'-d',str(classes),
        str(ROOT/'tools/compatibility/VerifyCastingComposition.java')],capture_output=True,text=True)
    assert compiled.returncode==0,compiled.stderr
    # Pack 2 contains Tensho but not Order Quarter. Require only installed handlers;
    # the two-provider check remains mandatory in inventories containing both.
    order_present=False
    for name in wanted:
        with zipfile.ZipFile(probe/'mods'/name) as jar:
            order_present |= 'com/inolia_zaicek/order_quarter_spell/mixin/TemporalServerWorldTickMixin.class' in jar.namelist()
    check=subprocess.run([str(JAVA),'-cp',str(classes)+';'+CP,'VerifyCastingComposition',
        str(probe/'.mixin.out/class'),'--world-ticks' if order_present else '--world-ticks-tensho-only'],capture_output=True,text=True)
    assert check.returncode==0,check.stdout+check.stderr
    (OUT/'NATIVE_COMPOSITION.txt').write_text(check.stdout)
    acceptance=dict(version=plan['version'],source_sha256=source_hash(),probe=str(probe.relative_to(ROOT)),result=result,
        native_composition=check.stdout.strip(),installed=False,gameplay_verified=False,multiplayer_verified=False)
    (OUT/'ACCEPTANCE.json').write_text(json.dumps(acceptance,indent=2)+'\n')
    return plan,probe,wanted,acceptance

def record(probe,apply):
    plan,probe,wanted,acceptance=verify(probe)
    if apply:
        proc=subprocess.run(['powershell','-NoProfile','-Command',"@(Get-Process '*CurseForge*' -ErrorAction SilentlyContinue).Count"],capture_output=True,text=True,check=True)
        assert proc.stdout.strip()=='0','Exit CurseForge before changing addon inventory'
        path=PROFILE/'ARCANE_HORIZONS_TEST_PACK.json';before=path.read_bytes();current=json.loads(before)
        assert inventory(PROFILE/'mods')==plan['installed_inventory']=={r['name']:r['sha256'] for r in current['files']}
        original=next(r for r in current['crash_repair_quarantine'] if r['name']==NAME)
        assert original==plan['original_quarantine']
        backup=PROFILE/('arcane-horizons-pack-backups/apprentice-shared-bridge-'+plan['version']);backup.mkdir(parents=True,exist_ok=True)
        saved=backup/path.name
        if saved.exists():assert saved.read_bytes()==before
        else:shutil.copy2(path,saved)
        target=PROFILE/'mods'/NAME;temporary=target.with_suffix('.jar.restoring')
        assert not target.exists() and not temporary.exists()
        try:
            shutil.copy2(probe/'mods'/NAME,temporary);assert sha(temporary)==wanted[NAME];temporary.replace(target)
            assert inventory(PROFILE/'mods')==wanted
            current['files']=[dict(name=n,sha256=d) for n,d in sorted(wanted.items())]
            current['crash_repair_quarantine']=[r for r in current['crash_repair_quarantine'] if r['name']!=NAME]
            current.setdefault('compatibility_restorations',[]).append(dict(name=NAME,sha256=wanted[NAME],
                source=str(probe/'mods'/NAME),restored_quarantine=[original],evidence=str(probe/'RESULT.json'),
                acceptance='Original addon: startup, native cast/cooldown/tooltip/world-tick reachability and fresh-world setup passed; gameplay/multiplayer pending'))
            current['client_startup']=dict(status=acceptance['result']['status'],evidence=str(probe/'RESULT.json'),
                scope='Exact installed archive set; native reachability and setup screen only, not gameplay certification')
            staged=path.with_suffix('.restoring');staged.write_text(json.dumps(current,indent=2)+'\n');staged.replace(path)
        except Exception:
            if target.exists():target.unlink()
            if temporary.exists():temporary.unlink()
            path.write_bytes(before)
            raise
        acceptance['installed']=True
        (OUT/'ACCEPTANCE.json').write_text(json.dumps(acceptance,indent=2)+'\n')
    print(json.dumps(dict(pack=2,installed=apply,version=plan['version'],native_composition_passed=True)))

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('action',choices=['prepare','record'])
    parser.add_argument('--probe',type=Path);parser.add_argument('--apply',action='store_true');args=parser.parse_args()
    if args.action=='prepare':prepare()
    else:
        assert args.probe is not None
        record(args.probe,args.apply)
