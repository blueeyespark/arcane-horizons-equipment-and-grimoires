package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.ResearchContracts;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.*;

/** Confirmation contains no item, NBT, material count, balance or price supplied by the client. */
public record RequestArtifactRestorationPacket(UUID bookId,UUID requestId,Action action,UUID token){
   private static final Map<net.minecraft.server.level.ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public enum Action { REQUEST,RESTORE }
   public RequestArtifactRestorationPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(action);Objects.requireNonNull(token);
      if(bookId.equals(ArtifactRestoration.NONE)||requestId.equals(ArtifactRestoration.NONE)||(action==Action.REQUEST?!token.equals(ArtifactRestoration.NONE):token.equals(ArtifactRestoration.NONE)))throw new IllegalArgumentException("Invalid restoration request");
   }
   public static void encode(RequestArtifactRestorationPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeEnum(p.action);b.writeUUID(p.token);}
   public static RequestArtifactRestorationPacket decode(FriendlyByteBuf b){return new RequestArtifactRestorationPacket(b.readUUID(),b.readUUID(),b.readEnum(Action.class),b.readUUID());}
   public static void handle(RequestArtifactRestorationPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->{
         var player=context.getSender();if(player==null)return;
         try{
            var owned=GrimoireLocator.findMaster(player,p.bookId);if(owned.isEmpty())return;var book=owned.get();var contracts=ResearchContracts.get(player.serverLevel());long now=player.level().getGameTime();
            Long last=REQUESTS.get(player);
            if(last!=null&&now>=last&&now-last<4){
               ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new ArtifactRestorationSnapshotPacket(p.bookId,p.requestId,ArtifactRestoration.unavailable("Please wait a moment, then REFRESH. No restoration was performed by this request.")));return;
            }
            REQUESTS.put(player,now);
            String notice=p.action==Action.RESTORE?ArtifactRestoration.restore(player,book,p.bookId,p.token,contracts,now):"";
            var report=ArtifactRestoration.preview(player,book,p.bookId,contracts,now);
            if(!notice.isEmpty())report=new ArtifactRestoration.Report(report.token(),report.item(),report.name(),report.damage(),report.maximum(),report.shards(),report.price(),report.available(),report.balance(),report.quoted(),notice);
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new ArtifactRestorationSnapshotPacket(p.bookId,p.requestId,report));
            if(p.action==Action.RESTORE)GrimoireSync.send(player,book,false);
         }catch(RuntimeException|LinkageError unavailable){
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new ArtifactRestorationSnapshotPacket(p.bookId,p.requestId,ArtifactRestoration.unavailable("Restoration unavailable. No result is confirmed; refresh and inspect your inventory.")));
         }
      });context.setPacketHandled(true);
   }
}
