package com.blueeyespark.schoolequipment.network;
import com.blueeyespark.schoolequipment.grimoire.SpellPlanGuide;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record SpellPlanGuideSnapshotPacket(UUID bookId,UUID requestId,SpellPlanGuide.Report report){
   public SpellPlanGuideSnapshotPacket{Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(report);}
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(SpellPlanGuideSnapshotPacket p,FriendlyByteBuf b){b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeUtf(p.report.title(),128);b.writeVarInt(p.report.lines().size());for(String line:p.report.lines())b.writeUtf(line,SpellPlanGuide.MAX_TEXT);}
   public static SpellPlanGuideSnapshotPacket decode(FriendlyByteBuf b){UUID book=b.readUUID(),request=b.readUUID();String title=b.readUtf(128);int count=b.readVarInt();if(count<0||count>SpellPlanGuide.MAX_LINES)throw new IllegalArgumentException("Invalid spell guide line count");List<String> lines=new ArrayList<>();for(int i=0;i<count;i++)lines.add(b.readUtf(SpellPlanGuide.MAX_TEXT));return new SpellPlanGuideSnapshotPacket(book,request,new SpellPlanGuide.Report(title,lines));}
   public static void handle(SpellPlanGuideSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
      if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.SpellPlanGuideScreen screen)screen.apply(p);
   }));context.setPacketHandled(true);}
}
