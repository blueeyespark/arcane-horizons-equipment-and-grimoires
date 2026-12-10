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
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class StorageTransfer175GameTests {
   private record F(FakePlayer actor,UUID book,ArchiveMenu menu,BookArchiveData data){}
   private static F fixture(GameTestHelper h){var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"TransferAudit"));UUID id=UUID.randomUUID();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,id);actor.getInventory().setItem(0,book);h.assertTrue(BookVaults.get(h.getLevel()).create(actor.getUUID()),"Vault setup failed");h.assertTrue(BookWorkshopMenus.openArchive(actor,id),"Archive setup failed");return new F(actor,id,(ArchiveMenu)actor.containerMenu,BookArchiveData.get(h.getLevel()));}
   private static ItemStack named(String name){var item=new ItemStack(Items.PAPER);item.setHoverName(Component.literal(name));return item;}
   private static void fillInventory(F f){for(int i=1;i<36;i++)f.actor.getInventory().setItem(i,new ItemStack(Items.STONE,64));}
   private static void withdraw(F f,int sequence,UUID entry){f.menu.request(new ArchiveRequestPacket(f.menu.containerId,f.menu.session,sequence,ArchiveRequestPacket.Action.TO_INVENTORY,f.data.revision(f.actor.getUUID()),0,ArchiveGrid.Sort.NAME,"",entry));}

   @GameTest(template="empty") public static void depositSimulationPredictsPartialAcceptanceWithoutChangingCustody(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=UUID.randomUUID();data.ensure(owner);for(int n=0;n<63;n++)data.deposit(owner,data.revision(owner),new ItemStack(Items.STONE,64));data.deposit(owner,data.revision(owner),new ItemStack(Items.STONE,60));
      var before=data.save(new CompoundTag());int revision=data.revision(owner);var source=new ItemStack(Items.STONE,12);var preview=data.previewDeposit(owner,revision,source);
      h.assertTrue(preview.accepted()==4&&preview.reason()==BookArchiveData.DepositReason.ITEM_LIMIT&&source.getCount()==12&&data.revision(owner)==revision&&data.save(new CompoundTag()).equals(before),"Simulation changed custody or misquoted room");
      var remainder=data.deposit(owner,revision,source);h.assertTrue(remainder.getCount()==8&&source.getCount()==12&&data.view(owner).stored()==4096&&data.revision(owner)==revision+1,"Committed insertion disagreed with simulation");h.succeed();
   }
   @GameTest(template="empty") public static void previewDistinguishesTypeLimitFromFullQuantity(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=UUID.randomUUID();data.ensure(owner);for(int i=0;i<128;i++)data.deposit(owner,data.revision(owner),named("Variant "+i));var before=data.save(new CompoundTag());
      var blocked=data.previewDeposit(owner,data.revision(owner),named("Another variant"));var same=data.previewDeposit(owner,data.revision(owner),named("Variant 0"));
      h.assertTrue(blocked.accepted()==0&&blocked.reason()==BookArchiveData.DepositReason.VARIANT_LIMIT&&same.accepted()==1&&same.reason()==BookArchiveData.DepositReason.READY&&data.save(new CompoundTag()).equals(before),"Type-limit preview rejected topping up or mutated storage");h.succeed();
   }
   @GameTest(template="empty") public static void metadataLimitHasItsOwnReasonAndDryRunsNeverReserveSpace(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=UUID.randomUUID();data.ensure(owner);boolean hit=false;
      for(int i=0;i<128;i++){var item=named("Data "+i);item.getOrCreateTag().putString("Payload","\u2603".repeat(2400));var before=data.save(new CompoundTag());var preview=data.previewDeposit(owner,data.revision(owner),item);h.assertTrue(data.save(new CompoundTag()).equals(before),"Metadata preview reserved space");if(preview.accepted()==0){h.assertTrue(preview.reason()==BookArchiveData.DepositReason.METADATA_LIMIT&&data.view(owner).items().size()<128,"Metadata budget reported wrong reason");hit=true;break;}h.assertTrue(data.deposit(owner,data.revision(owner),item).isEmpty(),"Successful preview did not fit");}
      h.assertTrue(hit,"Metadata budget was not reached");h.succeed();
   }
   @GameTest(template="empty") public static void invalidStaleAndReadOnlyPreviewsLeaveAllDataUntouched(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=UUID.randomUUID();data.ensure(owner);var before=data.save(new CompoundTag());
      h.assertTrue(data.previewDeposit(owner,0,new ItemStack(Items.STONE)).reason()==BookArchiveData.DepositReason.STALE&&data.previewDeposit(owner,1,new ItemStack(Items.STONE,65)).reason()==BookArchiveData.DepositReason.UNSUPPORTED&&data.previewDeposit(UUID.randomUUID(),0,new ItemStack(Items.STONE)).accepted()==0&&data.save(new CompoundTag()).equals(before),"Rejected preview changed owner/source state");
      before.putInt("Version",99);var preserved=BookArchiveData.load(before);h.assertTrue(preserved.previewDeposit(owner,1,new ItemStack(Items.STONE)).reason()==BookArchiveData.DepositReason.READ_ONLY&&preserved.save(new CompoundTag()).equals(before),"Read-only preview modified preserved data");h.succeed();
   }
   @GameTest(template="empty") public static void shiftWithdrawalFillsPartialStackAndLeavesRestInArchive(GameTestHelper h){
      var f=fixture(h);UUID owner=f.actor.getUUID();f.data.deposit(owner,f.data.revision(owner),new ItemStack(Items.DIAMOND,32));var entry=f.data.view(owner).items().get(0);fillInventory(f);f.actor.getInventory().setItem(1,new ItemStack(Items.DIAMOND,60));
      withdraw(f,1,entry.id());h.assertTrue(f.actor.getInventory().getItem(1).getCount()==64&&f.data.view(owner).stored()==28&&f.menu.getCarried().isEmpty(),"Partial Shift withdrawal refused, overdelivered or changed cursor");
      int revision=f.data.revision(owner);withdraw(f,2,entry.id());h.assertTrue(f.data.revision(owner)==revision&&f.data.view(owner).stored()==28,"Full inventory debited remaining stock");f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void partialDeliveryNeverMergesDifferentItemMetadata(GameTestHelper h){
      var f=fixture(h);UUID owner=f.actor.getUUID();var a=named("Archive copy");a.setCount(24);f.data.deposit(owner,f.data.revision(owner),a);var entry=f.data.view(owner).items().get(0);fillInventory(f);var b=named("Different copy");b.setCount(60);f.actor.getInventory().setItem(1,b);var matching=named("Archive copy");matching.setCount(62);f.actor.getInventory().setItem(2,matching);
      withdraw(f,1,entry.id());h.assertTrue(f.actor.getInventory().getItem(1).getCount()==60&&f.actor.getInventory().getItem(2).getCount()==64&&f.data.view(owner).stored()==22&&f.data.view(owner).items().get(0).sample().getHoverName().getString().equals("Archive copy"),"Partial delivery merged metadata variants or lost archive identity");f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void exactExtractionAndPartialDeliveryRespectNativeSixteenStackLimit(GameTestHelper h){
      var f=fixture(h);UUID owner=f.actor.getUUID();for(int i=0;i<2;i++)f.data.deposit(owner,f.data.revision(owner),new ItemStack(Items.SNOWBALL,16));var entry=f.data.view(owner).items().get(0);int revision=f.data.revision(owner);
      h.assertTrue(f.data.withdrawExact(owner,revision,entry.id(),17).isEmpty()&&f.data.revision(owner)==revision&&f.data.view(owner).stored()==32,"Exact extraction accepted a short/oversized native stack");
      fillInventory(f);f.actor.getInventory().setItem(1,new ItemStack(Items.SNOWBALL,14));withdraw(f,1,entry.id());h.assertTrue(f.actor.getInventory().getItem(1).getCount()==16&&f.data.view(owner).stored()==30,"Partial native-16 stack transfer lost quantities");f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void shortExactExtractionCannotDebitRemainingStock(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=UUID.randomUUID();data.ensure(owner);data.deposit(owner,1,new ItemStack(Items.DIAMOND,3));var before=data.save(new CompoundTag());var entry=data.view(owner).items().get(0);
      h.assertTrue(data.withdrawExact(owner,data.revision(owner),entry.id(),4).isEmpty()&&data.save(new CompoundTag()).equals(before),"Short exact extraction debited stock");h.assertTrue(data.withdraw(owner,data.revision(owner),entry.id(),64).getCount()==3&&data.view(owner).stored()==0,"Ordinary extraction lost normal partial-stack behavior");h.succeed();
   }
}
