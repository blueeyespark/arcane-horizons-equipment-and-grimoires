package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.NotebookInteractions;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record NotebookInteractionsSnapshotPacket(UUID bookId,UUID requestId,NotebookInteractions.Report report){
   public NotebookInteractionsSnapshotPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(report);
      if(bookId.equals(GrimoireBuildPlans.NONE)||requestId.equals(GrimoireBuildPlans.NONE))throw new IllegalArgumentException("Invalid reaction snapshot identity");
   }
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(NotebookInteractionsSnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeBoolean(p.report.available());b.writeUtf(p.report.title(),96);b.writeVarInt(p.report.lines().size());for(String line:p.report.lines())b.writeUtf(line,NotebookInteractions.MAX_LINE);
   }
   public static NotebookInteractionsSnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID();boolean available=b.readBoolean();String title=b.readUtf(96);int count=b.readVarInt();if(count<0||count>NotebookInteractions.MAX_LINES)throw new IllegalArgumentException("Reaction report size");
      List<String> lines=new ArrayList<>();for(int i=0;i<count;i++)lines.add(b.readUtf(NotebookInteractions.MAX_LINE));return new NotebookInteractionsSnapshotPacket(book,request,new NotebookInteractions.Report(available,title,lines));
   }
   public static void handle(NotebookInteractionsSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.NotebookInteractionsScreen screen)screen.applySnapshot(p);
      }));context.setPacketHandled(true);
   }
}
