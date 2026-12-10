package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.client.MasterGrimoireScreen;
import com.blueeyespark.schoolequipment.grimoire.VillagerInsightMarket;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

/** Display-only authoritative offers. The client never runs a trade factory. */
public record VillagerMarketSnapshotPacket(UUID bookId, List<ResourceLocation> professions,
                                           ResourceLocation profession, List<VillagerInsightMarket.Entry> entries,UUID requestId) {
   public VillagerMarketSnapshotPacket(UUID bookId,List<ResourceLocation> professions,ResourceLocation profession,List<VillagerInsightMarket.Entry> entries){
      this(bookId,professions,profession,entries,new UUID(0,0));
   }
   public boolean matches(UUID expectedBook,ResourceLocation expectedProfession,UUID pendingRequest){
      return pendingRequest!=null && pendingRequest.equals(requestId) && bookId.equals(expectedBook) && profession.equals(expectedProfession);
   }
   public VillagerMarketSnapshotPacket {
      professions = List.copyOf(professions); entries = List.copyOf(entries);
      if (professions.size() > 1024 || entries.size() > 10) throw new IllegalArgumentException("Market snapshot too large");
   }

   public static void send(ServerPlayer player, UUID bookId, ItemStack book, ResourceLocation profession) {
      send(player,bookId,book,profession,new UUID(0,0));
   }
   public static void send(ServerPlayer player, UUID bookId, ItemStack book, ResourceLocation profession,UUID requestId) {
      var entries = VillagerInsightMarket.snapshot(book, profession, player);
      ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
         new VillagerMarketSnapshotPacket(bookId, VillagerInsightMarket.professions(), profession, entries,requestId));
   }

   public static void encode(VillagerMarketSnapshotPacket packet, FriendlyByteBuf b) {
      b.writeUUID(packet.bookId);b.writeUUID(packet.requestId); b.writeVarInt(packet.professions.size());
      for (var id : packet.professions) b.writeResourceLocation(id);
      b.writeResourceLocation(packet.profession); b.writeVarInt(packet.entries.size());
      for (var e : packet.entries) {
         b.writeVarInt(e.level()); b.writeVarInt(e.slot()); b.writeUUID(e.token());
         b.writeItem(e.result()); b.writeItem(e.costA()); b.writeItem(e.costB());
         b.writeVarInt(e.insightCost()); b.writeVarInt(e.maxUses()); b.writeVarInt(e.uses());
         b.writeVarInt(e.villagerXp()); b.writeInt(e.demand());
      }
   }

   public static VillagerMarketSnapshotPacket decode(FriendlyByteBuf b) {
      UUID book = b.readUUID(),request=b.readUUID(); int count = b.readVarInt();
      if (count < 0 || count > 1024) throw new IllegalArgumentException("Invalid profession count");
      List<ResourceLocation> professions = new ArrayList<>();
      for (int i = 0; i < count; i++) professions.add(b.readResourceLocation());
      ResourceLocation profession = b.readResourceLocation(); count = b.readVarInt();
      if (count < 0 || count > 10) throw new IllegalArgumentException("Invalid offer count");
      List<VillagerInsightMarket.Entry> entries = new ArrayList<>();
      for (int i = 0; i < count; i++) {
         int level = b.readVarInt(), slot = b.readVarInt(); UUID token = b.readUUID();
         ItemStack result = b.readItem(), a = b.readItem(), c = b.readItem();
         int insight = b.readVarInt(), max = b.readVarInt(), uses = b.readVarInt(), xp = b.readVarInt(), demand = b.readInt();
         if (level < 1 || level > 5 || slot < 0 || slot > 4 || max < 1 || uses < 0 || insight < 0)
            throw new IllegalArgumentException("Invalid market row");
         entries.add(new VillagerInsightMarket.Entry(profession, level, slot, token, result, a, c, insight, max, uses, xp, demand));
      }
      return new VillagerMarketSnapshotPacket(book, professions, profession, entries,request);
   }

   public static void handle(VillagerMarketSnapshotPacket packet, Supplier<NetworkEvent.Context> supplier) {
      var context = supplier.get();
      context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
         var shopOwner=com.blueeyespark.schoolequipment.client.CompactShopScreen.ownerFor(net.minecraft.client.Minecraft.getInstance().screen,packet.bookId);
         if(shopOwner!=null)
            shopOwner.applyVillagerSnapshot(packet.professions, packet.profession, packet.entries);
         else if (net.minecraft.client.Minecraft.getInstance().screen instanceof com.blueeyespark.schoolequipment.client.BarterPlanningScreen screen && screen.matches(packet.bookId))
            screen.apply(packet);
      }));
      context.setPacketHandled(true);
   }
}
