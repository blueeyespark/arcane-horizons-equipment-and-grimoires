"""Check original Berezka API/extension classes in both actual Forge engines."""
import json,subprocess,zipfile
from pathlib import Path
from check_shared_workstation_script import ROOT,JAVA,classpath,sha

def main():
    out=ROOT/'build/berezka-worldgen';out.mkdir(exist_ok=True)
    base=ROOT/'build/production-client-probes/pack-5-1795057885982878000/mods'
    originals=[]
    for label,name,entry in [('config','berezka_api_for_irons_spellbooks-1.0.0-forge-1.20.1.jar','org/berezka/berezka_api_for_irons_spellbooks/Config.class'),('loader','berezka_api-1.2.9.6-forge-1.20.1.jar','org/berezka/berezka_api/LoaderCompat.class')]:
        archive=base/name
        with zipfile.ZipFile(archive) as z:(out/(label+'.class')).write_bytes(z.read(entry))
        originals.append(dict(archive=str(archive),sha256=sha(archive),entry=entry))
    script=ROOT/'src/main/resources/coremods/arcane_horizons_berezka_worldgen.js';results=[]
    for pack in (6,1):
        cp=classpath(pack);classes=out/'classes';classes.mkdir(exist_ok=True)
        run=subprocess.run([str(JAVA/'javac.exe'),'-cp',cp,'-d',str(classes),str(ROOT/'tools/compatibility/ForgeBerezkaScriptCheck.java')],capture_output=True,text=True)
        assert run.returncode==0,run.stdout+run.stderr
        modules=[]
        if pack==1:
            jars=[p for p in cp.split(';') if any(s in p.replace('\\','/') for s in ['/cpw/mods/modlauncher/','/cpw/mods/securejarhandler/','/org/ow2/asm/','/net/sf/jopt-simple/','/org/apache/logging/log4j/log4j-api/','/org/apache/logging/log4j/log4j-core/'])]
            modules=['--module-path',';'.join(jars),'--add-modules','ALL-MODULE-PATH','--add-opens','cpw.mods.modlauncher/cpw.mods.modlauncher=ALL-UNNAMED'];cp=';'.join(p for p in cp.split(';') if p not in jars)
        dest=out/f'pack{pack}';dest.mkdir(exist_ok=True)
        run=subprocess.run([str(JAVA/'java.exe'),*modules,'-Dah.script.nativeLauncher='+str(pack==1).lower(),'-cp',str(classes)+';'+cp,'net.minecraftforge.coremod.ForgeBerezkaScriptCheck',str(script),str(out),str(dest)],capture_output=True,text=True)
        (out/f'ENGINE_PACK{pack}.txt').write_text(run.stdout+run.stderr);assert run.returncode==0,run.stdout+run.stderr
        results.append(dict(pack=pack,result=run.stdout.strip()));print(run.stdout.strip())
    assert all(sha(out/'pack1'/name)==sha(out/'pack6'/name) for name in ['config.class','loader.class'])
    assert all(sha(Path(row['archive']))==row['sha256'] for row in originals)
    (out/'SCRIPT_CHECKS.json').write_text(json.dumps(dict(script_sha256=sha(script),originals=originals,engines=results,scope='Original bytecode invariants only; native tests and full client trials remain required.'),indent=2)+'\n')
if __name__=='__main__':main()
