"""Verify every candidate byte and untouched addon entry against preserved original inputs."""
from pathlib import Path
import hashlib, json, zipfile

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'build/addon-backports'

def sha(data):
    return hashlib.sha256(data).hexdigest()

def main():
    path = OUT / 'CANDIDATES.json'
    records = json.loads(path.read_text())
    reports = []
    for row in records:
        source = Path(row['source'])
        if sha(source.read_bytes()) != row['source_sha256']:
            # Installing a patched active jar changes that old source path. Its
            # untouched input is kept by the installer, and must match exactly.
            preserved = source.parent.parent / 'arcane-horizons-pack-backups/addon-restoration-2026-11-11' / (source.name + '.original')
            assert preserved.is_file() and sha(preserved.read_bytes()) == row['source_sha256'], source
            source = preserved
            row['source'] = str(source)
        candidate = Path(row['candidate'])
        assert sha(candidate.read_bytes()) == row['candidate_sha256'], candidate
        changes = {r['entry']: r for r in row['changed_entries']}
        with zipfile.ZipFile(source) as original, zipfile.ZipFile(candidate) as patched:
            expected_names = set()
            unchanged = 0
            for name in original.namelist():
                before = original.read(name)
                change = changes.get(name)
                output_name = change['output_entry'] if change else name
                expected_names.add(output_name)
                after = patched.read(output_name)
                if change:
                    assert sha(before) == change['before'] and sha(after) == change['after'], (candidate, name)
                else:
                    assert before == after, (candidate, name, 'Unrecorded content modification')
                    unchanged += 1
            for addition in row.get('added_entries',[]):
                assert addition['entry'] not in expected_names, candidate
                expected_names.add(addition['entry'])
                assert sha(patched.read(addition['entry'])) == addition['sha256'], candidate
            assert set(patched.namelist()) == expected_names, candidate
        reports.append(dict(candidate=str(candidate), unchanged_entries=unchanged,
            recorded_changed_entries=len(changes), original_source=str(source), status='verified'))
    path.write_text(json.dumps(records, indent=2) + '\n')
    (OUT / 'ARCHIVE_INTEGRITY.json').write_text(json.dumps(reports, indent=2) + '\n')
    print(len(reports), 'candidate archives verified against original sources; no unrecorded content changes')

if __name__ == '__main__':
    main()
