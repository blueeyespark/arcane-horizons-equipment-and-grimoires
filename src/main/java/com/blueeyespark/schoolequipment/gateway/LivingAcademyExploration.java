package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Lightweight exploration trigger for the first playable sector test.
 * A player must walk near an existing centerline frontier. The fixed 48
 * piece cap, three-second cadence, world-border and empty-volume checks
 * prevent runaway worldgen. No persistent room ever regenerates here.
 */
@Mod.EventBusSubscriber(modid = "school_equipment_complements")
public final class LivingAcademyExploration {
    private LivingAcademyExploration() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (!player.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)) return;
        if (player.tickCount % 60 != 0) return;
        BlockPos anchor = GatewayArrival.existingAcademyOrigin(player.serverLevel());
        if (anchor == null) return;
        var data = LivingAcademySectors.get(player.serverLevel());
        if (data.count() >= 48) return;
        var result = data.expandNear(player.serverLevel(), anchor, player.blockPosition());
        if (result.success())
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "The Living Academy reveals a new passage: " + result.message()));
    }
}
