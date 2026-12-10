"""Check the Insight/page release against the verified 224 baseline."""
import hashlib,json,subprocess,zipfile
from pathlib import Path
from run_compatibility_profile import ROOT,source_hash

OUT=ROOT/'build/insight-pages-225'
def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def contents(a):
    p=Path(a['artifact']);assert hashlib.sha256(p.read_bytes()).hexdigest()==a['sha256']
    with zipfile.ZipFile(p) as z:
        assert z.testzip() is None
        return {n:z.read(n) for n in z.namelist() if not n.endswith('/') and '/gametest/' not in n}

def main():
    old=read(OUT/'BASELINE_PRODUCT.json');new=read(ROOT/'build/native-port-candidates.json')
    assert old['version']=='5.6.224-dev' and new['version']=='5.6.225-dev' and new['source_sha256']==source_hash()
    prefix='com/blueeyespark/schoolequipment/'
    expected={prefix+n+'.class' for n in ['grimoire/GrimoireData','item/ArcaneInsightCrystalItem',
        'network/RefundGrimoireSpellPacket','client/MasterGrimoireScreen','client/BookStorageScreen',
        'client/ArchiveCapacityScreen','storage/BookUnlockRules','client/IndexFeatureUnlockScreen',
        'client/ArtifactRestorationScreen','client/TradeJournalScreen','client/BarterPlanningScreen']}
    metadata={'META-INF/MANIFEST.MF','META-INF/mods.toml','pack.mcmeta'}
    added={prefix+n+'.class' for n in ['grimoire/InsightAmounts','client/BookModalLayers']}
    javap=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/javap.exe'));rows=[]
    for family in ['modern','iron34']:
        before=contents(next(a for a in old['artifacts'] if a['family']==family));after=contents(next(a for a in new['artifacts'] if a['family']==family))
        assert not before.keys()-after.keys() and after.keys()-before.keys()==added
        changed={n for n in before if before[n]!=after[n]};assert expected<=changed
        debug=[]
        for name in sorted(changed-expected-metadata):
            assert name.endswith('.class'),'Unplanned resource change: '+name
            dumps=[]
            for label,entries in [('224',before),('225',after)]:
                p=OUT/'review'/family/label/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(entries[name])
                dumps.append(subprocess.run([str(javap),'-p','-c','-s','-constants',str(p)],capture_output=True,text=True,check=True).stdout)
            assert dumps[0]==dumps[1],'Unplanned instruction or descriptor change: '+name
            debug.append(dict(path=name,descriptors_and_instructions_sha256=hashlib.sha256(dumps[0].encode()).hexdigest()))
        resources=[n for n in before if n.startswith(('assets/','data/','coremods/'))]
        assert all(before[n]==after[n] for n in resources)
        rows.append(dict(family=family,changed=sorted(changed),added=sorted(added),debug_only_checks=debug,
                         preserved_assets_data_and_coremods=len(resources)))
    result=dict(version=new['version'],source_sha256=source_hash(),families=rows,
        scope='Only intended Insight transaction, display and book-modal navigation changes; other production instructions preserved. Live UI/gameplay/multiplayer pending.')
    (OUT/'RELEASE_SCOPE.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8');print(json.dumps(result,indent=2))

if __name__=='__main__':main()
