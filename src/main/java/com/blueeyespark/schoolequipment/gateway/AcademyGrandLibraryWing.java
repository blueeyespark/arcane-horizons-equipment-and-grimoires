package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * First authored Grand Library wing: a tall, accessible 9x9 archive attached
 * to the existing public Gateway Ward. This is deliberately a finite expansion
 * inside the already cleared 39x39 capital, not infinite sector growth.
 *
 * It executes only during the creation of a NEW saved public Academy. Existing
 * player worlds never rebuild or overwrite the original 7x7 library room.
 */
public final class AcademyGrandLibraryWing {
    private static final int X = -15;
    private static final int Z = -15;
    private static final int R = 4;

    private AcademyGrandLibraryWing() {}

    public static boolean insidePreflight() {
        return X - R >= -19 && X + R <= 19
            && Z - R >= -19 && Z + R <= 19
            && AcademyStudyPavilions.PAVILIONS.stream().noneMatch(p ->
                Math.abs(p.x() - X) <= R + 2 && Math.abs(p.z() - Z) <= R + 2);
    }

    private static void put(ServerLevel level, BlockPos origin, int x, int y, int z,
                            BlockState state) {
        level.setBlock(origin.offset(X + x, y, Z + z), state, 3);
    }

    public static void build(ServerLevel level, BlockPos origin) {
        if (!insidePreflight()) throw new IllegalStateException("Grand Library wing leaves approved Ward footprint");

        // Only the prior 7x7 generic *wall and roof* blocks are removed.
        // Keep every actual item, lectern, portal veil, light and other mod
        // registration untouched. No chest or inventory is regenerated.
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            if (Math.abs(x) == 3 || Math.abs(z) == 3) {
                for (int y = 1; y <= 4; y++) {
                    BlockPos target = origin.offset(X + x, y, Z + z);
                    var state = level.getBlockState(target);
                    if (state.is(Blocks.STONE_BRICKS)
                        || state.is(Blocks.POLISHED_BLACKSTONE_BRICKS)
                        || state.is(Blocks.PURPLE_STAINED_GLASS))
                        level.setBlock(target, Blocks.AIR.defaultBlockState(), 3);
                }
            }
            BlockPos roof = origin.offset(X + x, 5, Z + z);
            var roofState = level.getBlockState(roof);
            if (roofState.is(Blocks.DEEPSLATE_TILES)
                || roofState.is(Blocks.PURPLE_STAINED_GLASS))
                level.setBlock(roof, Blocks.AIR.defaultBlockState(), 3);
        }

        // Grand archive shell and stained-glass skylight, fully inside y0..6.
        for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
            put(level, origin, x, 0, z, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            put(level, origin, x, 6, z,
                (Math.abs(x) <= 1 && Math.abs(z) <= 1)
                    ? Blocks.PURPLE_STAINED_GLASS.defaultBlockState()
                    : Blocks.DEEPSLATE_TILES.defaultBlockState());
            if (Math.abs(x) != R && Math.abs(z) != R) continue;
            for (int y = 1; y <= 5; y++) {
                boolean entrance = Math.abs(x) <= 1 && z == R && y <= 3;
                boolean corner = Math.abs(x) == R && Math.abs(z) == R;
                BlockState wall = corner ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState()
                    : y == 3 && (x == 0 || z == 0)
                        ? Blocks.PURPLE_STAINED_GLASS.defaultBlockState()
                        : Blocks.STONE_BRICKS.defaultBlockState();
                if (!entrance) put(level, origin, x, y, z, wall);
            }
        }

        // Deep bookshelves make two long reading aisles. Stay inside the new
        // walls, preserving the original public return veil at (+2,1..2,0).
        for (int y = 1; y <= 4; y++) {
            for (int z = -3; z <= 2; z++) {
                for (int x : new int[]{-3, 3}) {
                    BlockPos slot = origin.offset(X + x, y, Z + z);
                    if (level.getBlockState(slot).isAir())
                        level.setBlock(slot, Blocks.BOOKSHELF.defaultBlockState(), 3);
                }
            }
        }

        // Reading desk, crafting conveniences and low-impact warm lamps.
        // Real readable study guides remain in existing authored chests;
        // floating books are display entities, never loot or real Grimoires.
        put(level, origin, 0, 1, -2, Blocks.LECTERN.defaultBlockState());
        put(level, origin, -2, 1, 2, Blocks.ENCHANTING_TABLE.defaultBlockState());
        for (int x : new int[]{-2, 2}) for (int z : new int[]{-2, 2})
            put(level, origin, x, 5, z, Blocks.SEA_LANTERN.defaultBlockState());

        // Keep a clear three-block-wide approach to the public hallway.
        for (int z = R; z <= 6; z++) for (int x = -1; x <= 1; x++) {
            // Outside the library we only restore the already planned public
            // crosswalk floor, never alter blocks above it.
            if (z <= R) continue;
            BlockPos floor = origin.offset(X + x, 0, Z + z);
            if (level.getBlockState(floor).isAir())
                level.setBlock(floor, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 3);
        }
    }
}
