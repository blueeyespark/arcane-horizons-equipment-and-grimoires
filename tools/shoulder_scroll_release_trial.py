"""Prepare/record an exact-product runtime trial for the original scroll callback."""
import argparse
import hashlib
import json
import subprocess
import zipfile
from pathlib import Path
from run_compatibility_profile import ROOT, source_hash
from check_shoulder_scroll_refmap import RESOURCE
from prepare_casting_composition_trial import JAVA, CP

OUT = ROOT / 'build/shoulder-scroll-refmap'


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def candidate():
    product = json.loads((ROOT / 'build/native-port-candidates.json').read_text())
    assert product['source_sha256'] == source_hash(), 'Package the tested current source first'
    return product


def prepare():
    product = candidate()
    static = json.loads((OUT / 'STATIC_CHECKS.json').read_text())
    assert static['source_sha256'] == source_hash()
    for row in product['artifacts']:
        artifact = Path(row['artifact'])
        assert sha(artifact) == row['sha256']
        with zipfile.ZipFile(artifact) as jar:
            assert hashlib.sha256(jar.read(RESOURCE)).hexdigest() == static['resource_sha256']
    modern = next(row for row in product['artifacts'] if row['family'] == 'modern')
    installed = list((ROOT.parents[2] / 'magic play test/mods').glob('arcane_horizons_equipment_and_grimoires-*.jar'))
    assert len(installed) == 1
    overrides = [dict(name=Path(modern['artifact']).name, source=modern['artifact'], sha256=modern['sha256'],
                      replaces=[dict(name=installed[0].name, sha256=sha(installed[0]))])]
    (OUT / 'PACK1_CANDIDATE.json').write_text(json.dumps(overrides, indent=2) + '\n')
    (OUT / 'PLAN.json').write_text(json.dumps(product, indent=2) + '\n')
    print('Prepared isolated exact-product scroll repair trial; installed profiles unchanged.')


def record(probe):
    product = candidate()
    probe = probe.resolve()
    assert probe.is_relative_to((ROOT / 'build/production-client-probes').resolve())
    result = json.loads((probe / 'RESULT.json').read_text())
    assert result['status'] in ('title_screen_confirmed', 'new_world_data_screen_confirmed')
    wanted = json.loads((OUT / 'PACK1_CANDIDATE.json').read_text())
    assert json.loads((probe / 'CANDIDATE_OVERRIDES.json').read_text()) == wanted
    inventory = json.loads((probe / 'INPUT_HASHES.json').read_text())['archives']
    assert all(sha(probe / 'mods' / name) == digest for name, digest in inventory.items())
    for row in wanted:
        assert inventory[row['name']] == row['sha256']
    static = json.loads((OUT / 'STATIC_CHECKS.json').read_text())
    assert inventory['shoulder_surfing_irons_spells_integration-0.0.8-mc1.20.1-forge.jar'] == static['original_addon_sha256']
    console = (probe / 'console.log').read_text(errors='replace')
    assert not any('ScrollMixin' in line and 'Mixin apply failed' in line for line in console.splitlines())
    classes = OUT / 'classes'
    classes.mkdir(exist_ok=True)
    build = subprocess.run([str(JAVA.with_name('javac.exe')), '-cp', CP, '-d', str(classes),
                            str(ROOT / 'tools/compatibility/VerifyShoulderScroll.java')], capture_output=True, text=True)
    assert build.returncode == 0, build.stderr
    native = probe / '.mixin.out/class/io/redspace/ironsspellbooks/item/Scroll.class'
    run = subprocess.run([str(JAVA), '-cp', str(classes) + ';' + CP, 'VerifyShoulderScroll', str(native)], capture_output=True, text=True)
    assert run.returncode == 0, run.stdout + run.stderr
    (OUT / 'NATIVE_REACHABILITY.txt').write_text(run.stdout)
    (OUT / 'ACCEPTANCE.json').write_text(json.dumps(dict(version=product['version'], source_sha256=source_hash(),
        probe=str(probe.relative_to(ROOT)), result=result, native_reachability=run.stdout.strip(), static_checks=static,
        camera_gameplay_verified=False, multiplayer_verified=False,
        scope='Exact-product pack-1 startup plus original scroll callback injection/reachability. Does not certify camera behavior or other addons.'), indent=2) + '\n')
    print(run.stdout.strip())


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('action', choices=['prepare', 'record'])
    parser.add_argument('--probe', type=Path)
    args = parser.parse_args()
    if args.action == 'prepare':
        prepare()
    else:
        assert args.probe is not None
        record(args.probe)
