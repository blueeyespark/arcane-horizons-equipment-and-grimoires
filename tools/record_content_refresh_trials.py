"""Record exact-input content trials, preserving failures separately from registry evidence."""
from pathlib import Path
import hashlib,json
from collections import Counter

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'build/addon-discovery-2026-11-16'

def sha(path):
    with path.open('rb') as stream:return hashlib.file_digest(stream,'sha256').hexdigest()

def main():
    records=[]
    plans=[]
    for path in (OUT/'trials').glob('*/PLAN.json'):
        plans.append((path,json.loads(path.read_text()),json.loads((path.parent/'OVERRIDES.json').read_text())))
    for result_path in sorted((ROOT/'build/production-client-probes').glob('*/RESULT.json')):
        probe=result_path.parent;overrides=probe/'CANDIDATE_OVERRIDES.json'
        if not overrides.exists():continue
        actual_overrides=json.loads(overrides.read_text())
        matching=[(path,plan) for path,plan,expected in plans if actual_overrides==expected]
        if not matching:continue
        assert len(matching)==1,'Ambiguous trial plan'
        plan_path,plan=matching[0];result=json.loads(result_path.read_text())
        assert result['pack']==plan['pack'] and result['forge']==plan['forge']
        frozen=json.loads((probe/'INPUT_HASHES.json').read_text())
        assert frozen['forge']==plan['forge']
        assert all(sha(probe/'mods'/name)==digest for name,digest in frozen['archives'].items()),'Launch inputs changed'
        for override in actual_overrides:
            assert frozen['archives'][override['name']]==override['sha256'],'Wrong candidate archive'
        record=dict(plan=str(plan_path.relative_to(ROOT)),probe=str(result_path.relative_to(ROOT)),
            pack=plan['pack'],expected=plan['expected'],status=result['status'],
            frozen_input_hashes=str((probe/'INPUT_HASHES.json').relative_to(ROOT)),
            product_version=plan['product_version'],source_sha256=plan['source_sha256'],
            startup_verified=result['status']=='title_screen_confirmed',
            registry_evidence=None,installed=False,gameplay_verified=False)
        census_path=probe/'AH_RUNTIME_REGISTRY_CENSUS.json'
        if record['startup_verified'] and census_path.exists():
            census=json.loads(census_path.read_text());selected=census['selected_mod_versions']
            for candidate in plan['expected']:
                assert all(mod_id in selected for mod_id in candidate['mod_ids']),'Candidate missing from loaded mods'
            record['registry_evidence']=dict(path=str(census_path.relative_to(ROOT)),sha256=sha(census_path),
                selected_mod_versions=selected,
                registered_counts_by_namespace={key:dict(sorted(Counter(v.split(':',1)[0] for v in census[key]).items()))
                    for key in ['schools','spells','items','native_spellbook_items','grimoire_catalog_eligible_spells'] if key in census},scope=census['scope'])
        console=(probe/'console.log').read_text(errors='replace')
        record['failure_markers']=[line for line in console.splitlines()
            if '@Redirect conflict.' in line or 'Caused by:' in line][-20:] if not record['startup_verified'] else []
        records.append(record)
    (OUT/'CONTENT_RUNTIME_TRIALS.json').write_text(json.dumps(records,indent=2)+'\n')
    print(json.dumps(dict(completed_trials=len(records),startup_passes=sum(r['startup_verified'] for r in records),
        registry_censuses=sum(r['registry_evidence'] is not None for r in records),installed=False)))

if __name__=='__main__':main()
