package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.List;

/**
 * Reusable chalk-layout validation. One shared bounded nine-mark graph supports
 * several rituals without hard-coding one formation into its inspector.
 *
 * Indices match existing Gateway school rune identities, preserving old saves:
 * fire 0, ice 1, lightning 2, holy 3, blood 4, evocation 5,
 * ender 6, nature 7, eldritch 8.
 */
public final class ChalkRitualPattern {
    private ChalkRitualPattern() {}

    private static final Direction[] DIRECTIONS = {
            Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST
    };
    private static final String[] SCHOOL_NAMES = {
            "Fire", "Ice", "Lightning", "Holy", "Blood",
            "Evocation", "Ender", "Nature", "Eldritch"
    };

    /** Ritual identity and required school positions, in N/E/S/W order. */
    public enum Pattern {
        CONVERGENCE_WARD("Convergence Ward", 5, new int[]{0, 1, 2, 3}),
        RESTORATION_BLOOM("Restoration Bloom", 7, new int[]{3, 7, 1, 5});

        private final String displayName;
        private final int centerSchool;
        private final int[] cardinalSchools;
        Pattern(String displayName, int centerSchool, int[] cardinalSchools) {
            this.displayName = displayName;
            this.centerSchool = centerSchool;
            this.cardinalSchools = cardinalSchools;
        }
        public String displayName() { return displayName; }
        public int centerSchool() { return ChalkRitualDefinitions.INSTANCE.layout(this).center(); }
        public int cardinalSchool(int index) { return ChalkRitualDefinitions.INSTANCE.layout(this).at(index); }

        public static Pattern forCenter(BlockState state) {
            if (!state.is(GatewayRunestones.CHALK_MARK.get())
                    || state.getValue(ChalkMarkBlock.STROKE) != ChalkStroke.GLYPH)
                return null;
            int school = state.getValue(ChalkMarkBlock.SCHOOL);
            for (Pattern pattern : values())
                if (pattern.centerSchool() == school) return pattern;
            return null;
        }
    }

    public record Inspection(int correct, int required, List<String> missing,
                             List<BlockPos> missingPositions) {
        public boolean complete() { return correct == required; }
    }

    /** Compatibility entry point for existing ward development and tests. */
    public static Inspection inspect(ServerLevel level, BlockPos center) {
        return inspect(level, center, Pattern.CONVERGENCE_WARD);
    }

    public static Inspection inspect(ServerLevel level, BlockPos center, Pattern pattern) {
        int correct = 0;
        List<String> missing = new ArrayList<>();
        List<BlockPos> missingPositions = new ArrayList<>();

        if (!level.hasChunkAt(center)) {
            missing.add("Center: area not loaded");
            return new Inspection(0, 9, List.copyOf(missing), List.of());
        }
        if (glyph(level.getBlockState(center), pattern.centerSchool())) correct++;
        else {
            missing.add("Center: " + SCHOOL_NAMES[pattern.centerSchool()] + " glyph");
            missingPositions.add(center.immutable());
        }
        for (int i = 0; i < DIRECTIONS.length; i++) {
            Direction direction = DIRECTIONS[i];
            BlockPos connectorPos = center.relative(direction);
            BlockPos schoolPos = center.relative(direction, 2);
            if (!level.hasChunkAt(connectorPos) || !level.hasChunkAt(schoolPos)) {
                missing.add(direction.getName() + ": area not loaded");
                continue;
            }
            BlockState connector = level.getBlockState(connectorPos);
            boolean vertical = direction.getAxis() == Direction.Axis.Z;
            if (connector.is(GatewayRunestones.CHALK_MARK.get())
                    && connector.getValue(ChalkMarkBlock.STROKE) == ChalkStroke.LINE
                    && (connector.getValue(HorizontalDirectionalBlock.FACING).getAxis()
                            == Direction.Axis.Z) == vertical) {
                correct++;
            } else {
                missing.add(direction.getName() + ": missing connection");
                missingPositions.add(connectorPos.immutable());
            }
            int school = pattern.cardinalSchool(i);
            if (glyph(level.getBlockState(schoolPos), school)) correct++;
            else {
                missing.add(direction.getName() + ": missing " + SCHOOL_NAMES[school] + " glyph");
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
