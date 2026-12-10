"""Review exact content candidates against all six Forge/Iron environments; never installs."""
from pathlib import Path
from collections import defaultdict
import argparse,json
from check_pack_versions import scan,maven_probe
from audit_six_pack_addon_linkage import native_types,inspect_addon

ROOT=Path(__file__).resolve().parents[1];OUT=ROOT/'build/addon-discovery-2026-11-16'

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--candidates',default='CONTENT_REFRESH_CANDIDATES.json')
    parser.add_argument('--report',default='CONTENT_REFRESH_REVIEW.json')
    args=parser.parse_args()
    assert Path(args.candidates).name==args.candidates and Path(args.report).name==args.report
    candidates=json.loads((OUT/args.candidates).read_text())
    results=[];pairs=[];checks=[];native_cache={}
    for pack in range(1,7):
        profile=ROOT.parents[2]/('magic play test'+(' '+str(pack) if pack>1 else ''))
        meta=json.loads((profile/'minecraftinstance.json').read_text(encoding='utf-8-sig'))
        forge=meta['baseModLoader']['forgeVersion'];records,warnings,_=scan(profile/'mods')
        by_id=defaultdict(set)
        for row in records:by_id[row['id']].add(row['version'])
        by_id['forge']={forge};by_id['minecraft']={'1.20.1'}
        iron=next(r for r in records if r['id']=='irons_spellbooks' and r['depth']==0)
        key=iron['version']
        if key not in native_cache:native_cache[key]=native_types(profile/'mods'/iron['jar'])
        reviews=[]
        for candidate in candidates:
            if 'error' in candidate:continue
            path=OUT/'staged'/candidate['slug']/candidate['file']
            review=inspect_addon(path,native_cache[key]);requirements=[]
            for deps in candidate['dependencies'].values():
                for dependency in deps:
                    versions=by_id.get(dependency['modId'],set())
                    row=dict(id=dependency['modId'],mandatory=dependency.get('mandatory',False),
                        range=dependency.get('versionRange','[0,)'),installed_versions=sorted(versions))
                    if not versions:row['result']='missing' if row['mandatory'] else 'optional_absent'
                    elif any('${' in v or not v for v in versions):row['result']='unresolved_selection'
                    else:
                        row['result']='pending';row['candidate_range_answers']=[]
                        for version in sorted(versions):
                            pairs.append((row['range'],version));checks.append((row,version))
                    requirements.append(row)
            reviews.append(dict(slug=candidate['slug'],file=candidate['file'],requirements=requirements,
                native_api_review=review,runtime_verified=False))
        results.append(dict(pack=pack,forge=forge,iron=key,inventory_warnings=warnings,candidates=reviews))
        print('Inspected pack',pack,forge,key,flush=True)
    for (check,version),answer in zip(checks,maven_probe(pairs)):
        check['candidate_range_answers'].append(dict(version=version,accepted=answer))
    for check,_ in checks:
        answers={r['accepted'] for r in check['candidate_range_answers']}
        check['result']=('declared_range_satisfied' if answers=={'true'} else
            'declared_range_rejected' if answers=={'false'} else 'unresolved_selection')
    routes=defaultdict(list)
    for pack in results:
        for row in pack['candidates']:
            row['declared_requirements_satisfied']=all(r['result'] in ('declared_range_satisfied','optional_absent') for r in row['requirements'])
            review=row['native_api_review'];row['static_native_review_clear']=not review['review_findings'] and not review['parse_errors']
            row['eligible_for_isolated_trial']=row['declared_requirements_satisfied'] and row['static_native_review_clear']
            if row['eligible_for_isolated_trial']:routes[row['slug']].append(pack['pack'])
    report=dict(profiles=results,trial_routes=dict(routes),runtime_verified=False,installed=False,
        scope='Exact current Forge ranges, present optional dependencies and static native Iron linkage. Clear static checks do not establish startup, behavioral or multiplayer compatibility.')
    (OUT/args.report).write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(dict(trial_routes=dict(routes),runtime_verified=False),indent=2))

if __name__=='__main__':main()
