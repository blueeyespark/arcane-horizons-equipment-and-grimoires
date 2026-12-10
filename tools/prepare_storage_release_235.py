"""Prepare review tooling for the own-mod storage beta; no installation."""
from pathlib import Path
import shutil
root=Path(__file__).resolve().parents[1]
out=root/'build/storage-polish-235';out.mkdir(parents=True,exist_ok=True)
shutil.copy2(root/'build/storage-polish-234/YAY_CANDIDATE.json',out/'BASELINE_PRODUCT.json')
s=(root/'tools/verify_storage_polish_234.py').read_text().replace('verified 233','verified 234').replace('storage-polish-234','storage-polish-235')
s=s.replace("old['version']=='5.6.233-dev' and new['version']=='5.6.234-dev'","old['version']=='5.6.234-dev' and new['version']=='5.6.235-beta'")
start=s.index('    changed_outers=');end=s.index('    metadata=',start)
s=s[:start]+'''    changed_outers={'storage/ArchiveMenu','storage/ArchiveRecipeQueue','storage/ArchiveRecipeRoute','storage/ArchivePanelGeometry','client/ArchiveSidePanels','client/BookArchiveScreen','network/ArchiveRequestPacket','network/ArcaneHorizonsNetwork'}
    added_outers={'storage/ArchiveRecoveryTransfer'}
    expected={prefix+n+'.class' for n in changed_outers if n!='network/ArchiveRequestPacket'}|{prefix+'network/ArchiveRequestPacket$Action.class'}
'''+s[end:]
s=s.replace("('233',before),('234',after)","('234',before),('235',after)").replace('Protocol 97','Protocol 98')
s=s.replace('Optional JEI/REI bridge, dynamic workspace exclusion areas, stored-item recipe lookups, server-authoritative crafting, smithing, stonecutting and cooking transfers from storage plus inventory, and browser screen lifecycle preservation.', 'Recipe-browser reverse-transfer target, atomic recovery previews from inventory and storage, expanded compact controls, recovery preview tooltips and empty-slot guidance.')
(root/'tools/verify_storage_polish_235.py').write_text(s)
s=(root/'tools/verify_browser_storage_234.py').read_text().replace('storage-polish-234','storage-polish-235');(root/'tools/verify_browser_storage_235.py').write_text(s)
s=(root/'tools/review_yay_inventory_234.py').read_text().replace('storage-polish-234','storage-polish-235');(root/'tools/review_yay_inventory_235.py').write_text(s)
s=(root/'tools/deliver_yay_storage_polish_234.py').read_text().replace('234','235').replace('5.6.235-dev','5.6.235-beta').replace('[85]','[91]').replace('=85','=91').replace('85 checks','91 checks').replace('protocol=97','protocol=98').replace('Protocol is 97','Protocol is 98')
s=s.replace('The terminal adds a direct optional REI adapter plus JEI integration, routing crafting, smithing, stonecutting and cooking recipes into matching unlocked tabs:', 'The storage beta adds explicit Craft/Uncraft recipe-browser targets, exact-item reverse previews, native recipe transfer, clearer compact cards and recovery-preview tooltips:')
(root/'tools/deliver_yay_storage_polish_235.py').write_text(s)
