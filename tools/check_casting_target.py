"""Check one exact original mixin with Forge's production Nashorn/ASM engine."""
import argparse,hashlib,json,subprocess
from pathlib import Path

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--client',type=Path,required=True);p.add_argument('--addon',type=Path,required=True);p.add_argument('--target',required=True);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    a.out.mkdir(parents=True,exist_ok=True);args=json.loads((a.client/'OFFLINE_CLIENT_ARGUMENTS.json').read_text())
    java=Path(args[0]);classpath=args[args.index('-cp')+1];classes=a.out/'classes';classes.mkdir(exist_ok=True)
    def run(binary,arguments,label):
        argfile=a.out/(label+'.args');argfile.write_text('\n'.join(json.dumps(str(x),ensure_ascii=False) for x in arguments)+'\n')
        result=subprocess.run([str(binary),'@'+str(argfile)],capture_output=True,text=True,encoding='utf8',errors='replace')
        (a.out/(label+'.log')).write_text(result.stdout+result.stderr,encoding='utf8');assert result.returncode==0,result.stdout+result.stderr
        return result
    run(java.with_name('javac.exe'),['-cp',classpath,'-d',str(classes),'tools/compatibility/ForgeCastingScriptCheck.java'],'compile')
    needles=['/cpw/mods/modlauncher/','/cpw/mods/securejarhandler/','/org/ow2/asm/','/net/sf/jopt-simple/','/org/apache/logging/log4j/log4j-api/','/org/apache/logging/log4j/log4j-core/']
    boot=[s for s in classpath.split(';') if any(n in s.replace('\\','/') for n in needles)]
    ordinary=';'.join(s for s in classpath.split(';') if s not in boot)
    result=run(java,['--module-path',';'.join(boot),'--add-modules','ALL-MODULE-PATH','--add-opens','cpw.mods.modlauncher/cpw.mods.modlauncher=ALL-UNNAMED',
        '-Dah.script.nativeLauncher=true','-Dah.script.target='+a.target,'-cp',str(classes)+';'+ordinary,
        'net.minecraftforge.coremod.ForgeCastingScriptCheck','src/main/resources/coremods/arcane_horizons_casting_composition.js',str(a.out/'transformed-evidence'),str(a.addon)],'native-engine')
    receipt=dict(target=a.target,addon=a.addon.name,original_sha256=hashlib.sha256(a.addon.read_bytes()).hexdigest(),script_sha256=hashlib.sha256(Path('src/main/resources/coremods/arcane_horizons_casting_composition.js').read_bytes()).hexdigest(),passed=True,result=result.stdout.strip(),scope='Original input, production Forge script, bytecode/frame analysis, idempotence and unsupported-signature rejection. No foreign archive written.')
    (a.out/'RESULT.json').write_text(json.dumps(receipt,indent=2)+'\n');print(result.stdout.strip())

if __name__=='__main__':main()
