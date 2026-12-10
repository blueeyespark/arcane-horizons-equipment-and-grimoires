"""Preserve both the upstream failure and repaired-candidate runtime observations."""
from pathlib import Path
import hashlib,json

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'build/addon-discovery-2026-11-12'


def main():
    path=OUT/'BARD_FAMILIARS_REPAIR_CANDIDATE.json'
    candidate=json.loads(path.read_text())
    expected=json.loads((OUT/'PACK2_BARD_REPAIRED_OVERRIDES.json').read_text())
    observations=[]
    for result_path in (ROOT/'build/production-client-probes').glob('pack-2-*/RESULT.json'):
        overrides=result_path.parent/'CANDIDATE_OVERRIDES.json'
        if not overrides.exists() or json.loads(overrides.read_text())!=expected:continue
        jar=result_path.parent/'mods'/Path(candidate['candidate']).name
        if hashlib.sha256(jar.read_bytes()).hexdigest()!=candidate['candidate_sha256']:continue
        result=json.loads(result_path.read_text())
        log=(result_path.parent/'logs/latest.log').read_text(errors='replace')
        observations.append(dict(evidence=str(result_path.relative_to(ROOT)),status=result['status'],
            forge=result['forge'],pack=2,seconds=result['seconds'],
            lazy_native_renderers_loaded=(result_path.parent/'AH_NATIVE_CLASSES_LOADED.txt').exists(),
            candidate_errors=[line for line in log.splitlines() if 'soundarmor' in line and 'ERROR' in line],
            gameplay_verified=False))
    candidate['startup_trials']=observations
    candidate['startup_verified']=any(r['status']=='title_screen_confirmed' and r['lazy_native_renderers_loaded']
                                      and not r['candidate_errors'] for r in observations)
    candidate['runtime_verified']=False # Startup does not establish gameplay behavior.
    candidate['promotion_status']='local_proof_only_shared_runtime_bridge_pending'
    path.write_text(json.dumps(candidate,indent=2)+'\n')
    lines=['# Bard Armor / Familiars version-compatibility proof','',
      'The upstream Bard Armor 0.5.0 trial failed during pack-2 startup: its sound school registry reference belongs to an older Familiars API. The original failure remains in the rotation ledger.', '',
      '## Evidence-backed candidate','',
      '- Redirect only the three spell classes’ `AFSchoolRegistry.SOUND_RESOURCE` reads to `FSchoolRegistry.SOUND_RESOURCE` in FamiliarsLib.',
      '- Redirect only BardArmor’s `AttributeRegistry.SOUND_SPELL_POWER` owner to FamiliarsLib’s matching registry.',
      '- Leave `ItemRegistry.SOUND_RUNE` alone: it still exists in Familiars 4.1.0.',
      '- Convert the three spells’ newer ResourceLocation helper calls to native Minecraft 1.20.1 constructors using the existing tested backport transformation.',
      '- Preserve every resource and original method; only four class entries differ. ASM stack/type verification passed for all 22 classes and 127 methods.', '',
      '## Native full-pack trials','']
    for row in observations:
        lines.append(f"- Pack 2 / Forge {row['forge']}: **{row['status']}**, {row['seconds']} seconds. Native renderer load proof: {row['lazy_native_renderers_loaded']}. Gameplay: not tested. Evidence: `{row['evidence']}`.")
    if not observations:lines.append('- Repaired-candidate native trial pending.')
    lines+=['','This is a local compatibility proof candidate, not a separate Arcane Horizons mod, a shipped runtime adapter, or a claim of full compatibility. No installed profile jars were changed. The eventual shared adapter must select the verified old or moved provider fields by API availability and preserve both paths. Do not apply this fixed new-provider mapping blindly to older Familiars versions.', '',
       'The finding has already improved reusable checks: cross-addon linkage and actual Minecraft helper signatures are now inspected in addition to direct Iron dependencies. Raw descriptions and future design suggestions remain separate from observed behavior.', '']
    (ROOT/'docs/compatibility/BARD_FAMILIARS_VERSION_PROOF.md').write_text('\n'.join(lines),encoding='utf-8')
    print(json.dumps(dict(startup_trials=len(observations),startup_verified=candidate['startup_verified'],
                          gameplay_verified=False,installed=False)))


if __name__=='__main__':main()
