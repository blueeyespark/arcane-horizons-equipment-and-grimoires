"""Read-only audit of Index navigation, deep screens and server packet ownership."""
from pathlib import Path
import re,json
ROOT=Path(__file__).resolve().parents[1]
BASE=ROOT/'src/main/java/com/blueeyespark/schoolequipment'
catalog=(BASE/'research/IndexFeature.java').read_text()
features=re.findall(r'^   ([A-Z_]+)\("',catalog,re.M)
assert len(features)==38 and len(features)<63
labels=(BASE/'client/GrimoireIndexNavigation.java').read_text().split('LABELS={',1)[1].split('};',1)[0]
assert len(re.findall(r'"[^"]+"',labels))==27
exempt={'ResearchToolsScreen','GrimoireReadingScreen','IndexMilestoneScreen','IndexFeatureUnlockScreen'}
screens=[]
for path in (BASE/'client').glob('*Screen.java'):
    text=path.read_text()
    if not re.search(r'extends (?:GrimoireBookScreen|CompactBookScreen)\b',text) or 'abstract class ' in text or path.stem in exempt:continue
    assert 'case "'+path.stem+'"' in catalog, 'Unmapped deep screen: '+path.stem
    assert 'unlockParent()' in text, 'Missing explicit parent/book route: '+path.stem
    screens.append(path.stem)
network=(BASE/'network/ArcaneHorizonsNetwork.java').read_text()
registered=re.findall(r'registerMessage\(\d+,\s*(\w+)\.class',network)
base={'CycleGrimoirePagePacket','BindGrimoireBookPacket','SetGrimoireSchoolPacket','ToggleGrimoireSpellPacket','ReorderGrimoireSpellPacket','UpgradeGrimoireSpellPacket','RequestGrimoireSnapshotPacket','RefundGrimoireSpellPacket','FavouriteGrimoireSpellPacket','CycleNativeSpellPacket','ManageLoadoutProfilePacket','IndexFeatureRequestPacket'}
protected=[]
for name in registered:
    text=(BASE/'network'/(name+'.java')).read_text()
    if '.getSender(' not in text or name in base:continue
    assert 'case "'+name+'"' in catalog, 'Unmapped server feature intent: '+name
    assert 'IndexPacketGate.wrap('+name+'.class' in network, 'Unwrapped server feature handler: '+name
    protected.append(name)
result={'features':features,'sidebar_entries':27,'deep_screens':screens,'protected_packet_classes':protected,'base_or_diagnostic_screen_exemptions':sorted(exempt),'new_unlock_intent':'IndexFeatureRequestPacket validates Index, live book access, owner, revision, prerequisite and selected payment itself'}
(ROOT/'build/index-unlock-audit.json').write_text(json.dumps(result,indent=2)+'\n')
print('PASS: 27 sidebar entries,',len(features),'feature rules,',len(screens),'deep screens,',len(protected),'protected packet classes')
