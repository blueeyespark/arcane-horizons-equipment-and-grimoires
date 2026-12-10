"""Inspect every quarantined original against its selected native Iron API; no loading or edits.

Missing symbols are repair targets, not a claim that every reference is executed.
"""
from pathlib import Path
import hashlib,json,tomllib,zipfile
from run_compatibility_profile import ROOT
from audit_six_pack_addon_linkage import inspect_addon,native_types

def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()

def main():
    audit=json.loads((ROOT/'build/disabled-compatibility-status/AUDIT.json').read_text())
    cache={};scans={};rows=[]
    for profile in audit['profiles']:
        number=profile['pack']
        folder=ROOT.parents[2]/('magic play test'+(' '+str(number) if number>1 else ''))/'mods'
        natives=list(folder.glob('irons_spellbooks-*.jar'));assert len(natives)==1
        native=natives[0];native_sha=sha(native)
        if native_sha not in cache:cache[native_sha]=native_types(native)
        for original in profile['quarantined']:
            archive=Path(original['original']);assert sha(archive)==original['sha256']
            key=(original['sha256'],native_sha)
            if key not in scans:
                scan=inspect_addon(archive,cache[native_sha])
                with zipfile.ZipFile(archive) as jar:
                    meta=tomllib.loads(jar.read('META-INF/mods.toml').decode('utf-8-sig'))
                scans[key]=dict(metadata=meta,scan=scan)
            rows.append(dict(pack=number,archive=original['name'],sha256=original['sha256'],
                native=native.name,native_sha256=native_sha,recorded_failure=original.get('reason','See preserved crash evidence'),**scans[key]))
    out=ROOT/'build/remaining-addon-contracts';out.mkdir(parents=True,exist_ok=True)
    (out/'CONTRACTS.json').write_text(json.dumps(dict(groups=audit['remaining_groups'],copies=len(rows),
        originals_unchanged=True,rows=rows,scope=__doc__),indent=2)+'\n')
    for row in rows:
        findings=row['scan']['review_findings']
        unique={(f['kind'],f['owner'],f.get('name',''),f.get('descriptor','')) for f in findings}
        print(json.dumps(dict(pack=row['pack'],archive=row['archive'],native=row['native'],
            distinct_missing_symbols=len(unique),parse_errors=len(row['scan']['parse_errors']))))

if __name__=='__main__':main()
