package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.PacketDistributor;

public final class GrimoireSync {
   private GrimoireSync() {}

   public static void send(ServerPlayer player, ItemStack master, boolean openScreen) {
      boolean earned=com.blueeyespark.schoolequipment.research.IndexAccess.observe(player,master);
      var features=com.blueeyespark.schoolequipment.research.IndexFeatureAccess.get(player.serverLevel());
      ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
         new GrimoireSnapshotPacket(GrimoireData.bookId(master), GrimoireData.revision(master),
            master.getTag() == null ? null : master.getTag().copy(), openScreen, earned,earned?features.mask(player.getUUID()):0,features.revision(player.getUUID())));
   }
}
