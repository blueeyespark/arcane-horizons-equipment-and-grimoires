package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record CartographySnapshotPacket(UUID bookId,UUID requestId,ResearchCartography.Snapshot snapshot){
   public boolean matches(UUID book,UUID request,int minimumRevision){return request!=null&&bookId.equals(book)&&requestId.equals(request)&&snapshot.revision()>=minimumRevision;}
   public static void encode(CartographySnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);var s=p.snapshot;b.writeVarInt(s.revision());b.writeResourceLocation(s.dimension());b.writeBlockPos(s.playerPosition());b.writeUtf(s.notice(),256);
      b.writeVarInt(s.sites().size());for(var site:s.sites()){b.writeUUID(site.id());b.writeUtf(site.title(),96);b.writeResourceLocation(site.dimension());b.writeBlockPos(site.position());b.writeEnum(site.status());b.writeVarInt(site.contribution());}
      b.writeVarInt(s.pins().size());for(var id:s.pins())b.writeUUID(id);
   }
   private static int bounded(FriendlyByteBuf b,int min,int max){int n=b.readVarInt();if(n<min||n>max)throw new IllegalArgumentException("Invalid cartography bound");return n;}
   public static CartographySnapshotPacket decode(FriendlyByteBuf b){
      var book=b.readUUID();var request=b.readUUID();int revision=bounded(b,0,Integer.MAX_VALUE);var dimension=b.readResourceLocation();var position=b.readBlockPos();var notice=b.readUtf(256);
      int count=bounded(b,0,ResearchCartography.MAX_SITES);List<ResearchCartography.Site> sites=new ArrayList<>();
      for(int i=0;i<count;i++)sites.add(new ResearchCartography.Site(b.readUUID(),b.readUtf(96),b.readResourceLocation(),b.readBlockPos(),b.readEnum(ResearchSiteStatus.class),bounded(b,1,Integer.MAX_VALUE)));
      int pins=bounded(b,0,ResearchCartography.MAX_PINS);List<UUID> ids=new ArrayList<>();for(int i=0;i<pins;i++)ids.add(b.readUUID());
      return new CartographySnapshotPacket(book,request,new ResearchCartography.Snapshot(revision,dimension,position,sites,ids,notice));
   }
   public static void handle(CartographySnapshotPacket p,Supplier<NetworkEvent.Context> supplier){var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
      if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.CartographyScreen screen)screen.apply(p);
   }));context.setPacketHandled(true);}
}
