"""Retire three historical addon patches using exact dual-engine output equivalence.

This is the user's requested no-client migration pass. No startup/gameplay pass is
claimed. All original class inputs reproduce previously repaired outputs, and all
other archive entries must be identical. Original files are copied whole.
"""
from pathlib import Path
import argparse,hashlib,json,shutil,time,zipfile
from run_compatibility_profile import ROOT,source_hash

OUT=ROOT/'build/shared-composition-addons'
def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def sha(p):
    with p.open('rb') as s:return hashlib.file_digest(s,'sha256').hexdigest()
def inventory(p):return {f.name:sha(f) for f in p.glob('*.jar')}
def write(p,v):p.write_text(json.dumps(v,indent=2)+'\n',encoding='utf-8')

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--apply',action='store_true');args=parser.parse_args()
    candidate=read(ROOT/'build/native-port-candidates.json');matrix=read(ROOT/'build/six-pack-native-port-progress.json');checks=read(OUT/'SCRIPT_CHECKS.json')
    assert candidate['source_sha256']==matrix['source_sha256']==source_hash() and matrix['all_six_native_fixtures_passed']
    bootstrap=read(OUT/'BOOTSTRAP_INPUTS.json');assert bootstrap['source_sha256']==source_hash()
    assert bootstrap['checker_sha256']==sha(ROOT/'tools/check_shared_addon_bootstrap_inputs.py')
    assert checks['classes']==8 and len(checks['archives'])==3 and len(checks['engines'])==2
    assert sha(ROOT/'src/main/resources/coremods/arcane_horizons_remaining_addons.js')==checks['script_sha256']
    assert sha(ROOT/'tools/compatibility/ForgeRemainingAddonCheck.java')==checks['checker_java_sha256']
    assert sha(ROOT/'tools/check_shared_composition_addons.py')==checks['checker_python_sha256']
    for path,digest in checks['input_hashes'].items():assert sha(Path(path))==digest
    for pack in [1,6]:
        actual={str(p.relative_to(OUT/f'engine-pack{pack}')):sha(p) for p in (OUT/f'engine-pack{pack}').rglob('*.class')}
        assert actual==checks['transformed_classes']
    # Ensure every affected profile already carries our complete registered repair.
    for family in ['modern','iron34']:
        artifact=next(a for a in candidate['artifacts'] if a['family']==family);assert sha(Path(artifact['artifact']))==artifact['sha256']
        with zipfile.ZipFile(artifact['artifact']) as jar:
            assert json.loads(jar.read('META-INF/coremods.json'))['arcane_horizons_remaining_addons']=='coremods/arcane_horizons_remaining_addons.js'
            assert hashlib.sha256(jar.read('coremods/arcane_horizons_remaining_addons.js')).hexdigest()==checks['script_sha256']
            assert json.loads(jar.read('school_equipment_complements.mixins.json'))['plugin']=='com.blueeyespark.schoolequipment.compat.SharedAddonBootstrap'
            assert 'com/blueeyespark/schoolequipment/compat/SharedAddonBootstrap.class' in jar.namelist()
    prepared=[]
    profiles=sorted({p for row in checks['archives'] for p in row['profiles']})
    assert profiles==['magic play test','magic play test 2','magic play test 3','magic play test 4','magic play test 5','magic play test 6']
    for name in profiles:
        profile=ROOT.parents[2]/name;assert profile.resolve().parent==ROOT.parents[2].resolve()
        manifest=profile/'ARCANE_HORIZONS_TEST_PACK.json';live=inventory(profile/'mods');record=read(manifest)
        assert live=={r['name']:r['sha256'] for r in record['files']},'Profile changed: '+name
        native=next(r for r in bootstrap['profiles'] if r['profile']==name)
        for identity in ['mmorpg','legendary_monsters']:
            companion=native[identity]
            if companion['present']:assert live[Path(companion['path']).name]==companion['sha256']
        if native['mmorpg']['present']:assert native['mmorpg']['reviewed_cooperative_condition']
        if name=='magic play test 4':assert native['legendary_monsters']['collapsed_only_condition']
        artifact=next(a for a in candidate['artifacts'] if a['family']==('iron34' if name in ['magic play test 5','magic play test 6'] else 'modern'))
        own=[n for n in live if n.startswith('arcane_horizons_equipment_and_grimoires-')]
        assert len(own)==1 and live[own[0]]==artifact['sha256'],'Install our complete shared release first'
        changes=[r for r in checks['archives'] if name in r['profiles']]
        for row in changes:
            assert live[row['name']]==row['patched_sha256'] and sha(Path(row['original']))==row['original_sha256']
            with zipfile.ZipFile(row['original']) as a,zipfile.ZipFile(profile/'mods'/row['name']) as b:
                an={n for n in a.namelist() if not n.endswith('/')};bn={n for n in b.namelist() if not n.endswith('/')}
                if row['name'].startswith('CGM-'):
                    assert bn-an=={'com/blueeyespark/compatbridge/cgm/KnockbackBridgePlugin.class','com/mrcrayfish/guns/mixin/common/LivingEntityCooperativeMixin.class'} and not an-bn
                    assert sorted(n for n in an if a.read(n)!=b.read(n))==['cgm.mixins.json','cgm.refmap.json']
                    assert json.loads(a.read('cgm.mixins.json'))['plugin']=='com.mrcrayfish.guns.mixin.MixinPlugin'
                else:
                    assert an==bn
                    assert sorted(n for n in an if a.read(n)!=b.read(n))==sorted(row['changed_classes'])
        prepared.append((profile,manifest,record,live,changes))
    assert sum(len(r[4]) for r in prepared)==9
    receipt=dict(version=candidate['version'],source_sha256=source_hash(),variants=3,copies=9,installed=False,minecraft_launched=False,
        acceptance='Two actual Forge script engines reproduce every historical repaired class output; bytecode analysis, idempotence and unsupported controls passed. CGM retains its original plugin/config/refmap and selects the runtime cooperative handler only with its reviewed companion; the other two archives differ only in the proven classes.',
        startup_gameplay_acceptance='Not rerun in this migration pass at user request.',profiles=[])
    if args.apply:
        backups=[]
        try:
            for profile,manifest,record,live,changes in prepared:
                backup=profile/'arcane-horizons-pack-backups'/('shared-composition-addons-'+candidate['version']+'-'+str(time.time_ns()))
                assert backup.resolve().is_relative_to((profile/'arcane-horizons-pack-backups').resolve());backup.mkdir(parents=True)
                before=manifest.read_bytes();(backup/manifest.name).write_bytes(before)
                for row in changes:
                    saved=backup/(row['name']+'.patched-backup');shutil.copy2(profile/'mods'/row['name'],saved);assert sha(saved)==row['patched_sha256']
                backups.append((profile,manifest,before,backup,changes));expected=dict(live)
                for row in changes:
                    destination=profile/'mods'/row['name'];staged=destination.with_name(destination.name+'.restoring')
                    assert not staged.exists();shutil.copy2(row['original'],staged);assert sha(staged)==row['original_sha256'];staged.replace(destination);expected[row['name']]=row['original_sha256']
                assert inventory(profile/'mods')==expected
                record['files']=[dict(name=n,sha256=h) for n,h in sorted(expected.items())]
                record.setdefault('compatibility_restorations',[]).extend(dict(name=r['name'],sha256=r['original_sha256'],source=r['original'],restored_quarantine=[],
                    evidence=str(OUT/'SCRIPT_CHECKS.json'),acceptance=receipt['acceptance']) for r in changes)
                record['client_startup']=dict(status='pending_current_inventory_startup',scope=receipt['startup_gameplay_acceptance'])
                write(manifest,record);receipt['profiles'].append(dict(profile=profile.name,restored=[r['name'] for r in changes],backup=str(backup)))
        except Exception:
            for profile,manifest,before,backup,changes in reversed(backups):
                for row in changes:
                    shutil.copy2(backup/(row['name']+'.patched-backup'),profile/'mods'/row['name'])
                    staged=profile/'mods'/(row['name']+'.restoring')
                    if staged.exists():staged.unlink()
                manifest.write_bytes(before)
            raise
        receipt['installed']=True
    write(OUT/'ACCEPTANCE.json',receipt);print(json.dumps(receipt,indent=2))

if __name__=='__main__':main()
