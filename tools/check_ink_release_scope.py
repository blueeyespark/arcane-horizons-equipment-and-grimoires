"""Check that 215 changes only ink compatibility, regression fixtures and release metadata."""
from pathlib import Path
import hashlib,json,zipfile
from run_compatibility_profile import ROOT,source_hash

candidate=json.loads((ROOT/'build/native-port-candidates.json').read_text())
assert candidate['version']=='5.6.215-dev' and candidate['source_sha256']==source_hash()
checks=[]
for artifact in candidate['artifacts']:
    suffix='-iron34' if artifact['family']=='iron34' else ''
    prior=ROOT/f'build/libs/arcane_horizons_equipment_and_grimoires-5.6.214-dev{suffix}.jar'
    current=Path(artifact['artifact'])
    assert hashlib.sha256(current.read_bytes()).hexdigest()==artifact['sha256']
    allowed={'META-INF/MANIFEST.MF','META-INF/mods.toml','META-INF/coremods.json',
        'coremods/arcane_horizons_ink_constructor.js'}
    fixture_names=['NativeAddonApiChecks','NativeInkFixtures']+(
        ['HistoricalFullModGameTests'] if suffix else ['ForgePortabilityGameTests','NativeAddonApiGameTests'])
    allowed.update('com/blueeyespark/schoolequipment/gametest/'+n+'.class' for n in fixture_names)
    with zipfile.ZipFile(prior) as old,zipfile.ZipFile(current) as new:
        before={n:old.read(n) for n in old.namelist()}
        after={n:new.read(n) for n in new.namelist()}
        changed={n for n in before.keys()|after.keys() if before.get(n)!=after.get(n)}
        assert changed==allowed,{'unexpected':sorted(changed-allowed),'missing':sorted(allowed-changed)}
    checks.append(dict(family=artifact['family'],prior_sha256=hashlib.sha256(prior.read_bytes()).hexdigest(),
        current_sha256=artifact['sha256'],changed=sorted(changed),unrelated_product_entries_unchanged=True))
out=ROOT/'build/ink-constructor-bridge/COMPARED_TO_214.json'
out.write_text(json.dumps(dict(version=candidate['version'],source_sha256=source_hash(),checks=checks,
    scope='Byte comparison only. Native fixture and production-addon trials remain separate evidence.'),indent=2)+'\n')
print('PASS both native artifacts: unrelated product classes, assets and data unchanged from 214.')
