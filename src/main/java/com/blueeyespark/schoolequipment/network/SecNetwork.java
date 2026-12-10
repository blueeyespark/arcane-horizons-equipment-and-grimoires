package com.blueeyespark.schoolequipment.network;

import net.minecraftforge.network.simple.SimpleChannel;

/** @deprecated */
@Deprecated(
   forRemoval = false
)
public final class SecNetwork {
   public static final SimpleChannel CHANNEL = ArcaneHorizonsNetwork.CHANNEL;

   private SecNetwork() {
   }

   public static void register() {
      ArcaneHorizonsNetwork.register();
   }
}
