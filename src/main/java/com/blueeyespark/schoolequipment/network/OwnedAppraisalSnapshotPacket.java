package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.OwnedAppraisalCatalog;
import com.blueeyespark.schoolequipment.research.ResearchTrophies;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record OwnedAppraisalSnapshotPacket(UUID bookId,UUID requestId,UUID token,List<OwnedAppraisalCatalog.Row> rows,String notice) {
   public static final int MAX_ROWS=128,MAX_TEXT=96,MAX_ID=192,MAX_NOTICE=192;
   public OwnedAppraisalSnapshotPacket {
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(token);Objects.requireNonNull(rows);
      if(rows.size()>MAX_ROWS)throw new IllegalArgumentException("Owned appraisal catalogue bound");
      List<OwnedAppraisalCatalog.Row> safe=new ArrayList<>();
      for(int i=0;i<rows.size();i++){
         var row=Objects.requireNonNull(rows.get(i));var id=Objects.requireNonNull(row.itemId());
         if(row.index()!=i||id.getPath().isEmpty()||id.toString().length()>MAX_ID||row.count()<1||row.count()>OwnedAppraisalCatalog.MAX_COUNT)throw new IllegalArgumentException("Invalid owned appraisal row");
         safe.add(new OwnedAppraisalCatalog.Row(row.index(),id,text(row.name()),text(row.location()),row.count()));
      }
      rows=List.copyOf(safe);notice=ResearchTrophies.clean(Objects.requireNonNull(notice));
   }
   private static String text(String raw){String clean=ResearchTrophies.clean(Objects.requireNonNull(raw));return clean.length()>MAX_TEXT?clean.substring(0,MAX_TEXT):clean;}
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(OwnedAppraisalSnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeUUID(p.token);b.writeVarInt(p.rows.size());
      for(var row:p.rows){b.writeVarInt(row.index());b.writeUtf(row.itemId().toString(),MAX_ID);b.writeUtf(row.name(),MAX_TEXT);b.writeUtf(row.location(),MAX_TEXT);b.writeVarInt(row.count());}
      b.writeUtf(p.notice,MAX_NOTICE);
   }
   private static int bounded(FriendlyByteBuf b,int min,int max){int value=b.readVarInt();if(value<min||value>max)throw new IllegalArgumentException("Owned appraisal wire bound");return value;}
   public static OwnedAppraisalSnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID(),token=b.readUUID();int size=bounded(b,0,MAX_ROWS);List<OwnedAppraisalCatalog.Row> rows=new ArrayList<>();
      for(int i=0;i<size;i++){
         int index=bounded(b,0,MAX_ROWS-1);var id=ResourceLocation.tryParse(b.readUtf(MAX_ID));if(id==null||id.getPath().isEmpty())throw new IllegalArgumentException("Invalid owned appraisal item ID");
         rows.add(new OwnedAppraisalCatalog.Row(index,id,b.readUtf(MAX_TEXT),b.readUtf(MAX_TEXT),bounded(b,1,OwnedAppraisalCatalog.MAX_COUNT)));
      }
      return new OwnedAppraisalSnapshotPacket(book,request,token,rows,b.readUtf(MAX_NOTICE));
   }
   public static void handle(OwnedAppraisalSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.OwnedAppraisalScreen screen)screen.apply(p);
      }));context.setPacketHandled(true);
   }
}
