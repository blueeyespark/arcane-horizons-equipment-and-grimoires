package com.blueeyespark.schoolequipment.gateway;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * World-owned portal destinations, not per-player assignments. All users of
 * one physical source gate share a stable Forgotten Realm chamber.
 *
 * Existing player return tickets remain separate, so a trip does not alter
 * someone else's original home position.
 */
public final class AcademyPortalLinks extends SavedData {
    private static final String KEY = "arcane_horizons_academy_portal_links_v1";
    private static final int MAX = 2048;
    private final Map<String, String> entranceChambers = new LinkedHashMap<>();
    private final Map<String, BlockPos> discoveredOverworldExits = new LinkedHashMap<>();

    public record GateId(String source, BlockPos root) {}

    public static AcademyPortalLinks load(CompoundTag tag) {
        AcademyPortalLinks data = new AcademyPortalLinks();
        ListTag entries = tag.getList("entrances", 10);
        for (int i=0;i<entries.size() && i<MAX;i++) {
            CompoundTag entry=entries.getCompound(i);
            String source=entry.getString("source"),chamber=entry.getString("chamber");
            if(!source.isBlank() && AcademyGatewayWard.byId(chamber)!=null)
                data.entranceChambers.putIfAbsent(source,chamber);
        }
        ListTag exits=tag.getList("exits",10);
        for(int i=0;i<exits.size() && i<MAX;i++) {
            CompoundTag entry=exits.getCompound(i);
            if(entry.contains("feet",4) && !entry.getString("source").isBlank())
                data.discoveredOverworldExits.putIfAbsent(entry.getString("source"),
                        BlockPos.of(entry.getLong("feet")));
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag) {
        ListTag incoming=new ListTag();
        entranceChambers.forEach((source,chamber)->{
            CompoundTag e=new CompoundTag();
            e.putString("source",source);e.putString("chamber",chamber);
            incoming.add(e);
        });
        tag.put("entrances",incoming);
        ListTag exits=new ListTag();
        discoveredOverworldExits.forEach((source,feet)->{
            CompoundTag e=new CompoundTag();
            e.putString("source",source);e.putLong("feet",feet.asLong());
            exits.add(e);
        });
        tag.put("exits",exits);
        return tag;
    }
    public static AcademyPortalLinks get(ServerLevel realm) {
        return realm.getDataStorage().computeIfAbsent(AcademyPortalLinks::load,
                AcademyPortalLinks::new, KEY);
    }

    /**
     * Identify an individual connected veil component, not the player who
     * steps into it. Bounded BFS visits no more than 128 loaded portal blocks,
     * avoiding an expensive cubic scan on every portal-collision tick.
     */
    public static GateId identify(ServerLevel level, BlockPos touched) {
        if (!level.getBlockState(touched).is(GatewayRunestones.GATEWAY_VEIL.get()))
            return null;
        java.util.ArrayDeque<BlockPos> pending=new java.util.ArrayDeque<>();
        java.util.HashSet<BlockPos> seen=new java.util.HashSet<>();
        BlockPos root=touched;
        pending.add(touched);
        seen.add(touched);
        while(!pending.isEmpty() && seen.size()<=128) {
            BlockPos current=pending.removeFirst();
            if(current.getY()<root.getY() || (current.getY()==root.getY() &&
                    (current.getX()<root.getX() ||
                    (current.getX()==root.getX() && current.getZ()<root.getZ()))))
                root=current;
            for(Direction side: Direction.values()) {
                BlockPos next=current.relative(side);
                // Refuse to merge distant, artificially adjacent gateways
                // into one bound source ID.
                if(Math.abs(next.getX()-touched.getX())>12
                        || Math.abs(next.getY()-touched.getY())>12
                        || Math.abs(next.getZ()-touched.getZ())>12
                        || seen.contains(next) || !level.hasChunkAt(next)) continue;
                if(level.getBlockState(next).is(GatewayRunestones.GATEWAY_VEIL.get())) {
                    seen.add(next);
                    pending.addLast(next);
                }
            }
        }
        // Oversized/malformed connected veils cannot register a stable link.
        if(!pending.isEmpty()) return null;

        // A crafted convergence Gateway keeps its Mana Focus in the world
        // when the veil is reset. Prefer that durable block as the source
        // identity, so opening the same portal with a slightly different
        // veil shape does not accidentally reroll its destination.
        BlockPos stableSource=root;
        BlockPos focusCandidate=null;
        for(int dx=-5;dx<=5;dx++) for(int dz=-2;dz<=2;dz++)
            for(int dy=-2;dy<=1;dy++) {
                BlockPos p=root.offset(dx,dy,dz);
                if(!level.hasChunkAt(p) || !level.getBlockState(p).is(GatewayRunestones.MANA_FOCUS.get()))
                    continue;
                if(focusCandidate==null || p.distSqr(touched)<focusCandidate.distSqr(touched))
                    focusCandidate=p;
            }
        if(focusCandidate!=null) stableSource=focusCandidate;
        return new GateId(level.dimension().location().toString()+"@"+stableSource.asLong(),root);
    }

    public String assigned(String source) { return entranceChambers.get(source); }
    public boolean canAddEntrance() { return entranceChambers.size() < MAX; }

    /** Store only after a successful teleport. Existing source links never reroll. */
    public boolean assignIfAbsent(String source,String room) {
        if(source==null || source.isBlank() || AcademyGatewayWard.byId(room)==null) return false;
        if(entranceChambers.containsKey(source)) return true;
        if(entranceChambers.size()>=MAX) return false;
        entranceChambers.put(source,room);
        setDirty();
        return true;
    }

    public BlockPos exit(String source) { return discoveredOverworldExits.get(source); }
    public boolean canAddExit() { return discoveredOverworldExits.size() < MAX; }

    public boolean rememberExit(String source,BlockPos feet) {
        if(source==null || source.isBlank() || feet==null) return false;
        if(discoveredOverworldExits.containsKey(source)) return true;
        if(discoveredOverworldExits.size()>=MAX) return false;
        discoveredOverworldExits.put(source,feet.immutable());
        setDirty();
        return true;
    }

    public int entranceCount() { return entranceChambers.size(); }
    public int exitCount() { return discoveredOverworldExits.size(); }
}
