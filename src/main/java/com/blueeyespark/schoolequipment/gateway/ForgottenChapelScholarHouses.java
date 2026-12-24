package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Two optional detached Chapel outbuildings and one shared paved courtyard:
 * the school scribe's guesthouse and the Eight Foundations supply workshop.
 *
 * This is an all-or-nothing addition: a bounded terrain preflight of both
 * buildings AND the connecting courtyard precedes every world write.
 * If another mod placed anything here, the main Chapel simply keeps its
 * nave/galleries/crypt and the optional village remains absent.
 */
public final class ForgottenChapelScholarHouses {
    private ForgottenChapelScholarHouses() {}

    private static boolean safe(WorldGenLevel level, BlockPos floor,
                                boolean existingChapelPath) {
        if (!level.hasChunkAt(floor)
                || !level.getWorldBorder().isWithinBounds(floor)
                || floor.getY() < level.getMinBuildHeight() + 2
                || floor.getY() + 7 >= level.getMaxBuildHeight()) return false;
        BlockState ground = level.getBlockState(floor);
        boolean ownApproach = existingChapelPath
                && ground.is(Blocks.POLISHED_DEEPSLATE);
        if (ground.isAir() || !ground.getFluidState().isEmpty()
                || level.getBlockEntity(floor) != null
                || !(ownApproach || SanctuaryTrialVault.safeNaturalTerrain(ground)))
            return false;
        for (int y = 1; y <= 7; y++) {
            BlockPos pos = floor.above(y);
            BlockState state = level.getBlockState(pos);
            if (!level.hasChunkAt(pos)
                    || !level.getWorldBorder().isWithinBounds(pos)
                    || !state.canBeReplaced()
                    || !state.getFluidState().isEmpty()
                    || level.getBlockEntity(pos) != null) return false;
        }
        return true;
    }

    public static boolean build(WorldGenLevel level, BlockPos origin) {
        // The courtyard connects to the Chapel's existing southern walk.
        // Validate once, before either building can make the other's checks
        // fail or cause partial construction.
        for (int x = -9; x <= 9; x++) {
            BlockPos floor = origin.offset(x, -1, 7);
            if (!safe(level, floor, Math.abs(x) <= 1)) return false;
        }
        for (int side : new int[]{-1, 1}) {
            for (int d = 7; d <= 11; d++)
                for (int z = 8; z <= 13; z++) {
                    if (!safe(level, origin.offset(side * d, -1, z), false))
                        return false;
                }
        }
        // The connecting courtyard is shared by the two detached buildings.
        for (int x = -9; x <= 9; x++)
            level.setBlock(origin.offset(x, -1, 7),
                    (x % 4 == 0 ? Blocks.CHISELED_DEEPSLATE
                                  : Blocks.POLISHED_DEEPSLATE).defaultBlockState(), 2);
        for (int side : new int[]{-1, 1}) {
            for (int d = 7; d <= 11; d++)
                for (int z = 8; z <= 13; z++) {
                    int x = side * d;
                    level.setBlock(origin.offset(x, -1, z),
                            Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
                    boolean wall = d == 7 || d == 11 || z == 8 || z == 13;
                    for (int y = 0; y <= 4; y++) {
                        if (!wall) continue;
                        // The northern doorway opens directly to the path.
                        if (d == 9 && z == 8 && y <= 2) continue;
                        boolean pillar = (d == 7 || d == 11)
                                && (z == 8 || z == 13);
                        boolean window = (d == 7 || d == 11)
                                && z == 10 && y >= 2 && y <= 3;
                        level.setBlock(origin.offset(x, y, z),
                                (window ? Blocks.PURPLE_STAINED_GLASS_PANE
                                        : pillar ? Blocks.POLISHED_BLACKSTONE_BRICKS
                                        : Blocks.STONE_BRICKS).defaultBlockState(), 2);
                    }
                    level.setBlock(origin.offset(x, 5, z),
                            Blocks.DEEPSLATE_TILES.defaultBlockState(), 2);
                    if (d == 9) level.setBlock(origin.offset(x, 6, z),
                            Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState(), 2);
                }
            // Warm desk light at the back wall of each four-wide room.
            level.setBlock(origin.offset(side * 9, 4, 12),
                    Blocks.SEA_LANTERN.defaultBlockState(), 2);

            if (side == -1) {
                // Scribe's guesthouse: readable book curriculum and a
                // dedicated study workstation, not a spell-giving machine.
                level.setBlock(origin.offset(-8, 0, 11),
                        Blocks.LECTERN.defaultBlockState()
                            .setValue(HorizontalDirectionalBlock.FACING,
                                      Direction.NORTH), 2);
                BlockPos shelfPos = origin.offset(-10, 0, 11);
                level.setBlock(shelfPos,
                        Blocks.CHISELED_BOOKSHELF.defaultBlockState(), 2);
                if (level.getBlockEntity(shelfPos) instanceof
                        ChiseledBookShelfBlockEntity shelf) {
                    shelf.setItem(0, ForgottenAcademyJournals.studyGuide(
                            "blood", "evocation"));
                    shelf.setItem(1, ForgottenAcademyJournals.studyGuide(
                            "ender", "nature"));
                    shelf.setChanged();
                }
                level.setBlock(origin.offset(-10, 0, 9),
                        Blocks.BOOKSHELF.defaultBlockState(), 2);
            } else {
                // Workshop cache contains one sample reagent per public
                // Foundation. No Iron spell, scroll, addon item, or school
                // attunement is created or bypassed.
                level.setBlock(origin.offset(8, 0, 11),
                        Blocks.SMITHING_TABLE.defaultBlockState(), 2);
                level.setBlock(origin.offset(10, 0, 11),
                        Blocks.BREWING_STAND.defaultBlockState(), 2);
                BlockPos chestPos = origin.offset(9, 0, 12);
                level.setBlock(chestPos, Blocks.CHEST.defaultBlockState()
                        .setValue(ChestBlock.FACING, Direction.NORTH), 2);
                if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
                    ItemStack[] lessons = {
                        new ItemStack(Items.BLAZE_POWDER),
                        new ItemStack(Items.PACKED_ICE),
                        new ItemStack(Items.COPPER_INGOT),
                        new ItemStack(Items.GLOWSTONE_DUST),
                        new ItemStack(Items.REDSTONE),
                        new ItemStack(Items.LAPIS_LAZULI),
                        new ItemStack(Items.ENDER_PEARL),
                        new ItemStack(Blocks.MOSS_BLOCK.asItem())
                    };
                    for (int i = 0; i < lessons.length; i++)
                        chest.setItem(i, lessons[i]);
                    chest.setChanged();
                }
            }
        }
        return true;
    }
}
