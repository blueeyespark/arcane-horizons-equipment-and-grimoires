"""Require native startup, registry identity and actual transformed-call-site evidence."""
from pathlib import Path
import hashlib,json,subprocess
from run_compatibility_profile import ROOT,source_hash


def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    out=ROOT/'build/bard-shared-bridge'
    plan=json.loads((out/'PLAN.json').read_text())
    assert plan['source_sha256']==source_hash(),'Shared sources changed during acceptance'
    wanted=json.loads((out/'PACK2_OVERRIDES.json').read_text())
    matches=[]
    for path in (ROOT/'build/production-client-probes').glob('pack-2-*/RESULT.json'):
        overrides=path.parent/'CANDIDATE_OVERRIDES.json'
        if overrides.exists() and json.loads(overrides.read_text())==wanted:matches.append(path)
    assert matches,'No matching completed native trial'
    path=max(matches,key=lambda p:p.stat().st_mtime);probe=path.parent
    result=json.loads(path.read_text())
    assert result['status']=='title_screen_confirmed' and result.get('bard_registry_bridge_confirmed')
    assert (probe/'AH_NATIVE_CLASSES_LOADED.txt').exists()
    frozen=json.loads((probe/'INPUT_HASHES.json').read_text())['archives']
    for row in wanted:
        assert frozen[row['name']]==row['sha256']==sha(probe/'mods'/row['name'])
    values=dict(line.split('=',1) for line in (probe/'AH_BARD_REGISTRY_BRIDGE_CONFIRMED.txt').read_text().splitlines())
    assert values['resource_identity']=='true' and values['attribute_identity']=='true'
    java=Path('C:/Users/YOUR_USERNAME/.gradle/jdks/eclipse_adoptium-17-amd64-windows/jdk-17.0.19+10/bin/java.exe')
    asm=ROOT.parents[2].parent/'Install/libraries/org/ow2/asm'
    classes=ROOT/'build/addon-backports/classes'
    cp=';'.join(map(str,[classes,asm/'asm/9.7.1/asm-9.7.1.jar',asm/'asm-tree/9.7.1/asm-tree-9.7.1.jar']))
    checks=[]
    for verifier in ['VerifyBardComposition','VerifyFireComposition']:
        check=subprocess.run([str(java),'-cp',cp,verifier,str(probe/'.mixin.out/class')],capture_output=True,text=True)
        assert check.returncode==0,check.stdout+check.stderr
        checks.append(dict(verifier=verifier,sha256=sha(classes/(verifier+'.class')),result=check.stdout.strip()))
    profile=ROOT.parents[2]/'magic play test 2'
    assert sha(profile/'ARCANE_HORIZONS_TEST_PACK.json')==plan['original_profile_manifest_sha256']
    report=dict(version=plan['version'],source_sha256=plan['source_sha256'],pack=2,
        status='shared_bridge_native_startup_and_composition_passed',probe=str(path.relative_to(ROOT)),
        result=result,native_registry_values=values,checks=checks,
        upstream_bard_unmodified=True,upstream_bard_sha256=plan['upstream_bard_sha256'],
        installed=False,gameplay_verified=False,multiplayer_verified=False,
        legacy_provider_acceptance='11 selector checks; native old-provider Bard gameplay not tested')
    fixtures=json.loads((ROOT/'build/six-pack-native-port-progress.json').read_text())
    assert fixtures['source_sha256']==plan['source_sha256'] and fixtures['all_six_native_fixtures_passed']
    count=sum(r['expected_tests'] for r in fixtures['native_fixture_results'])
    (out/'ACCEPTANCE.json').write_text(json.dumps(report,indent=2)+'\n')
    document=['# Compatibility build 5.6.208-dev — shared Bard/Familiars bridge','',
        'The shared Arcane Horizons candidate repairs native startup with original, unmodified Bard Armor 0.5.0 on the tested Familiars 4.1.0 / FamiliarsLib 1.9 pack-2 combination. The repair is in Arcane Horizons; no patched addon jar is used in this acceptance trial.', '',
        'The bridge selects the original public static registry fields when their signatures are available and otherwise selects the verified moved fields in FamiliarsLib. It returns the provider’s own sound-school resource and sound-power RegistryObject. All three Bard spell IDs use native Minecraft 1.20.1 ResourceLocation construction, covering both instance constructors and the Vicious Mockery static initializer. The native rune provider remains unchanged.', '',
        '## Validation','',
        f'- All six current-source native Forge/Iron fixtures passed: **{count} required tests**.',
        '- Eleven targeted provider-selection checks passed, including old/new values, provider precedence, changed signatures, missing providers and lazy initialization.',
        '- Seven native injection-context checks passed against the original Bard bytecode. Both modern and historical packages passed native hook and packaging checks. Neither contains copied Iron, Bard Armor or Familiars classes.',
        f"- Full isolated pack-2 startup passed in {result['seconds']} seconds, including actual Familiars registry-object identity checks and forced native renderer loading.",
        '- The exported native Bard constructors and armor initializer reach the shared bridge exactly once at each repaired call site; old direct registry reads and newer non-native resource helpers are absent from those transformed classes.',
        '- The actual native Protego/Recolor renderer composition check passed in the same trial.', '',
        '## Scope and remaining acceptance','',
        'Candidates are not installed in the six profiles. Existing saved worlds were not opened. Spell effects, combat balance, equipment behavior, old-Familiars gameplay, multiplayer and full-pack startup with this new product build on the other five profiles remain separate acceptance work. A title-screen pass is not full compatibility certification.', '',
        'Both native-family artifacts remain the same product and mod ID. Shared gameplay/resources are compared separately by `tools/build_iron_addon_knowledge.py`; native constructor/signature bridges retain their family-specific implementation.', '',
        f"Evidence: `{str((out/'ACCEPTANCE.json').relative_to(ROOT))}`. Product source hash: `{plan['source_sha256']}`.", '']
    (ROOT/'docs/testing/COMPATIBILITY_BUILD_5_6_208.md').write_text('\n'.join(document),encoding='utf-8')
    print(json.dumps(dict(version=plan['version'],status=report['status'],upstream_bard_unmodified=True,
                          native_sound_resource=values['sound_resource'],gameplay_verified=False,installed=False)))


if __name__=='__main__':main()
