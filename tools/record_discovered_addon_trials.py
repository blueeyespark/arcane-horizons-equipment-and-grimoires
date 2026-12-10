"""Record exact-candidate startup evidence for discovery rotations; never certifies gameplay."""
from pathlib import Path
import hashlib,json

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'build/addon-discovery-2026-11-12'


def main():
    rotation=json.loads((OUT/'SIX_PACK_ROTATION.json').read_text())
    assets={r['slug']:r for r in json.loads((OUT/'MODEL_ASSET_REVIEW.json').read_text())}
    records=[]
    for trial in rotation['trials']:
        expected=json.loads((ROOT/trial['overrides']).read_text())
        matches=[]
        for result_path in (ROOT/'build/production-client-probes').glob(f"pack-{trial['pack']}-*/RESULT.json"):
            overrides_path=result_path.parent/'CANDIDATE_OVERRIDES.json'
            if not overrides_path.exists():continue
            if json.loads(overrides_path.read_text())!=expected:continue
            result=json.loads(result_path.read_text())
            if result.get('forge')!=trial['forge']:continue
            candidate=result_path.parent/'mods'/trial['candidate']
            if not candidate.exists() or hashlib.sha256(candidate.read_bytes()).hexdigest()!=trial['candidate_sha256']:continue
            matches.append((result_path,result))
        row=dict(**trial,full_compatibility_verified=False,installed_by_this_rotation=False,
                 asset_review_findings=assets[trial['slug']]['unresolved_own_resource_references'])
        if matches:
            path,result=max(matches,key=lambda r:r[0].stat().st_mtime)
            row.update(status=result['status'],startup_evidence=str(path.relative_to(ROOT)),
                       result=result,gameplay_status='not_tested')
            log=path.parent/'logs/latest.log'
            if log.exists():
                row['candidate_model_warnings']=[line for line in log.read_text(errors='replace').splitlines()
                    if 'FileNotFoundException:' in line and any(m in line for m in ['arcanists_equipage:', 'soundarmor:', 'flowery_spells:', 'atlas_additions:', 'iss_food_spelling:', 'magiccircles:'])]
        records.append(row)
    (OUT/'ROTATION_RESULTS.json').write_text(json.dumps(records,indent=2)+'\n')
    lines=['# Six-pack discovery rotation — 2026-11-12','',
           'User authorized changing the six compatibility packs and rotating Forge-1.20.1 Iron/addon releases. This batch prepares six reversible trials and records native startup evidence. Installation and gameplay acceptance remain separate.', '',
           '| Pack | Candidate | Startup status | Gameplay |','|---|---|---|---|']
    for row in records:
        lines.append(f"| {row['pack']} | {row['candidate']} | {row['status']} | Not tested |")
    bard_path=OUT/'BARD_FAMILIARS_REPAIR_CANDIDATE.json'
    if bard_path.exists():
        bard=json.loads(bard_path.read_text())
        lines+=['','The table preserves the upstream Bard failure. Its separate local repair candidate has startup verification: **'+str(bard.get('startup_verified',False))+'**. See `docs/compatibility/BARD_FAMILIARS_VERSION_PROOF.md`; gameplay and a shared runtime adapter remain pending.']
    lines+=['','Asset references: inspected 344 model JSON files across 24 latest candidates; 13 own-namespace references need review, with no JSON parsing errors. Vanilla and Iron-supplied assets are excluded from missing-own-resource checks. Resource packs/runtime loaders may supply alternatives.', '',
            'The Arcanist candidate’s observed `Stockpiler’s Dream` missing item-model warning is recorded from the native client log when that completed probe is available. A title-screen pass does not waive asset, gameplay or Grimoire integration issues.', '',
            'Detailed evidence: `build/addon-discovery-2026-11-12/ROTATION_RESULTS.json`. Candidate plans and original profile-manifest hashes: `SIX_PACK_ROTATION.json`. Existing installed profile baselines have not been promoted by this tool.', '']
    (ROOT/'docs/testing/IRON_ADDON_ROTATION_2026_11_12.md').write_text('\n'.join(lines),encoding='utf-8')
    print(json.dumps([dict(pack=r['pack'],status=r['status']) for r in records]))


if __name__=='__main__':main()
