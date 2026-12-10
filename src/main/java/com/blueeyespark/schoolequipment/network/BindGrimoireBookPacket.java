package com.blueeyespark.schoolequipment.network;

import com.blueeyespark.schoolequipment.grimoire.MasterGrimoireItem;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public final class BindGrimoireBookPacket {
   public static void handle(BindGrimoireBookPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context context = (NetworkEvent.Context)contextSupplier.get();
      context.enqueueWork(() -> {
         ServerPlayer player = context.getSender();
         if (player != null) {
            Optional<ItemStack> source = GrimoireLocator.findSource(player);
            if (source.isEmpty()) {
               MasterGrimoireItem.showMissingSource(player);
            } else {
               GrimoireLocator.findMaster(player).ifPresentOrElse(
                  master -> MasterGrimoireItem.bindBook(master, source.get(), player),
                  () -> MasterGrimoireItem.showMissingEquippedMaster(player));
            }
         }
      });
      context.setPacketHandled(true);
   }
}
