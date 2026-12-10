"""Verify the original Mundo wand in both real Forge script engines."""
import json,subprocess,zipfile
from check_shared_workstation_script import ROOT,JAVA,classpath,sha

def main():
    out=ROOT/'build/mundo-server';out.mkdir(exist_ok=True)
    jar=ROOT/'build/compatibility-libs/MundoMagis-1.20.1-1.0.2.jar'
    entry='ru/bananus/mundomagis/common/items/base/AbstractMagicWand.class'
    with zipfile.ZipFile(jar) as archive:(out/'original.class').write_bytes(archive.read(entry))
    script=ROOT/'src/main/resources/coremods/arcane_horizons_mundo_server.js'
    results=[]
    for pack in (6,1):
        cp=classpath(pack);classes=out/'classes';classes.mkdir(exist_ok=True)
        run=subprocess.run([str(JAVA/'javac.exe'),'-cp',cp,'-d',str(classes),str(ROOT/'tools/compatibility/ForgeMundoServerCheck.java')],capture_output=True,text=True)
        assert run.returncode==0,run.stdout+run.stderr
        modules=[]
        if pack==1:
            jars=[p for p in cp.split(';') if any(s in p.replace('\\','/') for s in ['/cpw/mods/modlauncher/','/cpw/mods/securejarhandler/','/org/ow2/asm/','/net/sf/jopt-simple/','/org/apache/logging/log4j/log4j-api/','/org/apache/logging/log4j/log4j-core/'])]
            modules=['--module-path',';'.join(jars),'--add-modules','ALL-MODULE-PATH','--add-opens','cpw.mods.modlauncher/cpw.mods.modlauncher=ALL-UNNAMED'];cp=';'.join(p for p in cp.split(';') if p not in jars)
        run=subprocess.run([str(JAVA/'java.exe'),*modules,'-Dah.script.nativeLauncher='+str(pack==1).lower(),'-cp',str(classes)+';'+cp,'net.minecraftforge.coremod.ForgeMundoServerCheck',str(script),str(out/'original.class'),str(out/f'pack{pack}.class')],capture_output=True,text=True)
        (out/f'ENGINE_PACK{pack}.txt').write_text(run.stdout+run.stderr)
        assert run.returncode==0,run.stdout+run.stderr
        results.append(dict(pack=pack,result=run.stdout.strip()));print(run.stdout.strip())
    assert sha(out/'pack1.class')==sha(out/'pack6.class')
    (out/'RESULT.json').write_text(json.dumps(dict(script_sha256=sha(script),original_sha256=sha(jar),engines=results,scope='Bytecode invariants; original native addon runtime tests remain required.'),indent=2)+'\n')
if __name__=='__main__':main()
