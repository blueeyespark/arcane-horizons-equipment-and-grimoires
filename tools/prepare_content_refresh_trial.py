"""Route reviewed content to one isolated pack without modifying its installed jars."""
from pathlib import Path
import argparse,json,tomllib,zipfile
from run_compatibility_profile import ROOT,source_hash
from prepare_shared_casting_trial import sha
from build_iron_addon_knowledge import product_parity

OUT=ROOT/'build/addon-discovery-2026-11-16'

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--pack',type=int,choices=range(1,7),default=2)
    parser.add_argument('--addons',nargs='+',default=['order-quarter-spell','universal-spell'])
    parser.add_argument('--candidates',default='CONTENT_REFRESH_CANDIDATES.json')
    parser.add_argument('--review',default='CONTENT_REFRESH_REVIEW.json')
    parser.add_argument('--minecraft-review',default='CONTENT_MINECRAFT_API_REVIEW.json');args=parser.parse_args()
    assert all(Path(name).name==name for name in (args.candidates,args.review,args.minecraft_review))
    assert len(args.addons)==len(set(args.addons)),'Duplicate candidate request'
    releases={c['slug']:c for c in json.loads((OUT/args.candidates).read_text())}
    reviews=json.loads((OUT/args.review).read_text())
    lane=next(p for p in reviews['profiles'] if p['pack']==args.pack)
    mc_data=json.loads((OUT/args.minecraft_review).read_text())
    mc={c['slug']:c for c in (mc_data['candidates'] if isinstance(mc_data,dict) else mc_data)}
    profile=ROOT.parents[2]/('magic play test'+(' '+str(args.pack) if args.pack>1 else ''))
    active={};class_owners={}
    for path in (profile/'mods').glob('*.jar'):
        with zipfile.ZipFile(path) as jar:
            try:meta=tomllib.loads(jar.read('META-INF/mods.toml').decode('utf-8-sig'))
            except KeyError:meta={}
            for mod in meta.get('mods',[]):
                assert mod['modId'] not in active,'Duplicate active mod ID before trial'
                active[mod['modId']]=path
            class_owners[path.name]={n for n in jar.namelist() if n.endswith('.class') and not n.startswith('META-INF/')}
    product=json.loads((ROOT/'build/native-port-candidates.json').read_text())
    assert product['source_sha256']==source_hash();parity=product_parity();assert not parity['unexpected_differences']
    family='modern' if args.pack<=4 else 'iron34';artifact=next(r for r in product['artifacts'] if r['family']==family)
    source=Path(artifact['artifact']);assert sha(source)==artifact['sha256'];installed=active['school_equipment_complements']
    overrides=[]
    if sha(installed)!=artifact['sha256']:
        overrides.append(dict(name=source.name,source=str(source),sha256=artifact['sha256'],replaces=[dict(name=installed.name,sha256=sha(installed))]))
    replaced=set();expected=[];new_classes={};candidate_ids=set()
    for slug in args.addons:
        candidate=releases[slug];review=next(r for r in lane['candidates'] if r['slug']==slug)
        ids={m['modId'] for m in candidate['mods']}
        assert not (ids&candidate_ids),'Candidate mod IDs overlap'
        candidate_ids.update(ids)
        assert review['eligible_for_isolated_trial'],(slug,'Dependencies/native API review needs resolution')
        assert not mc[slug]['review_findings'] and not mc[slug]['parse_errors'],(slug,'Minecraft API review needs repair')
        source=OUT/'staged'/slug/candidate['file'];assert sha(source)==candidate['sha256']
        previous={active[m['modId']] for m in candidate['mods'] if m['modId'] in active};replaced.update(p.name for p in previous)
        overrides.append(dict(name=source.name,source=str(source),sha256=candidate['sha256'],replaces=[dict(name=p.name,sha256=sha(p)) for p in sorted(previous)]))
        with zipfile.ZipFile(source) as jar:new_classes[slug]={n for n in jar.namelist() if n.endswith('.class') and not n.startswith('META-INF/')}
        expected.append(dict(slug=slug,mod_ids=[m['modId'] for m in candidate['mods']],sha256=candidate['sha256']))
    collisions=[]
    for slug,classes in new_classes.items():
        for owner,existing in class_owners.items():
            if owner not in replaced and (duplicate:=classes&existing):collisions.append(dict(candidate=slug,existing=owner,classes=sorted(duplicate)))
        for other,existing in new_classes.items():
            if slug<other and (duplicate:=classes&existing):collisions.append(dict(candidate=slug,other_candidate=other,classes=sorted(duplicate)))
    assert not collisions,collisions
    known=OUT/'KNOWN_CONTENT_CONFLICTS.json'
    if known.exists():
        inventory={name:sha(profile/'mods'/name) for name in class_owners if name not in replaced}
        inventory.update({row['name']:row['sha256'] for row in overrides})
        for conflict in json.loads(known.read_text()):
            assert not set(conflict['required_archives'].values()).issubset(set(inventory.values())),conflict['reason']
    folder=OUT/'trials'/('pack-'+str(args.pack)+'-'+'-'.join(args.addons));folder.mkdir(parents=True,exist_ok=True)
    (folder/'OVERRIDES.json').write_text(json.dumps(overrides,indent=2)+'\n')
    (folder/'PLAN.json').write_text(json.dumps(dict(pack=args.pack,forge=lane['forge'],iron=lane['iron'],
        expected=expected,product_version=product['version'],source_sha256=source_hash(),class_collisions=collisions,
        installed=False,runtime_verified=False),indent=2)+'\n')
    print(json.dumps(dict(plan=str(folder/'PLAN.json'),overrides=str(folder/'OVERRIDES.json'),installed=False)))

if __name__=='__main__':main()
