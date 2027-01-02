package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Three finite specialist wings for the EXISTING public Academy Ward.
 * Observatory, Herbarium and Artificer's Workshop expand the original rooms
 * in their assigned 9x9 footprints, without touching any third-party content.
 *
 * Called once on first arrival after the four public gateway rooms were
 * created. We never reconstruct or expand an existing saved Academy.
 */
public final class AcademySpecialistWings {
    private static final int R = 4;

    public record Wing(String id, int x, int z) {
        public BlockPos center(BlockPos origin) { return origin.offset(x, 0, z); }
    }

    public static final java.util.List<Wing> WINGS = java.util.List.of(
        new Wing("observatory_gate", 15, -15),
        new Wing("garden_gate", -15, 15),
        new Wing("workshop_gate", 15, 15)
    );

    private AcademySpecialistWings() {}

    /** Reject an updated blueprint before writing even one block. */
    public static boolean insidePreflight() {
        for (Wing wing : WINGS) {
            if (Math.abs(wing.x()) + R > 19 || Math.abs(wing.z()) + R > 19)
                return false;
            if (AcademyStudyPavilions.PAVILIONS.stream().anyMatch(p ->
                    Math.abs(wing.x() - p.x()) <= R + 2
                        && Math.abs(wing.z() - p.z()) <= R + 2))
                return false;
            if (Math.abs(wing.x() + 15) <= 8 && Math.abs(wing.z() + 15) <= 8)
                return false; // the expanded Living Library owns NW.
        }
        return true;
    }

    private static void put(ServerLevel level, BlockPos center, int x, int y, int z,
                            BlockState state) {
        level.setBlock(center.offset(x, y, z), state, 3);
    }

    public static void build(ServerLevel level, BlockPos origin) {
        if (!insidePreflight())
            throw new IllegalStateException("Specialist wing blueprint overlaps Gateway, Library or study rooms");
        for (Wing wing : WINGS) buildWing(level, origin, wing);
    }

    private static void buildWing(ServerLevel level, BlockPos origin, Wing wing) {
        BlockPos center = wing.center(origin);
        // Remove only the DEFAULT 7x7 room walls and roof. The original
        // portal veil, its identifying cap, saved items and lecterns remain.
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            if (Math.abs(x) == 3 || Math.abs(z) == 3) {
                for (int y = 1; y <= 4; y++) {
                    BlockPos pos = center.offset(x, y, z);
                    BlockState old = level.getBlockState(pos);
                    if (old.is(Blocks.STONE_BRICKS)
                        || old.is(Blocks.POLISHED_BLACKSTONE_BRICKS)
                        || old.is(Blocks.PURPLE_STAINED_GLASS))
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                }
            }
            BlockPos roof = center.offset(x, 5, z);
            if (level.getBlockState(roof).is(Blocks.DEEPSLATE_TILES)
                || level.getBlockState(roof).is(Blocks.PURPLE_STAINED_GLASS))
                level.setBlock(roof, Blocks.AIR.defaultBlockState(), 3);
        }

        for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
            put(level, center, x, 0, z, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            put(level, center, x, 6, z,
                (Math.abs(x) <= 1 && Math.abs(z) <= 1)
                    ? skylight(wing.id()) : Blocks.DEEPSLATE_TILES.defaultBlockState());
            if (Math.abs(x) != R && Math.abs(z) != R) continue;
            for (int y = 1; y <= 5; y++) {
                boolean entrance = Math.abs(x) <= 1
                    && z == (wing.z() < 0 ? R : -R) && y <= 3;
                boolean corner = Math.abs(x) == R && Math.abs(z) == R;
                BlockState wall = corner
                    ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState()
                    : y == 3 && (x == 0 || z == 0)
                        ? skylight(wing.id()) : Blocks.STONE_BRICKS.defaultBlockState();
                if (!entrance) put(level, center, x, y, z, wall);
            }
        }

        // The eastern return veil at +2,1..2,0 is still shared by every
        // player; never block, replace, teleport or privatize it.
        switch (wing.id()) {
            case "observatory_gate" -> observatory(level, center);
            case "garden_gate" -> herbarium(level, center);
            case "workshop_gate" -> workshop(level, center);
            default -> throw new IllegalStateException("Unknown Academy wing " + wing.id());
        }
        // One decorative, readable flying book per new specialist wing.
        // This runs once, never on ordinary return to an existing capital.
        AcademyLivingLibrary.spawnSpecialist(level, origin, wing);
    }

    private static BlockState skylight(String name) {
        return switch (name) {
            case "observatory_gate" -> Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
            case "garden_gate" -> Blocks.GREEN_STAINED_GLASS.defaultBlockState();
            case "workshop_gate" -> Blocks.ORANGE_STAINED_GLASS.defaultBlockState();
            default -> Blocks.PURPLE_STAINED_GLASS.defaultBlockState();
        };
    }

    private static void journal(ServerLevel level, BlockPos center, ItemStack book,
                                ItemStack companion) {
        BlockPos pos = center.offset(-1, 1, 2);
        level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            chest.setItem(0, book);
            chest.setItem(1, companion);
            chest.setChanged();
        }
    }

    private static void observatory(ServerLevel level, BlockPos center) {
        put(level, center, -3, 1, 0, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        put(level, center, -3, 1, 1, Blocks.LECTERN.defaultBlockState());
        put(level, center, 0, 1, -2, Blocks.AMETHYST_BLOCK.defaultBlockState());
        put(level, center, 0, 2, -2, Blocks.LIGHTNING_ROD.defaultBlockState());
        put(level, center, -3, 1, -2, Blocks.BOOKSHELF.defaultBlockState());
        put(level, center, -3, 2, -2, Blocks.BOOKSHELF.defaultBlockState());
        journal(level, center, ForgottenAcademyJournals.specialistGuide("observatory_gate"),
            new ItemStack(Items.SPYGLASS));
    }

    private static void herbarium(ServerLevel level, BlockPos center) {
        // Never obstruct the original public arrival feet at (0,1,0):
        // group planting beds against the walls, away from the Gateway veil.
        for (int[] bed : new int[][]{{-3,-2}, {-3,0}, {0,-3}, {3,2}}) {
            put(level, center, bed[0], 1, bed[1], Blocks.MOSS_BLOCK.defaultBlockState());
            put(level, center, bed[0], 2, bed[1], Blocks.FLOWERING_AZALEA.defaultBlockState());
        }
        put(level, center, -3, 1, 2, Blocks.COMPOSTER.defaultBlockState());
        put(level, center, 0, 1, -3, Blocks.CAULDRON.defaultBlockState());
        put(level, center, -1, 1, -3, Blocks.LECTERN.defaultBlockState());
        journal(level, center, ForgottenAcademyJournals.specialistGuide("garden_gate"),
            new ItemStack(Items.MOSS_BLOCK));
    }

    private static void workshop(ServerLevel level, BlockPos center) {
        put(level, center, -3, 1, -2, Blocks.SMITHING_TABLE.defaultBlockState());
        put(level, center, -3, 1, 0, Blocks.ANVIL.defaultBlockState());
        put(level, center, 0, 1, -3, Blocks.BREWING_STAND.defaultBlockState());
        put(level, center, -1, 1, -3, Blocks.CAULDRON.defaultBlockState());
        put(level, center, 0, 1, 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        journal(level, center, ForgottenAcademyJournals.specialistGuide("workshop_gate"),
            new ItemStack(Items.COPPER_INGOT));
    }
}
