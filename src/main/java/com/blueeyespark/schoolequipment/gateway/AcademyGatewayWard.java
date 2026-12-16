package com.blueeyespark.schoolequipment.gateway;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The first four real academy gateway rooms, arranged around a shared portal
 * court. Names/offsets are stable save identifiers, never per-player worldgen.
 * This is the Gateway Ward only, NOT the completed 320+ block academy.
 */
public final class AcademyGatewayWard {
    public record Chamber(String id, int dx, int dz, Direction entrySide) {
        public BlockPos feet(BlockPos origin) { return origin.offset(dx, 1, dz); }
        public BlockPos portal(BlockPos origin) { return origin.offset(dx + 2, 1, dz); }
    }

    public static final List<Chamber> CHAMBERS = List.of(
        new Chamber("library_gate", -15, -15, Direction.SOUTH),
        new Chamber("observatory_gate", 15, -15, Direction.SOUTH),
        new Chamber("garden_gate", -15, 15, Direction.NORTH),
        new Chamber("workshop_gate", 15, 15, Direction.NORTH)
    );
    private static final int R = 3;

    private AcademyGatewayWard() {}

    public static Chamber byId(String id) {
        for (Chamber chamber : CHAMBERS)
            if (chamber.id().equals(id)) return chamber;
        return null;
    }

    /**
     * Never begin constructing a new capital unless *all* wing locations are
     * clear. Legacy saves keep their original, unmodified public arrival.
     */
    public static boolean canBuild(ServerLevel level, BlockPos origin) {
        for (int x = -19; x <= 19; x++)
            for (int z = -19; z <= 19; z++)
                for (int y = 0; y <= 6; y++) {
                    BlockPos p = origin.offset(x, y, z);
                    if (!level.getWorldBorder().isWithinBounds(p)
                        || !level.getBlockState(p).isAir()) return false;
                }
        return true;
    }

    public static void build(ServerLevel level, BlockPos origin) {
        BlockState floor = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState path = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
        BlockState wall = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState corner = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        BlockState glass = Blocks.PURPLE_STAINED_GLASS.defaultBlockState();

        // Public crossways lead to all four wings. No separate dimensions,
        // arbitrary world coordinates or private rooms are created per player.
        for (int x = -16; x <= 16; x++)
            for (int z = -1; z <= 1; z++)
                if(Math.abs(x)>=7) // do not replace original ceremonial circle artwork
                    level.setBlock(origin.offset(x, 0, z), path, 3);
        for (int x : new int[]{-15, 15})
            for (int z = -18; z <= 18; z++)
                for (int w = -1; w <= 1; w++)
                    level.setBlock(origin.offset(x + w, 0, z), path, 3);
        // North/south public spine: all four cardinal ends are explorable.
        for (int z=-16;z<=16;z++) for (int x=-1;x<=1;x++)
            if(Math.abs(z)>=7) // preserve the central Gateway ritual floor
                level.setBlock(origin.offset(x,0,z),path,3);

        // Temporary solid guardrails keep newly arrived players from walking
        // into empty air before the next sector has finished its preflight.
        for(int step=8;step<=16;step++) for(int edge : new int[]{-2,2}) {
            level.setBlock(origin.offset(step,1,edge),
                    Blocks.STONE_BRICK_WALL.defaultBlockState(),3);
            level.setBlock(origin.offset(-step,1,edge),
                    Blocks.STONE_BRICK_WALL.defaultBlockState(),3);
            level.setBlock(origin.offset(edge,1,step),
                    Blocks.STONE_BRICK_WALL.defaultBlockState(),3);
            level.setBlock(origin.offset(edge,1,-step),
                    Blocks.STONE_BRICK_WALL.defaultBlockState(),3);
        }
        for(int edge : new int[]{-17,17}) for(int cross=-1;cross<=1;cross++) {
            level.setBlock(origin.offset(edge,1,cross),
                    Blocks.STONE_BRICK_WALL.defaultBlockState(),3);
            level.setBlock(origin.offset(cross,1,edge),
                    Blocks.STONE_BRICK_WALL.defaultBlockState(),3);
        }

        for (Chamber chamber : CHAMBERS) {
            BlockPos room = origin.offset(chamber.dx(), 0, chamber.dz());
            for (int x = -R; x <= R; x++)
                for (int z = -R; z <= R; z++) {
                    level.setBlock(room.offset(x, 0, z), floor, 3);
                    level.setBlock(room.offset(x, 5, z),
                            (x == 0 && z == 0 ? glass
                                : Blocks.DEEPSLATE_TILES.defaultBlockState()), 3);
                    boolean edge = Math.abs(x) == R || Math.abs(z) == R;
                    if (!edge) continue;
                    for (int y = 1; y < 5; y++) {
                        // Door faces the public spine. All chambers accessible
                        // to every player regardless of room assignment.
                        boolean door = x == 0
                                && z == (chamber.dz() < 0 ? R : -R) && y <= 3;
                        if (door) continue;
                        boolean pillar = Math.abs(x) == R && Math.abs(z) == R;
                        level.setBlock(room.offset(x, y, z),
                                pillar ? corner : y == 3 && (x == 0 || z == 0)
                                    ? glass : wall, 3);
                    }
                }
            // A small return veil in the eastern alcove; player arrival is
            // deliberately more than one block away from collision volume.
            for (int y = 1; y <= 2; y++)
                level.setBlock(room.offset(2, y, 0),
                        GatewayRunestones.GATEWAY_VEIL.get().defaultBlockState(), 3);
            level.setBlock(room.offset(2, 3, 0),
                    Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 3);
            level.setBlock(room.offset(-2, 1, -2),
                    Blocks.SEA_LANTERN.defaultBlockState(), 3);
            level.setBlock(room.offset(-2, 1, 2),
                    Blocks.SEA_LANTERN.defaultBlockState(), 3);
            // Functioning miniature wing-specific stations make assignment
            // personal without assigning a magic school or blocking exits.
            switch (chamber.id()) {
                case "library_gate" -> {
                    level.setBlock(room.offset(-2, 1, 0),
                            Blocks.LECTERN.defaultBlockState(), 3);
                    level.setBlock(room.offset(-2, 1, -1),
                            Blocks.BOOKSHELF.defaultBlockState(), 3);
                    level.setBlock(room.offset(-2, 2, -1),
                            Blocks.BOOKSHELF.defaultBlockState(), 3);
                    level.setBlock(room.offset(1, 1, -2),
                            Blocks.BOOKSHELF.defaultBlockState(), 3);
                    level.setBlock(room.offset(1, 2, -2),
                            Blocks.BOOKSHELF.defaultBlockState(), 3);
                    // Cosmetic flying books only: actual player books are never moved.
                    AcademyLivingLibrary.spawnLibraryGate(level, origin);
                }
                case "observatory_gate" -> {
                    level.setBlock(room.offset(-2, 1, 0),
                            Blocks.CARTOGRAPHY_TABLE.defaultBlockState(), 3);
                    level.setBlock(room.offset(-2, 1, -1),
                            Blocks.AMETHYST_BLOCK.defaultBlockState(), 3);
                }
                case "garden_gate" -> {
                    level.setBlock(room.offset(-2, 1, 0),
                            Blocks.MOSS_BLOCK.defaultBlockState(), 3);
                    level.setBlock(room.offset(-2, 2, 0),
                            Blocks.FLOWERING_AZALEA.defaultBlockState(), 3);
                }
                case "workshop_gate" -> {
                    level.setBlock(room.offset(-2, 1, 0),
                            Blocks.SMITHING_TABLE.defaultBlockState(), 3);
                    level.setBlock(room.offset(-2, 1, -1),
                            Blocks.CAULDRON.defaultBlockState(), 3);
                }
                default -> { }
            }
        }
    }
}
