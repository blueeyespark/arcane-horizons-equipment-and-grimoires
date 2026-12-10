package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.SpecialOrders;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record SpecialOrderSnapshotPacket(UUID bookId,UUID requestId,SpecialOrders.Report report){
   public SpecialOrderSnapshotPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(report);
      if(bookId.equals(SpecialOrders.NONE)||requestId.equals(SpecialOrders.NONE))throw new IllegalArgumentException("Invalid special-order identity");
   }
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(SpecialOrderSnapshotPacket p,FriendlyByteBuf b){
      var r=p.report;b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeUUID(r.token());b.writeUtf(r.provider(),64);b.writeEnum(r.kind());b.writeVarInt(r.lines().size());
      for(var line:r.lines()){b.writeResourceLocation(line.item());b.writeUtf(line.name(),96);b.writeVarInt(line.price());}
      b.writeVarInt(r.fee());b.writeVarInt(r.price());b.writeVarInt(r.balance());b.writeBoolean(r.quoted());b.writeUtf(r.notice(),192);
   }
   public static SpecialOrderSnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID(),token=b.readUUID();String provider=b.readUtf(64);var kind=b.readEnum(SpecialOrders.Package.class);int count=b.readVarInt();
      if(count<0||count>4)throw new IllegalArgumentException("Special-order item bound");var lines=new ArrayList<SpecialOrders.Line>();
      for(int i=0;i<count;i++)lines.add(new SpecialOrders.Line(b.readResourceLocation(),b.readUtf(96),b.readVarInt()));
      return new SpecialOrderSnapshotPacket(book,request,new SpecialOrders.Report(token,provider,kind,lines,b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readBoolean(),b.readUtf(192)));
   }
   public static void handle(SpecialOrderSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.SpecialOrdersScreen screen)screen.applySnapshot(p);
      }));context.setPacketHandled(true);
   }
}
