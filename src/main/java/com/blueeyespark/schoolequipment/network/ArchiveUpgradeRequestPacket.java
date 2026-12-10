package com.blueeyespark.schoolequipment.network;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.*;
/** Active menu/session and authenticated actor only; the client never supplies a price or owner. */
public record ArchiveUpgradeRequestPacket(int menu,UUID session,UUID request,ArchiveCapacityTier target,int revision,boolean purchase){
   private static final Map<net.minecraft.server.level.ServerPlayer,BookServiceRequestBudget> LAST=new WeakHashMap<>();
   public ArchiveUpgradeRequestPacket{Objects.requireNonNull(session);Objects.requireNonNull(request);Objects.requireNonNull(target);if(menu<0||menu>100||revision<0||request.equals(new UUID(0,0)))throw new IllegalArgumentException("Upgrade request");}
   public static void encode(ArchiveUpgradeRequestPacket p,FriendlyByteBuf b){b.writeVarInt(p.menu);b.writeUUID(p.session);b.writeUUID(p.request);b.writeEnum(p.target);b.writeVarInt(p.revision);b.writeBoolean(p.purchase);}
   public static ArchiveUpgradeRequestPacket decode(FriendlyByteBuf b){return new ArchiveUpgradeRequestPacket(b.readVarInt(),b.readUUID(),b.readUUID(),b.readEnum(ArchiveCapacityTier.class),b.readVarInt(),b.readBoolean());}
   public static void handle(ArchiveUpgradeRequestPacket p,Supplier<NetworkEvent.Context> supplier){var c=supplier.get();c.enqueueWork(()->{var actor=c.getSender();if(actor==null||!(actor.containerMenu instanceof ArchiveMenu menu)||menu.containerId!=p.menu||!menu.session.equals(p.session)||!menu.stillValid(actor))return;
      long now=actor.level().getGameTime();String notice="Each purchase adds capacity. Every expansion size is repeatable.";
      if(!LAST.computeIfAbsent(actor,key->new BookServiceRequestBudget()).accept(p.purchase?BookServiceRequestBudget.Kind.UPDATE:BookServiceRequestBudget.Kind.VIEW,now))notice="Please wait briefly, then refresh the quote.";
      else{if(p.purchase){var result=ArchiveCapacityShop.purchase(actor,menu.book,p.target,p.revision);notice=result.notice();if(result.success()){GrimoireSync.send(actor,BookServices.paymentBook(actor,menu.book).orElseThrow(),false);menu.broadcastChanges();}}}
      var view=BookArchiveData.get(actor.serverLevel()).view(actor.getUUID());var financial=BookServices.paymentBook(actor,menu.book);
      var packet=new ArchiveUpgradeSnapshotPacket(p.menu,p.session,p.request,view.tier(),p.target,view.revision(),view.stored(),view.items().size(),view.readOnly(),financial.map(com.blueeyespark.schoolequipment.grimoire.GrimoireData::insight).orElse(0),financial.isPresent(),IndexFeatureAccess.get(actor.serverLevel()).owned(actor.getUUID(),IndexFeature.INSIGHT_SHOP),p.target.purchasePrice(),notice,view.capacity());
      ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->actor),packet);
   });c.setPacketHandled(true);}
}
