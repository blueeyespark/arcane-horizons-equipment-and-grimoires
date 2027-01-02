package com.blueeyespark.schoolequipment.gateway;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Small, weathered magical landmark for the Forgotten Realm.
 * This is a feature, NOT the large Forgotten Chapel or a progression dungeon.
 * Generation only: never edits established settlements or player builds.
 */
public final class ForgottenRuinFeature extends Feature<NoneFeatureConfiguration> {
    public ForgottenRuinFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        BlockPos center = ctx.origin();
        RandomSource random = ctx.random();

        // Keep complete feature inside the build range and out of liquids.
        if (center.getY() < level.getMinBuildHeight() + 4 ||
                center.getY() > level.getMaxBuildHeight() - 9) return false;

        // Each monument is supported by terrain, without cutting into hills or trees.
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                BlockPos foot = center.offset(x, -1, z);
                BlockState below = level.getBlockState(foot);
                if (below.isAir() || !below.getFluidState().isEmpty()) return false;
                for (int y = 0; y <= 6; y++) {
                    BlockState existing = level.getBlockState(center.offset(x, y, z));
                    if (!existing.canBeReplaced() || !existing.getFluidState().isEmpty()) return false;
                }
            }
        }

        String biome = level.getBiome(center).unwrapKey()
                .map(key -> key.location().getPath()).orElse("");
        BlockState floor = switch (biome) {
            case "frozen_dominion" -> Blocks.PACKED_ICE.defaultBlockState();
            case "radiant_lands" -> Blocks.CALCITE.defaultBlockState();
            case "pyromancer_highlands" -> Blocks.POLISHED_BLACKSTONE.defaultBlockState();
            case "verdant_wilds" -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            case "astral_frontier" -> Blocks.PURPUR_BLOCK.defaultBlockState();
            case "crimson_expanse" -> Blocks.NETHER_BRICKS.defaultBlockState();
            case "storm_peaks" -> Blocks.TUFF.defaultBlockState();
            case "forbidden_wastes" -> Blocks.CRYING_OBSIDIAN.defaultBlockState();
            default -> Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        };
        BlockState pillar = switch (biome) {
            case "frozen_dominion" -> Blocks.BLUE_ICE.defaultBlockState();
            case "radiant_lands" -> Blocks.QUARTZ_PILLAR.defaultBlockState();
            case "pyromancer_highlands" -> Blocks.BLACKSTONE.defaultBlockState();
            case "verdant_wilds" -> Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            case "astral_frontier" -> Blocks.END_STONE_BRICKS.defaultBlockState();
            case "crimson_expanse" -> Blocks.RED_NETHER_BRICKS.defaultBlockState();
            case "storm_peaks" -> Blocks.DEEPSLATE_BRICKS.defaultBlockState();
            case "forbidden_wastes" -> Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
            default -> Blocks.CHISELED_DEEPSLATE.defaultBlockState();
        };
        BlockState accent = switch (biome) {
            case "frozen_dominion" -> Blocks.SEA_LANTERN.defaultBlockState();
            case "radiant_lands" -> Blocks.SHROOMLIGHT.defaultBlockState();
            case "pyromancer_highlands" -> Blocks.MAGMA_BLOCK.defaultBlockState();
            case "verdant_wilds" -> Blocks.GLOWSTONE.defaultBlockState();
            case "astral_frontier" -> Blocks.AMETHYST_BLOCK.defaultBlockState();
            case "crimson_expanse" -> Blocks.REDSTONE_BLOCK.defaultBlockState();
            case "storm_peaks" -> Blocks.OXIDIZED_COPPER.defaultBlockState();
            case "forbidden_wastes" -> Blocks.SCULK_CATALYST.defaultBlockState();
            default -> Blocks.AMETHYST_BLOCK.defaultBlockState();
        };

        // Sunken 11x11 circular paved courtyard. No unbounded fill operations.
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                int distance = x * x + z * z;
                if (distance > 25 || (distance > 16 && random.nextInt(5) == 0)) continue;
                BlockState tile = distance > 11 && random.nextInt(4) == 0
                        ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState() : floor;
                level.setBlock(center.offset(x, -1, z), tile, 2);
            }
        }

        // Four deliberately ruined cardinal towers, varying in height.
        int[][] sites = {{4, 0}, {-4, 0}, {0, 4}, {0, -4}};
        for (int[] site : sites) {
            int height = 3 + random.nextInt(4);
            for (int y = 0; y < height; y++) {
                BlockState stone = y == height - 1 ? accent : pillar;
                level.setBlock(center.offset(site[0], y, site[1]), stone, 2);
            }
        }

        // Low broken perimeter arc: the eye reads this as an ancient sanctuary.
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                int distance = x * x + z * z;
                if (distance < 18 || distance > 25 || random.nextInt(5) != 0) continue;
                level.setBlock(center.offset(x, 0, z), pillar, 2);
            }
        }

        // Lit central focus; no loot or player teleport so it cannot disrupt travel.
        level.setBlock(center.offset(0, 0, 0), accent, 2);
        for (int[] offset : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            level.setBlock(center.offset(offset[0], 0, offset[1]),
                    Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 2);
        }
        return true;
    }
}
