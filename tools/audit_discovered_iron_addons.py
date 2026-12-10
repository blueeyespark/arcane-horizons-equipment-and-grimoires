"""Static native Iron API review of staged discovery jars; no foreign classes executed."""
from pathlib import Path
import json, sys
from audit_six_pack_addon_linkage import native_types, inspect_addon

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT/'build/addon-discovery-2026-11-12'


def main():
    sys.stdout.reconfigure(encoding='utf-8')
    candidates = json.loads((OUT/'STAGED_CANDIDATES.json').read_text())
    results = []
    cache = {}
    for pack in range(1, 7):
        profile = ROOT.parents[2]/('magic play test'+(' '+str(pack) if pack > 1 else ''))
        manifest = json.loads((profile/'ARCANE_HORIZONS_TEST_PACK.json').read_text())
        iron = manifest['iron']
        if iron not in cache:
            cache[iron] = native_types(profile/'mods'/f'irons_spellbooks-1.20.1-{iron}.jar')
        rows = []
        for candidate in candidates:
            if 'error' in candidate:
                continue
            path = OUT/'staged'/candidate['slug']/candidate['file']
            review = inspect_addon(path, cache[iron])
            rows.append(dict(slug=candidate['slug'], **review))
        result = dict(pack=pack, forge=manifest['forge'], iron=iron,
                      runtime_verified=False, candidates=rows)
        results.append(result)
        print(f"Pack {pack}, Iron {iron}: {sum(not r['review_findings'] and not r['parse_errors'] for r in rows)}/{len(rows)} without static native linkage findings", flush=True)
    (OUT/'STATIC_NATIVE_API_REVIEW.json').write_text(json.dumps(results, indent=2)+'\n')


if __name__ == '__main__':
    main()
