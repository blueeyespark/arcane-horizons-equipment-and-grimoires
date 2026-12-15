package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * First small underground catacomb for the Arcane Plains academy outpost.
 * Fully enclosed stone room, carved staircase and modest research cache.
 * More chambers/traps/guardian trials are future authored structure pieces.
 */
public final class ForgottenAcademyCatacombs {
    private ForgottenAcademyCatacombs() {}

    public static boolean generate(WorldGenLevel level, BlockPos origin) {
        if (origin.getY() - 10 <= level.getMinBuildHeight()) return false;
        // Do not turn groundwater or lava into a dry room unexpectedly.
        for (int x = -4; x <= 4; x++) for (int z = 3; z <= 12; z++)
            for (int y = -9; y <= -2; y++)
                if (!level.getBlockState(origin.offset(x, y, z)).getFluidState().isEmpty())
                    return false;

        BlockState walls = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        BlockState worn = Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
        for (int x = -4; x <= 4; x++) for (int z = 3; z <= 11; z++) {
            level.setBlock(origin.offset(x, -9, z), walls, 2);
            level.setBlock(origin.offset(x, -3, z), walls, 2);
            for (int y = -8; y <= -4; y++) {
                boolean edge = x == -4 || x == 4 || z == 3 || z == 11;
                level.setBlock(origin.offset(x, y, z),
                    edge ? ((x + z + y) % 7 == 0 ? worn : walls)
                         : Blocks.AIR.defaultBlockState(), 2);
            }
        }

        // Stairs enter at the garden south edge and descend northward.
        // Clear headroom at each step so the lower research room is reachable.
        for (int step = 0; step < 8; step++) {
            int z = 12 - step;
            int y = -1 - step;
            for (int head = 1; head <= 3; head++)
                level.setBlock(origin.offset(0, y + head, z),
                        Blocks.AIR.defaultBlockState(), 2);
            level.setBlock(origin.offset(0, y, z),
                    Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState()
                        .setValue(StairBlock.FACING, Direction.SOUTH), 2);
        }

        // Wall niches, recessed magical lights, compact reading chamber.
        for (int z : new int[]{5, 9}) {
            level.setBlock(origin.offset(-3, -7, z),
                    Blocks.BOOKSHELF.defaultBlockState(), 2);
            level.setBlock(origin.offset(3, -7, z),
                    Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 2);
            level.setBlock(origin.offset(3, -6, z),
                    Blocks.SEA_LANTERN.defaultBlockState(), 2);
        }
        level.setBlock(origin.offset(0, -8, 4), Blocks.ENCHANTING_TABLE.defaultBlockState(), 2);
        level.setBlock(origin.offset(-2, -8, 9), Blocks.CANDLE.defaultBlockState(), 2);
        level.setBlock(origin.offset(2, -8, 9), Blocks.CANDLE.defaultBlockState(), 2);

        // Two broken low barricades let casters use cover and flank rather
        // than trading spells in an empty stone box. Preserve the x=0 stair
        // corridor and the chest approach at (-2,-8,5).
        level.setBlock(origin.offset(-2,-8,8),
                Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(),2);
        level.setBlock(origin.offset(2,-8,9),
                Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(),2);
        // Subtle archive navigation lights; do not spawn mobs into blackness.
        level.setBlock(origin.offset(-3,-6,7),
                Blocks.SOUL_LANTERN.defaultBlockState(),2);
        level.setBlock(origin.offset(3,-6,10),
                Blocks.SOUL_LANTERN.defaultBlockState(),2);

        // One optional guarded lesson: a restrained spellcasting foe uses an
        // existing Iron's Spells entity, never an invented progression system.
        // Keeping the spawner on the far eastern side leaves both the stairs
        // and the chest accessible even if a player avoids the fight.
        ForgottenAcademyEncounter.placeArchiveGuardian(level, origin.offset(2,-8,7));

        // This supplies a usable early exploration reward, without inventing
        // spell-addon items or granting secret ritual progression for free.
        BlockPos cache = origin.offset(-2, -8, 5);
        level.setBlock(cache, Blocks.CHEST.defaultBlockState()
                .setValue(ChestBlock.FACING, Direction.SOUTH), 2);
        if (level.getBlockEntity(cache) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(Items.AMETHYST_SHARD, 3));
            chest.setItem(1, new ItemStack(Items.BOOK, 2));
            chest.setItem(2, new ItemStack(Items.LAPIS_LAZULI, 5));
            chest.setItem(3, new ItemStack(Items.ECHO_SHARD, 1));
            chest.setItem(4, ForgottenAcademyJournals.buriedJournal());
            // Reward existing Iron's progression rather than creating a new
            // currency. Registry guard also handles test profiles which
            // intentionally omit optional content.
            var commonInk=net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(
                    new net.minecraft.resources.ResourceLocation("irons_spellbooks","common_ink"));
            if(commonInk!=null && commonInk!=Items.AIR)
                chest.setItem(5,new ItemStack(commonInk,2));
            chest.setChanged();
        }
        return true;
    }
}
