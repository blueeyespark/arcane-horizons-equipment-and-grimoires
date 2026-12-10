package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class TradeJournalGameTests{
   private static final ResourceLocation JOB=ResourceLocation.tryParse("minecraft:librarian");
   private static ItemStack book(){var b=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.persistBookId(b,UUID.randomUUID());GrimoireData.setInsight(b,1000);return b;}
   private static VillagerInsightMarket.Entry offer(int inputs,int price){return new VillagerInsightMarket.Entry(JOB,1,0,UUID.randomUUID(),new ItemStack(Items.BOOKSHELF),new ItemStack(Items.EMERALD,inputs),ItemStack.EMPTY,price,8,0,2,0);}
   private static BookTradeJournal.Entry observation(long time){return BookTradeJournal.capture(offer(4,100),VillagerInsightMarket.Payment.ITEMS,time);}
   private static VillagerInsightMarket.Entry seed(GameTestHelper h,ItemStack book){
      var row=new CompoundTag();row.putInt("Level",1);row.putInt("Slot",0);row.putUUID("Token",UUID.randomUUID());row.putInt("Factory",0);row.putInt("Insight",100);
      row.put("Offer",new MerchantOffer(new ItemStack(Items.EMERALD,4),new ItemStack(Items.BOOKSHELF),8,2,0F).createTag());
      var rows=new ListTag();rows.add(row);var state=new CompoundTag();state.putLong("Cycle",Math.max(0,h.getLevel().getGameTime())/12000);state.put("Rows",rows);
      var market=new CompoundTag();market.put(JOB.toString(),state);GrimoireData.root(book).put(VillagerInsightMarket.STATE,market);
      return VillagerInsightMarket.snapshot(book,JOB,h.makeMockPlayer()).get(0);
   }
   @GameTest(template="empty") public static void successfulNativeTradeRecordsActualPaymentAndOriginalOutput(GameTestHelper h){
      var p=h.makeMockPlayer();var b=book();var row=seed(h,b);p.getInventory().setItem(0,new ItemStack(Items.EMERALD,4));int balance=GrimoireData.insight(b);
      h.assertTrue(VillagerInsightMarket.purchase(b,JOB,1,0,row.token(),VillagerInsightMarket.Payment.ITEMS,p).success(),"Native fixture failed");
      var entries=BookTradeJournal.read(b).entries();var e=entries.get(0);
      h.assertTrue(entries.size()==1 && e.result().toString().equals("minecraft:bookshelf") && e.count()==1 && e.amountA()==4
         && e.payment()==VillagerInsightMarket.Payment.ITEMS && e.insightQuote()==100 && e.insightPaid()==0 && GrimoireData.insight(b)==balance,"Native payment was misrecorded as an Insight debit");h.succeed();
   }
   @GameTest(template="empty") public static void insightTradeRecordsPaidPriceAndDoesNotChargeNativeInputs(GameTestHelper h){
      var p=h.makeMockPlayer();var b=book();var row=seed(h,b);p.getInventory().setItem(8,new ItemStack(Items.EMERALD,20));
      h.assertTrue(VillagerInsightMarket.purchase(b,JOB,1,0,row.token(),VillagerInsightMarket.Payment.INSIGHT,p).success(),"Insight fixture failed");
      var e=BookTradeJournal.read(b).entries().get(0);
      h.assertTrue(e.insightPaid()==100 && e.payment()==VillagerInsightMarket.Payment.INSIGHT && p.getInventory().countItem(Items.EMERALD)==20
         && GrimoireData.insight(b)==900,"Journal/checkout conflated alternative payments");h.succeed();
   }
   @GameTest(template="empty") public static void failedPaymentsAndReplayedTokensDoNotCreateHistory(GameTestHelper h){
      var p=h.makeMockPlayer();var b=book();var row=seed(h,b);
      h.assertTrue(!VillagerInsightMarket.purchase(b,JOB,1,0,row.token(),VillagerInsightMarket.Payment.ITEMS,p).success() && BookTradeJournal.read(b).entries().isEmpty(),"Failed trade recorded as complete");
      VillagerInsightMarket.purchase(b,JOB,1,0,row.token(),VillagerInsightMarket.Payment.INSIGHT,p);
      h.assertTrue(!VillagerInsightMarket.purchase(b,JOB,1,0,row.token(),VillagerInsightMarket.Payment.INSIGHT,p).success()
         && BookTradeJournal.read(b).entries().size()==1 && GrimoireData.insight(b)==900,"Replay duplicated history or spending");h.succeed();
   }
   @GameTest(template="empty") public static void journalPersistsNewestFirstAndDropsOnlyOldestBeyondBound(GameTestHelper h){
      var b=book();for(int i=0;i<30;i++)h.assertTrue(BookTradeJournal.append(b,observation(i)),"Append failed");
      var reloaded=ItemStack.of(b.save(new CompoundTag()));var before=reloaded.save(new CompoundTag());var view=BookTradeJournal.read(reloaded);
      h.assertTrue(view.entries().size()==24 && view.entries().get(0).time()==29 && view.entries().get(23).time()==6
         && before.equals(reloaded.save(new CompoundTag())),"Persistence/order/bounds failed or read mutated book");h.succeed();
   }
   @GameTest(template="empty") public static void priceComparisonUsesSameVariantDespiteChangedQuantitiesAndPayment(GameTestHelper h){
      var old=BookTradeJournal.capture(offer(4,100),VillagerInsightMarket.Payment.ITEMS,10);
      var current=BookTradeJournal.capture(offer(5,120),VillagerInsightMarket.Payment.INSIGHT,20);
      h.assertTrue(current.variant().equals(old.variant()) && BookTradeJournal.previous(List.of(current,old),0)==old
         && current.insightQuote()-old.insightQuote()==20 && current.amountA()-old.amountA()==1,"Price grouping changed with input quantities/payment or lost actual quote changes");h.succeed();
   }
   @GameTest(template="empty") public static void differentNativeNbtAndResultQuantitiesDoNotSharePriceGroup(GameTestHelper h){
      var a=offer(4,100);var namedResult=a.result().copy();namedResult.setHoverName(Component.literal("Variant"));
      var b=new VillagerInsightMarket.Entry(JOB,1,0,UUID.randomUUID(),namedResult,a.costA(),a.costB(),100,8,0,2,0);
      var first=BookTradeJournal.capture(a,VillagerInsightMarket.Payment.ITEMS,0);var second=BookTradeJournal.capture(b,VillagerInsightMarket.Payment.ITEMS,1);
      var larger=a.result().copy();larger.setCount(2);var c=new VillagerInsightMarket.Entry(JOB,1,0,UUID.randomUUID(),larger,a.costA(),a.costB(),100,8,0,2,0);
      h.assertTrue(!first.variant().equals(second.variant()) && BookTradeJournal.previous(List.of(second,first),0)==null
         && !first.variant().equals(BookTradeJournal.capture(c,VillagerInsightMarket.Payment.ITEMS,2).variant()),"Different native variants/results conflated in price history");h.succeed();
   }
   @GameTest(template="empty") public static void futureAndExtraJournalFieldsArePreservedAndNotOverwritten(GameTestHelper h){
      for(boolean future:List.of(true,false)){
         var b=book();BookTradeJournal.append(b,observation(1));var root=GrimoireData.root(b).getCompound(BookTradeJournal.ROOT);
         if(future)root.putInt("Version",99);else root.putString("FutureField","preserve");var before=b.save(new CompoundTag());
         h.assertTrue(BookTradeJournal.read(b).entries().isEmpty() && !BookTradeJournal.append(b,observation(2)) && before.equals(b.save(new CompoundTag())),"Unknown journal schema overwritten");
      }h.succeed();
   }
   @GameTest(template="empty") public static void malformedEntryDoesNotGetRewrittenDuringAppendOrRead(GameTestHelper h){
      var b=book();BookTradeJournal.append(b,observation(1));var list=GrimoireData.root(b).getCompound(BookTradeJournal.ROOT).getList("Entries",Tag.TAG_COMPOUND);
      list.getCompound(0).putString("Count","wrong type");var before=b.save(new CompoundTag());
      h.assertTrue(BookTradeJournal.read(b).entries().isEmpty() && BookTradeJournal.read(b).notice().contains("malformed")
         && !BookTradeJournal.append(b,observation(2)) && before.equals(b.save(new CompoundTag())),"Malformed entry repaired/dropped silently");h.succeed();
   }
   @GameTest(template="empty") public static void malformedJournalDoesNotBlockOrRepeatAnOtherwiseValidPurchase(GameTestHelper h){
      var p=h.makeMockPlayer();var b=book();var row=seed(h,b);var future=new CompoundTag();future.putInt("Version",99);future.putString("NativeFixture","preserve");
      GrimoireData.root(b).put(BookTradeJournal.ROOT,future);var before=future.copy();
      h.assertTrue(VillagerInsightMarket.purchase(b,JOB,1,0,row.token(),VillagerInsightMarket.Payment.INSIGHT,p).success()
         && GrimoireData.insight(b)==900 && p.getInventory().countItem(Items.BOOKSHELF)==1
         && before.equals(GrimoireData.root(b).getCompound(BookTradeJournal.ROOT)),"Journal failure blocked/duplicated payment or rewrote future data");h.succeed();
   }
   @GameTest(template="empty") public static void matchingVariantDigestAloneDoesNotConflateDifferentItemTerms(GameTestHelper h){
      var first=observation(1);var other=new BookTradeJournal.Entry(2,JOB,1,first.payment(),ResourceLocation.tryParse("minecraft:stone"),1,
         first.inputA(),first.amountA(),first.inputB(),first.amountB(),first.insightQuote(),first.variant());
      h.assertTrue(BookTradeJournal.previous(List.of(other,first),0)==null,"Same digest with different item IDs produced a false price comparison");h.succeed();
   }
   @GameTest(template="empty") public static void absentJournalReadAndCopiedJournalNeverGrantOrSpendAnything(GameTestHelper h){
      var b=book();var before=b.save(new CompoundTag());h.assertTrue(BookTradeJournal.read(b).entries().isEmpty() && before.equals(b.save(new CompoundTag())),"Absent journal initialized on read");
      BookTradeJournal.append(b,observation(1));var copy=b.copy();var copyBefore=copy.save(new CompoundTag());
      BookTradeJournal.read(copy);h.assertTrue(GrimoireData.insight(copy)==1000 && copyBefore.equals(copy.save(new CompoundTag())),"Copied history produced rewards, refunds or mutation");h.succeed();
   }
   @GameTest(template="empty") public static void retainedInsightTotalsUseLongArithmeticIncludingMinInteger(GameTestHelper h){
      var totals=InsightJournalTotals.of(List.of(new GrimoireData.InsightEntry(Integer.MAX_VALUE,"a"),new GrimoireData.InsightEntry(Integer.MAX_VALUE,"b"),
         new GrimoireData.InsightEntry(Integer.MIN_VALUE,"c"),new GrimoireData.InsightEntry(Integer.MIN_VALUE,"d")));
      h.assertTrue(totals.earned()==4294967294L && totals.spent()==4294967296L && totals.retained()==4,"Recent earned/spent totals overflowed");h.succeed();
   }
   @GameTest(template="empty") public static void insightReaderBoundsLegacyDataWithoutMutatingIt(GameTestHelper h){
      var b=book();var history=new ListTag();for(int i=0;i<30;i++){var t=new CompoundTag();t.putInt("Amount",i);t.putString("Reason","entry "+i);history.add(t);}
      GrimoireData.root(b).put("InsightHistory",history);var before=b.save(new CompoundTag());var read=GrimoireData.insightHistory(b);
      h.assertTrue(read.size()==12 && read.get(0).amount()==18 && read.get(11).amount()==29 && before.equals(b.save(new CompoundTag())),"Legacy history was unbounded or mutated on read");h.succeed();
   }
   @GameTest(template="empty") public static void journalPacketRetainsCorrelationAndExactBoundedTerms(GameTestHelper h){
      var packet=new TradeJournalSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),1000,List.of(observation(1)),List.of(new GrimoireData.InsightEntry(-100,"Trade")),"Snapshot");
      var buf=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());try{
         TradeJournalSnapshotPacket.encode(packet,buf);h.assertTrue(packet.equals(TradeJournalSnapshotPacket.decode(buf)),"Journal snapshot lost identity/terms");buf.clear();
         var request=new RequestTradeJournalPacket(packet.bookId(),packet.requestId());RequestTradeJournalPacket.encode(request,buf);
         h.assertTrue(request.equals(RequestTradeJournalPacket.decode(buf)),"Journal request lost correlation");
      }finally{buf.release();}h.succeed();
   }
   @GameTest(template="empty") public static void oversizedJournalPacketsAreRejectedAndTextIsSanitized(GameTestHelper h){
      boolean rejected=false;try{new TradeJournalSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),0,Collections.nCopies(25,observation(1)),List.of(),"");}
      catch(IllegalArgumentException expected){rejected=true;}
      var packet=new TradeJournalSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),0,List.of(),List.of(new GrimoireData.InsightEntry(1,"\u00a7c\n"+"x".repeat(1000))),"z".repeat(2000));
      h.assertTrue(rejected && packet.notice().length()==512 && packet.insight().get(0).reason().length()<=192
         && !packet.insight().get(0).reason().contains("\u00a7") && !packet.insight().get(0).reason().contains("\n"),"Unbounded/formatted journal content reached the client");h.succeed();
   }
}
