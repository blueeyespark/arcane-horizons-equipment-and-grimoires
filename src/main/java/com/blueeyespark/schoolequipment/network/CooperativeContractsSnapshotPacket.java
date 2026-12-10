package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record CooperativeContractsSnapshotPacket(UUID bookId,UUID requestId,long now,boolean readOnly,List<CooperativeContracts.Team> rows,String notice){
   public CooperativeContractsSnapshotPacket{
      Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);rows=List.copyOf(rows);notice=ResearchLeads.clean(Objects.requireNonNull(notice),192);
      if(bookId.equals(CooperativeContracts.NONE)||requestId.equals(CooperativeContracts.NONE)||now<0||rows.size()>CooperativeContracts.MAX_ROWS||readOnly&&!rows.isEmpty()||rows.stream().map(CooperativeContracts.Team::id).distinct().count()!=rows.size())throw new IllegalArgumentException("Invalid cooperative snapshot");
   }
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(CooperativeContractsSnapshotPacket p,FriendlyByteBuf b){
      b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarLong(p.now);b.writeBoolean(p.readOnly);b.writeUtf(p.notice,192);b.writeVarInt(p.rows.size());
      for(var t:p.rows){b.writeUUID(t.id());b.writeUUID(t.leader());b.writeUtf(t.leaderName(),32);b.writeUUID(t.partner());b.writeUtf(t.partnerName(),32);b.writeVarInt(t.revision());b.writeVarLong(t.createdAt());b.writeVarLong(t.startedAt());b.writeVarLong(t.updatedAt());b.writeEnum(t.phase());b.writeVarInt(t.proofs().size());
         for(var proof:t.proofs()){b.writeUUID(proof.actor());b.writeUtf(proof.contract(),128);b.writeUtf(proof.title(),64);b.writeVarLong(proof.acceptedAt());b.writeVarLong(proof.completedAt());b.writeVarLong(proof.citedAt());}
      }
   }
   private static int count(FriendlyByteBuf b,int maximum){int count=b.readVarInt();if(count<0||count>maximum)throw new IllegalArgumentException("Cooperative wire bound");return count;}
   public static CooperativeContractsSnapshotPacket decode(FriendlyByteBuf b){
      UUID book=b.readUUID(),request=b.readUUID();long now=b.readVarLong();boolean readOnly=b.readBoolean();String notice=b.readUtf(192);int count=count(b,CooperativeContracts.MAX_ROWS);var rows=new ArrayList<CooperativeContracts.Team>();
      for(int i=0;i<count;i++){
         UUID id=b.readUUID(),leader=b.readUUID();String leaderName=b.readUtf(32);UUID partner=b.readUUID();String partnerName=b.readUtf(32);int revision=b.readVarInt();long created=b.readVarLong(),started=b.readVarLong(),updated=b.readVarLong();var phase=b.readEnum(CooperativeContracts.Phase.class);int proofCount=count(b,2);var proofs=new ArrayList<CooperativeContracts.Proof>();
         for(int j=0;j<proofCount;j++)proofs.add(new CooperativeContracts.Proof(b.readUUID(),b.readUtf(128),b.readUtf(64),b.readVarLong(),b.readVarLong(),b.readVarLong()));
         rows.add(new CooperativeContracts.Team(id,leader,leaderName,partner,partnerName,revision,created,started,updated,phase,proofs));
      }
      return new CooperativeContractsSnapshotPacket(book,request,now,readOnly,rows,notice);
   }
   public static void handle(CooperativeContractsSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
      if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.CooperativeContractsScreen screen)screen.applySnapshot(p);
   }));context.setPacketHandled(true);}
}
