package com.blueeyespark.schoolequipment.adversary;

import com.blueeyespark.schoolequipment.research.FieldResearchService;
import com.blueeyespark.schoolequipment.research.ResearchObjectiveType;
import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

/** Lifecycle hooks promote only vanilla hostile mobs inside our active defense observations. */
public final class ArcaneAdversaryEvents {
   private ArcaneAdversaryEvents(){}
   public static void joined(EntityJoinLevelEvent event){if(!(event.getLevel() instanceof ServerLevel level)||!(event.getEntity() instanceof Mob mob)||!"minecraft".equals(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace()))return;
      int radius=ArcaneHorizonsConfig.ADVERSARY_DEFENSE_RADIUS.get();int divisor=ArcaneHorizonsConfig.ADVERSARY_SPAWN_DIVISOR.get();
      FieldResearchService.active(level).stream().filter(s->s.objective()==ResearchObjectiveType.DEFEND&&s.dimension().equals(level.dimension().location())).filter(s->s.position().distSqr(mob.blockPosition())<=(double)radius*radius).min(java.util.Comparator.comparingDouble(s->s.position().distSqr(mob.blockPosition()))).filter(s->Math.floorMod(mob.getUUID().hashCode(),divisor)==0).ifPresent(s->ArcaneAdversaryService.promote(level,mob,s.school(),s.school().getNamespace(),"active field-defense observation"));}
   public static void damaged(LivingDamageEvent event){if(!(event.getEntity() instanceof Mob mob)||!(mob.level() instanceof ServerLevel level)||!(event.getSource().getEntity() instanceof ServerPlayer player)||!mob.getTags().contains(ArcaneAdversaryService.ENTITY_TAG))return;ArcaneAdversaryService.participate(level,mob,player);}
   public static void died(LivingDeathEvent event){if(!(event.getEntity() instanceof Mob mob)||!(mob.level() instanceof ServerLevel level)||!mob.getTags().contains(ArcaneAdversaryService.ENTITY_TAG))return;ServerPlayer killer=event.getSource().getEntity() instanceof ServerPlayer p?p:null;ArcaneAdversaryService.defeated(level,mob,killer);}
}
