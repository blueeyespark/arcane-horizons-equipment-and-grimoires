"""Prepare the orb-definition compatibility release evidence tools."""
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
old='B3BF18EAE63702F9172D6A159FA1EF7AE514E70A662FC7C7EE169FCBB8B110E1'
baseline='48CD00E8F790BDFE9F953FA889F645E42662F1F325B63C9B78DB5F1BBBCFCFA4'
for name in ['package_5_6_201.py','install_5_6_201.ps1','record_pack_release_201.py','build_release_201.py','audit_release_201.py','run_release_matrix_201.py']:
    dest=name.replace('201','202')
    s=(ROOT/'tools'/name).read_text().replace('5.6.201','5.6.202').replace('5.6.200','5.6.201').replace(old,baseline)
    s=s.replace("old.replace('200','201')","old.replace('201','202')").replace('pack-release-201','pack-release-202').replace('iron-api-family-audit-201','iron-api-family-audit-202').replace('native-profile-preflight-201','native-profile-preflight-202').replace('release-201-','release-202-')
    if name.startswith('package'):
        s=s.replace("r['required_tests']==9","r['required_tests']==11")
        a=s.index("notes='''");b=s.index('changelog=',a)
        s=s[:a]+"notes='''## 5.6.202\n\n- Read exact native orb attributes, amounts and modifier operations through one detached adapter for modern datapack and historical Java registries.\n- Route the live orb balance benchmark through this adapter. Skip invalid modifiers with explicit rejected IDs; never consult a stale cache or mutate native definitions.\n- Add exact-value, immutable-snapshot, malformed-modifier isolation and historical identity regressions.\n- Fresh modern release fixtures: 1,832 content tests and 26 integration tests on each of four additional targets. Historical backend probes: 11 tests on each of Iron 3.4.0 and 3.4.0.11. Historical full-mod support remains unfinished.\n- Full-pack client and multiplayer acceptance remain pending. Artwork, storage UI, protocol 88 and schema 3 remain unchanged.\n\n'''\n"+s[b:]
    (ROOT/'tools'/dest).write_text(s,encoding='utf-8')
guide=(ROOT/'docs/testing/SIX_PACK_TEST_GUIDE_5.6.201.md').read_text().replace('5.6.201','5.6.202').replace('24 integration','26 integration').replace('1,830','1,832').replace('nine-test','eleven-test')
guide+='\nFor 5.6.202, compare native/addon orb attributes and upgrade caps after world reload. The new definition reader preserves exact native amounts and operations; it does not grant upgrades or change native definitions. Historical probes now include exact modifier and mismatched-identity checks.\n'
(ROOT/'docs/testing/SIX_PACK_TEST_GUIDE_5.6.202.md').write_text(guide,encoding='utf-8')
