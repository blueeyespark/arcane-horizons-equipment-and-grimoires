"""Install source-verified family test candidates with backups; do not change foreign jars or saves."""
from pathlib import Path
import argparse,hashlib,json,re,shutil
from run_compatibility_profile import ROOT,source_hash
from build_iron_addon_knowledge import product_parity
BASE=Path(r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Instances').resolve()
def sha(p):
    with p.open('rb') as f:return hashlib.file_digest(f,'sha256').hexdigest()
def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--apply',action='store_true');args=parser.parse_args()
    proof=json.loads((ROOT/'build/native-port-candidates.json').read_text());current=source_hash()
    version=proof.get('version','5.6.206-dev')
    assert re.fullmatch(r'[0-9]+\.[0-9]+\.[0-9]+(?:-[A-Za-z0-9.-]+)?',version),'Invalid candidate version'
    assert proof['source_sha256']==current
    matrix=json.loads((ROOT/'build/six-pack-native-port-progress.json').read_text())
    assert matrix['all_six_native_fixtures_passed'] and matrix['source_sha256']==current
    parity=product_parity()
    assert parity['version']==version and not parity['unexpected_differences'],'Shared-product parity required before distribution'
    artifacts={a['family']:a for a in proof['artifacts']};plans=[]
    for n in range(1,7):
        profile=(BASE/('magic play test'+(' '+str(n) if n>1 else ''))).resolve()
        assert profile.parent==BASE and profile.is_dir()
        family='modern' if n<=4 else 'iron34';candidate=artifacts[family];source=Path(candidate['artifact'])
        assert sha(source)==candidate['sha256']
        manifest_path=profile/'ARCANE_HORIZONS_TEST_PACK.json';manifest=json.loads(manifest_path.read_text())
        actual={p.name:sha(p) for p in (profile/'mods').glob('*.jar')}
        expected={f['name']:f['sha256'].lower() for f in manifest['files']}
        assert actual==expected,'Profile changed since inventory: '+profile.name
        old=[name for name in actual if name.startswith('arcane_horizons_equipment_and_grimoires-')]
        assert len(old)<=1,'Ambiguous installed Arcane Horizons: '+profile.name
        plans.append((profile,manifest_path,manifest,actual,old,source,candidate,family))
    review=[dict(profile=p.name,role='addon regression' if index==0 else 'compatibility mirror',version=version,family=f,remove=old,install=s.name,sha256=c['sha256']) for index,(p,mp,m,a,old,s,c,f) in enumerate(plans)]
    (ROOT/'build/native-port-install-plan.json').write_text(json.dumps(review,indent=2)+'\n')
    if not args.apply:print(json.dumps(review,indent=2));return
    applied=[]
    for profile,manifest_path,manifest,actual,old,source,candidate,family in plans:
        backup=profile/('arcane-horizons-pack-backups/native-port-'+version);backup.mkdir(parents=True,exist_ok=True)
        if not (backup/manifest_path.name).exists():shutil.copy2(manifest_path,backup/manifest_path.name)
        for name in old:
            original=profile/'mods'/name;save=backup/(name+'.disabled')
            if not save.exists():shutil.copy2(original,save)
            assert sha(save)==actual[name]
        manifest_before=manifest_path.read_bytes()
        destination=profile/'mods'/source.name
        try:
            shutil.copy2(source,destination);assert sha(destination)==candidate['sha256']
            for name in old:
                if name!=source.name:(profile/'mods'/name).unlink()
            final={name:value for name,value in actual.items() if name not in old};final[source.name]=candidate['sha256']
            assert {p.name:sha(p) for p in (profile/'mods').glob('*.jar')}==final
            manifest.update(full_arcane_horizons=True,arcane_horizons_build=version,arcane_horizons_family=family,full_pack_acceptance='pending',scope='Full mod included; six native-family fixtures passed. Installed addon combination and client gameplay remain pending.',files=[dict(name=k,sha256=v) for k,v in sorted(final.items())])
            manifest['client_startup']=dict(status='pending_current_build_startup',scope='Previous startup evidence belongs to the replaced product archive; retest the new inventory.')
            manifest_path.write_text(json.dumps(manifest,indent=2)+'\n',encoding='utf-8')
            (profile/('ARCANE_HORIZONS_'+version+'_TEST_NOTES.txt')).write_text('Arcane Horizons '+version+': '+family+' native-family test candidate.\nBackups: '+str(backup)+'\nNative runtime fixture passed for this assigned Forge/Iron version.\nFull installed-addon startup and gameplay are pending, not certified.\nDo not mix the modern and iron34 artifacts. Existing Forge, addon jars, configs and saves were not changed.\n',encoding='utf-8')
        except Exception:
            if destination.exists() and destination.name not in old:destination.unlink()
            for name in old:shutil.copy2(backup/(name+'.disabled'),profile/'mods'/name)
            manifest_path.write_bytes(manifest_before)
            raise
        applied.append(dict(profile=profile.name,family=family,artifact=source.name,sha256=candidate['sha256'],backup=str(backup)))
        (ROOT/'build/native-port-installation.json').write_text(json.dumps(dict(source_sha256=current,installed=applied,full_six_pack_ready=False),indent=2)+'\n')
        print('Installed verified test candidate:',profile.name,family,flush=True)
if __name__=='__main__':main()
