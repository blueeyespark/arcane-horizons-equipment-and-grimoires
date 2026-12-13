package com.blueeyespark.schoolequipment.gateway;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import java.util.ArrayList;
import java.util.List;

/**
 * Distinctive school-themed trees for newly generated Forgotten Realm terrain.
 * No entity ticking, block entities or third-party content: safe for dedicated
 * servers and compatible with the integrated Gateway save model.
 */
public final class ForgottenTreeFeature extends Feature<NoneFeatureConfiguration> {
    public ForgottenTreeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private static boolean clear(WorldGenLevel level, BlockPos pos) {
        BlockState block = level.getBlockState(pos);
        return block.canBeReplaced() && block.getFluidState().isEmpty();
    }

    private static record Palette(BlockState trunk, BlockState leaves, BlockState glow, boolean bare) {}

    private static Palette palette(String biome) {
        return switch (biome) {
            case "pyromancer_highlands" -> new Palette(
                    Blocks.CRIMSON_STEM.defaultBlockState(),
                    Blocks.NETHER_WART_BLOCK.defaultBlockState(),
                    Blocks.SHROOMLIGHT.defaultBlockState(), true);
            case "frozen_dominion" -> new Palette(
                    Blocks.SPRUCE_LOG.defaultBlockState(),
                    Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(),
                    Blocks.SEA_LANTERN.defaultBlockState(), false);
            case "storm_peaks" -> new Palette(
                    Blocks.DARK_OAK_LOG.defaultBlockState(),
                    Blocks.GRAY_STAINED_GLASS.defaultBlockState(),
                    Blocks.LIGHTNING_ROD.defaultBlockState(), true);
            case "radiant_lands" -> new Palette(
                    Blocks.BIRCH_LOG.defaultBlockState(),
                    Blocks.AZALEA_LEAVES.defaultBlockState(),
                    Blocks.SHROOMLIGHT.defaultBlockState(), false);
            case "crimson_expanse" -> new Palette(
                    Blocks.CRIMSON_STEM.defaultBlockState(),
                    Blocks.WEEPING_VINES_PLANT.defaultBlockState(),
                    Blocks.SHROOMLIGHT.defaultBlockState(), true);
            case "astral_frontier" -> new Palette(
                    Blocks.PURPUR_PILLAR.defaultBlockState(),
                    Blocks.PURPLE_STAINED_GLASS.defaultBlockState(),
                    Blocks.SEA_LANTERN.defaultBlockState(), false);
            case "verdant_wilds" -> new Palette(
                    Blocks.MOSSY_COBBLESTONE.defaultBlockState(),
                    Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState(),
                    Blocks.SHROOMLIGHT.defaultBlockState(), false);
            case "forbidden_wastes" -> new Palette(
                    Blocks.POLISHED_BLACKSTONE.defaultBlockState(),
                    Blocks.SCULK.defaultBlockState(),
                    Blocks.SOUL_LANTERN.defaultBlockState(), true);
            default -> new Palette(
                    Blocks.STRIPPED_WARPED_STEM.defaultBlockState(),
                    Blocks.CYAN_STAINED_GLASS.defaultBlockState(),
                    Blocks.SEA_LANTERN.defaultBlockState(), false);
        };
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        BlockPos origin = ctx.origin();
        RandomSource random = ctx.random();
        String biome = level.getBiome(origin).unwrapKey()
                .map(key -> key.location().getPath()).orElse("");
        Palette p = palette(biome);

        int height = 6 + random.nextInt(5);
        if (origin.getY() < level.getMinBuildHeight() + 2 ||
                origin.getY() + height + 3 >= level.getMaxBuildHeight()) return false;
        BlockState below = level.getBlockState(origin.below());
        if (below.isAir() || !below.getFluidState().isEmpty()) return false;
        if (!clear(level, origin)) return false;

        // Compute every intended placement first, then bail out cleanly if the
        // site is obstructed. Keeps structures and other flora untouched.
        List<BlockPos> trunk = new ArrayList<>();
        List<BlockPos> crown = new ArrayList<>();
        List<BlockPos> lamps = new ArrayList<>();
        for (int y = 0; y < height; y++) trunk.add(origin.above(y));
        int branchY = height - 3;
        int[][] cardinal = {{1,0},{-1,0},{0,1},{0,-1}};
        for (int[] dir : cardinal) {
            int length = 2 + random.nextInt(2);
            for (int i = 1; i <= length; i++) {
                trunk.add(origin.offset(dir[0] * i, branchY + i / 2, dir[1] * i));
            }
            BlockPos tip = origin.offset(dir[0] * length, branchY + length / 2, dir[1] * length);
            // Fire, lightning, blood and eldritch regions favor skeletal trees;
            // lush/arcane/ice/astral variants have layered canopies.
            if (!p.bare()) {
                for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
                    for (int dy = -1; dy <= 1; dy++) {
                        if (dx * dx + dz * dz + dy * dy * 2 > 5) continue;
                        BlockPos leaf = tip.offset(dx, dy, dz);
                        if (random.nextInt(9) != 0) crown.add(leaf);
                    }
            } else {
                for (int dy = 0; dy <= 2; dy++) {
                    if (dy < 2 || random.nextBoolean()) crown.add(tip.above(dy));
                }
            }
            if (random.nextInt(3) != 0) lamps.add(tip.above(p.bare() ? 2 : 0));
        }
        // Top canopy forms a landmark silhouette above the branching arms.
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
            if (!p.bare() && dx * dx + dz * dz <= 4 && random.nextInt(5) != 0)
                crown.add(origin.offset(dx, height, dz));
        lamps.add(origin.above(height + 1));

        // Trunk collision is a hard fail. Crown/glow may share air with other
        // planned tree blocks; don't require emptiness for overlapped positions.
        for (BlockPos pos : trunk) if (!clear(level, pos)) return false;
        for (BlockPos pos : crown) if (!trunk.contains(pos) && !clear(level, pos)) return false;
        for (BlockPos pos : lamps) {
            if (!trunk.contains(pos) && !crown.contains(pos) && !clear(level, pos))
                return false;
        }

        for (BlockPos pos : crown) level.setBlock(pos, p.leaves(), 2);
        for (BlockPos pos : trunk) level.setBlock(pos, p.trunk(), 2);
        for (BlockPos pos : lamps) level.setBlock(pos, p.glow(), 2);
        return true;
    }
}
