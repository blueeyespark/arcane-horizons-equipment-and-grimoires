"""Read-only reference inventory and version-specific bytecode audit. Never packages foreign jars."""
from pathlib import Path
import hashlib,json,re,shutil,subprocess,zipfile

root=Path(__file__).resolve().parents[1]
mods=Path(r'C:\Users\YOUR_USERNAME\curseforge\minecraft\Instances\storage\mods')
dest=root/'build/storage-deep-reference-175';dest.mkdir(exist_ok=True)
javap=r'C:\Users\YOUR_USERNAME\.gradle\jdks\eclipse_adoptium-17-amd64-windows\jdk-17.0.19+10\bin\javap.exe'
core={
  "AE2-Things-1.2.1.jar": [
    "io.github.projectet.ae2things.item.DISKDrive",
    "io.github.projectet.ae2things.storage.DISKCellInventory"
  ],
  "AE2_generators-0.2.0-beta-forge-1.20.1.jar": [],
  "AE2Growth Forge1.20.1 2.3.0.jar": [],
  "ae2insertexportcard-1.20.1-1.3.0.jar": [],
  "AE2MEGAThings-1.20.1-1.0.8.jar": [
    "io.github.lapis256.ae2_mega_things.integration.appmek.item.ChemicalDISKDrive",
    "io.github.lapis256.ae2_mega_things.item.AbstractDISKDrive",
    "io.github.lapis256.ae2_mega_things.item.ItemDISKDrive",
    "io.github.lapis256.ae2_mega_things.storage.AE2MTDISKCellInventory"
  ],
  "ae2wtlib-15.3.3-forge.jar": [],
  "appliedenergistics2-forge-15.4.12.jar": [
    "appeng.me.service.StorageService",
    "appeng.me.cells.BasicCellInventory",
    "appeng.items.storage.BasicStorageCell",
    "appeng.blockentity.storage.DriveBlockEntity",
    "appeng.core.sync.packets.InventoryActionPacket",
    "appeng.core.sync.packets.FillCraftingGridFromRecipePacket",
    "appeng.crafting.CraftingCalculation",
    "appeng.api.config.Actionable",
    "appeng.api.stacks.AEItemKey",
    "appeng.client.gui.me.common.Repo",
    "appeng.client.gui.me.common.MEStorageScreen",
    "appeng.menu.me.common.MEStorageMenu"
  ],
  "architectury-9.2.14-forge.jar": [],
  "bigger_ae2-1.20.1-20.2.1.jar": [
    "cn.dancingsnow.bigger_ae2.item.cell.DigitalSingularityStorageCell"
  ],
  "cabletiers-1.20.1-1.2.2.jar": [
    "com.ultramega.cabletiers.node.diskmanipulator.TieredStorageDiskFluidManipulatorWrapper",
    "com.ultramega.cabletiers.node.diskmanipulator.TieredStorageDiskItemManipulatorWrapper"
  ],
  "cloth-config-11.1.136-forge.jar": [],
  "crazyae2addons-3.2.5-all.jar": [],
  "curios-forge-5.14.1+1.20.1.jar": [],
  "ExtraDisks-1.20.1-3.0.3.jar": [
    "de.melanx.extradisks.items.fluid.ExtraFluidStorageDiskItem",
    "de.melanx.extradisks.items.fluid.ExtraFluidStoragePartItem",
    "de.melanx.extradisks.items.item.ExtraStorageDiskItem"
  ],
  "guideme-20.1.15.jar": [],
  "kotlinforforge-4.12.0-all.jar": [],
  "ldlib-forge-1.20.1-1.0.52.a.jar": [],
  "me_refined_interface-1.2.2-forge-1.20.1.jar": [
    "br.com.pichau.merefinedinterface.bridge.RsNetworkStorage",
    "br.com.pichau.merefinedinterface.bridge.RsCraftingSubmission"
  ],
  "megacells-forge-2.4.6-1.20.1.jar": [
    "gripe._90.megacells.integration.appmek.item.RadioactiveCellInventory",
    "gripe._90.megacells.item.cell.BulkCellInventory",
    "gripe._90.megacells.misc.CompressionService",
    "gripe._90.megacells.misc.DecompressionService"
  ],
  "polymorph-forge-0.49.11+1.20.1.jar": [
    "com.illusivesoulworks.polymorph.common.crafting.RecipeSelection"
  ],
  "QuantumStorageDisks-1.20.1.jar": [
    "dev.yarinlevi.quantumrs.items.ExtendedDiskItem",
    "dev.yarinlevi.quantumrs.utilities.ItemStorageType"
  ],
  "refinedcrafterproxy-4.1.2.jar": [
    "dev.stevendoesstuffs.refinedcrafterproxy.crafterproxy.CrafterProxyNetworkNode"
  ],
  "refinedpolymorph-0.1.1-1.20.1.jar": [
    "gripe._90.refinedpolymorph.GridRecipeSelectMessage",
    "gripe._90.refinedpolymorph.GridBlockEntityRecipeData"
  ],
  "refinedstorage-1.12.4.jar": [
    "com.refinedmods.refinedstorage.apiimpl.storage.cache.ItemStorageCache",
    "com.refinedmods.refinedstorage.apiimpl.storage.disk.ItemStorageDisk",
    "com.refinedmods.refinedstorage.apiimpl.storage.tracker.ItemStorageTracker",
    "com.refinedmods.refinedstorage.apiimpl.network.node.diskdrive.DiskDriveNetworkNode",
    "com.refinedmods.refinedstorage.apiimpl.network.node.ExternalStorageNetworkNode",
    "com.refinedmods.refinedstorage.apiimpl.storage.externalstorage.ItemExternalStorage",
    "com.refinedmods.refinedstorage.apiimpl.network.security.SecurityManager",
    "com.refinedmods.refinedstorage.apiimpl.network.grid.CraftingGridBehavior",
    "com.refinedmods.refinedstorage.apiimpl.autocrafting.CraftingManager",
    "com.refinedmods.refinedstorage.apiimpl.autocrafting.task.v6.CraftingTask",
    "com.refinedmods.refinedstorage.api.util.Action",
    "com.refinedmods.refinedstorage.screen.grid.view.GridViewImpl",
    "com.refinedmods.refinedstorage.screen.grid.GridScreen"
  ],
  "refinedstorageaddons-0.10.0.jar": [
    "com.refinedmods.refinedstorageaddons.apiimpl.network.item.WirelessCraftingGridNetworkItem"
  ],
  "rsrequestify-1.20.1-2.3.3.jar": [
    "com.buuz135.refinedstoragerequestify.proxy.block.network.NetworkNodeRequester"
  ]
}
manifest=[];missing=[]
for jar in sorted(mods.glob('*.jar')):
 with zipfile.ZipFile(jar) as z:
  names=z.namelist();classes=[n[:-6].replace('/','.') for n in names if n.endswith('.class') and '$' not in n and not n.startswith('META-INF/')]
  recipes=[n for n in names if n.startswith('data/') and '/recipes/' in n and n.endswith('.json')]
  lang={}
  for name in names:
   if name.endswith('/lang/en_us.json'):
    try:lang.update(json.loads(z.read(name)))
    except (ValueError,TypeError):pass
  row={'jar':jar.name,'sha256':hashlib.sha256(jar.read_bytes()).hexdigest(),'top_level_classes':len(classes),'recipes':len(recipes),'selected':[]}
  (dest/(jar.stem+'-inventory.json')).write_text(json.dumps({'classes':classes,'recipes':recipes,'localization':lang},indent=2),encoding='utf-8')
  selected=core.get(jar.name,[])
  if jar.name not in core and re.search(r'ae2|refined|mega|disk|cell|request|cable|quantum',jar.name,re.I):
   ranked=[c for c in classes if re.search(r'(CellInventory|StorageDisk|NetworkNodeRequester|Crafting.*Network|TransferHandler|StorageType|DISKDrive|DiskItem|Storage.*Item|CraftingProxy|Request.*Packet)',c) and '.mixin.' not in c]
   selected=ranked[:2]
  for cls in selected:
   if cls not in classes:missing.append({'jar':jar.name,'class':cls})
  selected=[c for c in selected if c in classes]
  if selected:
   local=dest/jar.name;shutil.copyfile(jar,local)
   for cls in selected:
    run=subprocess.run([javap,'-p','-c','-constants','-classpath',str(local),cls],capture_output=True,text=True)
    (dest/(cls+'.txt')).write_text(run.stdout,encoding='utf-8')
    row['selected'].append({'class':cls,'exit':run.returncode,'stderr':run.stderr})
  manifest.append(row)
(dest/'manifest.json').write_text(json.dumps({'jars':manifest,'missing_candidates':missing},indent=2),encoding='utf-8')
failed=[(r['jar'],c['class']) for r in manifest for c in r['selected'] if c['exit']]
print(json.dumps({'jars':len(manifest),'classes':sum(r['top_level_classes'] for r in manifest),'recipes':sum(r['recipes'] for r in manifest),'bytecode_classes':sum(len(r['selected']) for r in manifest),'missing_candidates':missing,'failed':failed},indent=2))
if failed:raise SystemExit(1)
