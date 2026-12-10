"""Enforce compact-book migrations without disguising remaining wide editors as exceptions."""
from pathlib import Path
import json,re

ROOT=Path(__file__).resolve().parents[1]
CLIENT=ROOT/'src/main/java/com/blueeyespark/schoolequipment/client'
policy=json.loads((ROOT/'docs/research/book_visual_migration.json').read_text())
storage={'BookArchiveScreen','GrimoireVaultScreen','BookStorageScreen','ArchiveCapacityScreen','BookProcessScreen'}
abstract={'GrimoireBookScreen','CompactBookScreen'}
compact=[];pending=[];controls=0
for path in sorted(CLIENT.glob('*Screen.java')):
    text=path.read_text(encoding='utf-8')
    match=re.search(r'class\s+\w+\s+extends\s+(\w+)',text)
    if not match or path.stem in abstract|storage:continue
    if path.stem=='MasterGrimoireScreen':
        assert 'GrimoirePageStyle.codexFrame(' in text, 'Archive no longer uses the shared book frame'
        continue
    if path.stem=='CompactGrimoireIndexScreen':
        assert 'BookViewport.codex(' in text and 'GrimoirePageStyle.codexFrame(' in text
        compact.append(path.stem);continue
    if match.group(1)=='CompactBookScreen':
        assert 'bookFrame(' in text, 'Compact page lacks shared facing leaves: '+path.stem
        assert 'GrimoirePageStyle.frame(' not in text, 'Compact page silently reintroduces a wide frame: '+path.stem
        assert 'pageViewport(' not in text, 'Compact page overrides the Archive scale: '+path.stem
        for match in re.finditer(r'book(?:Button|Tab)\("[^"]*",(\d+),(\d+),(\d+),',text):
            x,y,width=map(int,match.groups())
            assert (17<=x and x+width<=185 or 211<=x and x+width<=379) and 45<=y and y+19<=274, 'Control crosses a leaf or book edge: '+path.stem
            controls+=1
        compact.append(path.stem)
    else:pending.append(path.stem)
assert set(pending)==set(policy['pending_book_screens']), 'Book migration list drifted: new wide pages must be redesigned, and converted pages must leave the pending list'
core=(ROOT/'src/main/java/com/blueeyespark/schoolequipment/research/CompactCoreSections.java').read_text()
rebuilt={int(n) for n in re.findall(r'destination==(\d+)',core)}
assert set(policy['master_legacy_index_sections_pending'])==set(range(1,9))-rebuilt, 'Original Index route inventory disagrees with converted routing'
master=(CLIENT/'MasterGrimoireScreen.java').read_text()
for destination,screen in [(0,'CompactGrimoireIndexScreen'),(1,'CompactSourceLibraryScreen'),(2,'CompactLoadoutScreen'),(3,'CompactStatisticsScreen'),(4,'CompactShopScreen'),(5,'CompactSpellArchiveScreen'),(6,'CompactAdvancementScreen'),(7,'CompactRelicLedgerScreen'),(8,'CompactFieldNotesScreen')]:
    assert re.search(r'case '+str(destination)+r'->new '+screen+r'\(',master), 'Converted Index destination lost its compact factory: '+screen
assert 'CompactCoreSections.rebuilt(i)' in master and 'CompactCoreSections.rebuilt(destination)' in master, 'Legacy sidebar or main entry bypasses compact routing'
sync=(CLIENT/'ClientGrimoireSync.java').read_text()
assert '!snapshot.openScreen() && minecraft.screen instanceof CompactLoadoutScreen' in sync and 'screen.acceptSnapshot(master,snapshot.revision())' in sync, 'Casting screen lost its confirmed snapshot route'
shop=(CLIENT/'CompactShopScreen.java').read_text()
assert 'inventory.observe(owner.indexShopInventory())' in shop and 'ShopInventoryObservation.matches(entry.stack()' in master, 'Buyback lost inventory refresh or local exact-stack preflight'
planning=(CLIENT/'BuildPlanningScreen.java').read_text()
assert 'parent.openPlannedItemShop(target.id(),this)' in planning and 'new CompactShopScreen(this,back,bookId,1,item.toString())' in master, 'Planned-item shopping lost the originating plan return'
assert '!owner.indexShopReady(mode)' in shop and 'selected==null&&!services' in shop, 'Shop lost bounded loading retry or refresh interrupted a selected offer'
assert '!row.key().equals(painted)' in shop and 'owner.indexShopCheckout(row,second)' in shop, 'Shop checkout no longer requires the painted selected offer'
assert '!snapshot.openScreen() && minecraft.screen instanceof CompactShopScreen' in sync, 'Shop lost its confirmed book snapshot route'
for packet in ['ShopCatalogSnapshotPacket','SlotUpgradeSnapshotPacket','VillagerMarketSnapshotPacket']:
    assert 'CompactShopScreen.ownerFor(' in (ROOT/'src/main/java/com/blueeyespark/schoolequipment/network'/(packet+'.java')).read_text(), 'Shop reply route missing: '+packet
for child in ['TradeJournalScreen','WishlistScreen','BarterPlanningScreen']:
    assert 'minecraft.setScreen(returnScreen)' in (CLIENT/(child+'.java')).read_text(), 'Market child lost its exact contextual return: '+child
base=(CLIENT/'CompactBookScreen.java').read_text()
assert 'BookViewport.codex(' in base and 'GrimoirePageStyle.codexFrame(' in base
result={'standard':'Archive-sized facing leaves with pagination','compact_book_screens':compact,'literal_controls_checked':controls,'remaining_wide_book_screens':pending,'master_legacy_index_sections_pending':policy['master_legacy_index_sections_pending'],'sole_layout_exception':'Storage','storage_layout_screens':sorted(storage),'live_visual_acceptance':'pending','entire_book_converted':not pending and not policy['master_legacy_index_sections_pending']}
output=ROOT/'build/book-visual-contract.json'
output.parent.mkdir(parents=True,exist_ok=True)
output.write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
print(json.dumps(result,indent=2))
