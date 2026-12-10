"""Compile the FULL source against historical native APIs. A failing audit is not a supported build."""
from pathlib import Path
import argparse,json,os,re,subprocess,time
from run_compatibility_profile import source_hash,ROOT

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--iron',default='1.20.1-3.4.0')
    parser.add_argument('--forge',default='47.2.20')
    args=parser.parse_args()
    dest=ROOT/'build/historical-compile-audits'/(args.iron+'-'+str(time.time_ns()))
    dest.mkdir(parents=True)
    gradle=next((Path.home()/'.gradle/wrapper/dists/gradle-8.8-bin').glob('*/gradle-8.8/bin/gradle.bat'))
    java=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/java.exe'))
    before=source_hash()
    cmd=[str(gradle),'compileJava','-I',str(ROOT/'tools/historical_compile_audit.gradle'),
         '-Pforge_version='+args.forge,'-PironSpellsVersion='+args.iron,'-PincludeIronLib=false',
         '-PportableRuntime=true','-PincludeSpecs=false','-PincludeIcy=false','-PincludeEcho=false','-PincludeVoidManifest=false']
    with (dest/'gradle.log').open('w',encoding='utf-8') as log:
        result=subprocess.run(cmd,cwd=ROOT,env=dict(os.environ,JAVA_HOME=str(java.parent.parent)),stdout=log,stderr=subprocess.STDOUT)
    log=(dest/'gradle.log').read_text(encoding='utf-8',errors='replace')
    matches=list(re.finditer(r'(?m)^(.+?\.java):(\d+): error: (.+)$',log))
    diagnostics=[]
    for index,match in enumerate(matches):
        end=matches[index+1].start() if index+1<len(matches) else min(len(log),match.end()+2200)
        detail=log[match.end():end].split('\n\n',1)[0][:2200]
        path=Path(match.group(1))
        try:name=str(path.relative_to(ROOT))
        except ValueError:name=str(path)
        diagnostics.append(dict(source=name,line=int(match.group(2)),message=match.group(3),detail=detail))
    files={}
    for d in diagnostics:files[d['source']]=files.get(d['source'],0)+1
    product=[d for d in diagnostics if '/gametest/' not in d['source'].replace('\\','/')]
    report=dict(iron=args.iron,forge=args.forge,gradle_exit_code=result.returncode,
        full_source_compiled=result.returncode==0 and 'BUILD SUCCESSFUL' in log,
        source_unchanged=before==source_hash(),source_sha256=before,
        errors=len(diagnostics),affected_sources=len(files),errors_by_source=files,diagnostics=diagnostics,
        product_errors=len(product),product_affected_sources=len({d['source'] for d in product}),
        scope=__doc__,fixture=str(dest))
    (dest/'RESULT.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print(json.dumps({k:v for k,v in report.items() if k!='diagnostics'},indent=2))
    if not report['source_unchanged']:raise SystemExit('Source changed during audit')
    if result.returncode and not diagnostics:raise SystemExit('Audit failed without javac evidence; inspect Gradle log')
if __name__=='__main__':main()
