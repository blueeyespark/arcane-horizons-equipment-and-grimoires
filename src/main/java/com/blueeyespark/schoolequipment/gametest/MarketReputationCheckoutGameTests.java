package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.PurchaseVillagerMarketPacket;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.research.BookMarketReputation;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class MarketReputationCheckoutGameTests {
   private static final ResourceLocation JOB=ResourceLocation.tryParse("minecraft:librarian");
   private static FakePlayer player(GameTestHelper h){return new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"MarketTester"));}
   private static ItemStack book(){var b=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(b,UUID.randomUUID());GrimoireData.setInsight(b,10000);return b;}
   private static CompoundTag row(ItemStack b){return GrimoireData.root(b).getCompound(VillagerInsightMarket.STATE).getCompound(JOB.toString()).getList("Rows",Tag.TAG_COMPOUND).getCompound(0);}
   private static VillagerInsightMarket.Entry seed(GameTestHelper h,ItemStack b,FakePlayer p,int price){
      var row=new CompoundTag();row.putInt("Level",1);row.putInt("Slot",0);row.putUUID("Token",UUID.randomUUID());row.putInt("Factory",0);row.putInt("Insight",price);
      row.put("Offer",new MerchantOffer(new ItemStack(Items.EMERALD,4),new ItemStack(Items.BOOKSHELF),8,2,0F).createTag());
      var rows=new ListTag();rows.add(row);var state=new CompoundTag();state.putLong("Cycle",Math.max(0,h.getLevel().getGameTime())/12000);state.put("Rows",rows);
      var market=new CompoundTag();market.put(JOB.toString(),state);GrimoireData.root(b).put(VillagerInsightMarket.STATE,market);
      return VillagerInsightMarket.snapshot(b,JOB,p).get(0);
   }
   private static void earn(GameTestHelper h,FakePlayer p,int points){var data=BookMarketReputation.get(h.getLevel());for(int i=0;i<points;i++)h.assertTrue(data.recordPurchase(p.getUUID(),UUID.randomUUID(),(i/4)*24000L),"Could not seed earned reputation");}
   private static int points(GameTestHelper h,FakePlayer p){return BookMarketReputation.get(h.getLevel()).view(p.getUUID(),h.getLevel().getGameTime()).points();}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid quoted price accepted");}

   @GameTest(template="empty") public static void staleInsightQuoteConsumesNeitherWalletStockNorCredit(GameTestHelper h){
      var p=player(h);var b=book();var e=seed(h,b,p,1000);var before=b.save(new CompoundTag());
      h.assertTrue(!VillagerInsightMarket.purchase(b,JOB,1,0,e.token(),VillagerInsightMarket.Payment.INSIGHT,p,999).success()
         &&GrimoireData.insight(b)==10000&&p.getInventory().countItem(Items.BOOKSHELF)==0&&points(h,p)==0
         &&row(b).getCompound("Offer").getInt("uses")==0&&before.equals(b.save(new CompoundTag())),"Stale quote changed payment, stock or reputation");h.succeed();
   }
   @GameTest(template="empty") public static void confirmedDiscountMatchesDebitAndJournal(GameTestHelper h){
      var p=player(h);earn(h,p,30);var b=book();var e=seed(h,b,p,1000);
      h.assertTrue(e.insightCost()==980&&VillagerInsightMarket.purchase(b,JOB,1,0,e.token(),VillagerInsightMarket.Payment.INSIGHT,p,e.insightCost()).success(),"Authoritative discounted quote failed");
      var journal=BookTradeJournal.read(b).entries().get(0);
      h.assertTrue(GrimoireData.insight(b)==9020&&journal.insightQuote()==980&&journal.insightPaid()==980&&p.getInventory().countItem(Items.BOOKSHELF)==1,"Discount/journal/debit disagree");h.succeed();
   }
   @GameTest(template="empty") public static void reputationChangeRejectsOldPriceBeforeCharge(GameTestHelper h){
      var p=player(h);var b=book();var e=seed(h,b,p,1000);earn(h,p,10);
      h.assertTrue(!VillagerInsightMarket.purchase(b,JOB,1,0,e.token(),VillagerInsightMarket.Payment.INSIGHT,p,e.insightCost()).success()
         &&GrimoireData.insight(b)==10000&&points(h,p)==10&&p.getInventory().isEmpty(),"Changed reputation silently charged a different price");
      var updated=VillagerInsightMarket.snapshot(b,JOB,p).get(0);
      h.assertTrue(updated.token().equals(e.token())&&updated.insightCost()==990&&VillagerInsightMarket.purchase(b,JOB,1,0,updated.token(),VillagerInsightMarket.Payment.INSIGHT,p,990).success(),"Fresh quote did not recover checkout");h.succeed();
   }
   @GameTest(template="empty") public static void nativeBarterKeepsOriginalAmountsAndNeverChargesInsight(GameTestHelper h){
      var p=player(h);earn(h,p,60);var b=book();var e=seed(h,b,p,1000);p.getInventory().setItem(0,new ItemStack(Items.EMERALD,4));
      h.assertTrue(e.costA().getCount()==4&&e.costA().is(Items.EMERALD)&&e.costB().isEmpty()
         &&VillagerInsightMarket.purchase(b,JOB,1,0,e.token(),VillagerInsightMarket.Payment.ITEMS,p,0).success()
         &&p.getInventory().countItem(Items.EMERALD)==0&&p.getInventory().countItem(Items.BOOKSHELF)==1&&GrimoireData.insight(b)==10000,"Reputation altered native barter terms");h.succeed();
   }
   @GameTest(template="empty") public static void rotatingPurchaseTokensKeepOneReputationCreditForSameRow(GameTestHelper h){
      var p=player(h);var b=book();var first=seed(h,b,p,1000);UUID credit=row(b).getUUID("ReputationToken");
      h.assertTrue(VillagerInsightMarket.purchase(b,JOB,1,0,first.token(),VillagerInsightMarket.Payment.INSIGHT,p,1000).success(),"First row purchase failed");
      var second=VillagerInsightMarket.snapshot(b,JOB,p).get(0);
      h.assertTrue(!second.token().equals(first.token())&&credit.equals(row(b).getUUID("ReputationToken"))&&VillagerInsightMarket.purchase(b,JOB,1,0,second.token(),VillagerInsightMarket.Payment.INSIGHT,p,1000).success()
         &&points(h,p)==1&&p.getInventory().countItem(Items.BOOKSHELF)==2,"Per-purchase token rotation farmed repeat-row reputation");h.succeed();
   }
   @GameTest(template="empty") public static void copiedBooksCannotRepeatSameCreditForSameOwner(GameTestHelper h){
      var p=player(h);var other=player(h);var b=book();var e=seed(h,b,p,1000);var copy=b.copy();
      h.assertTrue(VillagerInsightMarket.purchase(b,JOB,1,0,e.token(),VillagerInsightMarket.Payment.INSIGHT,p,1000).success()
         &&VillagerInsightMarket.purchase(copy,JOB,1,0,e.token(),VillagerInsightMarket.Payment.INSIGHT,p,1000).success()&&points(h,p)==1,"Copied book duplicated owner reputation");
      var current=VillagerInsightMarket.snapshot(copy,JOB,other).get(0);
      h.assertTrue(VillagerInsightMarket.purchase(copy,JOB,1,0,current.token(),VillagerInsightMarket.Payment.INSIGHT,other,1000).success()
         &&points(h,other)==1&&points(h,p)==1,"Owner-scoped reputation leaked across players");h.succeed();
   }
   @GameTest(template="empty") public static void failedPaymentAndTokenReplayCannotAwardCredit(GameTestHelper h){
      var p=player(h);var b=book();var e=seed(h,b,p,1000);
      h.assertTrue(!VillagerInsightMarket.purchase(b,JOB,1,0,e.token(),VillagerInsightMarket.Payment.ITEMS,p,1000).success()&&points(h,p)==0,"Missing native inputs awarded reputation");
      GrimoireData.setInsight(b,0);
      h.assertTrue(!VillagerInsightMarket.purchase(b,JOB,1,0,e.token(),VillagerInsightMarket.Payment.INSIGHT,p,1000).success()&&points(h,p)==0,"Failed Insight payment awarded reputation");
      GrimoireData.setInsight(b,10000);VillagerInsightMarket.purchase(b,JOB,1,0,e.token(),VillagerInsightMarket.Payment.INSIGHT,p,1000);
      h.assertTrue(!VillagerInsightMarket.purchase(b,JOB,1,0,e.token(),VillagerInsightMarket.Payment.INSIGHT,p,1000).success()&&points(h,p)==1,"Replay changed reputation");h.succeed();
   }
   @GameTest(template="empty") public static void restockStartsFreshCreditButSnapshotDoesNotAwardIt(GameTestHelper h){
      var p=player(h);var b=book();seed(h,b,p,1000);UUID before=row(b).getUUID("ReputationToken");
      var state=GrimoireData.root(b).getCompound(VillagerInsightMarket.STATE).getCompound(JOB.toString());state.putLong("Cycle",-1);
      VillagerInsightMarket.snapshot(b,JOB,p);
      h.assertTrue(!before.equals(row(b).getUUID("ReputationToken"))&&points(h,p)==0,"Restock kept old credit or snapshot fabricated purchase progress");h.succeed();
   }
   @GameTest(template="empty") public static void legacyRowsGetStableCreditAndZeroInsightRemainsNativeOnly(GameTestHelper h){
      var p=player(h);var b=book();var e=seed(h,b,p,0);UUID credit=row(b).getUUID("ReputationToken");
      h.assertTrue(!credit.equals(new UUID(0,0))&&e.insightCost()==0&&!VillagerInsightMarket.purchase(b,JOB,1,0,e.token(),VillagerInsightMarket.Payment.INSIGHT,p,0).success()&&points(h,p)==0,"Legacy row or zero-price policy became free reputation");
      h.assertTrue(credit.equals(row(b).getUUID("ReputationToken")),"Ordinary snapshot replaced stable credit");h.succeed();
   }
   @GameTest(template="empty") public static void discountsCannotCrossExistingSalvageFloor(GameTestHelper h){
      var offer=new MerchantOffer(new ItemStack(Items.EMERALD,4),new ItemStack(Items.DIAMOND_SWORD),8,2,0F);
      int floor=RelicBuybackService.quote(offer.getResult())*2+1;
      h.assertTrue(VillagerInsightMarket.discountedPrice(offer,floor,3)==floor&&VillagerInsightMarket.discountedPrice(offer,0,3)==0
         &&VillagerInsightMarket.discountedPrice(offer,floor+1000,3)>=floor,"Reputation discount crossed salvage/native-only safeguards");h.succeed();
   }
   @GameTest(template="empty") public static void quotedPriceRoundTripsAndRejectsWireBounds(GameTestHelper h){
      var packet=new PurchaseVillagerMarketPacket(UUID.randomUUID(),JOB,1,0,UUID.randomUUID(),VillagerInsightMarket.Payment.INSIGHT,970);
      var buffer=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{PurchaseVillagerMarketPacket.encode(packet,buffer);h.assertTrue(packet.equals(PurchaseVillagerMarketPacket.decode(buffer))&&buffer.readableBytes()==0,"Displayed checkout quote changed on wire");}finally{buffer.release();}
      rejects(h,()->new PurchaseVillagerMarketPacket(UUID.randomUUID(),JOB,1,0,UUID.randomUUID(),VillagerInsightMarket.Payment.INSIGHT,-1));
      rejects(h,()->new PurchaseVillagerMarketPacket(UUID.randomUUID(),JOB,1,0,UUID.randomUUID(),VillagerInsightMarket.Payment.INSIGHT,1000001));h.succeed();
   }
   @GameTest(template="empty") public static void unsafeSalvageProviderKeepsOriginalQuoteInsteadOfBreakingBarter(GameTestHelper h){
      var offer=new MerchantOffer(new ItemStack(Items.EMERALD,4),new ItemStack(Items.IRON_SWORD),8,2,0F);
      var calls=new java.util.concurrent.atomic.AtomicInteger();
      java.util.function.ToIntFunction<ItemStack> runtime=stack->{calls.incrementAndGet();throw new IllegalStateException("Unsafe optional durability callback");};
      java.util.function.ToIntFunction<ItemStack> linkage=stack->{calls.incrementAndGet();throw new NoClassDefFoundError("Missing optional provider");};
      h.assertTrue(VillagerInsightMarket.discountedPrice(offer,1000,3,runtime)==1000&&VillagerInsightMarket.discountedPrice(offer,1000,3,linkage)==1000&&calls.get()==2,
         "Unsafe salvage callback escaped or authorized an unverifiable discount");
      h.assertTrue(VillagerInsightMarket.discountedPrice(offer,1000,0,runtime)==1000&&calls.get()==2,"Zero discount invoked an unnecessary provider callback");
      rejects(h,()->VillagerInsightMarket.discountedPrice(offer,1000,3,null));h.succeed();
   }
   @GameTest(template="empty") public static void unquotedLegacyWireCallerCannotBypassInsightConfirmation(GameTestHelper h){
      var p=player(h);var b=book();var e=seed(h,b,p,1000);var old=new PurchaseVillagerMarketPacket(UUID.randomUUID(),JOB,1,0,e.token(),VillagerInsightMarket.Payment.INSIGHT);
      h.assertTrue(!VillagerInsightMarket.purchase(b,JOB,1,0,e.token(),old.payment(),p,old.quotedInsight()).success()
         &&GrimoireData.insight(b)==10000&&points(h,p)==0,"Unquoted network caller silently accepted a positive price");h.succeed();
   }
}
