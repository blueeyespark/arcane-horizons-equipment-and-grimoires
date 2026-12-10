"""Record current insight-pages evidence without relabeling older client trials."""
from pathlib import Path
import json
from run_compatibility_profile import ROOT, source_hash

OUT = ROOT / 'build/insight-pages-225'

def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))

def write(path, value):
    path.write_text(json.dumps(value, indent=2) + '\n', encoding='utf-8')

def main():
    version = '5.6.225-dev'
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
                  acceptance_receipt='build/insight-pages-225/MAIN_DELIVERY.json',
                  scope='Insight transactions and page handoffs headless tested and installed; live UI/gameplay pending.')
    write(path, target)
    path = ROOT / 'build/magic-test-target/CURRENT_DELIVERY.json'
    if not (OUT / 'PREVIOUS_MAGIC_TEST_DELIVERY.json').exists():
        write(OUT / 'PREVIOUS_MAGIC_TEST_DELIVERY.json', read(path))
    write(path, dict(version=version, source_sha256=current, delivery='build/insight-pages-225/MAIN_DELIVERY.json',
                     historical_client_receipt='build/magic-test-target/ACCEPTANCE.json', current_client_gameplay='pending'))
    acceptance = dict(version=version, source_sha256=current, installed_profiles=candidate['installed_profiles'],
                      headless_tests=total, new_insight_regressions=8, protocol=91, archive_schema=3,
                      release_scope='build/insight-pages-225/RELEASE_SCOPE.json', live_ui_gameplay_multiplayer='pending')
    write(OUT / 'ACCEPTANCE.json', acceptance)
    write(OUT / 'WORK_IN_PROGRESS.json', dict(status='installed_verified_headless_build', **acceptance))
    docs = ROOT / 'docs/testing'
    for name in ['DEFERRED_NEXT_UPDATE.md', 'DEADLINE_BUILD_SCOPE.md']:
        path = docs / name
        text = path.read_text(encoding='utf-8').replace('5.6.224-dev', version).replace('2,106 tests', f'{total-yay["expected_tests"]:,} tests')
        text = text.replace('Automatic ingredient sourcing', 'Automatic recipe-driven ingredient selection')
        path.write_text(text, encoding='utf-8')
    path = docs / 'PRIMARY_BUILD_AND_DISTRIBUTION.md'
    text = path.read_text(encoding='utf-8')
    start = text.index('## Current state\n')
    end = text.index('### Previous compatibility baseline', start)
    text = text[:start] + f'''## Current state

November 25: **{version} is installed in all eight profiles**. Insight crystals and spell refunds keep their source items or purchased levels when a full payout cannot fit. Billion-point balances remain valid and spendable. Archive headings show compact amounts with exact hover text; requirements/reports group large numbers. Storage/capacity dialogs render above terminal tab icons. Missing workshop prerequisites now offer direct navigation back through the unlock chain, retaining separate payment confirmations.

Final-source headless acceptance: **{total:,} tests**, including eight new monetary preservation, high-balance workshop and prerequisite cases. Installed parity has {parity['installed_identical_non_test_files']:,} shared non-test files, {parity['installed_identical_resource_files']} resources and zero unexpected adapter differences. Protocol 91 and archive schema 3 are unchanged. See `INSIGHT_PAGES_5.6.225.md` and `build/insight-pages-225/RELEASE_SCOPE.json`. Full client visual, saved-world gameplay and multiplayer acceptance remains pending.

''' + text[end:]
    text = text.replace('build/tester-handoff/5.6.224-dev/Arcane-Horizons-5.6.224-dev-tester.zip',
                        'build/tester-handoff/5.6.225-dev/Arcane-Horizons-5.6.225-dev-tester.zip')
    text = text.replace('2,157 headless passes', f'{total:,} headless passes')
    path.write_text(text, encoding='utf-8')
    path = docs / 'CURRENT_TESTER_CHECKLIST.md'
    text = path.read_text(encoding='utf-8').replace('5.6.224-dev modern', '5.6.225-dev modern')
    if '## Insight and page handoffs 225' not in text:
        text += '\n\n## Insight and page handoffs 225\n\nSee `INSIGHT_PAGES_5.6.225.md`. Check exact credit/refund preservation at the balance limit, the full workshop prerequisite chain, modal layering with expanded side cards and Archive heading/hover readability. Live visual and multiplayer checks remain pending.\n'
    path.write_text(text, encoding='utf-8')
    path = ROOT / 'docs/research/storage_service_progress_26_27.md'
    text = path.read_text(encoding='utf-8')
    if '## 5.6.225' not in text:
        text += f'\n\n## 5.6.225\n\nExact Insight crystal/refund custody and high-balance workshop payments verified. Requirements dialogs render above terminal items and navigate missing prerequisites without combining payments. All eight profiles installed; {total:,} exact-source headless tests passed. Protocol 91 and archive schema 3 unchanged. Live UI/gameplay/multiplayer pending. Whole-book integration gaps remain in BOOK_INTEGRATION_REPAIR_REVIEW.md.\n'
    path.write_text(text, encoding='utf-8')
    print(json.dumps(acceptance, indent=2))

if __name__ == '__main__':
    main()
