"""Review preserved addon inputs against pack 1 without combining incompatible versions."""
import argparse,json
from pathlib import Path
from collections import defaultdict
from build_iron_addon_knowledge import ROOT,EXPECTED_DIFFERENCES

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--date',required=True);args=parser.parse_args()
    archive=ROOT/'compatibility-archive'/('six-pack-'+args.date)
    preservation=json.loads((archive/'REPORT.json').read_text())
    verification=json.loads((archive/'VERIFICATION.json').read_text())
    assert verification['verified'] and len(preservation['profiles'])==6
    rows=preservation['all_active_jars'];primary=[r for r in rows if r['pack']==1]
    hashes={r['sha256'] for r in primary};ids={m['id'] for r in primary for m in r.get('mods',[])}
    grouped={}
    for row in rows:
        if row['pack']==1:continue
        key=row['sha256']
        if key not in grouped:
            mod_ids={m['id'] for m in row.get('mods',[])}
            status=('identical_archive_in_primary' if key in hashes else
                'addon_identity_absent_from_primary' if mod_ids-ids else
                'alternate_version_or_local_repair' if mod_ids else 'unclassified_archive_absent_from_primary')
            grouped[key]=dict(sha256=key,path=row['path'],mods=row.get('mods',[]),packs=[],status=status)
        grouped[key]['packs'].append(row['pack'])
    counts=defaultdict(int)
    for row in grouped.values():counts[row['status']]+=1
    # Compare the actual archived product bytes, including repair/script resources.
    import hashlib,tomllib,zipfile
    products=[];contents=[]
    for pack in range(1,7):
        entries=[r for r in rows if r['pack']==pack and any(m['id']=='school_equipment_complements' for m in r.get('mods',[]))]
        assert len(entries)==1,(pack,entries)
        entry=entries[0];key=entry['sha256'];path=archive/'objects'/key[:2]/key
        with zipfile.ZipFile(path) as jar:
            meta=tomllib.loads(jar.read('META-INF/mods.toml').decode('utf-8'))
            content={name:hashlib.sha256(jar.read(name)).hexdigest() for name in jar.namelist() if not name.endswith('/') and '/gametest/' not in name}
        products.append(dict(pack=pack,sha256=key,identity=meta['mods']));contents.append(content)
    base=contents[0];differences=set()
    for content in contents[1:]:
        assert base.keys()==content.keys(),'One profile has unique product files'
        differences.update(k for k in base if base[k]!=content[k])
    assert differences<=EXPECTED_DIFFERENCES,sorted(differences-EXPECTED_DIFFERENCES)
    assert all(row['identity']==products[0]['identity'] for row in products)
    report=dict(date=args.date,all_six_profile_information_preserved=True,
        archived_files=verification['files'],products=products,
        identical_non_test_files=len(base)-len(differences),allowed_native_differences=sorted(differences),
        unexpected_product_differences=[],addon_input_counts=dict(counts),
        addon_inputs=sorted(grouped.values(),key=lambda r:(r['status'],r['path'])),
        primary_active_mods_changed=False,profiles_deleted=False,
        scope='Exact archived data/code comparison; alternate API versions remain preserved references, not simultaneous runtime support claims.')
    target=archive/'PRIMARY_ABSORPTION_AUDIT.json';target.write_text(json.dumps(report,indent=2)+'\n')
    absent=[r for r in report['addon_inputs'] if r['status']=='addon_identity_absent_from_primary']
    lines=['# Primary magic play test consolidation','',
        f"All six profiles and shared implementation/evidence are preserved and independently verified: {verification['files']:,} file records.",'',
        f"Arcane Horizons has {report['identical_non_test_files']:,} identical non-test files across all six profiles. No unexpected product differences exist. Native dependency/API adapters are the only allowed differences.",'',
        '## Addon inputs','', '| Category | Unique archives from packs 2–6 |','| --- | ---: |']
    lines.extend(f'| {name} | {count} |' for name,count in sorted(counts.items()))
    lines+=['','## Addon identities absent from the primary pack','']
    lines.extend(f"- {r['path']}: {', '.join(m['id'] for m in r['mods'])}; preserved from packs {r['packs']}." for r in absent)
    if not absent:lines.append('None. Every declared active Forge addon identity in packs 2–6 is already represented in pack 1.')
    lines+=['', 'All alternate releases and disabled originals remain in the verified archive. Do not copy old Iron/Forge releases or same-ID addon duplicates into the active main pack. Unclassified jars are preserved but require inspection before activation.', '',
        'The primary pack was not modified. No profile was deleted. Gameplay compatibility and unfinished disabled-addon repairs retain their earlier status.']
    (ROOT/'docs/testing/PRIMARY_PACK_CONSOLIDATION.md').write_text('\n'.join(lines)+'\n')
    print(json.dumps(dict(preserved=True,files=verification['files'],unexpected_product_differences=0,addon_input_counts=dict(counts),absent_identities=len(absent))))

if __name__=='__main__':main()
