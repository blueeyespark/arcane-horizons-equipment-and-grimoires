package com.blueeyespark.schoolequipment.gateway;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Compact ruined academy outpost in fresh Arcane Plains chunks.
 *
 * This is the first multi-building settlement slice: academy/library, student
 * quarters, forge/alchemy, formal gardens, central repairable ritual court.
 * The larger Forgotten Chapel settlement, trials and catacombs are separate
 * generation/progression milestones. No forced chunk loading or retro-gen.
 */
public final class ForgottenAcademySettlementFeature extends Feature<NoneFeatureConfiguration> {
    private static final int R = 12;
    private static final BlockState FLOOR = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
    private static final BlockState PATH = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
    private static final BlockState WALL = Blocks.STONE_BRICKS.defaultBlockState();
    private static final BlockState CORNER = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
    private static final BlockState ROOF = Blocks.DEEPSLATE_TILES.defaultBlockState();
    private static final BlockState WINDOW = Blocks.PURPLE_STAINED_GLASS_PANE.defaultBlockState();
    private static final BlockState LAMP = Blocks.SEA_LANTERN.defaultBlockState();

    public ForgottenAcademySettlementFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private static void put(WorldGenLevel world, BlockPos start, int x, int y, int z, BlockState state) {
        world.setBlock(start.offset(x, y, z), state, 2);
    }

    private static void hall(WorldGenLevel world, BlockPos origin,
                             int x0, int x1, int z0, int z1, int height,
                             int doorX, int doorZ) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            put(world, origin, x, -1, z, FLOOR);
            boolean perimeter = x == x0 || x == x1 || z == z0 || z == z1;
            if (perimeter) for (int y = 0; y < height; y++) {
                boolean entrance = (x == doorX && z == doorZ && y <= 2);
                if (entrance) continue;
                boolean corner = (x == x0 || x == x1) && (z == z0 || z == z1);
                boolean window = !corner && y == 2 &&
                        ((x == x0 || x == x1) && (z - z0) % 3 == 1
                        || (z == z0 || z == z1) && (x - x0) % 3 == 1);
                put(world, origin, x, y, z, corner ? CORNER : window ? WINDOW : WALL);
            }
            // Continuous roof cap, with carved ridge accent.
            put(world, origin, x, height, z,
                    (x + z) % 7 == 0 ? Blocks.CHISELED_DEEPSLATE.defaultBlockState() : ROOF);
        }
        // Exterior entrance light.
        put(world, origin, doorX, height, doorZ, LAMP);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel world = ctx.level();
        BlockPos center = ctx.origin();
        if (center.getY() < world.getMinBuildHeight() + 3 ||
                center.getY() + 10 >= world.getMaxBuildHeight()) return false;
        String biome = world.getBiome(center).unwrapKey()
                .map(key -> key.location().getPath()).orElse("");
        if (!"arcane_plains".equals(biome)) return false;

        // Full preflight before a single edit; prevents partially generated
        // buildings and deliberately rejects obstructed, underwater terrain.
        for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
            BlockPos groundPos = center.offset(x, -1, z);
            // Accept terrain up to two blocks below the central plateau.
            // Never carve into higher natural terrain or into an existing
            // structure; only fill gaps above confirmed natural solid ground.
            boolean supported = false;
            for (int depth = 0; depth <= 2; depth++) {
                BlockPos probe = groundPos.below(depth);
                BlockState ground = world.getBlockState(probe);
                if (!ground.getFluidState().isEmpty()) return false;
                if (ground.isCollisionShapeFullBlock(world, probe)) {
                    supported = true;
                    break;
                }
                if (!ground.canBeReplaced()) return false;
            }
            if (!supported) return false;
            for (int y = 0; y <= 9; y++) {
                BlockState state = world.getBlockState(center.offset(x, y, z));
                if (!state.canBeReplaced() || !state.getFluidState().isEmpty()) return false;
            }
        }

        // Non-griefing foundations for ground that slopes away beneath the
        // outpost. Never overwrite solid stone or player-built obstructions.
        for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
            for (int y = -3; y <= -1; y++) {
                BlockPos pos = center.offset(x, y, z);
                if (world.getBlockState(pos).isAir())
                    world.setBlock(pos, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), 2);
            }
        }

        // Court: broad crosswalk linking structures, with shadowed geometric trim.
        for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
            if (Math.abs(x) <= 2 || Math.abs(z) <= 2) {
                put(world, center, x, -1, z,
                    x == 0 || z == 0 ? PATH : Blocks.STONE_BRICKS.defaultBlockState());
            }
        }
        // Four distinctly purposed spaces; each reaches the central plaza.
        hall(world, center, -6, 6, -12, -6, 6, 0, -6);    // academy + library
        hall(world, center, -12, -6, -3, 7, 5, -6, 2);   // student dormitory
        hall(world, center, 6, 12, -3, 7, 5, 6, 2);      // forge and alchemy hall

        // Great library: long shelving, reading aisle and lecturer's desk.
        for (int x = -4; x <= 4; x++) {
            if (x == 0) continue;
            for (int y = 0; y <= 2; y++) {
                put(world, center, x, y, -11, Blocks.BOOKSHELF.defaultBlockState());
            }
        }
        for (int z = -10; z <= -8; z++) {
            put(world, center, -4, 0, z, Blocks.LECTERN.defaultBlockState());
            put(world, center, 4, 0, z, Blocks.BOOKSHELF.defaultBlockState());
        }
        put(world, center, 0, 0, -9, Blocks.ENCHANTING_TABLE.defaultBlockState());
        // Discoverable expedition journal: a readable lead from the public
        // library to the garden staircase and its underground research cache.
        BlockPos journalChest = center.offset(2, 0, -8);
        put(world, center, 2, 0, -8, Blocks.CHEST.defaultBlockState());
        if (world.getBlockEntity(journalChest) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest) {
            chest.setItem(0, ForgottenAcademyJournals.libraryNotice());
            // Give a new player the tool to try the optional garden ritual
            // without requiring a scavenger hunt before the first lesson.
            chest.setItem(1, new net.minecraft.world.item.ItemStack(
                    GatewayRunestones.ARCANE_CHALK.get()));
            chest.setChanged();
        }
        put(world, center, -5, 3, -9, LAMP);
        put(world, center, 5, 3, -9, LAMP);

        // Dormitories and lesson tables (no captive villagers or unsupported AI).
        for (int z : new int[]{-1, 3, 5}) {
            put(world, center, -10, 0, z, Blocks.BLUE_BED.defaultBlockState()
                .setValue(BedBlock.PART, BedPart.FOOT)
                .setValue(BedBlock.FACING, Direction.SOUTH));
            put(world, center, -10, 0, z + 1, Blocks.BLUE_BED.defaultBlockState()
                .setValue(BedBlock.PART, BedPart.HEAD)
                .setValue(BedBlock.FACING, Direction.SOUTH));
            put(world, center, -8, 0, z, Blocks.BOOKSHELF.defaultBlockState());
        }
        put(world, center, -9, 0, -2, Blocks.CRAFTING_TABLE.defaultBlockState());
        put(world, center, -7, 3, 0, LAMP);

        // Smithing/workshop entrance to the north, alchemy equipment to south.
        put(world, center, 10, 0, -1, Blocks.SMITHING_TABLE.defaultBlockState());
        put(world, center, 8, 0, -1, Blocks.ANVIL.defaultBlockState());
        put(world, center, 11, 0, 1, Blocks.BLAST_FURNACE.defaultBlockState());
        put(world, center, 10, 0, 4, Blocks.BREWING_STAND.defaultBlockState());
        put(world, center, 8, 0, 5, Blocks.CAULDRON.defaultBlockState());
        put(world, center, 7, 3, 0, LAMP);

        // Formal southern garden: an open, accessible research courtyard.
        for (int x = -5; x <= 5; x++) for (int z = 8; z <= 12; z++) {
            if (Math.abs(x) <= 1) {
                put(world, center, x, -1, z, PATH);
            } else if (Math.abs(x) >= 3) {
                put(world, center, x, -1, z, Blocks.MOSS_BLOCK.defaultBlockState());
                if ((Math.abs(x) + z) % 4 == 0)
                    put(world, center, x, 0, z, Blocks.FLOWERING_AZALEA.defaultBlockState());
            }
        }
        for (int x : new int[]{-4, 4}) for (int z : new int[]{8, 12})
            put(world, center, x, 0, z, Blocks.GLOWSTONE.defaultBlockState());

        // Reuse the original Nature Restoration Bloom glyph grammar. Broken
        // north connector gives an exploration repair puzzle, no free loot.
        BlockState glyph = GatewayRunestones.CHALK_MARK.get().defaultBlockState()
                .setValue(ChalkMarkBlock.STROKE, ChalkStroke.GLYPH);
        BlockState line = GatewayRunestones.CHALK_MARK.get().defaultBlockState()
                .setValue(ChalkMarkBlock.STROKE, ChalkStroke.LINE);
        put(world, center, 0, 0, 0, glyph.setValue(ChalkMarkBlock.SCHOOL, 7));
        put(world, center, 0, 0, -2, glyph.setValue(ChalkMarkBlock.SCHOOL, 3));
        put(world, center, 2, 0, 0, glyph.setValue(ChalkMarkBlock.SCHOOL, 7));
        put(world, center, 0, 0, 2, glyph.setValue(ChalkMarkBlock.SCHOOL, 1));
        put(world, center, -2, 0, 0, glyph.setValue(ChalkMarkBlock.SCHOOL, 5));
        put(world, center, 1, 0, 0, line
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
        put(world, center, -1, 0, 0, line
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
        put(world, center, 0, 0, 1, line
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
        // The unmarked north link at (0,-1) is the player's repair task.
        // Underground annex only generates when existing fluids make excavation safe.
        ForgottenAcademyCatacombs.generate(world, center);
        return true;
    }
}
