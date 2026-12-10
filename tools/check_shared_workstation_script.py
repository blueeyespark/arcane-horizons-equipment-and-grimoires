"""Exercise the reviewed original workstation classes in both real Forge script engines."""
from pathlib import Path
import hashlib,json,subprocess,zipfile
from run_compatibility_profile import ROOT
from check_shared_casting_script import JAVA

OUT=ROOT/'build/shared-workstation';OUT.mkdir(exist_ok=True)
SCRIPT=ROOT/'src/main/resources/coremods/arcane_horizons_shared_workstation.js'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def classpath(pack):
    args=max((ROOT/'build/production-client-probes').glob(f'pack-{pack}-*/java.args'),key=lambda p:p.stat().st_mtime)
    return next(json.loads(line).split('=',1)[1] for line in args.read_text().splitlines() if line.startswith('"-DlegacyClassPath='))
def main():
    inputs=OUT/'inputs';inputs.mkdir(exist_ok=True);origins=[]
    audit=json.loads((ROOT/'build/disabled-compatibility-status/AUDIT.json').read_text())
    for mod,entry in [('mundomagis','ru/bananus/mundomagis/common/registry/VillagerRegistry.class'),('more_magic','moremagic/init/MoreMagicModVillagerProfessions.class')]:
        row=next(q for p in audit['profiles'] for q in p['quarantined'] if mod in q['mod_ids']);source=Path(row['original']);assert sha(source)==row['sha256']
        with zipfile.ZipFile(source) as z:(inputs/(mod+'.class')).write_bytes(z.read(entry))
        origins.append(dict(source=str(source),sha256=sha(source),entry=entry))
    for pack in (1,6):
        forge=next(Path(p) for p in classpath(pack).split(';') if Path(p).name.startswith('forge-') and Path(p).name.endswith('-universal.jar'))
        entry='net/minecraftforge/registries/GameData$PointOfInterestTypeCallbacks.class'
        with zipfile.ZipFile(forge) as z:(inputs/f'forge-pack{pack}.class').write_bytes(z.read(entry))
        origins.append(dict(source=str(forge),sha256=sha(forge),entry=entry))
    native=Path(r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Install/libraries/net/minecraft/client/1.20.1-20230612.114412/client-1.20.1-20230612.114412-srg.jar')
    for label,entry in [('assignment','net/minecraft/world/entity/ai/behavior/AssignProfessionFromJobSite.class'),
        ('type','net/minecraft/world/entity/ai/village/poi/PoiType.class'),('record','net/minecraft/world/entity/ai/village/poi/PoiRecord.class')]:
        with zipfile.ZipFile(native) as z:(inputs/(label+'.class')).write_bytes(z.read(entry))
        origins.append(dict(source=str(native),sha256=sha(native),entry=entry))
    results=[]
    for pack in (6,1):
        cp=classpath(pack);classes=OUT/'classes';classes.mkdir(exist_ok=True)
        compile=subprocess.run([str(JAVA/'javac.exe'),'-cp',cp,'-d',str(classes),str(ROOT/'tools/compatibility/ForgeWorkstationCheck.java')],capture_output=True,text=True)
        assert compile.returncode==0,compile.stdout+compile.stderr
        module_args=[]
        if pack==1:
            modules=[p for p in cp.split(';') if any(s in p.replace('\\','/') for s in ['/cpw/mods/modlauncher/','/cpw/mods/securejarhandler/','/org/ow2/asm/','/net/sf/jopt-simple/','/org/apache/logging/log4j/log4j-api/','/org/apache/logging/log4j/log4j-core/'])]
            module_args=['--module-path',';'.join(modules),'--add-modules','ALL-MODULE-PATH','--add-opens','cpw.mods.modlauncher/cpw.mods.modlauncher=ALL-UNNAMED'];cp=';'.join(p for p in cp.split(';') if p not in modules)
        run=subprocess.run([str(JAVA/'java.exe'),*module_args,'-Dah.script.nativeLauncher='+str(pack==1).lower(),'-cp',str(classes)+';'+cp,'net.minecraftforge.coremod.ForgeWorkstationCheck',str(SCRIPT),str(inputs),str(OUT/f'engine-pack{pack}')],capture_output=True,text=True)
        (OUT/f'ENGINE_PACK{pack}.txt').write_text(run.stdout+run.stderr);assert run.returncode==0,run.stdout+run.stderr
        results.append(dict(pack=pack,result=run.stdout.strip()));print(run.stdout.strip())
    def outputs(pack):return {p.name:sha(p) for p in (OUT/f'engine-pack{pack}').glob('*.class')}
    assert outputs(1)==outputs(6) and len(outputs(1))==7
    (OUT/'SCRIPT_CHECKS.json').write_text(json.dumps(dict(script_sha256=sha(SCRIPT),original_inputs=origins,engines=results,transformed_class_sha256=outputs(1),scope='Original bytecode transformation only; native world, profession and original-addon tests are separate requirements.'),indent=2)+'\n')
if __name__=='__main__':main()
