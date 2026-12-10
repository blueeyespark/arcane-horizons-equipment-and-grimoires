package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** Reads only the requesting player's owned book. Does not initialize/repair a journal. */
public record RequestTradeJournalPacket(UUID bookId,UUID requestId){
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestTradeJournalPacket{Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);}
   public static void encode(RequestTradeJournalPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);}
   public static RequestTradeJournalPacket decode(FriendlyByteBuf b){return new RequestTradeJournalPacket(b.readUUID(),b.readUUID());}
   public static void handle(RequestTradeJournalPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null)return;
         try{GrimoireLocator.findMaster(player,p.bookId).ifPresent(book->{
            if(!BookFinancialState.supported(book)){sendUnavailable(player,p,"Book financial data is unsupported or malformed and is preserved unchanged. No balance or journal snapshot is confirmed.");return;}
            long now=player.level().getGameTime();Long last=REQUESTS.get(player);
            if(last!=null && now>=last && now-last<4){
               sendUnavailable(player,p,"Please wait a moment, then REFRESH the journal.");return;
            }
            REQUESTS.put(player,now);var view=BookTradeJournal.read(book);var shops=BookShopJournal.read(book);
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new TradeJournalSnapshotPacket(p.bookId,p.requestId,GrimoireData.insight(book),view.entries(),GrimoireData.insightHistory(book),view.notice(),shops.entries(),shops.notice()));
         });}catch(RuntimeException|LinkageError unsafeProvider){sendUnavailable(player,p,"Journal unavailable: a provider or saved value could not be read safely. No balance or history is confirmed. Nothing was changed by this read.");}
      });context.setPacketHandled(true);
   }
   private static void sendUnavailable(ServerPlayer player,RequestTradeJournalPacket request,String message){
      ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new TradeJournalSnapshotPacket(request.bookId,request.requestId,0,List.of(),List.of(),message,List.of(),message,false));
   }
}
