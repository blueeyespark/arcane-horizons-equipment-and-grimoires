package com.blueeyespark.schoolequipment.network;
import com.blueeyespark.schoolequipment.research.IndexFeature;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
public record IndexFeatureSnapshotPacket(UUID book,UUID request,IndexFeature feature,long mask,int revision,boolean readOnly,int insight,boolean insightAvailable,List<Integer> materials,String notice){
   public IndexFeatureSnapshotPacket{Objects.requireNonNull(book);Objects.requireNonNull(request);Objects.requireNonNull(feature);Objects.requireNonNull(notice);materials=List.copyOf(materials);if((mask&~IndexFeature.validBits())!=0||revision<0||insight<0||!insightAvailable&&insight!=0||materials.size()!=feature.costs().size()||materials.stream().anyMatch(n->n<0||n>2304)||notice.length()>192)throw new IllegalArgumentException("Feature snapshot");}
   public static void encode(IndexFeatureSnapshotPacket p,FriendlyByteBuf b){b.writeUUID(p.book);b.writeUUID(p.request);b.writeEnum(p.feature);b.writeLong(p.mask);b.writeVarInt(p.revision);b.writeBoolean(p.readOnly);b.writeVarInt(p.insight);b.writeBoolean(p.insightAvailable);b.writeVarInt(p.materials.size());for(int n:p.materials)b.writeVarInt(n);b.writeUtf(p.notice,192);}
   public static IndexFeatureSnapshotPacket decode(FriendlyByteBuf b){var book=b.readUUID();var request=b.readUUID();var feature=b.readEnum(IndexFeature.class);long mask=b.readLong();int revision=b.readVarInt();boolean readOnly=b.readBoolean();int insight=b.readVarInt();boolean available=b.readBoolean();int size=b.readVarInt();if(size<0||size>3)throw new IllegalArgumentException("Material count");var counts=new ArrayList<Integer>();for(int i=0;i<size;i++)counts.add(b.readVarInt());return new IndexFeatureSnapshotPacket(book,request,feature,mask,revision,readOnly,insight,available,counts,b.readUtf(192));}
   public static void handle(IndexFeatureSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){var c=supplier.get();c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->Client.apply(p)));c.setPacketHandled(true);}
   private static final class Client{static void apply(IndexFeatureSnapshotPacket p){com.blueeyespark.schoolequipment.client.ClientFeatureAccess.accept(p.mask,p.revision);if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.IndexFeatureUnlockScreen screen)screen.apply(p);}}
}
