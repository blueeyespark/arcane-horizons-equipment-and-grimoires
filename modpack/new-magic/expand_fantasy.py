"""Stage the reviewed fantasy batch from verified original reference archives.

This selects candidates only. Run dependency, direct Iron symbol and production
server checks before accepting its output or applying an additive installation.
"""
import argparse
import json
from pathlib import Path
from assemble_foundation import Builder, CLIENT_ONLY

CANDIDATES = [
    ('draconic_spells-1.6.jar', 'iron-addon'),
    ('codinglitchs_sorcery-1.20.1-1.0.0.jar', 'iron-addon'),
    ('irons_spells_delight-1.1.41.jar', 'iron-addon'),
    ('L_Enders_Cataclysm-3.31.jar', 'encounters'),
    ('lionfishapi-3.0.jar', 'library'),
    ('cataclysm_spellbooks-1.2.9-1.20.1-all.jar', 'iron-addon'),
    ('azurelib-neo-1.20.1-3.1.20.jar', 'library'),
    ('esoteric_spell-1.3.71-all.jar', 'iron-addon'),
]

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--reference', type=Path, action='append', required=True)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    CLIENT_ONLY.update(['enchdesc', 'travelerstitles'])
    path = args.out / 'pack.lock.json'
    before = json.loads(path.read_text(encoding='utf8'))
    builder = Builder(args.reference, args.out)
    for filename, category in CANDIDATES:
        builder.local(filename, category)
    lock = json.loads(path.read_text(encoding='utf8'))
    lock['version'] = '0.4.0-fantasy-content'
    old = {r['filename']: r['sha512'] for r in before['mods']}
    new = {r['filename']: r['sha512'] for r in lock['mods']}
    assert all(new.get(name) == digest for name, digest in old.items())
    path.write_text(json.dumps(lock, indent=2) + '\n', encoding='utf8')
    print(json.dumps({'staged_archives': len(new), 'added': sorted(new.keys() - old.keys())}))

if __name__ == '__main__':
    main()
