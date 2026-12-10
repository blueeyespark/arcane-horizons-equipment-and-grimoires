"""Check exact candidate ResourceLocation references against real Minecraft/Java classes."""
from pathlib import Path
import argparse,json,zipfile
from audit_six_pack_addon_linkage import ROOT,native_types,inspect_addon,class_shape

OUT=ROOT/'build/addon-discovery-2026-11-16'
MC=Path('C:/Users/YOUR_USERNAME/curseforge/minecraft/Install/libraries/net/minecraft/client/1.20.1-20230612.114412/client-1.20.1-20230612.114412-srg.jar')

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--candidates',default='DEEP_CONTENT_CANDIDATES.json')
    parser.add_argument('--report',default='DEEP_MINECRAFT_HELPER_REVIEW.json');args=parser.parse_args()
    assert Path(args.candidates).name==args.candidates and Path(args.report).name==args.report
    native=native_types(MC,prefix='net/minecraft/resources/')
    jdk=Path('C:/Users/YOUR_USERNAME/.gradle/jdks/eclipse_adoptium-17-amd64-windows/jdk-17.0.19+10')
    with zipfile.ZipFile(jdk/'jmods/java.base.jmod') as base:
        pending=['java/lang/Object','java/lang/Comparable']
        while pending:
            name=pending.pop()
            if name in native:continue
            shape=class_shape(base.read('classes/'+name+'.class'));native[name]=shape
            pending.extend(p for p in shape['parents'] if p.startswith('java/') and p not in native)
    rows=[dict(slug=r['slug'],**inspect_addon(OUT/'staged'/r['slug']/r['file'],native,prefix='net/minecraft/resources/'))
        for r in json.loads((OUT/args.candidates).read_text()) if 'error' not in r]
    (OUT/args.report).write_text(json.dumps(dict(scope=__doc__,candidates=rows,runtime_verified=False),indent=2)+'\n')
    print(json.dumps([dict(slug=r['slug'],findings=len(r['review_findings']),parse_errors=r['parse_errors']) for r in rows]))

if __name__=='__main__':main()
