"""Persist addon evidence and prove modern/legacy candidates remain one shared product."""
from pathlib import Path
import hashlib,json,tomllib,zipfile

ROOT=Path(__file__).resolve().parents[1]
DISCOVERY=ROOT/'build/addon-discovery-2026-11-12'
DOCS=ROOT/'docs/compatibility'
EXPECTED_DIFFERENCES={
    'META-INF/mods.toml',
    'com/blueeyespark/schoolequipment/bridge/iron/NativeSpellBook.class',
    'com/blueeyespark/schoolequipment/bridge/iron/NativeImbuableArmorItem.class',
    'com/blueeyespark/schoolequipment/bridge/iron/NativeUpgradeFactory.class',
    'com/blueeyespark/schoolequipment/mixin/OakskinLessonReductionMixin.class',
    'com/blueeyespark/schoolequipment/mixin/OrbAnvilMixin.class',
    'com/blueeyespark/schoolequipment/mixin/OrbAttributesMixin.class',
}


def product_parity():
    manifest=json.loads((ROOT/'build/native-port-candidates.json').read_text())
    artifacts=manifest['artifacts']
    assert len(artifacts)==2
    archives=[];identities=[]
    for row in artifacts:
        path=Path(row['artifact'])
        assert hashlib.sha256(path.read_bytes()).hexdigest()==row['sha256']
        with zipfile.ZipFile(path) as jar:
            content={n:hashlib.sha256(jar.read(n)).hexdigest() for n in jar.namelist() if not n.endswith('/')}
            metadata=tomllib.loads(jar.read('META-INF/mods.toml').decode('utf-8'))
            identities.append([(m['modId'],m['version'],m['displayName']) for m in metadata['mods']])
            archives.append(content)
    assert identities[0]==identities[1], 'Product identities diverged'
    assert identities[0][0][0]=='school_equipment_complements'
    # Test fixtures have native-family-specific APIs; shipped gameplay must stay shared.
    filtered=[{n:v for n,v in a.items() if '/gametest/' not in n} for a in archives]
    unique=set(filtered[0])^set(filtered[1])
    different={n for n in filtered[0].keys() & filtered[1].keys() if filtered[0][n]!=filtered[1][n]}
    assert not unique, 'Native families contain different non-test files: '+str(sorted(unique))
    assert different<=EXPECTED_DIFFERENCES, 'Unexpected gameplay divergence: '+str(sorted(different-EXPECTED_DIFFERENCES))
    resources=[n for n in filtered[0] if n.startswith(('assets/','data/'))]
    assert all(filtered[0][n]==filtered[1][n] for n in resources)
    return dict(version=manifest['version'],installed=manifest['installed'],
                mod_identity=identities[0],artifacts=artifacts,
                identical_non_test_files=len(filtered[0])-len(different),
                identical_resource_files=len(resources),
                native_family_differences=sorted(different),unexpected_differences=[],
                scope='Exact packaged-candidate comparison; not a new gameplay acceptance run.')


def declared_content(path):
    """Resource declarations are leads, never substituted for live registries/recipes."""
    recipes=[];orbs=[];labels=[];overrides=[];errors=[]
    with zipfile.ZipFile(path) as jar:
        for name in sorted(jar.namelist()):
            parts=name.split('/')
            if name.startswith('assets/') and len(parts)>2 and parts[1] in ('minecraft','irons_spellbooks'):
                overrides.append(name)
            language=name.startswith('assets/') and name.endswith('/lang/en_us.json')
            recipe=name.startswith('data/') and '/recipes/' in name and name.endswith('.json')
            orb=name.startswith('data/') and '/irons_spellbooks/upgrade_orb_type/' in name and name.endswith('.json')
            if not (language or recipe or orb):continue
            try:
                data=json.loads(jar.read(name))
                if not isinstance(data,dict):raise ValueError('Expected JSON object')
                if language:
                    labels.extend(k for k in data if any(k.startswith(prefix) for prefix in ('spell.','school.','item.','block.','attribute.')))
                elif orb:orbs.append(dict(path=name,declared_fields=sorted(data)))
                else:
                    result=data.get('result')
                    recipes.append(dict(path=name,serializer=data.get('type'),
                        declared_result=result if isinstance(result,str) else result.get('item',result.get('id')) if isinstance(result,dict) else None,
                        has_conditions=bool(data.get('conditions'))))
            except (ValueError,UnicodeError) as error:errors.append(dict(path=name,reason=str(error)))
    return dict(scope='Archive declarations only; unused labels and conditional recipes may exist. Live registration is unverified.',
                label_keys=sorted(set(labels)),recipes=recipes,upgrade_orb_definitions=orbs,
                base_namespace_resource_overrides=overrides,parse_errors=errors)


def knowledge():
    staged=json.loads((DISCOVERY/'STAGED_CANDIDATES.json').read_text())
    recommendations={r['slug']:r for r in json.loads((DISCOVERY/'RECOMMENDATIONS.json').read_text())}
    lanes=json.loads((DISCOVERY/'STATIC_NATIVE_API_REVIEW.json').read_text())
    trials=json.loads((DISCOVERY/'ROTATION_RESULTS.json').read_text())
    assets={r['slug']:r for r in json.loads((DISCOVERY/'MODEL_ASSET_REVIEW.json').read_text())}
    cross_path=DISCOVERY/'CROSS_ADDON_API_REVIEW.json'
    cross=json.loads(cross_path.read_text()) if cross_path.exists() else None
    entries=[]
    for row in staged:
        slug=row['slug']
        entry=dict(project=slug,mod_ids=[m['modId'] for m in row['mods']],version=row['version'],
                   file=row['file'],sha512=row['sha512'],source_url=row['version_url'],
                   author_description_file=f'build/addon-discovery-2026-11-12/{slug}-project.json',
                   declared_dependencies=row['dependencies'],new_local_identity=row['new_mod_identity'],
                   declared_content=declared_content(DISCOVERY/'staged'/slug/row['file']),
                   static_native_reviews=[dict(pack=lane['pack'],iron=lane['iron'],forge=lane['forge'],
                       findings=next(r['review_findings'] for r in lane['candidates'] if r['slug']==slug)) for lane in lanes],
                   model_review=assets[slug],
                   startup_trials=[dict(pack=t['pack'],candidate=t['candidate'],status=t['status'],
                       evidence=t.get('startup_evidence'),gameplay_verified=False,
                       model_warnings=t.get('candidate_model_warnings',[])) for t in trials if t['slug']==slug],
                   recommendation=recommendations.get(slug),full_compatibility_verified=False)
        if cross:
            entry['minecraft_helper_review']=next(r for r in cross['minecraft_helper_reviews'] if r['slug']==slug)
            entry['partner_addon_reviews']=[dict(pack=lane['pack'],provider_jars=lane['provider_jars'],
                findings=next(r['review_findings'] for r in lane['candidates'] if r['slug']==slug))
                for lane in cross['familiars_reviews']]
        entries.append(entry)
    legacy=json.loads((DISCOVERY/'LEGACY_MAGIC_CIRCLES.json').read_text())
    repair_path=DISCOVERY/'BARD_FAMILIARS_REPAIR_CANDIDATE.json'
    repairs=[json.loads(repair_path.read_text())] if repair_path.exists() else []
    shared_path=ROOT/'build/bard-shared-bridge/ACCEPTANCE.json'
    shared=json.loads(shared_path.read_text()) if shared_path.exists() else None
    refresh=ROOT/'build/addon-discovery-2026-11-16'
    def optional_json(path):return json.loads(path.read_text()) if path.exists() else None
    return dict(schema_version=1,minecraft='1.20.1',loader='Forge',product_mod_id='school_equipment_complements',
                evidence_policy=['Index by mod ID, version and archive hash; names alone are insufficient.',
                    'Author descriptions, metadata ranges, static findings, startup and gameplay are distinct evidence levels.',
                    'New release data invalidates only matching version/hash assumptions; preserve historical observations.',
                    'Use verified registries and provider rules; do not turn research descriptions into invented gameplay support.'],
                reuse_targets=['Dynamic school/spell discovery and accurate missing-integration explanations',
                    'Successful-cast mastery attribution across native, food, weapon and alternate casting paths',
                    'Spellbook constructor and Curios attribute adapters for historical API families',
                    'Orb semantics, upgrade capacity, provider recipe and learning-gate preservation',
                    'Native-vs-added equipment attributes, appraisal, acquisition routes and shop valuation',
                    'Client asset, animation and shader diagnostics separated from server compatibility'],
                future_design_notes=dict(status='Proposals deferred until compatibility acceptance',
                    ideas=['Explain missing partner-addon APIs separately from Iron version compatibility.',
                           'Use observed API capabilities and exact field signatures to select shared adapters.',
                           'Cover food, weapon and support spells in successful-cast mastery tests.',
                           'Show native crafting and upgrade authority when presenting acquisition routes.']),
                local_repair_candidates=repairs,
                shared_runtime_bridge_acceptance=shared,
                shared_casting_runtime_evidence=optional_json(ROOT/'build/shared-casting-bridge/ACCEPTANCE.json'),
                shared_original_addon_api_script_evidence=optional_json(ROOT/'build/iron-addon-api-bridge/SCRIPT_CHECKS.json'),
                shared_original_addon_api_runtime_evidence=optional_json(ROOT/'build/iron-addon-api-bridge/ACCEPTANCE.json'),
                pack1_resource_load_failures=optional_json(ROOT/'build/current-compatibility-review/PACK1_RESOURCE_LOAD_FAILURES.json'),
                inventory_release_evidence=optional_json(ROOT/'build/inventory-213/ACCEPTANCE.json'),
                shoulder_scroll_runtime_evidence=optional_json(ROOT/'build/shoulder-scroll-refmap/ACCEPTANCE.json'),
                apprentice_restoration_evidence=optional_json(ROOT/'build/apprentice-restoration/ACCEPTANCE.json'),
                native_ink_constructor_script_evidence=optional_json(ROOT/'build/ink-constructor-bridge/SCRIPT_CHECKS.json'),
                native_ink_registration_trials={str(n):optional_json(ROOT/f'build/ink-constructor-bridge/PACK{n}_ACCEPTANCE.json') for n in (1,3,4)},
                shared_world_tick_runtime_evidence=optional_json(ROOT/'build/shared-casting-bridge/NATIVE_WORLD_TICK_COMPOSITION.json'),
                content_refresh_2026_11_16=dict(
                    version_census=optional_json(refresh/'VERSION_CENSUS.json'),
                    forge_release_coverage=optional_json(refresh/'FORGE_1201_CONTENT_COVERAGE.json'),
                    staged_exact_releases=optional_json(refresh/'CONTENT_REFRESH_CANDIDATES.json'),
                    six_pack_static_review=optional_json(refresh/'CONTENT_REFRESH_REVIEW.json'),
                    minecraft_api_review=optional_json(refresh/'CONTENT_MINECRAFT_API_REVIEW.json'),
                    runtime_trials=optional_json(refresh/'CONTENT_RUNTIME_TRIALS.json'),
                    known_exact_archive_conflicts=optional_json(refresh/'KNOWN_CONTENT_CONFLICTS.json'),
                    additional_exact_releases=optional_json(refresh/'DEEP_CONTENT_CANDIDATES.json'),
                    additional_six_pack_reviews=optional_json(refresh/'DEEP_CONTENT_REVIEW.json'),
                    additional_minecraft_helper_review=optional_json(refresh/'DEEP_MINECRAFT_HELPER_REVIEW.json'),
                    followup_exact_releases=optional_json(refresh/'FOLLOWUP_CONTENT_CANDIDATES.json'),
                    followup_six_pack_reviews=optional_json(refresh/'FOLLOWUP_CONTENT_REVIEW.json'),
                    followup_minecraft_helper_review=optional_json(refresh/'FOLLOWUP_MINECRAFT_HELPER_REVIEW.json'),
                    categorized_six_pack_status=optional_json(ROOT/'build/current-compatibility-review/MOD_STATUS.json'),
                    current_pack_readiness=optional_json(ROOT/'build/current-compatibility-review/READINESS.json'),
                    scope='Research, declared ranges and static linkage; runtime acceptance is recorded separately per exact archive.'),
                cooperative_casting_repair_proof=(json.loads((ROOT/'build/disabled-compatibility-status/casting-proof/ACCEPTANCE.json').read_text())
                    if (ROOT/'build/disabled-compatibility-status/casting-proof/ACCEPTANCE.json').exists() else None),
                entries=entries,historical_variants=[dict(project=legacy['slug'],version=legacy['version'],
                    file=legacy['file'],sha512=legacy['sha512'],source_url=legacy['version_url'],
                    evidence_file='build/addon-discovery-2026-11-12/LEGACY_MAGIC_CIRCLES_API_REVIEW.json')])


def main():
    DOCS.mkdir(parents=True,exist_ok=True)
    parity=product_parity();data=knowledge()
    (DOCS/'ONE_MOD_BUILD_PARITY.json').write_text(json.dumps(parity,indent=2)+'\n')
    (DOCS/'IRON_ADDON_KNOWLEDGE.json').write_text(json.dumps(data,indent=2)+'\n')
    text=['# One Arcane Horizons mod, six compatibility environments','',
      'All six packs test the same product: `school_equipment_complements`. They are not six mod forks.', '',
      f"The current {parity['version']} packaged candidates share {parity['identical_non_test_files']} byte-identical non-test files, including all {parity['identical_resource_files']} assets/data files. Exact archive hashes are verified before comparison.", '',
      'Only the Iron dependency declaration and six native bridge/mixin classes differ between modern and historical candidates. Native-family-specific test fixtures are excluded from this gameplay parity comparison. No other non-test file differs or exists in only one candidate.', '',
      'Two version-targeted artifacts currently exist because native Iron constructor and hook signatures changed. This report does not claim a single universal jar has been implemented. Both artifacts use the same mod ID, version, features and persistence code; install only the matching family in a pack.', '',
      '## Reusing compatibility data','',
      '`IRON_ADDON_KNOWLEDGE.json` records actual addon IDs, exact releases and hashes, author-source locations, dependency declarations, missing API symbols, asset findings and startup evidence. Research stays separate from runtime support claims.', '',
      'Use this evidence to improve dynamic school discovery, indirect-cast mastery attribution, spellbook/Curios bridges, orb and learning-rule preservation, equipment comparison, acquisition routes and diagnostics. New tests and fixes belong in the shared product; only native-signature differences belong in family bridges.', '',
      'The six-pack trial queue remains in `build/addon-discovery-2026-11-12/SIX_PACK_ROTATION.json`. `ROTATION_RESULTS.json` records completed trials. Gameplay, save migration, dedicated-server and multiplayer acceptance are separate from reaching a title screen.', '']
    (DOCS/'ONE_MOD_COMPATIBILITY.md').write_text('\n'.join(text),encoding='utf-8')
    print(json.dumps(dict(addon_records=len(data['entries']),identical_non_test_files=parity['identical_non_test_files'],
                          identical_resources=parity['identical_resource_files'],native_family_differences=len(parity['native_family_differences']),
                          unexpected_differences=0)))


if __name__=='__main__':main()
