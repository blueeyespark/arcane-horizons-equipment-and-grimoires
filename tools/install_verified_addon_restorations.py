"""Install only the exact jar combination from a successful isolated client probe.

Dry-run by default. Preserves replaced jars and manifests; never touches saved worlds.
"""
from pathlib import Path
import argparse, hashlib, json, shutil, subprocess

ROOT = Path(__file__).resolve().parents[1]
BASE = Path(r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Instances')

def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()

def inventory(folder):
    return {p.name: sha(p) for p in folder.glob('*.jar') if p.name != 'ah-startup-observer.jar'}

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('packs', type=int, nargs='+', choices=range(1, 7))
    parser.add_argument('--apply', action='store_true')
    args = parser.parse_args()
    if args.apply:
        raise SystemExit('Patched-addon installation is retired. Distribute our shared product and use the guarded original-archive restoration tools.')
    if args.apply:
        proc = subprocess.run(['powershell', '-NoProfile', '-Command',
            "@(Get-Process '*CurseForge*' -ErrorAction SilentlyContinue).Count"], capture_output=True, text=True, check=True)
        assert proc.stdout.strip() == '0', 'Exit CurseForge before applying profile changes'
    prepared = []
    for n in args.packs:
        profile = BASE / ('magic play test' + (' ' + str(n) if n > 1 else ''))
        mods = profile / 'mods'
        manifest_path = profile / 'ARCANE_HORIZONS_TEST_PACK.json'
        manifest = json.loads(manifest_path.read_text())
        launcher = json.loads((profile / 'minecraftinstance.json').read_text(encoding='utf-8-sig'))
        assert launcher['baseModLoader']['forgeVersion'] == manifest['forge'], f'Pack {n}: launcher Forge assignment changed'
        assert not (mods / 'ah-startup-observer.jar').exists(), 'Probe-only observer must never be installed'
        current = inventory(mods)
        assert current == {r['name']: r['sha256'] for r in manifest['files']}, f'Pack {n}: installed inputs changed'
        plan = json.loads((ROOT / f'build/addon-backports/PACK{n}_OVERRIDES.json').read_text())
        wanted = dict(current)
        for r in plan:
            assert Path(r['name']).name == r['name'] and r['name'].endswith('.jar')
            wanted[r['name']] = sha(Path(r['source']))
        matches = []
        for path in (ROOT / 'build/production-client-probes').glob(f'pack-{n}-*/RESULT.json'):
            result = json.loads(path.read_text())
            if result['status'] == 'title_screen_confirmed' and (path.parent / 'CANDIDATE_OVERRIDES.json').exists():
                if inventory(path.parent / 'mods') == wanted:
                    matches.append((path, result))
        assert matches, f'Pack {n}: no successful probe matches the exact proposed archive hashes'
        path, result = max(matches, key=lambda item: item[0].stat().st_mtime)
        assert result['forge'] == manifest['forge'], 'Forge family mismatch'
        # Startup is necessary but insufficient for this two-mod bridge: require
        # the native transformed-code composition check for the same probe.
        registry = ROOT / 'build/addon-backports/CANDIDATES.json'
        bridge_rows = [r for r in json.loads(registry.read_text())
                       if 'cgm-knockback-argument' in r['modes']] if registry.exists() else []
        for bridge in bridge_rows:
            bridge_name = Path(bridge['candidate']).name
            if wanted.get(bridge_name) != bridge['candidate_sha256']:
                continue
            acceptance = json.loads((ROOT / 'build/addon-backports/KNOCKBACK_BRIDGE_ACCEPTANCE.json').read_text())
            assert acceptance['bridge_sha256'] == bridge['candidate_sha256'], 'Bridge acceptance belongs to different candidate bytes'
            assert acceptance['verifier_sha256'] == sha(ROOT / 'build/addon-backports/classes/VerifyKnockbackBridge.class'), 'Native verifier changed; regenerate bridge acceptance'
            checked = next((r for r in acceptance['packs'] if r['pack'] == n), None)
            assert checked and checked['status'] == 'startup_and_native_composition_passed', f'Pack {n}: native knockback composition is not verified'
            assert Path(checked['probe']).resolve() == path.resolve(), 'Bridge native check belongs to a different startup probe'
            exported = path.parent / '.mixin.out/class/net/minecraft/world/entity/LivingEntity.class'
            assert sha(exported) == checked['native_class_sha256'], 'Verified native output changed'
        changed = [r for r in plan if current.get(r['name']) != wanted[r['name']]]
        # A menu pass alone cannot certify lazy first-person fire mixins.
        fire_rows=[r for r in json.loads(registry.read_text()) if 'recolor-fire-compose' in r['modes']] if registry.exists() else []
        for fire in fire_rows:
            if wanted.get(Path(fire['candidate']).name)!=fire['candidate_sha256']:continue
            acceptance=json.loads((ROOT/'build/addon-backports/FIRE_COMPOSITION_ACCEPTANCE.json').read_text())
            assert acceptance['candidate_sha256']==fire['candidate_sha256']
            assert acceptance['verifier_sha256']==sha(ROOT/'build/addon-backports/classes/VerifyFireComposition.class')
            checked=next((r for r in acceptance['packs'] if r['pack']==n),None)
            assert checked and checked['status']=='startup_and_native_composition_passed',f'Pack {n}: fire composition pending'
            assert Path(checked['probe']).resolve()==path.resolve(),'Fire verification belongs to a different startup probe'
            assert (path.parent/'AH_NATIVE_CLASSES_LOADED.txt').exists(),'Lazy renderers not verified'
            for name,digest in checked['native_classes'].items():
                assert sha(path.parent/'.mixin.out/class'/name)==digest,'Verified renderer output changed'
        print(f'Pack {n}: {len(changed)} archive changes; exact-hash startup evidence {path.parent.name}', flush=True)
        prepared.append((n, profile, manifest_path, manifest, changed, wanted, path, result))
    for n, profile, manifest_path, manifest, changed, wanted, evidence, result in prepared:
        if not args.apply:
            continue
        backup = profile / 'arcane-horizons-pack-backups/addon-restoration-2026-11-11'
        backup.mkdir(parents=True, exist_ok=True)
        if not (backup / manifest_path.name).exists():
            shutil.copy2(manifest_path, backup / manifest_path.name)
        restorations = manifest.setdefault('compatibility_restorations', [])
        quarantine = manifest['crash_repair_quarantine']
        for r in changed:
            target = profile / 'mods' / r['name']
            if target.exists():
                saved = backup / (target.name + '.original')
                if saved.exists():
                    if sha(saved) != sha(target):
                        # Keep the first original and each later installed
                        # revision when improving a previously repaired addon.
                        saved = backup / (target.name + '.' + sha(target) + '.previous')
                if saved.exists():
                    assert sha(saved) == sha(target), 'Preserved revision hash mismatch'
                else:
                    shutil.copy2(target, saved)
            staged = target.with_name(target.name + '.restoring')
            shutil.copy2(r['source'], staged)
            assert sha(staged) == wanted[r['name']]
            staged.replace(target)
            prefix = ('legendary_spellbooks-' if r['name'].startswith('legendary_spellbooks-') else
                      'hazennstuff' if r['name'].startswith('hazennstuff') else None)
            restored = [q for q in quarantine if q['name'] == r['name'] or (prefix and q['name'].startswith(prefix))]
            quarantine[:] = [q for q in quarantine if q not in restored]
            restorations.append(dict(name=r['name'], sha256=wanted[r['name']], source=r['source'],
                restored_quarantine=restored, evidence=str(evidence), acceptance='startup verified; gameplay and multiplayer pending'))
        assert inventory(profile / 'mods') == wanted
        manifest['files'] = [dict(name=name, sha256=digest) for name, digest in sorted(wanted.items())]
        manifest['client_startup'] = dict(status=result['status'], forge=result['forge'], evidence=str(evidence),
            seconds=result['seconds'], scope='Exact archive hashes match isolated production client startup; no saved worlds or gameplay tested')
        manifest['full_pack_acceptance'] = 'pending in-world gameplay and multiplayer acceptance'
        staged = manifest_path.with_suffix('.restoring')
        staged.write_text(json.dumps(manifest, indent=2) + '\n', encoding='utf-8')
        staged.replace(manifest_path)
        print(f'Pack {n}: installed and manifest verified; {len(quarantine)} quarantined copies still pending repair', flush=True)

if __name__ == '__main__':
    main()
