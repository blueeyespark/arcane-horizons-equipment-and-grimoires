"""Check the storage workstation release against the verified 238 baseline."""
import hashlib,json,subprocess,zipfile,argparse
from pathlib import Path
from run_compatibility_profile import ROOT,source_hash

OUT=ROOT/'build/storage-polish-239'
def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def contents(a):
    p=Path(a['artifact']);assert hashlib.sha256(p.read_bytes()).hexdigest()==a['sha256']
    with zipfile.ZipFile(p) as z:
        assert z.testzip() is None
        return {n:z.read(n) for n in z.namelist() if not n.endswith('/') and '/gametest/' not in n}

def main():
    parser=argparse.ArgumentParser();parser.add_argument('--yay-only',action='store_true');args=parser.parse_args()
    old=read(OUT/'BASELINE_PRODUCT.json');new=read(OUT/'YAY_CANDIDATE.json' if args.yay_only else ROOT/'build/native-port-candidates.json')
    assert old['version']=='5.6.238-beta' and new['version']=='5.6.239-beta' and new['source_sha256']==source_hash()
    prefix='com/blueeyespark/schoolequipment/'
    changed_outers={'client/ArchiveSidePanels','client/BookArchiveScreen','client/WorkshopDockEvents','storage/ArchiveWorkspaceLayout','storage/BookVaults','storage/BookVaultMenu','storage/BookArchiveData','storage/BookWorkshopMenus','storage/ArchiveMenu','storage/WorkshopDockRoute','registry/ArchiveMenus','network/ArcaneHorizonsNetwork','network/RequestBookStoragePacket'}
    added_outers={'storage/BookVaults'}
    expected={prefix+n+'.class' for n in changed_outers}
    metadata={'META-INF/MANIFEST.MF','META-INF/mods.toml','pack.mcmeta','school_equipment_complements.mixins.json'}
    def outer(name):return name.removeprefix(prefix).removesuffix('.class').split('$')[0]
    javap=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/javap.exe'));rows=[]
    for family in (['modern'] if args.yay_only else ['modern','iron34']):
        before=contents(next(a for a in old['artifacts'] if a['family']==family));after=contents(next(a for a in new['artifacts'] if a['family']==family))
        assert not before.keys()-after.keys()
        actual_added=after.keys()-before.keys()
        assert {outer(n) for n in actual_added} <= added_outers
        assert all(n.startswith(prefix) and n.endswith('.class') for n in actual_added)
        changed={n for n in before.keys() & after.keys() if before[n]!=after[n]};assert expected<=changed
        debug=[]
        for name in sorted(changed-expected-metadata):
            if name.startswith(prefix) and name.endswith('.class') and outer(name) in changed_outers:continue
            assert name.endswith('.class'),'Unplanned resource change: '+name
            dumps=[]
            for label,entries in [('238',before),('239',after)]:
                p=OUT/'review'/family/label/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(entries[name])
                dumps.append(subprocess.run([str(javap),'-p','-c','-s','-constants',str(p)],capture_output=True,text=True,check=True).stdout)
            assert dumps[0]==dumps[1],'Unplanned instruction or descriptor change: '+name
            debug.append(dict(path=name,descriptors_and_instructions_sha256=hashlib.sha256(dumps[0].encode()).hexdigest()))
        config='school_equipment_complements.mixins.json'
        old_config=json.loads(before[config]);new_config=json.loads(after[config])
        assert new_config['client']==old_config['client']
        old_config.pop('client');new_config.pop('client');assert old_config==new_config
        resources=[n for n in before if n.startswith(('assets/','data/','coremods/'))]
        assert all(before[n]==after[n] for n in resources)
        rows.append(dict(family=family,changed=sorted(changed),added=sorted(actual_added),debug_only_checks=debug,
                         preserved_assets_data_and_coremods=len(resources)))
    result=dict(version=new['version'],source_sha256=source_hash(),families=rows,
        scope='Single storage terminal; receipt-bound exact legacy import; retired source sealed; public workstation routes embedded. Archive schema 5 reads 1 through 4; protocol 100. Assets, native recipe delegates and optional adapters preserved. Live visual/browser/full-pack acceptance pending.')
    (OUT/'RELEASE_SCOPE.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8');print(json.dumps(result,indent=2))

if __name__=='__main__':main()
