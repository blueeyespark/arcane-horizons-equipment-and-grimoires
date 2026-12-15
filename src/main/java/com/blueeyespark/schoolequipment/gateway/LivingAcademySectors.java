package com.blueeyespark.schoolequipment.gateway;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * First testable Living Academy sector system. These are deliberately small,
 * author-controlled pieces, not the final worldgen/jigsaw implementation.
 *
 * Sectors generate on guarded exploration frontier triggers or operator requests.
 * Every build is preflighted against occupied space and saved before returning.
 * Player buildings and existing sector floors are never intentionally replaced.
 */
public final class LivingAcademySectors extends SavedData {
    private static final String DATA_KEY = "arcane_horizons_living_academy_sectors_v1";
    private static final int STEP = 32;
    private static final int RADIUS = 8;
    private static final int LIMIT = 48;
    private final java.util.LinkedHashSet<String> built = new java.util.LinkedHashSet<>();

    private static final String[] THEMES = {
        "Grand Library", "Cherry Courtyard", "Arcane Workshop", "Forgotten Crypt",
        "Nature Conservatory", "Fire Foundry", "Frozen Archive", "Storm Laboratory",
        "Radiant Cloister", "Crimson Research", "Evocation Atelier", "Astral Study",
        "Eldritch Vault"
    };

    private LivingAcademySectors() {}
    private static LivingAcademySectors load(CompoundTag tag) {
        LivingAcademySectors data = new LivingAcademySectors();
        ListTag list = tag.getList("Sectors", 8);
        for (int i = 0; i < list.size(); i++) data.built.add(list.getString(i));
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (String id : built) list.add(StringTag.valueOf(id));
        tag.put("Sectors", list);
        return tag;
    }
    public static LivingAcademySectors get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                LivingAcademySectors::load, LivingAcademySectors::new, DATA_KEY);
    }
    public int count() { return built.size(); }
    private static String id(int gx, int gz) { return gx + ":" + gz; }
    private static int[] unpack(String id) {
        String[] split = id.split(":");
        return new int[]{Integer.parseInt(split[0]), Integer.parseInt(split[1])};
    }
    private boolean connected(int x, int z) {
        if (Math.abs(x) + Math.abs(z) == 1) return true;
        return built.contains(id(x + 1,z)) || built.contains(id(x - 1,z))
                || built.contains(id(x,z + 1)) || built.contains(id(x,z - 1));
    }

    public record Result(boolean success, String message) {}

    /** Select the nearest buildable neighboring grid sector (BFS near core). */
    public Result expand(ServerLevel level, BlockPos academyOrigin) {
        if (built.size() >= LIMIT) return new Result(false, "Academy playtest sector limit reached (" + LIMIT + ").");
        java.util.LinkedHashSet<String> candidates = new java.util.LinkedHashSet<>();
        for (int[] neighbor : new int[][]{{-1,0},{0,1},{1,0},{0,-1}})
            candidates.add(id(neighbor[0],neighbor[1]));
        for (String name : built) {
            int[] p = unpack(name);
            for (int[] d : new int[][]{{-1,0},{0,1},{1,0},{0,-1}}) candidates.add(id(p[0]+d[0],p[1]+d[1]));
        }
        List<String> sorted = new ArrayList<>(candidates);
        sorted.sort(java.util.Comparator.comparingInt((String name) -> {
            int[] p = unpack(name);
            return Math.abs(p[0])+Math.abs(p[1]);
        }).thenComparing(s -> s));
        for (String target : sorted) {
            int[] p = unpack(target);
            if (p[0] == 0 && p[1] == 0 || built.contains(target) || !connected(p[0],p[1])) continue;
            Result result = build(level, academyOrigin, p[0], p[1]);
            if (result.success()) return result;
        }
        return new Result(false, "No safe empty academy sector is available nearby. No blocks were changed.");
    }

    /**
     * Controlled exploration hook. A new neighboring sector is assembled only
     * when a player approaches a corridor frontier on the correct floor.
     */
    public Result expandNear(ServerLevel level, BlockPos academyOrigin, BlockPos feet) {
        if (built.size() >= LIMIT) return new Result(false, "Academy playtest has reached its sector cap.");
        int relX=feet.getX()-academyOrigin.getX();
        int relZ=feet.getZ()-academyOrigin.getZ();
        if (Math.abs(feet.getY()-(academyOrigin.getY()+1)) > 2) return new Result(false,"Not on the main academy floor.");
        int gx=Math.round((float)relX / STEP),gz=Math.round((float)relZ / STEP);
        if (gx==0 && gz==0) {
            if(Math.abs(relZ)<=2 && Math.abs(relX)>=12) return build(level,academyOrigin,relX>0?1:-1,0);
            if(Math.abs(relX)<=2 && Math.abs(relZ)>=12) return build(level,academyOrigin,0,relZ>0?1:-1);
            return new Result(false,"Not near an academy expansion frontier.");
        }
        if(!built.contains(id(gx,gz))) return new Result(false,"Sector not yet constructed.");
        int dx=relX-gx*STEP,dz=relZ-gz*STEP;
        if(Math.abs(dz)<=2 && Math.abs(dx)>=5) return build(level,academyOrigin,gx+(dx>0?1:-1),gz);
        if(Math.abs(dx)<=2 && Math.abs(dz)>=5) return build(level,academyOrigin,gx,gz+(dz>0?1:-1));
        return new Result(false,"Not near a sector corridor frontier.");
    }

    /** An operator can target one vacant grid cell for test layout control. */
    public Result build(ServerLevel level, BlockPos anchor, int gx, int gz) {
        if (gx == 0 && gz == 0) return new Result(false,"The permanent Gateway Ward cannot be overwritten.");
        if (Math.abs(gx) > 64 || Math.abs(gz) > 64) return new Result(false, "Outside test sector grid.");
        if (built.size() >= LIMIT) return new Result(false, "Academy playtest sector limit reached.");
        String key = id(gx,gz);
        if (built.contains(key)) return new Result(false,"Sector " + key + " was already constructed.");
        if (!connected(gx,gz)) return new Result(false,"Sector must connect to the existing academy.");
        BlockPos center = anchor.offset(gx * STEP, 0, gz * STEP);
        int chosen = Math.floorMod((int)(level.getSeed() ^ (gx * 8749L) ^ (gz * 2411L)), THEMES.length);
        // Preserve the authored first tour, then guarantee outdoor spaces
        // on a regular cadence. A saved sector never changes its theme.
        if (built.size() < THEMES.length) chosen = built.size();
        else if (built.size() % 5 == 0) chosen = 1;
        else if (built.size() % 7 == 0) chosen = 4;
        if (!emptySite(level, center)) return new Result(false,"The target site is occupied or unsafe; no changes made.");
        int[] parent = parent(gx,gz);
        if (parent == null || !clearConnector(level, anchor, gx, gz, parent)) return new Result(false, "The joining corridor is blocked; no changes made.");

        // The new room, floors, walls, roof and connecting bridge are committed
        // only after ALL placement footprints have passed preflight.
        construct(level, center, chosen);
        buildConnector(level, anchor, gx, gz, parent);
        built.add(key);
        setDirty();
        return new Result(true, "Generated " + THEMES[chosen] + " at academy grid (" + gx + "," + gz + "). Connected to the shared school.");
    }

    private int[] parent(int gx, int gz) {
        if (Math.abs(gx) + Math.abs(gz) == 1) return new int[]{0,0};
        for (int[] d : new int[][]{{-1,0},{0,-1},{1,0},{0,1}}) {
            int x=gx+d[0], z=gz+d[1];
            if (built.contains(id(x,z))) return new int[]{x,z};
        }
        return null;
    }

    private static boolean emptySite(ServerLevel level, BlockPos center) {
        if (center.getY() < level.getMinBuildHeight()+4 || center.getY()+9 >= level.getMaxBuildHeight()) return false;
        for (int x=-RADIUS; x<=RADIUS; x++) for(int z=-RADIUS;z<=RADIUS;z++)
            for(int y=0;y<=8;y++) {
                BlockPos pos=center.offset(x,y,z);
                if (!level.getWorldBorder().isWithinBounds(pos)
                        || !level.getBlockState(pos).isAir()) return false;
            }
        return true;
    }

    private static boolean clearConnector(ServerLevel level, BlockPos anchor,
                                          int gx,int gz,int[] parent) {
        int dx=gx-parent[0], dz=gz-parent[1];
        BlockPos from=anchor.offset(parent[0]*STEP,0,parent[1]*STEP);
        // Both endpoints are occupied by floor/door of already generated
        // structures, so check ONLY the undeveloped walkway gap.
        int start=(parent[0]==0 && parent[1]==0)?17:9;
        int end=STEP-9;
        for(int step=start;step<=end;step++)
            for(int cross=-2;cross<=2;cross++)
                for(int y=0;y<=3;y++) {
                    BlockPos p=from.offset(dx*step+(-dz)*cross,y,dz*step+dx*cross);
                    boolean expectedGatewaySafetyFence =
                            parent[0]==0 && parent[1]==0 && step==17
                            && Math.abs(cross)<=1 && y==1
                            && level.getBlockState(p).is(Blocks.STONE_BRICK_WALL);
                    if (!level.getWorldBorder().isWithinBounds(p)
                            || (!level.getBlockState(p).isAir() && !expectedGatewaySafetyFence))
                        return false;
                }
        // If a player altered a parent room's sealed wall, never overwrite it.
        if(parent[0]!=0 || parent[1]!=0) {
            BlockPos door=from.offset(dx*RADIUS,0,dz*RADIUS);
            for(int side=-1;side<=1;side++) for(int y=1;y<=3;y++) {
                BlockState state=level.getBlockState(door.offset((-dz)*side,y,dx*side));
                if(!state.is(Blocks.STONE_BRICKS) && !state.is(Blocks.PURPLE_STAINED_GLASS))
                    return false;
            }
        }
        return true;
    }

    private static void buildConnector(ServerLevel level,BlockPos anchor,
                                       int gx,int gz,int[] parent) {
        int dx=gx-parent[0],dz=gz-parent[1];
        BlockPos from=anchor.offset(parent[0]*STEP,0,parent[1]*STEP);
        int start=(parent[0]==0 && parent[1]==0)?17:9;
        for(int step=start;step<=STEP-9;step++)
            for(int cross=-2;cross<=2;cross++) {
                BlockPos p=from.offset(dx*step+(-dz)*cross,0,dz*step+dx*cross);
                level.setBlock(p, Blocks.POLISHED_DEEPSLATE.defaultBlockState(),3);
                if(Math.abs(cross)==2)
                    level.setBlock(p.above(),Blocks.STONE_BRICK_WALL.defaultBlockState(),3);
                // The original safety fence at x/z = 17 is opened only
                // once its corresponding walkway has been constructed.
                if(parent[0]==0 && parent[1]==0 && step==17 && Math.abs(cross)<=1)
                    level.setBlock(p.above(),Blocks.AIR.defaultBlockState(),3);
            }
        // Add door openings at the corridor's new destination and parent.
        BlockPos destination=anchor.offset(gx*STEP,0,gz*STEP);
        BlockPos door=destination.offset(-dx*RADIUS,0,-dz*RADIUS);
        for(int side=-1;side<=1;side++)for(int y=1;y<=3;y++)
            level.setBlock(door.offset((-dz)*side,y,dx*side),Blocks.AIR.defaultBlockState(),3);
        // A parent sector's connecting wall is currently solid; unseal its
        // matching doorway only after its neighbor successfully generates.
        if(parent[0]!=0 || parent[1]!=0) {
            BlockPos pDoor=from.offset(dx*RADIUS,0,dz*RADIUS);
            for(int side=-1;side<=1;side++) for(int y=1;y<=3;y++)
                level.setBlock(pDoor.offset((-dz)*side,y,dx*side),Blocks.AIR.defaultBlockState(),3);
        }
    }

    private static void construct(ServerLevel level,BlockPos center,int theme) {
        BlockState wall=Blocks.STONE_BRICKS.defaultBlockState();
        BlockState floor=Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState edge=Blocks.CHISELED_DEEPSLATE.defaultBlockState();
        boolean garden=theme==1 || theme==4;
        for(int x=-RADIUS;x<=RADIUS;x++)for(int z=-RADIUS;z<=RADIUS;z++) {
            boolean boundary=Math.abs(x)==RADIUS || Math.abs(z)==RADIUS;
            BlockPos pos=center.offset(x,0,z);
            BlockState tile=(x==0 || z==0)?edge:floor;
            if(garden && Math.abs(x)>2 && Math.abs(z)>2) tile=Blocks.MOSS_BLOCK.defaultBlockState();
            level.setBlock(pos,tile,3);
            for(int y=1;y<=6;y++) {
                if(boundary) {
                    level.setBlock(pos.above(y),y==3 && (x%4==0 || z%4==0)
                        ? Blocks.PURPLE_STAINED_GLASS.defaultBlockState() : wall,3);
                } else if(!garden && y==6) {
                    level.setBlock(pos.above(y),Blocks.DEEPSLATE_TILES.defaultBlockState(),3);
                }
            }
            if(!garden && boundary) level.setBlock(pos.above(7),Blocks.DEEPSLATE_TILES.defaultBlockState(),3);
        }
        for(int x : new int[]{-6,6})for(int z : new int[]{-6,6}) {
            BlockPos p=center.offset(x,1,z);
            level.setBlock(p,Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),3);
            level.setBlock(p.above(),Blocks.SEA_LANTERN.defaultBlockState(),3);
        }
        if(garden) {
            // Real outdoor spaces interspersed between enclosed school modules.
            // The blossom is a small authored tree, with abundant safe paths.
            for(int z=-3;z<=3;z+=2)for(int x=-3;x<=3;x+=2) {
                if(x==0 || z==0) continue;
                level.setBlock(center.offset(x,1,z),Blocks.FLOWERING_AZALEA.defaultBlockState(),3);
            }
            level.setBlock(center.offset(-5,1,-5),Blocks.CHERRY_LOG.defaultBlockState(),3);
            level.setBlock(center.offset(-5,2,-5),Blocks.CHERRY_LOG.defaultBlockState(),3);
            level.setBlock(center.offset(-5,3,-5),Blocks.CHERRY_LEAVES.defaultBlockState(),3);
            level.setBlock(center.offset(-4,3,-5),Blocks.CHERRY_LEAVES.defaultBlockState(),3);
            level.setBlock(center.offset(-5,3,-4),Blocks.CHERRY_LEAVES.defaultBlockState(),3);
            level.setBlock(center.offset(5,1,5),Blocks.COMPOSTER.defaultBlockState(),3);
            level.setBlock(center.offset(4,1,5),Blocks.BARREL.defaultBlockState(),3);
            // The cherry court has four small planted beds around an open
            // central crossing, making it a usable outdoor stop rather than
            // a roofless copy of an ordinary classroom.
            for (int x : new int[]{-6,6}) {
                for (int z : new int[]{-3,0,3}) {
                    level.setBlock(center.offset(x,0,z),
                            Blocks.ROOTED_DIRT.defaultBlockState(),3);
                    level.setBlock(center.offset(x,1,z),
                            Blocks.FLOWERING_AZALEA.defaultBlockState(),3);
                }
            }
            // A modest water feature in a garden corner; no unsafe water
            // crossing is required to reach any of the four exits.
            if(theme==1) {
                for(int x=3;x<=5;x++)for(int z=-5;z<=-3;z++)
                    level.setBlock(center.offset(x,0,z),
                        Blocks.STONE_BRICKS.defaultBlockState(),3);
                level.setBlock(center.offset(4,0,-4),
                    Blocks.WATER.defaultBlockState(),3);
                for(int x : new int[]{3,5})for(int z : new int[]{-5,-3})
                    level.setBlock(center.offset(x,1,z),
                        Blocks.MOSS_CARPET.defaultBlockState(),3);
            }
        } else {
            // Starter modules contain usable facilities, not empty boxes.
            switch(theme) {
                case 0 -> {
                    for(int z=-6;z<=6;z+=2) {
                        level.setBlock(center.offset(-6,1,z),Blocks.BOOKSHELF.defaultBlockState(),3);
                        level.setBlock(center.offset(6,1,z),Blocks.BOOKSHELF.defaultBlockState(),3);
                    }
                    level.setBlock(center.offset(0,1,-4),Blocks.ENCHANTING_TABLE.defaultBlockState(),3);
                    level.setBlock(center.offset(2,1,-4),Blocks.LECTERN.defaultBlockState(),3);
                }
                case 2 -> {
                    level.setBlock(center.offset(-5,1,-4),Blocks.SMITHING_TABLE.defaultBlockState(),3);
                    level.setBlock(center.offset(-3,1,-4),Blocks.ANVIL.defaultBlockState(),3);
                    level.setBlock(center.offset(3,1,-4),Blocks.BLAST_FURNACE.defaultBlockState(),3);
                    level.setBlock(center.offset(5,1,-4),Blocks.BREWING_STAND.defaultBlockState(),3);
                }
                case 3 -> {
                    for(int z=-5;z<=5;z+=2)
                        level.setBlock(center.offset(-5,1,z),Blocks.COBWEB.defaultBlockState(),3);
                    level.setBlock(center.offset(4,1,-4),Blocks.CHEST.defaultBlockState(),3);
                    level.setBlock(center.offset(-3,1,-3),Blocks.CHISELED_DEEPSLATE.defaultBlockState(),3);
                    // The first discoverable distant return portal. It
                    // routes to its OWN remembered Overworld landing rather
                    // than teleporting everybody to their entry coordinates.
                    // Kept away from all four corridor approach lanes.
                    for(int y=1;y<=2;y++)
                        level.setBlock(center.offset(5,y,0),
                                GatewayRunestones.GATEWAY_VEIL.get().defaultBlockState(),3);
                    level.setBlock(center.offset(5,3,0),Blocks.CHISELED_DEEPSLATE.defaultBlockState(),3);
                    level.setBlock(center.offset(4,1,-1),Blocks.SOUL_LANTERN.defaultBlockState(),3);
                }
                case 5 -> {
                    level.setBlock(center.offset(-4,1,-4),Blocks.MAGMA_BLOCK.defaultBlockState(),3);
                    level.setBlock(center.offset(4,1,-4),Blocks.SMITHING_TABLE.defaultBlockState(),3);
                }
                case 6 -> level.setBlock(center.offset(-4,1,-4),Blocks.PACKED_ICE.defaultBlockState(),3);
                case 7 -> level.setBlock(center.offset(-4,1,-4),Blocks.LIGHTNING_ROD.defaultBlockState(),3);
                case 8 -> level.setBlock(center.offset(-4,1,-4),Blocks.GLOWSTONE.defaultBlockState(),3);
                case 9 -> level.setBlock(center.offset(-4,1,-4),Blocks.RED_STAINED_GLASS.defaultBlockState(),3);
                case 10 -> level.setBlock(center.offset(-4,1,-4),Blocks.CRAFTING_TABLE.defaultBlockState(),3);
                case 11 -> level.setBlock(center.offset(-4,1,-4),Blocks.END_STONE_BRICKS.defaultBlockState(),3);
                case 12 -> level.setBlock(center.offset(-4,1,-4),Blocks.SCULK.defaultBlockState(),3);
                default -> { }
            }
        }
    }
}
