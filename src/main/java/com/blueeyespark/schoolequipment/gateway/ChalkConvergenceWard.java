package com.blueeyespark.schoolequipment.gateway;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * First playable chalk ritual: a small, cooperative Convergence Ward.
 * The player must finish the four-school inscription, hold an amethyst
 * shard in their OFFHAND, and click its Evocation center bare-handed.
 *
 * Uses the existing Iron's Spells mana API; does not change the Gateway
 * portal, consume a runestone or require a Master Grimoire.
 */
public final class ChalkConvergenceWard {
    private static final float MANA_COST = 75.0F;
    private static final int DURATION = 45 * 20;
    private static final int COOLDOWN = 60 * 20;
    private static final double RADIUS_SQUARED = 64.0D;
    private static final Map<ServerLevel, Map<BlockPos, Long>> COOLDOWNS = new WeakHashMap<>();

    private ChalkConvergenceWard() {}

    public static boolean attempt(ServerLevel level, BlockPos center, ServerPlayer caster) {
        // Never ask the server to load distant chunks: the inspector itself
        // verifies a bounded 5x5 region before accepting the pattern.
        ChalkRitualPattern.Inspection inspection = ChalkRitualPattern.inspect(level, center);
        if (!inspection.complete()) {
            caster.displayClientMessage(Component.literal("Ritual incomplete: "
                + String.join("; ", inspection.missing())), false);
            return false;
        }

        ItemStack catalyst = caster.getOffhandItem();
        if (!catalyst.is(Items.AMETHYST_SHARD) || catalyst.isEmpty()) {
            caster.displayClientMessage(Component.literal(
                "The Convergence Ward requires an amethyst shard in your offhand."), true);
            return false;
        }

        Map<BlockPos, Long> timers = COOLDOWNS.computeIfAbsent(level, ignored -> new HashMap<>());
        long now = level.getGameTime();
        // Clear expired timestamps on activation instead of scanning every tick.
        if (timers.size() > 256) {
            Iterator<Map.Entry<BlockPos, Long>> it = timers.entrySet().iterator();
            while (it.hasNext()) {
                if (it.next().getValue() <= now) it.remove();
            }
        }
        long readyAt = timers.getOrDefault(center, 0L);
        if (now < readyAt) {
            caster.displayClientMessage(Component.literal(
                "These inscriptions are still recovering (" + ((readyAt - now + 19) / 20) + "s)."), true);
            return false;
        }

        MagicData magic = MagicData.getPlayerMagicData(caster);
        float before = magic.getMana();
        if (!caster.getAbilities().instabuild
                && (!Float.isFinite(before) || before < MANA_COST)) {
            caster.displayClientMessage(Component.literal(
                "Convergence Ward requires 75 mana."), true);
            return false;
        }

        // The ritual is server-authoritative. Canceling or rejecting the mana
        // debit must never result in free buffs or consumed reagents.
        if (!caster.getAbilities().instabuild) {
            magic.setMana(before - MANA_COST);
            if (!Float.isFinite(magic.getMana())
                    || magic.getMana() > before - MANA_COST + 0.01F) {
                caster.displayClientMessage(Component.literal(
                    "The mana transfer was rejected; the ritual did not activate."), true);
                return false;
            }
        }

        if (!caster.getAbilities().instabuild) catalyst.shrink(1);
        timers.put(center.immutable(), now + COOLDOWN);

        int protectedPlayers = 0;
        for (ServerPlayer ally : level.players()) {
            if (ally.distanceToSqr(center.getX() + 0.5, center.getY() + 0.5,
                    center.getZ() + 0.5) > RADIUS_SQUARED) continue;
            ally.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,
                    DURATION, 1, false, true, true));
            protectedPlayers++;
        }
        level.sendParticles(ParticleTypes.ENCHANT,
                center.getX() + 0.5, center.getY() + 0.4, center.getZ() + 0.5,
                90, 2.0, 0.2, 2.0, 0.09);
        level.sendParticles(ParticleTypes.END_ROD,
                center.getX() + 0.5, center.getY() + 0.6, center.getZ() + 0.5,
                35, 2.0, 0.35, 2.0, 0.035);
        level.playSound(null, center, SoundEvents.BEACON_ACTIVATE,
                SoundSource.BLOCKS, 1.0F, 1.25F);
        caster.displayClientMessage(Component.literal("Convergence Ward awakened! "
                + protectedPlayers + " nearby player(s) protected for 45 seconds."), false);
        return true;
    }
}
