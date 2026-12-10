package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.client.MasterGrimoireScreen;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireRelicShop;
import com.blueeyespark.schoolequipment.grimoire.GrimoireCommissionShop;
import com.blueeyespark.schoolequipment.grimoire.GrimoireShopCatalog;
import java.util.ArrayList;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

/** Server catalog and checkout quotes; never accepted as purchase authority from a client. */
public record ShopCatalogSnapshotPacket(UUID bookId, UUID snapshotId, int part, int parts, GrimoireShopCatalog.Snapshot snapshot) {
   public static final int BATCH_SIZE = 128;
   public ShopCatalogSnapshotPacket(UUID bookId, GrimoireShopCatalog.Snapshot snapshot) { this(bookId,UUID.randomUUID(),0,1,snapshot); }
   public ShopCatalogSnapshotPacket {
      if(part<0||parts<1||parts>256||part>=parts||snapshot.relics().size()>BATCH_SIZE
            ||snapshot.commissions().size()>BATCH_SIZE||snapshot.inscriptions().size()>BATCH_SIZE)
         throw new IllegalArgumentException("Invalid shop batch");
   }
   public static void send(ServerPlayer player, ItemStack book) {
      for(var packet:split(GrimoireData.bookId(book),GrimoireShopCatalog.snapshot(player,book)))
         ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),packet);
   }
   public static java.util.List<ShopCatalogSnapshotPacket> split(UUID bookId,GrimoireShopCatalog.Snapshot snapshot) {
      int size=Math.max(snapshot.relics().size(),Math.max(snapshot.commissions().size(),snapshot.inscriptions().size()));
      int count=Math.max(1,(size+BATCH_SIZE-1)/BATCH_SIZE);UUID id=UUID.randomUUID();
      var packets=new ArrayList<ShopCatalogSnapshotPacket>();
      for(int i=0;i<count;i++)packets.add(new ShopCatalogSnapshotPacket(bookId,id,i,count,new GrimoireShopCatalog.Snapshot(snapshot.token(),
         slice(snapshot.relics(),i),slice(snapshot.commissions(),i),slice(snapshot.inscriptions(),i))));
      return java.util.List.copyOf(packets);
   }
   private static <T> java.util.List<T> slice(java.util.List<T> values,int part) {
      int start=Math.min(values.size(),part*BATCH_SIZE);return values.subList(start,Math.min(values.size(),start+BATCH_SIZE));
   }
   public static void encode(ShopCatalogSnapshotPacket p, FriendlyByteBuf b) {
      b.writeUUID(p.bookId); b.writeUUID(p.snapshotId); b.writeVarInt(p.part); b.writeVarInt(p.parts); b.writeUUID(p.snapshot.token());
      b.writeVarInt(p.snapshot.relics().size());
      for (var o : p.snapshot.relics()) {
         b.writeResourceLocation(o.itemId()); b.writeEnum(o.kind()); b.writeVarInt(o.insightCost());
         b.writeUtf(bound(o.name(),256), 256); b.writeUtf(bound(o.description(),1024), 1024);
      }
      b.writeVarInt(p.snapshot.commissions().size());
      for (var o : p.snapshot.commissions()) {
         b.writeResourceLocation(o.id()); b.writeUtf(o.provider(), 128); b.writeEnum(o.template()); b.writeBoolean(o.researchExercise());
      }
      b.writeVarInt(p.snapshot.inscriptions().size());
      for (var o : p.snapshot.inscriptions()) {
         b.writeResourceLocation(o.school()); b.writeResourceLocation(o.spell()); b.writeVarInt(o.price()); b.writeUtf(o.requirement(), 256);
      }
   }
   private static String bound(String value,int length){return value.length()<=length?value:value.substring(0,length-3)+"...";}
   private static int size(FriendlyByteBuf b) {
      int count=b.readVarInt(); if(count<0||count>BATCH_SIZE)throw new IllegalArgumentException("Invalid shop catalog size"); return count;
   }
   public static ShopCatalogSnapshotPacket decode(FriendlyByteBuf b) {
      UUID book=b.readUUID(),snapshotId=b.readUUID();int part=b.readVarInt(),parts=b.readVarInt();UUID token=b.readUUID();
      if(part<0||parts<1||parts>256||part>=parts)throw new IllegalArgumentException("Invalid shop snapshot parts");
      var relics=new ArrayList<GrimoireRelicShop.Offer>(); int count=size(b);
      for(int i=0;i<count;i++) {
         var id=b.readResourceLocation(); var kind=b.readEnum(GrimoireRelicShop.Kind.class); int price=b.readVarInt();
         if(price<0)throw new IllegalArgumentException("Negative quote");
         relics.add(new GrimoireRelicShop.Offer(id,kind,price,b.readUtf(256),b.readUtf(1024)));
      }
      var commissions=new ArrayList<GrimoireCommissionShop.Offer>(); count=size(b);
      for(int i=0;i<count;i++) commissions.add(new GrimoireCommissionShop.Offer(b.readResourceLocation(),b.readUtf(128),
         b.readEnum(GrimoireCommissionShop.Template.class),b.readBoolean()));
      var inscriptions=new ArrayList<GrimoireShopCatalog.Inscription>(); count=size(b);
      for(int i=0;i<count;i++) {
         var school=b.readResourceLocation();var spell=b.readResourceLocation();int price=b.readVarInt();
         if(price<0)throw new IllegalArgumentException("Negative inscription quote");
         inscriptions.add(new GrimoireShopCatalog.Inscription(school,spell,price,b.readUtf(256)));
      }
      return new ShopCatalogSnapshotPacket(book,snapshotId,part,parts,new GrimoireShopCatalog.Snapshot(token,relics,commissions,inscriptions));
   }
   public static void handle(ShopCatalogSnapshotPacket p,Supplier<NetworkEvent.Context> supplier) {
      var c=supplier.get();c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->{
         var shopOwner=com.blueeyespark.schoolequipment.client.CompactShopScreen.ownerFor(net.minecraft.client.Minecraft.getInstance().screen,p.bookId);
         if(shopOwner!=null)
            shopOwner.applyShopCatalogChunk(p.snapshotId,p.part,p.parts,p.snapshot);
      }));c.setPacketHandled(true);
   }
}
