package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record ExpeditionJourneySnapshotPacket(UUID bookId,UUID requestId,ExpeditionJourneys.View view,String notice){
   public ExpeditionJourneySnapshotPacket{Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(view);notice=ResearchLeads.clean(Objects.requireNonNull(notice),384);if(bookId.equals(ExpeditionJourneys.NONE)||requestId.equals(ExpeditionJourneys.NONE))throw new IllegalArgumentException("Journey reply");}
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   private static void writeId(FriendlyByteBuf b,ResourceLocation id){b.writeUtf(id.toString(),192);}
   private static ResourceLocation readId(FriendlyByteBuf b){String value=b.readUtf(192);var id=ResourceLocation.tryParse(value);if(id==null||!id.toString().equals(value))throw new IllegalArgumentException("Journey wire ID");return id;}
   public static void encode(ExpeditionJourneySnapshotPacket p,FriendlyByteBuf b){var v=p.view;b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeVarInt(v.revision());b.writeEnum(v.phase());b.writeLong(v.acceptedAt());b.writeLong(v.finishedAt());b.writeVarInt(v.proofs().size());
      for(var proof:v.proofs()){b.writeUUID(proof.site());writeId(b,proof.definition());writeId(b,proof.school());writeId(b,proof.dimension());b.writeLong(proof.position().asLong());b.writeLong(proof.created());b.writeLong(proof.tick());}
      b.writeBoolean(v.kit()!=null);if(v.kit()!=null){var k=v.kit();b.writeLong(k.tick());b.writeDouble(k.armor());b.writeVarInt(k.food());writeId(b,k.school());writeId(b,k.spell());}b.writeUtf(p.notice,384);
   }
   public static ExpeditionJourneySnapshotPacket decode(FriendlyByteBuf b){UUID book=b.readUUID(),request=b.readUUID();int revision=b.readVarInt();var phase=b.readEnum(ExpeditionJourneys.Phase.class);long accepted=b.readLong(),finished=b.readLong();int count=b.readVarInt();if(count<0||count>3)throw new IllegalArgumentException("Journey proof wire bound");var proofs=new ArrayList<ExpeditionJourneys.Proof>();
      for(int i=0;i<count;i++)proofs.add(new ExpeditionJourneys.Proof(b.readUUID(),readId(b),readId(b),readId(b),BlockPos.of(b.readLong()),b.readLong(),b.readLong()));
      ExpeditionJourneys.Kit kit=b.readBoolean()?new ExpeditionJourneys.Kit(b.readLong(),b.readDouble(),b.readVarInt(),readId(b),readId(b)):null;
      return new ExpeditionJourneySnapshotPacket(book,request,new ExpeditionJourneys.View(revision,phase,accepted,proofs,kit,finished),b.readUtf(384));
   }
   public static void handle(ExpeditionJourneySnapshotPacket p,Supplier<NetworkEvent.Context> supplier){var ctx=supplier.get();ctx.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.ExpeditionJourneyScreen screen)screen.applySnapshot(p);}));ctx.setPacketHandled(true);}
}
