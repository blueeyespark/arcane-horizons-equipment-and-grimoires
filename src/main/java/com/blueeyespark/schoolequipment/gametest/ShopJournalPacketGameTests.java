package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ShopJournalPacketGameTests {
   private static ResourceLocation id(String text){return ResourceLocation.tryParse(text);}
   private static BookShopJournal.Entry entry(){return new BookShopJournal.Entry(20,UUID.randomUUID(),BookShopJournal.Action.COMMISSION,id("test:kit"),-100,List.of(new BookShopJournal.Line(id("minecraft:bookshelf"),12,UUID.randomUUID())));}
   private static TradeJournalSnapshotPacket packet(List<BookShopJournal.Entry> shops){return new TradeJournalSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),500,List.of(),List.of(),"Market notice",shops,"Shop notice");}
   private static FriendlyByteBuf buffer(){return new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Malformed shop snapshot accepted");}
   private static void header(FriendlyByteBuf b,int shopCount){b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeVarInt(0);b.writeUtf("");b.writeVarInt(0);b.writeVarInt(0);b.writeVarInt(shopCount);}
   @GameTest(template="empty") public static void shopHistoryRoundTripsExactItemsAndDelta(GameTestHelper h){var p=packet(List.of(entry()));var b=buffer();try{TradeJournalSnapshotPacket.encode(p,b);h.assertTrue(p.equals(TradeJournalSnapshotPacket.decode(b))&&b.readableBytes()==0,"Shop terms or UUID changed on wire");}finally{b.release();}h.succeed();}
   @GameTest(template="empty") public static void consumedAndWrongJournalRequestsCannotMatch(GameTestHelper h){var p=packet(List.of());h.assertTrue(p.matches(p.bookId(),p.requestId())&&!p.matches(p.bookId(),null)&&!p.matches(p.bookId(),UUID.randomUUID())&&!p.matches(UUID.randomUUID(),p.requestId()),"Stale journal identity matched");h.succeed();}
   @GameTest(template="empty") public static void legacyConstructorDefaultsToAvailableEmptyShopHistory(GameTestHelper h){var p=new TradeJournalSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),3,List.of(),List.of(),"Legacy");h.assertTrue(p.available()&&p.shops().isEmpty()&&!p.shopNotice().isEmpty(),"Legacy constructor invented shop history");h.succeed();}
   @GameTest(template="empty") public static void shopHistoryDefensivelyCopiesAndBoundsRows(GameTestHelper h){var list=new ArrayList<>(List.of(entry()));var p=packet(list);list.clear();rejects(h,()->p.shops().clear());h.assertTrue(p.shops().size()==1,"Caller mutated shop rows");rejects(h,()->packet(Collections.nCopies(25,entry())));h.succeed();}
   @GameTest(template="empty") public static void unavailableSnapshotCannotCarryConfirmedValues(GameTestHelper h){var b=UUID.randomUUID();var r=UUID.randomUUID();var p=new TradeJournalSnapshotPacket(b,r,0,List.of(),List.of(),"Unavailable",List.of(),"Unavailable",false);h.assertTrue(!p.available()&&p.matches(b,r),"Unavailable status lost");rejects(h,()->new TradeJournalSnapshotPacket(b,r,1,List.of(),List.of(),"",List.of(),"",false));rejects(h,()->new TradeJournalSnapshotPacket(b,r,0,List.of(),List.of(),"",List.of(entry()),"",false));h.succeed();}
   @GameTest(template="empty") public static void unavailableSnapshotWireRemainsUnconfirmed(GameTestHelper h){var p=new TradeJournalSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),0,List.of(),List.of(),"No confirmed balance",List.of(),"No confirmed history",false);var b=buffer();try{TradeJournalSnapshotPacket.encode(p,b);h.assertTrue(p.equals(TradeJournalSnapshotPacket.decode(b)),"Unavailable wire implied confirmed zero balance");}finally{b.release();}h.succeed();}
   @GameTest(template="empty") public static void shopNoticeIsSanitizedAndBounded(GameTestHelper h){var p=new TradeJournalSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),0,List.of(),List.of(),"",List.of(),"\u00a7c\n\u202e"+"x".repeat(400));h.assertTrue(p.shopNotice().length()<=256&&!p.shopNotice().contains("\u00a7")&&!p.shopNotice().contains("\n")&&!p.shopNotice().contains("\u202e"),"Unsafe shop notice reached renderer");h.succeed();}
   @GameTest(template="empty") public static void oversizedShopWireCountRejectedBeforeRows(GameTestHelper h){for(int count:new int[]{-1,25,Integer.MAX_VALUE}){var b=buffer();try{header(b,count);rejects(h,()->TradeJournalSnapshotPacket.decode(b));}finally{b.release();}}h.succeed();}
   @GameTest(template="empty") public static void oversizedShopItemCountRejectedBeforeItems(GameTestHelper h){var b=buffer();try{header(b,1);b.writeVarLong(1);b.writeUUID(UUID.randomUUID());b.writeEnum(BookShopJournal.Action.COMMISSION);b.writeUtf("test:kit");b.writeInt(-1);b.writeVarInt(17);rejects(h,()->TradeJournalSnapshotPacket.decode(b));}finally{b.release();}h.succeed();}
   @GameTest(template="empty") public static void emptyShopSubjectCannotDecode(GameTestHelper h){var b=buffer();try{header(b,1);b.writeVarLong(1);b.writeUUID(UUID.randomUUID());b.writeEnum(BookShopJournal.Action.COMMISSION);b.writeUtf("test:");rejects(h,()->TradeJournalSnapshotPacket.decode(b));}finally{b.release();}h.succeed();}
}
