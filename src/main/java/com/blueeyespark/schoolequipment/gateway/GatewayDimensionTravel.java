package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.nbt.CompoundTag;

/** First Forgotten Realm travel prototype; portal entry is real, terrain is temporary. */
public final class GatewayDimensionTravel {
  public static final ResourceKey<Level> FORGOTTEN_REALM=ResourceKey.create(
    Registries.DIMENSION,new ResourceLocation(ArcaneHorizons.MODID,"forgotten_realm"));
  private static final String ROOT="arcane_horizons_gateway_travel";
  private static final String RETURN="return";
  private static final String COOLDOWN="cooldown";
  private GatewayDimensionTravel(){}

  public static void onPortalCollision(ServerPlayer player) {
    if(player.isPassenger() || player.isSleeping() || !player.isAlive())return;
    long time=player.getServer().overworld().getGameTime();
    CompoundTag persistent=player.getPersistentData();
    CompoundTag info=persistent.getCompound(ROOT);
    if(info.getLong(COOLDOWN)>time)return;
    ServerLevel current=player.serverLevel();
    if(current.dimension().equals(FORGOTTEN_REALM)) {
      ServerLevel target=player.getServer().getLevel(Level.OVERWORLD);
      if(target==null)return;
      double x=info.contains(RETURN,10)?info.getCompound(RETURN).getDouble("x"):target.getSharedSpawnPos().getX()+.5;
      double y=info.contains(RETURN,10)?info.getCompound(RETURN).getDouble("y"):target.getSharedSpawnPos().getY()+1;
      double z=info.contains(RETURN,10)?info.getCompound(RETURN).getDouble("z"):target.getSharedSpawnPos().getZ()+.5;
      info.remove(RETURN);
      info.putLong(COOLDOWN,time+100);
      persistent.put(ROOT,info);
      player.teleportTo(target,x,y,z,player.getYRot(),player.getXRot());
      player.displayClientMessage(Component.literal("Returned from the Forgotten Realm."),true);
      return;
    }
    ServerLevel realm=player.getServer().getLevel(FORGOTTEN_REALM);
    if(realm==null) {
      player.displayClientMessage(Component.literal("The Forgotten Realm is not installed in this world."),false);
      return;
    }
    CompoundTag returning=new CompoundTag();
    returning.putDouble("x",player.getX());
    returning.putDouble("y",player.getY());
    returning.putDouble("z",player.getZ());
    info.put(RETURN,returning);
    info.putLong(COOLDOWN,time+100);
    persistent.put(ROOT,info);
    // A dedicated arrival platform avoids unsafe terrain/void spawns.
    int ground=realm.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,0,0);
    int floor=Math.max(ground+4,90);
    BlockPos center=new BlockPos(0,floor,0);
    for(int dx=-3;dx<=3;dx++)for(int dz=-3;dz<=3;dz++) {
      realm.setBlock(center.offset(dx,0,dz),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),3);
    }
    // One stable walk-through return gateway, no teleport-to-unknown-destination.
    for(int dx=-1;dx<=1;dx++)for(int dy=1;dy<=3;dy++) {
      realm.setBlock(center.offset(dx,dy,0),
        GatewayRunestones.GATEWAY_VEIL.get().defaultBlockState(),3);
    }
    for(int dy=1;dy<=4;dy++)for(int dx=-2;dx<=2;dx++) {
      if(Math.abs(dx)==2 || dy==4)
        realm.setBlock(center.offset(dx,dy,0),Blocks.CHISELED_DEEPSLATE.defaultBlockState(),3);
    }
    player.teleportTo(realm,center.getX()+.5,center.getY()+1,center.getZ()+2.5,
      player.getYRot(),player.getXRot());
    player.displayClientMessage(Component.literal(
      "Forgotten Realm prototype: terrain is temporary. Walk through the nearby portal to return."),false);
  }
}
