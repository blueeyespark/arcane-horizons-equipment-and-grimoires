"""Record current insight-pages evidence without relabeling older client trials."""
from pathlib import Path
import json
from run_compatibility_profile import ROOT, source_hash

OUT = ROOT / 'build/storage-workstations-228'

def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))

def write(path, value):
    path.write_text(json.dumps(value, indent=2) + '\n', encoding='utf-8')

def main():
    version = '5.6.228-dev'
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
                  acceptance_receipt='build/storage-workstations-228/MAIN_DELIVERY.json',
                  scope='Fifteen workstation tabs; eight added native/persistent workspaces headless tested and installed. Exact installed client gameplay pending.')
    write(path, target)
    path = ROOT / 'build/magic-test-target/CURRENT_DELIVERY.json'
    if not (OUT / 'PREVIOUS_MAGIC_TEST_DELIVERY.json').exists():
        write(OUT / 'PREVIOUS_MAGIC_TEST_DELIVERY.json', read(path))
    write(path, dict(version=version, source_sha256=current, delivery='build/storage-workstations-228/MAIN_DELIVERY.json',
                     historical_client_receipt='build/magic-test-target/ACCEPTANCE.json', current_client_gameplay='pending'))
    acceptance = dict(version=version, source_sha256=current, installed_profiles=candidate['installed_profiles'],
                      headless_tests=total, new_workstation_regressions=12, new_shared_runtime_check_executions=84, protocol=93, archive_schema=3, workstation_tabs=15, added_stations=8,
                      enchantment_inventory="build/storage-workstations-228/ENCHANTMENT_INVENTORY.json",
                      release_scope='build/storage-workstations-228/RELEASE_SCOPE.json', live_ui_gameplay_multiplayer='pending')
    write(OUT / 'ACCEPTANCE.json', acceptance)
    write(OUT / 'WORK_IN_PROGRESS.json', dict(status='installed_verified_headless_build', **acceptance))
    docs = ROOT / 'docs/testing'
    for name in ['DEFERRED_NEXT_UPDATE.md', 'DEADLINE_BUILD_SCOPE.md']:
        path = docs / name
        text = path.read_text(encoding='utf-8').replace('5.6.227-dev', version).replace('2,114 tests', f'{total-yay["expected_tests"]:,} tests')
        text = text.replace('Automatic ingredient sourcing', 'Automatic recipe-driven ingredient selection')
        path.write_text(text, encoding='utf-8')
    path = docs / 'PRIMARY_BUILD_AND_DISTRIBUTION.md'
    text = path.read_text(encoding='utf-8')
    start = text.index('## Current state\n')
    end = text.index('### Previous compatibility baseline', start)
    text = text[:start] + f'''## Current state

November 25: **{version} is installed in all eight profiles**. Storage now has 15 functional workstation tabs. Eight additions cover Enchanting, Cartography, Loom, Blast Furnace, Smoker, Brewing, Campfire and Composter, with individual item/Insight unlocks and Crafting prerequisites. Movable cards use three icon pages. Native workspace launchers preserve Minecraft menus and hooks; five new processing kinds save owner-isolated inputs, output and progress without placing world blocks.

Final-source headless acceptance: **{total:,} tests**, including twelve new shared checks executed across all seven runtime fixtures. Pack 1 exercises recovery for 96 registered enchantments at supported minimum levels. The read-only seven-development-profile-plus-Yay inventory records 167 distinct relevant archive hashes; this is not universal compatibility certification. Installed parity has {parity['installed_identical_non_test_files']:,} shared non-test files, {parity['installed_identical_resource_files']} resources and zero unexpected adapter differences. **Protocol 93 requires matching client/server builds**. Archive schema 3 and the original furnace save remain unchanged; additional processes have their own version-1 save. See `STORAGE_WORKSTATIONS_5.6.228.md` and `build/storage-workstations-228/RELEASE_SCOPE.json`. Full installed-pack client, visual, saved-world and multiplayer checks remain pending. Custom menu replacements/take handlers require separate integration acceptance.

''' + text[end:]
    text = text.replace('build/tester-handoff/5.6.227-dev/Arcane-Horizons-5.6.227-dev-tester.zip',
                        'build/tester-handoff/5.6.228-dev/Arcane-Horizons-5.6.228-dev-tester.zip')
    text = text.replace('2,165 headless passes', f'{total:,} headless passes')
    path.write_text(text, encoding='utf-8')
    path = docs / 'CURRENT_TESTER_CHECKLIST.md'
    text = path.read_text(encoding='utf-8').replace('5.6.227-dev modern', '5.6.228-dev modern')
    if '## Storage workstations 228' not in text:
        text += '\n\n## Storage workstations 228\n\nSee `STORAGE_WORKSTATIONS_5.6.228.md`. Test every workstation icon page, permanent unlocks, native enchanting XP/fuels/bookshelf power, registered addon enchantment recovery, brewing, fast cooking, campfire and compost persistence. Verify real inputs, output and direct Archive return on held and lectern books. Matching protocol 93 is required. Full installed-pack visuals and multiplayer are pending.\n'
    path.write_text(text, encoding='utf-8')
    path = ROOT / 'docs/research/storage_service_progress_26_27.md'
    text = path.read_text(encoding='utf-8')
    if '## 5.6.228' not in text:
        text += f'\n\n## 5.6.228\n\nFifteen functional workstation tabs, eight added workspaces and paged movable cards. All eight profiles installed; {total:,} exact-source headless tests passed. Protocol 93; archive schema 3; independent process save version 1. Native launchers and custom process menus are functional; simultaneous embedded native inputs and broader archive sourcing remain future work. Live installed-pack UI/gameplay/multiplayer pending.\n'
    path.write_text(text, encoding='utf-8')
    print(json.dumps(acceptance, indent=2))

if __name__ == '__main__':
    main()
