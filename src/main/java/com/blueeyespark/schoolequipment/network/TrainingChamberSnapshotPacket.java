package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.research.TrainingChamber;
import com.blueeyespark.schoolequipment.research.TrainingSupportMeasurements;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record TrainingChamberSnapshotPacket(UUID bookId,UUID requestId,TrainingChamber.View view){
   public TrainingChamberSnapshotPacket{Objects.requireNonNull(bookId);Objects.requireNonNull(requestId);Objects.requireNonNull(view);if(bookId.equals(TrainingChamber.NONE)||requestId.equals(TrainingChamber.NONE))throw new IllegalArgumentException("Invalid training snapshot");}
   public boolean matches(UUID book,UUID request){return request!=null&&bookId.equals(book)&&requestId.equals(request);}
   public static void encode(TrainingChamberSnapshotPacket p,FriendlyByteBuf b){var v=p.view;b.writeUUID(p.bookId);b.writeUUID(p.requestId);b.writeUUID(v.session());b.writeBoolean(v.active());b.writeVarInt(v.hits());b.writeDouble(v.damage());b.writeVarInt(v.remaining());b.writeUtf(v.lastSpell(),192);b.writeUtf(v.notice(),192);b.writeBoolean(v.available());b.writeVarInt(v.casts());b.writeVarInt(v.differentSpells());b.writeEnum(v.settings().preset());b.writeVarInt(v.settings().seconds());b.writeVarInt(v.elapsedTicks());var s=v.support();b.writeVarInt(s.heals());b.writeDouble(s.healing());b.writeUtf(s.lastSchool(),192);b.writeVarInt(s.manaSamples());b.writeDouble(s.manaSpent());b.writeDouble(s.manaGained());b.writeBoolean(s.manaComplete());}
   public static TrainingChamberSnapshotPacket decode(FriendlyByteBuf b){return new TrainingChamberSnapshotPacket(b.readUUID(),b.readUUID(),new TrainingChamber.View(b.readUUID(),b.readBoolean(),b.readVarInt(),b.readDouble(),b.readVarInt(),b.readUtf(192),b.readUtf(192),b.readBoolean(),b.readVarInt(),b.readVarInt(),new TrainingChamber.Settings(b.readEnum(TrainingChamber.Preset.class),b.readVarInt()),b.readVarInt(),new TrainingSupportMeasurements.Stats(b.readVarInt(),b.readDouble(),b.readUtf(192),b.readVarInt(),b.readDouble(),b.readDouble(),b.readBoolean())));}
   public static void handle(TrainingChamberSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.TrainingChamberScreen screen)screen.applySnapshot(p);}));context.setPacketHandled(true);}
}
