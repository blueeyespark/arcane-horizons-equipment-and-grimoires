package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ShopJournalTransactionGameTests {
   private static ItemStack book(int balance){var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());GrimoireData.setInsight(book,balance);GrimoireShopTransactions.ensureToken(book);return book;}
   private static ResourceLocation service(){return BuiltInRegistries.ITEM.getKey(ModItems.ACCESSORY_SLOT_UPGRADE.get());}
   private static int cost(){return GrimoireRelicShop.find(service()).orElseThrow().insightCost();}
   private static CompoundTag pause(ItemStack book){var tag=new CompoundTag();tag.putInt("Version",999);tag.putString("Future","preserve");GrimoireData.root(book).put(BookShopJournal.ROOT,tag.copy());return tag;}
   @GameTest(template="empty") public static void catalogueSuccessRecordsExactCheckoutAndOneDeliveredItem(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(2000);var token=GrimoireShopTransactions.token(book);int revision=GrimoireData.revision(book);
      var result=GrimoireShopTransactions.buyRelic(player,book,service(),token,cost());var rows=BookShopJournal.read(book).entries();
      h.assertTrue(result.success()&&rows.size()==1&&rows.get(0).action()==BookShopJournal.Action.CATALOG&&rows.get(0).subject().equals(service())&&rows.get(0).observation().equals(token)
         &&rows.get(0).insightDelta()==-cost()&&rows.get(0).items().size()==1&&rows.get(0).items().get(0).item().equals(service())&&rows.get(0).items().get(0).count()==1
         &&player.getInventory().countItem(ModItems.ACCESSORY_SLOT_UPGRADE.get())==1&&GrimoireData.insight(book)==2000-cost()&&GrimoireData.revision(book)==revision+1,"Successful catalogue checkout lost or duplicated observation/payment/item");h.succeed();
   }
   @GameTest(template="empty") public static void catalogueJournalCapturedReceiptMarkedItemBeforeDeliveryConsumesCount(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(2000);var token=GrimoireShopTransactions.token(book);GrimoireShopTransactions.buyRelic(player,book,service(),token,cost());
      ItemStack delivered=ItemStack.EMPTY;for(int i=0;i<36;i++)if(player.getInventory().getItem(i).is(ModItems.ACCESSORY_SLOT_UPGRADE.get())){delivered=player.getInventory().getItem(i);break;}
      var expected=BookShopJournal.capture(BookShopJournal.Action.CATALOG,service(),-cost(),List.of(delivered),player.level().getGameTime(),token);
      h.assertTrue(expected!=null&&BookShopJournal.read(book).entries().get(0).items().equals(expected.items())&&RelicBuybackService.isOrdered(delivered),"Journal captured empty delivery input or omitted purchase receipt");h.succeed();
   }
   @GameTest(template="empty") public static void catalogueReplayDoesNotAppendOrChargeTwice(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(2000);var token=GrimoireShopTransactions.token(book);GrimoireShopTransactions.buyRelic(player,book,service(),token,cost());var before=book.save(new CompoundTag());
      h.assertTrue(!GrimoireShopTransactions.buyRelic(player,book,service(),token,cost()).success()&&before.equals(book.save(new CompoundTag()))&&BookShopJournal.read(book).entries().size()==1&&player.getInventory().countItem(ModItems.ACCESSORY_SLOT_UPGRADE.get())==1,"Replay modified journal/currency/item");h.succeed();
   }
   @GameTest(template="empty") public static void changedPriceAndInsufficientBalanceNeverCreateJournal(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();for(int balance:new int[]{0,2000}){var book=book(balance);var before=book.save(new CompoundTag());
         var result=GrimoireShopTransactions.buyRelic(player,book,service(),GrimoireShopTransactions.token(book),balance==0?cost():cost()+1);
         h.assertTrue(!result.success()&&BookShopJournal.read(book).entries().isEmpty()&&before.equals(book.save(new CompoundTag())),"Rejected checkout fabricated observation or mutated balance");
      }h.succeed();
   }
   @GameTest(template="empty") public static void unknownCatalogueItemNeverCreatesJournal(GameTestHelper h){
      var player=h.makeMockPlayer();var book=book(2000);var before=book.save(new CompoundTag());
      h.assertTrue(!GrimoireShopTransactions.buyRelic(player,book,new ResourceLocation("test","not_registered"),GrimoireShopTransactions.token(book),0).success()&&BookShopJournal.read(book).entries().isEmpty()&&before.equals(book.save(new CompoundTag())),"Unavailable item recorded transaction");h.succeed();
   }
   @GameTest(template="empty") public static void pausedMalformedJournalDoesNotRefuseCataloguePaymentOrRewriteJournal(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(2000);var preserved=pause(book);
      var result=GrimoireShopTransactions.buyRelic(player,book,service(),GrimoireShopTransactions.token(book),cost());
      h.assertTrue(result.success()&&GrimoireData.insight(book)==2000-cost()&&player.getInventory().countItem(ModItems.ACCESSORY_SLOT_UPGRADE.get())==1&&preserved.equals(GrimoireData.root(book).getCompound(BookShopJournal.ROOT))&&BookShopJournal.read(book).entries().isEmpty(),"Paused journal blocked or altered real transaction");h.succeed();
   }
   @GameTest(template="empty") public static void liveCommissionRecordsAllDeliveredReceiptMarkedResults(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(1000000);
      var offer=GrimoireCommissionShop.offers().stream().filter(o->o.template()==GrimoireCommissionShop.Template.APPRENTICE_CACHE).findFirst().orElseThrow();
      var token=GrimoireShopTransactions.token(book);int revision=GrimoireData.revision(book);var result=GrimoireShopTransactions.buyCommission(player,book,offer.id(),token,offer.cost());var rows=BookShopJournal.read(book).entries();
      h.assertTrue(result.success()&&rows.size()==1&&rows.get(0).action()==BookShopJournal.Action.COMMISSION&&rows.get(0).observation().equals(token)&&rows.get(0).subject().equals(offer.id())&&rows.get(0).insightDelta()==-offer.cost()
         &&rows.get(0).items().size()==result.delivered()&&rows.get(0).items().stream().allMatch(line->line.count()>0)&&GrimoireData.insight(book)==1000000-offer.cost()&&GrimoireData.revision(book)==revision+1,"Commission journal lost pre-delivery results or changed payment");h.succeed();
   }
   @GameTest(template="empty") public static void commissionReplayDoesNotAppendAgain(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(1000000);var offer=GrimoireCommissionShop.offers().stream().filter(o->o.template()==GrimoireCommissionShop.Template.APPRENTICE_CACHE).findFirst().orElseThrow();var token=GrimoireShopTransactions.token(book);
      h.assertTrue(GrimoireShopTransactions.buyCommission(player,book,offer.id(),token,offer.cost()).success(),"Available commission failed");var before=book.save(new CompoundTag());
      h.assertTrue(!GrimoireShopTransactions.buyCommission(player,book,offer.id(),token,offer.cost()).success()&&before.equals(book.save(new CompoundTag()))&&BookShopJournal.read(book).entries().size()==1,"Stale commission appended second observation");h.succeed();
   }
   @GameTest(template="empty") public static void rejectedCommissionPriceLeavesJournalAndBalanceUntouched(GameTestHelper h){
      var player=h.makeMockPlayer();var book=book(1000000);var offer=GrimoireCommissionShop.offers().stream().filter(o->o.template()==GrimoireCommissionShop.Template.APPRENTICE_CACHE).findFirst().orElseThrow();var before=book.save(new CompoundTag());
      h.assertTrue(!GrimoireShopTransactions.buyCommission(player,book,offer.id(),GrimoireShopTransactions.token(book),offer.cost()+1).success()&&before.equals(book.save(new CompoundTag()))&&BookShopJournal.read(book).entries().isEmpty(),"Rejected commission created financial observation");h.succeed();
   }
   @GameTest(template="empty") public static void orderedReturnRecordsExactlyOneItemAndActualCredit(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(100);var stack=new ItemStack(Items.BOOKSHELF,3);RelicBuybackService.markPurchase(stack,600,"test:purchase");player.getInventory().setItem(1,stack);int value=RelicBuybackService.quote(stack);var fingerprint=RelicBuybackService.fingerprint(stack);var sold=stack.copy();sold.setCount(1);
      var result=RelicBuybackService.sell(player,book,1,BuiltInRegistries.ITEM.getKey(Items.BOOKSHELF),fingerprint,value);var rows=BookShopJournal.read(book).entries();
      var expected=BookShopJournal.capture(BookShopJournal.Action.RETURN,BuiltInRegistries.ITEM.getKey(Items.BOOKSHELF),value,List.of(sold),0,UUID.randomUUID());
      h.assertTrue(result.success()&&stack.getCount()==2&&GrimoireData.insight(book)==100+value&&rows.size()==1&&rows.get(0).action()==BookShopJournal.Action.RETURN&&rows.get(0).insightDelta()==value&&rows.get(0).items().equals(expected.items())&&rows.get(0).items().get(0).count()==1,"Return observation recorded original stack count or changed payout");h.succeed();
   }
   @GameTest(template="empty") public static void foundEquipmentSalvageUsesDistinctAction(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(100);var stack=new ItemStack(Items.IRON_SWORD);player.getInventory().setItem(2,stack);int value=RelicBuybackService.quote(stack);
      var sale=RelicBuybackService.sell(player,book,2,BuiltInRegistries.ITEM.getKey(Items.IRON_SWORD),RelicBuybackService.fingerprint(stack),value);var entry=BookShopJournal.read(book).entries().get(0);
      h.assertTrue(sale.success()&&player.getInventory().getItem(2).isEmpty()&&GrimoireData.insight(book)==100+value&&entry.action()==BookShopJournal.Action.SALVAGE&&entry.insightDelta()==value&&entry.items().get(0).count()==1,"Salvage mislabeled purchase return or changed economics");h.succeed();
   }
   @GameTest(template="empty") public static void buybackReplayCannotReuseOriginalFingerprint(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(100);var stack=new ItemStack(Items.BOOKSHELF,2);RelicBuybackService.markPurchase(stack,400,"test:purchase");player.getInventory().setItem(1,stack);int value=RelicBuybackService.quote(stack);var fingerprint=RelicBuybackService.fingerprint(stack);var id=BuiltInRegistries.ITEM.getKey(Items.BOOKSHELF);
      h.assertTrue(RelicBuybackService.sell(player,book,1,id,fingerprint,value).success(),"Initial return failed");var before=book.save(new CompoundTag());
      h.assertTrue(!RelicBuybackService.sell(player,book,1,id,fingerprint,value).success()&&before.equals(book.save(new CompoundTag()))&&stack.getCount()==1&&BookShopJournal.read(book).entries().size()==1,"Return replay duplicated observation/payment");h.succeed();
   }
   @GameTest(template="empty") public static void pausedMalformedJournalDoesNotBlockOrRewriteSalvage(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(100);var preserved=pause(book);var stack=new ItemStack(Items.IRON_SWORD);player.getInventory().setItem(1,stack);int value=RelicBuybackService.quote(stack);
      var sale=RelicBuybackService.sell(player,book,1,BuiltInRegistries.ITEM.getKey(Items.IRON_SWORD),RelicBuybackService.fingerprint(stack),value);
      h.assertTrue(sale.success()&&GrimoireData.insight(book)==100+value&&stack.isEmpty()&&preserved.equals(GrimoireData.root(book).getCompound(BookShopJournal.ROOT))&&BookShopJournal.read(book).entries().isEmpty(),"Paused journal affected salvage authorization");h.succeed();
   }
   @GameTest(template="empty") public static void failedBuybackPriceDoesNotRecordOrConsume(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(100);var stack=new ItemStack(Items.IRON_SWORD);player.getInventory().setItem(1,stack);var before=book.save(new CompoundTag());
      var sale=RelicBuybackService.sell(player,book,1,BuiltInRegistries.ITEM.getKey(Items.IRON_SWORD),RelicBuybackService.fingerprint(stack),RelicBuybackService.quote(stack)+1);
      h.assertTrue(!sale.success()&&stack.getCount()==1&&before.equals(book.save(new CompoundTag()))&&BookShopJournal.read(book).entries().isEmpty(),"Rejected buyback recorded observation or consumed item");h.succeed();
   }
   @GameTest(template="empty") public static void fullInsightBuybackDoesNotRecordOrConsume(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(Integer.MAX_VALUE);var stack=new ItemStack(Items.IRON_SWORD);player.getInventory().setItem(1,stack);var before=book.save(new CompoundTag());
      var sale=RelicBuybackService.sell(player,book,1,BuiltInRegistries.ITEM.getKey(Items.IRON_SWORD),RelicBuybackService.fingerprint(stack),RelicBuybackService.quote(stack));
      h.assertTrue(sale.status()==RelicBuybackService.SaleStatus.INSIGHT_FULL&&stack.getCount()==1&&before.equals(book.save(new CompoundTag()))&&BookShopJournal.read(book).entries().isEmpty(),"Overflow-refused buyback created fake observation");h.succeed();
   }
}
