"""Prepare hash-checked isolated client plans; never mutate installed packs."""
from pathlib import Path
import hashlib,json
from run_compatibility_profile import ROOT,source_hash

def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()

def main():
    base=ROOT.parents[2]
    proof=json.loads((ROOT/'build/native-port-candidates.json').read_text())
    assert proof['source_sha256']==source_hash(),'Rebuild candidates after source changes'
    rows=json.loads((ROOT/'build/addon-backports/CANDIDATES.json').read_text())
    for pack in range(1,7):
        profile=base/('magic play test'+(' '+str(pack) if pack>1 else ''))
        artifact=next(a for a in proof['artifacts'] if a['family']==('modern' if pack<=4 else 'iron34'))
        candidate=Path(artifact['artifact'])
        assert sha(candidate)==artifact['sha256'],candidate
        old=list((profile/'mods').glob('arcane_horizons_equipment_and_grimoires-*.jar'))
        assert len(old)==1,old
        entries=[dict(source=str(candidate),name=candidate.name,sha256=artifact['sha256'],
                      replaces=[dict(name=old[0].name,sha256=sha(old[0]))])]
        if pack<=4:
            for mode in ['summon-owner-supplier','illage-dist-factory']:
                row=next(r for r in rows if mode in r['modes'])
                candidate=Path(row['candidate']);target=profile/'mods'/candidate.name
                assert sha(candidate)==row['candidate_sha256'],candidate
                assert sha(target)==row['source_sha256'],target
                entries.append(dict(source=str(candidate),name=candidate.name,sha256=row['candidate_sha256']))
        path=ROOT/f'build/addon-backports/NEXT_BUILD_PACK{pack}_OVERRIDES.json'
        path.write_text(json.dumps(entries,indent=2)+'\n')
    print('Prepared six isolated plans; installed files unchanged.')

if __name__=='__main__':main()
