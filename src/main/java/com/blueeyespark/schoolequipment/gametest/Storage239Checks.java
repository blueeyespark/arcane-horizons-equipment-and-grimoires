package com.blueeyespark.schoolequipment.gametest;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.network.RequestBookStoragePacket;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
public final class Storage239Checks {
 private static UUID owner(BookVaults v){var id=UUID.randomUUID();if(!v.create(id))throw new IllegalStateException();return id;}
 public static void importMergesExactVariants(GameTestHelper h){
  var v=new BookVaults();var o=owner(v);var inv=v.inventory(o).orElseThrow();var a=new BookArchiveData();a.ensure(o);a.deposit(o,a.revision(o),new ItemStack(Items.BOOKSHELF,3));var id=a.view(o).items().get(0).id();
  inv.setItem(0,new ItemStack(Items.BOOKSHELF,7));var named=new ItemStack(Items.BOOKSHELF,9);named.setHoverName(Component.literal("Saved shelves"));inv.setItem(5,named);var source=v.save(new CompoundTag());
  h.assertTrue(a.consolidate(o,v)&&a.view(o).stored()==19&&a.view(o).items().size()==2&&a.view(o).items().get(0).id().equals(id)&&a.view(o).items().get(0).amount()==10&&ItemStack.isSameItemSameTags(a.view(o).items().get(1).sample(),named),"Import lost count, exact tags or existing identity");
  h.assertTrue(v.save(new CompoundTag()).equals(source)&&a.view(o).capacity()==8192,"Recovery source changed or former owned space lost");h.succeed();
 }
 public static void receiptSurvivesWithdrawalAndRestart(GameTestHelper h){
  var v=new BookVaults();var o=owner(v);v.inventory(o).orElseThrow().setItem(0,new ItemStack(Items.DIAMOND,8));var source=v.save(new CompoundTag());var a=new BookArchiveData();h.assertTrue(a.consolidate(o,v),"Import failed");var entry=a.view(o).items().get(0);a.withdrawExact(o,a.revision(o),entry.id(),8);var saved=a.save(new CompoundTag());
  var loaded=BookArchiveData.load(saved);var old=BookVaults.load(source);h.assertTrue(loaded.consolidate(o,old)&&loaded.view(o).stored()==0&&loaded.view(o).capacity()==8192&&loaded.save(new CompoundTag()).equals(saved)&&old.inventory(o).isEmpty(),"Restart resurrected withdrawn items or repeated capacity grant");h.succeed();
 }
 public static void emptySourceDoesNotGrantSpace(GameTestHelper h){
  var v=new BookVaults();var o=owner(v);v.unlockCrafting(o,v.view(o).revision());v.unlockAnvil(o,v.view(o).revision());var a=new BookArchiveData();h.assertTrue(a.consolidate(o,v)&&a.view(o).capacity()==4096&&v.view(o).crafting()&&v.view(o).anvil()&&a.consolidate(o,v),"Empty consolidation changed capacity or entitlements");h.succeed();
 }
 public static void retiredSourceCannotBeUsed(GameTestHelper h){
  var v=new BookVaults();var o=owner(v);var inv=v.inventory(o).orElseThrow();inv.setItem(0,new ItemStack(Items.STONE,12));var a=new BookArchiveData();a.consolidate(o,v);var before=v.save(new CompoundTag());
  h.assertTrue(v.inventory(o).isEmpty()&&!inv.active()&&!inv.accepts(new ItemStack(Items.DIRT))&&!v.sort(o,v.view(o).revision())&&inv.removeItem(0,1).isEmpty()&&inv.removeItemNoUpdate(0).isEmpty(),"Retired source remained transferable");inv.setItem(0,ItemStack.EMPTY);inv.clearContent();h.assertTrue(v.save(new CompoundTag()).equals(before)&&a.view(o).stored()==12,"Old menu reference mutated recovery custody");h.succeed();
 }
 public static void failuresKeepBothStores(GameTestHelper h){
  var v=new BookVaults();var o=owner(v);v.inventory(o).orElseThrow().setItem(0,new ItemStack(Items.STONE));var a=new BookArchiveData();a.ensure(o);a.upgrade(o,a.revision(o),ArchiveCapacityTier.values()[ArchiveCapacityTier.values().length-1]);var saved=a.save(new CompoundTag());var row=saved.getList("Owners",Tag.TAG_COMPOUND).getCompound(0);row.putLong("Capacity",BookArchiveData.MAX_CAPACITY);var entries=row.getList("Entries",Tag.TAG_COMPOUND);var item=new CompoundTag();item.putUUID("Id",UUID.randomUUID());item.put("Sample",new ItemStack(Items.STONE).save(new CompoundTag()));item.putLong("Amount",BookArchiveData.MAX_CAPACITY);entries.add(item);a=BookArchiveData.load(saved);var before=a.save(new CompoundTag());var old=v.save(new CompoundTag());
  h.assertTrue(!a.view(o).readOnly()&&!a.consolidate(o,v)&&a.save(new CompoundTag()).equals(before)&&v.save(new CompoundTag()).equals(old)&&v.inventory(o).isPresent(),"Full import partly committed or hid recoverable source");
  var future=before.copy();future.putInt("Version",99);var readOnly=BookArchiveData.load(future);h.assertTrue(!readOnly.consolidate(o,v)&&readOnly.save(new CompoundTag()).equals(future),"Future data was rewritten");h.succeed();
 }
 public static void ownersAndPriorSchemasStayIsolated(GameTestHelper h){
  var v=new BookVaults();var first=owner(v);var second=owner(v);v.inventory(first).orElseThrow().setItem(0,new ItemStack(Items.DIAMOND,2));v.inventory(second).orElseThrow().setItem(0,new ItemStack(Items.EMERALD,3));var a=new BookArchiveData();a.ensure(first);var old=a.save(new CompoundTag());old.putInt("Version",4);a=BookArchiveData.load(old);
  h.assertTrue(!a.view(first).readOnly()&&a.consolidate(first,v)&&a.view(first).stored()==2&&a.view(second).stored()==0&&v.inventory(second).isPresent()&&a.consolidate(second,v)&&a.view(second).items().get(0).sample().is(Items.EMERALD),"Schema 4 or owner boundary failed");
  var future=a.save(new CompoundTag());future.putInt("Version",4);h.assertTrue(BookArchiveData.load(future).view(first).readOnly(),"Old schema silently discarded migration receipt");h.succeed();
 }
 public static void allPublicServicesEnterTerminal(GameTestHelper h){
  var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"Storage239"));var book=UUID.randomUUID();var item=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(item,book);actor.getInventory().setItem(0,item);var v=BookVaults.get(h.getLevel());v.create(actor.getUUID());v.inventory(actor.getUUID()).orElseThrow().setItem(0,new ItemStack(Items.BOOKSHELF,6));v.unlockCrafting(actor.getUUID(),v.view(actor.getUUID()).revision());v.unlockSmithing(actor.getUUID(),v.view(actor.getUUID()).revision());v.unlockAnvil(actor.getUUID(),v.view(actor.getUUID()).revision());
  for(var service:BookServices.Service.values()){h.assertTrue(BookWorkshopMenus.open(actor,book,service)&&actor.containerMenu instanceof ArchiveMenu,"Public service opened a separate menu");var m=(ArchiveMenu)actor.containerMenu;h.assertTrue(m.initialWorkspace.name().equals(service.name()),"Terminal lost requested workspace");if(service!=BookServices.Service.VAULT)h.assertTrue(m.clickMenuButton(actor,service==BookServices.Service.CRAFTING?0:service==BookServices.Service.SMITHING?26:24),"Embedded service failed");actor.doCloseContainer();}
  h.assertTrue(BookArchiveData.get(h.getLevel()).view(actor.getUUID()).stored()==6&&v.inventory(actor.getUUID()).isEmpty(),"Public route did not consolidate once");h.succeed();
 }
 public static void chooserHasOnlyUsefulWorkspaces(GameTestHelper h){
  var kinds=ArchiveWorkspaceLayout.workspaces();h.assertTrue(kinds.length==16&&!List.of(kinds).contains(ArchivePanelGeometry.Kind.VAULT),"Retired storage tab is visible");
  for(int i=0;i<kinds.length;i++)h.assertTrue(ArchiveWorkspaceLayout.index(kinds[i])==i,"Tab rail indices have gaps");
  for(boolean old:new boolean[]{false,true})h.assertTrue(WorkshopDockRoute.action(BookServices.Service.VAULT,old)==RequestBookStoragePacket.Action.OPEN_ARCHIVE,"Old dock still routes to a separate vault");h.succeed();
 }
}
