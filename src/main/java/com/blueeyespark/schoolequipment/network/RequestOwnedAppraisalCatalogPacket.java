package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

/** Catalogue identities come exclusively from the requesting player's live owned inventory. */
public record RequestOwnedAppraisalCatalogPacket(UUID bookId,UUID requestId) {
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public RequestOwnedAppraisalCatalogPacket {Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);}
   public static void encode(RequestOwnedAppraisalCatalogPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);}
   public static RequestOwnedAppraisalCatalogPacket decode(FriendlyByteBuf b){return new RequestOwnedAppraisalCatalogPacket(b.readUUID(),b.readUUID());}
   public static void handle(RequestOwnedAppraisalCatalogPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null)return;
         OwnedAppraisalSnapshotPacket reply;
         try{
            if(GrimoireLocator.findMaster(player,p.bookId).isEmpty())return;
            long now=player.level().getGameTime();Long last=REQUESTS.get(player);
            boolean throttled=last!=null&&now>=last&&now-last<4;
            if(!throttled)REQUESTS.put(player,now);
            var snapshot=throttled?null:OwnedAppraisalCatalog.capture(player,p.bookId,now);
            reply=throttled?new OwnedAppraisalSnapshotPacket(p.bookId,p.requestId,UUID.randomUUID(),List.of(),"Please wait a moment, then REFRESH your owned-item catalogue.")
               :new OwnedAppraisalSnapshotPacket(p.bookId,p.requestId,snapshot.token(),snapshot.rows(),snapshot.notice());
         }catch(RuntimeException|LinkageError unsafeProvider){reply=new OwnedAppraisalSnapshotPacket(p.bookId,p.requestId,UUID.randomUUID(),List.of(),"Owned-item appraisal is unavailable because a provider could not be read safely. Nothing was changed.");}
         ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),reply);
      });context.setPacketHandled(true);
   }
}
