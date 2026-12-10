package com.blueeyespark.schoolequipment.command;
import com.blueeyespark.schoolequipment.research.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
/** Player inspection commands follow the same features; operators retain authoring diagnostics. */
public final class IndexCommandAccess {
   public static boolean allowed(CommandSourceStack source,IndexFeature feature){return source.hasPermission(2)||source.getEntity() instanceof ServerPlayer player&&IndexAccess.allowed(player)&&IndexFeatureAccess.get(player.serverLevel()).owned(player.getUUID(),feature);}
   private IndexCommandAccess(){}
}
