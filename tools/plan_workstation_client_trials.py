"""Prepare exact original-addon client trials; never mutate installed packs."""
from pathlib import Path
import hashlib,json
from run_compatibility_profile import ROOT,source_hash

def sha(path):
    with path.open('rb') as stream:return hashlib.file_digest(stream,'sha256').hexdigest()

def trial_output(version):
    base=ROOT/'build/shared-workstation/client-trials'
    return base if version=='5.6.216-dev' else base/version

def main():
    current=source_hash();candidate=json.loads((ROOT/'build/native-port-candidates.json').read_text())
    matrix=json.loads((ROOT/'build/six-pack-native-port-progress.json').read_text())
    assert candidate['source_sha256']==current==matrix['source_sha256']
    assert matrix['all_six_native_fixtures_passed'],'Exact-source native matrix required'
    artifacts={r['family']:r for r in candidate['artifacts']}
    audit=json.loads((ROOT/'build/disabled-compatibility-status/AUDIT.json').read_text())
    original_rows=[q for p in audit['profiles'] for q in p['quarantined']]
    out=trial_output(candidate['version']);out.mkdir(parents=True,exist_ok=True)
    previous=json.loads((out/'PLAN.json').read_text()) if (out/'PLAN.json').exists() else None
    plans=[]
    for number in range(1,7):
        accepted_path=out/f'PACK{number}_ACCEPTANCE.json'
        if accepted_path.exists():
            accepted=json.loads(accepted_path.read_text())
            if accepted.get('installed') and accepted['source_sha256']==current:
                assert previous and previous['source_sha256']==current
                plans.append(next(r for r in previous['trials'] if r['pack']==number))
                continue # Preserve its frozen, already-applied trial inputs.
        profile=ROOT.parents[2]/('magic play test'+(' '+str(number) if number>1 else ''))
        manifest=json.loads((profile/'ARCANE_HORIZONS_TEST_PACK.json').read_text())
        actual={p.name:sha(p) for p in (profile/'mods').glob('*.jar')}
        assert actual=={r['name']:r['sha256'] for r in manifest['files']},'Inventory drift: '+profile.name
        product=[(n,h) for n,h in actual.items() if n.startswith('arcane_horizons_equipment_and_grimoires-')]
        assert len(product)==1
        artifact=artifacts['modern' if number<=4 else 'iron34'];path=Path(artifact['artifact'])
        assert sha(path)==artifact['sha256']
        entries=[dict(name=path.name,source=str(path),sha256=artifact['sha256'],replaces=[dict(name=product[0][0],sha256=product[0][1])])]
        target_mod='mundomagis' if number<=5 else 'more_magic'
        known={r['name']:r for r in original_rows if target_mod in r['mod_ids']}
        live=[name for name in actual if name in known]
        assert len(live)<=1,'Ambiguous original provider: '+profile.name
        needs_restoration=not live
        rows=[r for r in manifest.get('crash_repair_quarantine',[]) if target_mod in r.get('mod_ids',[])]
        # Older manifests may store only names; resolve against the hash-verified audit.
        if not rows:
            names={r['name'] for r in manifest.get('crash_repair_quarantine',[])}
            rows=[r for r in original_rows if target_mod in r['mod_ids'] and r['name'] in names]
        unique={r['name']:r for r in rows}
        if live:
            row=known[live[0]];original=profile/'mods'/live[0];assert actual[live[0]]==row['sha256']
        else:
            assert len(unique)==1,(profile.name,target_mod,list(unique))
            row=next(iter(unique.values()));original=Path(row.get('original',''))
            if not original.is_file():original=Path(next(r['original'] for r in original_rows if r['name']==row['name'] and r['sha256']==row['sha256']))
            assert row['name'] not in actual
        assert sha(original)==row['sha256']
        addon=dict(name=row['name'],source=str(original),sha256=row['sha256'])
        if needs_restoration:entries.append(addon)
        override=out/f'pack{number}-overrides.json';override.write_text(json.dumps(entries,indent=2)+'\n')
        plans.append(dict(pack=number,profile=profile.name,version=candidate['version'],overrides=str(override),restoration_mod=target_mod,addon=addon,needs_restoration=needs_restoration,installed=False,
            command=f'python tools/probe_production_client.py {number} --timeout 660 --candidate-overrides "{override}" --verify-new-world-data --capture-registries'))
    (out/'PLAN.json').write_text(json.dumps(dict(source_sha256=current,trials=plans,scope='Isolated full original inventories; primary first; no installed restoration until acceptance.'),indent=2)+'\n')
    for plan in plans:print(plan['command'])
if __name__=='__main__':main()
