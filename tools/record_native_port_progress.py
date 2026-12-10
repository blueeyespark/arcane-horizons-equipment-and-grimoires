"""Write an honest six-pack status from current-source fixture and package records."""
import json
from pathlib import Path
from run_compatibility_profile import ROOT,PROFILES,source_hash
from run_six_native_port_profiles import PROFILES_FOR_PACKS

def main():
    current=source_hash();rows=[];evidence=[]
    for n,profile in enumerate(PROFILES_FOR_PACKS,1):
        found=sorted((ROOT/'build/compatibility-runs').glob(profile+'-*/RESULT.json'),key=lambda p:p.stat().st_mtime,reverse=True)
        result=next((r for p in found if (r:=json.loads(p.read_text())).get('source_sha256')==current and r.get('passed') and r.get('source_unchanged') and r.get('expected_tests')==PROFILES[profile]['expected_tests']),None)
        spec=PROFILES[profile];status=str(spec['expected_tests'])+' / '+str(spec['expected_tests'])+' passed' if result else 'Pending current-source rerun'
        rows.append(f'| {n} | {spec["forge"]} / {spec["iron"].removeprefix("1.20.1-")} | {status} | Pending |')
        if result:evidence.append(result)
    text='''# Six-pack readiness

Updated November 10, 2026. The full historical mod now compiles and reaches native transaction tests. Shared upgrade consumers use AH-owned views of actual native definitions; writes and attribute hooks retain the real Iron types. Historical and modern builds use separate typed adapters and artifacts.

| Pack | Forge / Iron | Current-source native fixture | Installed full-pack acceptance |
| --- | --- | --- | --- |
'''+ '\n'.join(rows)+'''

Pack 1 uses the curated content fixture with documented server exclusions. Packs 2â€“4 use core portability fixtures; packs 5â€“6 use the full mod with historical native-family tests. These results do not certify every installed addon or client path.

Repairs include the historical native upgrade constructor, exact-ID native anvil/application transactions, effective caps without rewriting saved investment, and the old Oakskin damage-event signature. A previously dormant recursive orb-amount Mixin was removed. The packaged-hook verifier now checks the Oakskin event argument as well as orb selectors.

All-six full-pack readiness remains **false**. Existing addon API review findings still require routing or compatible publisher versions. Travel Optics 7.1.0 cannot be substituted globally: its Elemental Synergies combination failed startup, and other dependent consumers have static findings. No incompatible foreign classes are fabricated or suppressed.

The installed release remains 5.6.203 until a verified candidate is deployed. Native fixtures: `build/six-pack-native-port-progress.json`. Separate family artifacts, when built: `build/native-port-candidates.json`. Addon audit: `docs/research/SIX_PACK_ADDON_NATIVE_API_AUDIT_2026-11-09.md`.
'''
    install_path=ROOT/'build/native-port-installation.json'
    if install_path.is_file():
        install=json.loads(install_path.read_text())
        if install.get('source_sha256')==current and len(install.get('installed',[]))==6:
            text=text.replace('The installed release remains 5.6.203 until a verified candidate is deployed.', 'Verified 5.6.206-dev test candidates are installed in all six packs: modern adapters in packs 1-4, iron34 adapters in packs 5-6. Prior jars and manifests are backed up. Installed addon combinations and client gameplay remain pending.')
    (ROOT/'docs/testing/SIX_PACK_CURRENT_STATUS.md').write_text(text,encoding='utf-8')
    (ROOT/'build/native-port-current-evidence.json').write_text(json.dumps(dict(source_sha256=current,passing_profiles=len(evidence),expected_profiles=6,results=evidence,full_six_pack_ready=False),indent=2)+'\n')
    print('Recorded',len(evidence),'of six current-source native profiles; full-pack acceptance remains pending.')
if __name__=='__main__':main()

