"""Record verified 223 storage delivery without relabeling historical client receipts."""
from pathlib import Path
import json
from run_compatibility_profile import ROOT,source_hash

OUT=ROOT/'build/storage-unlocks-223'
def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def write(p,d):p.write_text(json.dumps(d,indent=2)+'\n',encoding='utf-8')

def main():
    candidate=read(ROOT/'build/native-port-candidates.json');audit=read(ROOT/'build/shared-compatibility-delivery/AUDIT.json')
    receipt=read(OUT/'MAIN_DELIVERY.json');matrix=read(ROOT/'build/six-pack-native-port-progress.json')
    scope=read(OUT/'RELEASE_SCOPE.json');parity=read(ROOT/'build/disabled-compatibility-status/ONE_PRODUCT_PARITY.json')
    assert candidate['version']==audit['version']==receipt['version']==scope['version']=='5.6.223-dev'
    assert candidate['source_sha256']==audit['source_sha256']==scope['source_sha256']==matrix['source_sha256']==receipt['source_sha256']==source_hash()
    assert audit['all_profiles_on_current_product'] and len(audit['profiles'])==8 and receipt['installed'] and matrix['all_six_native_fixtures_passed']
    assert not parity['unexpected_differences'] and parity['candidate']['version']==candidate['version']
    native=read(ROOT/receipt['yay_native_evidence']);assert native['passed'] and native['source_sha256']==source_hash()
    tests=sum(r['expected_tests'] for r in matrix['native_fixture_results'])+native['expected_tests']
    candidate.update(installed=True,installed_profiles=[p['profile'] for p in audit['profiles']],delivery_evidence='build/shared-compatibility-delivery/AUDIT.json',full_pack_acceptance='pending_current_candidate_client_and_gameplay')
    write(ROOT/'build/native-port-candidates.json',candidate)
    p=ROOT/'build/yay-target/TARGET.json';target=read(p);backup=OUT/'PREVIOUS_YAY_TARGET.json'
    if not backup.exists():write(backup,target)
    target.update(installed_version=candidate['version'],source_sha256=source_hash(),native_fixture=receipt['yay_native_evidence'],native_tests_passed=native['expected_tests'],native_fixture_passed=True,acceptance_receipt=str((OUT/'MAIN_DELIVERY.json').relative_to(ROOT)),scope='Current storage-material unlock delivery and exact-source Yay headless fixture verified; live client/gameplay pending.')
    write(p,target)
    p=ROOT/'build/magic-test-target/CURRENT_DELIVERY.json';backup=OUT/'PREVIOUS_MAGIC_TEST_DELIVERY.json'
    if not backup.exists():write(backup,read(p))
    write(p,dict(version=candidate['version'],source_sha256=source_hash(),delivery=str((OUT/'MAIN_DELIVERY.json').relative_to(ROOT)),historical_client_receipt='build/magic-test-target/ACCEPTANCE.json',current_client_gameplay='pending'))
    acceptance=dict(version=candidate['version'],source_sha256=source_hash(),installed_profiles=candidate['installed_profiles'],headless_tests=tests,storage_material_regressions=8,protocol=90,archive_schema=3,release_scope=str((OUT/'RELEASE_SCOPE.json').relative_to(ROOT)),live_ui_gameplay_multiplayer='pending')
    write(OUT/'ACCEPTANCE.json',acceptance)
    write(OUT/'WORK_IN_PROGRESS.json',dict(status='installed_verified_headless_build',**acceptance))
    docs=ROOT/'docs/testing'
    p=docs/'CURRENT_TESTER_CHECKLIST.md';s=p.read_text(encoding='utf-8').replace('5.6.222-dev modern','5.6.223-dev modern').replace('RESTOCK +1','RESTOCK').replace('STORAGE_RESTOCK_5.6.222.md','STORAGE_UNLOCKS_5.6.223.md')
    s=s.replace('Successful unlocks should spend the chosen cost once, persist, and respect parent prerequisites.','Successful unlocks should spend the chosen cost once, persist, and respect parent prerequisites. For PAY: ITEMS, test plain materials entirely in your Arcane Storage and split between inventory and storage; inventory should be spent first. A shortage or failed grant must leave both sources untouched. See `STORAGE_UNLOCKS_5.6.223.md`.')
    p.write_text(s,encoding='utf-8')
    for name in ['DEFERRED_NEXT_UPDATE.md','DEADLINE_BUILD_SCOPE.md']:
        p=docs/name;s=p.read_text(encoding='utf-8').replace('5.6.222-dev','5.6.223-dev').replace('2,091 tests','2,099 tests');p.write_text(s,encoding='utf-8')
    p=docs/'PRIMARY_BUILD_AND_DISTRIBUTION.md';s=p.read_text(encoding='utf-8');start=s.index('## Current state\n');end=s.index('### Previous compatibility baseline',start)
    s=s[:start]+f'''## Current state

November 25: **5.6.223-dev is installed in all eight profiles**. Plain unlock materials in personal Arcane Storage now count and can pay for Index pages and workshop services, together with inventory. Inventory is used first; the complete payment is prepared before the grant. Named/tagged/equipped items remain protected and Insight stays an independent route. Requirement-page labels and crafting-card help are polished.

Final-source headless acceptance: **{tests:,} tests**, including eight new storage-material cases. Installed parity has {parity['installed_identical_non_test_files']:,} shared non-test files, 153 resources and zero unexpected adapter differences. The release comparison preserves assets/data/coremods and unrelated production instructions. See `STORAGE_UNLOCKS_5.6.223.md` and `build/storage-unlocks-223/RELEASE_SCOPE.json`. Live UI, saved-world gameplay and multiplayer remain pending.

'''+s[end:]
    s=s.replace('build/tester-handoff/5.6.222-dev/Arcane-Horizons-5.6.222-dev-tester.zip','build/tester-handoff/5.6.223-dev/Arcane-Horizons-5.6.223-dev-tester.zip').replace('2,142 headless passes',f'{tests:,} headless passes')
    p.write_text(s,encoding='utf-8')
    p=ROOT/'docs/research/storage_service_progress_26_27.md';s=p.read_text(encoding='utf-8')
    if '## 5.6.223' not in s:
        s+='\n\n## 5.6.223\n\n- Our storage/workshop remains active development; external compatibility repairs are deferred separately.\n- Index and workshop item unlocks recognize eligible inventory + personal aggregate Arcane Storage and pay inventory first. Complete-set validation, failed-grant protection, protected variants, owner isolation and replay checks remain enforced.\n- Requirement pages identify their material sources and show bounded large counts with a plus. Crafting has explicit one-set storage restock, separate RETURN, readable labels and help only when native crafting controls are available.\n- '+f'{tests:,} final-source headless tests passed; all eight profiles have the same product release with matching native adapters. Live UI/gameplay/multiplayer remain pending.\n- Recipe-overlay transfer, ghost patterns, crafting queues, additional workstations and external automation remain unfinished storage work, not completed claims.\n'
        p.write_text(s,encoding='utf-8')
    print(json.dumps(dict(version=candidate['version'],profiles=len(candidate['installed_profiles']),headless_tests=tests,source_sha256=source_hash()),indent=2))

if __name__=='__main__':main()
