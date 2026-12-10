"""Record current storage-workflow evidence without relabeling older client trials."""
from pathlib import Path
import json
from run_compatibility_profile import ROOT, source_hash

OUT = ROOT / 'build/storage-workflow-224'

def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))

def write(path, value):
    path.write_text(json.dumps(value, indent=2) + '\n', encoding='utf-8')

def main():
    version = '5.6.224-dev'
    candidate = read(ROOT / 'build/native-port-candidates.json')
    audit = read(ROOT / 'build/shared-compatibility-delivery/AUDIT.json')
    delivery = read(OUT / 'MAIN_DELIVERY.json')
    matrix = read(ROOT / 'build/six-pack-native-port-progress.json')
    scope = read(OUT / 'RELEASE_SCOPE.json')
    parity = read(ROOT / 'build/disabled-compatibility-status/ONE_PRODUCT_PARITY.json')
    assert candidate['version'] == audit['version'] == delivery['version'] == scope['version'] == version
    current = source_hash()
    assert all(r['source_sha256'] == current for r in [candidate, audit, delivery, matrix, scope])
    assert audit['all_profiles_on_current_product'] and len(audit['profiles']) == 8
    assert delivery['installed'] and matrix['all_six_native_fixtures_passed']
    assert not parity['unexpected_differences'] and parity['candidate']['version'] == version
    yay = read(ROOT / delivery['yay_native_evidence'])
    for lane in [*matrix['native_fixture_results'], yay]:
        assert lane['passed'] and lane['source_unchanged'] and lane['source_sha256'] == current
        assert lane['reported_pass_counts'] == [lane['expected_tests']]
    total = sum(r['expected_tests'] for r in matrix['native_fixture_results']) + yay['expected_tests']
    candidate.update(installed=True, installed_profiles=[p['profile'] for p in audit['profiles']],
                     delivery_evidence='build/shared-compatibility-delivery/AUDIT.json',
                     full_pack_acceptance='pending_current_candidate_client_and_gameplay')
    write(ROOT / 'build/native-port-candidates.json', candidate)
    path = ROOT / 'build/yay-target/TARGET.json'
    target = read(path)
    if not (OUT / 'PREVIOUS_YAY_TARGET.json').exists():
        write(OUT / 'PREVIOUS_YAY_TARGET.json', target)
    target.update(installed_version=version, source_sha256=current, native_fixture=delivery['yay_native_evidence'],
                  native_tests_passed=yay['expected_tests'], native_fixture_passed=True,
                  acceptance_receipt='build/storage-workflow-224/MAIN_DELIVERY.json',
                  scope='Storage workflow headless tested and installed; live UI/gameplay pending.')
    write(path, target)
    path = ROOT / 'build/magic-test-target/CURRENT_DELIVERY.json'
    if not (OUT / 'PREVIOUS_MAGIC_TEST_DELIVERY.json').exists():
        write(OUT / 'PREVIOUS_MAGIC_TEST_DELIVERY.json', read(path))
    write(path, dict(version=version, source_sha256=current, delivery='build/storage-workflow-224/MAIN_DELIVERY.json',
                     historical_client_receipt='build/magic-test-target/ACCEPTANCE.json', current_client_gameplay='pending'))
    acceptance = dict(version=version, source_sha256=current, installed_profiles=candidate['installed_profiles'],
                      headless_tests=total, new_workflow_regressions=7, protocol=91, archive_schema=3,
                      release_scope='build/storage-workflow-224/RELEASE_SCOPE.json', live_ui_gameplay_multiplayer='pending')
    write(OUT / 'ACCEPTANCE.json', acceptance)
    write(OUT / 'WORK_IN_PROGRESS.json', dict(status='installed_verified_headless_build', **acceptance))
    docs = ROOT / 'docs/testing'
    for name in ['DEFERRED_NEXT_UPDATE.md', 'DEADLINE_BUILD_SCOPE.md']:
        path = docs / name
        text = path.read_text(encoding='utf-8').replace('5.6.223-dev', version).replace('2,099 tests', f'{total-yay["expected_tests"]:,} tests')
        text = text.replace('Automatic ingredient sourcing', 'Automatic recipe-driven ingredient selection')
        path.write_text(text, encoding='utf-8')
    path = docs / 'PRIMARY_BUILD_AND_DISTRIBUTION.md'
    text = path.read_text(encoding='utf-8')
    start = text.index('## Current state\n')
    end = text.index('### Previous compatibility baseline', start)
    text = text[:start] + f'''## Current state

November 25: **{version} is installed in all eight profiles**. Storage crafting now has Shift-restock for the largest complete ingredient batch. Native recipes still consume real inputs. The terminal adds direct tools/search controls and keyboard shortcuts; modal cards block background typing, and RETURN requires an empty cursor. Inventory + archive unlock-material accounting from 223 remains active.

Final-source headless acceptance: **{total:,} tests**, including seven new batch custody/access/native-crafting cases. Installed parity has {parity['installed_identical_non_test_files']:,} shared non-test files, {parity['installed_identical_resource_files']} resources and zero unexpected adapter differences. Protocol 91 requires matching clients and server; archive schema 3 is unchanged. See `STORAGE_WORKFLOW_5.6.224.md` and `build/storage-workflow-224/RELEASE_SCOPE.json`. Full client visual, saved-world gameplay and multiplayer acceptance remains pending.

''' + text[end:]
    text = text.replace('build/tester-handoff/5.6.223-dev/Arcane-Horizons-5.6.223-dev-tester.zip',
                        'build/tester-handoff/5.6.224-dev/Arcane-Horizons-5.6.224-dev-tester.zip')
    text = text.replace('2,150 headless passes', f'{total:,} headless passes')
    path.write_text(text, encoding='utf-8')
    path = docs / 'CURRENT_TESTER_CHECKLIST.md'
    text = path.read_text(encoding='utf-8').replace('5.6.223-dev modern', '5.6.224-dev modern')
    if '## Storage workflow 224' not in text:
        text += '\n\n## Storage workflow 224\n\nSee `STORAGE_WORKFLOW_5.6.224.md`. Test Shift-restock with repeated ingredients, nearly-full inputs and exact named variants; verify native crafting and returned inputs conserve items. Check direct tools/search controls, shortcuts with search focus, and modal input isolation at small GUI scales. Client/server must both use protocol 91. These live checks remain pending.\n'
    path.write_text(text, encoding='utf-8')
    path = ROOT / 'docs/research/storage_service_progress_26_27.md'
    text = path.read_text(encoding='utf-8')
    if '## 5.6.224' not in text:
        text += f'\n\n## 5.6.224\n\nLargest-complete-set Shift-restock connects aggregate storage to real native crafting. Direct tools/search controls and shortcuts reduce navigation; modal input and recovery controls are tightened. All eight profiles installed; {total:,} exact-source headless tests passed. Protocol 91, archive schema 3. Live UI/gameplay/multiplayer pending. Additional stations, recipe transfer, queues and automation remain unfinished active development.\n'
    path.write_text(text, encoding='utf-8')
    print(json.dumps(acceptance, indent=2))

if __name__ == '__main__':
    main()
