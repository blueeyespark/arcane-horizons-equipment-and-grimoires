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
    private int academyLayoutVersion;

    public static GatewayArrival load(CompoundTag tag) {
        GatewayArrival data = new GatewayArrival();
        if (tag.contains("center", 4)) data.center = BlockPos.of(tag.getLong("center"));
        data.academyLayoutVersion = tag.getInt("AcademyLayoutVersion");
        return data;
    }

    @Override public CompoundTag save(CompoundTag tag) {
        if (center != null) tag.putLong("center", center.asLong());
        tag.putInt("AcademyLayoutVersion", academyLayoutVersion);
        return tag;
    }

    public record Arrival(BlockPos feet, String proposedChamberId, boolean fallback) {}

    /** Never initializes or relocates the arrival; usable by playtest worldgen. */
    public static BlockPos existingAcademyOrigin(ServerLevel realm) {
        GatewayArrival data = realm.getDataStorage().computeIfAbsent(GatewayArrival::load,
                GatewayArrival::new, "arcane_horizons_gateway_arrival");
        return data.academyLayoutVersion >= 1 ? data.center : null;
    }


    /**
     * One authoritative academy origin per realm; the legacy center remains
     * stored in the same SavedData file. A player assignment is only proposed
     * here: caller commits it AFTER a successful cross-dimension teleport.
     */
    static Arrival resolveForPlayer(ServerLevel realm, String assignedChamberId,
                                    net.minecraft.util.RandomSource random) {
        GatewayArrival data = realm.getDataStorage().computeIfAbsent(GatewayArrival::load,
                GatewayArrival::new, "arcane_horizons_gateway_arrival");
        BlockPos publicFeet = getOrCreate(realm);
        if (publicFeet == null || data.center == null) return null;
        if (data.academyLayoutVersion < 1) return new Arrival(publicFeet, null, true);

        if (assignedChamberId != null && !assignedChamberId.isBlank()) {
            AcademyGatewayWard.Chamber assigned = AcademyGatewayWard.byId(assignedChamberId);
            if (assigned != null) {
                BlockPos candidate = assigned.feet(data.center);
                if (GatewayDimensionTravel.safeFeet(realm, candidate))
                    return new Arrival(candidate, assigned.id(), false);
            }
            // Never silently reroll after a blocked, removed or invalid room.
            return new Arrival(publicFeet, null, true);
        }

        java.util.List<AcademyGatewayWard.Chamber> candidates =
                new java.util.ArrayList<>(AcademyGatewayWard.CHAMBERS);
        java.util.Collections.shuffle(candidates, new java.util.Random(random.nextLong()));
        for (AcademyGatewayWard.Chamber chamber : candidates) {
            BlockPos candidate = chamber.feet(data.center);
            if (GatewayDimensionTravel.safeFeet(realm, candidate))
                return new Arrival(candidate, chamber.id(), false);
        }
        return new Arrival(publicFeet, null, true);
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
            // Fail closed: if the historic return veil is missing/blocked,
            // don't admit a player without a known route home.
            return null;
        }
        for (int attempt = 0; attempt < 32; attempt++) {
            int x = attempt * 48;
            int floor = Math.max(90, realm.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, 0) + 4);
            if (floor + 6 >= realm.getMaxBuildHeight()) continue;
            BlockPos center = new BlockPos(x, floor, 0);
            if (!clearVolume(realm, center)) continue;
            // The masterplan capital starts as a safe, bounded Gateway Ward.
            // Full academy structure pieces will extend the same saved anchor.
            if (!AcademyGatewayWard.canBuild(realm, center)) continue;
            GatewayArrivalSanctuaryBuilder.build(realm, center);
            AcademyGatewayWard.build(realm, center);
            AcademyGrandLibraryWing.build(realm, center);
            AcademySpecialistWings.build(realm, center);
            AcademyStudyPavilions.build(realm, center);
            data.academyLayoutVersion = 1;
            data.center = center; data.setDirty();
            return center.offset(0, 1, 2);
        }
        return null;
    }

    private static boolean clearVolume(ServerLevel level, BlockPos center) {
        for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) for (int dy = 0; dy <= 6; dy++) {
            BlockPos pos = center.offset(dx, dy, dz);
            if (!level.getWorldBorder().isWithinBounds(pos) || !level.getBlockState(pos).isAir()) return false;
        }
        return true;
    }
}
