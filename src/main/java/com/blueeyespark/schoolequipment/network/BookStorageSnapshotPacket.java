package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.storage.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

/** Unlock/capacity information only. Actual item custody uses the native server menu protocol. */
public record BookStorageSnapshotPacket(UUID book,UUID request,boolean readOnly,boolean vault,boolean crafting,boolean smithing,boolean anvil,int revision,int occupied,List<Integer> materials,String notice,int insight,boolean insightAvailable){
   public BookStorageSnapshotPacket(UUID book,UUID request,boolean readOnly,boolean vault,boolean crafting,boolean smithing,boolean anvil,int revision,int occupied,List<Integer> materials,String notice){this(book,request,readOnly,vault,crafting,smithing,anvil,revision,occupied,materials,notice,0,false);}
   public BookStorageSnapshotPacket {
      Objects.requireNonNull(book);Objects.requireNonNull(request);Objects.requireNonNull(notice);materials=List.copyOf(materials);
      if(book.equals(new UUID(0,0))||request.equals(new UUID(0,0))||crafting&&!vault||smithing&&!crafting||anvil&&!crafting||revision<0||occupied<0||occupied>BookVaults.SLOTS||!vault&&occupied!=0||materials.size()!=11||materials.stream().anyMatch(n->n<0||n>2304)||notice.length()>192||insight<0||!insightAvailable&&insight!=0)throw new IllegalArgumentException("Storage snapshot");
   }
   public static void encode(BookStorageSnapshotPacket p,FriendlyByteBuf b){b.writeUUID(p.book);b.writeUUID(p.request);b.writeBoolean(p.readOnly);b.writeBoolean(p.vault);b.writeBoolean(p.crafting);b.writeBoolean(p.smithing);b.writeBoolean(p.anvil);b.writeVarInt(p.revision);b.writeVarInt(p.occupied);for(int count:p.materials)b.writeVarInt(count);b.writeUtf(p.notice,192);b.writeVarInt(p.insight);b.writeBoolean(p.insightAvailable);}
   public static BookStorageSnapshotPacket decode(FriendlyByteBuf b){UUID book=b.readUUID(),request=b.readUUID();boolean readOnly=b.readBoolean(),vault=b.readBoolean(),crafting=b.readBoolean(),smithing=b.readBoolean(),anvil=b.readBoolean();int revision=b.readVarInt(),occupied=b.readVarInt();var materials=new ArrayList<Integer>();for(int i=0;i<11;i++)materials.add(b.readVarInt());return new BookStorageSnapshotPacket(book,request,readOnly,vault,crafting,smithing,anvil,revision,occupied,materials,b.readUtf(192),b.readVarInt(),b.readBoolean());}
   public static void handle(BookStorageSnapshotPacket p,Supplier<NetworkEvent.Context> supplier){var context=supplier.get();context.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->Client.accept(p)));context.setPacketHandled(true);}
   private static final class Client {
      private static void accept(BookStorageSnapshotPacket p){if(net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.BookStorageScreen screen)screen.apply(p);com.blueeyespark.schoolequipment.client.WorkshopDockState.accept(p);}
   }
}
