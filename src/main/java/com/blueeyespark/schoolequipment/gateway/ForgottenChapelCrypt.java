package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Optional explorable chapel scriptorium. Everything below the chapel floor
 * is checked BEFORE excavation. If even one block is unsafe, skip without
 * touching caves, ores, storage, liquid, or another mod's blocks.
 *
 * The scriptorium is lore and modest vanilla loot, not an Iron spell unlock.
 */
public final class ForgottenChapelCrypt {
    private ForgottenChapelCrypt() {}

    /** A 5x5 room plus a ladder hidden under a closed chapel trapdoor. */
    public static boolean generate(WorldGenLevel level, BlockPos origin) {
        if (origin.getY() - 7 <= level.getMinBuildHeight()) return false;
        // Only natural background materials are eligible. No ores, chests,
        // tile entities, unknown modded terrain, or fluid displacement.
        for (int x = 1; x <= 5; x++)
            for (int z = -4; z <= 0; z++)
                for (int y = -6; y <= -1; y++) {
                    BlockPos pos = origin.offset(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (!level.getFluidState(pos).isEmpty()
                            || level.getBlockEntity(pos) != null
                            || !(y == -1
                                ? state.is(Blocks.POLISHED_DEEPSLATE)
                                    || state.is(Blocks.CHISELED_DEEPSLATE)
                                : !state.isAir() && SanctuaryTrialVault.safeNaturalTerrain(state)))
                        return false;
                }
        BlockState brick = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        for (int x = 1; x <= 5; x++)
            for (int z = -4; z <= 0; z++)
                for (int y = -6; y <= -1; y++) {
                    boolean edge = x == 1 || x == 5 || z == -4 || z == 0;
                    boolean floorOrCeiling = y == -6 || y == -1;
                    BlockState state = edge || floorOrCeiling ? brick
                            : Blocks.AIR.defaultBlockState();
                    if (floorOrCeiling && (x + z) % 4 == 0)
                        state = Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
                    level.setBlock(origin.offset(x,y,z), state, 2);
                }

        // x=5 remains the load-bearing eastern wall for a secure ladder.
        // Keep x=4,z=-2 open through the ceiling and down to the chamber.
        for (int y = -1; y >= -4; y--)
            level.setBlock(origin.offset(4,y,-2),
                    Blocks.LADDER.defaultBlockState()
                        .setValue(LadderBlock.FACING, Direction.WEST), 3);
        level.setBlock(origin.offset(4,0,-2),
                Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
                    .setValue(TrapDoorBlock.HALF,
                            net.minecraft.world.level.block.state.properties.Half.BOTTOM), 3);

        level.setBlock(origin.offset(2,-5,-3),
                Blocks.BOOKSHELF.defaultBlockState(), 2);
        level.setBlock(origin.offset(3,-5,-4),
                Blocks.SEA_LANTERN.defaultBlockState(), 2);
        level.setBlock(origin.offset(2,-5,-1),
                Blocks.ENCHANTING_TABLE.defaultBlockState(), 2);
        // A single optional living lesson guards the lower manuscript wing:
        // reuse the bounded Iron's Spells necromancer (or vanilla skeleton
        // fallback) that our Academy archive already supports. A ceiling
        // spawner keeps the ladder, floor and chest walkable. No new mobs
        // or third-party files are modified; the cache is never quest-gated.
        ForgottenAcademyEncounter.placeArchiveGuardian(
                level, origin.offset(2, -2, -2));

        BlockPos cache = origin.offset(4,-5,-3);
        level.setBlock(cache,
                Blocks.CHEST.defaultBlockState()
                    .setValue(ChestBlock.FACING, Direction.SOUTH), 3);
        if (level.getBlockEntity(cache) instanceof ChestBlockEntity chest) {
            chest.setItem(0, ForgottenAcademyJournals.buriedJournal());
            chest.setItem(1, new ItemStack(Items.BOOK, 4));
            chest.setItem(2, new ItemStack(Items.AMETHYST_SHARD, 2));
            chest.setItem(3, new ItemStack(Items.LAPIS_LAZULI, 3));
            chest.setChanged();
        }
        return true;
    }
}
