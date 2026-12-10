package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireWishlist;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record WishlistSnapshotPacket(UUID bookId,UUID requestId,GrimoireWishlist.Snapshot snapshot) {
   public static void encode(WishlistSnapshotPacket p,FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeUUID(p.requestId); b.writeVarInt(p.snapshot.revision()); b.writeUtf(p.snapshot.notice(),256);
      b.writeVarInt(p.snapshot.items().size()); for(var id:p.snapshot.items())b.writeUtf(id.toString(),GrimoireWishlist.MAX_ID);
   }
   public static WishlistSnapshotPacket decode(FriendlyByteBuf b) {
      UUID book=b.readUUID(),request=b.readUUID();int revision=b.readVarInt();String notice=b.readUtf(256);int count=b.readVarInt();
      if(revision<0 || count<0 || count>GrimoireWishlist.MAX_ITEMS)throw new IllegalArgumentException("Invalid wishlist snapshot bounds");
      List<ResourceLocation> items=new ArrayList<>();
      for(int i=0;i<count;i++) {
         String text=b.readUtf(GrimoireWishlist.MAX_ID);var id=ResourceLocation.tryParse(text);
         if(id==null || !id.toString().equals(text) || items.contains(id))throw new IllegalArgumentException("Invalid wishlist item");items.add(id);
      }
      return new WishlistSnapshotPacket(book,request,new GrimoireWishlist.Snapshot(revision,items,notice));
   }
   public static void handle(WishlistSnapshotPacket p,Supplier<NetworkEvent.Context> supplier) {
      var context=supplier.get();context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,() -> () -> {
         var screen=net.minecraft.client.Minecraft.getInstance().screen;
         if(screen instanceof com.blueeyespark.schoolequipment.client.WishlistScreen wishlist)wishlist.apply(p);
         else {var grimoire=com.blueeyespark.schoolequipment.client.CompactShopScreen.ownerFor(screen,p.bookId());if(grimoire!=null)grimoire.applyWishlist(p);}
      }));context.setPacketHandled(true);
   }
}
