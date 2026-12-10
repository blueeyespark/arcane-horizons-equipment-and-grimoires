package com.blueeyespark.schoolequipment.adversary;

import com.blueeyespark.schoolequipment.research.ResearchLedger;
import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Conservative promotion API. No attributes, drops, AI, or foreign progression are modified. */
public final class ArcaneAdversaryService {
   public static final String ENTITY_TAG="arcane_horizons_adversary";
   private ArcaneAdversaryService(){}
   public static boolean excluded(Mob mob){return mob.getTags().stream().map(s->s.toLowerCase(Locale.ROOT)).anyMatch(s->s.contains("spell_atlas")||s.contains("nemesis")||s.contains("rift")||s.contains("artificers_almanac")||s.contains("arcane_seal")||s.contains("no_scaling")||s.contains("no-scaling")||s.contains("noscaling"));}
   public static List<ArcaneAdversaryRecord> list(ServerLevel level){return ArcaneAdversarySavedData.get(level).records();}
   public static Optional<ArcaneAdversaryRecord> inspect(ServerLevel level,UUID id){return ArcaneAdversarySavedData.get(level).record(id);}
   public static Optional<ArcaneAdversaryRecord> nearest(ServerLevel level,net.minecraft.core.BlockPos position,double radius){double limit=Math.max(0,radius)*Math.max(0,radius);return list(level).stream().filter(r->r.status()==ArcaneAdversaryRecord.Status.ACTIVE&&r.dimension().equals(level.dimension().location())).filter(r->r.lastPosition().distSqr(position)<=limit).min(java.util.Comparator.comparingDouble(r->r.lastPosition().distSqr(position)));}
   public static boolean retire(ServerLevel level,UUID id,String reason){ArcaneAdversarySavedData data=ArcaneAdversarySavedData.get(level);ArcaneAdversaryRecord record=data.record(id).orElse(null);if(record==null||record.status()!=ArcaneAdversaryRecord.Status.ACTIVE)return false;record.finish(ArcaneAdversaryRecord.Status.LOST,record.lastPosition(),level.getGameTime());data.changed();return true;}
   /** Marks records whose entity is no longer loaded as lost only after a conservative age window. */
   public static int reconcile(ServerLevel level,long minimumAge){ArcaneAdversarySavedData data=ArcaneAdversarySavedData.get(level);int changed=0;for(ArcaneAdversaryRecord r:data.records()){if(r.status()!=ArcaneAdversaryRecord.Status.ACTIVE||!r.dimension().equals(level.dimension().location())||level.getGameTime()-r.updated()<Math.max(1200L,minimumAge))continue;if(level.getEntity(r.entityId())==null){r.finish(ArcaneAdversaryRecord.Status.LOST,r.lastPosition(),level.getGameTime());changed++;}}if(changed>0)data.changed();return changed;}
   public static Optional<ArcaneAdversaryRecord> promote(ServerLevel level,Mob mob,ResourceLocation school,String provider,String reason){
      if(!(mob instanceof Monster)||mob.isRemoved()||excluded(mob)||mob.getTags().contains(ENTITY_TAG)||school==null)return Optional.empty();
      ArcaneAdversarySavedData data=ArcaneAdversarySavedData.get(level);Optional<ArcaneAdversaryRecord> existing=data.byEntity(mob.getUUID());if(existing.isPresent())return existing;
      ResourceLocation type=BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());String safeProvider=provider==null||provider.isBlank()?school.getNamespace():provider;
      String schoolName=school.getPath().replace('_',' ');String name="Resonant "+mob.getName().getString();Adaptation adaptation=adaptation(school);boolean adapted=ArcaneHorizonsConfig.ADVERSARY_ADAPTATIONS.get();
      ArcaneAdversaryRecord record=new ArcaneAdversaryRecord(UUID.randomUUID(),mob.getUUID(),name,safeProvider,school,type,level.dimension().location(),
         List.of("resonates with "+schoolName,adapted?adaptation.trait():"school adaptation disabled by pack policy","retains native "+type+" behavior"),
         List.of("arcane signature observed",adapted?adaptation.clue():"no additional combat effect applied","promotion: "+(reason==null?"unspecified":reason)),
         List.of(adapted?adaptation.weakness():"only native weaknesses apply","ordinary crowd control and native weaknesses still apply"),level.getGameTime(),level.getGameTime(),mob.blockPosition(),ArcaneAdversaryRecord.Status.ACTIVE,Set.of());
      mob.addTag(ENTITY_TAG);mob.addTag("arcane_horizons_school_"+school.getNamespace()+"_"+school.getPath());mob.setPersistenceRequired();mob.setCustomName(Component.literal(name));mob.setCustomNameVisible(true);applyAdaptation(mob,adaptation);data.add(record);return Optional.of(record);
   }
   public static void participate(ServerLevel level,Mob mob,ServerPlayer player){ArcaneAdversarySavedData data=ArcaneAdversarySavedData.get(level);data.byEntity(mob.getUUID()).ifPresent(r->{if(r.participate(player.getUUID())){r.update(mob.blockPosition(),level.getGameTime());data.changed();ResearchLedger.record(player,ResearchLedger.Domain.WORLD_OBSERVATION,"adversary_observed",r.provider(),r.entityType().toString(),1,r.explanation());}});}
   public static void defeated(ServerLevel level,Mob mob,ServerPlayer killer){ArcaneAdversarySavedData data=ArcaneAdversarySavedData.get(level);data.byEntity(mob.getUUID()).ifPresent(r->{if(killer!=null)r.participate(killer.getUUID());r.finish(ArcaneAdversaryRecord.Status.DEFEATED,mob.blockPosition(),level.getGameTime());data.changed();for(UUID id:r.participants()){ServerPlayer p=level.getServer().getPlayerList().getPlayer(id);if(p!=null)ResearchLedger.record(p,ResearchLedger.Domain.WORLD_OBSERVATION,"adversary_defeated",r.provider(),r.entityType().toString(),1,r.explanation());}});}

   private static Adaptation adaptation(ResourceLocation school){
      String path=school.getPath().toLowerCase(Locale.ROOT);Adaptation result;
      if(path.contains("fire")||path.contains("blood")||path.contains("eldritch"))result=new Adaptation(MobEffects.DAMAGE_BOOST,"Forceful: Strength I","its blows carry an aggressive arcane flare","deny it close-range pressure");
      else if(path.contains("lightning")||path.contains("ender")||path.contains("air"))result=new Adaptation(MobEffects.MOVEMENT_SPEED,"Swift: Speed I","its signature repeatedly shifts position","control space and restrict movement");
      else if(path.contains("ice")||path.contains("holy")||path.contains("nature")||path.contains("earth"))result=new Adaptation(MobEffects.DAMAGE_RESISTANCE,"Warded: Resistance I","a stable ward surrounds its body","sustained pressure is safer than relying on one heavy strike");
      else result=new Adaptation(MobEffects.ABSORPTION,"Buffered: Absorption I","a temporary shell overlays its native defenses","break the visible buffer before committing scarce resources");
      return result;
   }

   private record Adaptation(MobEffect effect,String trait,String clue,String weakness){}

   private static void applyAdaptation(Mob mob,Adaptation adaptation){
      if(ArcaneHorizonsConfig.ADVERSARY_ADAPTATIONS.get())mob.addEffect(new MobEffectInstance(adaptation.effect(),20*60*60,0,false,true,true));
   }
}
