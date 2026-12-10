"""Package only verified own-mod artifacts and the current tester handoff."""
import hashlib
import json
import re
import zipfile
from pathlib import Path

from run_compatibility_profile import ROOT, source_hash


def read(relative):
    return json.loads((ROOT / relative).read_text(encoding='utf-8-sig'))


def sha(data):
    return hashlib.sha256(data).hexdigest()


def main():
    candidate = read('build/native-port-candidates.json')
    current = source_hash()
    version = candidate['version']
    assert re.fullmatch(r'[0-9]+\.[0-9]+\.[0-9]+(?:-[A-Za-z0-9.-]+)?', version)
    assert candidate['installed'] and candidate['source_sha256'] == current
    matrix = read('build/six-pack-native-port-progress.json')
    assert matrix['all_six_native_fixtures_passed'] and matrix['source_sha256'] == current
    lanes = matrix['native_fixture_results']
    assert len(lanes) == 6
    target = read('build/yay-target/TARGET.json')
    yay = read(target['native_fixture'])
    for lane in [*lanes, yay]:
        assert lane['passed'] and lane['source_unchanged'] and lane['source_sha256'] == current
        assert lane['gradle_exit_code'] == 0 and not lane['test_failures']
        assert lane['reported_pass_counts'] == [lane['expected_tests']]
    parity = read('build/disabled-compatibility-status/ONE_PRODUCT_PARITY.json')
    assert not parity['unexpected_differences']
    audit = read('build/shared-compatibility-delivery/AUDIT.json')
    assert audit['version'] == version and audit['source_sha256'] == current
    assert len(audit['profiles']) == 8
    for profile in audit['profiles']:
        assert profile['matches_current_shared_artifact'] and not profile['inspection_errors']
        assert not profile['duplicate_top_level_mod_ids']
    # Check the installed product files again, without modifying any profile.
    families = {a['family']: a for a in candidate['artifacts']}
    assert set(families) == {'modern', 'iron34'}
    instances = ROOT.parent.parent.parent
    for profile in audit['profiles']:
        artifact = families[profile['expected_family']]
        installed = list((instances / profile['profile'] / 'mods').glob('arcane_horizons_equipment_and_grimoires-*.jar'))
        assert len(installed) == 1 and sha(installed[0].read_bytes()) == artifact['sha256'], profile['profile']
    visual = read('build/book-visual-contract.json')
    wiring = read('build/release-wiring-audit.json')
    assert visual['entire_book_converted'] and not visual['remaining_wide_book_screens']
    assert not visual['master_legacy_index_sections_pending']
    assert wiring['duplicate_packet_ids'] == 0 and wiring['packet_methods_resolved']
    payload = {}
    for family, artifact in sorted(families.items()):
        path = Path(artifact['artifact'])
        data = path.read_bytes()
        assert sha(data) == artifact['sha256']
        with zipfile.ZipFile(path) as jar:
            assert jar.testzip() is None
        payload[family + '/' + path.name] = data
    for name in ['CURRENT_TESTER_CHECKLIST.md', 'DEFERRED_NEXT_UPDATE.md']:
        payload[name] = (ROOT / 'docs/testing' / name).read_bytes()
    review = ROOT / 'docs/research/BOOK_INTEGRATION_REPAIR_REVIEW.md'
    if review.is_file():
        payload[review.name] = review.read_bytes()
    matrix_guide = ROOT / 'docs/research/STORAGE_WORKSTATION_BUILD_MATRIX.md'
    if matrix_guide.is_file():
        payload[matrix_guide.name] = matrix_guide.read_bytes()
    previous_workstations=ROOT/'docs/testing/STORAGE_WORKSTATIONS_5.6.228.md'
    if version=='5.6.229-dev' and previous_workstations.is_file():
        payload[previous_workstations.name]=previous_workstations.read_bytes()
    for prefix in ['STORAGE_RESTOCK_', 'STORAGE_UNLOCKS_', 'STORAGE_WORKFLOW_', 'INSIGHT_PAGES_', 'STORAGE_WORKSTATIONS_', 'STORAGE_POLISH_']:
        storage_guide = ROOT / 'docs/testing' / (prefix + version.removesuffix('-dev') + '.md')
        if storage_guide.is_file():
            payload[storage_guide.name] = storage_guide.read_bytes()
    evidence = dict(
        version=version, source_sha256=current, target='Yay',
        minecraft='1.20.1', forge=target['forge'], iron=target['iron'], irons_lib=target['irons_lib'],
        artifacts=[dict(family=a['family'], filename=Path(a['artifact']).name, sha256=a['sha256']) for a in candidate['artifacts']],
        native_fixture_tests_passed=sum(r['expected_tests'] for r in lanes),
        yay_fixture_tests_passed=yay['expected_tests'],
        identical_non_test_files=parity['installed_identical_non_test_files'],
        identical_resources=parity['installed_identical_resource_files'],
        unexpected_adapter_differences=0,
        compact_book_screens=len(visual['compact_book_screens']),
        literal_controls_checked=visual['literal_controls_checked'],
        registered_packet_ids=wiring['registered_packet_ids'],
        current_client_gameplay_visual_multiplayer_acceptance='pending',
        deferred=['AntiMagic model isolation', 'Geomancy resource repair', '13 quarantined addon copies',
                  ],
        active_development='Our own Arcane Storage and workspaces; unfinished features are not acceptance claims',
        scope='Recorded exact-source headless tests and archive/structural checks; not universal addon compatibility or full gameplay acceptance.')
    payload['BUILD_EVIDENCE.json'] = (json.dumps(evidence, indent=2) + '\n').encode('utf-8')
    payload['README.txt'] = f'''Arcane Horizons {version} - tester handoff

Primary target: Yay, Minecraft 1.20.1, Forge {target['forge']}, Iron {target['iron']}, IronsLib {target['irons_lib']}.
Use the jar under modern/ for this target. The six mirrors and Magic Test already
have their matching {version} adapter installed; this bundle is a handoff copy.

Install ONLY ONE Arcane Horizons jar. iron34/ is the historical native adapter
for the recorded Iron 3.4.x test families; it is the same product and features,
not an additional mod to install beside modern/. Keep client/server versions equal.
Back up the previous own-mod jar before replacing it. Preserve pack dependencies,
configs and saves. This ZIP contains no dependency mods or experimental patched jars.

Read CURRENT_TESTER_CHECKLIST.md. Test fresh and existing saves separately.
Report the exact build, pack and addon versions, steps, expected/actual result,
latest.log/crash report and a screenshot if relevant. Do not send account tokens.
Use Pass, Fail, Not tested or Outside current scope. Begin with book opening,
mastery/unlocks, shopping, storage custody and lectern retrieval.

DEFERRED_NEXT_UPDATE.md lists deferred compatibility work. The original 25 supported
cores still need full gameplay/visual/multiplayer acceptance. Our storage #26/#27
remains partial and active development, separate from compatibility deferral.
Headless/structural passes do not replace those checks. No client was opened for
this handoff, and no gameplay source was changed to create it.
'''.encode('utf-8')
    payload['ISSUE_REPORT.txt'] = b'''Build / adapter:
Pack / Forge / Iron / addon versions:
Fresh or existing world / single-player or server:
Checklist number / Pass, Fail, Not tested or Outside scope:
GUI scale / resolution (visual issues):
Steps:
Expected:
Actual:
Reproducible after reconnect:
Relevant log / crash / screenshot:
'''
    payload['SHA256SUMS.txt'] = ''.join(f'{sha(data)}  {name}\n' for name, data in sorted(payload.items())).encode('utf-8')
    output = ROOT / 'build/tester-handoff' / version
    output.mkdir(parents=True, exist_ok=True)
    final = output / f'Arcane-Horizons-{version}-tester.zip'
    staged = final.with_suffix('.building')
    with zipfile.ZipFile(staged, 'w', compression=zipfile.ZIP_DEFLATED) as bundle:
        for name, data in sorted(payload.items()):
            bundle.writestr(name, data)
    with zipfile.ZipFile(staged) as bundle:
        assert bundle.testzip() is None and sorted(bundle.namelist()) == sorted(payload)
        for name, data in payload.items():
            assert sha(bundle.read(name)) == sha(data)
    assert source_hash() == current
    staged.replace(final)
    receipt = dict(version=version, source_sha256=current, bundle=str(final.relative_to(ROOT)),
                   sha256=sha(final.read_bytes()), entries=sorted(payload), evidence=evidence)
    (output / 'HANDOFF.json').write_text(json.dumps(receipt, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(dict(bundle=receipt['bundle'], sha256=receipt['sha256'], entries=len(payload),
                          headless_tests=sum(r['expected_tests'] for r in lanes) + yay['expected_tests'],
                          source_unchanged=True), indent=2))


if __name__ == '__main__':
    main()
