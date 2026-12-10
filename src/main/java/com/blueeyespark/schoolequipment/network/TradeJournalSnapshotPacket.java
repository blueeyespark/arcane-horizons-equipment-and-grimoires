package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record TradeJournalSnapshotPacket(UUID bookId,UUID requestId,int balance,List<BookTradeJournal.Entry> trades,
                                         List<GrimoireData.InsightEntry> insight,String notice,
                                         List<BookShopJournal.Entry> shops,String shopNotice,boolean available){
   public TradeJournalSnapshotPacket(UUID bookId,UUID requestId,int balance,List<BookTradeJournal.Entry> trades,List<GrimoireData.InsightEntry> insight,String notice){
      this(bookId,requestId,balance,trades,insight,notice,List.of(),"No retained relic-order observations in this snapshot.",true);
   }
   public TradeJournalSnapshotPacket(UUID bookId,UUID requestId,int balance,List<BookTradeJournal.Entry> trades,List<GrimoireData.InsightEntry> insight,String notice,List<BookShopJournal.Entry> shops,String shopNotice){
      this(bookId,requestId,balance,trades,insight,notice,shops,shopNotice,true);
   }
   public TradeJournalSnapshotPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);
      if(balance<0 || trades.size()>24 || insight.size()>12 || shops.size()>BookShopJournal.MAX_ENTRIES
            || !available && (balance!=0 || !trades.isEmpty() || !insight.isEmpty() || !shops.isEmpty()))throw new IllegalArgumentException("Invalid journal snapshot bounds");
      trades=List.copyOf(trades);insight=insight.stream().map(e->new GrimoireData.InsightEntry(e.amount(),clean(e.reason(),192))).toList();notice=clean(notice,512);
      shops=List.copyOf(shops);shopNotice=clean(shopNotice,256);
   }
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   private static String clean(String value,int max){
      if(value==null)return "";StringBuilder out=new StringBuilder();
      for(int i=0;i<value.length() && out.length()<max;i++){char c=value.charAt(i);if(c=='\u00a7'){if(i+1<value.length())i++;continue;}
         out.append(Character.isISOControl(c) || Character.getType(c)==Character.FORMAT?' ':c);}
      return out.toString();
   }
   public static void encode(TradeJournalSnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.balance);b.writeUtf(p.notice,512);b.writeVarInt(p.trades.size());
      for(var e:p.trades){b.writeLong(e.time());b.writeResourceLocation(e.profession());b.writeVarInt(e.level());b.writeEnum(e.payment());
         b.writeResourceLocation(e.result());b.writeVarInt(e.count());b.writeResourceLocation(e.inputA());b.writeVarInt(e.amountA());
         b.writeResourceLocation(e.inputB());b.writeVarInt(e.amountB());b.writeVarInt(e.insightQuote());b.writeUUID(e.variant());}
      b.writeVarInt(p.insight.size());for(var e:p.insight){b.writeInt(e.amount());b.writeUtf(e.reason(),192);}
      b.writeVarInt(p.shops.size());
      for(var e:p.shops){b.writeVarLong(e.time());b.writeUUID(e.observation());b.writeEnum(e.action());b.writeUtf(e.subject().toString(),192);b.writeInt(e.insightDelta());b.writeVarInt(e.items().size());
         for(var item:e.items()){b.writeUtf(item.item().toString(),192);b.writeVarInt(item.count());b.writeUUID(item.variant());}}
      b.writeUtf(p.shopNotice,256);b.writeBoolean(p.available);
   }
   private static int count(FriendlyByteBuf b,int max){int n=b.readVarInt();if(n<0 || n>max)throw new IllegalArgumentException("Invalid journal size");return n;}
   public static TradeJournalSnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID();int balance=b.readVarInt();String notice=b.readUtf(512);int n=count(b,24);
      List<BookTradeJournal.Entry> trades=new ArrayList<>();
      for(int i=0;i<n;i++)trades.add(new BookTradeJournal.Entry(b.readLong(),b.readResourceLocation(),b.readVarInt(),b.readEnum(VillagerInsightMarket.Payment.class),
         b.readResourceLocation(),b.readVarInt(),b.readResourceLocation(),b.readVarInt(),b.readResourceLocation(),b.readVarInt(),b.readVarInt(),b.readUUID()));
      n=count(b,12);List<GrimoireData.InsightEntry> insight=new ArrayList<>();for(int i=0;i<n;i++)insight.add(new GrimoireData.InsightEntry(b.readInt(),b.readUtf(192)));
      n=count(b,BookShopJournal.MAX_ENTRIES);List<BookShopJournal.Entry> shops=new ArrayList<>();
      for(int i=0;i<n;i++){
         long time=b.readVarLong();UUID observation=b.readUUID();var action=b.readEnum(BookShopJournal.Action.class);var subject=id(b);int delta=b.readInt();
         int itemCount=count(b,BookShopJournal.MAX_ITEMS);List<BookShopJournal.Line> items=new ArrayList<>();
         for(int j=0;j<itemCount;j++)items.add(new BookShopJournal.Line(id(b),b.readVarInt(),b.readUUID()));
         shops.add(new BookShopJournal.Entry(time,observation,action,subject,delta,items));
      }
      return new TradeJournalSnapshotPacket(book,request,balance,trades,insight,notice,shops,b.readUtf(256),b.readBoolean());
   }
   private static net.minecraft.resources.ResourceLocation id(FriendlyByteBuf b){
      var id=net.minecraft.resources.ResourceLocation.tryParse(b.readUtf(192));
      if(id==null||id.getPath().isEmpty())throw new IllegalArgumentException("Invalid shop journal ID");return id;
   }
   public static void handle(TradeJournalSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.TradeJournalScreen screen)screen.apply(p);
      }));context.setPacketHandled(true);
   }
}
