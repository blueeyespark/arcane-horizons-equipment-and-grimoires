"""Finish sequential main-output checks and build a local, uninstalled development candidate."""
from pathlib import Path
import hashlib,json,os,subprocess,sys,zipfile
from run_compatibility_profile import ROOT,source_hash

def run(label,args):
    print('START '+label,flush=True)
    with (ROOT/'build'/('addon-linkage-'+label+'.log')).open('w',encoding='utf-8') as log:
        result=subprocess.run(args,cwd=ROOT,env=environment,stdout=log,stderr=subprocess.STDOUT)
    print(('PASS ' if result.returncode==0 else 'FAIL ')+label,flush=True)
    if result.returncode:raise SystemExit(result.returncode)

before=source_hash()
content=max((ROOT/'build/compatibility-runs').glob('content-*/RESULT.json'),key=lambda p:p.stat().st_mtime)
completed=json.loads(content.read_text())
assert completed['passed'] and completed['source_sha256']==before, 'Current curated content run must pass first'
java=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/java.exe'))
gradle=next((Path.home()/'.gradle/wrapper/dists/gradle-8.8-bin').glob('*/gradle-8.8/bin/gradle.bat'))
environment=dict(os.environ,JAVA_HOME=str(java.parent.parent))
for profile in ['legacy-iron-3.15.0','legacy-iron-3.15.2','legacy-iron-3.15.6','core-47.4.28']:
    run(profile,[sys.executable,str(ROOT/'tools/run_compatibility_profile.py'),profile])
run('historical-audit',[sys.executable,str(ROOT/'tools/audit_historical_compilation.py')])
run('development-package',[str(gradle),'build','reobfJar','-Pmod_version=5.6.205-dev'])
jar=ROOT/'build/libs/arcane_horizons_equipment_and_grimoires-5.6.205-dev.jar'
assert jar.is_file(),'Development candidate was not created'
with zipfile.ZipFile(jar) as archive:
    assert '5.6.205-dev' in archive.read('META-INF/mods.toml').decode('utf-8'),'Candidate metadata version mismatch'
    assert 'com/blueeyespark/schoolequipment/compat/AddonNativeApiDiagnostics.class' in archive.namelist()
native=[ROOT/'build/compatibility-libs'/('irons_spellbooks-'+v+'.jar') for v in ['1.20.1-3.15.0','1.20.1-3.15.2','1.20.1-3.15.6']]
native.append(ROOT.parent/'irons_spellbooks-1.20.1-3.16.3.jar')
run('native-production-mixins',[sys.executable,str(ROOT/'tools/verify_native_orb_mixins.py'),str(jar),*[str(p) for p in native],
    '--out',str(ROOT/'build/native-addon-linkage-production-mixins.json')])
mc=Path('C:/Users/YOUR_USERNAME/curseforge/minecraft/Install/libraries/net/minecraft/client/1.20.1-20230612.114412/client-1.20.1-20230612.114412-srg.jar')
run('vanilla-production-mixins',[sys.executable,str(ROOT/'tools/verify_production_mixins.py'),str(jar),str(mc)])
assert before==source_hash(),'Source changed during finalization'
report=dict(artifact=str(jar),sha256=hashlib.sha256(jar.read_bytes()).hexdigest(),source_sha256=before,
            version='5.6.205-dev',installed=False,full_six_pack_ready=False,
            scope='Modern candidate with addon reference diagnostics; static six-pack risks, historical full-mod port and live acceptance remain pending')
(ROOT/'build/native-addon-linkage-candidate.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
print(json.dumps(report,indent=2),flush=True)
