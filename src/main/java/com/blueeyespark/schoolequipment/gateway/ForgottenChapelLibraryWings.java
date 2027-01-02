package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Paired book galleries for the Forgotten Chapel. Both wings are constructed
 * together or neither is: this feature is NEVER allowed to pave over existing
 * structures, fluid, ore caches or any block entity. A small safe nave still
 * spawns if nearby terrain does not permit the annexes.
 */
public final class ForgottenChapelLibraryWings {
    private ForgottenChapelLibraryWings() {}

    private static boolean canBuildWing(WorldGenLevel world, BlockPos origin, int side) {
        for (int distance = 7; distance <= 12; distance++)
            for (int z = -4; z <= 4; z++) {
                BlockPos floor = origin.offset(side * distance, -1, z);
                BlockState ground = world.getBlockState(floor);
                if (ground.isAir() || !ground.getFluidState().isEmpty()
                        || !world.hasChunkAt(floor)
                        || !SanctuaryTrialVault.safeNaturalTerrain(ground)
                        || world.getBlockEntity(floor) != null
                        || !world.getWorldBorder().isWithinBounds(floor)) return false;
                for (int y = 0; y <= 6; y++) {
                    BlockPos pos = floor.above(y + 1);
                    BlockState state = world.getBlockState(pos);
                    if (!state.canBeReplaced() || !state.getFluidState().isEmpty()
                            || world.getBlockEntity(pos) != null
                            || !world.getWorldBorder().isWithinBounds(pos))
                        return false;
                }
            }
        return true;
    }

    public static boolean build(WorldGenLevel world, BlockPos origin) {
        if (!canBuildWing(world, origin, -1) || !canBuildWing(world, origin, 1))
            return false;
        for (int side : new int[]{-1,1}) {
            for (int distance = 7; distance <= 12; distance++)
                for (int z = -4; z <= 4; z++) {
                    int x = side * distance;
                    world.setBlock(origin.offset(x, -1, z),
                            Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
                    boolean edge = distance == 12 || Math.abs(z) == 4;
                    for (int y = 0; y <= 4; y++)
                        if (edge)
                            world.setBlock(origin.offset(x, y, z),
                                    ((distance + z + y) % 11 == 0
                                        ? Blocks.CHISELED_DEEPSLATE : Blocks.STONE_BRICKS)
                                        .defaultBlockState(), 2);
                    world.setBlock(origin.offset(x, 5, z),
                            Blocks.DEEPSLATE_TILES.defaultBlockState(), 2);
                    // Extra lit roof ridge; leaves plenty of space for books.
                    if (distance == 10 && Math.abs(z) <= 2)
                        world.setBlock(origin.offset(x, 6, z),
                                Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState(), 2);
                }
            // Walkway joins the existing nave, opening only our own chapel
            // wall and no pre-existing terrain or block entities.
            for (int z = -1; z <= 1; z++)
                for (int y = 0; y <= 2; y++)
                    world.setBlock(origin.offset(side * 6, y, z),
                            Blocks.AIR.defaultBlockState(), 2);
            // Long shelves on the exterior walls. Keep a broad center aisle
            // between the two reading rows rather than obstructing movement.
            for (int z = -3; z <= 3; z++) {
                if (z == 0) continue;
                for (int y = 0; y <= 2; y++) {
                    world.setBlock(origin.offset(side * 11, y, z),
                            Blocks.BOOKSHELF.defaultBlockState(), 2);
                    world.setBlock(origin.offset(side * 8, y, z),
                            (z % 3 == 0 ? Blocks.CHISELED_BOOKSHELF : Blocks.BOOKSHELF)
                                    .defaultBlockState(), 2);
                }
            }
            // The study shelves are real interactable chiseled bookshelves,
            // not visual-only props. Their readable pages cover the Eight
            // Foundations while preserving Iron's real research progression.
            for (int z : new int[]{-3, 3}) {
                BlockPos shelfPos = origin.offset(side * 8, 1, z);
                if (world.getBlockEntity(shelfPos) instanceof
                        net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity shelf) {
                    shelf.setItem(0, side < 0
                        ? (z < 0
                            ? ForgottenAcademyJournals.studyGuide("fire", "ice")
                            : ForgottenAcademyJournals.studyGuide("blood", "evocation"))
                        : (z < 0
                            ? ForgottenAcademyJournals.studyGuide("lightning", "holy")
                            : ForgottenAcademyJournals.studyGuide("ender", "nature")));
                    shelf.setChanged();
                }
            }
            // Distinctive glowing archivist desks, visible from the nave.
            world.setBlock(origin.offset(side * 10, 0, 0),
                    Blocks.ENCHANTING_TABLE.defaultBlockState(), 2);
            world.setBlock(origin.offset(side * 10, 4, -3),
                    Blocks.SEA_LANTERN.defaultBlockState(), 2);
            world.setBlock(origin.offset(side * 10, 4, 3),
                    Blocks.SEA_LANTERN.defaultBlockState(), 2);
        }
        return true;
    }
}
