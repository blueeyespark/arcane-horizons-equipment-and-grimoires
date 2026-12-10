package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.mojang.authlib.GameProfile;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class StorageUnlock223GameTests {
   private record F(FakePlayer actor,UUID book,BookArchiveData archive,BookVaults vault,IndexFeatureAccess features){}
   private static F fixture(GameTestHelper h){
      var actor=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"StoredUnlock"));var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());UUID id=UUID.randomUUID();GrimoireData.persistBookId(book,id);GrimoireData.addInsight(book,1000);actor.getInventory().setItem(0,book);
      IndexAccess.get(h.getLevel()).earn(actor.getUUID(),new IndexAccess.Progress(10,4));var vault=BookVaults.get(h.getLevel());h.assertTrue(vault.create(actor.getUUID()),"Vault setup failed");var archive=BookArchiveData.get(h.getLevel());h.assertTrue(archive.ensure(actor.getUUID()),"Archive setup failed");return new F(actor,id,archive,vault,new IndexFeatureAccess());
   }
   private static void store(F f,ItemStack stack){f.archive.deposit(f.actor.getUUID(),f.archive.revision(f.actor.getUUID()),stack);}
   private static long stored(F f){return f.archive.view(f.actor.getUUID()).stored();}
   private static BookServices.Result unlock(F f,int revision){return IndexFeatureUnlocks.purchase(f.actor,f.book,IndexFeature.BUILD_PLANNING,BookUnlockRules.Payment.ITEMS,revision,f.features);}
   @GameTest(template="empty") public static void indexUnlockCanSpendStorageOnlyAndReplayCannotSpendAgain(GameTestHelper h){
      var f=fixture(h);store(f,new ItemStack(Items.PAPER,8));store(f,new ItemStack(Items.AMETHYST_SHARD,4));h.assertTrue(BookServices.held(f.actor,Items.PAPER)==8,"Stored material not recognized");
      h.assertTrue(unlock(f,0).success()&&stored(f)==0&&f.features.owned(f.actor.getUUID(),IndexFeature.BUILD_PLANNING)&&GrimoireData.insight(f.actor.getInventory().getItem(0))==1000,"Storage-only unlock failed or also charged Insight");
      store(f,new ItemStack(Items.PAPER,8));h.assertTrue(unlock(f,0).success()&&stored(f)==8,"Owned unlock replay spent storage");h.succeed();
   }
   @GameTest(template="empty") public static void mixedPaymentUsesInventoryFirstAndOnlyTheStorageRemainder(GameTestHelper h){
      var f=fixture(h);f.actor.getInventory().setItem(9,new ItemStack(Items.PAPER,3));f.actor.getInventory().setItem(10,new ItemStack(Items.AMETHYST_SHARD,4));store(f,new ItemStack(Items.PAPER,12));store(f,new ItemStack(Items.AMETHYST_SHARD,7));
      h.assertTrue(BookServices.held(f.actor,Items.PAPER)==15&&unlock(f,0).success(),"Combined material count or payment failed");
      h.assertTrue(f.actor.getInventory().getItem(9).isEmpty()&&f.actor.getInventory().getItem(10).isEmpty()&&stored(f)==14,"Inventory-first exact remainder was not preserved");h.succeed();
   }
   @GameTest(template="empty") public static void missingAndStaleUnlocksDoNotPartiallySpendEitherSource(GameTestHelper h){
      var f=fixture(h);f.actor.getInventory().setItem(9,new ItemStack(Items.PAPER,3));store(f,new ItemStack(Items.PAPER,5));store(f,new ItemStack(Items.AMETHYST_SHARD,3));
      int revision=f.archive.revision(f.actor.getUUID());h.assertTrue(!unlock(f,0).success()&&stored(f)==8&&f.archive.revision(f.actor.getUUID())==revision&&f.actor.getInventory().getItem(9).getCount()==3&&!f.features.owned(f.actor.getUUID(),IndexFeature.BUILD_PLANNING),"Short unlock partially spent resources");
      store(f,new ItemStack(Items.AMETHYST_SHARD));h.assertTrue(!unlock(f,1).success()&&stored(f)==9&&f.actor.getInventory().getItem(9).getCount()==3,"Stale entitlement request spent materials");h.succeed();
   }
   @GameTest(template="empty") public static void failedGrantLeavesPreparedArchiveAndInventoryUntouched(GameTestHelper h){
      var f=fixture(h);f.actor.getInventory().setItem(9,new ItemStack(Items.PAPER,2));store(f,new ItemStack(Items.PAPER,8));var called=new AtomicBoolean();int revision=f.archive.revision(f.actor.getUUID());
      var result=UnlockMaterials.pay(f.actor,List.of(new BookServices.Cost(Items.PAPER,8)),()->{called.set(true);return false;});
      h.assertTrue(called.get()&&!result.success()&&stored(f)==8&&f.archive.revision(f.actor.getUUID())==revision&&f.actor.getInventory().getItem(9).getCount()==2,"Rejected grant committed a prepared debit");h.succeed();
   }
   @GameTest(template="empty") public static void namedTaggedEquippedAndOtherOwnersItemsStayProtected(GameTestHelper h){
      var f=fixture(h);var named=new ItemStack(Items.PAPER,8);named.setHoverName(Component.literal("Keep"));store(f,named);f.actor.getInventory().armor.set(0,new ItemStack(Items.PAPER,8));
      UUID stranger=UUID.randomUUID();f.archive.ensure(stranger);f.archive.deposit(stranger,f.archive.revision(stranger),new ItemStack(Items.PAPER,8));store(f,new ItemStack(Items.AMETHYST_SHARD,4));
      h.assertTrue(BookServices.held(f.actor,Items.PAPER)==0&&!unlock(f,0).success()&&stored(f)==12&&f.archive.view(stranger).stored()==8&&f.actor.getInventory().armor.get(0).getCount()==8,"Protected or foreign-owner items counted or spent");h.succeed();
   }
   @GameTest(template="empty") public static void workshopUnlockUsesStoredMaterialsAndPersistsWithExactCosts(GameTestHelper h){
      var f=fixture(h);store(f,new ItemStack(Items.CRAFTING_TABLE));store(f,new ItemStack(Items.IRON_INGOT,4));store(f,new ItemStack(Items.AMETHYST_SHARD,4));
      var result=BookServices.unlock(f.actor,f.book,BookServices.Service.CRAFTING,f.vault.view(f.actor.getUUID()).revision(),BookServices.RULE_VERSION,f.vault);
      h.assertTrue(result.success()&&f.vault.view(f.actor.getUUID()).crafting()&&stored(f)==0,"Workshop did not pay from archive");
      h.assertTrue(BookVaults.load(f.vault.save(new CompoundTag())).view(f.actor.getUUID()).crafting()&&BookArchiveData.load(f.archive.save(new CompoundTag())).view(f.actor.getUUID()).stored()==0,"Unlock or storage debit did not survive reload");h.succeed();
   }
   @GameTest(template="empty") public static void snapshotCountsSaturateSafelyAndStorageRemainsIntact(GameTestHelper h){
      var f=fixture(h);for(int i=0;i<40;i++)store(f,new ItemStack(Items.PAPER,64));
      int count=BookServices.held(f.actor,Items.PAPER);h.assertTrue(count==2304&&UnlockMaterials.display(count).equals("2,304+")&&stored(f)==2560,"Snapshot ceiling overflowed or changed storage");h.succeed();
   }
   @GameTest(template="empty") public static void duplicateCostsCannotReuseInventoryOrStorageAndMissingAccessCannotSpend(GameTestHelper h){
      var f=fixture(h);f.actor.getInventory().setItem(9,new ItemStack(Items.PAPER,3));store(f,new ItemStack(Items.PAPER,2));var granted=new AtomicBoolean();
      var result=UnlockMaterials.pay(f.actor,List.of(new BookServices.Cost(Items.PAPER,3),new BookServices.Cost(Items.PAPER,3)),()->{granted.set(true);return true;});
      h.assertTrue(!result.success()&&!granted.get()&&stored(f)==2&&f.actor.getInventory().getItem(9).getCount()==3,"Duplicate costs reused a source");
      store(f,new ItemStack(Items.PAPER,8));store(f,new ItemStack(Items.AMETHYST_SHARD,4));f.actor.getInventory().setItem(0,ItemStack.EMPTY);h.assertTrue(!unlock(f,0).success()&&stored(f)==14,"Lost book access spent archive materials");h.succeed();
   }
}
