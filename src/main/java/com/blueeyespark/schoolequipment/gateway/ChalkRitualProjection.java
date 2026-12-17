package com.blueeyespark.schoolequipment.gateway;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Occultism-inspired pattern projection, implemented independently.
 * Displays temporary school-aware particle guides instead of auto-building
 * circles or copying Occultism assets, books, or progression.
 */
@Mod.EventBusSubscriber(modid = GatewayRunestones.MODID)
public final class ChalkRitualProjection {
    private static final Map<UUID, Active> ACTIVE = new ConcurrentHashMap<>();
    private static final long PREVIEW_TICKS = 30 * 20;

    private record Active(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,
                          BlockPos center, ChalkRitualPattern.Pattern pattern, long expires) {}
    private ChalkRitualProjection() {}

    /** Sneak-inspection again switches off the temporary projection. */
    public static void toggle(ServerPlayer player, BlockPos center,
                              ChalkRitualPattern.Pattern pattern) {
        long now = player.serverLevel().getGameTime();
        Active old = ACTIVE.get(player.getUUID());
        if (old != null && old.center().equals(center)
                && old.pattern() == pattern && now < old.expires()
                && old.dimension().equals(player.serverLevel().dimension())) {
            ACTIVE.remove(player.getUUID());
            player.displayClientMessage(Component.literal(
                "Chalk formation projection closed."), true);
            return;
        }
        // One small in-world 5x5 pattern per player, no chunk tickets and no
        // persistent data pollution. Repeated use refreshes rather than stacks.
        ACTIVE.put(player.getUUID(), new Active(player.serverLevel().dimension(),
                center.immutable(), pattern, now + PREVIEW_TICKS));
        player.displayClientMessage(Component.literal(
            "Projecting " + pattern.displayName()
            + " for 30 seconds. Sneak-inspect again to hide."), true);
        ChalkRitualPattern.showPreview(player.serverLevel(), center, pattern);
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.player instanceof ServerPlayer player)) return;
        Active active = ACTIVE.get(player.getUUID());
        if (active == null) return;
        var level = player.serverLevel();
        if (level.getGameTime() >= active.expires()
                || !level.dimension().equals(active.dimension())
                || player.distanceToSqr(active.center().getX() + .5,
                        active.center().getY() + .5, active.center().getZ() + .5) > 144
                || !level.hasChunkAt(active.center())) {
            ACTIVE.remove(player.getUUID());
            return;
        }
        if (level.getGameTime() % 20 == 0)
            ChalkRitualPattern.showPreview(level, active.center(), active.pattern());
    }

    @SubscribeEvent
    public static void logOut(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIVE.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void clonePlayer(PlayerEvent.Clone event) {
        ACTIVE.remove(event.getOriginal().getUUID());
    }

    @SubscribeEvent
    public static void stopped(net.minecraftforge.event.server.ServerStoppedEvent event) {
        ACTIVE.clear();
    }
}
