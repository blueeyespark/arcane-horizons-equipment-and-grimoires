from pathlib import Path
import json
from audit_six_pack_addon_linkage import native_types,inspect_addon
root=Path.cwd();base=root.parents[2]
reports=[json.loads(p.read_text()) for p in (root/'build/six-pack-addon-linkage').glob('magic*.json')]
natives={r['iron']:next((base/r['profile']/'mods').glob('irons_spellbooks-*.jar')) for r in reports}
unique={}
for r in reports:
 for a in r['addons']:
  if a['review_findings']:unique.setdefault(a['sha256'],(base/r['profile']/'mods'/a['jar'],a['mods']))
types={v:native_types(p) for v,p in natives.items()}
rows=[]
for sha,(path,mods) in unique.items():
 candidates={v:len(inspect_addon(path,t)['review_findings']) for v,t in types.items()}
 rows.append(dict(jar=path.name,sha256=sha,mods=mods,review_findings_by_iron=candidates,scope='Zero findings is not certification; optional code and other mods still need runtime testing.'))
out=root/'build/six-pack-addon-linkage/CROSS_VERSION_REVIEW.json'
out.write_text(json.dumps(rows,indent=2)+'\n')
for r in rows:print(r['jar'],r['review_findings_by_iron'])
