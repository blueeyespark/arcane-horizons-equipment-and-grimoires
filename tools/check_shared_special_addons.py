"""Prove shared special-addon runtime repairs without writing or launching foreign jars."""
from pathlib import Path
import hashlib,json,re,subprocess,zipfile
from run_compatibility_profile import ROOT
from check_shared_casting_script import JAVA

OUT=ROOT/'build/shared-special-addons'
MODES={'Anima-1.0.3+Neoforge-1.20.1.jar':'anima','SpartanWeaponry-1.20.1-forge-3.2.1-all.jar':'spartan',
       'expanded_combat-1.20.1-3.2.7-all.jar':'expanded','legendary_spellbooks-1.20.1+forge-0.3.2-hotfix.jar':'skin',
       'wizardry_require-1.1.0.jar':'wizardry-defaults'}
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()

def main():
    OUT.mkdir(parents=True,exist_ok=True);manifest=OUT/'INPUTS.tsv';provenance=OUT/'ORIGINAL_ARCHIVES.json'
    if not manifest.exists():
        audit=json.loads((ROOT/'build/shared-compatibility-delivery/AUDIT.json').read_text());rows=[r for r in audit['active_external_patches'] if r['name'] in MODES];assert len(rows)==5
        originals=[];inputs=[]
        for number,row in enumerate(rows):
            assert len(row['original_inputs'])==1
            ref=row['original_inputs'][0];source=Path(ref['path']);source=source if source.is_absolute() else ROOT/source;assert sha(source)==ref['sha256']
            golden=ROOT.parents[2]/row['profiles'][0]/'mods'/row['name'];assert sha(golden)==row['sha256']
            with zipfile.ZipFile(source) as a,zipfile.ZipFile(golden) as b:
                an={n for n in a.namelist() if not n.endswith('/')};bn={n for n in b.namelist() if not n.endswith('/')};assert an==bn
                changed=[n for n in sorted(an) if a.read(n)!=b.read(n)];assert changed and all(n.endswith('.class') for n in changed)
                for n in changed:
                    p=OUT/'inputs'/str(number)/n;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(a.read(n));expected=p.with_suffix('.golden');expected.write_bytes(b.read(n))
                    mode='wizardry-loader' if n.endswith('/WizardryRequire.class') else MODES[row['name']]
                    inputs.append('\t'.join((n.removesuffix('.class'),str(p),str(expected),mode)))
            originals.append(dict(name=row['name'],original=str(source),original_sha256=ref['sha256'],patched_sha256=row['sha256'],profiles=row['profiles'],changed_classes=changed))
        assert len(inputs)==6;manifest.write_text('\n'.join(inputs)+'\n');provenance.write_text(json.dumps(originals,indent=2)+'\n')
    # Reconcile extracted class fixtures with the preserved original archives on every run.
    originals=json.loads(provenance.read_text());input_rows=[r.split('\t') for r in manifest.read_text().splitlines()]
    for row in originals:
        original=Path(row['original']);assert sha(original)==row['original_sha256']
        hashes=row.get('changed_class_hashes')
        if hashes is None:
            golden=ROOT.parents[2]/row['profiles'][0]/'mods'/row['name'];assert sha(golden)==row['patched_sha256']
            with zipfile.ZipFile(golden) as jar:hashes={n:sha(Path(next(r[2] for r in input_rows if r[0]+'.class'==n))) for n in row['changed_classes']};assert all(hashlib.sha256(jar.read(n)).hexdigest()==h for n,h in hashes.items())
            row['changed_class_hashes']=hashes
        with zipfile.ZipFile(original) as jar:
            for name in row['changed_classes']:
                entry=next(r for r in input_rows if r[0]+'.class'==name)
                assert Path(entry[1]).read_bytes()==jar.read(name) and sha(Path(entry[2]))==hashes[name]
    provenance.write_text(json.dumps(originals,indent=2)+'\n')
    script=ROOT/'src/main/resources/coremods/arcane_horizons_special_addons.js';results=[]
    for pack in [6,1]:
        args=max((ROOT/'build/production-client-probes').glob(f'pack-{pack}-*/java.args'),key=lambda p:p.stat().st_mtime)
        cp=next(json.loads(line).split('=',1)[1] for line in args.read_text().splitlines() if line.startswith(chr(34)+'-DlegacyClassPath='))
        classes=OUT/'classes';classes.mkdir(exist_ok=True)
        run=subprocess.run([str(JAVA/'javac.exe'),'-cp',cp,'-d',str(classes),str(ROOT/'tools/compatibility/ForgeSpecialAddonCheck.java')],capture_output=True,text=True);assert run.returncode==0,run.stdout+run.stderr
        modules=[]
        if pack==1:
            selected=[p for p in cp.split(';') if any(s in p.replace('\\','/') for s in ['/cpw/mods/modlauncher/','/cpw/mods/securejarhandler/','/org/ow2/asm/','/net/sf/jopt-simple/','/org/apache/logging/log4j/log4j-api/','/org/apache/logging/log4j/log4j-core/'])]
            modules=['--module-path',';'.join(selected),'--add-modules','ALL-MODULE-PATH','--add-opens','cpw.mods.modlauncher/cpw.mods.modlauncher=ALL-UNNAMED'];cp=';'.join(p for p in cp.split(';') if p not in selected)
        command=[str(JAVA/'java.exe'),*modules,'-Dah.script.nativeLauncher='+str(pack==1).lower(),'-cp',str(classes)+';'+cp,'net.minecraftforge.coremod.ForgeSpecialAddonCheck']
        if pack==6:
            run=subprocess.run(command+['prepare',str(script),str(manifest),str(OUT/'CONTRACTS.json')],capture_output=True,text=True);assert run.returncode==0,run.stdout+run.stderr
            contracts=json.loads((OUT/'CONTRACTS.json').read_text());text=script.read_text();existing=re.search(r'var AH_SPECIAL_SHAPES = (.*?);',text);assert existing
            if json.loads(existing.group(1))!=contracts:
                text,n=re.subn(r'var AH_SPECIAL_SHAPES = .*?;',lambda _:'var AH_SPECIAL_SHAPES = '+json.dumps(contracts,separators=(',',':'),sort_keys=True)+';',text,count=1);assert n==1;script.write_text(text,encoding='utf-8')
        run=subprocess.run(command+['check',str(script),str(manifest),str(OUT/f'engine-pack{pack}')],capture_output=True,text=True);(OUT/f'ENGINE_PACK{pack}.txt').write_text(run.stdout+run.stderr);assert run.returncode==0,run.stdout[-2500:]+run.stderr[-4500:]
        results.append(dict(pack=pack,result=run.stdout.strip().splitlines()[-1]));print(results[-1]['result'])
    exports=lambda n:{str(p.relative_to(OUT/f'engine-pack{n}')):sha(p) for p in (OUT/f'engine-pack{n}').rglob('*.class')}
    assert exports(1)==exports(6)
    input_hashes={part:sha(Path(part)) for line in manifest.read_text().splitlines() for part in line.split('\t')[1:3]}
    (OUT/'SCRIPT_CHECKS.json').write_text(json.dumps(dict(script_sha256=sha(script),engines=results,classes=6,archives=json.loads(provenance.read_text()),
        checker_java_sha256=sha(ROOT/'tools/compatibility/ForgeSpecialAddonCheck.java'),checker_python_sha256=sha(Path(__file__)),
        input_hashes=input_hashes,transformed_classes=exports(1),minecraft_launched=False,installed=False,scope='Exact original-to-historical-output class equivalence. Startup/gameplay not rerun.'),indent=2)+'\n')

if __name__=='__main__':main()
