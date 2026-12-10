"""Compare two captured runtime registries; registry preservation is not gameplay proof."""
from pathlib import Path
import argparse,json,hashlib

KEYS=('items','spells','schools','native_spellbook_items','grimoire_catalog_eligible_spells')

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('baseline',type=Path);parser.add_argument('candidate',type=Path);parser.add_argument('--output',type=Path,required=True)
    args=parser.parse_args()
    before=json.loads(args.baseline.read_text());after=json.loads(args.candidate.read_text())
    changes={}
    for key in KEYS:
        a=set(before[key]);b=set(after[key])
        changes[key]=dict(previous=len(a),current=len(b),removed=sorted(a-b),added=sorted(b-a))
    report=dict(baseline=str(args.baseline.resolve()),candidate=str(args.candidate.resolve()),
        baseline_sha256=hashlib.sha256(args.baseline.read_bytes()).hexdigest(),candidate_sha256=hashlib.sha256(args.candidate.read_bytes()).hexdigest(),
        preserved=all(not r['removed'] for r in changes.values()),changes=changes,
        scope='Captured registry membership only. Does not verify casting, orb application, mastery, saves or multiplayer.')
    args.output.parent.mkdir(parents=True,exist_ok=True);args.output.write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(report,indent=2));assert report['preserved'],'Runtime registry membership was lost'

if __name__=='__main__':main()
