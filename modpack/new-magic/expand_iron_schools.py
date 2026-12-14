"""Stage exact original Iron school addons and the required dragon content provider.

No standalone second magic progression system is selected. Staging is not runtime
or gameplay acceptance; replay the final accepted inventory with fetch_locked.py.
"""
import argparse, json
from pathlib import Path
from assemble_foundation import Builder, CLIENT_ONLY

CANDIDATES = [
    ('eclipse_arcana-1.20.1-1.2.0.jar', 'iron-addon'),
    ('order_quarter_spell-1.0.4.jar', 'iron-addon'),
    ('universal_spell-1.0.4-all.jar', 'iron-addon'),
    ('hyper_n_hieis_shenanigans-forge-1.20.1-1.0.1.jar', 'iron-addon'),
    ('pactmagic-1.20.1-forge-1.0.0.jar', 'iron-addon'),
    ('ice_and_fire_spellbooks-2.3.2-1.20.1.jar', 'iron-addon'),
    ('iceandfire-2.1.13-1.20.1-beta-5.jar', 'encounters'),
    ('citadel-2.6.3-1.20.1.jar', 'library'),
]

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--reference', type=Path, action='append', required=True)
    parser.add_argument('--out', type=Path, required=True)
    args=parser.parse_args()
    path=args.out/'pack.lock.json'
    before=json.loads(path.read_text(encoding='utf8'))
    CLIENT_ONLY.update(['enchdesc','travelerstitles'])
    builder=Builder(args.reference,args.out)
    for filename,category in CANDIDATES:builder.local(filename,category)
    lock=json.loads(path.read_text(encoding='utf8'));lock['version']='0.5.0-iron-schools'
    wanted={r['filename']:r['sha512'] for r in lock['mods']}
    assert all(wanted[r['filename']]==r['sha512'] for r in before['mods'])
    path.write_text(json.dumps(lock,indent=2)+'\n',encoding='utf8')
    print(json.dumps({'staged_archives':len(wanted)}))

if __name__=='__main__':main()
