package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.mojang.authlib.GameProfile;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.*;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ShopAudit118GameTests {
   @GameTest(template="empty") public static void unsafeBuybackEntryDoesNotHideUnrelatedEligibleEquipment(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var unsafe=new AtomicBoolean();
      var listener=attach(Items.IRON_SWORD,()->new ICapabilitySerializable<CompoundTag>(){
         public <T> LazyOptional<T> getCapability(Capability<T> cap,net.minecraft.core.Direction side){return LazyOptional.empty();}
         public CompoundTag serializeNBT(){if(unsafe.get())throw new IllegalStateException("buyback listing fixture");return new CompoundTag();}
         public void deserializeNBT(CompoundTag data){}
      });
      try{
         var bad=new ItemStack(Items.IRON_SWORD);bad.getCapability(ForgeCapabilities.ITEM_HANDLER);var good=new ItemStack(Items.STONE_SWORD);
         player.getInventory().setItem(1,bad);player.getInventory().setItem(2,good);unsafe.set(true);
         var entries=RelicBuybackService.entries(player);
         h.assertTrue(entries.size()==1&&entries.get(0).inventorySlot()==2&&entries.get(0).stack().is(Items.STONE_SWORD)&&bad.getCount()==1&&good.getCount()==1,"One unsafe provider hid or consumed unrelated gear");
      }finally{unsafe.set(false);MinecraftForge.EVENT_BUS.unregister(listener);}h.succeed();
   }
   private static ItemStack book(int balance){var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(book,UUID.randomUUID());GrimoireData.setInsight(book,balance);GrimoireShopTransactions.ensureToken(book);return book;}
   private static CompoundTag legacy(int refund){var receipt=new CompoundTag();receipt.putInt("Paid",refund*2);receipt.putInt("Buyback",refund);receipt.putString("Source","test:legacy");receipt.putString("Order",UUID.randomUUID().toString());return receipt;}
   private static Consumer<AttachCapabilitiesEvent<ItemStack>> attach(Item item,Supplier<ICapabilitySerializable<CompoundTag>> factory){
      Consumer<AttachCapabilitiesEvent<ItemStack>> listener=event->{if(event.getObject().is(item))event.addCapability(new ResourceLocation(ArcaneHorizons.MODID,"shop_audit_118"),factory.get());};
      MinecraftForge.EVENT_BUS.addGenericListener(ItemStack.class,listener);return listener;
   }
   private static ICapabilitySerializable<CompoundTag> sharedData(CompoundTag data){return new ICapabilitySerializable<>(){
      public <T> LazyOptional<T> getCapability(Capability<T> cap,net.minecraft.core.Direction side){return LazyOptional.empty();}
      public CompoundTag serializeNBT(){return data;}
      public void deserializeNBT(CompoundTag ignored){}
   };}
   @GameTest(template="empty") public static void unknownReceiptVersionsAndShapesCannotAuthorizeRefunds(GameTestHelper h){
      for(int variant=0;variant<7;variant++){
         var stack=new ItemStack(Items.IRON_SWORD);var receipt=legacy(50);
         switch(variant){case 0->receipt.putInt("Version",999);case 1->receipt.putString("Buyback","50");case 2->receipt.putString("Order","invalid");case 3->receipt.putInt("FutureField",1);case 4->receipt.putInt("Buyback",51);case 5->{receipt=new CompoundTag();receipt.putInt("Version",2);receipt.putInt("Buyback",50);receipt.putInt("FutureField",1);}default->receipt.putInt("Version",1);}
         stack.getOrCreateTag().put(RelicBuybackService.ROOT,receipt);var before=stack.save(new CompoundTag());
         h.assertTrue(RelicBuybackService.quote(stack)==0&&!RelicBuybackService.normalizeStackableReceipt(stack)&&before.equals(stack.save(new CompoundTag())),"Unknown receipt granted a refund or was rewritten: "+variant);
      }h.succeed();
   }
   @GameTest(template="empty") public static void malformedReceiptRootCannotFallBackToConventionalSalvage(GameTestHelper h){
      var stack=new ItemStack(Items.IRON_SWORD);stack.getOrCreateTag().putString(RelicBuybackService.ROOT,"future schema");var before=stack.save(new CompoundTag());
      h.assertTrue(RelicBuybackService.quote(stack)==0&&before.equals(stack.save(new CompoundTag())),"Unknown receipt fell through to salvage");h.succeed();
   }
   @GameTest(template="empty") public static void supportedLegacyAndCanonicalReceiptsStillQuoteNormally(GameTestHelper h){
      var legacy=new ItemStack(Items.IRON_SWORD);legacy.getOrCreateTag().put(RelicBuybackService.ROOT,legacy(50));var canonical=new ItemStack(Items.BOOKSHELF);RelicBuybackService.markPurchase(canonical,100,"test:current");
      h.assertTrue(RelicBuybackService.quote(legacy)==50&&RelicBuybackService.quote(canonical)==50,"Supported receipts lost their refunds");h.succeed();
   }
   @GameTest(template="empty") public static void invalidLegacyRefundCannotBeLaunderedByStackNormalization(GameTestHelper h){
      var stack=new ItemStack(Items.BOOKSHELF);var receipt=legacy(50);receipt.putInt("Buyback",1000);stack.getOrCreateTag().put(RelicBuybackService.ROOT,receipt);var before=stack.save(new CompoundTag());
      h.assertTrue(!RelicBuybackService.normalizeStackableReceipt(stack)&&RelicBuybackService.quote(stack)==0&&before.equals(stack.save(new CompoundTag())),"Invalid legacy refund became canonical payout authority");h.succeed();
   }
   @GameTest(template="empty") public static void unsupportedReceiptSaleKeepsBookAndItem(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(100);var stack=new ItemStack(Items.IRON_SWORD);var receipt=legacy(50);receipt.putInt("Version",999);stack.getOrCreateTag().put(RelicBuybackService.ROOT,receipt);player.getInventory().setItem(1,stack);
      var bookBefore=book.save(new CompoundTag());var itemBefore=stack.save(new CompoundTag());
      var sale=RelicBuybackService.sell(player,book,1,BuiltInRegistries.ITEM.getKey(Items.IRON_SWORD),RelicBuybackService.fingerprint(stack),50);
      h.assertTrue(!sale.success()&&bookBefore.equals(book.save(new CompoundTag()))&&itemBefore.equals(stack.save(new CompoundTag())),"Unsupported receipt was consumed/credited");h.succeed();
   }
   @GameTest(template="empty") public static void unsafeBuybackProviderCannotEscapeOrConsumeBeforeCredit(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(100);var unsafe=new AtomicBoolean();
      var listener=attach(Items.IRON_SWORD,()->new ICapabilitySerializable<CompoundTag>(){
         public <T> LazyOptional<T> getCapability(Capability<T> cap,net.minecraft.core.Direction side){return LazyOptional.empty();}
         public CompoundTag serializeNBT(){if(unsafe.get())throw new IllegalStateException("shop audit provider fixture");var data=new CompoundTag();data.putInt("State",1);return data;}
         public void deserializeNBT(CompoundTag data){}
      });
      try{
         var stack=new ItemStack(Items.IRON_SWORD);stack.getCapability(ForgeCapabilities.ITEM_HANDLER);player.getInventory().setItem(1,stack);String fingerprint=RelicBuybackService.fingerprint(stack);var before=book.save(new CompoundTag());unsafe.set(true);
         var sale=RelicBuybackService.sell(player,book,1,BuiltInRegistries.ITEM.getKey(Items.IRON_SWORD),fingerprint,42);
         h.assertTrue(!sale.success()&&stack.getCount()==1&&before.equals(book.save(new CompoundTag())),"Unsafe provider consumed gear or altered credit");
      }finally{unsafe.set(false);MinecraftForge.EVENT_BUS.unregister(listener);}h.succeed();
   }
   @GameTest(template="empty") public static void stagedDeliveryPreservesNativeMergingAndSplitLimitsWithoutEarlyMutation(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();player.getInventory().setItem(5,new ItemStack(Items.BOOKSHELF,63));var reward=new ItemStack(Items.BOOKSHELF,70);var before=player.getInventory().save(new ListTag());
      var plan=StagedShopDelivery.prepare(player,List.of(reward));h.assertTrue(plan.isPresent()&&before.equals(player.getInventory().save(new ListTag()))&&reward.getCount()==70,"Delivery preparation moved/consumed live items");
      plan.orElseThrow().commit();h.assertTrue(player.getInventory().countItem(Items.BOOKSHELF)==133&&player.getInventory().getItem(5).getCount()==64,"Delivery lost count or skipped compatible merge");
      for(int i=0;i<36;i++)h.assertTrue(player.getInventory().getItem(i).getCount()<=64,"Delivery exceeded native stack size");h.succeed();
   }
   @GameTest(template="empty") public static void stagedDeliveryRejectsDifferentCapabilityStacksWithoutLosingData(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var sequence=new AtomicInteger();
      var listener=attach(Items.BOOKSHELF,()->new ICapabilitySerializable<CompoundTag>(){
         private int variant=sequence.incrementAndGet();
         public <T> LazyOptional<T> getCapability(Capability<T> cap,net.minecraft.core.Direction side){return LazyOptional.empty();}
         public CompoundTag serializeNBT(){var data=new CompoundTag();data.putInt("Variant",variant);return data;}
         public void deserializeNBT(CompoundTag data){variant=data.getInt("Variant");}
      });
      try{
         var existing=new ItemStack(Items.BOOKSHELF,63);existing.getCapability(ForgeCapabilities.ITEM_HANDLER);var reward=new ItemStack(Items.BOOKSHELF);reward.getCapability(ForgeCapabilities.ITEM_HANDLER);
         player.getInventory().setItem(0,existing);for(int i=1;i<36;i++)player.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));var before=player.getInventory().save(new ListTag());
         h.assertTrue(Objects.equals(existing.getTag(),reward.getTag())&&!ItemStack.isSameItemSameTags(existing,reward)&&StagedShopDelivery.prepare(player,List.of(reward)).isEmpty()
            &&before.equals(player.getInventory().save(new ListTag()))&&reward.getCount()==1,"Different native capabilities merged or preparation lost data");
      }finally{MinecraftForge.EVENT_BUS.unregister(listener);}h.succeed();
   }
   @GameTest(template="empty") public static void stagedDeliveryPlanCannotRestoreAnAlreadyConsumedDelivery(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var plan=StagedShopDelivery.prepare(player,List.of(new ItemStack(Items.BOOKSHELF,4))).orElseThrow();
      plan.commit();player.getInventory().setItem(0,ItemStack.EMPTY);var before=player.getInventory().save(new ListTag());boolean rejected=false;
      try{plan.commit();}catch(IllegalStateException expected){rejected=true;}
      h.assertTrue(rejected&&before.equals(player.getInventory().save(new ListTag())),"A repeated delivery plan restored consumed items");h.succeed();
   }
   @GameTest(template="empty") public static void catalogFullInventoryRefusesWithoutDebitingOrRotatingQuote(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(10000);player.getInventory().setItem(0,book);for(int i=1;i<36;i++)player.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));
      var id=BuiltInRegistries.ITEM.getKey(ModItems.ACCESSORY_SLOT_UPGRADE.get());var offer=GrimoireRelicShop.find(id).orElseThrow();var before=player.getInventory().save(new ListTag());UUID token=GrimoireShopTransactions.token(book);
      var result=GrimoireShopTransactions.buyRelic(player,book,id,token,offer.insightCost());
      h.assertTrue(!result.success()&&before.equals(player.getInventory().save(new ListTag()))&&GrimoireShopTransactions.token(book).equals(token),"Full inventory was charged, dropped gear or invalidated unchanged terms");h.succeed();
   }
   @GameTest(template="empty") public static void catalogUsesCompatibleStackRoomWithoutOverwritingLiveBookDebit(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(10000);player.getInventory().setItem(0,book);for(int i=1;i<36;i++)player.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));
      var id=BuiltInRegistries.ITEM.getKey(ModItems.ACCESSORY_SLOT_UPGRADE.get());int price=GrimoireRelicShop.find(id).orElseThrow().insightCost();var upgrades=new ItemStack(ModItems.ACCESSORY_SLOT_UPGRADE.get());
      int limit=upgrades.getMaxStackSize(),existingCount=limit-1;h.assertTrue(existingCount>0,"Fixture requires a stackable catalog item");
      upgrades.setCount(existingCount);RelicBuybackService.markPurchase(upgrades,price*existingCount,"test:earlier");player.getInventory().setItem(2,upgrades);
      var result=GrimoireShopTransactions.buyRelic(player,book,id,GrimoireShopTransactions.token(book),price);
      h.assertTrue(result.success()&&player.getInventory().getItem(2).getCount()==limit&&player.getInventory().getItem(0)==book&&GrimoireData.insight(book)==10000-price,
         "Native merge/payment mismatch: success="+result.success()+", message="+result.message()+", deliveredCount="+player.getInventory().getItem(2).getCount()+", nativeLimit="+limit+", sameBook="+(player.getInventory().getItem(0)==book)+", balance="+GrimoireData.insight(book)+", expectedBalance="+(10000-price));h.succeed();
   }
   @GameTest(template="empty") public static void randomCommissionFullInventoryRefusesBeforePayment(GameTestHelper h){
      var player=h.makeMockPlayer();player.getInventory().clearContent();var book=book(100000);player.getInventory().setItem(0,book);for(int i=1;i<36;i++)player.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));
      var offer=GrimoireCommissionShop.offers().stream().filter(o->o.template()==GrimoireCommissionShop.Template.APPRENTICE_CACHE).findFirst().orElseThrow();var before=player.getInventory().save(new ListTag());
      var result=GrimoireShopTransactions.buyCommission(player,book,offer.id(),GrimoireShopTransactions.token(book),offer.cost());
      h.assertTrue(!result.success()&&before.equals(player.getInventory().save(new ListTag())),"Full inventory random kit was paid or dropped");h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderCapabilityChangesCannotDriftBothSidesOfTheQuote(GameTestHelper h){
      var player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"FrozenOrderTest"));var book=book(900000);player.getInventory().setItem(0,book);UUID id=GrimoireData.bookId(book);var data=new CompoundTag();data.putInt("Variant",1);
      var listener=attach(ModItems.ELDRITCH_HELMET.get(),()->sharedData(data));
      try{
         var q=SpecialOrders.preview(player,book,id,ArcaneHorizons.MODID,SpecialOrders.Package.ARMOR_SET,10);h.assertTrue(q.quoted(),"Provider fixture quote unavailable: "+q.notice());data.putInt("Variant",2);var before=player.getInventory().save(new ListTag());
         String result=SpecialOrders.buy(player,book,id,q.token(),11);
         h.assertTrue(result.contains("changed")&&before.equals(player.getInventory().save(new ListTag())),"Mutable capability drifted the retained quote and authorized a changed package");
      }finally{MinecraftForge.EVENT_BUS.unregister(listener);}h.succeed();
   }
   @GameTest(template="empty") public static void specialOrderStableCapabilitiesRemainPurchasable(GameTestHelper h){
      var player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"StableOrderTest"));var book=book(900000);player.getInventory().setItem(0,book);UUID id=GrimoireData.bookId(book);var data=new CompoundTag();data.putInt("Variant",1);
      var listener=attach(ModItems.ELDRITCH_HELMET.get(),()->sharedData(data));
      try{
         var q=SpecialOrders.preview(player,book,id,ArcaneHorizons.MODID,SpecialOrders.Package.ARMOR_SET,10);String result=SpecialOrders.buy(player,book,id,q.token(),11);
         h.assertTrue(q.quoted()&&result.startsWith("Special Order delivered")&&GrimoireData.insight(book)==900000-q.price(),"Stable initialized provider capabilities blocked a legitimate package");
      }finally{MinecraftForge.EVENT_BUS.unregister(listener);}h.succeed();
   }
}
