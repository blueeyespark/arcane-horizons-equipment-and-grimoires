package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.client.MasterGrimoireScreen;
import com.blueeyespark.schoolequipment.item.SlotUpgradeReclamation;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

/** Display-only snapshot. Neither prices nor upgrade ownership are inferred on the client. */
public record SlotUpgradeSnapshotPacket(UUID bookId, List<SlotUpgradeReclamation.Entry> entries) {
   private static final int MAX_ENTRIES = 512;

   public SlotUpgradeSnapshotPacket {
      if (entries.size() > MAX_ENTRIES) throw new IllegalArgumentException("Too many Curios slot types");
      entries = List.copyOf(entries);
   }

   public static SlotUpgradeSnapshotPacket from(UUID bookId, Player player) {
      return new SlotUpgradeSnapshotPacket(bookId, SlotUpgradeReclamation.entries(player));
   }

   public static void send(ServerPlayer player, UUID bookId) {
      ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), from(bookId, player));
   }

   public static void encode(SlotUpgradeSnapshotPacket packet, FriendlyByteBuf buffer) {
      buffer.writeUUID(packet.bookId); buffer.writeVarInt(packet.entries.size());
      for (var entry : packet.entries) {
         buffer.writeUtf(entry.slot(), 192); buffer.writeVarInt(entry.installed()); buffer.writeVarInt(entry.totalSlots());
         buffer.writeBoolean(entry.removable()); buffer.writeUUID(entry.upgradeId()); buffer.writeVarInt(entry.buyback());
      }
   }

   public static SlotUpgradeSnapshotPacket decode(FriendlyByteBuf buffer) {
      UUID bookId = buffer.readUUID(); int count = buffer.readVarInt();
      if (count < 0 || count > MAX_ENTRIES) throw new IllegalArgumentException("Invalid slot count: " + count);
      List<SlotUpgradeReclamation.Entry> entries = new ArrayList<>(count);
      for (int i = 0; i < count; i++) {
         String slot = buffer.readUtf(192); int owned = buffer.readVarInt(), total = buffer.readVarInt();
         boolean removable = buffer.readBoolean(); UUID upgradeId = buffer.readUUID(); int buyback = buffer.readVarInt();
         if (slot.isBlank() || owned < 0 || total < 0 || buyback < 0) throw new IllegalArgumentException("Invalid slot entry");
         entries.add(new SlotUpgradeReclamation.Entry(slot, owned, total, removable, upgradeId, buyback));
      }
      return new SlotUpgradeSnapshotPacket(bookId, entries);
   }

   public static void handle(SlotUpgradeSnapshotPacket packet, Supplier<NetworkEvent.Context> supplier) {
      var context = supplier.get();
      context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
         var shopOwner=com.blueeyespark.schoolequipment.client.CompactShopScreen.ownerFor(net.minecraft.client.Minecraft.getInstance().screen,packet.bookId);
         if(shopOwner!=null)
            shopOwner.applySlotSnapshot(packet.entries);
      }));
      context.setPacketHandled(true);
   }
}
