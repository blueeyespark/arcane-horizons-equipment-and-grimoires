"""Collect only completed, hash-matched IAS runtime fixtures; never certify full packs."""
import hashlib,json
from pathlib import Path
from run_compatibility_profile import ROOT,source_hash,evidence

def main():
    out=ROOT/'build/addon-backports'
    candidates=json.loads((out/'CANDIDATES.json').read_text())
    owner=next(r for r in candidates if 'summon-owner-supplier' in r['modes'])
    side=next(r for r in candidates if 'illage-dist-factory' in r['modes'])
    current=source_hash();rows=[]
    files=sorted((ROOT/'build/addon-candidate-runs').glob('ias-owner-*/RESULT.json'),key=lambda p:p.stat().st_mtime,reverse=True)
    for profile in ['expanded-47.4.10','core-47.4.28','legacy-iron-3.15.6','legacy-iron-3.15.0']:
        accepted=None
        for path in files:
            row=json.loads(path.read_text())
            if row.get('profile')!=profile or not row.get('passed') or row.get('source_sha256')!=current:continue
            if row.get('candidate_sha256')!=owner['candidate_sha256'] or row.get('dependency_candidate_sha256')!=side['candidate_sha256']:continue
            if not all((ROOT/name).is_file() and hashlib.sha256((ROOT/name).read_bytes()).hexdigest()==digest for name,digest in row.get('fixture_inputs',{}).items()):continue
            if not evidence((path.parent/'gradle.log').read_text(errors='replace'),row['gradle_exit_code'],1):continue
            accepted=dict(profile=profile,passed=True,proof=str(path));break
        rows.append(accepted or dict(profile=profile,passed=False,status='pending_completed_matching_fixture'))
    report=dict(source_sha256=current,owner_candidate_sha256=owner['candidate_sha256'],
                dependency_candidate_sha256=side['candidate_sha256'],native_fixtures=rows,
                all_four_fixtures_passed=all(r['passed'] for r in rows),installed=False,
                full_pack_acceptance='pending',historical_iron='Retain original OwnerGetter addon path; no IAS installed in packs 5 and 6.')
    (out/'IAS_OWNER_RUNTIME_ACCEPTANCE.json').write_text(json.dumps(report,indent=2)+'\n')
    print(str(sum(r['passed'] for r in rows))+'/4 completed matching native fixtures; not installed.')

if __name__=='__main__':main()
