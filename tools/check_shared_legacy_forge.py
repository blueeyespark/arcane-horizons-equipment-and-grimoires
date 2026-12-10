"""Move reviewed backport behavior into a shared script; never rewrite addon archives."""
from pathlib import Path
import hashlib,json,re,subprocess,zipfile
from run_compatibility_profile import ROOT
from check_shared_casting_script import JAVA

def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()

def main():
    out=ROOT/'build/shared-legacy-forge';out.mkdir(parents=True,exist_ok=True)
    reviewed=out/'REVIEWED_PATCHES.json'
    if reviewed.exists():rows=json.loads(reviewed.read_text())
    else:
        audit=json.loads((ROOT/'build/shared-compatibility-delivery/AUDIT.json').read_text())
        installed={r['sha256'] for r in audit['active_external_patches']}
        rows=[r for r in json.loads((ROOT/'build/addon-backports/CANDIDATES.json').read_text())
              if r['candidate_sha256'] in installed and set(r['modes'])<={'constructor','resource'}]
        reviewed.write_text(json.dumps(rows,indent=2)+'\n')
    assert len(rows)==27,'Review changed migration scope'
    inputs=[];provenance=[]
    for number,row in enumerate(rows):
        source=Path(row['source'])
        if not source.is_file() or sha(source)!=row['source_sha256']:
            source=source.parent.parent/'arcane-horizons-pack-backups/addon-restoration-2026-11-11'/(source.name+'.original')
        assert source.is_file() and sha(source)==row['source_sha256'],str(source)
        candidate=Path(row['candidate']);assert sha(candidate)==row['candidate_sha256']
        with zipfile.ZipFile(source) as original,zipfile.ZipFile(candidate) as golden:
            for change in row['changed_entries']:
                assert change['entry']==change['output_entry'] and change['entry'].endswith('.class')
                before=original.read(change['entry']);after=golden.read(change['entry'])
                assert hashlib.sha256(before).hexdigest()==change['before'] and hashlib.sha256(after).hexdigest()==change['after']
                path=out/'inputs'/str(number)/change['entry'];path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(before)
                expected=path.with_suffix('.golden');expected.write_bytes(after)
                inputs.append('\t'.join((change['entry'].removesuffix('.class'),str(path),str(expected))))
        provenance.append(dict(original=str(source),sha256=row['source_sha256'],previous_patch_sha256=row['candidate_sha256'],original_name=candidate.name))
    manifest=out/'INPUTS.tsv';manifest.write_text('\n'.join(inputs)+'\n')
    (out/'ORIGINAL_INPUTS.json').write_text(json.dumps(provenance,indent=2)+'\n')
    script=ROOT/'src/main/resources/coremods/arcane_horizons_legacy_forge_addons.js'
    results=[]
    for pack in [6,1]:
        args=max((ROOT/'build/production-client-probes').glob(f'pack-{pack}-*/java.args'),key=lambda p:p.stat().st_mtime)
        cp=next(json.loads(line).split('=',1)[1] for line in args.read_text().splitlines() if line.startswith(chr(34)+'-DlegacyClassPath='))
        classes=out/'classes';classes.mkdir(exist_ok=True)
        compile=subprocess.run([str(JAVA/'javac.exe'),'-cp',cp,'-d',str(classes),str(ROOT/'tools/compatibility/ForgeLegacyAddonCheck.java')],capture_output=True,text=True)
        assert compile.returncode==0,compile.stdout+compile.stderr
        modules=[]
        if pack==1:
            selected=[p for p in cp.split(';') if any(s in p.replace('\\','/') for s in ['/cpw/mods/modlauncher/','/cpw/mods/securejarhandler/','/org/ow2/asm/','/net/sf/jopt-simple/','/org/apache/logging/log4j/log4j-api/','/org/apache/logging/log4j/log4j-core/'])]
            modules=['--module-path',';'.join(selected),'--add-modules','ALL-MODULE-PATH','--add-opens','cpw.mods.modlauncher/cpw.mods.modlauncher=ALL-UNNAMED'];cp=';'.join(p for p in cp.split(';') if p not in selected)
        command=[str(JAVA/'java.exe'),*modules,'-Dah.script.nativeLauncher='+str(pack==1).lower(),'-cp',str(classes)+';'+cp,'net.minecraftforge.coremod.ForgeLegacyAddonCheck']
        if pack==6:
            prepare=subprocess.run(command+['prepare',str(script),str(manifest),str(out/'CONTRACTS.json')],capture_output=True,text=True)
            assert prepare.returncode==0,prepare.stdout+prepare.stderr
            contracts=json.loads((out/'CONTRACTS.json').read_text())
            text=script.read_text();replacement='var LEGACY_FORGE_CONTRACTS = '+json.dumps(contracts,separators=(',',':'))+';'
            text,count=re.subn(r'var LEGACY_FORGE_CONTRACTS = .*?;',lambda _:replacement,text,count=1)
            assert count==1;script.write_text(text,encoding='utf-8')
        run=subprocess.run(command+['check',str(script),str(manifest),str(out/f'engine-pack{pack}')],capture_output=True,text=True)
        (out/f'ENGINE_PACK{pack}.txt').write_text(run.stdout+run.stderr)
        assert run.returncode==0,run.stdout[-5000:]+run.stderr[-7000:]
        results.append(dict(pack=pack,result=run.stdout.strip().splitlines()[-1]))
    exports=lambda pack:{str(p.relative_to(out/f'engine-pack{pack}')):sha(p) for p in (out/f'engine-pack{pack}').rglob('*.class')}
    assert exports(1)==exports(6) and len(exports(1))==len(inputs)
    (out/'SCRIPT_CHECKS.json').write_text(json.dumps(dict(original_archives=provenance,classes=len(inputs),engines=results,
        script_sha256=sha(script),identical_transformed_classes=exports(1),installed=False,original_addon_runtime_acceptance='pending'),indent=2)+'\n')
    for row in results:print(row['result'])

if __name__=='__main__':main()
