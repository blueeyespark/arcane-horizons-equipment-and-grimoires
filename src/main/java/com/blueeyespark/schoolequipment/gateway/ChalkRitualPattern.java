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

    /** The in-world guide describes the complete 5x5 pattern, not just errors.
     * This follows Occultism's principle of an explicit formation preview,
     * but uses our own nine-school patterns and never places blocks for free.
     */
    public static String guide(Pattern pattern) {
        StringBuilder lines = new StringBuilder(pattern.displayName())
                .append(": center ").append(SCHOOL_NAMES[pattern.centerSchool()]);
        for (int i = 0; i < DIRECTIONS.length; i++) {
            lines.append(" | ").append(DIRECTIONS[i].getName())
                .append(" 1 block: LINE, 2 blocks: ")
                .append(SCHOOL_NAMES[pattern.cardinalSchool(i)]).append(" GLYPH");
        }
        return lines.toString();
    }

    /** Read-only target positions and colors for a visible preview effect. */
    public static void showPreview(ServerLevel level, BlockPos center, Pattern pattern) {
        if (!level.hasChunkAt(center)) return;
        var check = inspect(level, center, pattern);
        java.util.Set<BlockPos> missing = new java.util.HashSet<>(check.missingPositions());
        for (int i = -1; i < DIRECTIONS.length; i++) {
            BlockPos pos;
            int school;
            if (i == -1) {
                pos = center;
                school = pattern.centerSchool();
            } else {
                pos = center.relative(DIRECTIONS[i], 2);
                school = pattern.cardinalSchool(i);
            }
            if (!level.hasChunkAt(pos)) continue;
            level.sendParticles(GatewayManaRitual.schoolParticle(school),
                pos.getX() + .5, pos.getY() + .18, pos.getZ() + .5,
                missing.contains(pos) ? 12 : 4, .18, .05, .18, .002);
        }
        for (Direction direction : DIRECTIONS) {
            BlockPos connector = center.relative(direction);
            if (!level.hasChunkAt(connector)) continue;
            level.sendParticles(missing.contains(connector)
                    ? net.minecraft.core.particles.ParticleTypes.END_ROD
                    : net.minecraft.core.particles.ParticleTypes.ENCHANT,
                    connector.getX() + .5, connector.getY() + .17,
                    connector.getZ() + .5,
                    missing.contains(connector) ? 9 : 3,
                    .15, .02, .15, .003);
        }
    }

    private static boolean glyph(BlockState state, int school) {
        return state.is(GatewayRunestones.CHALK_MARK.get())
                && state.getValue(ChalkMarkBlock.STROKE) == ChalkStroke.GLYPH
                && state.getValue(ChalkMarkBlock.SCHOOL) == school;
    }
}
