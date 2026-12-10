"""Record only source-matched native learning evidence; never certify whole packs."""
from pathlib import Path
import json
from run_compatibility_profile import ROOT, source_hash
from run_legacy_container_probe import fingerprint

def newest(folder, predicate):
    candidates=[]
    for p in (ROOT/'build'/folder).glob('*/RESULT.json'):
        value=json.loads(p.read_text(encoding='utf-8'))
        if predicate(value): candidates.append((p.stat().st_mtime_ns,p,value))
    if not candidates: raise SystemExit('Missing current evidence: '+folder)
    _,p,value=max(candidates)
    return dict(result=str(p.relative_to(ROOT)), **value)

current=source_hash(); shared=fingerprint()
modern=[newest('compatibility-runs',lambda r:r.get('profile')==profile and r.get('passed')
              and r.get('source_sha256')==current and r.get('source_unchanged'))
        for profile in ['legacy-iron-3.15.0','content-47.4.10']]
historical=[newest('legacy-container-runs',lambda r:r.get('iron')==iron and r.get('passed')
                   and r.get('source_sha256')==shared and r.get('source_unchanged'))
            for iron in ['1.20.1-3.4.0','1.20.1-3.4.0.11']]
audit=newest('historical-compile-audits',lambda r:r.get('source_sha256')==current and r.get('source_unchanged'))
assert all('requiresLearning()' not in d.get('detail','') for d in audit['diagnostics']), 'Native learning compile gap remains'
report=dict(status='development repair; not released or installed',source_sha256=current,
            modern=modern,historical_backend_only=historical,historical_full_source_audit=audit,
            full_six_pack_ready=False,remaining=['Historical native equipment constructors',
            'Historical upgrade data, application and attribute APIs',
            'Full client and multiplayer acceptance on all six packs'])
out=ROOT/'build/native-learning-compatibility-progress.json'
out.write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
print(json.dumps(dict(report=str(out),source_sha256=current,modern_tests=[r['expected_tests'] for r in modern],
                     historical_tests=[r['required_tests'] for r in historical],
                     full_six_pack_ready=False),indent=2))
