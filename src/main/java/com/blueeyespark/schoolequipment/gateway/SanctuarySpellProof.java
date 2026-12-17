package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry;
import io.redspace.ironsspellbooks.api.events.SpellOnCastEvent;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Sanctuary exercise: successfully cast a registered, enabled spell of the
 * correct school near the actual charged sanctuary, then present an offering.
 * Works with native Iron spell events (including addon spells in Iron schools),
 * without adding or patching other mods' spell implementations.
 */
public final class SanctuarySpellProof {
    private static final String ROOT = "ArcaneHorizonsSanctuarySpellProofsV1";
    private static final long VALID_TICKS = 5L * 60L * 20L;
    private static final int R = 5;

    private SanctuarySpellProof() {}

    public static void onSpellCast(SpellOnCastEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(player.level() instanceof ServerLevel level)
                || !level.dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)
                || player.isSpectator() || event.getSchoolType() == null) return;
        ResourceLocation school = event.getSchoolType().getId();
        ResourceLocation spellId = ResourceLocation.tryParse(event.getSpellId());
        if (school == null || spellId == null || SchoolFeatureRegistry.legacyIndex(school).isEmpty()) return;
        var spell = SpellRegistry.getSpell(spellId);
        if (spell == null || !spellId.equals(spell.getSpellResource())
                || !spell.isEnabled() || spell.getSchoolType() == null
                || !school.equals(spell.getSchoolType().getId())) return;

        Block rune = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(
                GatewayRunestones.MODID, school.getPath() + "_runestone"));
        if (rune == null || rune == Blocks.AIR) return;

        BlockPos feet = player.blockPosition();
        BlockPos found = null;
        double closest = Double.POSITIVE_INFINITY;
        // Bounded server-only scan ON CAST, never per tick or by forced chunk loads.
        for (BlockPos near : BlockPos.betweenClosed(
                feet.offset(-R,-3,-R), feet.offset(R,3,R))) {
            if (!level.hasChunkAt(near)) continue;
            if (!level.getBlockState(near).is(rune)
                    || !ForgottenSanctuaryTrial.isChargedSanctuary(level, near,
                        level.getBlockState(near), player, school.getPath())) continue;
            double dist = near.distSqr(feet);
            if (dist < closest) { closest = dist; found = near.immutable(); }
        }
        if (found == null) return;
        // Every school has a different genuine physical challenge: a lit
        // campfire, powdered-snow cauldron, conductor, target, composter, etc.
        // The successful Iron cast counts only while that school's own focus
        // is in its correct world state at this specific charged altar.
        if (!SanctuarySchoolFocus.activated(level, found, school.getPath())) {
            if (player.connection != null)
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    SanctuarySchoolFocus.instruction(school.getPath())), true);
            return;
        }
        // Forbidden Eldritch spells cannot establish a provisional trial
        // until the eight genuine public school records are complete.
        if ("eldritch".equals(school.getPath())
                && !ForgottenSanctuaryTrial.eightFoundationsComplete(player)) return;

        CompoundTag retained = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag proofs = retained.getCompound(ROOT);
        CompoundTag proof = new CompoundTag();
        proof.putLong("altar", found.asLong());
        proof.putLong("tick", level.getGameTime());
        proofs.put(school.toString(), proof);
        retained.put(ROOT, proofs);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, retained);
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                "Sanctuary recognizes your " + school.getPath()
                + " spell. Offer the matching reagent at its runestone within five minutes."), true);
    }

    public static boolean recent(ServerPlayer player, ServerLevel level,
                                  ResourceLocation school, BlockPos altar) {
        if (!level.dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)) return false;
        CompoundTag retained = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag proof = retained.getCompound(ROOT).getCompound(school.toString());
        if (!proof.contains("altar", 4) || !proof.contains("tick", 4)
                || BlockPos.of(proof.getLong("altar")).distSqr(altar) != 0) return false;
        long age = level.getGameTime() - proof.getLong("tick");
        return age >= 0L && age <= VALID_TICKS;
    }

    public static void consume(ServerPlayer player, ResourceLocation school) {
        CompoundTag retained = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag proofs = retained.getCompound(ROOT);
        proofs.remove(school.toString());
        retained.put(ROOT, proofs);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, retained);
    }
}
