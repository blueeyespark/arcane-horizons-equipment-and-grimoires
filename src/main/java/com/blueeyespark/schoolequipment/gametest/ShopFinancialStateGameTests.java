package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ShopFinancialStateGameTests {
   private static ItemStack book(){var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());GrimoireData.setInsight(book,1000000);GrimoireShopTransactions.ensureToken(book);return book;}
   private static ItemStack invalid(int variant){
      var book=book();var root=book.getTag().getCompound(GrimoireData.ROOT);
      switch(variant){
         case 0->root.putInt("Format",GrimoireData.FORMAT+1);
         case 1->root.putString("Format","3");
         case 2->root.putInt("Format",-1);
         case 3->book.getTag().putString(GrimoireData.ROOT,"bad root");
         case 4->root.putString("Pages","bad pages");
         case 5->{var pages=new CompoundTag();pages.putInt("test:school",1);root.put("Pages",pages);}
         case 6->{var pages=new CompoundTag();var page=new CompoundTag();page.putString("Sources","bad sources");pages.put("test:school",page);root.put("Pages",pages);}
         case 7->{var pages=new CompoundTag();var page=new CompoundTag();page.putString("LearnedSpells","bad spells");pages.put("test:school",page);root.put("Pages",pages);}
         case 8->root.putString("ArcaneInsight","1000000");
         case 9->root.putInt("ArcaneInsight",-1);
         case 10->root.putInt("InsightEconomyVersion",3);
         case 11->root.putString("InsightEconomyVersion","2");
         case 12->root.putInt("InsightEconomyVersion",-1);
         case 13->root.putString("InsightHistory","bad history");
         case 14->{var history=new ListTag();history.add(StringTag.valueOf("bad row"));root.put("InsightHistory",history);}
         case 15->{var history=new ListTag();var row=new CompoundTag();row.putString("Amount","1");row.putString("Reason","bad amount");history.add(row);root.put("InsightHistory",history);}
         case 16->{var history=new ListTag();var row=new CompoundTag();row.putInt("Amount",1);row.putInt("Reason",1);history.add(row);root.put("InsightHistory",history);}
         case 17->{var history=new ListTag();history.add(new CompoundTag());root.put("InsightHistory",history);}
         case 18->{var history=new ListTag();for(int i=0;i<=BookFinancialState.MAX_HISTORY;i++){var row=new CompoundTag();row.putInt("Amount",1);row.putString("Reason","history");history.add(row);}root.put("InsightHistory",history);}
         default->throw new IllegalArgumentException();
      }return book;
   }
   @GameTest(template="empty") public static void financialGuardRejectsAllUnsupportedShapesWithoutRepair(GameTestHelper h){
      for(int variant=0;variant<19;variant++){var book=invalid(variant);var before=book.save(new CompoundTag());h.assertTrue(!BookFinancialState.supported(book)&&before.equals(book.save(new CompoundTag())),"Unsupported financial shape accepted/rewritten: "+variant);}h.succeed();
   }
   @GameTest(template="empty") public static void freshAndCurrentMasterBooksAreSupportedWithoutCreatingTags(GameTestHelper h){
      for(var book:List.of(new ItemStack(ModItems.MASTER_GRIMOIRE.get()),book())){var before=book.save(new CompoundTag());h.assertTrue(BookFinancialState.supported(book)&&before.equals(book.save(new CompoundTag())),"Valid book rejected or gate created tags");}h.succeed();
   }
   @GameTest(template="empty") public static void nullEmptyAndOtherItemsCannotAuthorizeCheckout(GameTestHelper h){
      h.assertTrue(!BookFinancialState.supported(null)&&!BookFinancialState.supported(ItemStack.EMPTY)&&!BookFinancialState.supported(new ItemStack(Items.BOOK)),"Non-master authorized financial action");h.succeed();
   }
   @GameTest(template="empty") public static void supportedLegacyMigrationValidationOperatesOnlyOnCopy(GameTestHelper h){
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());var root=new CompoundTag();root.putInt("Format",1);var pages=new CompoundTag();pages.put("test:school",new CompoundTag());root.put("Pages",pages);root.putInt("ArcaneInsight",123);book.getOrCreateTag().put(GrimoireData.ROOT,root);var before=book.save(new CompoundTag());
      h.assertTrue(BookFinancialState.supported(book)&&before.equals(book.save(new CompoundTag()))&&!root.getCompound("Pages").getCompound("test:school").contains("Sources"),"Legacy validation mutated original migration fields");h.succeed();
   }
   @GameTest(template="empty") public static void legacyLongHistoryAndExtraFieldsRemainSupported(GameTestHelper h){
      var book=book();var history=new ListTag();for(int i=0;i<30;i++){var row=new CompoundTag();row.putInt("Amount",i%2==0?i:-i);row.putString("Reason","Historical entry");row.putString("Extra","preserve");history.add(row);}book.getTag().getCompound(GrimoireData.ROOT).put("InsightHistory",history);var before=book.save(new CompoundTag());
      h.assertTrue(BookFinancialState.supported(book)&&GrimoireData.insightHistory(book).size()==12&&before.equals(book.save(new CompoundTag())),"Legitimate long history was rejected/mutated");h.succeed();
   }
   @GameTest(template="empty") public static void futureFormatCatalogCannotDeliverWithoutRealDebit(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=invalid(0);var before=book.save(new CompoundTag());var id=BuiltInRegistries.ITEM.getKey(ModItems.ACCESSORY_SLOT_UPGRADE.get());int price=GrimoireRelicShop.find(id).orElseThrow().insightCost();
      var result=GrimoireShopTransactions.buyRelic(player,book,id,GrimoireShopTransactions.token(book),price);
      h.assertTrue(!result.success()&&before.equals(book.save(new CompoundTag()))&&player.getInventory().countItem(ModItems.ACCESSORY_SLOT_UPGRADE.get())==0,"Future book delivered item after detached fake debit");h.succeed();
   }
   @GameTest(template="empty") public static void malformedBooksNeverAuthorizeCatalogueCheckout(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var id=BuiltInRegistries.ITEM.getKey(ModItems.ACCESSORY_SLOT_UPGRADE.get());int price=GrimoireRelicShop.find(id).orElseThrow().insightCost();
      for(int variant=0;variant<19;variant++){var book=invalid(variant);var before=book.save(new CompoundTag());var result=GrimoireShopTransactions.buyRelic(player,book,id,GrimoireShopTransactions.token(book),price);
         h.assertTrue(!result.success()&&before.equals(book.save(new CompoundTag()))&&player.getInventory().countItem(ModItems.ACCESSORY_SLOT_UPGRADE.get())==0,"Malformed checkout mutated financial state: "+variant);
      }h.succeed();
   }
   @GameTest(template="empty") public static void futureFormatCommissionCannotDeliverUsingDetachedDebit(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=invalid(0);var before=book.save(new CompoundTag());var offer=GrimoireCommissionShop.offers().stream().filter(o->o.template()==GrimoireCommissionShop.Template.APPRENTICE_CACHE).findFirst().orElseThrow();
      h.assertTrue(!GrimoireShopTransactions.buyCommission(player,book,offer.id(),GrimoireShopTransactions.token(book),offer.cost()).success()&&before.equals(book.save(new CompoundTag()))&&player.getInventory().isEmpty(),"Future commission delivered without persisted charge");h.succeed();
   }
   @GameTest(template="empty") public static void malformedBooksCannotConsumeBuybackItemsForDetachedCredit(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();
      for(int variant=0;variant<19;variant++){var book=invalid(variant);var before=book.save(new CompoundTag());var stack=new ItemStack(Items.IRON_SWORD);player.getInventory().setItem(1,stack);var nativeBefore=stack.save(new CompoundTag());
         var sale=RelicBuybackService.sell(player,book,1,BuiltInRegistries.ITEM.getKey(Items.IRON_SWORD),RelicBuybackService.fingerprint(stack),RelicBuybackService.quote(stack));
         h.assertTrue(sale.status()==RelicBuybackService.SaleStatus.INVALID_BOOK&&before.equals(book.save(new CompoundTag()))&&nativeBefore.equals(stack.save(new CompoundTag())),"Malformed book consumed equipment for detached credit: "+variant);
      }h.succeed();
   }
   @GameTest(template="empty") public static void currentFinancialStateStillPurchasesAndCreditsExactlyOnce(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book();var id=BuiltInRegistries.ITEM.getKey(ModItems.ACCESSORY_SLOT_UPGRADE.get());int price=GrimoireRelicShop.find(id).orElseThrow().insightCost();
      h.assertTrue(GrimoireShopTransactions.buyRelic(player,book,id,GrimoireShopTransactions.token(book),price).success()&&GrimoireData.insight(book)==1000000-price,"Normal checkout rejected or incorrectly debited");
      var stack=new ItemStack(Items.IRON_SWORD);player.getInventory().setItem(1,stack);int payout=RelicBuybackService.quote(stack);
      h.assertTrue(RelicBuybackService.sell(player,book,1,BuiltInRegistries.ITEM.getKey(Items.IRON_SWORD),RelicBuybackService.fingerprint(stack),payout).success()&&stack.isEmpty()&&GrimoireData.insight(book)==1000000-price+payout,"Normal salvage rejected or incorrectly credited");h.succeed();
   }
   @GameTest(template="empty") public static void supportedMissingBalanceIsNotInventedIntoAvailableFunds(GameTestHelper h){
      var book=book();book.getTag().getCompound(GrimoireData.ROOT).remove("ArcaneInsight");var before=book.save(new CompoundTag());
      h.assertTrue(BookFinancialState.supported(book)&&GrimoireData.insight(book)==0&&!GrimoireShopTransactions.rejection(book,GrimoireShopTransactions.token(book),600,600).isEmpty()&&before.equals(book.save(new CompoundTag())),"Missing balance was invented or mutated during guard");h.succeed();
   }
}
