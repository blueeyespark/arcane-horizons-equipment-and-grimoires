"""Prepare evidence tools for native school metadata compatibility."""
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
old='48CD00E8F790BDFE9F953FA889F645E42662F1F325B63C9B78DB5F1BBBCFCFA4'
baseline='F3E044DBB2E11F37E936ECB543C244846D66049221B755064C4AEB0BC7EE478F'
for name in ['package_5_6_202.py','install_5_6_202.ps1','record_pack_release_202.py','build_release_202.py','audit_release_202.py','run_release_matrix_202.py']:
    s=(ROOT/'tools'/name).read_text().replace('5.6.202','5.6.203').replace('5.6.201','5.6.202').replace(old,baseline)
    s=s.replace("old.replace('201','202')","old.replace('202','203')").replace('pack-release-202','pack-release-203').replace('iron-api-family-audit-202','iron-api-family-audit-203').replace('native-profile-preflight-202','native-profile-preflight-203').replace('release-202-','release-203-')
    if name.startswith('package'):
        s=s.replace("r['required_tests']==11","r['required_tests']==13")
        a=s.index("notes='''");b=s.index('changelog=',a)
        s=s[:a]+"notes='''## 5.6.203\n\n- Observe every registered native school through a shared older/newer Iron metadata adapter, including actual power/resistance attributes, focus tags, damage type IDs and exposed learning/loot flags.\n- Replace hardcoded school attribute-name guesses with registry observations. Preserve registered IDs and native aliases separately; unknown historical flags remain unknown.\n- Expose read-only native school diagnostics through /arcane_horizons compatibility schools <school_id>, protected by the existing Index access rule. Native casting hooks and server/player progression remain authoritative.\n- Add shared cross-version school identity, unusual naming, immutable snapshot and broken-field isolation checks.\n- Fresh modern verification: 1,834 content tests and 28 native tests on each of four other targets. Historical backend-only probes: 13 tests on each 3.4 release. Full historical mod support and client/multiplayer acceptance remain pending.\n- Native addon jars, artwork, storage UI, protocol 88 and schema 3 are preserved.\n\n'''\n"+s[b:]
        s=s.replace("validation=dict(","shutil.copy2(ROOT/'build/magic-addon-audit-203/CURRENT_PACKS.json',handoff/'CURRENT_PACKS.json')\nvalidation=dict(")
    (ROOT/'tools'/name.replace('202','203')).write_text(s,encoding='utf-8')
guide=(ROOT/'docs/testing/SIX_PACK_TEST_GUIDE_5.6.202.md').read_text().replace('5.6.202','5.6.203').replace('26 integration','28 integration').replace('1,832','1,834').replace('eleven-test','thirteen-test')
guide+='\nFor 5.6.203, after unlocking the Relic Ledger, run /arcane_horizons compatibility schools and inspect an addon school ID. Check that actual attribute IDs, aliases and declared flags are reported. Unknown historical flags must remain unknown; these diagnostics do not grant learning, bypass reagents or certify every conditional casting hook.\n'
(ROOT/'docs/testing/SIX_PACK_TEST_GUIDE_5.6.203.md').write_text(guide,encoding='utf-8')
