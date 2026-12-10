package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.ArtifactRestoration;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record ArtifactRestorationSnapshotPacket(UUID bookId,UUID requestId,ArtifactRestoration.Report report){
   public ArtifactRestorationSnapshotPacket{Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(report);if(bookId.equals(ArtifactRestoration.NONE)||requestId.equals(ArtifactRestoration.NONE))throw new IllegalArgumentException("Invalid restoration identity");}
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(ArtifactRestorationSnapshotPacket p,FriendlyByteBuf b){
      var r=p.report;b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeUUID(r.token());b.writeUtf(r.item().toString(),192);b.writeUtf(r.name(),96);
      b.writeVarInt(r.damage());b.writeVarInt(r.maximum());b.writeVarInt(r.shards());b.writeVarInt(r.price());b.writeVarInt(r.available());b.writeVarInt(r.balance());b.writeBoolean(r.quoted());b.writeUtf(r.notice(),192);
   }
   public static ArtifactRestorationSnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID(),token=b.readUUID();String raw=b.readUtf(192);var item=ResourceLocation.tryParse(raw);
      if(item==null||item.getPath().isEmpty()||!raw.equals(item.toString()))throw new IllegalArgumentException("Invalid restoration item");
      return new ArtifactRestorationSnapshotPacket(book,request,new ArtifactRestoration.Report(token,item,b.readUtf(96),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readBoolean(),b.readUtf(192)));
   }
   public static void handle(ArtifactRestorationSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.ArtifactRestorationScreen screen)screen.applySnapshot(p);
      }));context.setPacketHandled(true);
   }
}
