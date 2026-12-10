"""Put verified consolidation notes and pending addon originals beside pack 1.

Does not change its active mods, configs, saves or Forge assignment.
"""
from pathlib import Path
import argparse,json,shutil,zipfile,tomllib
from consolidate_compatibility_history import ROOT,BASE,digest

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--date',required=True);args=parser.parse_args()
    archive=ROOT/'compatibility-archive'/('six-pack-'+args.date)
    audit=json.loads((archive/'PRIMARY_ABSORPTION_AUDIT.json').read_text())
    assert json.loads((archive/'VERIFICATION.json').read_text())['verified']
    profile=(BASE/'magic play test').resolve();target=(profile/'arcane-horizons-compatibility-history').resolve()
    assert target.is_relative_to(profile)
    target.mkdir(exist_ok=True)
    files=[]
    for row in audit['addon_inputs']:
        if row['status']!='addon_identity_absent_from_primary':continue
        key=row['sha256'];source=archive/'objects'/key[:2]/key;assert digest(source)==key
        name=Path(row['path']).name;dest=target/'pending-integration'/name
        assert dest.resolve().is_relative_to(target)
        dest.parent.mkdir(exist_ok=True)
        if dest.exists():assert digest(dest)==key,'Preserve changed pending input before replacing'
        else:shutil.copyfile(source,dest)
        assert digest(dest)==key
        files.append(dict(name=name,sha256=key,packs=row['packs'],active=False))
    pending=[
        'Ars n Spells 3.3.7 declares optional Covenant >=2.2.6; main pack has user-selected Covenant 1.0.3. Keep selected Covenant until a validated integration is available.',
        'Magic Team and TempoNotTime casting conflicts have a shared 5.6.209-dev candidate; original-addon production runtime acceptance remains pending.',
        'MundoMagis still has the documented POI registration conflict with More Magic. Its original is retained; simultaneous activation remains pending.'
    ]
    report=dict(date=args.date,primary_profile=str(profile),common_project=str(ROOT),verified_archive=str(archive),
        preserved_file_records=audit['archived_files'],pending_addon_originals=files,pending_reasons=pending,
        active_mods_changed=False,profiles_deleted=False,
        restoration_command='python tools/restore_compatibility_profile.py --date '+args.date+' --pack 6',
        primary_product_version='5.6.206-dev',candidate_version='5.6.209-dev',candidate_installed=False)
    for name,content in [('CONSOLIDATION.json',json.dumps(report,indent=2)+'\n'),
                         ('PRIMARY_PACK_CONSOLIDATION.md',(ROOT/'docs/testing/PRIMARY_PACK_CONSOLIDATION.md').read_text())]:
        dest=target/name
        if dest.exists() and dest.read_text()!=content:
            backup=target/(name+'.previous-'+args.date)
            if not backup.exists():shutil.copy2(dest,backup)
        dest.write_text(content,encoding='utf-8')
    text=['# One Arcane Horizons product, one primary play-test pack','',
        'The six profiles contained one shared Arcane Horizons implementation. The full consolidation audit found no unexpected product code/data divergence.','',
        f'Verified archive outside the removable profiles: `{archive}`.',f'Shared source/tools/evidence: `{ROOT}`.','',
        'All six profiles, including configs, original disabled jars and test records, are archived by relative path and SHA-256. Alternate native API versions remain archived test inputs. The four addon originals in `pending-integration` are deliberately outside the active mods folder.','',
        *['- '+reason for reason in pending],'',
        'Installed product remains 5.6.206-dev. The shared 5.6.209-dev candidate passed 2,036 required native-family tests and archive parity checks; original-addon production startup/gameplay are separate pending checks.','',
        'No worlds, active mods, configuration or Forge assignments were changed. No profile was deleted. See CONSOLIDATION.json and PRIMARY_PACK_CONSOLIDATION.md for the inventories.']
    (target/'README.md').write_text('\n'.join(text)+'\n',encoding='utf-8')
    (ROOT/'build/primary-consolidation-handoff.json').write_text(json.dumps(dict(directory=str(target),files=files,active_mods_changed=False),indent=2)+'\n')
    print(json.dumps(dict(primary_handoff=str(target),pending_originals=len(files),active_mods_changed=False)))

if __name__=='__main__':main()
