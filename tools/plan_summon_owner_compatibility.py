"""Select a local summon adapter by actual native API compatibility, not version guessing."""
from pathlib import Path
import hashlib
import json
from audit_six_pack_addon_linkage import native_types, inspect_addon

ROOT=Path(__file__).resolve().parents[1]
BASE=ROOT.parents[2]
OUT=ROOT/'build/addon-backports'


def main():
    candidate=next(r for r in json.loads((OUT/'CANDIDATES.json').read_text()) if 'summon-owner-supplier' in r['modes'])
    patched=Path(candidate['candidate'])
    assert hashlib.sha256(patched.read_bytes()).hexdigest()==candidate['candidate_sha256']
    reports=[]
    for pack in range(1,7):
        profile=BASE/('magic play test'+(f' {pack}' if pack>1 else ''))
        plan_path=OUT/f'IAS_PACK{pack}_OVERRIDES.json'
        # Clear any prior proposed plan before making a new capability decision.
        plan_path.write_text('[]\n')
        manifest=json.loads((profile/'ARCANE_HORIZONS_TEST_PACK.json').read_text())
        installed=list((profile/'mods').glob('ias_spellbooks-*.jar'))
        if not installed:
            reports.append({'pack':pack,'selection':'not_installed','runtime':'not_tested'})
            continue
        assert len(installed)==1, f'Pack {pack}: duplicate addon releases need manual review'
        original=installed[0]
        original_sha=hashlib.sha256(original.read_bytes()).hexdigest()
        if original_sha not in {candidate['source_sha256'],candidate['candidate_sha256']}:
            reports.append({'pack':pack,'selection':'unknown_addon_bytes_need_review','runtime':'not_tested'})
            continue
        native=profile/'mods'/f"irons_spellbooks-1.20.1-{manifest['iron']}.jar"
        types=native_types(native)
        current=inspect_addon(original,types)
        adapted=inspect_addon(patched,types)
        if not current['review_findings'] and not current['parse_errors']:
            selected=original;selection='preserve_current'
        elif not adapted['review_findings'] and not adapted['parse_errors']:
            selected=patched;selection='supplier_adapter'
        else:
            selected=None;selection='native_api_review_required'
        row={'pack':pack,'iron':manifest['iron'],'forge':manifest['forge'],'selection':selection,
             'native_sha256':hashlib.sha256(native.read_bytes()).hexdigest(),
             'current_findings':current['review_findings'],'candidate_findings':adapted['review_findings'],
             'runtime':'not_tested','installed_files_changed':False}
        if selected is not None:
            plan=[{'name':original.name,'source':str(selected.resolve())}]
            plan_path.write_text(json.dumps(plan,indent=2)+'\n')
            row['plan']=str(plan_path)
        reports.append(row)
        print(f'Pack {pack}: {selection}',flush=True)
    (OUT/'IAS_OWNER_RUNTIME_PLANS.json').write_text(json.dumps(reports,indent=2)+'\n')


if __name__=='__main__':
    main()
