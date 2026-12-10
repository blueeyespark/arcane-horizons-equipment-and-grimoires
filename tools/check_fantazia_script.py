"""Verify Fantazia/Chronomancy adapters in both installed Forge script engines."""
import json,subprocess,zipfile
from pathlib import Path
from check_shared_workstation_script import ROOT,JAVA,classpath,sha

def main():
    out=ROOT/'build/fantazia-composition';out.mkdir(exist_ok=True)
    audit=json.loads((ROOT/'build/disabled-compatibility-status/AUDIT.json').read_text())
    row=next(q for p in audit['profiles'] for q in p['quarantined'] if 'fantazia' in q['mod_ids'])
    inputs=[('renderer',Path(row['original']),'net/arkadiyhimself/fantazia/mixin/MixinLivingEntityRenderer.class'),('main',Path(row['original']),'net/arkadiyhimself/fantazia/Fantazia.class')]
    inputs.append(('hatchet',Path(row['original']),'net/arkadiyhimself/fantazia/items/weapons/Range/HatchetItem.class'))
    inputs.append(('talents',Path(row['original']),'net/arkadiyhimself/fantazia/api/capability/entity/ability/abilities/TalentsHolder.class'))
    for name in ['PlayAnimationS2C','PlaySoundForUIS2C','SwingHandS2C','AddParticleS2C','KickOutOfGuiS2C','capabilityupdate/SoundExpiredS2C','capabilityupdate/EntityMadeSoundS2C']:
        inputs.append(('packet-'+name.rsplit('/',1)[-1],Path(row['original']),'net/arkadiyhimself/fantazia/networking/packets/'+name+'.class'))
    for label,entry in [('registry','registries/FTZParticleTypes'),('doomed','api/capability/entity/effect/effects/DoomedEffect'),('barrier','api/capability/entity/effect/effects/BarrierEffect'),('events','events/CommonEvents')]:
        inputs.append(('particles-'+label,Path(row['original']),'net/arkadiyhimself/fantazia/'+entry+'.class'))
    originals=[]
    for label,path,entry in inputs:
        with zipfile.ZipFile(path) as z:(out/(label+'.class')).write_bytes(z.read(entry))
        originals.append(dict(path=str(path),sha256=sha(path),entry=entry))
    script=ROOT/'src/main/resources/coremods/arcane_horizons_fantazia_composition.js';results=[]
    for pack in (6,1):
        cp=classpath(pack);classes=out/'classes';classes.mkdir(exist_ok=True)
        run=subprocess.run([str(JAVA/'javac.exe'),'-cp',cp,'-d',str(classes),str(ROOT/'tools/compatibility/ForgeFantaziaScriptCheck.java')],capture_output=True,text=True)
        assert run.returncode==0,run.stdout+run.stderr
        modules=[]
        if pack==1:
            jars=[p for p in cp.split(';') if any(s in p.replace('\\','/') for s in ['/cpw/mods/modlauncher/','/cpw/mods/securejarhandler/','/org/ow2/asm/','/net/sf/jopt-simple/','/org/apache/logging/log4j/log4j-api/','/org/apache/logging/log4j/log4j-core/'])]
            modules=['--module-path',';'.join(jars),'--add-modules','ALL-MODULE-PATH','--add-opens','cpw.mods.modlauncher/cpw.mods.modlauncher=ALL-UNNAMED'];cp=';'.join(p for p in cp.split(';') if p not in jars)
        dest=out/f'pack{pack}';dest.mkdir(exist_ok=True)
        run=subprocess.run([str(JAVA/'java.exe'),*modules,'-Dah.script.nativeLauncher='+str(pack==1).lower(),'-cp',str(classes)+';'+cp,'net.minecraftforge.coremod.ForgeFantaziaScriptCheck',str(script),str(out),str(dest)],capture_output=True,text=True)
        (out/f'ENGINE_PACK{pack}.txt').write_text(run.stdout+run.stderr);assert run.returncode==0,run.stdout+run.stderr
        results.append(dict(pack=pack,result=run.stdout.strip()));print(run.stdout.strip())
    assert all(sha(out/'pack1'/(label+'.class'))==sha(out/'pack6'/(label+'.class')) for label,_,_ in inputs)
    assert all(sha(Path(row['path']))==row['sha256'] for row in originals)
    (out/'SCRIPT_CHECKS.json').write_text(json.dumps(dict(script_sha256=sha(script),originals=originals,engines=results,scope='Original policy/bytecode verification only; native runtime and full client acceptance remain required.'),indent=2)+'\n')
if __name__=='__main__':main()
