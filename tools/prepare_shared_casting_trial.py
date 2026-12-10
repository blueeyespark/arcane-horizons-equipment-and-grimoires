"""Prepare an isolated shared-product trial using untouched original addon jars."""
from pathlib import Path
import hashlib,json,zipfile
from run_compatibility_profile import ROOT,source_hash
from reviewed_casting_inputs import original_inputs

def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()

def main():
    out=ROOT/'build/shared-casting-bridge';out.mkdir(parents=True,exist_ok=True)
    product=json.loads((ROOT/'build/native-port-candidates.json').read_text())
    assert product['source_sha256']==source_hash(),'Package the current source first'
    modern=next(r for r in product['artifacts'] if r['family']=='modern')
    artifact=Path(modern['artifact']);assert sha(artifact)==modern['sha256']
    resource='coremods/arcane_horizons_casting_composition.js'
    script_checks=json.loads((out/'SCRIPT_CHECKS.json').read_text())
    assert script_checks['script_sha256']==sha(ROOT/'src/main/resources'/resource)
    assert {r['engine_from_pack'] for r in script_checks['engines']}=={1,6}
    for family in product['artifacts']:
        with zipfile.ZipFile(family['artifact']) as jar:
            assert jar.read(resource)==(ROOT/'src/main/resources'/resource).read_bytes()
            assert resource in json.loads(jar.read('META-INF/coremods.json')).values()
    profile=ROOT.parents[2]/'magic play test'
    installed=list((profile/'mods').glob('arcane_horizons_equipment_and_grimoires-*.jar'))
    assert len(installed)==1
    overrides=[dict(name=artifact.name,source=str(artifact),sha256=sha(artifact),
        replaces=[dict(name=installed[0].name,sha256=sha(installed[0]))])]
    originals,addon_inputs=original_inputs()
    for name,path in sorted(originals.items()):
        original=Path(path);assert sha(original)==addon_inputs[name]
        active=profile/'mods'/name
        if active.exists():
            assert sha(active)==addon_inputs[name],'Review changed installed addon before trial'
        else:overrides.append(dict(name=name,source=str(original),sha256=addon_inputs[name]))
    assert addon_inputs==script_checks['original_addon_sha256'],'Original addon inputs differ from the reviewed script-engine inputs'
    (out/'PACK1_ORIGINAL_ADDONS.json').write_text(json.dumps(overrides,indent=2)+'\n')
    (out/'PLAN.json').write_text(json.dumps(dict(version=product['version'],source_sha256=source_hash(),
        addon_inputs=addon_inputs,installed=False,
        scope='Shared Arcane Horizons coremod with original addon archives. Native runtime composition, startup and gameplay require separate evidence.'),indent=2)+'\n')
    print('Prepared shared-product trial with five reviewed original addon archives; installed profiles unchanged.')

if __name__=='__main__':main()
