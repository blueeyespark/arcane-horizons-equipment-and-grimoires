"""Build separate native-family candidates only after six current-source fixture results exist."""
from pathlib import Path
import argparse,hashlib,json,os,re,subprocess,zipfile
from run_compatibility_profile import ROOT,source_hash
from verify_native_orb_mixins import verify

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--version',default='5.6.207-dev')
    parser.add_argument('--offline',action='store_true')
    parser.add_argument('--report',help='Candidate receipt path inside the shared project')
    parser.add_argument('--yay-only',action='store_true',help='User-directed main-target delivery; does not certify or update compatibility mirrors')
    parser.add_argument('--ritual-addons',action='store_true',help='Require exact-source addon attunement fixture acceptance')
    options=parser.parse_args()
    assert re.fullmatch(r'[0-9]+\.[0-9]+\.[0-9]+(?:-[A-Za-z0-9.-]+)?',options.version),'Invalid artifact version'
    current=source_hash();proof=json.loads((ROOT/'build/six-pack-native-port-progress.json').read_text())
    if options.yay_only:
        receipts=[json.loads(p.read_text()) for p in (ROOT/'build/compatibility-runs').glob('yay-47.4.10-iron-3.15.6-*/RESULT.json')]
        baseline=any(r.get('source_sha256')==current and r.get('passed') and r.get('source_unchanged') and r.get('reported_pass_counts')==[127] for r in receipts)
        ritual_receipts=[json.loads(p.read_text()) for p in (ROOT/'build/grimoire-ritual').glob('fixture-*/RESULT.json')]
        ritual=any(r.get('source_sha256')==current and r.get('passed') and r.get('source_unchanged')
                   and r.get('reported_pass_counts')==[140] and r.get('core_tests')==127
                   and r.get('ritual_tests')==13 and r.get('expected_tests')==140
                   and r.get('native_preflight',{}).get('passed') and r.get('gradle_exit_code')==0
                   for r in ritual_receipts)
        assert baseline or ritual,'Current-source Yay fixture required'
        if options.ritual_addons:
            addon_receipts=[json.loads(p.read_text()) for p in (ROOT/'build/grimoire-ritual').glob('addon-fixture-*/RESULT.json')]
            assert any(r.get('passed') and r.get('source_sha256')==current and r.get('source_unchanged')
                       and r.get('expected_tests')==149 and r.get('reported_pass_counts')==[149]
                       and r.get('gradle_exit_code')==0 for r in addon_receipts),'Current-source addon attunement fixture required'
    else:
        assert proof['source_sha256']==current and proof['all_six_native_fixtures_passed'],'Six current-source fixtures required' 
    gradle=next((Path.home()/'.gradle/wrapper/dists/gradle-8.8-bin').glob('*/gradle-8.8/bin/gradle.bat'))
    java=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/java.exe'))
    families=[('iron34','1.20.1-3.4.0','47.2.20',None,['1.20.1-3.4.0','1.20.1-3.4.0.11']),('modern','1.20.1-3.16.3','47.4.10','1.20.1-2.2.0',['1.20.1-3.15.0','1.20.1-3.15.6','1.20.1-3.16.3'])]
    if options.yay_only:families=[f for f in families if f[0]=="modern"]
    results=[]
    for family,iron,forge,lib,targets in families:
        args=[str(gradle),'build','-Pmod_version='+options.version,'-PironSpellsVersion='+iron,'-Pforge_version='+forge,'-PportableRuntime=true']
        if options.offline:args.append('--offline')
        args += ['-PironLibVersion='+lib] if lib else ['-PincludeIronLib=false']
        log=ROOT/'build'/('package-native-port-'+family+'.log')
        with log.open('w',encoding='utf-8') as stream:r=subprocess.run(args,cwd=ROOT,env=dict(os.environ,JAVA_HOME=str(java.parent.parent)),stdout=stream,stderr=subprocess.STDOUT)
        assert r.returncode==0 and 'BUILD SUCCESSFUL' in log.read_text(),'Candidate build failed: '+family
        jar=ROOT/'build/libs'/('arcane_horizons_equipment_and_grimoires-'+options.version+('-iron34' if family=='iron34' else '')+'.jar')
        with zipfile.ZipFile(jar) as z:
            metadata=z.read('META-INF/mods.toml').decode()
            assert '${iron_compatibility_range}' not in metadata
            assert ('[1.20.1-3.4.0,1.20.1-3.15.0)' if family=='iron34' else '[1.20.1-3.15.0,)') in metadata
            assert not any(n.startswith('io/redspace/') for n in z.namelist()),'Foreign classes must not be packaged'
            bundled=json.loads(z.read('META-INF/jarjar/metadata.json'))['jars']
            extras=[r for r in bundled if r['identifier']==dict(group='io.github.llamalad7',artifact='mixinextras-forge')]
            assert len(extras)==1,'The release must contain its negotiated MixinExtras dependency'
            library=extras[0]
            assert library['version']['artifactVersion']=='0.5.5' and library['version']['range']=='[0.5.5,0.6)'
            assert hashlib.sha256(z.read(library['path'])).hexdigest()=='42564e02756fbdf78e1f1fd2115fe2d01fb42497ba3be2a3c261da2058122533','Bundled runtime differs from the checksum-verified official input'
            assert not any(n.startswith('com/llamalad7/') for n in z.namelist()),'Keep library classes in their negotiated archive'
        natives=[]
        for version in targets:
            name='irons_spellbooks-'+version+'.jar'
            candidates=[ROOT/'build/compatibility-libs'/name,ROOT.parent/name,ROOT.parents[2]/'magic play test/mods'/name,ROOT.parents[2]/'magic play test 3/mods'/name,ROOT.parents[2]/'magic play test 4/mods'/name]
            natives.append(next(p for p in candidates if p.is_file()))
        mc=Path(r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Install/libraries/net/minecraft/client/1.20.1-20230612.114412/client-1.20.1-20230612.114412-srg.jar')
        static=subprocess.run(['python',str(ROOT/'tools/verify_production_mixins.py'),str(jar),str(mc)],cwd=ROOT,capture_output=True,text=True)
        (ROOT/'build'/('native-port-vanilla-'+family+'.log')).write_text(static.stdout+static.stderr)
        assert static.returncode==0,'Production vanilla hook mismatch: '+family
        checks=verify(jar,natives)
        (ROOT/'build'/('native-port-hooks-'+family+'.json')).write_text(json.dumps(checks,indent=2)+'\n')
        assert source_hash()==current,'Product sources changed during packaging'
        results.append(dict(family=family,artifact=str(jar),sha256=hashlib.sha256(jar.read_bytes()).hexdigest(),native_checks=len(checks['checks'])))
        print('Built and verified',family,flush=True)
    destination=ROOT/('build/storage-polish-'+options.version.split('.')[2].split('-')[0]+'/YAY_CANDIDATE.json') if options.yay_only else ROOT/'build/native-port-candidates.json'
    if options.report:
        destination=(ROOT/options.report).resolve()
        assert destination.is_relative_to(ROOT.resolve()),'Receipt must remain inside the project'
    destination.parent.mkdir(parents=True,exist_ok=True)
    destination.write_text(json.dumps(dict(source_sha256=current,version=options.version,artifacts=results,installed=False,full_pack_acceptance='pending',scope='Yay main-target candidate; compatibility mirrors unchanged' if options.yay_only else 'six native families'),indent=2)+'\n')
if __name__=='__main__':main()
