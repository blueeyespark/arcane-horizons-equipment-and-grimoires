package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record PlanMaterialsSnapshotPacket(UUID bookId,UUID requestId,UUID planId,int revision,PlanMaterials.Report report){
   public PlanMaterialsSnapshotPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(planId);Objects.requireNonNull(report);
      if(bookId.equals(GrimoireBuildPlans.NONE)||requestId.equals(GrimoireBuildPlans.NONE)||planId.equals(GrimoireBuildPlans.NONE)||revision<0)throw new IllegalArgumentException("Invalid material snapshot identity");
   }
   public boolean matches(UUID book,UUID request,UUID plan,int expectedRevision){return request!=null&&bookId.equals(book)&&requestId.equals(request)&&planId.equals(plan)&&revision==expectedRevision;}
   public static void encode(PlanMaterialsSnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeUUID(p.planId);b.writeVarInt(p.revision);b.writeBoolean(p.report.available());b.writeUtf(p.report.title(),96);b.writeVarInt(p.report.lines().size());for(String line:p.report.lines())b.writeUtf(line,PlanMaterials.MAX_LINE);
   }
   public static PlanMaterialsSnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID(),plan=b.readUUID();int revision=b.readVarInt();boolean available=b.readBoolean();String title=b.readUtf(96);int count=b.readVarInt();if(count<0||count>PlanMaterials.MAX_LINES)throw new IllegalArgumentException("Material report size");
      List<String> lines=new ArrayList<>();for(int i=0;i<count;i++)lines.add(b.readUtf(PlanMaterials.MAX_LINE));return new PlanMaterialsSnapshotPacket(book,request,plan,revision,new PlanMaterials.Report(available,title,lines));
   }
   public static void handle(PlanMaterialsSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.PlanMaterialsScreen screen)screen.applySnapshot(p);
      }));context.setPacketHandled(true);
   }
}
