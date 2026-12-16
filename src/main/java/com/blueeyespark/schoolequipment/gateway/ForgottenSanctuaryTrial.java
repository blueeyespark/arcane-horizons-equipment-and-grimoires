package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * First playable milestone for the nine sanctuary trials: discover a proper
 * sanctuary, charge its matching legacy runestone with a real rune, then
 * meditate to record its school's attunement once per player.
 *
 * This is deliberately not the final nine boss/dungeon trial system.
 */
public final class ForgottenSanctuaryTrial {
    private static final String ROOT = "ArcaneHorizonsSanctuaryTrials";
    private ForgottenSanctuaryTrial() {}

    public static boolean attempt(ServerLevel level, BlockPos pos, BlockState state,
                                  ServerPlayer player, String schoolPath) {
        if (!level.dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)
                || !state.hasProperty(GatewayRunestones.CHARGE)
                || state.getValue(GatewayRunestones.CHARGE) != 2
                || player.isSpectator()) return false;
        if (player.distanceToSqr(pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5) > 36) return false;

        // Prevent any ordinary nine-rune Gateway altar being mistaken for a
        // sanctuary. The actual generated courtyard has a carved pedestal and
        // four cardinal obelisks three blocks from its center.
        if (!level.getBlockState(pos.below()).is(Blocks.CHISELED_DEEPSLATE)) return false;
        for (int[] offsets : new int[][]{{3,0},{-3,0},{0,3},{0,-3}}) {
            BlockPos obelisk = pos.offset(offsets[0],0,offsets[1]);
            if (!level.hasChunkAt(obelisk)
                    || level.getBlockState(obelisk).isAir()) return false;
        }

        ResourceLocation school = new ResourceLocation("irons_spellbooks", schoolPath);
        if (SchoolFeatureRegistry.legacyIndex(school).isEmpty()) return false;
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag trials = persisted.getCompound(ROOT);
        if (trials.getBoolean(school.toString())) {
            player.displayClientMessage(Component.literal(
                "This " + schoolPath + " sanctuary already recognizes your attunement."), true);
            return true;
        }

        trials.putBoolean(school.toString(), true);
        persisted.put(ROOT, trials);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        player.giveExperiencePoints(30);
        level.sendParticles(ParticleTypes.ENCHANT, pos.getX()+0.5,
                pos.getY()+0.7, pos.getZ()+0.5, 70, 1.5, 0.5, 1.5, 0.08);
        level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT,
                SoundSource.BLOCKS, 1.0F, 1.5F);
        player.displayClientMessage(Component.literal(
                "Sanctuary attuned: " + schoolPath
                  + ". The ancient glyph remembers your offering."), false);
        return true;
    }
}
