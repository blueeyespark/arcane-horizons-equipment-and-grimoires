"""Index every published Forge 1.20.1 build against native/content declared ranges.

Metadata admission is not runtime compatibility certification.
"""
from pathlib import Path
import json,urllib.request,xml.etree.ElementTree as ET
from check_pack_versions import maven_probe

ROOT=Path(__file__).resolve().parents[1];OUT=ROOT/'build/addon-discovery-2026-11-16'
URL='https://maven.minecraftforge.net/net/minecraftforge/forge/maven-metadata.xml'

def main():
    request=urllib.request.Request(URL,headers={'User-Agent':'ArcaneHorizons-LocalCompatibilityResearch/1.0'})
    with urllib.request.urlopen(request,timeout=60) as response:data=response.read()
    (OUT/'FORGE_MAVEN_METADATA.xml').write_bytes(data)
    versions=sorted({n.text[len('1.20.1-'):] for n in ET.fromstring(data).findall('./versioning/versions/version')
        if n.text and n.text.startswith('1.20.1-47.')},key=lambda s:tuple(map(int,s.split('.'))))
    assert versions
    fixtures=json.loads((ROOT/'build/six-pack-native-port-progress.json').read_text())['native_fixture_results']
    ranges={}
    for row in fixtures:
        for native in row['native_preflight']['archives']:
            if native['mod']!='irons_spellbooks':continue
            for d in native['dependencies']:
                if d['modId']=='forge':ranges['Iron '+native['version']]=d['versionRange']
    for row in json.loads((OUT/'CONTENT_REFRESH_CANDIDATES.json').read_text()):
        for deps in row.get('dependencies',{}).values():
            for d in deps:
                if d['modId']=='forge':ranges[row['slug']]=d['versionRange']
    keys=list(ranges);pairs=[(ranges[k],v) for k in keys for v in versions];answers=maven_probe(pairs)
    admitted={k:[v for v,answer in zip(versions,answers[i*len(versions):(i+1)*len(versions)]) if answer=='true'] for i,k in enumerate(keys)}
    report=dict(source=URL,forge_1201_builds=versions,published_build_count=len(versions),declared_forge_ranges=ranges,
        declared_admitted_builds=admitted,actual_fixture_combinations=[dict(pack=r['pack'],forge=r['forge'],iron=r['iron'],passed=r['passed']) for r in fixtures],
        every_published_build_runtime_tested=False,
        scope='Every Forge 1.20.1 version in the fetched official Maven index. Maven range checks cover native Iron and selected content releases only; addon APIs, other dependencies and full runtime behavior remain separate checks.')
    (OUT/'FORGE_1201_CONTENT_COVERAGE.json').write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(dict(published_forge_1201_builds=len(versions),oldest=versions[0],newest=versions[-1],range_checks=len(pairs),every_build_runtime_tested=False)))

if __name__=='__main__':main()
