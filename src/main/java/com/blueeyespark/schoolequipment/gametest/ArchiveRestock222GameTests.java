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
public final class ArchiveRestock222GameTests {
   private record F(FakePlayer actor,ArchiveMenu menu,BookArchiveData data){}
   private static F fixture(GameTestHelper h,boolean crafting){
      var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"RestockAudit"));
      UUID id=UUID.randomUUID();var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,id);actor.getInventory().setItem(0,book);
      var vault=BookVaults.get(h.getLevel());h.assertTrue(vault.create(actor.getUUID()),"Vault setup failed");
      if(crafting)h.assertTrue(vault.unlockCrafting(actor.getUUID(),vault.view(actor.getUUID()).revision()),"Crafting setup failed");
      h.assertTrue(BookWorkshopMenus.openArchive(actor,id),"Archive setup failed");
      var f=new F(actor,(ArchiveMenu)actor.containerMenu,BookArchiveData.get(h.getLevel()));if(crafting)f.menu.clickMenuButton(actor,0);return f;
   }
   private static void deposit(F f,ItemStack item){f.data.deposit(f.actor.getUUID(),f.data.revision(f.actor.getUUID()),item);}
   private static ArchiveRequestPacket packet(F f,int sequence,int revision){return new ArchiveRequestPacket(f.menu.containerId,f.menu.session,sequence,ArchiveRequestPacket.Action.RESTOCK_CRAFTING,revision,0,ArchiveGrid.Sort.NAME,"",new UUID(0,0));}
   private static void restock(F f,int sequence){f.menu.request(packet(f,sequence,f.data.revision(f.actor.getUUID())));}
   private static ItemStack input(F f,int i){return f.menu.slots.get(ArchiveMenu.CRAFT_START+i).getItem();}
   private static void seed(F f,int i,ItemStack item){f.menu.slots.get(ArchiveMenu.CRAFT_START+i).set(item);}
   private static long stored(F f){return f.data.view(f.actor.getUUID()).stored();}
   private static ItemStack named(int amount){var stack=new ItemStack(Items.PAPER,amount);stack.setHoverName(Component.literal("Exact seed"));return stack;}

   @GameTest(template="empty") public static void restockMovesOneSetAndNativeCraftingStillConsumesInputs(GameTestHelper h){
      var f=fixture(h,true);deposit(f,new ItemStack(Items.OAK_LOG,3));seed(f,0,new ItemStack(Items.OAK_LOG));restock(f,1);
      h.assertTrue(input(f,0).getCount()==2&&input(f,1).isEmpty()&&stored(f)==2&&f.menu.getCarried().isEmpty(),"Restock changed pattern, cursor or stock incorrectly");
      f.menu.clicked(ArchiveMenu.CRAFT_RESULT,0,ClickType.PICKUP,f.actor);
      h.assertTrue(f.menu.getCarried().is(Items.OAK_PLANKS)&&f.menu.getCarried().getCount()==4&&input(f,0).getCount()==1&&stored(f)==2,"Restock bypassed native crafting consumption");
      f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void repeatedIngredientsRequireCompleteStockBeforeAnyDebit(GameTestHelper h){
      var f=fixture(h,true);deposit(f,new ItemStack(Items.OAK_PLANKS));seed(f,0,new ItemStack(Items.OAK_PLANKS));seed(f,3,new ItemStack(Items.OAK_PLANKS));int revision=f.data.revision(f.actor.getUUID());restock(f,1);
      h.assertTrue(input(f,0).getCount()==1&&input(f,3).getCount()==1&&stored(f)==1&&f.data.revision(f.actor.getUUID())==revision,"Short duplicate ingredient batch partially committed");
      f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void taggedIngredientDoesNotUsePlainVariant(GameTestHelper h){
      var f=fixture(h,true);deposit(f,new ItemStack(Items.PAPER,4));deposit(f,named(3));seed(f,0,named(1));restock(f,1);
      h.assertTrue(input(f,0).getCount()==2&&input(f,0).hasCustomHoverName()&&stored(f)==6,"Restock lost or substituted ingredient identity");
      var plain=f.data.view(f.actor.getUUID()).items().stream().filter(i->!i.sample().hasCustomHoverName()).findFirst().orElseThrow();h.assertTrue(plain.amount()==4,"Plain variant was spent for tagged seed");f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void missingFullOrEmptyPatternsDoNotSpendStorage(GameTestHelper h){
      var f=fixture(h,true);deposit(f,new ItemStack(Items.OAK_LOG,5));restock(f,1);
      h.assertTrue(stored(f)==5,"Empty pattern spent storage");
      h.runAfterDelay(11,()->{seed(f,0,new ItemStack(Items.OAK_LOG));seed(f,1,new ItemStack(Items.DIAMOND));restock(f,2);h.assertTrue(stored(f)==5&&input(f,0).getCount()==1,"Missing ingredient partially filled pattern");
         h.runAfterDelay(11,()->{seed(f,1,ItemStack.EMPTY);seed(f,0,new ItemStack(Items.OAK_LOG,64));restock(f,3);h.assertTrue(stored(f)==5&&input(f,0).getCount()==64,"Full input spent stock or overflowed");f.actor.doCloseContainer();h.succeed();});});
   }
   @GameTest(template="empty") public static void staleReplayAndCursorRequestsCannotRestock(GameTestHelper h){
      var f=fixture(h,true);deposit(f,new ItemStack(Items.OAK_LOG,5));seed(f,0,new ItemStack(Items.OAK_LOG));
      f.menu.request(packet(f,1,f.data.revision(f.actor.getUUID())-1));h.assertTrue(stored(f)==5&&input(f,0).getCount()==1,"Stale request moved stock");
      f.menu.setCarried(new ItemStack(Items.DIAMOND));restock(f,2);h.assertTrue(stored(f)==5&&input(f,0).getCount()==1&&f.menu.getCarried().is(Items.DIAMOND),"Occupied cursor was not preserved");
      f.menu.setCarried(ItemStack.EMPTY);var request=packet(f,3,f.data.revision(f.actor.getUUID()));f.menu.request(request);f.menu.request(request);restock(f,4);
      h.assertTrue(stored(f)==4&&input(f,0).getCount()==2,"Replay or rapid request repeated restock");f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void lockedClosedAndLostBookRequestsKeepCustody(GameTestHelper h){
      var locked=fixture(h,false);deposit(locked,new ItemStack(Items.OAK_LOG,3));restock(locked,1);h.assertTrue(stored(locked)==3,"Locked crafting spent stock");locked.actor.doCloseContainer();
      var f=fixture(h,true);deposit(f,new ItemStack(Items.OAK_LOG,3));f.menu.clickMenuButton(f.actor,1);restock(f,1);h.assertTrue(stored(f)==3,"Closed crafting spent stock");
      f.menu.clickMenuButton(f.actor,0);seed(f,0,new ItemStack(Items.OAK_LOG));f.actor.getInventory().setItem(0,ItemStack.EMPTY);restock(f,2);h.assertTrue(stored(f)==3&&input(f,0).getCount()==1,"Lost book retained restock authority");f.actor.doCloseContainer();h.succeed();
   }
   @GameTest(template="empty") public static void batchCommitPreservesTotalsRevisionAndSaveReload(GameTestHelper h){
      var data=new BookArchiveData();UUID owner=UUID.randomUUID();data.ensure(owner);data.deposit(owner,data.revision(owner),new ItemStack(Items.STONE,5));var entry=data.view(owner).items().get(0);int revision=data.revision(owner);
      var request=List.of(new BookArchiveData.Withdrawal(entry.id(),2),new BookArchiveData.Withdrawal(entry.id(),3));var result=data.withdrawBatchExact(owner,revision,request);
      h.assertTrue(result.size()==2&&result.get(0).getCount()==2&&result.get(1).getCount()==3&&data.view(owner).stored()==0&&data.revision(owner)==revision+1,"Batch totals or revision incorrect");
      h.assertTrue(data.withdrawBatchExact(owner,revision,request).isEmpty(),"Stale batch replay succeeded");
      var reloaded=BookArchiveData.load(data.save(new net.minecraft.nbt.CompoundTag()));h.assertTrue(reloaded.view(owner).stored()==0&&!reloaded.view(owner).readOnly(),"Save reload lost committed batch state");h.succeed();
   }
}
