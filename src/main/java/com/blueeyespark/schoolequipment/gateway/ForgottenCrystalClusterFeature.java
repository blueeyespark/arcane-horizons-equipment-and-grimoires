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

/**
 * Naturally scattered arcane crystal outcrops. Each school biome uses a
 * distinct material palette; the branching silhouettes distinguish them
 * from the old single-block decorative columns.
 */
public final class ForgottenCrystalClusterFeature extends Feature<NoneFeatureConfiguration> {
    public ForgottenCrystalClusterFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos center = context.origin();
        RandomSource random = context.random();

        if (center.getY() < level.getMinBuildHeight() + 2 ||
            center.getY() > level.getMaxBuildHeight() - 12) return false;

        BlockState ground = level.getBlockState(center.below());
        if (!ground.getFluidState().isEmpty() || ground.isAir() ||
            !level.getBlockState(center).canBeReplaced()) return false;

        // Require a clear vertical shaft; no collision with trees, buildings or fluids.
        int height = 4 + random.nextInt(5);
        for (int y = 0; y < height + 2; y++) {
            BlockState existing = level.getBlockState(center.above(y));
            if (!existing.canBeReplaced() || !existing.getFluidState().isEmpty()) return false;
        }

        String biome = level.getBiome(center).unwrapKey()
            .map(key -> key.location().getPath()).orElse("");
        BlockState crystal = switch (biome) {
            case "frozen_dominion" -> Blocks.BLUE_ICE.defaultBlockState();
            case "pyromancer_highlands" -> Blocks.MAGMA_BLOCK.defaultBlockState();
            case "storm_peaks" -> Blocks.OXIDIZED_COPPER.defaultBlockState();
            case "radiant_lands" -> Blocks.SEA_LANTERN.defaultBlockState();
            case "crimson_expanse" -> Blocks.REDSTONE_BLOCK.defaultBlockState();
            case "astral_frontier" -> Blocks.PURPUR_BLOCK.defaultBlockState();
            case "verdant_wilds" -> Blocks.MOSS_BLOCK.defaultBlockState();
            case "forbidden_wastes" -> Blocks.CRYING_OBSIDIAN.defaultBlockState();
            default -> Blocks.AMETHYST_BLOCK.defaultBlockState();
        };
        BlockState vein = switch (biome) {
            case "frozen_dominion" -> Blocks.PACKED_ICE.defaultBlockState();
            case "pyromancer_highlands" -> Blocks.BLACKSTONE.defaultBlockState();
            case "storm_peaks" -> Blocks.TUFF.defaultBlockState();
            case "radiant_lands" -> Blocks.CALCITE.defaultBlockState();
            case "crimson_expanse" -> Blocks.NETHER_WART_BLOCK.defaultBlockState();
            case "astral_frontier" -> Blocks.END_STONE.defaultBlockState();
            case "verdant_wilds" -> Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            case "forbidden_wastes" -> Blocks.SCULK.defaultBlockState();
            default -> Blocks.CALCITE.defaultBlockState();
        };

        // Layered core creates a tall visible silhouette instead of a narrow pillar.
        for (int y = 0; y < height; y++) {
            level.setBlock(center.above(y), y % 4 == 0 ? vein : crystal, 2);
        }
        // Short angled fragments at the base. Each step is individually
        // air-checked so a cluster never tunnels through terrain or ruins.
        for (int[] direction : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            if (random.nextInt(5) == 0) continue;
            int armHeight = 2 + random.nextInt(3);
            int lateral = 1 + random.nextInt(2);
            for (int y = 0; y < armHeight; y++) {
                int distance = y < armHeight / 2 ? lateral : lateral + 1;
                BlockPos side = center.offset(direction[0] * distance, y, direction[1] * distance);
                BlockState existing = level.getBlockState(side);
                if (!existing.canBeReplaced() || !existing.getFluidState().isEmpty()) break;
                level.setBlock(side, y == 0 ? vein : crystal, 2);
            }
        }

        // Organic stony chunks at the foot connect the formation to its terrain.
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            if (dx * dx + dz * dz > 4 || random.nextInt(3) != 0) continue;
            BlockPos pos = center.offset(dx, 0, dz);
            BlockState existing = level.getBlockState(pos);
            if (existing.canBeReplaced() && existing.getFluidState().isEmpty()) {
                level.setBlock(pos, vein, 2);
            }
        }
        return true;
    }
}
