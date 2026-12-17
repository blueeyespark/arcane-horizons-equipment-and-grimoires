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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * First playable milestone for the nine sanctuary trials: discover a proper
 * sanctuary, charge its matching legacy runestone with a real rune, then
 * make a school-appropriate offering while meditating to record its school's attunement once per player.
 *
 * This is deliberately not the final nine boss/dungeon trial system.
 */
public final class ForgottenSanctuaryTrial {
    private static final String ROOT = "ArcaneHorizonsSanctuaryTrials";
    private ForgottenSanctuaryTrial() {}

    /** Original school names are save identifiers; the offerings are vanilla items only.
     *  No other mod's recipes, loot, registrations or jars are changed.
     */
    static Item offering(String schoolPath) {
        return switch (schoolPath) {
            case "fire" -> Items.BLAZE_POWDER;
            case "ice" -> Items.PACKED_ICE;
            case "lightning" -> Items.COPPER_INGOT;
            case "holy" -> Items.GLOWSTONE_DUST;
            case "blood" -> Items.REDSTONE;
            case "evocation" -> Items.LAPIS_LAZULI;
            case "ender" -> Items.ENDER_PEARL;
            case "nature" -> Items.MOSS_BLOCK;
            case "eldritch" -> Items.ECHO_SHARD;
            default -> Items.AIR;
        };
    }

    /** Every real generated shrine has a distinctive school-palette tip on
     * all four cardinal obelisks. Generic Gateway runes are NOT enough.
     */
    static Block expectedSanctuaryAccent(String schoolPath) {
        return switch (schoolPath) {
            case "fire" -> Blocks.MAGMA_BLOCK;
            case "ice", "holy" -> Blocks.SEA_LANTERN;
            case "lightning" -> Blocks.OXIDIZED_COPPER;
            case "blood" -> Blocks.REDSTONE_BLOCK;
            case "evocation", "ender" -> Blocks.AMETHYST_BLOCK;
            case "nature" -> Blocks.GLOWSTONE;
            case "eldritch" -> Blocks.CRYING_OBSIDIAN;
            default -> Blocks.AIR;
        };
    }

    /** Read-only saved progression. Never creates a new trial or grants a reward. */
    public static boolean completed(ServerPlayer player, String schoolPath) {
        ResourceLocation id = new ResourceLocation("irons_spellbooks", schoolPath);
        if (SchoolFeatureRegistry.legacyIndex(id).isEmpty()) return false;
        CompoundTag retained = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        return retained.getCompound(ROOT).getBoolean(id.toString());
    }

    /** The sealed ninth only accepts a scholar who has completed every
     * public school. Legacy school identifiers are stable across addon sets;
     * Finality and other emerging arts cannot bypass the Eight Foundations.
     */
    public static boolean eightFoundationsComplete(ServerPlayer player) {
        for (String school : new String[]{"fire", "ice", "lightning", "holy",
                "blood", "evocation", "ender", "nature"}) {
            if (!completed(player, school)) return false;
        }
        return true;
    }

    /** Do not grant school proof for a regular Gateway or reconstructed fake altar. */
    static boolean isChargedSanctuary(ServerLevel level, BlockPos pos, BlockState state,
                                     ServerPlayer player, String schoolPath) {
        if (!level.dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)
                || !state.hasProperty(GatewayRunestones.CHARGE)
                || state.getValue(GatewayRunestones.CHARGE) != 2
                || player.isSpectator()) return false;
        if (player.distanceToSqr(pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5) > 36) return false;
        if (!level.getBlockState(pos.below()).is(Blocks.CHISELED_DEEPSLATE)) return false;
        Block accent = expectedSanctuaryAccent(schoolPath);
        if (accent == Blocks.AIR) return false;
        for (int[] offsets : new int[][]{{3,0},{-3,0},{0,3},{0,-3}}) {
            BlockPos obelisk = pos.offset(offsets[0],0,offsets[1]);
            // The registered feature puts pillars beside the altar and
            // the school's genuine accent block on their tips at runeY+1.
            if (!level.hasChunkAt(obelisk) || !level.hasChunkAt(obelisk.above())
                    || level.getBlockState(obelisk).isAir()
                    || !level.getBlockState(obelisk.above()).is(accent)) return false;
        }
        return true;
    }

    public static boolean attempt(ServerLevel level, BlockPos pos, BlockState state,
                                  ServerPlayer player, String schoolPath) {
        if (!isChargedSanctuary(level, pos, state, player, schoolPath)) return false;

        ResourceLocation school = new ResourceLocation("irons_spellbooks", schoolPath);
        if (SchoolFeatureRegistry.legacyIndex(school).isEmpty()) return false;
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag trials = persisted.getCompound(ROOT);
        if (trials.getBoolean(school.toString())) {
            player.displayClientMessage(Component.literal(
                "This " + schoolPath + " sanctuary already recognizes your attunement."), true);
            return true;
        }

        if ("eldritch".equals(schoolPath) && !eightFoundationsComplete(player)) {
            player.displayClientMessage(Component.literal(
                "The ninth seal remains closed. The Eight Foundations must first recognize you."), false);
            return true;
        }

        // Actual native Iron spellcasting is the school exercise; merely
        // buying an offering can never grant a new sanctuary attunement.
        if (!SanctuarySpellProof.recent(player, level, school, pos)) {
            player.displayClientMessage(Component.literal(
                "Demonstrate a real " + schoolPath
                + " spell near this charged sanctuary, then make the offering within five minutes. "
                + SanctuarySchoolFocus.instruction(schoolPath)), false);
            return true;
        }

        // Sneak + empty main hand activates the rune. The offhand holds the
        // school-specific offering. No free attunement from a newly found ruin,
        // no network packet allowing the client to choose its own reward.
        Item required = offering(schoolPath);
        if (required == Items.AIR) return false;
        ItemStack sacrifice = player.getOffhandItem();
        if (!sacrifice.is(required)) {
            player.displayClientMessage(Component.literal(
                "To meditate at this " + schoolPath + " sanctuary, hold "
                + required.getDescription().getString() + " in your offhand."), false);
            return true;
        }

        if (!player.getAbilities().instabuild) sacrifice.shrink(1);
        SanctuarySpellProof.consume(player, school);
        trials.putBoolean(school.toString(), true);
        persisted.put(ROOT, trials);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        player.giveExperiencePoints(30);
        // Store earned research evidence in our own ledger; this never unlocks
        // foreign spells, modifies provider scrolls or grants bypassed rarity.
        com.blueeyespark.schoolequipment.research.ResearchLedger.record(player,
                com.blueeyespark.schoolequipment.research.ResearchLedger.Domain.EXPLORATION,
                "forgotten_sanctuary_attunement", school, 1,
                "Charged native runestone; demonstrated school spell; offered " + required.getDescription().getString());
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
