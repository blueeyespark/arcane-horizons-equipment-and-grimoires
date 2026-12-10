package com.blueeyespark.schoolequipment.command;

import net.minecraftforge.event.RegisterCommandsEvent;

/** @deprecated */
@Deprecated(
   forRemoval = false
)
public final class SecCommands {
   private SecCommands() {
   }

   public static void register(RegisterCommandsEvent event) {
      ArcaneHorizonsCommands.register(event);
   }
}
