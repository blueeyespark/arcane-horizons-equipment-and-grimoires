"""Prepare reversible six-pack addon trials; profile installation is a separate evidence-gated step."""
from pathlib import Path
import hashlib,json

ROOT=Path(__file__).resolve().parents[1]
BASE=ROOT.parents[2]
OUT=ROOT/'build/addon-discovery-2026-11-12'
TRIALS=[(1,'arcanists-equipage'),(2,'chixozhmixs-bard-armor'),
        (3,'flowery-spells'),(4,'iss-food-spelling'),(5,'atlas-additions'),
        (6,'magic-circles-isas-addon')]


def main():
    candidates=json.loads((OUT/'STAGED_CANDIDATES.json').read_text())
    findings=json.loads((OUT/'STATIC_NATIVE_API_REVIEW.json').read_text())
    legacy=json.loads((OUT/'LEGACY_MAGIC_CIRCLES.json').read_text())
    plans=[]
    for pack,slug in TRIALS:
        row=legacy if pack==6 else next(r for r in candidates if r['slug']==slug)
        source=(OUT/'staged'/slug/row['file']).resolve()
        assert hashlib.sha512(source.read_bytes()).hexdigest()==row['sha512']
        profile=BASE/('magic play test'+(' '+str(pack) if pack>1 else ''))
        manifest=json.loads((profile/'ARCANE_HORIZONS_TEST_PACK.json').read_text())
        if pack==6:
            review=next(r for r in json.loads((OUT/'LEGACY_MAGIC_CIRCLES_API_REVIEW.json').read_text()) if r['pack']==6)
        else:
            lane=next(r for r in findings if r['pack']==pack)
            review=next(r for r in lane['candidates'] if r['slug']==slug)
        assert not review['review_findings'] and not review['parse_errors']
        overrides=[dict(name=row['file'],source=str(source),sha256=hashlib.sha256(source.read_bytes()).hexdigest())]
        target=OUT/f'ROTATION_PACK{pack}_OVERRIDES.json'
        target.write_text(json.dumps(overrides,indent=2)+'\n')
        plans.append(dict(pack=pack,forge=manifest['forge'],iron=manifest['iron'],slug=slug,
                          candidate=row['file'],candidate_sha256=overrides[0]['sha256'],
                          overrides=str(target.relative_to(ROOT)),
                          status='prepared_not_installed',native_static_findings=0,
                          original_profile_manifest_sha256=hashlib.sha256((profile/'ARCANE_HORIZONS_TEST_PACK.json').read_bytes()).hexdigest(),
                          command=f'python tools/probe_production_client.py {pack} --timeout 720 --candidate-overrides {target.relative_to(ROOT).as_posix()}',
                          acceptance='Dependency resolution, full startup, gameplay and Grimoire integration remain separate checks.'))
    (OUT/'SIX_PACK_ROTATION.json').write_text(json.dumps(dict(
        scope='Forge Minecraft 1.20.1; modern and historical Iron/addon releases',
        authorization='User authorized changes to all six test packs and rotation of Iron/addon versions on 2026-11-12.',
        rules=['Preserve original jars, manifests and native loader assignments before installed changes.',
               'Change one candidate or explicitly recorded dependency group at a time.',
               'Keep old/new Iron lanes distinct; never ignore a dependency floor to manufacture a pass.',
               'Run client probes sequentially; use isolated data and do not open existing saved worlds.',
               'Do not call startup-only acceptance full gameplay compatibility.'],trials=plans),indent=2)+'\n')
    print('Prepared six hash-pinned candidate trials without modifying installed packs.')


if __name__=='__main__':main()
