"""Verify exported native hook composition from successful isolated startup probes."""
from pathlib import Path
import hashlib
import json
import subprocess

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'build/addon-backports'
INSTALL = ROOT.parents[2].parent / 'Install'
JAVA = Path(r'C:/Users/YOUR_USERNAME/.gradle/jdks/eclipse_adoptium-17-amd64-windows/jdk-17.0.19+10/bin/java.exe')


def main():
    candidate = next(r for r in json.loads((OUT / 'CANDIDATES.json').read_text()) if 'cgm-knockback-argument' in r['modes'])
    name = Path(candidate['candidate']).name
    digest = candidate['candidate_sha256']
    assert hashlib.sha256(Path(candidate['candidate']).read_bytes()).hexdigest() == digest
    cp = ';'.join(map(str, [OUT / 'classes',
        INSTALL / 'libraries/org/ow2/asm/asm/9.7.1/asm-9.7.1.jar',
        INSTALL / 'libraries/org/ow2/asm/asm-tree/9.7.1/asm-tree-9.7.1.jar']))
    reports = []
    for pack in range(1, 7):
        matches = []
        for result_path in (ROOT / 'build/production-client-probes').glob(f'pack-{pack}-*/RESULT.json'):
            result = json.loads(result_path.read_text())
            exported = result_path.parent / '.mixin.out/class/net/minecraft/world/entity/LivingEntity.class'
            archive = result_path.parent / 'mods' / name
            if result.get('status') != 'title_screen_confirmed' or not exported.exists() or not archive.exists():
                continue
            if hashlib.sha256(archive.read_bytes()).hexdigest() == digest:
                matches.append((result_path, result, exported))
        if not matches:
            reports.append({'pack': pack, 'status': 'pending', 'gameplay': 'pending'})
            continue
        path, result, exported = max(matches, key=lambda m: m[0].stat().st_mtime)
        mode = 'original' if pack == 6 else 'cooperative'
        console = (path.parent / 'console.log').read_text(errors='replace')
        marker = f'AH_CGM_KNOCKBACK_BRIDGE mode={mode}'
        assert marker in console, f'Pack {pack}: expected bridge selection marker is absent'
        check = subprocess.run([str(JAVA), '-cp', cp, 'VerifyKnockbackBridge', str(exported), mode],
                               capture_output=True, text=True)
        reports.append({'pack': pack, 'mode': mode,
            'status': 'startup_and_native_composition_passed' if check.returncode == 0 else 'native_composition_failed',
            'probe': str(path), 'forge': result['forge'], 'seconds': result['seconds'],
            'native_class_sha256': hashlib.sha256(exported.read_bytes()).hexdigest(),
            'verifier_output': (check.stdout + check.stderr).strip(), 'gameplay': 'pending', 'multiplayer': 'pending'})
        print(f"Pack {pack}: {reports[-1]['status']}", flush=True)
    verifier = OUT / 'classes/VerifyKnockbackBridge.class'
    report = {'bridge_sha256': digest, 'verifier_sha256': hashlib.sha256(verifier.read_bytes()).hexdigest(),
              'scope': 'Local candidate bridge startup and native transformed-code checks; full inventory verification belongs to the installer. Gameplay and multiplayer remain pending.', 'packs': reports}
    (OUT / 'KNOCKBACK_BRIDGE_ACCEPTANCE.json').write_text(json.dumps(report, indent=2) + '\n')
    if any(r['status'] == 'native_composition_failed' for r in reports):
        raise SystemExit(1)


if __name__ == '__main__':
    main()
