"""Record current-source evidence without promoting fixture success to six-pack acceptance."""
from pathlib import Path
import hashlib,json
from run_compatibility_profile import ROOT,source_hash,PROFILES
from run_legacy_container_probe import fingerprint

def main():
    current=source_hash();results=[]
    for profile in ['content-47.4.10','legacy-iron-3.15.0','legacy-iron-3.15.2','legacy-iron-3.15.6','core-47.4.28']:
        matches=[json.loads(p.read_text()) for p in (ROOT/'build/compatibility-runs').glob(profile+'-*/RESULT.json')]
        valid=[r for r in matches if r.get('source_sha256')==current and r.get('passed') and r.get('source_unchanged')
               and r.get('expected_tests')==PROFILES[profile]['expected_tests']]
        if not valid:raise RuntimeError('No passing current-source evidence: '+profile)
        results.append(valid[-1])
    old=[]
    for iron in ['1.20.1-3.4.0','1.20.1-3.4.0.11']:
        valid=[json.loads(p.read_text()) for p in (ROOT/'build/legacy-container-runs').glob(iron+'-*/RESULT.json')]
        valid=[r for r in valid if r.get('iron')==iron and r.get('source_sha256')==fingerprint() and r.get('passed')]
        if not valid:raise RuntimeError('Historical backend fixture evidence unavailable: '+iron)
        old.append(valid[-1])
    audits=[json.loads(p.read_text()) for p in (ROOT/'build/historical-compile-audits').glob('*/RESULT.json')]
    audits=[r for r in audits if r.get('source_sha256')==current and r.get('source_unchanged')]
    if not audits:raise RuntimeError('No current-source historical full compile audit')
    audit=audits[-1]
    assert not any('AddonNativeApiDiagnostic' in d['source'] for d in audit['diagnostics'])
    candidate=json.loads((ROOT/'build/native-addon-linkage-candidate.json').read_text())
    assert candidate['source_sha256']==current
    assert hashlib.sha256(Path(candidate['artifact']).read_bytes()).hexdigest()==candidate['sha256']
    candidate_runs=[json.loads(p.read_text()) for p in (ROOT/'build/addon-candidate-runs').glob('*/RESULT.json')]
    candidate_runs=[r for r in candidate_runs if r.get('source_sha256')==current]
    report=dict(source_sha256=current,modern_fixture_results=results,historical_backend_only=old,
        historical_full_source_audit=audit,candidate=candidate,
        addon_candidate_fixture_results=candidate_runs,
        addon_consumer_review='build/six-pack-addon-linkage/TRAVELOPTICS_7_1_CONSUMERS.json',
        addon_inventory='build/six-pack-addon-linkage/SUMMARY.json',
        runtime_acceptance='pending',full_six_pack_ready=False,
        scope='Native API fixture tests and static addon diagnostics. Not every installed addon path has been executed.')
    out=ROOT/'build/addon-linkage-progress.json'
    out.write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print('Recorded source-matched addon diagnostics progress; all-six readiness remains false.')

if __name__=='__main__':main()
