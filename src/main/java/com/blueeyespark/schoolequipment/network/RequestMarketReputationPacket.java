package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.research.BookMarketReputation;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.*;

/** Read only the live requesting actor's book-market standing. No client owner or points accepted. */
public record RequestMarketReputationPacket(UUID bookId,UUID requestId) {
   public RequestMarketReputationPacket {
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);
      if(bookId.equals(new UUID(0,0))||requestId.equals(new UUID(0,0)))throw new IllegalArgumentException("Invalid reputation request identity");
   }
   public static void encode(RequestMarketReputationPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);}
   public static RequestMarketReputationPacket decode(FriendlyByteBuf b){return new RequestMarketReputationPacket(b.readUUID(),b.readUUID());}
   public static void handle(RequestMarketReputationPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null)return;
         try{
            if(GrimoireLocator.findMaster(player,p.bookId).isEmpty())return;
            var view=BookMarketReputation.get(player.serverLevel()).view(player.getUUID(),player.level().getGameTime());
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new MarketReputationSnapshotPacket(p.bookId,p.requestId,
               view.points(),view.earnedToday(),view.remaining(),view.discountPercent(),view.rank(),view.readOnly(),
               view.readOnly()?"Reputation data is preserved read-only; no standing is confirmed.":"Player-owned book-market standing. Normal villagers are unchanged."));
         }catch(RuntimeException|LinkageError unavailable){
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new MarketReputationSnapshotPacket(p.bookId,p.requestId,
               0,0,0,0,"Unavailable",true,"Market standing unavailable. REFRESH to verify; no totals are confirmed."));
         }
      });context.setPacketHandled(true);
   }
}
