"""Use the shared product candidate with the untouched upstream Bard jar in isolation."""
from pathlib import Path
import hashlib,json,subprocess
from run_compatibility_profile import ROOT,source_hash


def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    out=ROOT/'build/bard-shared-bridge';out.mkdir(parents=True,exist_ok=True)
    products=json.loads((ROOT/'build/native-port-candidates.json').read_text())
    assert products['source_sha256']==source_hash(),'Product candidate is not current-source'
    assert products['version']=='5.6.208-dev','Expected the shared bridge build'
    modern=next(r for r in products['artifacts'] if r['family']=='modern')
    product=Path(modern['artifact']);assert sha(product)==modern['sha256']
    discovery=ROOT/'build/addon-discovery-2026-11-12'
    bard=next(r for r in json.loads((discovery/'STAGED_CANDIDATES.json').read_text()) if r['slug']=='chixozhmixs-bard-armor')
    original=discovery/'staged'/bard['slug']/bard['file']
    assert hashlib.sha512(original.read_bytes()).hexdigest()==bard['sha512']
    asm=ROOT.parents[2].parent/'Install/libraries/org/ow2/asm'
    cp=';'.join(map(str,[ROOT/'build/addon-backports/classes',asm/'asm/9.7.1/asm-9.7.1.jar',asm/'asm-tree/9.7.1/asm-tree-9.7.1.jar']))
    java=Path('C:/Users/YOUR_USERNAME/.gradle/jdks/eclipse_adoptium-17-amd64-windows/jdk-17.0.19+10/bin/java.exe')
    check=subprocess.run([str(java),'-cp',cp,'VerifyBardMixinTargets',str(product),str(original)],capture_output=True,text=True)
    assert check.returncode==0,check.stdout+check.stderr
    (out/'NATIVE_TARGET_PREFLIGHT.txt').write_text(check.stdout)
    profile=ROOT.parents[2]/'magic play test 2'
    installed=list((profile/'mods').glob('arcane_horizons_equipment_and_grimoires-*.jar'))
    assert len(installed)==1
    overrides=[dict(name=original.name,source=str(original.resolve()),sha256=sha(original)),
        dict(name=product.name,source=str(product.resolve()),sha256=sha(product),
             replaces=[dict(name=installed[0].name,sha256=sha(installed[0]))])]
    (out/'PACK2_OVERRIDES.json').write_text(json.dumps(overrides,indent=2)+'\n')
    (out/'PLAN.json').write_text(json.dumps(dict(pack=2,source_sha256=products['source_sha256'],
        version=products['version'],product=modern,upstream_bard_sha256=sha(original),
        original_profile_manifest_sha256=sha(profile/'ARCANE_HORIZONS_TEST_PACK.json'),
        installed=False,scope='Exact shared-product candidate plus original upstream addon; isolated client only.'),indent=2)+'\n')
    print('Prepared shared 5.6.208-dev trial with unmodified upstream Bard Armor; installed profile unchanged.')


if __name__=='__main__':main()
