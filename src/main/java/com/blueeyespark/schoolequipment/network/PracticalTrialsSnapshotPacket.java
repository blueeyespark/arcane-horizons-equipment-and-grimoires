package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record PracticalTrialsSnapshotPacket(UUID bookId,UUID requestId,PracticalTrials.View view,String notice,PracticalTrials.Kind kind){
   public PracticalTrialsSnapshotPacket(UUID bookId,UUID requestId,PracticalTrials.View view,String notice){this(bookId,requestId,view,notice,PracticalTrials.Kind.FINISHER);}
   public PracticalTrialsSnapshotPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(view);Objects.requireNonNull(kind);Objects.requireNonNull(notice);notice=ResearchLeads.clean(notice,192);
      if(bookId.equals(PracticalTrials.NONE)||requestId.equals(PracticalTrials.NONE))throw new IllegalArgumentException("Invalid practical trial identity");
   }
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(PracticalTrialsSnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.view.revision());b.writeEnum(p.view.phase());b.writeLong(p.view.acceptedAt());b.writeVarInt(p.view.proofs().size());
      for(var proof:p.view.proofs()){b.writeUUID(proof.victim());b.writeResourceLocation(proof.creature());b.writeResourceLocation(proof.spell());b.writeLong(proof.tick());}b.writeUtf(p.notice,192);b.writeEnum(p.kind);
   }
   public static PracticalTrialsSnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID();int revision=b.readVarInt();var phase=b.readEnum(PracticalTrials.Phase.class);long accepted=b.readLong();int count=b.readVarInt();
      if(count<0||count>PracticalTrials.TARGET)throw new IllegalArgumentException("Trial proof wire bound");var proofs=new ArrayList<PracticalTrials.Proof>();
      for(int i=0;i<count;i++)proofs.add(new PracticalTrials.Proof(b.readUUID(),b.readResourceLocation(),b.readResourceLocation(),b.readLong()));
      return new PracticalTrialsSnapshotPacket(book,request,new PracticalTrials.View(revision,phase,accepted,proofs),b.readUtf(192),b.readEnum(PracticalTrials.Kind.class));
   }
   public static void handle(PracticalTrialsSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.PracticalTrialsScreen screen)screen.applySnapshot(p);
      }));context.setPacketHandled(true);
   }
}
