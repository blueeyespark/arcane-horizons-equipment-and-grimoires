"""Reconcile one stale accepted hash only after exact-input current baseline startup."""
from pathlib import Path
import hashlib,json
from run_compatibility_profile import ROOT

def sha(path):
    with path.open('rb') as stream:return hashlib.file_digest(stream,'sha256').hexdigest()

def main():
    profile=ROOT.parents[2]/'magic play test 6';name='wizardry_require-1.1.0.jar'
    current=profile/'mods'/name;actual=sha(current)
    candidates=json.loads((ROOT/'build/addon-backports/CANDIDATES.json').read_text())
    candidate=next(r for r in candidates if r['modes']==['wizardry-empty-defaults'] and r['candidate_sha256']==actual)
    assert sha(Path(candidate['candidate']))==actual
    installed={path.name:sha(path) for path in (profile/'mods').glob('*.jar')}
    meta=json.loads((profile/'minecraftinstance.json').read_text(encoding='utf-8-sig'))
    matches=[]
    for path in (ROOT/'build/production-client-probes').glob('pack-6-*/RESULT.json'):
        frozen=path.parent/'INPUT_HASHES.json'
        if not frozen.exists():continue
        data=json.loads(path.read_text());inputs=json.loads(frozen.read_text())
        production={n:d for n,d in inputs['archives'].items() if n!='ah-startup-observer.jar'}
        if data.get('status')=='title_screen_confirmed' and inputs['forge']==meta['baseModLoader']['forgeVersion'] and production==installed:
            if (path.parent/'AH_NATIVE_CLASSES_LOADED.txt').exists():matches.append(path)
    assert matches,'No current-input baseline startup with frozen hashes and native renderer loading'
    proof=max(matches,key=lambda path:path.stat().st_mtime)
    ledger_path=ROOT/'build/addon-backports/RESTORATION_LEDGER.json'
    ledger=json.loads(ledger_path.read_text());row=next(r for r in ledger if r['jar']==name)
    old=next(r for r in row['restored_artifacts'] if r['pack']==6)
    previous=dict(old)
    assert old['sha256'] in (candidate['source_sha256'],actual),'Unexpected accepted ancestry; review manually'
    if old['sha256']!=actual:
        row.setdefault('prior_restoration_acceptance',[]).append(previous)
        row.setdefault('prior_candidates',[]).append(row['candidate'])
    old.update(sha256=actual,evidence=str(proof.resolve()))
    row['candidate']=candidate['candidate']
    row['acceptance_reconciled']='2026-11-14; later verified config-default backport; gameplay pending'
    report=dict(name=name,pack=6,old_acceptance=previous,new_acceptance=dict(old),
        config_backport=candidate,frozen_input_proof=str(proof.relative_to(ROOT)),
        installed_archives_changed=False,gameplay_verified=False,
        scope='Acceptance metadata correction after fresh exact-input startup; old evidence retained')
    (ROOT/'build/disabled-compatibility-status/WIZARDRY_ACCEPTANCE_RECONCILIATION.json').write_text(json.dumps(report,indent=2)+'\n')
    pending=ledger_path.with_suffix('.json.pending');pending.write_text(json.dumps(ledger,indent=2)+'\n');pending.replace(ledger_path)
    print(json.dumps(dict(pack=6,reconciled=name,sha256=actual,startup_evidence=str(proof.relative_to(ROOT)),installed_archives_changed=False)))

if __name__=='__main__':main()
