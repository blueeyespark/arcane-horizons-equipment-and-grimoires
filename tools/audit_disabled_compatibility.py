"""Reconcile the six live profiles, preserved originals and restoration ledger."""
from pathlib import Path
from collections import defaultdict
import argparse,datetime,hashlib,json,tomllib,zipfile

ROOT=Path(__file__).resolve().parents[1]
BASE=ROOT.parents[2]

def sha(path):
    with path.open('rb') as stream:return hashlib.file_digest(stream,'sha256').hexdigest()

def ids(path):
    try:
        with zipfile.ZipFile(path) as jar:
            data=tomllib.loads(jar.read('META-INF/mods.toml').decode('utf-8-sig'))
            return [m['modId'] for m in data.get('mods',[])]
    except (KeyError,ValueError,zipfile.BadZipFile):return []

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--date',required=True,help='Client-local report date, YYYY-MM-DD')
    date=datetime.date.fromisoformat(parser.parse_args().date)
    rows=[];groups=defaultdict(list);issues=[]
    for number in range(1,7):
        profile=BASE/('magic play test'+(' '+str(number) if number>1 else ''))
        manifest=json.loads((profile/'ARCANE_HORIZONS_TEST_PACK.json').read_text())
        meta=json.loads((profile/'minecraftinstance.json').read_text(encoding='utf-8-sig'))
        active={}
        jars=list((profile/'mods').glob('*.jar'))
        for jar in jars:
            for mod_id in ids(jar):active.setdefault(mod_id,[]).append(jar.name)
        remaining=[]
        for item in manifest.get('crash_repair_quarantine',[]):
            matches=[p for p in (profile/'arcane-horizons-pack-backups').rglob(item['name']+'*')
                if p.is_file() and p.name in (item['name'],item['name']+'.disabled',item['name']+'.original')]
            original=next((p for p in matches if sha(p)==item['sha256']),None)
            mod_ids=ids(original) if original else []
            same_id={key:active[key] for key in mod_ids if key in active}
            row=dict(pack=number,**item,original=str(original) if original else None,
                original_hash_verified=original is not None,mod_ids=mod_ids,
                active_same_mod_id=same_id,status='active counterpart needs reconciliation' if same_id else 'disabled; compatibility repair pending')
            remaining.append(row);groups[tuple(mod_ids) or (item['name'],)].append(row)
            if original is None:issues.append(dict(pack=number,name=item['name'],issue='Preserved original missing or changed'))
            if same_id:issues.append(dict(pack=number,name=item['name'],issue='Quarantine record has active same-ID counterpart'))
        disabled=[p.name for p in (profile/'mods').iterdir() if p.is_file() and (p.name.endswith('.disabled') or '.jar.' in p.name)]
        products=active.get('school_equipment_complements',[])
        if len(products)!=1:issues.append(dict(pack=number,issue='Expected one Arcane Horizons product',products=products))
        rows.append(dict(pack=number,profile=profile.name,forge=meta['baseModLoader']['forgeVersion'],
            active_jars=len(jars),product_jars=products,quarantined=remaining,
            disabled_files_in_mods=disabled,duplicate_top_level_mod_ids={k:v for k,v in active.items() if len(v)>1}))
    ledger=json.loads((ROOT/'build/addon-backports/RESTORATION_LEDGER.json').read_text())
    restored=sum(len(r.get('startup_verified_installed_packs',[])) for r in ledger)
    restored_checks=[]
    for record in ledger:
        for artifact in record.get('restored_artifacts',[]):
            number=artifact['pack']
            profile=BASE/('magic play test'+(' '+str(number) if number>1 else ''))
            path=profile/'mods'/artifact['name']
            matched=path.is_file() and sha(path)==artifact['sha256']
            restored_checks.append(dict(pack=number,name=artifact['name'],recorded_sha256=artifact['sha256'],active_hash_matches=matched))
            if not matched:issues.append(dict(pack=number,name=artifact['name'],issue='Restored archive is missing or differs from accepted hash'))
    report=dict(date=date.isoformat(),scope='Live top-level Forge archives and explicit crash quarantine; backups are not disabled active mods.',
        profiles=rows,remaining_copies=sum(len(r['quarantined']) for r in rows),remaining_groups=len(groups),
        recorded_restored_copies=restored,restored_archive_checks=restored_checks,issues=issues,
        groups=[dict(mod_ids=list(key),packs=[r['pack'] for r in entries],names=sorted({r['name'] for r in entries}),
            reasons=sorted({r.get('reason','See preserved crash evidence') for r in entries})) for key,entries in sorted(groups.items())])
    out=ROOT/'build/disabled-compatibility-status';out.mkdir(parents=True,exist_ok=True)
    (out/'AUDIT.json').write_text(json.dumps(report,indent=2)+'\n')
    lines=['# Disabled-mod compatibility status','',
        f"Checked {date.strftime('%B %d, %Y')}: **{report['remaining_copies']} quarantined copies across {report['remaining_groups']} mod groups**. The restoration ledger records {restored} startup-verified installed restorations; gameplay remains separate.",
        '', '| Pack | Forge | Active jars | Remaining quarantined |', '| --- | --- | ---: | ---: |']
    for row in rows:lines.append(f"| {row['pack']} | {row['forge']} | {row['active_jars']} | {len(row['quarantined'])} |")
    lines+=['','## Remaining groups','','| Mod ID | Packs | Recorded failure / next repair target |','| --- | --- | --- |']
    for group in report['groups']:
        reasons='; '.join(group['reasons']).replace('|','/')
        lines.append(f"| {', '.join(group['mod_ids'])} | {', '.join(map(str,group['packs']))} | {reasons} |")
    lines+=['','Every listed original is hash-checked against its recorded quarantine input. An active same-ID counterpart is reported as a reconciliation issue, not silently counted as a repair.',
        '',f"Previously restored active archive hashes: **{sum(r['active_hash_matches'] for r in restored_checks)} / {len(restored_checks)}** match their recorded accepted inputs.",
        '',f"Audit issues: **{len(issues)}**. Detailed hashes, paths, active counterparts and top-level duplicate IDs: `build/disabled-compatibility-status/AUDIT.json`.",
        '', '## One product','',
        'The installed profiles are checked for exactly one `school_equipment_complements` archive each. Candidate modern/historical byte parity is checked separately by `tools/build_iron_addon_knowledge.py`. Neither check certifies every addon interaction.',
        '', 'Installed release and candidate acceptance are tracked in `docs/compatibility/SIX_PACK_MOD_STATUS.md`. Compatibility completion, gameplay, save behavior and multiplayer remain pending.', '']
    (ROOT/'docs/testing/DISABLED_MOD_COMPATIBILITY_STATUS.md').write_text('\n'.join(lines),encoding='utf-8')
    print(json.dumps({k:report[k] for k in ['remaining_copies','remaining_groups','recorded_restored_copies','issues']}))

if __name__=='__main__':main()
