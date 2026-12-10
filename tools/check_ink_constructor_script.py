"""Check the shared ink overload in both actual Forge sandbox engines."""
from pathlib import Path
import argparse,hashlib,json,subprocess
from run_compatibility_profile import ROOT
from check_shared_casting_script import JAVA

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--script',type=Path,default=ROOT/'src/main/resources/coremods/arcane_horizons_ink_constructor.js')
    options=parser.parse_args();script=options.script.resolve()
    out=ROOT/'build/ink-constructor-bridge';out.mkdir(parents=True,exist_ok=True)
    folders=[ROOT.parent,ROOT/'build/compatibility-libs',ROOT.parents[2]/'magic play test/mods']
    natives=[next(folder/('irons_spellbooks-'+v+'.jar') for folder in folders if (folder/('irons_spellbooks-'+v+'.jar')).is_file())
        for v in ['1.20.1-3.4.0','1.20.1-3.4.0.11','1.20.1-3.15.0','1.20.1-3.15.6','1.20.1-3.16.3']]
    results=[]
    for pack in [6,1]:
        args=max((ROOT/'build/production-client-probes').glob(f'pack-{pack}-*/java.args'),key=lambda p:p.stat().st_mtime)
        cp=next(json.loads(line).split('=',1)[1] for line in args.read_text().splitlines() if line.startswith('"-DlegacyClassPath='))
        classes=out/'classes';classes.mkdir(exist_ok=True)
        compile=subprocess.run([str(JAVA/'javac.exe'),'-cp',cp,'-d',str(classes),str(ROOT/'tools/compatibility/ForgeInkConstructorCheck.java')],capture_output=True,text=True)
        assert compile.returncode==0,compile.stdout+compile.stderr
        module_args=[]
        if pack==1:
            modules=[p for p in cp.split(';') if any(s in p.replace('\\','/') for s in ['/cpw/mods/modlauncher/','/cpw/mods/securejarhandler/','/org/ow2/asm/','/net/sf/jopt-simple/','/org/apache/logging/log4j/log4j-api/','/org/apache/logging/log4j/log4j-core/'])]
            module_args=['--module-path',';'.join(modules),'--add-modules','ALL-MODULE-PATH','--add-opens','cpw.mods.modlauncher/cpw.mods.modlauncher=ALL-UNNAMED']
            cp=';'.join(p for p in cp.split(';') if p not in modules)
        run=subprocess.run([str(JAVA/'java.exe'),*module_args,'-Dah.script.nativeLauncher='+str(pack==1).lower(),'-cp',str(classes)+';'+cp,
            'net.minecraftforge.coremod.ForgeInkConstructorCheck',str(script),str(out/f'engine-pack{pack}'),*map(str,natives)],capture_output=True,text=True)
        (out/f'ENGINE_PACK{pack}.txt').write_text(run.stdout+run.stderr)
        assert run.returncode==0,run.stdout+run.stderr
        results.append(dict(pack=pack,result=run.stdout.strip()));print(run.stdout.strip())
    def outputs(pack):return {p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in (out/f'engine-pack{pack}').glob('*.class')}
    assert outputs(1)==outputs(6) and len(outputs(1))==5
    (out/'SCRIPT_CHECKS.json').write_text(json.dumps(dict(script=str(script),script_sha256=hashlib.sha256(script.read_bytes()).hexdigest(),
        engines=results,native_sha256={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in natives},
        transformed_class_sha256=outputs(1),scope='Native bytecode/API extension controls; real native construction and original-addon registry behavior require separate tests.'),indent=2)+'\n')

if __name__=='__main__':main()
