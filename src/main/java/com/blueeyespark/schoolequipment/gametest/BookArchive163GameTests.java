package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.network.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class BookArchive163GameTests {
   private static ItemStack named(String name){var stack=new ItemStack(Items.PAPER);stack.setHoverName(Component.literal(name));return stack;}
   private static UUID account(BookArchiveData data){UUID owner=UUID.randomUUID();if(!data.ensure(owner))throw new IllegalStateException("Archive fixture failed");return owner;}
   private record Fixture(FakePlayer player,UUID book,BookArchiveData data,ArchiveMenu menu){}
   private static Fixture fixture(GameTestHelper h){var player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"ArchiveTest"));UUID bookId=UUID.randomUUID();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,bookId);player.getInventory().setItem(0,book);h.assertTrue(BookVaults.get(h.getLevel()).create(player.getUUID()),"Vault fixture full");h.assertTrue(BookWorkshopMenus.openArchive(player,bookId),"Archive failed to open");return new Fixture(player,bookId,BookArchiveData.get(h.getLevel()),(ArchiveMenu)player.containerMenu);}
   private static ArchiveRequestPacket request(Fixture f,int seq,ArchiveRequestPacket.Action action,int revision,UUID entry){return new ArchiveRequestPacket(f.menu.containerId,f.menu.session,seq,action,revision,0,ArchiveGrid.Sort.NAME,"",entry);}
   @GameTest(template="empty") public static void aggregateCapacityNeverCreatesOversizedNativeStacks(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=account(data);for(int i=0;i<64;i++)h.assertTrue(data.deposit(owner,data.revision(owner),new ItemStack(Items.STONE,64)).isEmpty(),"Valid stack rejected");
      var view=data.view(owner);h.assertTrue(view.stored()==4096&&view.items().size()==1&&view.items().get(0).sample().getCount()==1,"Aggregate quantity stored as oversized sample");int revision=view.revision();var extra=new ItemStack(Items.STONE,64);h.assertTrue(data.deposit(owner,revision,extra).getCount()==64&&data.revision(owner)==revision,"Full archive changed source or revision");
      var out=data.withdraw(owner,revision,view.items().get(0).id(),64);h.assertTrue(out.getCount()==64&&data.view(owner).stored()==4032,"Withdrawal was not a legal exact stack");h.succeed();
   }
   @GameTest(template="empty") public static void variantIdentityAndDefensiveCopiesPreserveCustomData(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=account(data);var a=named("First");a.getOrCreateTag().putString("ProviderData","alpha");var b=a.copy();b.getOrCreateTag().putString("ProviderData","beta");
      data.deposit(owner,data.revision(owner),a);data.deposit(owner,data.revision(owner),a);data.deposit(owner,data.revision(owner),b);var view=data.view(owner);
      h.assertTrue(view.items().size()==2&&view.stored()==3,"Distinct provider metadata merged");var sample=view.items().get(0).sample();sample.getOrCreateTag().putString("ProviderData","mutated");
      h.assertTrue(data.view(owner).items().get(0).sample().getTag().getString("ProviderData").equals("alpha")&&a.getTag().getString("ProviderData").equals("alpha"),"Exposed view mutated custody or source");h.succeed();
   }
   @GameTest(template="empty") public static void typeLimitDoesNotPreventToppingUpAnExistingVariant(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=account(data);for(int i=0;i<128;i++)h.assertTrue(data.deposit(owner,data.revision(owner),named("Entry "+i)).isEmpty(),"Distinct type rejected early");int revision=data.revision(owner);
      h.assertTrue(!data.deposit(owner,revision,named("New type")).isEmpty()&&data.revision(owner)==revision,"Type cap not enforced");h.assertTrue(data.deposit(owner,revision,named("Entry 0")).isEmpty()&&data.view(owner).stored()==129,"Existing variant could not be topped up at type cap");h.succeed();
   }
   @GameTest(template="empty") public static void saveReloadRetainsExactEntriesAndPreservesUnknownData(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=account(data);data.deposit(owner,data.revision(owner),new ItemStack(Items.DIAMOND,37));var saved=data.save(new CompoundTag());var restored=BookArchiveData.load(saved);
      h.assertTrue(restored.save(new CompoundTag()).equals(saved)&&restored.view(owner).stored()==37&&!restored.view(owner).readOnly(),"Reload changed exact archive data");var future=saved.copy();future.putInt("Version",99);var unknown=BookArchiveData.load(future);h.assertTrue(unknown.view(owner).readOnly()&&unknown.save(new CompoundTag()).equals(future)&&!unknown.ensure(UUID.randomUUID()),"Unknown schema was overwritten");
      var missing=saved.copy();missing.getList("Owners",10).getCompound(0).getList("Entries",10).getCompound(0).getCompound("Sample").putString("id","missing_provider:removed_item");var preserved=BookArchiveData.load(missing);h.assertTrue(preserved.view(owner).readOnly()&&preserved.save(new CompoundTag()).equals(missing),"Missing provider data was discarded");h.succeed();
   }
   @GameTest(template="empty") public static void staleAndForeignOwnerRequestsCannotSpendStock(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=account(data),other=account(data);data.deposit(owner,1,new ItemStack(Items.EMERALD,9));var entry=data.view(owner).items().get(0);
      h.assertTrue(data.withdraw(owner,1,entry.id(),9).isEmpty()&&data.withdraw(other,data.revision(other),entry.id(),9).isEmpty()&&data.deposit(owner,1,new ItemStack(Items.DIAMOND)).getCount()==1&&data.view(owner).stored()==9,"Stale or foreign owner changed stock");h.succeed();
   }
   @GameTest(template="empty") public static void scrollingAndSearchReachOffscreenEntriesWithoutReorderingCustody(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=account(data);for(int i=0;i<110;i++)data.deposit(owner,data.revision(owner),named(String.format(Locale.ROOT,"Archive %03d",i)));var before=data.save(new CompoundTag());var view=data.view(owner);
      var first=ArchiveGrid.page(view,"",ArchiveGrid.Sort.NAME,0);var last=ArchiveGrid.page(view,"",ArchiveGrid.Sort.NAME,999);var found=ArchiveGrid.page(view,"109 @minecraft",ArchiveGrid.Sort.NAME,0);
      h.assertTrue(first.items().size()==54&&last.row()==7&&last.items().get(last.items().size()-1).sample().getHoverName().getString().equals("Archive 109"),"Last scrolled rows inaccessible");
      h.assertTrue(found.total()==1&&found.items().get(0).sample().getHoverName().getString().equals("Archive 109")&&data.save(new CompoundTag()).equals(before),"Global search missed offscreen stock or changed custody");h.succeed();
   }
   @GameTest(template="empty") public static void archiveWireRoundTripKeepsSessionAndLargeAmounts(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=account(data);for(int i=0;i<5;i++)data.deposit(owner,data.revision(owner),new ItemStack(Items.BOOKSHELF,64));var v=data.view(owner);var p=new ArchiveSnapshotPacket(2,UUID.randomUUID(),1,v.revision(),false,v.stored(),1,0,1,v.items(),"");var wire=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{ArchiveSnapshotPacket.encode(p,wire);var decoded=ArchiveSnapshotPacket.decode(wire);h.assertTrue(decoded.session().equals(p.session())&&decoded.items().get(0).amount()==320&&ItemStack.matches(decoded.items().get(0).sample(),p.items().get(0).sample()),"Archive wire truncated amount or data");}finally{wire.release();}
      for(var action:ArchiveRequestPacket.Action.values()){var request=new ArchiveRequestPacket(2,p.session(),4,action,3,5,ArchiveGrid.Sort.QUANTITY,"@minecraft",UUID.randomUUID());wire=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{ArchiveRequestPacket.encode(request,wire);h.assertTrue(request.equals(ArchiveRequestPacket.decode(wire)),"Intent changed on wire");}finally{wire.release();}}h.succeed();
   }
   @GameTest(template="empty") public static void nativeCursorAndReplayConserveItemsAcrossArchiveActions(GameTestHelper h){
      var f=fixture(h);UUID owner=f.player.getUUID();f.menu.setCarried(new ItemStack(Items.DIAMOND,16));f.menu.request(request(f,1,ArchiveRequestPacket.Action.DEPOSIT,f.data.revision(owner),new UUID(0,0)));h.assertTrue(f.menu.getCarried().isEmpty()&&f.data.view(owner).stored()==16,"Cursor deposit lost items");
      var entry=f.data.view(owner).items().get(0);var withdraw=request(f,2,ArchiveRequestPacket.Action.WITHDRAW_ONE,f.data.revision(owner),entry.id());f.menu.request(withdraw);f.menu.request(withdraw);h.assertTrue(f.menu.getCarried().getCount()==1&&f.data.view(owner).stored()==15,"Repeated packet withdrew twice");
      f.player.doCloseContainer();int held=0;for(var stack:f.player.getInventory().items)if(stack.is(Items.DIAMOND))held+=stack.getCount();h.assertTrue(held==1&&f.data.view(owner).stored()==15,"Native close lost or duplicated cursor items");h.succeed();
   }
   @GameTest(template="empty") public static void quickMoveFullInventoryAndLostBookPreserveStock(GameTestHelper h){
      var f=fixture(h);UUID owner=f.player.getUUID();f.player.getInventory().setItem(1,new ItemStack(Items.DIAMOND,32));f.menu.quickMoveStack(f.player,28);h.assertTrue(f.player.getInventory().getItem(1).isEmpty()&&f.data.view(owner).stored()==32,"Shift deposit failed");for(int i=1;i<36;i++)f.player.getInventory().setItem(i,new ItemStack(Items.STONE,64));var entry=f.data.view(owner).items().get(0);
      f.menu.request(request(f,1,ArchiveRequestPacket.Action.TO_INVENTORY,f.data.revision(owner),entry.id()));h.assertTrue(f.data.view(owner).stored()==32,"Full inventory spent archive stock");f.player.getInventory().setItem(2,ItemStack.EMPTY);f.menu.request(request(f,2,ArchiveRequestPacket.Action.TO_INVENTORY,f.data.revision(owner),entry.id()));h.assertTrue(f.data.view(owner).stored()==0&&f.player.getInventory().getItem(2).getCount()==32,"Exact withdrawal delivery failed");
      f.menu.setCarried(new ItemStack(Items.DIAMOND,3));f.player.getInventory().setItem(0,ItemStack.EMPTY);f.menu.request(request(f,3,ArchiveRequestPacket.Action.DEPOSIT,f.data.revision(owner),new UUID(0,0)));h.assertTrue(f.data.view(owner).stored()==0&&f.menu.getCarried().getCount()==3,"Lost book retained transfer authority");f.player.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void openingArchiveLeavesLegacyVaultUntouched(GameTestHelper h){
      var f=fixture(h);h.assertTrue(BookVaults.get(h.getLevel()).inventory(f.player.getUUID()).isEmpty()&&f.data.view(f.player.getUUID()).stored()==0,"Retired vault remained accessible after consolidation");f.player.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void partialDepositRetainsExactRemainderAndOriginalSource(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=account(data);for(int i=0;i<64;i++)data.deposit(owner,data.revision(owner),new ItemStack(Items.BOOKSHELF,64));var entry=data.view(owner).items().get(0);data.withdraw(owner,data.revision(owner),entry.id(),1);var source=new ItemStack(Items.BOOKSHELF,64);var remainder=data.deposit(owner,data.revision(owner),source);
      h.assertTrue(source.getCount()==64&&remainder.getCount()==63&&data.view(owner).stored()==4096,"Partial deposit lost or mutated the exact remainder");h.assertTrue(data.withdraw(owner,data.revision(owner),entry.id(),65).isEmpty(),"Oversized withdrawal accepted");h.succeed();
   }
   @GameTest(template="empty") public static void metadataBudgetRejectsBeforeSpendingSource(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=account(data);boolean hit=false;for(int i=0;i<128;i++){var stack=named("Metadata "+i);stack.getOrCreateTag().putString("Payload","\u2603".repeat(2400));int before=data.revision(owner);var rest=data.deposit(owner,before,stack);if(!rest.isEmpty()){h.assertTrue(data.revision(owner)==before&&stack.getCount()==1,"Metadata rejection spent source or revision");hit=true;break;}}
      h.assertTrue(hit&&data.view(owner).items().size()>1&&data.view(owner).items().size()<128,"Metadata budget was absent or rejected every valid entry");var saved=data.save(new CompoundTag());h.assertTrue(BookArchiveData.load(saved).save(new CompoundTag()).equals(saved),"Bounded metadata failed round trip");h.succeed();
   }
}
