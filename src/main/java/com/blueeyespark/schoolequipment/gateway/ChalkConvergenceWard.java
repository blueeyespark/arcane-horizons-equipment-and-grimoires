package com.blueeyespark.schoolequipment.gateway;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Shared, server-authoritative casting pipeline for the first two chalk rituals.
 * The class keeps the original Ward name for compatibility with the V1 branch.
 *
 * Never bypass ingredient, pattern or mana validation. Never edits existing
 * Gateway runestones, worldgen, the modpack, or another mod's content.
 */
public final class ChalkConvergenceWard {
    private static final double RADIUS_SQUARED = 64.0D;
    private static final Map<ServerLevel, Map<BlockPos, Long>> COOLDOWNS = new WeakHashMap<>();

    private ChalkConvergenceWard() {}

    private record RitualSpec(Item catalyst, float mana, int durationTicks,
                              int cooldownTicks, MobEffect effect, int amplifier) {}

    private static RitualSpec spec(ChalkRitualPattern.Pattern pattern) {
        return switch (pattern) {
            case CONVERGENCE_WARD -> new RitualSpec(
                    Items.AMETHYST_SHARD, 75.0F, 45 * 20, 60 * 20,
                    MobEffects.ABSORPTION, 1);
            case RESTORATION_BLOOM -> new RitualSpec(
                    Items.EMERALD, 90.0F, 25 * 20, 75 * 20,
                    MobEffects.REGENERATION, 1);
        };
    }

    /** Original V1 entry point remains valid. */
    public static boolean attempt(ServerLevel level, BlockPos center, ServerPlayer caster) {
        return attempt(level, center, caster, ChalkRitualPattern.Pattern.CONVERGENCE_WARD);
    }

    public static boolean attempt(ServerLevel level, BlockPos center, ServerPlayer caster,
                                  ChalkRitualPattern.Pattern pattern) {
        if (caster.isSpectator() || caster.distanceToSqr(
                center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5) > 36.0D)
            return false;

        ChalkRitualPattern.Inspection inspection =
                ChalkRitualPattern.inspect(level, center, pattern);
        if (!inspection.complete()) {
            caster.displayClientMessage(Component.literal("Ritual incomplete: "
                    + String.join("; ", inspection.missing())), false);
            return false;
        }
        RitualSpec ritual = spec(pattern);
        ItemStack catalyst = caster.getOffhandItem();
        if (catalyst.isEmpty() || !catalyst.is(ritual.catalyst())) {
            caster.displayClientMessage(Component.literal(pattern.displayName()
                    + " requires " + ritual.catalyst().getDescription().getString()
                    + " in your offhand."), true);
            return false;
        }

        // One ring-wide cooldown covers distinct rituals at the SAME location,
        // preventing a player from swapping the central glyph for a bypass.
        Map<BlockPos, Long> timers =
                COOLDOWNS.computeIfAbsent(level, ignored -> new HashMap<>());
        long now = level.getGameTime();
        if (timers.size() > 256) {
            Iterator<Map.Entry<BlockPos, Long>> it = timers.entrySet().iterator();
            while (it.hasNext()) if (it.next().getValue() <= now) it.remove();
        }
        long readyAt = timers.getOrDefault(center, 0L);
        if (now < readyAt) {
            caster.displayClientMessage(Component.literal(
                    "The ritual circle is recovering (" + ((readyAt - now + 19) / 20) + "s)."), true);
            return false;
        }

        boolean creative = caster.getAbilities().instabuild;
        MagicData magic = MagicData.getPlayerMagicData(caster);
        float before = magic.getMana();
        if (!creative && (!Float.isFinite(before) || before < ritual.mana())) {
            caster.displayClientMessage(Component.literal(
                    pattern.displayName() + " requires " + (int) ritual.mana() + " mana."), true);
            return false;
        }

        if (!creative) {
            magic.setMana(before - ritual.mana());
            if (!Float.isFinite(magic.getMana())
                    || magic.getMana() > before - ritual.mana() + 0.01F) {
                caster.displayClientMessage(Component.literal(
                        "Mana transfer rejected; ritual canceled without consuming ingredients."), true);
                return false;
            }
        }

        if (!creative) catalyst.shrink(1);
        timers.put(center.immutable(), now + ritual.cooldownTicks());

        int affected = 0;
        for (ServerPlayer target : level.players()) {
            if (target.isSpectator() || target.distanceToSqr(
                    center.getX() + 0.5, center.getY() + 0.5,
                    center.getZ() + 0.5) > RADIUS_SQUARED) continue;
            target.addEffect(new MobEffectInstance(ritual.effect(), ritual.durationTicks(),
                    ritual.amplifier(), false, true, true));
            affected++;
        }
        level.sendParticles(ParticleTypes.ENCHANT,
                center.getX() + 0.5, center.getY() + 0.4, center.getZ() + 0.5,
                90, 2.0, 0.2, 2.0, 0.09);
        level.sendParticles(pattern == ChalkRitualPattern.Pattern.RESTORATION_BLOOM
                        ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.END_ROD,
                center.getX() + 0.5, center.getY() + 0.6, center.getZ() + 0.5,
                35, 2.0, 0.35, 2.0, 0.035);
        level.playSound(null, center, SoundEvents.BEACON_ACTIVATE,
                SoundSource.BLOCKS, 1.0F, pattern == ChalkRitualPattern.Pattern.RESTORATION_BLOOM
                        ? 1.45F : 1.25F);
        caster.displayClientMessage(Component.literal(pattern.displayName()
                + " activated! " + affected + " nearby player(s) affected for "
                + ritual.durationTicks() / 20 + " seconds."), false);
        return true;
    }
}
