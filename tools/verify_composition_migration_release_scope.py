"""Prove the migration retained all earlier own gameplay classes and resources."""
from pathlib import Path
import hashlib,json,zipfile
from run_compatibility_profile import ROOT,source_hash

OUT=ROOT/'build/shared-composition-addons'
def read(p):return json.loads(p.read_text())
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()

def main():
    old=read(OUT/'BASELINE_PRODUCT.json');new=read(ROOT/'build/native-port-candidates.json');assert new['source_sha256']==source_hash()
    assert old['version']=='5.6.220-dev' and old['version']!=new['version']
    script='coremods/arcane_horizons_remaining_addons.js';reports=[]
    for family in ['modern','iron34']:
        a=next(r for r in old['artifacts'] if r['family']==family);b=next(r for r in new['artifacts'] if r['family']==family)
        assert sha(Path(a['artifact']))==a['sha256'] and sha(Path(b['artifact']))==b['sha256']
        with zipfile.ZipFile(a['artifact']) as before,zipfile.ZipFile(b['artifact']) as after:
            contents=lambda z:{n:z.read(n) for n in z.namelist() if not n.endswith('/') and '/gametest/' not in n}
            left=contents(before);right=contents(after);removed=sorted(left.keys()-right.keys());added=sorted(right.keys()-left.keys())
            assert not removed and added==sorted([script,'com/blueeyespark/schoolequipment/compat/SharedAddonBootstrap.class']),(family,removed,added)
            classes=[n for n in left if n.endswith('.class')];assert all(left[n]==right[n] for n in classes),'Earlier compiled gameplay code changed'
            resources=[n for n in left if n.startswith(('assets/','data/'))];assert all(left[n]==right[n] for n in resources),'Earlier assets/data changed'
            changed=sorted(n for n in left if left[n]!=right[n])
            assert set(changed)<={'META-INF/MANIFEST.MF','META-INF/mods.toml','META-INF/coremods.json','school_equipment_complements.mixins.json','pack.mcmeta'},changed
            oldmap=json.loads(left['META-INF/coremods.json']);newmap=json.loads(right['META-INF/coremods.json'])
            assert {k:v for k,v in newmap.items() if k!='arcane_horizons_remaining_addons'}==oldmap and newmap['arcane_horizons_remaining_addons']==script
            assert right[script]==(ROOT/'src/main/resources'/script).read_bytes()
            oldmix=json.loads(left['school_equipment_complements.mixins.json']);newmix=json.loads(right['school_equipment_complements.mixins.json']);assert newmix.pop('plugin')=='com.blueeyespark.schoolequipment.compat.SharedAddonBootstrap' and newmix==oldmix
            reports.append(dict(family=family,unchanged_non_test_classes=len(classes),unchanged_assets_and_data=len(resources),added=added,changed_release_metadata=changed))
    result=dict(previous_version=old['version'],version=new['version'],source_sha256=source_hash(),families=reports,
        earlier_gameplay_classes_and_resources_preserved=True,scope='Exact own archive delta; not startup/gameplay certification.')
    (OUT/'RELEASE_SCOPE.json').write_text(json.dumps(result,indent=2)+'\n');print(json.dumps(result,indent=2))

if __name__=='__main__':main()
