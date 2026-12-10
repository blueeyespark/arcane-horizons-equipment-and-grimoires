package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** Only already-discovered frozen clues are sent; the undiscovered author catalog stays on the server. */
public record ResearchLeadsSnapshotPacket(UUID bookId,UUID requestId,int revision,List<ResearchLeads.Row> rows,boolean readOnly,String notice) {
   public ResearchLeadsSnapshotPacket {
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);rows=List.copyOf(rows);notice=ResearchTrophies.clean(Objects.requireNonNull(notice));
      if(bookId.equals(new UUID(0,0))||requestId.equals(new UUID(0,0))||revision<rows.size()||rows.size()>ResearchLeads.MAX_LEADS
            ||readOnly&&!rows.isEmpty()||rows.stream().map(row->row.lead().definition().id()).distinct().count()!=rows.size()
            ||rows.stream().filter(row->row.lead().pinned()).count()>ResearchLeads.MAX_PINS)throw new IllegalArgumentException("Invalid research-lead snapshot");
   }
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(ResearchLeadsSnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(p.revision);b.writeBoolean(p.readOnly);b.writeUtf(p.notice,192);b.writeVarInt(p.rows.size());
      for(var row:p.rows){var lead=row.lead();var d=lead.definition();b.writeUtf(d.id().toString(),192);b.writeUtf(d.title(),64);b.writeUtf(d.clue(),256);b.writeUtf(d.requiresContract(),128);b.writeVarInt(d.revision());b.writeEnum(d.destination());b.writeVarLong(lead.discoveredAt());b.writeBoolean(lead.read());b.writeBoolean(lead.pinned());b.writeBoolean(row.available());}
   }
   private static int bounded(FriendlyByteBuf b,int max){int value=b.readVarInt();if(value<0||value>max)throw new IllegalArgumentException("Research-lead wire bound");return value;}
   private static ResourceLocation id(FriendlyByteBuf b){String raw=b.readUtf(192);var id=ResourceLocation.tryParse(raw);if(id==null||id.getPath().isEmpty()||!raw.equals(id.toString()))throw new IllegalArgumentException("Invalid lead identity");return id;}
   public static ResearchLeadsSnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID();int revision=bounded(b,Integer.MAX_VALUE);boolean readOnly=b.readBoolean();String notice=b.readUtf(192);
      int count=bounded(b,ResearchLeads.MAX_LEADS);List<ResearchLeads.Row> rows=new ArrayList<>();
      for(int i=0;i<count;i++){var d=new ResearchLeads.Definition(id(b),b.readUtf(64),b.readUtf(256),b.readUtf(128),b.readVarInt(),b.readEnum(ResearchLeads.Destination.class));
         rows.add(new ResearchLeads.Row(new ResearchLeads.Lead(d,b.readVarLong(),b.readBoolean(),b.readBoolean()),b.readBoolean()));}
      return new ResearchLeadsSnapshotPacket(book,request,revision,rows,readOnly,notice);
   }
   public static void handle(ResearchLeadsSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){
      var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.ResearchLeadsScreen screen)screen.applySnapshot(p);
      }));context.setPacketHandled(true);
   }
}
