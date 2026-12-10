package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.ResearchCartography;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

public record ManageCartographyPacket(UUID bookId,UUID requestId,int revision,ResearchCartography.Action action,UUID siteId){
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public static void encode(ManageCartographyPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.revision);b.writeEnum(p.action);b.writeUUID(p.siteId);}
   public static ManageCartographyPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID();int revision=b.readVarInt();
      if(revision<0)throw new IllegalArgumentException("Invalid cartography revision");
      return new ManageCartographyPacket(book,request,revision,b.readEnum(ResearchCartography.Action.class),b.readUUID());
   }
   public static void handle(ManageCartographyPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null)return;
         GrimoireLocator.findMaster(player,p.bookId).ifPresent(book->{
            if(p.action==ResearchCartography.Action.REQUEST){long now=player.level().getGameTime();Long last=REQUESTS.get(player);if(last!=null&&now>=last&&now-last<4)return;REQUESTS.put(player,now);}
            var result=ResearchCartography.change(player,book,p.revision,p.action,p.siteId);
            if(result.changed()){GrimoireData.persistBookId(book,p.bookId);GrimoireSync.send(player,book,false);}
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new CartographySnapshotPacket(p.bookId,p.requestId,ResearchCartography.snapshot(player,book,result.message())));
         });
      });context.setPacketHandled(true);
   }
}
