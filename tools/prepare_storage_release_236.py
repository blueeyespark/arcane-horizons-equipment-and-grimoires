"""Prepare own-product repair review and delivery tools; never installs."""
from pathlib import Path
import shutil
root=Path(__file__).resolve().parents[1];out=root/'build/storage-polish-236';out.mkdir(parents=True,exist_ok=True)
shutil.copy2(root/'build/storage-polish-235/YAY_CANDIDATE.json',out/'BASELINE_PRODUCT.json')
s=(root/'tools/verify_storage_polish_235.py').read_text().replace('verified 234','verified 235').replace('storage-polish-235','storage-polish-236').replace("old['version']=='5.6.234-dev' and new['version']=='5.6.235-beta'","old['version']=='5.6.235-beta' and new['version']=='5.6.236-beta'")
start=s.index('    changed_outers=');end=s.index('    metadata=',start)
s=s[:start]+'''    changed_outers={'storage/ArchiveCapacityTier','storage/BookArchiveData','storage/ArchiveUncrafting','storage/ArchiveRecoveryTransfer','storage/ArchiveMenu','client/ArchiveCapacityScreen','client/ArchiveSidePanels','client/BookArchiveScreen','network/ArchiveRequestPacket','network/ArchiveSnapshotPacket','network/ArchiveUpgradeSnapshotPacket','network/ArcaneHorizonsNetwork'}
    added_outers={'storage/ArchiveUncrafting'}
    expected={prefix+n+'.class' for n in changed_outers if n!='network/ArchiveRequestPacket'}|{prefix+'network/ArchiveRequestPacket$Action.class'}
'''+s[end:]
# The compiler may synthesize comparator lambdas without adding a class; no added class is required.
s=s.replace("assert {outer(n) for n in actual_added} == added_outers","assert {outer(n) for n in actual_added} <= added_outers")
s=s.replace("('234',before),('235',after)","('235',before),('236',after)").replace('Protocol 98','Protocol 99').replace('Recipe-browser reverse-transfer target, atomic recovery previews from inventory and storage, expanded compact controls, recovery preview tooltips and empty-slot guidance. Native workstations, persistence and assets preserved.', 'Capacity-based variety and metadata allowances, schema-4 migration, large-page packet bounds, previewed tag recipe materials, pristine native tools and atomic batch recovery. Assets and unrelated systems preserved.')
(root/'tools/verify_storage_polish_236.py').write_text(s)
for stem in ['verify_browser_storage','review_yay_inventory']:
 s=(root/f'tools/{stem}_235.py').read_text().replace('storage-polish-235','storage-polish-236');(root/f'tools/{stem}_236.py').write_text(s)
s=(root/'tools/deliver_yay_storage_polish_235.py').read_text().replace('235','236').replace('[91]','[98]').replace('=91','=98').replace('91 checks','98 checks').replace('protocol=98','protocol=99').replace('Protocol is 98 and persistence formats are unchanged.','Protocol is 99; archive schema 4 migrates existing schemas 1 through 3 without changing stored entry identities. Saved processing schema is unchanged.')
s=s.replace('The storage beta adds explicit Craft/Uncraft recipe-browser targets, exact-item reverse previews, native recipe transfer, clearer compact cards and recovery-preview tooltips:', 'The storage repair expands variety and metadata with total purchased capacity, migrates large saves, supports tag-recipe previews and pristine tools, and adds atomic Shift-recovery:')
(root/'tools/deliver_yay_storage_polish_236.py').write_text(s)
