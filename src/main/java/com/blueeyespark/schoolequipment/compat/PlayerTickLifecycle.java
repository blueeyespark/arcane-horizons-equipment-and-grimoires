package com.blueeyespark.schoolequipment.compat;

import net.minecraftforge.event.TickEvent;

/** A removed entity no longer owns usable capabilities; never revive it just to tick an addon. */
public final class PlayerTickLifecycle {
    private PlayerTickLifecycle() {}

    public static boolean removed(TickEvent.PlayerTickEvent event) {
        return event.player.isRemoved();
    }

    public static boolean removedPlayer(net.minecraft.world.entity.player.Player player) {
        return player != null && player.isRemoved();
    }
}
