package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;

/** One persistent arrival gateway per realm. Re-entry never rebuilds over player changes. */
public final class GatewayArrival extends SavedData {
    private BlockPos center;

    public static GatewayArrival load(CompoundTag tag) {
        GatewayArrival data = new GatewayArrival();
        if (tag.contains("center", 4)) data.center = BlockPos.of(tag.getLong("center"));
        return data;
    }

    @Override public CompoundTag save(CompoundTag tag) {
        if (center != null) tag.putLong("center", center.asLong());
        return tag;
    }

    static BlockPos getOrCreate(ServerLevel realm) {
        GatewayArrival data = realm.getDataStorage().computeIfAbsent(GatewayArrival::load,
                GatewayArrival::new, "arcane_horizons_gateway_arrival");
        if (data.center != null) {
            BlockPos feet = data.center.offset(0, 1, 2);
            if (realm.getBlockState(data.center.above()).is(GatewayRunestones.GATEWAY_VEIL.get())) {
                BlockPos safe = GatewayDimensionTravel.findSafe(realm, feet);
                if (safe != null) return safe;
            }
        }
        for (int attempt = 0; attempt < 32; attempt++) {
            int x = attempt * 32;
            int floor = Math.max(90, realm.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, 0) + 4);
            if (floor + 6 >= realm.getMaxBuildHeight()) continue;
            BlockPos center = new BlockPos(x, floor, 0);
            if (!clearVolume(realm, center)) continue;
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++)
                realm.setBlock(center.offset(dx, 0, dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
            for (int dx = -1; dx <= 1; dx++) for (int dy = 1; dy <= 3; dy++)
                realm.setBlock(center.offset(dx, dy, 0), GatewayRunestones.GATEWAY_VEIL.get().defaultBlockState(), 3);
            for (int dx = -2; dx <= 2; dx++) for (int dy = 1; dy <= 4; dy++)
                if (Math.abs(dx) == 2 || dy == 4)
                    realm.setBlock(center.offset(dx, dy, 0), Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 3);
            data.center = center; data.setDirty();
            return center.offset(0, 1, 2);
        }
        return null;
    }

    private static boolean clearVolume(ServerLevel level, BlockPos center) {
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) for (int dy = 0; dy <= 5; dy++) {
            BlockPos pos = center.offset(dx, dy, dz);
            if (!level.getWorldBorder().isWithinBounds(pos) || !level.getBlockState(pos).isAir()) return false;
        }
        return true;
    }
}
