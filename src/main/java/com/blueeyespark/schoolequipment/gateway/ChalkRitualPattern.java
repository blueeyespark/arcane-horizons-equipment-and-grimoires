package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.List;

/**
 * First reusable, non-consuming chalk puzzle. Stand at the central Evocation
 * glyph and inspect it to find missing cardinal glyphs and line links.
 * Not a gateway trigger, boss summon or mana transaction.
 */
public final class ChalkRitualPattern {
    private ChalkRitualPattern() {}

    // Cardinal school glyphs at radius 2, with properly oriented lines at radius 1.
    private static final Direction[] DIRECTIONS = {
            Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST
    };
    private static final int[] SCHOOLS = {0, 1, 2, 3};
    private static final String[] NAMES = {"Fire", "Ice", "Lightning", "Holy"};

    public record Inspection(int correct, int required, List<String> missing, List<BlockPos> missingPositions) {
        public boolean complete() { return correct == required; }
    }

    public static Inspection inspect(ServerLevel level, BlockPos center) {
        int correct = 0;
        List<String> missing = new ArrayList<>();
        List<BlockPos> missingPositions = new ArrayList<>();
        BlockState focus = level.getBlockState(center);
        if (glyph(focus, 5)) correct++;
        else {
            missing.add("Center: Evocation glyph");
            missingPositions.add(center.immutable());
        }
        for (int i = 0; i < DIRECTIONS.length; i++) {
            Direction direction = DIRECTIONS[i];
            BlockPos connectorPos = center.relative(direction);
            BlockPos schoolPos = center.relative(direction, 2);
            if (!level.hasChunkAt(connectorPos) || !level.hasChunkAt(schoolPos)) {
                missing.add(direction.getName() + ": area not loaded");
                // Do not suggest placing glyphs where chunks are not loaded.
                continue;
            }
            BlockState connector = level.getBlockState(connectorPos);
            boolean vertical = direction.getAxis() == Direction.Axis.Z;
            if (connector.is(GatewayRunestones.CHALK_MARK.get())
                    && connector.getValue(ChalkMarkBlock.STROKE) == ChalkStroke.LINE
                    && (connector.getValue(HorizontalDirectionalBlock.FACING).getAxis() == Direction.Axis.Z) == vertical)
                correct++;
            else {
                missing.add(direction.getName() + ": missing connection");
                missingPositions.add(connectorPos.immutable());
            }
            if (glyph(level.getBlockState(schoolPos), SCHOOLS[i])) correct++;
            else {
                missing.add(direction.getName() + ": missing " + NAMES[i] + " glyph");
                missingPositions.add(schoolPos.immutable());
            }
        }
        return new Inspection(correct, 9, List.copyOf(missing), List.copyOf(missingPositions));
    }

    private static boolean glyph(BlockState state, int school) {
        return state.is(GatewayRunestones.CHALK_MARK.get())
                && state.getValue(ChalkMarkBlock.STROKE) == ChalkStroke.GLYPH
                && state.getValue(ChalkMarkBlock.SCHOOL) == school;
    }
}
