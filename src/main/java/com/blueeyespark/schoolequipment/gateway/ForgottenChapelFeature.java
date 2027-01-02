package com.blueeyespark.schoolequipment.gateway;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Discoverable, explorable chapel/library hall in fresh Forgotten Realm chunks.
 *
 * First building in the planned Forgotten Chapel academy settlement, not the
 * full village or its final loot/guardian/catacomb progression. It is a bounded
 * world-generation feature and never touches already generated player terrain.
 */
public final class ForgottenChapelFeature extends Feature<NoneFeatureConfiguration> {
    private static final int RADIUS = 6;
    private static final int WALL_TOP = 5;

    public ForgottenChapelFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private static void set(WorldGenLevel level, BlockPos origin, int x, int y,
                            int z, BlockState state) {
        level.setBlock(origin.offset(x, y, z), state, 2);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return build(context.level(), context.origin(), true);
    }

    /** Also used by an operator-only visual preview; no unrelated structure changes. */
    public static boolean build(WorldGenLevel level, BlockPos origin, boolean requireBiome) {
        if (origin.getY() < level.getMinBuildHeight() + 3 ||
                origin.getY() + 9 >= level.getMaxBuildHeight()) return false;

        // A rare neutral sanctuary in the Arcane biome; do not create a large
        // building across mountain slopes, underwater or through other features.
        String biome = level.getBiome(origin).unwrapKey()
                .map(key -> key.location().getPath()).orElse("");
        if (requireBiome && !"arcane_plains".equals(biome)) return false;

        int baselineY = origin.getY() - 1;
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                // Fully supported ground and level terrain across the footprint.
                BlockPos groundPos = new BlockPos(origin.getX() + x, baselineY,
                        origin.getZ() + z);
                BlockState ground = level.getBlockState(groundPos);
                if (ground.isAir() || !ground.getFluidState().isEmpty()
                        || level.getBlockEntity(groundPos) != null
                        || !SanctuaryTrialVault.safeNaturalTerrain(ground))
                    return false;
                // Tall grass and other replaceable plants are acceptable;
                // only solid obstructions, fluids or existing buildings fail.
                for (int y = 0; y <= 9; y++) {
                    BlockState occupied = level.getBlockState(groundPos.above(y));
                    if (!occupied.canBeReplaced() || !occupied.getFluidState().isEmpty())
                        return false;
                }
            }
        }

        BlockState foundation = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState wall = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState trim = Blocks.CHISELED_DEEPSLATE.defaultBlockState();
        BlockState column = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        BlockState glass = Blocks.PURPLE_STAINED_GLASS_PANE.defaultBlockState();
        BlockState light = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState roof = Blocks.DEEPSLATE_TILES.defaultBlockState();

        // Raised, intact paved nave and carved chapel outlines.
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                set(level, origin, x, -1, z,
                        (x == 0 || z == 0) && Math.abs(x) < 5 && Math.abs(z) < 5
                                ? trim : foundation);
                boolean edge = Math.abs(x) == RADIUS || Math.abs(z) == RADIUS;
                if (!edge) continue;
                for (int y = 0; y <= WALL_TOP; y++) {
                    // Open front portal centered on the south side.
                    if (z == RADIUS && Math.abs(x) <= 1 && y <= 2) continue;
                    // Tall lancet stained-glass windows on both long walls.
                    boolean window = Math.abs(x) == RADIUS && Math.abs(z) == 3
                            && y >= 2 && y <= 4;
                    // Lighting and pillars stay entirely inside our volume.
                    set(level, origin, x, y, z, window ? glass :
                            (Math.abs(x) == RADIUS && Math.abs(z) == RADIUS
                                    ? column : wall));
                }
            }
        }

        // Raked roof with ornate central ridge and skylight.
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                int roofY = 6 + Math.max(0, 2 - Math.abs(x) / 2);
                set(level, origin, x, roofY, z,
                        x == 0 && Math.abs(z) < 3 ? glass : roof);
            }
        }

        // A luminous crown on the roof makes this rare study chapel
        // recognizable above the Arcane Plains canopy without requiring a
        // beacon block or new rendering dependency. All pieces fit the
        // main building's inspected height limit (+9).
        set(level, origin, 0, 9, 0, Blocks.SEA_LANTERN.defaultBlockState());
        for (int z : new int[]{-2, 2}) {
            set(level, origin, 0, 9, z, Blocks.AMETHYST_BLOCK.defaultBlockState());
        }
        // Two compact bell turrets silhouette the archive's northern roof.
        // Height <= +9, inside the already verified main-structure volume.
        // No new entities, tile entities, custom geometry or mod dependencies.
        for (int x : new int[]{-5, 5}) {
            for (int y = 7; y <= 8; y++)
                set(level, origin, x, y, -5,
                        Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            set(level, origin, x, 9, -5,
                    Blocks.AMETHYST_BLOCK.defaultBlockState());
        }

        // The Founders' lanterns form a visible processional cross.
        // The high arches and narrow stained-glass details read as a
        // magical chapel rather than a square bookshelf warehouse. These
        // blocks are placed only after the whole main footprint is accepted.
        for (int z : new int[]{-3, 3}) {
            set(level, origin, 0, 7, z,
                    Blocks.GLOWSTONE.defaultBlockState());
            for (int x : new int[]{-2, 2}) {
                set(level, origin, x, 5, z,
                    Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                set(level, origin, x, 4, z,
                    Blocks.CHAIN.defaultBlockState());
            }
        }
        for (int x : new int[]{-3, 3}) {
            // Magenta side oculi echo the old nine-school grimoire palette.
            // No change to the external approved runestone art.
            set(level, origin, x, 3, -RADIUS,
                    Blocks.MAGENTA_STAINED_GLASS_PANE.defaultBlockState());
            set(level, origin, x, 4, -RADIUS,
                    Blocks.PURPLE_STAINED_GLASS_PANE.defaultBlockState());
        }
        // Weathered nave ribs, symmetric and clear of the 5x5 floor ritual.
        for (int z : new int[]{-5, 0, 5}) {
            for (int x : new int[]{-5, 5}) {
                set(level, origin, x, 3, z,
                    Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
                set(level, origin, x, 4, z,
                    Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            }
        }

        // Bookshelves flank the nave; a central altar supplies an accessible
        // readable destination for later rune/ritual research gameplay.
        for (int z = -4; z <= 3; z++) {
            if (z == 0) continue;
            for (int y = 0; y <= 2; y++) {
                set(level, origin, -5, y, z, Blocks.BOOKSHELF.defaultBlockState());
                set(level, origin, 5, y, z, Blocks.BOOKSHELF.defaultBlockState());
            }
        }
        for (int x = -2; x <= 2; x++)
            set(level, origin, x, 0, -4, trim);
        set(level, origin, 0, 1, -4, Blocks.ENCHANTING_TABLE.defaultBlockState());
        set(level, origin, -3, 0, -4, light);
        set(level, origin, 3, 0, -4, light);
        set(level, origin, -4, 4, 0, light);
        set(level, origin, 4, 4, 0, light);

        // Restored readable nave: symmetrical seats keep a clear central
        // aisle and the full 5x5 chalk ritual untouched.
        for (int z : new int[]{-3, 3}) {
            for (int x : new int[]{-4, -3, 3, 4}) {
                set(level, origin, x, 0, z,
                    Blocks.DARK_OAK_STAIRS.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.StairBlock.FACING,
                                  Direction.SOUTH));
            }
        }
        // Two archivist desks on the southern flanks, with visible reading
        // lights; never close the entrance or the ritual repair corridor.
        for (int x : new int[]{-4, 4}) {
            set(level, origin, x, 0, 4, Blocks.SPRUCE_SLAB.defaultBlockState());
            set(level, origin, x, 1, 4, Blocks.CANDLE.defaultBlockState()
                .setValue(net.minecraft.world.level.block.CandleBlock.LIT, true));
        }

        // A chapel library cache with actual written instruction and modest
        // restoration materials. These vanilla rewards cannot grant Iron spells.
        BlockPos cachePos = origin.offset(-3, 0, -4);
        set(level, origin, -3, 0, -4, Blocks.CHEST.defaultBlockState()
            .setValue(net.minecraft.world.level.block.ChestBlock.FACING, Direction.SOUTH));
        if (level.getBlockEntity(cachePos) instanceof
                net.minecraft.world.level.block.entity.ChestBlockEntity chest) {
            chest.setItem(0, ForgottenAcademyJournals.chapelRitualGuide());
            chest.setItem(1, new net.minecraft.world.item.ItemStack(
                    net.minecraft.world.item.Items.AMETHYST_SHARD, 3));
            chest.setItem(2, new net.minecraft.world.item.ItemStack(
                    net.minecraft.world.item.Items.BOOK, 3));
            chest.setItem(3, new net.minecraft.world.item.ItemStack(
                    net.minecraft.world.item.Items.LAPIS_LAZULI, 4));
            // This is a real learning chapel: give explorers the actual
            // writing tool so its broken eastern connection can be repaired
            // without leaving the Realm to craft chalk first.
            chest.setItem(4, new net.minecraft.world.item.ItemStack(
                    GatewayRunestones.ARCANE_CHALK.get()));
            chest.setItem(5, new net.minecraft.world.item.ItemStack(
                    GatewayRunestones.ARCANE_BRUSH.get()));
            chest.setChanged();
        }

        // An ancient, *incomplete* four-school ritual. East connection is
        // intentionally missing; explorers must draw it with Arcane Chalk
        // and can inspect the center for the precise repair location.
        // Save-compatible symbols: Evocation=5, Fire=0, Ice=1,
        // Lightning=2 and Holy=3. The pattern is a non-destructive puzzle.
        BlockState chalkBase = GatewayRunestones.CHALK_MARK.get().defaultBlockState();
        set(level, origin, 0, 0, 0, chalkBase
                .setValue(ChalkMarkBlock.STROKE, ChalkStroke.GLYPH)
                .setValue(ChalkMarkBlock.SCHOOL, 5));
        int[][] glyphPositions = {{0, -2, 0}, {2, 0, 1}, {0, 2, 2}, {-2, 0, 3}};
        for (int[] glyph : glyphPositions)
            set(level, origin, glyph[0], 0, glyph[1], chalkBase
                    .setValue(ChalkMarkBlock.STROKE, ChalkStroke.GLYPH)
                    .setValue(ChalkMarkBlock.SCHOOL, glyph[2]));
        set(level, origin, 0, 0, -1, chalkBase
                .setValue(ChalkMarkBlock.STROKE, ChalkStroke.LINE)
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
        set(level, origin, 0, 0, 1, chalkBase
                .setValue(ChalkMarkBlock.STROKE, ChalkStroke.LINE)
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
        set(level, origin, -1, 0, 0, chalkBase
                .setValue(ChalkMarkBlock.STROKE, ChalkStroke.LINE)
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));

        // Approach stones make the entrance recognizable at ground level.
        for (int z = RADIUS + 1; z <= RADIUS + 2; z++)
            for (int x = -1; x <= 1; x++) {
                BlockPos pos = origin.offset(x, -1, z);
                BlockState base = level.getBlockState(pos);
                // Do not pave over another mod's building, ore or inventory,
                // even on a generated approach outside the main footprint.
                if (!base.isAir() && base.getFluidState().isEmpty()
                        && SanctuaryTrialVault.safeNaturalTerrain(base)
                        && level.getBlockEntity(pos) == null
                        && level.hasChunkAt(pos))
                    level.setBlock(pos, foundation, 2);
            }
        // Optional accessible study vault: fails closed on ores, water,
        // modded terrain or any pre-existing tile entity. Chapel above
        // stays playable whether the buried scriptorium is safe or not.
        ForgottenChapelCrypt.generate(level, origin);
        ForgottenChapelLowerArchive.build(level, origin);
        ForgottenChapelLibraryWings.build(level, origin);
        ForgottenChapelScholarHouses.build(level, origin);
        return true;
    }
}
