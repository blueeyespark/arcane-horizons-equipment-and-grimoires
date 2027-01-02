package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * New-world Forgotten Realm arrival court, with its historic portal kept
 * centered and the same personal return tickets as before.
 *
 * Called only when GatewayArrival first chooses a fresh, empty location.
 * Never repairs, replaces or expands a player's existing saved arrival.
 */
public final class GatewayArrivalSanctuaryBuilder {
    private static final int[][] RUNE_POSITIONS = {
        {-5, 2}, {-5, -2}, {-3, -4}, {0, -5}, {3, -4},
        {5, -2}, {5, 2}, {3, 5}, {-3, 5}
    };

    private GatewayArrivalSanctuaryBuilder() {}

    public static void build(ServerLevel realm, BlockPos center) {
        BlockState floor = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState ring = Blocks.CHISELED_DEEPSLATE.defaultBlockState();

        // Accessible ring floor without collision in the 3-block portal path.
        for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
            int r2 = x * x + z * z;
            if (r2 > 72) continue;
            BlockState tile = (r2 > 42 || x == 0 || z == 0) ? ring : floor;
            realm.setBlock(center.offset(x, 0, z), tile, 3);
            // Low, clearly visible outer edge with a south opening. The
            // arrival center and its southbound walkway remain unobstructed.
            if (r2 >= 61 && r2 <= 72 && !(z >= 5 && Math.abs(x) <= 1))
                realm.setBlock(center.offset(x, 1, z),
                    Blocks.DEEPSLATE_BRICK_SLAB.defaultBlockState(), 3);
        }

        // Reuse actual registered base-nine runestone blocks: distinctive
        // school motifs without cloning or editing approved rune artwork.
        var schoolIds = SchoolFeatureRegistry.legacySchools();
        for (int i = 0; i < schoolIds.size(); i++) {
            ResourceLocation school = schoolIds.get(i);
            Block rune = ForgeRegistries.BLOCKS.getValue(
                new ResourceLocation(GatewayRunestones.MODID,
                        school.getPath() + "_runestone"));
            if (rune == null || rune == Blocks.AIR) continue;
            int[] p = RUNE_POSITIONS[i];
            realm.setBlock(center.offset(p[0], 1, p[1]),
                    Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 3);
            realm.setBlock(center.offset(p[0], 2, p[1]),
                    rune.defaultBlockState(), 3);
        }

        // The familiar veil and chiseled frame stay in their historic
        // position, preserving Gateway's round-trip collision handling.
        for (int x = -1; x <= 1; x++) for (int y = 1; y <= 3; y++)
            realm.setBlock(center.offset(x, y, 0),
                    GatewayRunestones.GATEWAY_VEIL.get().defaultBlockState(), 3);
        for (int x = -2; x <= 2; x++) for (int y = 1; y <= 4; y++)
            if (Math.abs(x) == 2 || y == 4)
                realm.setBlock(center.offset(x, y, 0), ring, 3);

        // The return court uses the historic 3x3 veil and its original
        // saved return ticket, but echoes the seven-schoolwide source arch.
        // All additions lie inside GatewayArrival's existing protected
        // 13x13x7 first-build clearance (the arrival is never rebuilt).
        for (int x = -3; x <= 3; x++)
            for (int y = 1; y <= 6; y++) {
                if (Math.abs(x) != 3 && y != 6) continue;
                BlockState arch;
                if (Math.abs(x) == 3 && (y == 2 || y == 4))
                    arch = Blocks.AMETHYST_BLOCK.defaultBlockState();
                else if (y == 6 && x == 0)
                    arch = Blocks.CRYING_OBSIDIAN.defaultBlockState();
                else if (y == 6 && Math.abs(x) == 2)
                    arch = Blocks.SEA_LANTERN.defaultBlockState();
                else arch = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
                realm.setBlock(center.offset(x, y, 0), arch, 3);
            }

        // Four actual school chalk emblems surround the arrival but do not
        // obstruct the safe (0,1,2) feet landing or source veil.
        int[][] inscriptions = {{-4,0,0}, {4,0,1}, {0,-4,2}, {0,4,3}};
        for (int[] mark : inscriptions) {
            BlockPos pos = center.offset(mark[0], 1, mark[1]);
            if (!realm.getBlockState(pos).isAir()) continue;
            realm.setBlock(pos, GatewayRunestones.CHALK_MARK.get()
                .defaultBlockState()
                .setValue(ChalkMarkBlock.STROKE, ChalkStroke.GLYPH)
                .setValue(ChalkMarkBlock.SCHOOL, mark[2]), 3);
        }

        for (int[] p : new int[][]{{-5,-5},{5,-5},{-5,5},{5,5}}) {
            realm.setBlock(center.offset(p[0], 1, p[1]),
                    Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 3);
            realm.setBlock(center.offset(p[0], 2, p[1]),
                    Blocks.SEA_LANTERN.defaultBlockState(), 3);
        }

        // Short three-wide descending promenade connects the elevated
        // portal court toward natural terrain. Only place in replaceable air;
        // never bulldoze nearby rock, structures or water to force a path.
        for (int step = 0; step < 5; step++) {
            int z = 7 + step;
            int y = -step;
            for (int x = -1; x <= 1; x++) {
                BlockPos target = center.offset(x, y, z);
                BlockState existing = realm.getBlockState(target);
                if (existing.canBeReplaced() && existing.getFluidState().isEmpty())
                    realm.setBlock(target, Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState()
                            .setValue(StairBlock.FACING, Direction.NORTH), 3);
            }
        }

        // Deliberately leave the safe-foot return landing at (0,1,2)
        // and the southern promenade open. Existing arrival is not rebuilt.
    }
}
