package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server-owned travel. Return tickets belong to individual players, never a shared portal. */
@Mod.EventBusSubscriber(modid = "school_equipment_complements")
public final class GatewayDimensionTravel {
    public static final ResourceKey<Level> FORGOTTEN_REALM = ResourceKey.create(
            Registries.DIMENSION, new ResourceLocation("school_equipment_complements", "forgotten_realm"));
    private static final String ROOT = "arcane_horizons_gateway_travel";
    private static final int COOLDOWN_TICKS = 100;

    private GatewayDimensionTravel() {}

    static CompoundTag travelData(ServerPlayer player) {
        CompoundTag persistent = player.getPersistentData();
        CompoundTag retained = persistent.getCompound(Player.PERSISTED_NBT_TAG);
        // Migrate return tickets from the 12.6-12.8 prototypes without discarding unrelated data.
        if (!retained.contains(ROOT, 10) && persistent.contains(ROOT, 10)) {
            retained.put(ROOT, persistent.getCompound(ROOT).copy());
            persistent.remove(ROOT);
        }
        persistent.put(Player.PERSISTED_NBT_TAG, retained);
        CompoundTag data = retained.getCompound(ROOT);
        retained.put(ROOT, data);
        return data;
    }

    /** Read-only diagnostics for a player's persistent academy chamber. */
    public static String assignedChamber(ServerPlayer player) {
        return travelData(player).getString("AssignedGatewayChamberId");
    }

    /** The last room actually visited, used by diagnostics only. */
    public static String lastChamber(ServerPlayer player) {
        return travelData(player).getString("LastGatewayChamberId");
    }

    @SubscribeEvent
    public static void clonePlayer(PlayerEvent.Clone event) {
        if (!(event.getOriginal() instanceof ServerPlayer original)
                || !(event.getEntity() instanceof ServerPlayer replacement)) return;
        CompoundTag data = travelData(original).copy();
        data.remove("cooldown");
        CompoundTag retained = replacement.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        retained.put(ROOT, data);
        replacement.getPersistentData().put(Player.PERSISTED_NBT_TAG, retained);
    }

    public static void onPortalCollision(ServerPlayer player, BlockPos touchedVeil) {
        if (!player.isAlive() || player.isPassenger() || player.isVehicle()) return;
        long now = player.server.overworld().getGameTime();
        CompoundTag data = travelData(player);
        long cooldown = data.getLong("cooldown");
        if (cooldown > now && cooldown <= now + COOLDOWN_TICKS) return;
        AcademyPortalLinks.GateId gate = AcademyPortalLinks.identify(player.serverLevel(), touchedVeil);
        if (gate == null) return;
        if (player.serverLevel().dimension().equals(FORGOTTEN_REALM)) {
            // Archive mode must never strand a player or invent new exit links.
            // An old valid portal returns them through the retained ticket.
            if (!com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig.legacyRealmEnabled()) {
                returnHome(player,data,now);
                return;
            }
            BlockPos origin = GatewayArrival.existingAcademyOrigin(player.serverLevel());
            if (origin != null && (Math.abs(touchedVeil.getX()-origin.getX()) > 22
                    || Math.abs(touchedVeil.getZ()-origin.getZ()) > 22)) {
                leaveViaDiscoveredPortal(player, data, gate, now);
            } else {
                returnHome(player, data, now);
            }
            return;
        }
        if (!com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig.legacyRealmEnabled()) {
            data.putLong("cooldown",now+COOLDOWN_TICKS);
            player.displayClientMessage(Component.literal("The Forgotten Realm is archived. This saved gateway is preserved but does not admit new travelers."),true);
            return;
        }
        ServerLevel realm = player.server.getLevel(FORGOTTEN_REALM);
        if (realm == null) {
            player.displayClientMessage(Component.literal("The Forgotten Realm is unavailable. Your gateway is preserved."), true);
            return;
        }
        // The *physical source Gateway* owns the destination. Two different
        // players entering the same gate must arrive at the SAME place.
        AcademyPortalLinks links = AcademyPortalLinks.get(realm);
        String assignedChamber = links.assigned(gate.source());
        // At a full registry, use the shared public court rather than
        // assigning different unsaved random destinations to the same gate.
        GatewayArrival.Arrival resolved = GatewayArrival.resolveForPlayer(
                realm, assignedChamber != null ? assignedChamber
                        : links.canAddEntrance() ? "" : "unmapped_gateway",
                player.getRandom());
        BlockPos arrival = resolved == null ? null : resolved.feet();
        if (arrival == null) {
            data.putLong("cooldown", now + COOLDOWN_TICKS);
            player.displayClientMessage(Component.literal("No safe realm arrival site is available. Please try again later."), true);
            return;
        }
        CompoundTag ticket = new CompoundTag();
        ticket.putString("dimension", player.serverLevel().dimension().location().toString());
        // Preserve both the exact departure coordinates AND the physical
        // source doorway. Shared source portals should lead the party back to
        // one stable landing, not to each person's pixel-level entry offset.
        ticket.putLong("sourcePortalRoot",gate.root().asLong());
        ticket.putDouble("x", player.getX()); ticket.putDouble("y", player.getY()); ticket.putDouble("z", player.getZ());
        ticket.putFloat("yaw", player.getYRot()); ticket.putFloat("pitch", player.getXRot());
        player.teleportTo(realm, arrival.getX() + .5, arrival.getY(), arrival.getZ() + .5, player.getYRot(), player.getXRot());
        if (player.serverLevel() != realm) return;
        // Persist the shared gate destination only AFTER a successful transfer.
        // Legacy player assignments remain saved but no longer determine travel.
        if (assignedChamber == null && resolved != null
                && resolved.proposedChamberId() != null && !resolved.fallback())
            links.assignIfAbsent(gate.source(), resolved.proposedChamberId());
        if (resolved != null && resolved.proposedChamberId() != null)
            data.putString("LastGatewayChamberId", resolved.proposedChamberId());
        data.put("return", ticket);
        data.putLong("cooldown", now + COOLDOWN_TICKS);
        player.fallDistance = 0;
        player.displayClientMessage(Component.literal(resolved != null && !resolved.fallback()
                ? "Welcome to the Academy of Convergence — linked Gateway Chamber: " + resolved.proposedChamberId()
                : "Welcome to the Academy public Gateway Hall. Your saved room assignment is unchanged."), false);
    }

    /**
     * Operator-only PLAYTEST shortcut. Unlike a raw /execute in ... tp, this
     * initializes the same persistent Academy builder as a real Gateway visit
     * and writes a normal per-player return ticket. Does not create a fake
     * source portal or a public permanent Gateway link.
     */
    public static boolean testingEnterAcademy(ServerPlayer player) {
        if (!com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig.legacyRealmEnabled()) return false;
        if (player.serverLevel().dimension().equals(FORGOTTEN_REALM)) return false;
        ServerLevel realm = player.server.getLevel(FORGOTTEN_REALM);
        if (realm == null) return false;
        BlockPos academyFeet = GatewayArrival.getOrCreate(realm);
        if (academyFeet == null || !safeFeet(realm, academyFeet)) return false;

        CompoundTag data = travelData(player);
        // Never overwrite an unresolved normal-travel return record.
        if (data.contains("return", 10) && !data.getCompound("return").isEmpty())
            return false;
        CompoundTag ticket = new CompoundTag();
        ticket.putString("dimension", player.serverLevel().dimension().location().toString());
        ticket.putDouble("x", player.getX());
        ticket.putDouble("y", player.getY());
        ticket.putDouble("z", player.getZ());
        ticket.putFloat("yaw", player.getYRot());
        ticket.putFloat("pitch", player.getXRot());

        player.teleportTo(realm, academyFeet.getX() + 0.5D,
                academyFeet.getY(), academyFeet.getZ() + 0.5D,
                player.getYRot(), player.getXRot());
        if (player.serverLevel() != realm) return false;
        data.put("return", ticket);
        data.putLong("cooldown", player.server.overworld().getGameTime() + COOLDOWN_TICKS);
        player.fallDistance = 0;
        return true;
    }

    /**
     * Emergency school-navigation feature, with no new blocks, items, or
     * dangerous last-second world generation. Useful when exploration leads
     * a player very far from the central portal.
     */
    public static boolean recallToAcademy(ServerPlayer player) {
        if (!player.serverLevel().dimension().equals(FORGOTTEN_REALM)) return false;
        BlockPos origin = GatewayArrival.existingAcademyOrigin(player.serverLevel());
        if (origin == null) return false;
        BlockPos safe = findSafe(player.serverLevel(),origin.offset(0,1,2));
        if (safe == null) return false;
        player.teleportTo(player.serverLevel(),safe.getX()+.5,safe.getY(),safe.getZ()+.5,
                player.getYRot(),player.getXRot());
        return true;
    }

    /** Operator-independent fallback to the player's own valid departure ticket. */
    public static void requestReturnHome(ServerPlayer player) {
        if (!player.serverLevel().dimension().equals(FORGOTTEN_REALM)) return;
        CompoundTag data = travelData(player);
        returnHome(player,data,player.server.overworld().getGameTime());
    }

    /**
     * Newly discovered academy portals lead to a stable overworld landing.
     * First use resolves a safe destination; subsequent users share it.
     * Never builds or replaces Overworld terrain to force an arrival.
     */
    private static void leaveViaDiscoveredPortal(ServerPlayer player, CompoundTag data,
                                                  AcademyPortalLinks.GateId gate, long now) {
        ServerLevel world=player.server.overworld();
        AcademyPortalLinks links=AcademyPortalLinks.get(player.serverLevel());
        BlockPos target=links.exit(gate.source());
        boolean newLink=target==null;
        if(newLink && !links.canAddExit()) {
            player.displayClientMessage(Component.literal(
                "This gateway network has reached its safe link limit. Use /arcane_horizons academy leave."),false);
            data.putLong("cooldown",now+COOLDOWN_TICKS);
            return;
        }
        BlockPos landing=null;
        if(target!=null) landing=findSafe(world,target);
        if(newLink) {
            int hash=gate.source().hashCode() & 0x7fffffff;
            int ox=384+(hash%9)*128;
            int oz=384+((hash/9)%9)*128;
            int[][] candidates={{ox,oz},{-ox,oz},{ox,-oz},{-ox,-oz}};
            for(int[] pair:candidates) {
                int surface=world.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        pair[0],pair[1]);
                if(surface<=world.getMinBuildHeight()+1 || surface>=world.getMaxBuildHeight()-3) continue;
                landing=findSafe(world,new BlockPos(pair[0],surface,pair[1]));
                if(landing!=null) break;
            }
        }
        if(landing==null) {
            player.displayClientMessage(Component.literal(
                "This forgotten exit has no safe Overworld landing. Use /arcane_horizons academy leave or recall."),false);
            data.putLong("cooldown",now+COOLDOWN_TICKS);
            return;
        }
        player.teleportTo(world,landing.getX()+.5,landing.getY(),landing.getZ()+.5,
                player.getYRot(),player.getXRot());
        if(player.serverLevel()!=world) return;
        if(newLink) links.rememberExit(gate.source(),landing);
        data.remove("return");
        data.putLong("cooldown",now+COOLDOWN_TICKS);
        player.fallDistance=0;
        player.displayClientMessage(Component.literal(
            "A forgotten academy passage brought you to the Overworld. This exit is linked to a stable location."),false);
    }

    private static void returnHome(ServerPlayer player, CompoundTag data, long now) {
        CompoundTag ticket = data.getCompound("return");
        ServerLevel target = null;
        ResourceLocation id = ResourceLocation.tryParse(ticket.getString("dimension"));
        if (id != null) target = player.server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
        // Old prototypes only recorded Overworld coordinates.
        if (target == null && !ticket.contains("dimension") && !ticket.isEmpty()) target = player.server.overworld();
        BlockPos landing = null;
        // Prefer the actual source gate (same landing for an entire party).
        // Fallback to the original personal ticket for legacy journeys and
        // broken/removed source gateways without changing anyone's data.
        if(target != null && target != player.serverLevel()
                && ticket.contains("sourcePortalRoot",4)) {
            BlockPos sourceGate=BlockPos.of(ticket.getLong("sourcePortalRoot"));
            // Broken gates must not route a traveler to an unrelated ledge
            // just because a nearby solid block happens to exist.
            // Source chunk may unload while the party explores for hours;
            // request the recorded chunk instead of incorrectly discarding
            // its stable physical portal location on return.
            if(target.getWorldBorder().isWithinBounds(sourceGate)
                    && sourceGate.getY()>=target.getMinBuildHeight()
                    && sourceGate.getY()<target.getMaxBuildHeight()
                    && target.getBlockState(sourceGate).is(GatewayRunestones.GATEWAY_VEIL.get()))
                landing = findSafe(target,sourceGate);
        }
        if (landing == null && target != null && target != player.serverLevel() && finiteCoordinates(ticket))
            landing = findSafe(target, BlockPos.containing(ticket.getDouble("x"), ticket.getDouble("y"), ticket.getDouble("z")));
        boolean fallback = landing == null;
        if (fallback) {
            target = player.server.overworld();
            landing = findSafe(target, target.getSharedSpawnPos());
        }
        if (landing == null) {
            data.putLong("cooldown", now + COOLDOWN_TICKS);
            player.displayClientMessage(Component.literal("Your return area and world spawn are blocked. Your return link is retained; clear a safe landing and retry."), false);
            return;
        }
        float yaw = Float.isFinite(ticket.getFloat("yaw")) ? ticket.getFloat("yaw") : 0;
        float pitch = Float.isFinite(ticket.getFloat("pitch")) ? ticket.getFloat("pitch") : 0;
        player.teleportTo(target, landing.getX() + .5, landing.getY(), landing.getZ() + .5, yaw, pitch);
        if (player.serverLevel() != target) return;
        data.remove("return"); data.putLong("cooldown", now + COOLDOWN_TICKS);
        player.fallDistance = 0;
        player.displayClientMessage(Component.literal(fallback
                ? "Your original return site is unavailable. Returned safely near world spawn."
                : "Returned from the Forgotten Realm."), false);
    }

    static boolean finiteCoordinates(CompoundTag ticket) {
        for (String key : new String[]{"x", "y", "z"})
            if (!ticket.contains(key, 99) || !Double.isFinite(ticket.getDouble(key))
                    || Math.abs(ticket.getDouble(key)) > 29_999_984) return false;
        return true;
    }

    /** Search only; never dig through builds to make a return landing. */
    static BlockPos findSafe(ServerLevel level, BlockPos preferred) {
        if (preferred.getY() < level.getMinBuildHeight() || preferred.getY() >= level.getMaxBuildHeight()) return null;
        for (int radius = 0; radius <= 8; radius++) {
            for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                for (int distance = 0; distance <= 8; distance++) {
                    BlockPos above = preferred.offset(dx, distance, dz);
                    if (safeFeet(level, above)) return above;
                    if (distance > 0) {
                        BlockPos below = preferred.offset(dx, -distance, dz);
                        if (safeFeet(level, below)) return below;
                    }
                }
            }
        }
        return null;
    }

    static boolean safeFeet(ServerLevel level, BlockPos feet) {
        if (feet.getY() <= level.getMinBuildHeight() || feet.getY() + 2 >= level.getMaxBuildHeight()
                || !level.getWorldBorder().isWithinBounds(feet)) return false;
        BlockState floor = level.getBlockState(feet.below());
        if (!floor.isFaceSturdy(level, feet.below(), Direction.UP) || hazardous(floor)) return false;
        for (int dy = 0; dy <= 1; dy++) {
            BlockState state = level.getBlockState(feet.above(dy));
            if (!state.getFluidState().isEmpty() || hazardous(state) || state.is(GatewayRunestones.GATEWAY_VEIL.get())) return false;
        }
        return level.noCollision(new AABB(feet.getX() + .2, feet.getY(), feet.getZ() + .2,
                feet.getX() + .8, feet.getY() + 1.8, feet.getZ() + .8));
    }

    private static boolean hazardous(BlockState state) {
        return state.is(Blocks.MAGMA_BLOCK) || state.is(Blocks.CACTUS) || state.is(Blocks.FIRE)
                || state.is(Blocks.SOUL_FIRE) || state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE)
                || state.is(Blocks.POWDER_SNOW) || state.is(Blocks.SWEET_BERRY_BUSH)
                || state.is(Blocks.WITHER_ROSE) || state.is(Blocks.NETHER_PORTAL) || state.is(Blocks.END_PORTAL);
    }
}
