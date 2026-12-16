package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Four permanent, shared, pair-of-schools study rooms in the PRE-CLEARED
 * 39x39 Gateway Ward. This is a bounded campus core, not the final academy.
 *
 * Called exactly once during first-visit creation, AFTER the central portal and
 * public ward rooms. Saved arrivals are NEVER reconstructed or expanded.
 * No foreign JAR, registration, recipe or player progression is modified.
 */
public final class AcademyStudyPavilions {
    private static final BlockState FLOOR = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
    private static final BlockState WALL = Blocks.STONE_BRICKS.defaultBlockState();
    private static final BlockState PILLAR = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
    private static final BlockState ROOF = Blocks.DEEPSLATE_TILES.defaultBlockState();

    public record Pavilion(int x, int z, String first, String second, String name) {
        public BlockPos chest(BlockPos origin) { return origin.offset(x + 1, 1, z + 1); }
        public BlockPos entrance(BlockPos origin) { return origin.offset(x, 1, z + (z > 0 ? -2 : 2)); }
    }

    public static final java.util.List<Pavilion> PAVILIONS = java.util.List.of(
        new Pavilion(-8, -8, "fire", "ice", "Hall of Opposites"),
        new Pavilion(8, -8, "lightning", "holy", "Hall of Radiance"),
        new Pavilion(-8, 8, "blood", "evocation", "Hall of Invocation"),
        new Pavilion(8, 8, "ender", "nature", "Hall of Paths")
    );

    private AcademyStudyPavilions() {}

    /** Defensive predicate if the ward layout changes; no buildings outside its boundary. */
    public static boolean insideWard() {
        for (Pavilion p : PAVILIONS) {
            if (Math.abs(p.x()) + 2 > 11 || Math.abs(p.z()) + 2 > 11) return false;
            if (Math.abs(p.x()) - 2 < 6 || Math.abs(p.z()) - 2 < 6) return false;
        }
        return true;
    }

    private static void put(ServerLevel level, BlockPos origin, int x, int y, int z, BlockState state) {
        level.setBlock(origin.offset(x, y, z), state, 3);
    }

    public static void build(ServerLevel level, BlockPos origin) {
        if (!insideWard()) throw new IllegalStateException("Study room footprint escapes reserved Gateway Ward");
        for (Pavilion p : PAVILIONS) buildOne(level, origin, p);
    }

    private static void buildOne(ServerLevel level, BlockPos origin, Pavilion p) {
        // A two-wide public path branches from the existing east-west crossing;
        // it does not cross the central magic circle or other classrooms.
        for (int z = 2; z <= 5; z++) {
            int sign = p.z() < 0 ? -1 : 1;
            for (int x = -1; x <= 1; x++) {
                put(level, origin, p.x() + x, 0, z * sign, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            }
        }
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            int x = p.x() + dx, z = p.z() + dz;
            put(level, origin, x, 0, z, FLOOR);
            boolean boundary = Math.abs(dx) == 2 || Math.abs(dz) == 2;
            if (boundary) for (int y = 1; y <= 4; y++) {
                boolean entry = dx == 0 && dz == (p.z() < 0 ? 2 : -2) && y <= 2;
                if (entry) continue;
                BlockState block = Math.abs(dx) == 2 && Math.abs(dz) == 2
                    ? PILLAR : y == 3 && (dx == 0 || dz == 0)
                    ? Blocks.PURPLE_STAINED_GLASS.defaultBlockState() : WALL;
                put(level, origin, x, y, z, block);
            }
            put(level, origin, x, 5, z,
                (dx == 0 && dz == 0) ? Blocks.SEA_LANTERN.defaultBlockState() : ROOF);
        }

        // Actual registered rune blocks signify the pair of public schools.
        // These are NOT full sanctuaries; the special reward requires the
        // separate biome structure with its four boundary obelisks.
        for (int i = 0; i < 2; i++) {
            String school = i == 0 ? p.first() : p.second();
            Block rune = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(
                    GatewayRunestones.MODID, school + "_runestone"));
            if (rune == null || rune == Blocks.AIR) continue;
            put(level, origin, p.x() + (i == 0 ? -1 : 1), 1, p.z() - 1, rune.defaultBlockState());
        }

        // Small functional school study stations, not fake interactive props.
        put(level, origin, p.x() - 1, 1, p.z() + 1, Blocks.LECTERN.defaultBlockState());
        put(level, origin, p.x() - 2, 1, p.z(), Blocks.BOOKSHELF.defaultBlockState());
        put(level, origin, p.x() + 2, 1, p.z(), Blocks.BOOKSHELF.defaultBlockState());
        BlockPos chestPos = p.chest(origin);
        put(level, origin, p.x() + 1, 1, p.z() + 1, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setItem(0, ForgottenAcademyJournals.studyGuide(p.first(), p.second()));
            chest.setItem(1, new ItemStack(net.minecraft.world.item.Items.BOOK));
            chest.setChanged();
        }
        AcademyLivingLibrary.spawnDisplay(level, origin, p);
    }
}
