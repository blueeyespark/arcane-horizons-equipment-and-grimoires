"""Evaluate staged declared requirements against actual installed mod metadata with Maven."""
from pathlib import Path
import json, sys
from check_pack_versions import maven_probe

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'build/addon-discovery-2026-11-12'


def main():
    sys.stdout.reconfigure(encoding='utf-8')
    inventory=json.loads((OUT/'LOCAL_INVENTORY.json').read_text())
    staged=json.loads((OUT/'STAGED_CANDIDATES.json').read_text())
    rows=[]; pairs=[]; checked=[]
    for pack in range(1,7):
        profile=ROOT.parents[2]/('magic play test'+(' '+str(pack) if pack>1 else ''))
        manifest=json.loads((profile/'ARCANE_HORIZONS_TEST_PACK.json').read_text())
        versions={'forge':manifest['forge'],'minecraft':'1.20.1'}
        for archive in inventory:
            if archive['pack']==pack and archive['state']=='active':
                for mod in archive.get('mods',[]):
                    versions[mod['modId']]=str(mod.get('version',''))
        for candidate in staged:
            for deps in candidate.get('dependencies',{}).values():
                for dep in deps:
                    if not dep.get('mandatory'):continue
                    value=versions.get(dep['modId'])
                    row=dict(pack=pack,slug=candidate['slug'],dependency=dep['modId'],
                             required_range=dep.get('versionRange','[0,)'),installed_version=value)
                    if value is None:row['result']='missing'
                    elif not value or '${' in value:row['result']='unresolved_manifest_version'
                    else:
                        row['result']='pending';pairs.append((row['required_range'],value));checked.append(row)
                    rows.append(row)
    answers=maven_probe(pairs)
    for row,answer in zip(checked,answers):
        row['result']={'true':'declared_range_satisfied','false':'declared_range_rejected','unknown':'unrecognized_range'}[answer]
    (OUT/'DECLARED_RANGE_REVIEW.json').write_text(json.dumps(rows,indent=2)+'\n')
    print(json.dumps(dict(requirements=len(rows), evaluated=len(checked), rejected=sum(r['result']=='declared_range_rejected' for r in rows), missing=sum(r['result']=='missing' for r in rows))))


if __name__=='__main__':main()
