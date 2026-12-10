"""Check the shared particle/summon API script under both production Forge sandbox engines."""
from pathlib import Path
import hashlib,json,subprocess
from run_compatibility_profile import ROOT
from check_shared_casting_script import JAVA

def main():
    out=ROOT/'build/iron-addon-api-bridge';out.mkdir(parents=True,exist_ok=True)
    mods=ROOT.parents[2]/'magic play test/mods'
    originals=[mods/name for name in ['advs_spells_arts-1.0.0.a-forge-1.20.1.jar','power_of_the_void-0.3.4-BETA.jar','ias_spellbooks-1.1.0-1.20.1.jar']]
    script=ROOT/'src/main/resources/coremods/arcane_horizons_iron_addon_api.js'
    results=[]
    for pack in [6,1]:
        args=max((ROOT/'build/production-client-probes').glob(f'pack-{pack}-*/java.args'),key=lambda p:p.stat().st_mtime)
        cp=next(json.loads(line).split('=',1)[1] for line in args.read_text().splitlines() if line.startswith('"-DlegacyClassPath='))
        classes=out/'classes';classes.mkdir(exist_ok=True)
        compile=subprocess.run([str(JAVA/'javac.exe'),'-cp',cp,'-d',str(classes),str(ROOT/'tools/compatibility/ForgeAddonApiScriptCheck.java')],capture_output=True,text=True)
        assert compile.returncode==0,compile.stdout+compile.stderr
        module_args=[]
        if pack==1:
            modules=[p for p in cp.split(';') if any(s in p.replace('\\','/') for s in ['/cpw/mods/modlauncher/','/cpw/mods/securejarhandler/','/org/ow2/asm/','/net/sf/jopt-simple/','/org/apache/logging/log4j/log4j-api/','/org/apache/logging/log4j/log4j-core/'])]
            module_args=['--module-path',';'.join(modules),'--add-modules','ALL-MODULE-PATH','--add-opens','cpw.mods.modlauncher/cpw.mods.modlauncher=ALL-UNNAMED']
            cp=';'.join(p for p in cp.split(';') if p not in modules)
        run=subprocess.run([str(JAVA/'java.exe'),*module_args,'-Dah.script.nativeLauncher='+str(pack==1).lower(),'-cp',str(classes)+';'+cp,'net.minecraftforge.coremod.ForgeAddonApiScriptCheck',str(script),str(out/f'engine-pack{pack}'),*map(str,originals)],capture_output=True,text=True)
        (out/f'ENGINE_PACK{pack}.txt').write_text(run.stdout+run.stderr)
        assert run.returncode==0,run.stdout+run.stderr
        results.append(dict(pack=pack,result=run.stdout.strip()))
    def exported(pack):return {str(p.relative_to(out/f'engine-pack{pack}')):hashlib.sha256(p.read_bytes()).hexdigest() for p in (out/f'engine-pack{pack}').rglob('*.class')}
    assert exported(1)==exported(6) and len(exported(1))==9
    (out/'SCRIPT_CHECKS.json').write_text(json.dumps(dict(script_sha256=hashlib.sha256(script.read_bytes()).hexdigest(),original_addon_sha256={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in originals},engines=results,identical_transformed_classes=exported(1),gameplay_verified=False),indent=2)+'\n')
    for row in results:print(row['result'])

if __name__=='__main__':main()
