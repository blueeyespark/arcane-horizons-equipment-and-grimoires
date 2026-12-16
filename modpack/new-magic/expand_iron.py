"""Stage exact original Iron addons; runtime acceptance and installation are separate."""
import argparse
import json
from pathlib import Path
from assemble_foundation import Builder, CLIENT_ONLY

CANDIDATES = [
    'paladin_spells-1.20.1-1.1.1.jar',
    'elegant_spells-1.0.0-forge-1.20.1.jar',
    'acolyte-1.20.1-1.0.0.jar',
    'eldritch_arcana-1.0.0.jar',
]

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--reference', type=Path, action='append', required=True)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    CLIENT_ONLY.update(['enchdesc', 'travelerstitles'])
    before = json.loads((args.out / 'pack.lock.json').read_text(encoding='utf8'))
    builder = Builder(args.reference, args.out)
    for filename in CANDIDATES:
        builder.local(filename, 'iron-addon')
    lock = json.loads((args.out / 'pack.lock.json').read_text(encoding='utf8'))
    lock['version'] = '0.3.0-iron-expansion'
    old = {r['filename']: r['sha512'] for r in before['mods']}
    new = {r['filename']: r['sha512'] for r in lock['mods']}
    assert all(new.get(name) == digest for name, digest in old.items())
    (args.out / 'pack.lock.json').write_text(json.dumps(lock, indent=2) + '\n', encoding='utf8')
    print(json.dumps({'staged_archives': len(new), 'added': sorted(new.keys() - old.keys())}))

if __name__ == '__main__':
    main()
