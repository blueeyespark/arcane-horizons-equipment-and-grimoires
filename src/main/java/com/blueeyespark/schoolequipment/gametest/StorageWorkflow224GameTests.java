package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.network.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class StorageWorkflow224GameTests {
   private record F(FakePlayer actor,ArchiveMenu menu,BookArchiveData data){}
   private static F fixture(GameTestHelper h,boolean crafting){
      var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"WorkflowAudit"));
      UUID id=UUID.randomUUID();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,id);actor.getInventory().setItem(0,book);
      var vault=BookVaults.get(h.getLevel());h.assertTrue(vault.create(actor.getUUID()),"Vault setup failed");
      if(crafting)h.assertTrue(vault.unlockCrafting(actor.getUUID(),vault.view(actor.getUUID()).revision()),"Crafting setup failed");
      h.assertTrue(BookWorkshopMenus.openArchive(actor,id),"Archive setup failed");
      var f=new F(actor,(ArchiveMenu)actor.containerMenu,BookArchiveData.get(h.getLevel()));if(crafting)f.menu.clickMenuButton(actor,0);return f;
   }
   private static void deposit(F f,ItemStack item){f.data.deposit(f.actor.getUUID(),f.data.revision(f.actor.getUUID()),item);}
   private static ArchiveRequestPacket packet(F f,int sequence,int revision){return new ArchiveRequestPacket(f.menu.containerId,f.menu.session,sequence,ArchiveRequestPacket.Action.RESTOCK_CRAFTING_MAX,revision,0,ArchiveGrid.Sort.NAME,"unrelated filter",new UUID(0,0));}
   private static void fill(F f,int sequence){f.menu.request(packet(f,sequence,f.data.revision(f.actor.getUUID())));}
   private static ItemStack input(F f,int i){return f.menu.slots.get(ArchiveMenu.CRAFT_START+i).getItem();}
   private static void seed(F f,int i,ItemStack item){f.menu.slots.get(ArchiveMenu.CRAFT_START+i).set(item);}
   private static long stored(F f){return f.data.view(f.actor.getUUID()).stored();}
   private static ItemStack named(int count){var item=new ItemStack(Items.PAPER,count);item.setHoverName(Component.literal("Keep exact"));return item;}

   @GameTest(template="empty") public static void batchDividesRepeatedIngredientsAndIgnoresSearch(GameTestHelper h){
      var f=fixture(h,true);deposit(f,new ItemStack(Items.OAK_PLANKS,11));seed(f,0,new ItemStack(Items.OAK_PLANKS));seed(f,3,new ItemStack(Items.OAK_PLANKS));int revision=f.data.revision(f.actor.getUUID());fill(f,1);
      h.assertTrue(input(f,0).getCount()==6&&input(f,3).getCount()==6&&input(f,1).isEmpty()&&stored(f)==1&&f.data.revision(f.actor.getUUID())==revision+1,"Batch did not transfer five complete sets atomically");f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void batchHonorsLeastRoomAndNativeCrafting(GameTestHelper h){
      var f=fixture(h,true);deposit(f,new ItemStack(Items.OAK_PLANKS,40));seed(f,0,new ItemStack(Items.OAK_PLANKS,62));seed(f,3,new ItemStack(Items.OAK_PLANKS,2));fill(f,1);
      h.assertTrue(input(f,0).getCount()==64&&input(f,3).getCount()==4&&stored(f)==36,"Grid room was not applied to the whole pattern");
      f.menu.clicked(ArchiveMenu.CRAFT_RESULT,0,ClickType.PICKUP,f.actor);
      h.assertTrue(f.menu.getCarried().is(Items.STICK)&&f.menu.getCarried().getCount()==4&&input(f,0).getCount()==63&&input(f,3).getCount()==3&&stored(f)==36,"Batch bypassed native crafting or spent storage twice");f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void batchKeepsNamedVariantsAndNon64Limits(GameTestHelper h){
      var f=fixture(h,true);deposit(f,new ItemStack(Items.PAPER,64));deposit(f,named(5));deposit(f,new ItemStack(Items.ENDER_PEARL,16));seed(f,0,named(1));seed(f,1,new ItemStack(Items.ENDER_PEARL,14));fill(f,1);
      h.assertTrue(input(f,0).getCount()==3&&input(f,0).hasCustomHoverName()&&input(f,1).getCount()==16,"Batch lost exact identity or native stack size");
      var plain=f.data.view(f.actor.getUUID()).items().stream().filter(i->i.sample().is(Items.PAPER)&&!i.sample().hasCustomHoverName()).findFirst().orElseThrow();h.assertTrue(plain.amount()==64&&stored(f)==81,"Plain stock substituted for named ingredients");f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void batchMissingOrFullPatternNeverPartiallyDebits(GameTestHelper h){
      var f=fixture(h,true);deposit(f,new ItemStack(Items.PAPER,12));seed(f,0,new ItemStack(Items.PAPER));seed(f,1,new ItemStack(Items.DIAMOND));int revision=f.data.revision(f.actor.getUUID());fill(f,1);
      h.assertTrue(stored(f)==12&&input(f,0).getCount()==1&&f.data.revision(f.actor.getUUID())==revision,"Missing material partially debited storage");
      h.runAfterDelay(11,()->{seed(f,1,new ItemStack(Items.PAPER,64));fill(f,2);h.assertTrue(stored(f)==12&&input(f,0).getCount()==1&&f.data.revision(f.actor.getUUID())==revision,"Full slot permitted partial batch");f.actor.doCloseContainer();h.succeed();});
   }
   @GameTest(template="empty") public static void batchStaleReplayAndCursorCannotRepeatTransfer(GameTestHelper h){
      var f=fixture(h,true);deposit(f,new ItemStack(Items.OAK_LOG,7));seed(f,0,new ItemStack(Items.OAK_LOG));f.menu.request(packet(f,1,f.data.revision(f.actor.getUUID())-1));
      f.menu.setCarried(new ItemStack(Items.DIAMOND));fill(f,2);h.assertTrue(stored(f)==7&&input(f,0).getCount()==1&&f.menu.getCarried().is(Items.DIAMOND),"Stale or cursor-blocked batch moved items");
      f.menu.setCarried(ItemStack.EMPTY);var request=packet(f,3,f.data.revision(f.actor.getUUID()));f.menu.request(request);f.menu.request(request);fill(f,4);
      h.assertTrue(stored(f)==0&&input(f,0).getCount()==8,"Replay changed batch custody");f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void batchNeedsCraftingAccessAndCannotBorrowAnotherOwner(GameTestHelper h){
      var locked=fixture(h,false);deposit(locked,new ItemStack(Items.OAK_LOG,8));fill(locked,1);h.assertTrue(stored(locked)==8,"Locked crafting spent storage");locked.actor.doCloseContainer();
      var f=fixture(h,true);seed(f,0,new ItemStack(Items.OAK_LOG));fill(f,1);h.assertTrue(input(f,0).getCount()==1&&stored(f)==0&&stored(locked)==8,"Batch borrowed another owner's stock");
      deposit(f,new ItemStack(Items.OAK_LOG,8));f.actor.getInventory().setItem(0,ItemStack.EMPTY);fill(f,2);h.assertTrue(stored(f)==8&&input(f,0).getCount()==1,"Lost book kept batch authority");f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void batchConservesItemsOnCloseAndReload(GameTestHelper h){
      var f=fixture(h,true);deposit(f,new ItemStack(Items.OAK_LOG,64));deposit(f,new ItemStack(Items.OAK_LOG,6));seed(f,0,new ItemStack(Items.OAK_LOG));fill(f,1);h.assertTrue(input(f,0).getCount()==64&&stored(f)==7,"Maximum batch overflowed stack");f.actor.doCloseContainer();
      var reload=BookArchiveData.load(f.data.save(new net.minecraft.nbt.CompoundTag()));long inventory=0;for(var item:f.actor.getInventory().items)if(item.is(Items.OAK_LOG))inventory+=item.getCount();
      h.assertTrue(inventory==64&&reload.view(f.actor.getUUID()).stored()==7&&!reload.view(f.actor.getUUID()).readOnly(),"Closing or reloading lost actual ingredients");h.succeed();
   }
}
