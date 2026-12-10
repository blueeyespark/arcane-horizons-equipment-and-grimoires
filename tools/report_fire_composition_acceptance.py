"""Require real native renderer composition after successful isolated startup."""
from pathlib import Path
import hashlib,json,subprocess
from run_compatibility_profile import ROOT

def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()

def main():
    out=ROOT/'build/addon-backports'
    candidate=next(r for r in json.loads((out/'CANDIDATES.json').read_text()) if 'recolor-fire-compose' in r['modes'])
    source=Path(candidate['candidate']);assert sha(source)==candidate['candidate_sha256']
    verifier=out/'classes/VerifyFireComposition.class'
    java=Path(r'C:/Users/YOUR_USERNAME/.gradle/jdks/eclipse_adoptium-17-amd64-windows/jdk-17.0.19+10/bin/java.exe')
    install=ROOT.parents[2].parent/'Install/libraries/org/ow2/asm'
    cp=';'.join(map(str,[out/'classes',install/'asm/9.7.1/asm-9.7.1.jar',install/'asm-tree/9.7.1/asm-tree-9.7.1.jar']))
    rows=[]
    for pack in [1,2]:
        matches=[]
        for result in (ROOT/'build/production-client-probes').glob(f'pack-{pack}-*/RESULT.json'):
            data=json.loads(result.read_text());probe=result.parent
            if data.get('status')!='title_screen_confirmed' or not (probe/'AH_NATIVE_CLASSES_LOADED.txt').exists():continue
            frozen=probe/'INPUT_HASHES.json'
            if not frozen.exists():continue
            hashes=json.loads(frozen.read_text())['archives']
            archive=probe/'mods'/source.name
            if hashes.get(source.name)!=candidate['candidate_sha256'] or not archive.is_file() or sha(archive)!=candidate['candidate_sha256']:continue
            if not hashes.get('protego_diabolica-4.0.jar'):continue
            if any(not (probe/'mods'/name).is_file() or sha(probe/'mods'/name)!=digest for name,digest in hashes.items()):continue
            matches.append(result)
        if not matches:
            rows.append(dict(pack=pack,status='pending'));continue
        result=max(matches,key=lambda p:p.stat().st_mtime);root=result.parent/'.mixin.out/class'
        check=subprocess.run([str(java),'-cp',cp,'VerifyFireComposition',str(root)],capture_output=True,text=True)
        if check.returncode:raise RuntimeError(check.stdout+check.stderr)
        classes={name:sha(root/name) for name in ['net/minecraft/client/renderer/entity/EntityRenderDispatcher.class','net/minecraft/client/renderer/ScreenEffectRenderer.class']}
        rows.append(dict(pack=pack,status='startup_and_native_composition_passed',probe=str(result),native_classes=classes,checks=check.stdout.strip(),gameplay='pending'))
        print('Pack',pack,check.stdout.strip(),flush=True)
    report=dict(candidate_sha256=candidate['candidate_sha256'],verifier_sha256=sha(verifier),packs=rows,
                scope='Actual composed renderer linkage and fallback bytecode; no visual gameplay certification.')
    (out/'FIRE_COMPOSITION_ACCEPTANCE.json').write_text(json.dumps(report,indent=2)+'\n')

if __name__=='__main__':main()
