"""Record the current declared-native dependency and direct-import evidence."""
from pathlib import Path
import json
from run_compatibility_profile import PROFILES,native_preflight,ROOT
from check_iron_api_surface import audit
results={k:native_preflight(v) for k,v in PROFILES.items()}
bad=native_preflight(dict(PROFILES['core-47.4.0'],forge='47.2.20'))
assert all(r['passed'] for r in results.values())
assert not bad['passed']
out=ROOT/'build/compatibility-libs'
(out/'native-profile-preflight-202.json').write_text(json.dumps(dict(profiles=results,rejected_modern_47_2_20=bad),indent=2))
jars=sorted(out.glob('irons_spellbooks-*.jar'))
modern=ROOT.parents[2]/'magic play test/mods/irons_spellbooks-1.20.1-3.16.3.jar'
if modern not in jars:jars.append(modern)
(out/'iron-api-family-audit-202.json').write_text(json.dumps(audit(jars),indent=2))
print('All configured native profiles accepted; invalid modern Forge 47.2.20 rejected; direct-import audit recorded.')
