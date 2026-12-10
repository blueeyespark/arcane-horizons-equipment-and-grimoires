"""Report installed restoration state, keeping startup and gameplay acceptance separate."""
from pathlib import Path
import datetime,hashlib,json

ROOT = Path(__file__).resolve().parents[1]
BASE = Path(r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Instances')
OUT = ROOT / 'build/addon-backports'

def main():
    ledger_path = OUT / 'RESTORATION_LEDGER.json'
    ledger = json.loads(ledger_path.read_text())
    profiles = []
    for n in range(1, 7):
        p = BASE / ('magic play test' + (' ' + str(n) if n > 1 else ''))
        manifest = json.loads((p / 'ARCANE_HORIZONS_TEST_PACK.json').read_text())
        profiles.append(dict(pack=n, forge=manifest['forge'], iron=manifest['iron'],
            jars=len(manifest['files']), pending=manifest['crash_repair_quarantine'],
            restored=manifest.get('compatibility_restorations', []), startup=manifest['client_startup']))
    for row in ledger:
        restored = [p['pack'] for p in profiles if any(
            q['name'] == row['jar'] for r in p['restored'] for q in r['restored_quarantine'])]
        artifacts=[]
        for profile in profiles:
            if profile['pack'] not in restored:continue
            # Later accepted repairs can replace a previously restored archive
            # without restoring another quarantine entry. Retain that lineage.
            lineage=[r for r in profile['restored'] if any(q['name']==row['jar'] for q in r['restored_quarantine'])]
            names={r['name'] for r in lineage}
            accepted=[r for r in profile['restored'] if r['name'] in names]
            latest=accepted[-1]
            evidence=Path(latest['evidence'])
            assert json.loads(evidence.read_text())['status'] in ('title_screen_confirmed','new_world_data_screen_confirmed'),str(evidence)
            frozen=evidence.parent/'INPUT_HASHES.json'
            digest=(json.loads(frozen.read_text())['archives'][latest['name']] if frozen.exists()
                else hashlib.sha256((evidence.parent/'mods'/latest['name']).read_bytes()).hexdigest())
            assert digest==latest['sha256'],'Restoration evidence hash mismatch: '+latest['name']
            artifacts.append(dict(pack=profile['pack'],name=latest['name'],sha256=latest['sha256'],evidence=latest['evidence']))
        row['restored_artifacts']=artifacts
        row['startup_verified_installed_packs'] = restored
        row['remaining_packs'] = [n for n in row['packs'] if n not in restored]
        if restored:
            row['status'] = ('startup-verified restoration installed; gameplay pending' if not row['remaining_packs'] else
                'partially restored; other packs still pending')
    ledger_path.write_text(json.dumps(ledger, indent=2) + '\n')
    count = sum(len(r['startup_verified_installed_packs']) for r in ledger)
    pending = sum(len(p['pending']) for p in profiles)
    report = dict(restored_profile_copies=count, pending_profile_copies=pending,
        original_profile_copies=77, distinct_original_archives=47, profiles=profiles,
        gameplay_acceptance='pending; title screen is not full gameplay compatibility')
    (OUT / 'INSTALLED_STATUS.json').write_text(json.dumps(report, indent=2) + '\n')
    lines = ['# Disabled-addon restoration ledger', '',
        f'{datetime.date.today().strftime("%B %d, %Y")}. **{count}/77 previously disabled profile copies restored; {pending} still pending.** '
        'Tracks 47 distinct original crash-quarantined jar names. This count excludes earlier version-routing exclusions and duplicate releases. Restored means installed with an exact-hash matching successful client startup test. '
        'Casting, items, multiplayer, and existing-world gameplay are not yet certified.', '',
        '| Pack | Forge | Active jars | Restored disabled copies | Still pending |',
        '| --- | --- | ---: | ---: | ---: |']
    for p in profiles:
        restored = sum(len(r['restored_quarantine']) for r in p['restored'])
        lines.append(f"| {p['pack']} | {p['forge']} | {p['jars']} | {restored} | {len(p['pending'])} |")
    lines += ['', '## All original disabled archives', '',
        '| Original archive | Restored in packs | Remaining packs |', '| --- | --- | --- |']
    for row in ledger:
        restored = ', '.join(map(str, row['startup_verified_installed_packs'])) or 'None'
        remaining = ', '.join(map(str, row['remaining_packs'])) or 'None; gameplay pending'
        lines.append(f"| `{row['jar']}` | {restored} | {remaining} |")
    lines += ['', '## Repairs and acceptance', '',
        '- AntiMagic privately namespaces its bundled Icarus models; the Icarus jar is unchanged.',
        '- Old Forge entry-point constructors delegate to the actual mod-loading context. Config and resource-ID calls use the equivalent native API.',
        '- Anima handles the old renderer lookup returning a non-living renderer. Spartan Weaponry config updates are serialized to prevent concurrent trade-list mutation.',
        '- Expanded Combat client setup is queued through Forge enqueueWork so its model property and menu registration run on the main thread instead of mutating shared registries during parallel setup.',
        '- CGM selects its original gun hook when Mine and Slash is absent, and a cooperative strength modifier when present. Both paths passed actual transformed-code checks across the six startup probes; damage gameplay remains pending.',
        '- Pack 6 Wizardry Require uses eight valid empty item-list defaults instead of invalid blank item IDs, avoiding the observed first-load config correction race while preserving armor and casting defaults.',
        '- Legendary Spellbooks and Hazen use older upstream releases where the newer releases require unavailable native Iron APIs. Pack 4 also updates the two moved Legendary Monsters entity targets. These are version-specific restorations, not ports of all newer content.',
        '- Bytecode verification results are recorded in `build/addon-backports/BYTECODE_VERIFICATION.txt`. Native resource-helper behavior: 22 checks. Actual isolated client results are recorded separately.',
        '- The native API scan now checks inherited fields as well as methods/classes. All planned profile artifacts have no reported native Iron linkage gaps; the audit also detects the known historical Icy missing registry field in Packs 3 and 4. Details: `build/addon-backports/RESTORATION_NATIVE_API_WITH_FIELDS.json`.',
        '- Exact tested archive hashes are required by the installation script. Replaced jars and original manifests are backed up per profile; original quarantined jars remain preserved.',
        '- Unresolved groups include conflicting combat/casting/render redirects, duplicate villager POIs, missing historical Iron APIs, and missing compatible dependencies. Their hooks have not been silently disabled to claim success.', '',
        'Candidate source and per-class changes: `build/addon-backports/CANDIDATES.json`. '
        'Installed evidence: `build/addon-backports/INSTALLED_STATUS.json`. '
        'Each profile manifest records the successful probe and the original disabled archive replaced.', '',
        'Upstream release references: [Legendary 0.1.1](https://www.curseforge.com/minecraft/mc-mods/legendary-spellbooks/files/7794068), '
        '[Hazen 1.0.3](https://modrinth.com/mod/hazen-n-stuff/version/1.0.3).']
    (ROOT / 'docs/testing/DISABLED_ADDON_RESTORATION_2026-11-11.md').write_text('\n'.join(lines) + '\n', encoding='utf-8')
    summary = ['# Six-pack readiness', '',
        f'Updated {datetime.date.today().strftime("%B %d, %Y")}. Earlier isolated startup evidence is scoped to its exact archive inventories. '
        'Full gameplay compatibility remains pending. '
        f'{count}/77 original crash-quarantined copies have been restored; {pending} still need repair.', '',
        '| Pack | Forge / Iron | Active jars | Installed startup check | Pending crash-quarantined copies |',
        '| --- | --- | ---: | --- | ---: |']
    for p in profiles:
        summary.append(f"| {p['pack']} | {p['forge']} / {p['iron']} | {p['jars']} | {p['startup']['status']} | {len(p['pending'])} |")
    summary += ['', 'The restoration installer checks exact jar hashes against a successful isolated production-client run. '
        'Native fixture tests are separate evidence and do not certify complete addon combinations. '
        'No saved worlds were opened for these startup tests. Casting, inventory, multiplayer, and existing-world acceptance remain pending.', '',
        'See `PRIMARY_BUILD_AND_DISTRIBUTION.md` for the installed product release: modern adapters in Packs 1–4, iron34 in Packs 5–6. '
        'This restoration work repairs local addon combinations; it does not claim universal compatibility across every addon release.', '',
        'See [the restoration ledger](DISABLED_ADDON_RESTORATION_2026-11-11.md) for all 47 original archives and per-pack progress, '
        '[remaining repair notes](REMAINING_ADDON_REPAIR_NOTES_2026-11-11.md), and '
        '[gameplay retest instructions](SIX_PACK_CLIENT_RETEST_5.6.206.md). '
        'The broader [active-addon API review](ACTIVE_ADDON_API_REVIEW_2026-11-11.md) also records potential gameplay gaps outside the restored batch.']
    (ROOT / 'docs/testing/SIX_PACK_CURRENT_STATUS.md').write_text('\n'.join(summary) + '\n', encoding='utf-8')
    print(f'{count}/77 restored; {pending} pending; gameplay acceptance pending')

if __name__ == '__main__':
    main()
