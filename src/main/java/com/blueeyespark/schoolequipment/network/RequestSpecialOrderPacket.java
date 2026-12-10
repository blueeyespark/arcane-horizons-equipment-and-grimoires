package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

/** Client supplies category/provider for inspection; confirmation supplies only an opaque token. */
public record RequestSpecialOrderPacket(UUID bookId,UUID requestId,Action action,String provider,SpecialOrders.Package kind,UUID token){
   public enum Action{QUOTE,BUY}
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestSpecialOrderPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);Objects.requireNonNull(provider);Objects.requireNonNull(kind);Objects.requireNonNull(token);
      if(bookId.equals(SpecialOrders.NONE)||requestId.equals(SpecialOrders.NONE)||(action==Action.QUOTE?(!SpecialOrders.validProvider(provider)||!token.equals(SpecialOrders.NONE))
         :(!provider.isEmpty()||kind!=SpecialOrders.Package.ARMOR_SET||token.equals(SpecialOrders.NONE))))throw new IllegalArgumentException("Invalid special-order request");
   }
   public static void encode(RequestSpecialOrderPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeEnum(p.action);b.writeUtf(p.provider,64);b.writeEnum(p.kind);b.writeUUID(p.token);}
   public static RequestSpecialOrderPacket decode(FriendlyByteBuf b){return new RequestSpecialOrderPacket(b.readUUID(),b.readUUID(),b.readEnum(Action.class),b.readUtf(64),b.readEnum(SpecialOrders.Package.class),b.readUUID());}
   public static void handle(RequestSpecialOrderPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null)return;
         try{
            var owned=GrimoireLocator.findMaster(player,p.bookId);if(owned.isEmpty())return;var book=owned.get();long now=player.level().getGameTime();
            Long last=REQUESTS.get(player);SpecialOrders.Report report;
            if(last!=null&&now>=last&&now-last<4)report=SpecialOrders.unavailable("Please wait a moment, then QUOTE again. This request performed no order.");
            else{
               REQUESTS.put(player,now);
               report=p.action==Action.QUOTE?SpecialOrders.preview(player,book,p.bookId,p.provider,p.kind,now)
                  :SpecialOrders.unavailable(SpecialOrders.buy(player,book,p.bookId,p.token,now));
            }
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new SpecialOrderSnapshotPacket(p.bookId,p.requestId,report));
            if(p.action==Action.BUY)GrimoireSync.send(player,book,false);
         }catch(RuntimeException|LinkageError failure){
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new SpecialOrderSnapshotPacket(p.bookId,p.requestId,SpecialOrders.unavailable("Order unavailable. No result is confirmed; inspect inventory and QUOTE again.")));
         }
      });context.setPacketHandled(true);
   }
}
