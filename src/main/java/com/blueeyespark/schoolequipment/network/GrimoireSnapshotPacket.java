package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.client.ClientGrimoireSync;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record GrimoireSnapshotPacket(UUID bookId, int revision, CompoundTag tag, boolean openScreen, boolean indexUnlocked, long featureMask,int featureRevision) {
   public GrimoireSnapshotPacket{if(featureRevision<0||(featureMask&~com.blueeyespark.schoolequipment.research.IndexFeature.validBits())!=0)throw new IllegalArgumentException("Feature grants");}
   public GrimoireSnapshotPacket(UUID bookId,int revision,CompoundTag tag,boolean openScreen){this(bookId,revision,tag,openScreen,false,0,0);}
   public GrimoireSnapshotPacket(UUID bookId,int revision,CompoundTag tag,boolean openScreen,boolean indexUnlocked){this(bookId,revision,tag,openScreen,indexUnlocked,0,0);}
   public static void encode(GrimoireSnapshotPacket p, FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeVarInt(p.revision); b.writeNbt(p.tag); b.writeBoolean(p.openScreen); b.writeBoolean(p.indexUnlocked);b.writeLong(p.featureMask);b.writeVarInt(p.featureRevision);
   }
   public static GrimoireSnapshotPacket decode(FriendlyByteBuf b) {
      return new GrimoireSnapshotPacket(b.readUUID(), b.readVarInt(), b.readNbt(), b.readBoolean(), b.readBoolean(),b.readLong(),b.readVarInt());
   }
   public static void handle(GrimoireSnapshotPacket p, Supplier<NetworkEvent.Context> supplier) {
      NetworkEvent.Context context = supplier.get();
      context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientGrimoireSync.apply(p)));
      context.setPacketHandled(true);
   }
}
