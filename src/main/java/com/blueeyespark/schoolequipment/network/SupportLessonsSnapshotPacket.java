package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record SupportLessonsSnapshotPacket(UUID bookId,UUID requestId,SupportLessons.View view,String notice,SupportLessons.Kind kind){
   public SupportLessonsSnapshotPacket(UUID bookId,UUID requestId,SupportLessons.View view,String notice){this(bookId,requestId,view,notice,SupportLessons.Kind.HEALER);}
   public SupportLessonsSnapshotPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(view);Objects.requireNonNull(kind);Objects.requireNonNull(notice);notice=ResearchLeads.clean(notice,192);
      if(bookId.equals(SupportLessons.NONE)||requestId.equals(SupportLessons.NONE))throw new IllegalArgumentException("Invalid practical trial identity");
   }
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(SupportLessonsSnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.view.revision());b.writeEnum(p.view.phase());b.writeLong(p.view.acceptedAt());b.writeVarInt(p.view.proofs().size());
      for(var proof:p.view.proofs()){b.writeUUID(proof.victim());b.writeResourceLocation(proof.creature());b.writeResourceLocation(proof.source());b.writeLong(proof.tick());b.writeDouble(proof.amount());}b.writeUtf(p.notice,192);b.writeEnum(p.kind);
   }
   public static SupportLessonsSnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID();int revision=b.readVarInt();var phase=b.readEnum(SupportLessons.Phase.class);long accepted=b.readLong();int count=b.readVarInt();
      if(count<0||count>SupportLessons.TARGET)throw new IllegalArgumentException("Trial proof wire bound");var proofs=new ArrayList<SupportLessons.Proof>();
      for(int i=0;i<count;i++)proofs.add(new SupportLessons.Proof(b.readUUID(),b.readResourceLocation(),b.readResourceLocation(),b.readLong(),b.readDouble()));
      return new SupportLessonsSnapshotPacket(book,request,new SupportLessons.View(revision,phase,accepted,proofs),b.readUtf(192),b.readEnum(SupportLessons.Kind.class));
   }
   public static void handle(SupportLessonsSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.SupportLessonsScreen screen)screen.applySnapshot(p);
      }));context.setPacketHandled(true);
   }
}
