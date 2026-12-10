package com.blueeyespark.schoolequipment.research;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.*;

/** Live server aim is the only study target. No damage, attributes, inventory or progression is changed. */
public final class BestiaryStudyService {
   public static final double RANGE=6D;
   public static final int MAX_CANDIDATES=128;
   private BestiaryStudyService(){}
   private static ObservedBestiary.Result reject(String message){return new ObservedBestiary.Result(false,false,message);}
   private static boolean eligible(LivingEntity entity){return !(entity instanceof Player)&&!(entity instanceof com.blueeyespark.schoolequipment.research.training.TrainingDummy)&&entity.isAlive()&&!entity.isSpectator()&&entity.isPickable();}
   /** Select only loaded entities in the short clipped ray corridor; crowded scans fail rather than omit an unknown nearer target. */
   public static LivingEntity aimedTarget(ServerPlayer actor){
      if(!actor.isAlive()||actor.isSpectator())return null;
      Vec3 start=actor.getEyePosition(),end=start.add(actor.getViewVector(1F).scale(RANGE));
      if(!actor.level().hasChunksAt(net.minecraft.core.BlockPos.containing(start),net.minecraft.core.BlockPos.containing(end)))return null;
      var block=actor.level().clip(new ClipContext(start,end,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,actor));
      if(block.getType()!=HitResult.Type.MISS)end=block.getLocation();
      List<LivingEntity> candidates=new ArrayList<>();
      actor.level().getEntities(EntityTypeTest.forClass(LivingEntity.class),new AABB(start,end).inflate(1D),BestiaryStudyService::eligible,candidates,MAX_CANDIDATES+1);
      if(candidates.size()>MAX_CANDIDATES)return null;
      LivingEntity selected=null;double closest=start.distanceToSqr(end)+1.0E-7D;
      for(var entity:candidates){
         var bounds=entity.getBoundingBox().inflate(entity.getPickRadius());
         var hit=bounds.contains(start)?Optional.of(start):bounds.clip(start,end);
         if(hit.isEmpty())continue;double distance=start.distanceToSqr(hit.get());
         if(distance<closest||distance==closest&&selected!=null&&entity.getUUID().compareTo(selected.getUUID())<0){closest=distance;selected=entity;}
      }return selected;
   }
   public static ObservedBestiary.Result study(ServerPlayer actor,ObservedBestiary data){
      if(!actor.isAlive()||actor.isSpectator())return reject("Study requires a living, non-spectator player.");
      try{
         var target=aimedTarget(actor);
         return target==null?reject("Aim at a visible living creature within six blocks, then STUDY. Crowded or blocked views are not sampled."):studyTarget(actor,data,target);
      }catch(RuntimeException|LinkageError provider){return reject("This creature's native traits could not be safely read. No specimen was saved.");}
   }
   private static ObservedBestiary.MobKind kind(MobType type){
      if(type==MobType.UNDEFINED)return ObservedBestiary.MobKind.UNDEFINED;
      if(type==MobType.UNDEAD)return ObservedBestiary.MobKind.UNDEAD;
      if(type==MobType.ARTHROPOD)return ObservedBestiary.MobKind.ARTHROPOD;
      if(type==MobType.ILLAGER)return ObservedBestiary.MobKind.ILLAGER;
      if(type==MobType.WATER)return ObservedBestiary.MobKind.WATER;
      return ObservedBestiary.MobKind.OTHER;
   }
   /** Trusted test/server helper; packets never accept a target identity. The normal entry point selects live aim first. */
   public static ObservedBestiary.Result studyTarget(ServerPlayer actor,ObservedBestiary data,LivingEntity target){
      if(!actor.isAlive()||actor.isSpectator())return reject("Study requires a living, non-spectator player.");
      try{
         if(target==null||target.level()!=actor.level()||!eligible(target)
               ||target.getBoundingBox().distanceToSqr(actor.getEyePosition())>RANGE*RANGE||!actor.hasLineOfSight(target))
            return reject("Study only a visible living creature within six blocks. Players cannot be sampled.");
         var type=BuiltInRegistries.ENTITY_TYPE.getKey(target.getType());
         if(type==null||BuiltInRegistries.ENTITY_TYPE.get(type)!=target.getType())return reject("This creature type has no supported registry identity. No specimen was saved.");
         var specimen=new ObservedBestiary.Specimen(target.getUUID(),actor.level().getGameTime(),target.fireImmune(),kind(target.getMobType()),target.getMaxHealth(),target.getArmorValue(),NativeDefenseReadings.capture(target));
         return data.study(actor.getUUID(),type,specimen);
      }catch(RuntimeException|LinkageError provider){return reject("This creature's native traits could not be safely read. No specimen was saved.");}
   }
}
