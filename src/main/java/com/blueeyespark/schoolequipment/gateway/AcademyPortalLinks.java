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
     * Every veil block in the same connected plane resolves to one stable
     * source key. Scan a bounded, loaded 11x15 vertical section to recognize
     * the same ritual doorway regardless of which block a player touches.
     */
    public static GateId identify(ServerLevel level, BlockPos touched) {
        if (!level.getBlockState(touched).is(GatewayRunestones.GATEWAY_VEIL.get()))
            return null;
        BlockPos root=touched;
        for(int dx=-5;dx<=5;dx++) for(int dy=-7;dy<=7;dy++) for(int dz=-5;dz<=5;dz++) {
            BlockPos p=touched.offset(dx,dy,dz);
            if(!level.hasChunkAt(p) || !level.getBlockState(p).is(GatewayRunestones.GATEWAY_VEIL.get()))
                continue;
            if(Math.abs(p.getX()-touched.getX())>5 || Math.abs(p.getZ()-touched.getZ())>5)
                continue;
            if(p.getY()<root.getY() || (p.getY()==root.getY() &&
                    (p.getX()<root.getX() || (p.getX()==root.getX() && p.getZ()<root.getZ()))))
                root=p;
        }
        return new GateId(level.dimension().location().toString()+"@"+root.asLong(),root);
    }

    public String assigned(String source) { return entranceChambers.get(source); }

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
