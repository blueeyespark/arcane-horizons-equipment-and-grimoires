"""Review addon-to-addon references before replacing Travel Optics. Does not certify or install candidates."""
from pathlib import Path
import hashlib,json
from audit_six_pack_addon_linkage import ROOT,native_types,inspect_addon

def main():
    candidate=ROOT/'build/addon-candidates/traveloptics-7.1.0-1.20.1.jar'
    prefix='com/gametechbc/traveloptics/'
    types=native_types(candidate,prefix);rows=[]
    mods=ROOT.parents[2]/'magic play test/mods'
    for path in sorted(mods.glob('*.jar')):
        if path.name.startswith('traveloptics-'):continue
        result=inspect_addon(path,types,prefix)
        if result['native_class_references'] or result['parse_errors']:
            rows.append(dict(jar=path.name,sha256=hashlib.sha256(path.read_bytes()).hexdigest(),**result))
    out=ROOT/'build/six-pack-addon-linkage/TRAVELOPTICS_7_1_CONSUMERS.json'
    out.write_text(json.dumps(dict(candidate_sha256=hashlib.sha256(candidate.read_bytes()).hexdigest(),
        consumers=rows,installed=False,scope=__doc__),indent=2)+'\n',encoding='utf-8')
    for r in rows:
        if r['review_findings'] or r['parse_errors']:
            print(r['jar'],len(r['review_findings']),'cross-addon reference findings',flush=True)
    print('Reviewed',len(rows),'Travel Optics consumers; active jars unchanged.',flush=True)

if __name__=='__main__':main()
