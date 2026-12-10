"""Distinguish retained constant-pool warnings from actual instruction references; no runtime certification."""
from pathlib import Path
import hashlib,json,subprocess
from audit_six_pack_addon_linkage import ROOT

BASE=ROOT.parents[2];INSTALL=BASE.parent/'Install/libraries'
OUT=ROOT/'build/current-compatibility-review';JAVA=Path('C:/Users/YOUR_USERNAME/.gradle/jdks/eclipse_adoptium-17-amd64-windows/jdk-17.0.19+10/bin')

def main():
    OUT.mkdir(parents=True,exist_ok=True)
    cp=';'.join(str(p) for p in [OUT/'classes',INSTALL/'org/ow2/asm/asm/9.7.1/asm-9.7.1.jar',
        INSTALL/'org/ow2/asm/asm-tree/9.7.1/asm-tree-9.7.1.jar',INSTALL/'com/google/code/gson/gson/2.10/gson-2.10.jar'])
    subprocess.run([str(JAVA/'javac.exe'),'-proc:none','-cp',cp,'-d',str(OUT/'classes'),str(ROOT/'tools/compatibility/InstructionReferences.java')],check=True)
    cache={};profiles=[]
    for n in range(1,7):
        profile='magic play test'+(' '+str(n) if n>1 else '')
        audit=json.loads((ROOT/'build/six-pack-addon-linkage'/(profile.replace(' ','_')+'.json')).read_text())
        reviews=[]
        for addon in audit['addons']:
            if not addon['review_findings'] and not addon['parse_errors']:continue
            path=BASE/profile/'mods'/addon['jar']
            with path.open('rb') as stream:digest=hashlib.file_digest(stream,'sha256').hexdigest()
            assert digest==addon['sha256'],'Addon changed after census'
            if digest not in cache:
                dump=OUT/(digest+'.json')
                subprocess.run([str(JAVA/'java.exe'),'-cp',cp,'InstructionReferences',str(path),str(dump)],check=True)
                cache[digest]=json.loads(dump.read_text())
            instructions=cache[digest];findings=[]
            for finding in addon['review_findings']:
                kinds={'missing_native_method':'method','missing_native_field':'field','missing_native_class':'type'}
                matches=[r for r in instructions if r['source']==finding['source'] and r['kind']==kinds[finding['kind']]
                    and r['owner']==finding['owner'] and (r['kind']=='type' or (r['name']==finding['name'] and r['descriptor']==finding['descriptor']))]
                findings.append(dict(**finding,instruction_sites=matches,
                    classification='instruction_reference_requires_review' if matches else 'constant_pool_or_descriptor_only_requires_review'))
            reviews.append(dict(archive=addon['jar'],sha256=digest,findings=findings,parse_errors=addon['parse_errors']))
        profiles.append(dict(pack=n,forge=audit['forge'],iron=audit['iron'],archives=reviews))
    (OUT/'INSTRUCTION_TRIAGE.json').write_text(json.dumps(dict(profiles=profiles,
        scope='Actual instructions, bootstrap handles and parent classes versus conservative constant-pool findings. Descriptor-only links, optional paths, runtime transformers and gameplay require separate review.',runtime_certified=False),indent=2)+'\n')
    for p in profiles:
        findings=[r for a in p['archives'] for r in a['findings']]
        print(json.dumps(dict(pack=p['pack'],archives=len(p['archives']),findings=len(findings),
            actual_instruction_findings=sum(bool(r['instruction_sites']) for r in findings))),flush=True)

if __name__=='__main__':main()
