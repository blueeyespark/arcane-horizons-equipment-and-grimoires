"""Compare all six installed product archives; reject feature/resource divergence."""
from pathlib import Path
import hashlib,json,tomllib,zipfile
from build_iron_addon_knowledge import ROOT,EXPECTED_DIFFERENCES,product_parity

def main():
    base=ROOT.parents[2];rows=[];contents=[];identities=[]
    for pack in range(1,7):
        profile=base/('magic play test'+(' '+str(pack) if pack>1 else ''))
        paths=list((profile/'mods').glob('arcane_horizons_equipment_and_grimoires-*.jar'))
        assert len(paths)==1,(pack,'Expected one product archive')
        path=paths[0]
        with zipfile.ZipFile(path) as jar:
            meta=tomllib.loads(jar.read('META-INF/mods.toml').decode('utf-8'))
            identity=[(m['modId'],m['version'],m['displayName']) for m in meta['mods']]
            assert len(identity)==1 and identity[0][0]=='school_equipment_complements'
            content={n:hashlib.sha256(jar.read(n)).hexdigest() for n in jar.namelist()
                if not n.endswith('/') and '/gametest/' not in n}
        rows.append(dict(pack=pack,archive=str(path),sha256=hashlib.sha256(path.read_bytes()).hexdigest(),identity=identity))
        contents.append(content);identities.append(identity)
    assert all(identity==identities[0] for identity in identities),'Installed product identities differ'
    for family in [range(4),range(4,6)]:
        assert len({rows[i]['sha256'] for i in family})==1,'Installed same-family archives differ'
    common=contents[0];differences=set()
    for content in contents[1:]:
        assert content.keys()==common.keys(),'Installed non-test files differ'
        differences.update(n for n in common if common[n]!=content[n])
    assert differences<=EXPECTED_DIFFERENCES,sorted(differences-EXPECTED_DIFFERENCES)
    resources=[n for n in common if n.startswith(('assets/','data/'))]
    assert not any(n in differences for n in resources),'Installed resources diverged'
    candidate=product_parity()
    report=dict(installed=rows,installed_identical_non_test_files=len(common)-len(differences),
        installed_identical_resource_files=len(resources),installed_native_family_differences=sorted(differences),
        candidate=candidate,unexpected_differences=[],
        scope='Archive identity and byte parity only; not full compatibility or a universal-jar claim.')
    out=ROOT/'build/disabled-compatibility-status';out.mkdir(parents=True,exist_ok=True)
    (out/'ONE_PRODUCT_PARITY.json').write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(dict(installed_version=identities[0][0][1],candidate_version=candidate['version'],
        installed_identical_files=report['installed_identical_non_test_files'],
        installed_identical_resources=len(resources),candidate_identical_files=candidate['identical_non_test_files'],
        unexpected_differences=0)))

if __name__=='__main__':main()
