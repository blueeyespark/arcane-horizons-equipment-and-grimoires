package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record ArcaneCaseFilesSnapshotPacket(UUID bookId,UUID requestId,int revision,List<ArcaneCaseFiles.Row> rows,boolean readOnly,String notice){
   public ArcaneCaseFilesSnapshotPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);rows=List.copyOf(rows);notice=ResearchLeads.clean(Objects.requireNonNull(notice),192);
      int minimum=rows.stream().filter(row->row.file()!=null).mapToInt(row->1+row.file().proofs().size()+(row.file().closedAt()>=0?1:0)).sum();
      if(bookId.equals(ArcaneCaseFiles.NONE)||requestId.equals(ArcaneCaseFiles.NONE)||revision<minimum||rows.size()>ArcaneCaseFiles.MAX_ROWS||readOnly&&(!rows.isEmpty()||revision!=0)
         ||rows.stream().map(row->row.definition().id()).distinct().count()!=rows.size())throw new IllegalArgumentException("Invalid case snapshot");
   }
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(ArcaneCaseFilesSnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.revision);b.writeBoolean(p.readOnly);b.writeUtf(p.notice,192);b.writeVarInt(p.rows.size());
      for(var row:p.rows){var d=row.definition();b.writeUtf(d.id().toString(),192);b.writeUtf(d.title(),64);b.writeUtf(d.question(),256);b.writeVarInt(d.revision());b.writeVarInt(d.steps().size());
         for(var step:d.steps()){b.writeEnum(step.kind());b.writeUtf(step.subject(),128);b.writeVarInt(step.target());b.writeUtf(step.instruction(),192);}
         b.writeBoolean(row.available());b.writeBoolean(row.file()!=null);
         if(row.file()!=null){var file=row.file();b.writeVarLong(file.acceptedAt());b.writeVarLong(file.closedAt());b.writeVarInt(file.proofs().size());for(var proof:file.proofs()){b.writeVarLong(proof.tick());b.writeUtf(proof.summary(),192);}}
      }
   }
   private static int bounded(FriendlyByteBuf b,int maximum){int value=b.readVarInt();if(value<0||value>maximum)throw new IllegalArgumentException("Case wire bound");return value;}
   public static ArcaneCaseFilesSnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID();int revision=bounded(b,Integer.MAX_VALUE);boolean readOnly=b.readBoolean();String notice=b.readUtf(192);int count=bounded(b,ArcaneCaseFiles.MAX_ROWS);List<ArcaneCaseFiles.Row> rows=new ArrayList<>();
      for(int i=0;i<count;i++){
         String raw=b.readUtf(192);var id=ResourceLocation.tryParse(raw);if(id==null||!raw.equals(id.toString()))throw new IllegalArgumentException("Case identity");
         String title=b.readUtf(64),question=b.readUtf(256);int definitionRevision=b.readVarInt(),steps=bounded(b,4);List<ArcaneCaseFiles.Step> requirements=new ArrayList<>();
         for(int j=0;j<steps;j++)requirements.add(new ArcaneCaseFiles.Step(b.readEnum(ArcaneCaseFiles.Kind.class),b.readUtf(128),b.readVarInt(),b.readUtf(192)));
         var definition=new ArcaneCaseFiles.Definition(id,title,question,definitionRevision,requirements);boolean available=b.readBoolean(),accepted=b.readBoolean();ArcaneCaseFiles.File file=null;
         if(accepted){long time=b.readVarLong(),closed=b.readVarLong();int proofs=bounded(b,4);List<ArcaneCaseFiles.Proof> evidence=new ArrayList<>();for(int j=0;j<proofs;j++)evidence.add(new ArcaneCaseFiles.Proof(b.readVarLong(),b.readUtf(192)));file=new ArcaneCaseFiles.File(definition,time,evidence,closed);}
         rows.add(new ArcaneCaseFiles.Row(definition,file,available));
      }
      return new ArcaneCaseFilesSnapshotPacket(book,request,revision,rows,readOnly,notice);
   }
   public static void handle(ArcaneCaseFilesSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.ArcaneCaseFilesScreen screen)screen.applySnapshot(p);
      }));context.setPacketHandled(true);
   }
}
