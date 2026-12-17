package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * Operator-only, deliberately disposable ritual test scaffold.
 * Builds the REAL nine-school Gateway configuration, not a fake portal.
 * The world is modified only after every block in the bounded volume was
 * verified empty. Never modifies third-party content, existing builds or saves.
 *
 * This is not final ritual circle art; school tokens and an inset floor ring
 * are temporary visual test aids. Activation still requires an Iron spell.
 */
public final class GatewayTestArena {
    private static final int RADIUS = 9;
    private static final int[][] OFFSETS = {
        {-7, 5}, {-8, -2}, {-5, -6}, {0, -8}, {5, -6},
        {8, -2}, {7, 5}, {3, 8}, {-3, 8}
    };
    private static final String[] SCHOOLS = {
        "fire", "ice", "lightning", "holy", "evocation",
        "ender", "blood", "nature", "eldritch"
    };

    private GatewayTestArena() {}

    /** No partial construction: validate registry, bounds and air first. */
    public static String validate(ServerLevel level, BlockPos focus) {
        if (level.dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM))
            return "Build the source Gateway outside the Forgotten Realm.";
        if (focus.getY() < level.getMinBuildHeight() + 2
                || focus.getY() + 7 >= level.getMaxBuildHeight())
            return "Choose a lower or higher testing altitude.";
        for (String school : SCHOOLS) {
            Block rune = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(
                    GatewayRunestones.MODID, school + "_runestone"));
            if (!(rune instanceof GatewayRunestones.Stone))
                return "Missing the real " + school + " runestone registry entry.";
        }
        for (int x = -RADIUS; x <= RADIUS; x++)
            for (int z = -RADIUS; z <= RADIUS; z++)
                for (int y = 0; y <= 6; y++) {
                    BlockPos pos = focus.offset(x, y, z);
                    if (!level.getWorldBorder().isWithinBounds(pos) || !level.hasChunkAt(pos))
                        return "Arena bounds not loaded or outside the world border at " + pos.toShortString();
                    if (!level.getBlockState(pos).isAir())
                        return "Arena obstructed at " + pos.toShortString()
                            + ". Use a fresh empty sky area, not an existing build.";
                }
        return null;
    }

    /** focus = exactly one block below the player's feet. */
    public static boolean build(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos focus = player.blockPosition().below();
        String failure = validate(level, focus);
        if (failure != null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(failure));
            return false;
        }
        // Readable floor ring at radius 7-9, central focus and unobstructed veil.
        // All decorative marks are on the floor, never in the portal opening.
        for (int x = -RADIUS; x <= RADIUS; x++)
            for (int z = -RADIUS; z <= RADIUS; z++) {
                int r2 = x * x + z * z;
                BlockState floor = r2 >= 49 && r2 <= 81
                        ? Blocks.POLISHED_DEEPSLATE.defaultBlockState()
                        : Blocks.DEEPSLATE_TILES.defaultBlockState();
                if (r2 >= 56 && r2 <= 68) floor = Blocks.CALCITE.defaultBlockState();
                level.setBlock(focus.offset(x, 0, z), floor, 2);
            }
        level.setBlock(focus, GatewayRunestones.MANA_FOCUS.get().defaultBlockState(), 3);

        // Canonical exact-height nine real runestones; ready to verify actual
        // Iron spell-triggered convergence. No simulated portal or free spells.
        for (int i = 0; i < SCHOOLS.length; i++) {
            int[] offset = OFFSETS[i];
            BlockPos base = focus.offset(offset[0], 1, offset[1]);
            level.setBlock(base, Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 3);
            Block rune = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(
                    GatewayRunestones.MODID, SCHOOLS[i] + "_runestone"));
            level.setBlock(base.above(), rune.defaultBlockState()
                    .setValue(GatewayRunestones.CHARGE, 2), 3);
            // Embedded school pedestals keep the circle visually legible.
            level.setBlock(focus.offset(offset[0], 0, offset[1]),
                    Blocks.SEA_LANTERN.defaultBlockState(), 2);
        }
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "Gateway test scaffold created. Real runestones: 9/9 charged. "
                + "Stand on the Mana Focus and cast a real Iron spell to test the six-second ritual. "
                + "This is a disposable scaffold, NOT finalized circle artwork."));
        return true;
    }
}
