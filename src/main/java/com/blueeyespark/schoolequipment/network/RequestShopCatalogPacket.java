package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public record RequestShopCatalogPacket(UUID bookId) {
   private static final java.util.Map<net.minecraft.world.entity.player.Player,Long> REQUESTS=new java.util.WeakHashMap<>();
   public static void encode(RequestShopCatalogPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);}
   public static RequestShopCatalogPacket decode(FriendlyByteBuf b){return new RequestShopCatalogPacket(b.readUUID());}
   public static void handle(RequestShopCatalogPacket p,Supplier<NetworkEvent.Context> supplier){
      var c=supplier.get();c.enqueueWork(()->{
         var player=c.getSender();if(player==null)return;
         GrimoireLocator.findMaster(player,p.bookId).ifPresent(book->{
            long now=player.level().getGameTime();Long last=REQUESTS.get(player);
            if(last!=null&&now>=last&&now-last<10L)return;
            REQUESTS.put(player,now);GrimoireData.persistBookId(book,p.bookId);ShopCatalogSnapshotPacket.send(player,book);
         });
      });c.setPacketHandled(true);
   }
}
