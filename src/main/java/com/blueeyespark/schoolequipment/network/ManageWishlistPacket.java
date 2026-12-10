package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;

public record ManageWishlistPacket(UUID bookId,UUID requestId,int revision,GrimoireWishlist.Action action,ResourceLocation item) {
   private static final Map<ServerPlayer,Long> REQUESTS=new WeakHashMap<>();
   public static void encode(ManageWishlistPacket p,FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeUUID(p.requestId); b.writeVarInt(p.revision); b.writeEnum(p.action); b.writeUtf(p.item.toString(),GrimoireWishlist.MAX_ID);
   }
   public static ManageWishlistPacket decode(FriendlyByteBuf b) {
      UUID book=b.readUUID(), request=b.readUUID(); int revision=b.readVarInt();
      var action=b.readEnum(GrimoireWishlist.Action.class); String value=b.readUtf(GrimoireWishlist.MAX_ID); var id=ResourceLocation.tryParse(value);
      if (revision<0 || id==null || !id.toString().equals(value)) throw new IllegalArgumentException("Invalid wishlist request");
      return new ManageWishlistPacket(book,request,revision,action,id);
   }
   public static void handle(ManageWishlistPacket p,Supplier<NetworkEvent.Context> supplier) {
      var context=supplier.get();
      context.enqueueWork(() -> {
         var player=context.getSender(); if(player==null)return;
         GrimoireLocator.findMaster(player,p.bookId).ifPresent(book -> {
            long now=player.level().getGameTime(); Long last=REQUESTS.get(player);
            if (p.action==GrimoireWishlist.Action.REQUEST && last!=null && now>=last && now-last<4)return;
            if(p.action==GrimoireWishlist.Action.REQUEST)REQUESTS.put(player,now);
            var result=GrimoireWishlist.change(book,p.revision,p.action,p.item);
            // Do not persist identities or otherwise rewrite unsupported/future book data on a read.
            if(result.changed()) {
               GrimoireData.persistBookId(book,p.bookId); GrimoireSync.send(player,book,false);
            }
            ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
               new WishlistSnapshotPacket(p.bookId,p.requestId,GrimoireWishlist.snapshot(book,result.message())));
         });
      }); context.setPacketHandled(true);
   }
}
