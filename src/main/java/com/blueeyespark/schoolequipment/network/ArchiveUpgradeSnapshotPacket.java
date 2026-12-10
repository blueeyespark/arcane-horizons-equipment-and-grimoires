package com.blueeyespark.schoolequipment.network;
import com.blueeyespark.schoolequipment.storage.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;
public record ArchiveUpgradeSnapshotPacket(int menu,UUID session,UUID request,ArchiveCapacityTier current,ArchiveCapacityTier target,int revision,long stored,int types,boolean readOnly,int insight,boolean paymentAvailable,boolean shopUnlocked,int price,String notice,long capacity){
   public ArchiveUpgradeSnapshotPacket{Objects.requireNonNull(session);Objects.requireNonNull(request);Objects.requireNonNull(current);Objects.requireNonNull(target);Objects.requireNonNull(notice);if(menu<0||menu>100||revision<0||stored<0||stored>capacity||capacity<current.capacity()||capacity>BookArchiveData.MAX_CAPACITY||capacity%BookArchiveData.CAPACITY!=0||types<0||types>ArchiveCapacityTier.variants(capacity)||insight<0||!paymentAvailable&&insight!=0||price!=target.purchasePrice()||notice.length()>192)throw new IllegalArgumentException("Upgrade snapshot");}
   public static void encode(ArchiveUpgradeSnapshotPacket p,FriendlyByteBuf b){b.writeVarInt(p.menu);b.writeUUID(p.session);b.writeUUID(p.request);b.writeEnum(p.current);b.writeEnum(p.target);b.writeVarInt(p.revision);b.writeVarLong(p.stored);b.writeVarInt(p.types);b.writeBoolean(p.readOnly);b.writeVarInt(p.insight);b.writeBoolean(p.paymentAvailable);b.writeBoolean(p.shopUnlocked);b.writeVarInt(p.price);b.writeUtf(p.notice,192);b.writeVarLong(p.capacity);}
   public static ArchiveUpgradeSnapshotPacket decode(FriendlyByteBuf b){return new ArchiveUpgradeSnapshotPacket(b.readVarInt(),b.readUUID(),b.readUUID(),b.readEnum(ArchiveCapacityTier.class),b.readEnum(ArchiveCapacityTier.class),b.readVarInt(),b.readVarLong(),b.readVarInt(),b.readBoolean(),b.readVarInt(),b.readBoolean(),b.readBoolean(),b.readVarInt(),b.readUtf(192),b.readVarLong());}
   public static void handle(ArchiveUpgradeSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){var c=supplier.get();c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->Client.accept(p)));c.setPacketHandled(true);}
   private static final class Client{static void accept(ArchiveUpgradeSnapshotPacket p){if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.ArchiveCapacityScreen screen)screen.apply(p);}}
}
