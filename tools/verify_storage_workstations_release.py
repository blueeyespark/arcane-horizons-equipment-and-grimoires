"""Check the storage workstation release against the verified 227 baseline."""
import hashlib,json,subprocess,zipfile
from pathlib import Path
from run_compatibility_profile import ROOT,source_hash

OUT=ROOT/'build/storage-workstations-228'
def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def contents(a):
    p=Path(a['artifact']);assert hashlib.sha256(p.read_bytes()).hexdigest()==a['sha256']
    with zipfile.ZipFile(p) as z:
        assert z.testzip() is None
        return {n:z.read(n) for n in z.namelist() if not n.endswith('/') and '/gametest/' not in n}

def main():
    old=read(OUT/'BASELINE_PRODUCT.json');new=read(ROOT/'build/native-port-candidates.json')
    assert old['version']=='5.6.227-dev' and new['version']=='5.6.228-dev' and new['source_sha256']==source_hash()
    prefix='com/blueeyespark/schoolequipment/'
    changed_outers={'storage/BookFurnaces','storage/ArchiveGrinding','storage/ArchiveMenu','storage/BookWorkshopMenus','storage/TerminalPanelLayout','client/ArchiveSidePanels','client/BookArchiveScreen','client/WorkshopDockEvents','client/ArchiveClientSetup','registry/ArchiveMenus','research/IndexFeature','network/ArcaneHorizonsNetwork'}
    added_outers={'storage/BookExperience','storage/BookStation','storage/BookEnchantmentMenu','storage/BookCartographyTableMenu','storage/BookLoomMenu','storage/BookWorkshopProcesses','storage/BookProcessMenus','storage/BookProcessMenu','client/BookProcessScreen'}
    expected={prefix+n+'.class' for n in changed_outers}
    metadata={'META-INF/MANIFEST.MF','META-INF/mods.toml','pack.mcmeta'}
    def outer(name):return name.removeprefix(prefix).removesuffix('.class').split('$')[0]
    javap=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/javap.exe'));rows=[]
    for family in ['modern','iron34']:
        before=contents(next(a for a in old['artifacts'] if a['family']==family));after=contents(next(a for a in new['artifacts'] if a['family']==family))
        assert not before.keys()-after.keys()
        actual_added=after.keys()-before.keys()
        assert {outer(n) for n in actual_added} == added_outers
        assert all(n.startswith(prefix) and n.endswith('.class') for n in actual_added)
        changed={n for n in before if before[n]!=after[n]};assert expected<=changed
        debug=[]
        for name in sorted(changed-expected-metadata):
            if name.startswith(prefix) and name.endswith('.class') and outer(name) in changed_outers:continue
            assert name.endswith('.class'),'Unplanned resource change: '+name
            dumps=[]
            for label,entries in [('227',before),('228',after)]:
                p=OUT/'review'/family/label/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(entries[name])
                dumps.append(subprocess.run([str(javap),'-p','-c','-s','-constants',str(p)],capture_output=True,text=True,check=True).stdout)
            assert dumps[0]==dumps[1],'Unplanned instruction or descriptor change: '+name
            debug.append(dict(path=name,descriptors_and_instructions_sha256=hashlib.sha256(dumps[0].encode()).hexdigest()))
        resources=[n for n in before if n.startswith(('assets/','data/','coremods/'))]
        assert all(before[n]==after[n] for n in resources)
        rows.append(dict(family=family,changed=sorted(changed),added=sorted(actual_added),debug_only_checks=debug,
                         preserved_assets_data_and_coremods=len(resources)))
    result=dict(version=new['version'],source_sha256=source_hash(),families=rows,
        scope='Only intended new native workstations, owner-isolated persistent processes, paged workstation tabs, unlock, registry and protocol changes; other production instructions preserved. Live UI/gameplay/multiplayer pending.')
    (OUT/'RELEASE_SCOPE.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8');print(json.dumps(result,indent=2))

if __name__=='__main__':main()
