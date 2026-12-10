"""Download author-published research candidates, verify hashes, inspect metadata. Never installs."""
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import hashlib, json, sys, tomllib, urllib.request, zipfile

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'build/addon-discovery-2026-11-12'
SLUGS = [
    'wizard-samurai-irons-spells-addon', 'atlas-additions', 'ima',
    'arcanists-equipage', 'osmiums-magic', 'chixozhmixs-bard-armor',
    'obsidian-arsenal', 'flowery-spells', 'astralrail-cube', 'irons-hexes',
    'arknights-origins-originium-arts', 'woodwalkers-spellbooks',
    'mobbility-addon-irons-spells-n-spellbooks', 'iss-food-spelling',
    'magic-circles-isas-addon', 'unraveling-the-spells',
    'irons-spells-more-interaction', 'bio-add', 'create-enhanced-mastery',
    'spelltrigger', 'elemental-attack-damage-compat-for-irons-spells-and-spellbooks',
    'aces-spell-utils', 'ironsarms',
    'irons-spells-n-spellbooks-restricitons',
]


def inspect(slug, inventory, version_number=None):
    versions = json.loads((OUT / (slug + '-versions.json')).read_text())
    version = (next(v for v in versions if v['version_number'] == version_number)
               if version_number else max(versions, key=lambda r: r['date_published']))
    file = next((f for f in version['files'] if f.get('primary')), version['files'][0])
    folder = OUT / 'staged' / slug
    folder.mkdir(parents=True, exist_ok=True)
    path = folder / Path(file['filename']).name
    if not path.exists():
        request = urllib.request.Request(file['url'], headers={'User-Agent': 'ArcaneHorizons-LocalCompatibilityResearch/1.0'})
        with urllib.request.urlopen(request, timeout=90) as response:
            path.write_bytes(response.read())
    data = path.read_bytes()
    for algorithm, expected in file['hashes'].items():
        if hashlib.new(algorithm, data).hexdigest() != expected:
            raise ValueError(f'{slug}: {algorithm} mismatch')
    with zipfile.ZipFile(path) as jar:
        if jar.testzip() is not None:
            raise ValueError(f'{slug}: corrupt archive')
        meta = tomllib.loads(jar.read('META-INF/mods.toml').decode('utf-8-sig'))
        ids = [m['modId'] for m in meta.get('mods', [])]
        matches = [dict(pack=r['pack'], state=r['state'], file=r['file'])
                   for r in inventory if set(ids).intersection(r.get('mod_ids', []))]
        names = jar.namelist()
        registries = [n for n in names if n.endswith('.class') and
                      any(s in n.lower() for s in ('spellregistry', 'schoolregistry', 'orbregistry'))]
        mixins = [n for n in names if n.endswith('.json') and 'mixin' in n.lower()
                  and not n.startswith(('data/', 'assets/')) and 'refmap' not in n]
        deps = meta.get('dependencies', {})
        routes = []
        for pack in range(1, 7):
            active = {m for r in inventory if r['pack'] == pack and r['state'] == 'active'
                      for m in r.get('mod_ids', [])}
            required = sorted({d['modId'] for ds in deps.values() for d in ds
                               if d.get('mandatory') and d['modId'] not in ('forge', 'minecraft')})
            routes.append(dict(pack=pack, missing_required_mod_ids=sorted(set(required)-active)))
        return dict(slug=slug, version=version['version_number'], date=version['date_published'],
                    file=file['filename'], sha512=hashlib.sha512(data).hexdigest(),
                    verified_author_hashes=list(file['hashes']), mods=meta.get('mods', []),
                    dependencies=deps, existing_identity_matches=matches,
                    new_mod_identity=not matches, registry_classes=registries,
                    mixin_configs=mixins, dependency_presence_only=routes,
                    project_url='https://modrinth.com/mod/'+slug,
                    version_url='https://modrinth.com/mod/'+slug+'/version/'+version['id'],
                    installed=False, runtime_verified=False)


def main():
    sys.stdout.reconfigure(encoding='utf-8')
    inventory = json.loads((OUT / 'LOCAL_INVENTORY.json').read_text())
    def run(slug):
        try:
            result = inspect(slug, inventory)
            print(slug, '|', 'NEW' if result['new_mod_identity'] else 'ALREADY KNOWN',
                  '|', ','.join(m['modId'] for m in result['mods']), flush=True)
            return result
        except Exception as error:
            print(slug, '| ERROR', error, flush=True)
            return dict(slug=slug, error=str(error))
    with ThreadPoolExecutor(max_workers=4) as pool:
        results = list(pool.map(run, SLUGS))
    (OUT / 'STAGED_CANDIDATES.json').write_text(json.dumps(results, indent=2)+'\n')
    print(json.dumps(dict(staged=len(results), new=sum(r.get('new_mod_identity', False) for r in results),
                          errors=sum('error' in r for r in results))))


if __name__ == '__main__':
    main()
