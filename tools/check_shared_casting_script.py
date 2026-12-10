"""Run the shared script through real Forge Nashorn engines; no addon installation."""
from pathlib import Path
import hashlib,json,subprocess
from run_compatibility_profile import ROOT
from reviewed_casting_inputs import original_inputs

JAVA=Path('C:/Users/YOUR_USERNAME/.gradle/jdks/eclipse_adoptium-17-amd64-windows/jdk-17.0.19+10/bin')

def main():
    out=ROOT/'build/shared-casting-bridge';out.mkdir(parents=True,exist_ok=True)
    originals,expected=original_inputs()
    chrono='Chronomancy-forge-1.20.1-1.4.jar'
    frozen=json.loads((ROOT/'build/production-client-probes/pack-1-1795107920420268800/INPUT_HASHES.json').read_text())['archives'][chrono]
    originals[chrono]=str(ROOT.parents[2]/'magic play test/mods'/chrono);expected[chrono]=frozen
    previous=out/'SCRIPT_CHECKS_217.json'
    if not previous.exists():previous.write_bytes((out/'SCRIPT_CHECKS.json').read_bytes())
    assert all(hashlib.sha256(Path(path).read_bytes()).hexdigest()==expected[name] for name,path in originals.items())
    results=[]
    for pack in [6,1]:
        args=max((ROOT/'build/production-client-probes').glob(f'pack-{pack}-*/java.args'),key=lambda p:p.stat().st_mtime)
        cp=next(json.loads(line).split('=',1)[1] for line in args.read_text().splitlines() if line.startswith(chr(34)+'-DlegacyClassPath='))
        classes=out/'classes';classes.mkdir(exist_ok=True)
        compile=subprocess.run([str(JAVA/'javac.exe'),'-cp',cp,'-d',str(classes),str(ROOT/'tools/compatibility/ForgeCastingScriptCheck.java')],capture_output=True,text=True)
        assert compile.returncode==0,compile.stdout+compile.stderr
        module_args=[]
        if pack==1:
            # Modern CoreModEngine reads the real Launcher blackboard. Launcher
            # service discovery requires ModLauncher to live in the BOOT layer.
            module_jars=[p for p in cp.split(';') if any(s in p.replace('\\','/') for s in
                ['/cpw/mods/modlauncher/','/cpw/mods/securejarhandler/','/org/ow2/asm/',
                 '/net/sf/jopt-simple/','/org/apache/logging/log4j/log4j-api/',
                 '/org/apache/logging/log4j/log4j-core/'])]
            module_args=['--module-path',';'.join(module_jars),'--add-modules','ALL-MODULE-PATH',
                '--add-opens','cpw.mods.modlauncher/cpw.mods.modlauncher=ALL-UNNAMED']
            cp=';'.join(p for p in cp.split(';') if p not in module_jars)
        run=subprocess.run([str(JAVA/'java.exe'),*module_args,'-Dah.script.nativeLauncher='+str(pack==1).lower(),'-cp',str(classes)+';'+cp,'net.minecraftforge.coremod.ForgeCastingScriptCheck',
            str(ROOT/'src/main/resources/coremods/arcane_horizons_casting_composition.js'),str(out/f'engine-pack{pack}'),*originals.values()],capture_output=True,text=True)
        (out/f'ENGINE_PACK{pack}.txt').write_text(run.stdout+run.stderr)
        assert run.returncode==0,run.stdout+run.stderr
        results.append(dict(engine_from_pack=pack,result=run.stdout.strip()))
    legacy={str(p.relative_to(out/'engine-pack6')):hashlib.sha256(p.read_bytes()).hexdigest()
        for p in (out/'engine-pack6').rglob('*.class')}
    modern={str(p.relative_to(out/'engine-pack1')):hashlib.sha256(p.read_bytes()).hexdigest()
        for p in (out/'engine-pack1').rglob('*.class')}
    assert len(legacy)==7 and legacy==modern,'The shared script produced different native-family caller bytes'
    prior=json.loads(previous.read_text())['identical_transformed_classes']
    assert len(prior)==6 and all(legacy.get(name)==digest for name,digest in prior.items()),'A previously repaired caller changed unexpectedly'
    script=ROOT/'src/main/resources/coremods/arcane_horizons_casting_composition.js'
    report=dict(script_sha256=hashlib.sha256(script.read_bytes()).hexdigest(),original_addon_sha256=expected,
        engines=results,identical_transformed_classes=legacy,scope='Actual Forge sandbox script and bytecode checks; native runtime composition and gameplay require separate acceptance.')
    (out/'SCRIPT_CHECKS.json').write_text(json.dumps(report,indent=2)+'\n')
    for result in results:print(result['result'])

if __name__=='__main__':main()
