package com.blueeyespark.schoolequipment.network;

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** Server-only lectern interaction opens the page. Every later action rechecks its anchor. */
public record OpenBookStoragePacket(UUID book){
   public OpenBookStoragePacket {if(book==null||book.equals(new UUID(0,0)))throw new IllegalArgumentException("Book");}
   public static void encode(OpenBookStoragePacket p,FriendlyByteBuf b){b.writeUUID(p.book);}
   public static OpenBookStoragePacket decode(FriendlyByteBuf b){return new OpenBookStoragePacket(b.readUUID());}
   public static void handle(OpenBookStoragePacket p,Supplier<NetworkEvent.Context> supplier){var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{Client.open(p.book);}));context.setPacketHandled(true);}
   private static final class Client {
      private static void open(UUID book){var client=net.minecraft.client.Minecraft.getInstance();client.setScreen(new com.blueeyespark.schoolequipment.client.BookStorageScreen(null,book));}
   }
}
