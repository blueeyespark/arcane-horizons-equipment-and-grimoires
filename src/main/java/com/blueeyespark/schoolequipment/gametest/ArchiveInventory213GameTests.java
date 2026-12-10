package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.network.*;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class ArchiveInventory213GameTests {
   private record F(FakePlayer actor,ArchiveMenu menu,BookArchiveData data){}
   private static F fixture(GameTestHelper h){
      var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"InventoryAudit"));
      UUID id=UUID.randomUUID();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,id);actor.getInventory().setItem(0,book);
      h.assertTrue(BookVaults.get(h.getLevel()).create(actor.getUUID())&&BookWorkshopMenus.openArchive(actor,id),"Archive setup failed");
      return new F(actor,(ArchiveMenu)actor.containerMenu,BookArchiveData.get(h.getLevel()));
   }
   private static ItemStack named(String label,int count){var item=new ItemStack(Items.PAPER,count);item.setHoverName(Component.literal(label));return item;}
   private static ArchiveRequestPacket packet(F f,int sequence,ArchiveRequestPacket.Action action,int revision){return new ArchiveRequestPacket(f.menu.containerId,f.menu.session,sequence,action,revision,0,ArchiveGrid.Sort.NAME,"",new UUID(0,0));}
   private static void send(F f,int sequence,ArchiveRequestPacket.Action action){f.menu.request(packet(f,sequence,action,f.data.revision(f.actor.getUUID())));}
   private static long stored(F f){return f.data.view(f.actor.getUUID()).stored();}

   @GameTest(template="empty") public static void quickStackUsesExactVariantsAndKeepsHotbarEquipmentAndUnmatchedItems(GameTestHelper h){
      var f=fixture(h);UUID owner=f.actor.getUUID();f.data.deposit(owner,f.data.revision(owner),named("Keep variant",1));
      f.actor.getInventory().setItem(1,named("Keep variant",4));f.actor.getInventory().setItem(9,named("Keep variant",12));f.actor.getInventory().setItem(10,named("Other variant",6));f.actor.getInventory().setItem(11,new ItemStack(Items.DIAMOND,7));
      f.actor.getInventory().offhand.set(0,named("Keep variant",3));send(f,1,ArchiveRequestPacket.Action.QUICK_STACK);
      h.assertTrue(stored(f)==13&&f.data.view(owner).items().size()==1&&f.actor.getInventory().getItem(9).isEmpty(),"Quick Stack missed the matching exact variant");
      h.assertTrue(f.actor.getInventory().getItem(1).getCount()==4&&f.actor.getInventory().offhand.get(0).getCount()==3&&f.actor.getInventory().getItem(10).getCount()==6&&f.actor.getInventory().getItem(11).getCount()==7,"Quick Stack touched hotbar, offhand or unmatched variants");
      f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void depositInventoryKeepsUnsupportedBooksAndMovesLegalNativeStacks(GameTestHelper h){
      var f=fixture(h);var spareBook=f.actor.getInventory().getItem(0).copy();f.actor.getInventory().setItem(9,spareBook);f.actor.getInventory().setItem(10,new ItemStack(Items.SNOWBALL,16));f.actor.getInventory().setItem(11,new ItemStack(Items.STONE,64));f.actor.getInventory().setItem(8,new ItemStack(Items.DIAMOND,8));
      send(f,1,ArchiveRequestPacket.Action.DEPOSIT_INVENTORY);
      h.assertTrue(stored(f)==80&&f.actor.getInventory().getItem(10).isEmpty()&&f.actor.getInventory().getItem(11).isEmpty(),"Main inventory legal stacks did not move");
      h.assertTrue(!f.actor.getInventory().getItem(9).isEmpty()&&!f.actor.getInventory().getItem(0).isEmpty()&&f.actor.getInventory().getItem(8).getCount()==8,"Bulk deposit consumed a Grimoire or hotbar items");
      f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void bulkDepositLeavesExactRemaindersWhenCapacityRunsOut(GameTestHelper h){
      var f=fixture(h);UUID owner=f.actor.getUUID();for(int i=0;i<63;i++)f.data.deposit(owner,f.data.revision(owner),new ItemStack(Items.STONE,64));f.data.deposit(owner,f.data.revision(owner),new ItemStack(Items.STONE,60));
      f.actor.getInventory().setItem(9,new ItemStack(Items.STONE,12));f.actor.getInventory().setItem(10,new ItemStack(Items.STONE,7));
      send(f,1,ArchiveRequestPacket.Action.DEPOSIT_INVENTORY);
      h.assertTrue(stored(f)==4096&&f.actor.getInventory().getItem(9).getCount()==8&&f.actor.getInventory().getItem(10).getCount()==7,"Capacity-limited bulk deposit lost remainders");
      f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void staleBulkIntentsAndOccupiedCursorLeaveCustodyUntouched(GameTestHelper h){
      var f=fixture(h);UUID owner=f.actor.getUUID();f.actor.getInventory().setItem(9,new ItemStack(Items.DIAMOND,12));int revision=f.data.revision(owner);
      f.menu.request(packet(f,1,ArchiveRequestPacket.Action.DEPOSIT_INVENTORY,revision-1));
      h.assertTrue(stored(f)==0&&f.actor.getInventory().getItem(9).getCount()==12,"Stale bulk intent moved inventory");
      f.menu.setCarried(new ItemStack(Items.STONE,3));send(f,2,ArchiveRequestPacket.Action.DEPOSIT_INVENTORY);
      h.assertTrue(stored(f)==0&&f.actor.getInventory().getItem(9).getCount()==12&&f.menu.getCarried().getCount()==3,"Bulk deposit changed cursor custody");
      f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void replayAndRapidBulkPacketsCannotRepeatTransfers(GameTestHelper h){
      var f=fixture(h);f.actor.getInventory().setItem(9,new ItemStack(Items.DIAMOND,5));var first=packet(f,1,ArchiveRequestPacket.Action.DEPOSIT_INVENTORY,f.data.revision(f.actor.getUUID()));f.menu.request(first);
      f.actor.getInventory().setItem(9,new ItemStack(Items.DIAMOND,3));f.menu.request(first);send(f,2,ArchiveRequestPacket.Action.DEPOSIT_INVENTORY);
      h.assertTrue(stored(f)==5&&f.actor.getInventory().getItem(9).getCount()==3,"Replay or rapid bulk request repeated a transfer");
      h.runAfterDelay(11,()->{send(f,3,ArchiveRequestPacket.Action.DEPOSIT_INVENTORY);h.assertTrue(stored(f)==8&&f.actor.getInventory().getItem(9).isEmpty(),"Bulk transfer did not recover after cooldown");f.actor.doCloseContainer();h.succeed();});
   }
   @GameTest(template="empty") public static void emptyQuickStackAndLostBookAccessNeverDepositMainInventory(GameTestHelper h){
      var f=fixture(h);f.actor.getInventory().setItem(9,new ItemStack(Items.DIAMOND,8));send(f,1,ArchiveRequestPacket.Action.QUICK_STACK);
      h.assertTrue(stored(f)==0&&f.actor.getInventory().getItem(9).getCount()==8,"Empty Quick Stack became deposit-all");
      f.actor.getInventory().setItem(0,ItemStack.EMPTY);send(f,2,ArchiveRequestPacket.Action.DEPOSIT_INVENTORY);
      h.assertTrue(stored(f)==0&&f.actor.getInventory().getItem(9).getCount()==8,"Lost book access retained bulk-transfer authority");f.actor.doCloseContainer();h.succeed();
   }
}
