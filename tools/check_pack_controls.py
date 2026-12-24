"""Original-archive checks for server selection and safe keyboard polling; no client acceptance claim."""
import argparse, hashlib, json, os, subprocess, zipfile
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
def main():
    p=argparse.ArgumentParser(description=__doc__)
    for key in ('java-home','classpath','coremods','mods','out'): p.add_argument('--'+key, type=Path, required=True)
    p.add_argument('--minecraft-client', type=Path, required=True)
    a=p.parse_args(); a.out.mkdir(parents=True, exist_ok=True)
    paths=[str(Path(x).resolve()) for x in a.classpath.read_text().splitlines() if Path(x).is_file() and '/net/minecraftforge/coremods/' not in x.replace('\\','/')]
    cp=os.pathsep.join([str(a.coremods.resolve()), *paths, str(ROOT/'build/classes/java/main')])
    java=a.java_home/'bin/java.exe'; javac=a.java_home/'bin/javac.exe'
    fixtures=['ForgePackSelectionScriptCheck','ForgeSafeKeyPollScriptCheck','PackControlRulesCheck','ForgeNativeKeyPollScriptCheck','ForgeTempoTickScriptCheck','ForgeYsmPlayerChoiceScriptCheck','ForgeTempoManaScriptCheck']
    sources=[str(ROOT/'tools/compatibility'/(name+'.java')) for name in fixtures]
    r=subprocess.run([str(javac),'-cp',cp,'-d',str(a.out),*sources],capture_output=True,text=True)
    if r.returncode: raise RuntimeError(r.stdout+r.stderr)
    rows=json.loads((ROOT/'docs/testing/evidence/realm19-pack-runtime/SAFE_KEY_POLL_INPUTS.json').read_text())
    needed={row['class']:row['sha256'] for row in rows}
    needed['com/dhaseal/dac_epicfied/event/CommonEvents']='0f30126e8da8b4e9ffe73fd4a68c30116a9c63043be666075046fc777b453cf5'
    needed['com/cappleapple/temponottime/casting/CooldownManager']='58aef6d600e0e140f8ff0d24dbad696b00b2f2ac0c22baaa871c56f071f945c2'
    needed['com/cappleapple/temponottime/mixin/MagicDataMixin']='91a5014547f9fcc984e26497f01881477d853a5a5ff417433355325482dd8c10'
    for row in json.loads((ROOT/'docs/testing/evidence/realm19-pack-runtime/YSM_PLAYER_CHOICE_INPUTS.json').read_text()): needed[row['class']]=row['sha256']
    providers={}; hashes={}
    for jar in a.mods.glob('*.jar'):
        with zipfile.ZipFile(jar) as z:
            for name, digest in needed.items():
                if name+'.class' in z.namelist():
                    assert hashlib.sha256(z.read(name+'.class')).hexdigest()==digest, 'Unreviewed '+name
                    providers[name]=jar; hashes[jar.name]=hashlib.sha256(jar.read_bytes()).hexdigest()
    assert providers.keys()>=needed.keys(), sorted(needed.keys()-providers.keys())
    with zipfile.ZipFile(a.minecraft_client) as z:
        assert hashlib.sha256(z.read('com/mojang/blaze3d/platform/InputConstants.class')).hexdigest()=='1a2b5d04a119ed85ea142929f5295d34ec56c420f79dab57e21c0cb7f81e3e9a'
    hashes[a.minecraft_client.name]=hashlib.sha256(a.minecraft_client.read_bytes()).hexdigest()
    jobs=[('net.minecraftforge.coremod.ForgePackSelectionScriptCheck','arcane_horizons_pack_selection.js',[providers['com/dhaseal/dac_epicfied/event/CommonEvents']]),
          ('net.minecraftforge.coremod.ForgeSafeKeyPollScriptCheck','arcane_horizons_safe_key_poll.js',list(dict.fromkeys(providers[row['class']] for row in rows))),
          ('com.blueeyespark.schoolequipment.policy.PackControlRulesCheck',None,[]),
          ('net.minecraftforge.coremod.ForgeNativeKeyPollScriptCheck','arcane_horizons_native_key_poll.js',[a.minecraft_client]),
          ('net.minecraftforge.coremod.ForgeTempoTickScriptCheck','arcane_horizons_tempo_player_tick.js',[providers['com/cappleapple/temponottime/casting/CooldownManager']]),
          ('net.minecraftforge.coremod.ForgeYsmPlayerChoiceScriptCheck','arcane_horizons_ysm_player_choice.js',[providers['com/elfmcys/yesstevemodel/OoOoOOoOOoOo0OooOOoO00Oo']]),
          ('net.minecraftforge.coremod.ForgeTempoManaScriptCheck','arcane_horizons_tempo_mana_lifecycle.js',[providers['com/cappleapple/temponottime/mixin/MagicDataMixin']])]
    results=[]
    for name,script,jars in jobs:
        args=[str(ROOT/'src/main/resources/coremods'/script),*map(str,jars)] if script else []
        if name.endswith('ForgeTempoTickScriptCheck'): args.append(str(a.out/'TempoGuardedNative.class'))
        if name.endswith('ForgeTempoManaScriptCheck'): args.append(str(a.out))
        r=subprocess.run([str(java),'-cp',str(a.out)+os.pathsep+cp,name,*args],capture_output=True,text=True)
        results.append(dict(fixture=name,passed=r.returncode==0,script=script,script_sha256=hashlib.sha256((ROOT/'src/main/resources/coremods'/script).read_bytes()).hexdigest() if script else None,output=r.stdout+r.stderr))
        (a.out/'RESULTS.json').write_text(json.dumps(dict(original_archive_hashes=hashes,results=results),indent=2)+'\n')
        if r.returncode: raise RuntimeError(r.stdout+r.stderr)
        print(r.stdout.strip())
if __name__=='__main__': main()
