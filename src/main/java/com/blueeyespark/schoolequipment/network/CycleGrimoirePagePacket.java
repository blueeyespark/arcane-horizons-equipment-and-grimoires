package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.grimoire.MasterGrimoireItem;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/** Cycles one exact physical Grimoire and returns its authoritative new page. */
public record CycleGrimoirePagePacket(UUID bookId,int direction) {
   public CycleGrimoirePagePacket(UUID bookId){this(bookId,1);}
   public CycleGrimoirePagePacket{java.util.Objects.requireNonNull(bookId);if(direction!=1&&direction!=-1)throw new IllegalArgumentException("Page direction must be next or previous");}
   public static void encode(CycleGrimoirePagePacket packet, FriendlyByteBuf buffer) {
      buffer.writeUUID(packet.bookId);buffer.writeByte(packet.direction);
   }

   public static CycleGrimoirePagePacket decode(FriendlyByteBuf buffer) {
      return new CycleGrimoirePagePacket(buffer.readUUID(),buffer.readByte());
   }

   public static void handle(CycleGrimoirePagePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context context = contextSupplier.get();
      context.enqueueWork(() -> {
         if (context.getSender() == null) return;
         GrimoireLocator.findMaster(context.getSender(), packet.bookId).ifPresent(stack -> {
            GrimoireData.persistBookId(stack, packet.bookId);
            if (MasterGrimoireItem.cyclePage(stack, context.getSender(),packet.direction)) GrimoireSync.send(context.getSender(), stack, false);
         });
      });
      context.setPacketHandled(true);
   }
}
