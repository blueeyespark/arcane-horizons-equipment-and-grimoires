package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Optional second room connected to the existing Chapel scriptorium.
 * Adds one small guarded repository, not a worldgen rewrite. Every position
 * that could be carved is validated before anything is placed; an unsafe
 * cave, fluid, ore, player block, or modded block skips the whole addition.
 */
public final class ForgottenChapelLowerArchive {
    private ForgottenChapelLowerArchive() {}

    public static boolean build(WorldGenLevel level, BlockPos center) {
        if (center.getY() - 7 <= level.getMinBuildHeight()) return false;
        // Only attach to a real newly-built scriptorium; no orphan rooms.
        if (!level.getBlockState(center.offset(4, 0, -2))
                .is(Blocks.SPRUCE_TRAPDOOR)) return false;

        for (int x = -5; x <= 0; x++)
            for (int z = -4; z <= 0; z++)
                for (int y = -6; y <= -1; y++) {
                    BlockPos pos = center.offset(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (!level.hasChunkAt(pos)
                            || !level.getWorldBorder().isWithinBounds(pos)
                            || !state.getFluidState().isEmpty()
                            || level.getBlockEntity(pos) != null
                            || !(y == -1
                                ? state.is(Blocks.POLISHED_DEEPSLATE)
                                    || state.is(Blocks.CHISELED_DEEPSLATE)
                                : !state.isAir() && SanctuaryTrialVault.safeNaturalTerrain(state)))
                        return false;
                }

        // The connecting doorway replaces only two known deepslate-brick
        // wall blocks in the already-created scriptorium.
        for (int y = -5; y <= -4; y++)
            if (!level.getBlockState(center.offset(1, y, -2))
                    .is(Blocks.DEEPSLATE_BRICKS))
                return false;

        BlockState masonry = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        for (int x = -5; x <= -1; x++)
            for (int z = -4; z <= 0; z++)
                for (int y = -6; y <= -1; y++) {
                    boolean wall = x == -5 || x == -1 || z == -4 || z == 0;
                    boolean cap = y == -6 || y == -1;
                    level.setBlock(center.offset(x,y,z),
                            wall || cap ? masonry : Blocks.AIR.defaultBlockState(), 2);
                }
        // -1 and 0 form the corridor to the older east scriptorium.
        for (int x = -1; x <= 1; x++)
            for (int y = -5; y <= -4; y++)
                level.setBlock(center.offset(x,y,-2), Blocks.AIR.defaultBlockState(), 3);

        level.setBlock(center.offset(-3,-5,-3),
                Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(center.offset(-3,-2,-3),
                Blocks.SEA_LANTERN.defaultBlockState(), 3);
        level.setBlock(center.offset(-2,-5,-1),
                Blocks.CHISELED_BOOKSHELF.defaultBlockState(), 3);

        // The second combat station is deliberately small and optional.
        // Keep mobs away from the doorway and from the playable floor.
        BlockPos spawnerPos = center.offset(-4,-3,-2);
        level.setBlock(spawnerPos, Blocks.SPAWNER.defaultBlockState(), 3);
        if (level.getBlockEntity(spawnerPos) instanceof SpawnerBlockEntity spawner) {
            CompoundTag saved = spawner.saveWithFullMetadata();
            CompoundTag entity = new CompoundTag();
            entity.putString("id", "minecraft:zombie");
            CompoundTag spawnData = new CompoundTag();
            spawnData.put("entity", entity);
            saved.put("SpawnData", spawnData);
            saved.putShort("Delay", (short) 400);
            saved.putShort("MinSpawnDelay", (short) 300);
            saved.putShort("MaxSpawnDelay", (short) 650);
            saved.putShort("SpawnCount", (short) 1);
            saved.putShort("MaxNearbyEntities", (short) 2);
            saved.putShort("RequiredPlayerRange", (short) 9);
            saved.putShort("SpawnRange", (short) 1);
            spawner.load(saved);
            spawner.setChanged();
        }

        BlockPos cache = center.offset(-2,-5,-3);
        level.setBlock(cache, Blocks.CHEST.defaultBlockState()
                .setValue(ChestBlock.FACING, Direction.SOUTH), 3);
        if (level.getBlockEntity(cache) instanceof ChestBlockEntity chest) {
            chest.setItem(0, ForgottenAcademyJournals.buriedJournal());
            chest.setItem(1, new ItemStack(Items.ENDER_PEARL, 1));
            chest.setItem(2, new ItemStack(Items.AMETHYST_SHARD, 2));
            chest.setItem(3, new ItemStack(Items.BOOK, 3));
            chest.setChanged();
        }
        return true;
    }
}
