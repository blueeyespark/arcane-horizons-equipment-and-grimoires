"""Read-only direct Iron API review of the selected fantasy batch."""
import argparse
import hashlib
import json
from pathlib import Path
import sys
from expand_fantasy import CANDIDATES

sys.path.insert(0, str(Path(__file__).resolve().parents[2] / 'tools'))
from audit_six_pack_addon_linkage import native_types, inspect_addon

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--mods', type=Path, required=True)
    parser.add_argument('--lock', type=Path, required=True)
    parser.add_argument('--out', type=Path, required=True)
    parser.add_argument('--previous-lock', type=Path, help='Review every new archive relative to this prior accepted lock instead of the fixed fantasy batch')
    parser.add_argument('--retire', action='append', default=[], help='Exact explicitly retired archive from the previous lock')
    args = parser.parse_args()
    lock = json.loads(args.lock.read_text(encoding='utf8'))
    records = {r['filename']: r for r in lock['mods']}
    native = next(r for r in lock['mods'] if any(m['modId'] == 'irons_spellbooks' for m in r['mods']))
    def verified(record):
        path = args.mods / record['filename']
        assert hashlib.sha512(path.read_bytes()).hexdigest() == record['sha512']
        return path
    types = native_types(verified(native))
    names = [name for name, _ in CANDIDATES]
    if args.previous_lock:
        old = json.loads(args.previous_lock.read_text(encoding='utf8'))
        previous = {r['filename']: r['sha512'] for r in old['mods']}
        assert previous.keys()-records.keys() == set(args.retire)
        assert all(records[name]['sha512'] == digest for name, digest in previous.items() if name not in args.retire)
        names = [name for name in records if name not in previous]
    rows = [dict(filename=name, sha256=records[name]['sha256'],
                 **inspect_addon(verified(records[name]), types)) for name in names]
    result = dict(iron=lock['iron'], native_sha256=native['sha256'], rows=rows,
        scope='Static direct Iron class/method/field references only. Unknown external hierarchies, other provider APIs, runtime adapters, client rendering and actual casts require separate acceptance.')
    args.out.parent.mkdir(parents=True, exist_ok=True)
    args.out.write_text(json.dumps(result, indent=2) + '\n', encoding='utf8')
    counts = dict(archives=len(rows), findings=sum(len(r['review_findings']) for r in rows),
                  parse_errors=sum(len(r['parse_errors']) for r in rows))
    print(json.dumps(counts))
    if counts['findings'] or counts['parse_errors']:
        raise SystemExit(1)

if __name__ == '__main__':
    main()
