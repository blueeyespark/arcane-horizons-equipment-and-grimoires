"""Inventory actual six-pack addon versions; metadata is not a compatibility certificate."""
from pathlib import Path
import json
import tomllib
import zipfile

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT.parents[2]


def collect(base=BASE):
    providers = {}
    errors = []
    for pack in range(1, 7):
        profile = base / ('magic play test' + (f' {pack}' if pack > 1 else ''))
        manifest_path = profile / 'ARCANE_HORIZONS_TEST_PACK.json'
        manifest = json.loads(manifest_path.read_text(encoding='utf-8-sig')) if manifest_path.exists() else {}
        pending = {entry['name'] for entry in manifest.get('crash_repair_quarantine', [])}
        groups = [('active', profile / 'mods', '*.jar'),
                  ('quarantined', profile / 'arcane-horizons-pack-backups/client-crash-repair-2026-11-10', '*.disabled')]
        for state, folder, pattern in groups:
            for archive in sorted(folder.glob(pattern)):
                observation_state = state
                if state == 'quarantined' and archive.name.removesuffix('.disabled') not in pending:
                    observation_state = 'preserved_original'
                try:
                    with zipfile.ZipFile(archive) as jar:
                        if 'META-INF/mods.toml' not in jar.namelist():
                            continue
                        metadata = tomllib.loads(jar.read('META-INF/mods.toml').decode('utf-8-sig'))
                        dependencies = metadata.get('dependencies', {})
                        for mod in metadata.get('mods', []):
                            mod_id = mod['modId']
                            requires = dependencies.get(mod_id, [])
                            iron = [d for d in requires if d.get('modId') == 'irons_spellbooks']
                            if not iron and mod_id != 'irons_spellbooks':
                                continue
                            row = providers.setdefault(mod_id, {'name': mod.get('displayName', mod_id), 'observations': []})
                            row['observations'].append({
                                'pack': pack, 'state': observation_state, 'archive': archive.name,
                                'declared_version': mod.get('version', 'unknown'),
                                'iron_requirements': iron,
                                'forge_requirements': [d for d in requires if d.get('modId') == 'forge'],
                                'runtime_verified_by_this_report': False,
                            })
                except (OSError, ValueError, KeyError, zipfile.BadZipFile) as error:
                    errors.append({'archive': str(archive), 'error': str(error)})
    return {'scope': 'Top-level Forge metadata declaring Iron dependencies; indirect integrations and nested jars need separate review.',
            'providers': dict(sorted(providers.items())), 'errors': errors}


def main():
    report = collect()
    output = ROOT / 'build/addon-backports/ADDON_VERSION_MATRIX.json'
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    lines = ['# Iron addon release matrix', '',
             'Generated from actual jars in all six profiles and preserved crash quarantines. '
             'Declared ranges are author metadata, not proof of runtime support. '
             'Different releases must retain separate startup and gameplay evidence. '
             'Preserved originals remain backups after restoration; only manifest-listed quarantines count as pending.', '',
             '| Mod | Distinct archive releases | Active packs | Pending quarantined packs | Preserved original packs |',
             '|---|---:|---|---|---|']
    for mod_id, row in report['providers'].items():
        observations = row['observations']
        releases = {o['archive'].removesuffix('.disabled') for o in observations}
        packs = lambda state: ', '.join(map(str, sorted({o['pack'] for o in observations if o['state'] == state}))) or '—'
        lines.append(f"| {mod_id} | {len(releases)} | {packs('active')} | {packs('quarantined')} | {packs('preserved_original')} |")
    lines += ['', f"Metadata read errors: {len(report['errors'])}. See the JSON report for declared dependency ranges and source archives."]
    (ROOT / 'docs/testing/IRON_ADDON_VERSION_MATRIX.md').write_text('\n'.join(lines) + '\n', encoding='utf-8')
    print(f"Inventoried {len(report['providers'])} Iron providers; {len(report['errors'])} metadata errors")


if __name__ == '__main__':
    main()
