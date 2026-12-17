package com.blueeyespark.schoolequipment.gateway;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Nine school-aligned trial forecourts. Each contains an actual existing
 * runestone, not a facsimile. This is the sanctuary EXTERIOR foundation,
 * deliberately not a claim that the trial boss/puzzle is complete.
 */
public final class ForgottenSchoolSanctuaryFeature extends Feature<NoneFeatureConfiguration> {
    public ForgottenSchoolSanctuaryFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private record SchoolPalette(String school, BlockState floor, BlockState pillar,
                                 BlockState accent) {}

    private static SchoolPalette palette(String biome) {
        return switch (biome) {
            case "pyromancer_highlands" -> new SchoolPalette("fire",
                    Blocks.POLISHED_BLACKSTONE.defaultBlockState(),
                    Blocks.BLACKSTONE.defaultBlockState(), Blocks.MAGMA_BLOCK.defaultBlockState());
            case "frozen_dominion" -> new SchoolPalette("ice",
                    Blocks.PACKED_ICE.defaultBlockState(),
                    Blocks.BLUE_ICE.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState());
            case "storm_peaks" -> new SchoolPalette("lightning",
                    Blocks.TUFF.defaultBlockState(),
                    Blocks.CUT_COPPER.defaultBlockState(), Blocks.OXIDIZED_COPPER.defaultBlockState());
            case "radiant_lands" -> new SchoolPalette("holy",
                    Blocks.CALCITE.defaultBlockState(),
                    Blocks.QUARTZ_PILLAR.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState());
            case "crimson_expanse" -> new SchoolPalette("blood",
                    Blocks.NETHER_BRICKS.defaultBlockState(),
                    Blocks.RED_NETHER_BRICKS.defaultBlockState(), Blocks.REDSTONE_BLOCK.defaultBlockState());
            case "arcane_plains" -> new SchoolPalette("evocation",
                    Blocks.POLISHED_DEEPSLATE.defaultBlockState(),
                    Blocks.CHISELED_DEEPSLATE.defaultBlockState(), Blocks.AMETHYST_BLOCK.defaultBlockState());
            case "astral_frontier" -> new SchoolPalette("ender",
                    Blocks.END_STONE_BRICKS.defaultBlockState(),
                    Blocks.PURPUR_PILLAR.defaultBlockState(), Blocks.AMETHYST_BLOCK.defaultBlockState());
            case "verdant_wilds" -> new SchoolPalette("nature",
                    Blocks.MOSSY_STONE_BRICKS.defaultBlockState(),
                    Blocks.MOSSY_COBBLESTONE.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState());
            case "forbidden_wastes" -> new SchoolPalette("eldritch",
                    Blocks.SCULK.defaultBlockState(),
                    Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.CRYING_OBSIDIAN.defaultBlockState());
            default -> null;
        };
    }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        BlockPos origin = ctx.origin();
        String biome = level.getBiome(origin).unwrapKey()
                .map(key -> key.location().getPath()).orElse("");
        SchoolPalette school = palette(biome);
        if (school == null || origin.getY() < level.getMinBuildHeight() + 2 ||
                origin.getY() + 7 >= level.getMaxBuildHeight()) return false;

        // Names are the existing registered nine rune *blocks*, not provider
        // guesses for rune items. Avoid placing an unregistered reference.
        Block runestone = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(
                GatewayRunestones.MODID, school.school() + "_runestone"));
        if (runestone == null || runestone == Blocks.AIR) return false;

        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            BlockPos footing = origin.offset(x, -1, z);
            BlockState below = level.getBlockState(footing);
            if (below.isAir() || !below.getFluidState().isEmpty()) return false;
            for (int y = 0; y < 7; y++) {
                BlockState existing = level.getBlockState(origin.offset(x, y, z));
                if (!existing.canBeReplaced() || !existing.getFluidState().isEmpty()) return false;
            }
        }

        // An eight-sided base rather than a hollow rectangle.
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            int radius = x * x + z * z;
            if (radius > 23) continue;
            BlockState tile = radius < 4 ? school.accent()
                : (Math.abs(x) == Math.abs(z) || x == 0 || z == 0)
                    ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : school.floor();
            level.setBlock(origin.offset(x, -1, z), tile, 2);
        }

        // Four broken boundary obelisks. Accent tips reveal which school is
        // associated with the sanctuary even without a book or map.
        for (int[] site : new int[][]{{3, 0}, {-3, 0}, {0, 3}, {0, -3}}) {
            for (int y = 0; y < 3; y++)
                level.setBlock(origin.offset(site[0], y, site[1]),
                        y == 2 ? school.accent() : school.pillar(), 2);
        }
        for (int[] corner : new int[][]{{2, 2}, {-2, 2}, {2, -2}, {-2, -2}}) {
            level.setBlock(origin.offset(corner[0], 0, corner[1]),
                    school.pillar(), 2);
            level.setBlock(origin.offset(corner[0], 1, corner[1]),
                    school.accent(), 2);
        }

        // Central genuine rune altar on its own raised pedestal.
        level.setBlock(origin, Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 2);
        level.setBlock(origin.above(), runestone.defaultBlockState(), 2);
        // The unique hands-on challenge is exactly two blocks east, still
        // within the nine-by-nine original preflight and feature boundaries.
        BlockState focus = SanctuarySchoolFocus.initial(school.school());
        if (focus.is(Blocks.AIR)) return false;
        level.setBlock(SanctuarySchoolFocus.position(origin.above()), focus, 2);
        // Additional exploration depth, bounded to this same 9x9 feature.
        // The original outdoor sanctuary still exists if local groundwater
        // or an underground block entity makes excavation unsafe.
        SanctuaryTrialVault.generate(level, origin, school.school());
        return true;
    }
}
