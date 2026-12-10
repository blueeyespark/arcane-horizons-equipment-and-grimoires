package com.blueeyespark.schoolequipment.network;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.storage.*;
import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.*;
public record IndexFeatureRequestPacket(UUID book,UUID request,IndexFeature feature,boolean purchase,BookUnlockRules.Payment payment,int revision){
   public IndexFeatureRequestPacket{Objects.requireNonNull(book);Objects.requireNonNull(request);Objects.requireNonNull(feature);Objects.requireNonNull(payment);if(book.equals(new UUID(0,0))||request.equals(new UUID(0,0))||revision<0)throw new IllegalArgumentException("Feature request");}
   private static final Map<net.minecraft.server.level.ServerPlayer,Long> LAST=new WeakHashMap<>();
   public static void encode(IndexFeatureRequestPacket p,FriendlyByteBuf b){b.writeUUID(p.book);b.writeUUID(p.request);b.writeEnum(p.feature);b.writeBoolean(p.purchase);b.writeEnum(p.payment);b.writeVarInt(p.revision);}
   public static IndexFeatureRequestPacket decode(FriendlyByteBuf b){return new IndexFeatureRequestPacket(b.readUUID(),b.readUUID(),b.readEnum(IndexFeature.class),b.readBoolean(),b.readEnum(BookUnlockRules.Payment.class),b.readVarInt());}
   public static void handle(IndexFeatureRequestPacket p,Supplier<NetworkEvent.Context> supplier){var context=supplier.get();context.enqueueWork(()->{
      var actor=context.getSender();if(actor==null)return;var data=IndexFeatureAccess.get(actor.serverLevel());boolean authorized=IndexAccess.allowed(actor)&&BookServices.accessible(actor,p.book);String notice="Choose items OR Insight, then hold Shift and unlock. Only the selected payment is spent.";
      long now=actor.level().getGameTime();var last=LAST.get(actor);
      if(!authorized)notice="Earn the Index milestone and carry this book or use its lectern.";
      else if(last!=null&&now>=last&&now-last<4)notice="Please wait briefly, then refresh.";
      else{LAST.put(actor,now);if(p.purchase){boolean owned=data.owned(actor.getUUID(),p.feature);var result=IndexFeatureUnlocks.purchase(actor,p.book,p.feature,p.payment,p.revision,data);notice=result.notice();if(result.success()&&!owned)ResearchLedger.record(actor,ResearchLedger.Domain.ACQUISITION,"index_feature_unlocked",new net.minecraft.resources.ResourceLocation("school_equipment_complements",p.feature.name().toLowerCase(Locale.ROOT)),1,"Server-confirmed feature unlock; payment="+p.payment.name());}}
      var counts=new ArrayList<Integer>();boolean readOnly=!authorized||!data.writable(actor.getUUID());int balance=0;boolean available=false;
      if(authorized&&readOnly)notice="Feature data is read-only or player capacity was reached. Existing records are retained; ask the world host to review access.";
      try{for(var cost:p.feature.costs())counts.add(authorized?BookServices.held(actor,cost.item()):0);if(authorized){var book=BookServices.paymentBook(actor,p.book);available=book.isPresent();balance=book.map(GrimoireData::insight).orElse(0);}}catch(RuntimeException|LinkageError bad){counts=new ArrayList<>(Collections.nCopies(p.feature.costs().size(),0));readOnly=true;notice="Item/provider inspection unavailable; refresh before purchasing.";}
      ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->actor),new IndexFeatureSnapshotPacket(p.book,p.request,p.feature,authorized?data.mask(actor.getUUID()):0,data.revision(actor.getUUID()),readOnly,balance,available,counts,notice));
      if(authorized&&p.purchase&&p.payment==BookUnlockRules.Payment.INSIGHT)BookServices.paymentBook(actor,p.book).ifPresent(book->GrimoireSync.send(actor,book,false));
   });context.setPacketHandled(true);}
}
