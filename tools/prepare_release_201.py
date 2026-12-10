"""Prepare release-specific evidence packaging, without changing product source."""
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
OLD='B3BF18EAE63702F9172D6A159FA1EF7AE514E70A662FC7C7EE169FCBB8B110E1'
PREV='776F4A53FBA3E273E1D4C2EF8CF9E55EBD1E916DB6B0686EFEBE7C15AFD7255F'
for src,dest in [('tools/package_5_6_200.py','tools/package_5_6_201.py'),('tools/install_5_6_200.ps1','tools/install_5_6_201.ps1'),('tools/record_pack_release_200.py','tools/record_pack_release_201.py')]:
    s=(ROOT/src).read_text().replace('5.6.200','5.6.201').replace('5.6.199','5.6.200').replace(PREV,OLD)
    s=s.replace("old.replace('199','200')","old.replace('200','201')").replace('pack-release-200','pack-release-201').replace('iron-api-family-audit-200','iron-api-family-audit-201')
    if 'package_' in dest:
        s=s.replace("['legacy-iron-3.15.0','content-47.4.10','expanded-47.4.28']", "['legacy-iron-3.15.0','content-47.4.10','legacy-iron-3.15.2','legacy-iron-3.15.6','core-47.4.28']")
        start=s.index("notes='''")
        end=s.index("changelog=",start)
        s=s[:start]+"notes='''## 5.6.201\n\n- Expand native portability coverage to 24 actual integration tests, including orb application, failed/stale commissions, anvil investment, native reagent discovery and loot loading.\n- Discover native reagent examples on older supported Iron releases through their real registered orb items when the native definition has no container template. Preserve exact live identities and leave definitions with no actual reagent unavailable.\n- Keep the crypt loot override loadable when a version-specific native reward is absent; retain native loot count functions when present.\n- Check native Iron/IronsLib dependency ranges before launching compatibility profiles. Modern Iron requires Forge 47.4.0 or later; historical 3.4 tests remain separate backend probes.\n- Fresh source-matched fixtures cover Iron 3.15.0, 3.15.2, 3.15.6 and 3.16.3 across Forge 47.4.0, 47.4.10 and 47.4.28. Full client and multiplayer acceptance remain pending.\n- Artwork, storage UI, protocol 88 and storage schema 3 remain unchanged.\n\n'''\n"+s[end:]
        s=s.replace("validation=dict(", "shutil.copy2(ROOT/'build/compatibility-libs/native-profile-preflight-201.json',handoff/'NATIVE_PROFILE_PREFLIGHT.json')\nvalidation=dict(")
    (ROOT/dest).write_text(s,encoding='utf-8')
guide=(ROOT/'docs/testing/SIX_PACK_TEST_GUIDE_5.6.200.md').read_text().replace('5.6.200','5.6.201')
guide += '\nFor 5.6.201, verify reagent goals for older native orbs and crypt loot. Automated portability fixtures now run 24 integration contracts; the content fixture runs 1,830. These are curated server fixtures, not full-pack client certification. Main-pack memory assignment may still require launcher review; no unrelated launcher settings are changed by this release.\n'
(ROOT/'docs/testing/SIX_PACK_TEST_GUIDE_5.6.201.md').write_text(guide,encoding='utf-8')
