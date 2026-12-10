"""Require fresh source-matched equipment evidence without certifying full historical packs."""
import json
from run_compatibility_profile import ROOT,source_hash
from run_legacy_container_probe import fingerprint

def newest(folder,predicate):
    candidates=[]
    for path in (ROOT/'build'/folder).glob('*/RESULT.json'):
        data=json.loads(path.read_text(encoding='utf-8'))
        if predicate(data):candidates.append((path.stat().st_mtime_ns,path,data))
    if not candidates:raise SystemExit('Missing current evidence: '+folder)
    _,path,data=max(candidates)
    return dict(result=str(path.relative_to(ROOT)),**data)

current=source_hash();shared=fingerprint()
profiles=['legacy-iron-3.15.0','content-47.4.10','legacy-iron-3.15.2','legacy-iron-3.15.6','core-47.4.28']
modern=[newest('compatibility-runs',lambda r:r.get('profile')==profile and r.get('passed')
            and r.get('source_sha256')==current and r.get('source_unchanged')) for profile in profiles]
historical=[newest('legacy-container-runs',lambda r:r.get('iron')==iron and r.get('passed')
            and r.get('source_sha256')==shared and r.get('source_unchanged'))
            for iron in ['1.20.1-3.4.0','1.20.1-3.4.0.11']]
audit=newest('historical-compile-audits',lambda r:r.get('source_sha256')==current and r.get('source_unchanged'))
repaired={'MasterGrimoireItem.java','SchoolSpellBook.java','StormboundCodexItem.java','EldritchArmorItem.java',
          'NativeSpellBook.java','NativeImbuableArmorItem.java','SpellbookBonus.java'}
assert not any(d['source'].replace('\\','/').split('/')[-1] in repaired for d in audit['diagnostics']), 'Equipment API compile errors remain'
report=dict(status='development repair; not released or installed',source_sha256=current,
            modern=modern,historical_backend_only=historical,historical_full_source_audit=audit,
            equipment_source_api_errors=0,full_six_pack_ready=False,
            remaining=['Historical native upgrade data, application and attribute APIs',
                       'Historical full-mod compilation and mixin/runtime verification',
                       'Full client and multiplayer acceptance on all six packs'])
out=ROOT/'build/native-equipment-compatibility-progress.json'
out.write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
print(json.dumps(dict(report=str(out),source_sha256=current,modern_tests=[r['expected_tests'] for r in modern],
                     historical_tests=[r['required_tests'] for r in historical],
                     product_errors_remaining=audit.get('product_errors'),full_six_pack_ready=False),indent=2))
