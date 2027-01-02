package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Bounded combat challenge for an abandoned school archive. Prefer existing
 * Iron's Spells creatures and never make this optional fight a quest gate.
 */
public final class ForgottenAcademyEncounter {
    public static final ResourceLocation NECROMANCER =
            new ResourceLocation("irons_spellbooks","necromancer");
    private ForgottenAcademyEncounter() {}

    public static void placeArchiveGuardian(ServerLevelAccessor level, BlockPos pos) {
        EntityType<?> guardian = ForgeRegistries.ENTITY_TYPES.containsKey(NECROMANCER)
                ? ForgeRegistries.ENTITY_TYPES.getValue(NECROMANCER) : EntityType.SKELETON;
        if (guardian == null) guardian = EntityType.SKELETON;
        if(!level.getBlockState(pos).isAir()) return;
        level.setBlock(pos,Blocks.SPAWNER.defaultBlockState(),2);
        if(!(level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner)) return;

        // Vanilla spawner NBT keeps entity spawning out of terrain generation.
        // Only one active guardian may spawn at a time; this isn't an XP farm.
        CompoundTag saved = spawner.saveWithFullMetadata();
        CompoundTag entity = new CompoundTag();
        entity.putString("id", ForgeRegistries.ENTITY_TYPES.getKey(guardian).toString());
        CompoundTag spawnData = new CompoundTag();
        spawnData.put("entity",entity);
        saved.put("SpawnData",spawnData);
        saved.putShort("Delay",(short)300);
        saved.putShort("MinSpawnDelay",(short)300);
        saved.putShort("MaxSpawnDelay",(short)600);
        saved.putShort("SpawnCount",(short)1);
        saved.putShort("MaxNearbyEntities",(short)2);
        saved.putShort("RequiredPlayerRange",(short)10);
        saved.putShort("SpawnRange",(short)2);
        spawner.load(saved);
        spawner.setChanged();
    }
}
