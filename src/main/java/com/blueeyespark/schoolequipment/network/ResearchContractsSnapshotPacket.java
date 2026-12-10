package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.ResearchContracts;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record ResearchContractsSnapshotPacket(UUID bookId,UUID requestId,List<ResearchContracts.Row> rows,String message,boolean readOnly) {
   public ResearchContractsSnapshotPacket(UUID bookId,UUID requestId,List<ResearchContracts.Row> rows,String message){this(bookId,requestId,rows,message,false);}
   public ResearchContractsSnapshotPacket {rows=List.copyOf(rows);if(rows.size()>ResearchContracts.MAX_ROWS||readOnly&&!rows.isEmpty())throw new IllegalArgumentException("Unsupported contract evidence cannot be displayed as confirmed rows");}
   /** A response is useful only while this exact book/request is outstanding. */
   public boolean matches(UUID expectedBook,UUID outstandingRequest){
      return outstandingRequest!=null && Objects.equals(bookId,expectedBook) && outstandingRequest.equals(requestId);
   }
   public static void encode(ResearchContractsSnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeUtf(p.message,256);b.writeBoolean(p.readOnly);b.writeVarInt(p.rows.size());
      for(var row:p.rows){var d=row.definition();b.writeUtf(d.id(),128);b.writeUtf(d.title(),64);b.writeUtf(d.description(),256);
         b.writeVarInt(d.target());b.writeEnum(d.objective());b.writeUtf(d.subject(),192);b.writeVarInt(d.revision());b.writeVarInt(d.insightReward());
         b.writeBoolean(row.active());b.writeVarInt(row.progress());b.writeBoolean(row.available());b.writeBoolean(row.claimed());
         var evidence=row.evidence();b.writeLong(evidence.acceptedAt());b.writeLong(evidence.tick());b.writeUtf(evidence.subject(),192);b.writeVarInt(evidence.gain());}
   }
   public static ResearchContractsSnapshotPacket decode(FriendlyByteBuf b){
      var book=b.readUUID();var request=b.readUUID();String message=b.readUtf(256);boolean readOnly=b.readBoolean();int size=b.readVarInt();
      if(size<0 || size>ResearchContracts.MAX_ROWS)throw new IllegalArgumentException("Contract bound");
      List<ResearchContracts.Row> rows=new ArrayList<>();Set<String> seen=new HashSet<>();
      for(int i=0;i<size;i++){String id=b.readUtf(128);var d=new ResearchContracts.Definition(id,b.readUtf(64),b.readUtf(256),b.readVarInt(),
         b.readEnum(ResearchContracts.Objective.class),b.readUtf(192),b.readVarInt(),b.readVarInt());
         boolean active=b.readBoolean();int count=b.readVarInt();boolean available=b.readBoolean();boolean claimed=b.readBoolean();
         if(!seen.add(id) || count<0 || count>d.target() || !active && count!=0)throw new IllegalArgumentException("Invalid contract row");
         var evidence=new ResearchContracts.Evidence(b.readLong(),b.readLong(),b.readUtf(192),b.readVarInt());
         if(evidence.gain()>count || !active && !evidence.equals(ResearchContracts.Evidence.NONE))throw new IllegalArgumentException("Invalid evidence state");
         // A payment receipt can survive missing progress/changed catalog terms. Do not
         // invent completion evidence or reject the retained no-repeat payment marker.
         rows.add(new ResearchContracts.Row(d,active,count,available,evidence,claimed));}
      return new ResearchContractsSnapshotPacket(book,request,rows,message,readOnly);
   }
   public static void handle(ResearchContractsSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.ResearchContractsScreen screen)screen.apply(p);
      }));context.setPacketHandled(true);
   }
}
