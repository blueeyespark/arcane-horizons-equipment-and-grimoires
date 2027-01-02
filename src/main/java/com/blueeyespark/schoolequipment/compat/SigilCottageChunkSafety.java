package com.blueeyespark.schoolequipment.compat;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Run SigilCast's unchanged stocking policy after chunk publication, never inside its load callback. */
@Mod.EventBusSubscriber(modid="school_equipment_complements")
public final class SigilCottageChunkSafety {
    private static final ConcurrentLinkedQueue<WeakReference<LevelChunk>> PENDING = new ConcurrentLinkedQueue<>();
    private static Method nativeStock;
    private static boolean logged;

    private SigilCottageChunkSafety() {}

    public static void defer(ServerLevel level, LevelChunk chunk) {
        // The original callback only visits chiseled shelves. Empty chunks require no deferred work.
        if (chunk.getBlockEntities().values().stream().anyMatch(ChiseledBookShelfBlockEntity.class::isInstance)) {
            PENDING.add(new WeakReference<>(chunk));
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        // Work caused by stocking a neighboring chunk belongs to a later tick.
        int count = PENDING.size();
        for (int i = 0; i < count; i++) {
            var reference = PENDING.poll();
            if (reference == null) break;
            var chunk = reference.get();
            if (chunk == null || !(chunk.getLevel() instanceof ServerLevel level)
                    || level.getServer() != event.getServer()) continue;
            var pos = chunk.getPos();
            // Do not force load, resurrect an unloaded chunk, or stock a replacement instance.
            if (level.getChunkSource().getChunkNow(pos.x, pos.z) != chunk) continue;
            invokeNative(level, chunk);
        }
    }

    private static void invokeNative(ServerLevel level, LevelChunk chunk) {
        try {
            if (nativeStock == null) nativeStock = Class.forName("com.myday.sigilcast.spell.CottageBooks")
                    .getMethod("onChunkLoaded", ServerLevel.class, LevelChunk.class);
            nativeStock.invoke(null, level, chunk);
            if (!logged) {
                System.out.println("AH_SIGIL_COTTAGE_DEFERRED native stocking completed after chunk publication");
                logged = true;
            }
        } catch (InvocationTargetException exception) {
            var cause = exception.getCause();
            if (cause instanceof RuntimeException runtime) throw runtime;
            if (cause instanceof Error error) throw error;
            throw new IllegalStateException("Native SigilCast cottage stocking failed", cause);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unsupported native SigilCast cottage callback", exception);
        }
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        PENDING.clear();
        logged = false;
    }
}
