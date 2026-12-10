"""Resolve reviewed original casting addons before and after their restoration."""
from pathlib import Path
import hashlib,json
from run_compatibility_profile import ROOT

def original_inputs():
    proof=json.loads((ROOT/'build/shared-casting-bridge/SCRIPT_CHECKS.json').read_text())
    expected=proof['original_addon_sha256']
    audit=json.loads((ROOT/'build/disabled-compatibility-status/AUDIT.json').read_text())
    originals={}
    for name,digest in expected.items():
        candidates=[ROOT.parents[2]/'magic play test/mods'/name]
        candidates += [Path(r['original']) for pack in audit['profiles'] for r in pack['quarantined']
            if r['name']==name and r.get('original')]
        match=next((p for p in candidates if p.is_file() and hashlib.sha256(p.read_bytes()).hexdigest()==digest),None)
        assert match is not None,'Reviewed original missing or changed: '+name
        originals[name]=str(match)
    return originals,expected
