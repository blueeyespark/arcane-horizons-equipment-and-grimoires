package com.blueeyespark.schoolequipment.research;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import io.redspace.ironsspellbooks.api.registry.*;
import io.redspace.ironsspellbooks.damage.*;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** Positive spell damage is a proposal until its unambiguous actual health loss is confirmed. */
@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class BestiaryCombatEvents {
   public static final int MAX_PENDING=128;
   private static final class Pending{
      final ServerPlayer actor;final LivingEntity victim;final Entity direct;final LivingDamageEvent event;final UUID book;final ResourceLocation dimension,creature,school,spell;final long tick;final int revision;final float before,multiplier;boolean ambiguous;
      Pending(ServerPlayer actor,LivingDamageEvent event,UUID book,ResourceLocation creature,ResourceLocation school,ResourceLocation spell,int revision,float multiplier){this.actor=actor;this.event=event;victim=event.getEntity();direct=event.getSource().getDirectEntity();this.book=book;this.creature=creature;this.school=school;this.spell=spell;this.revision=revision;this.multiplier=multiplier;dimension=actor.level().dimension().location();tick=actor.level().getGameTime();before=victim.getHealth();}
   }
   private static final Map<MinecraftServer,List<Pending>> PENDING=new WeakHashMap<>();
   private BestiaryCombatEvents(){}
   private static boolean actorReady(ServerPlayer actor){return actor.isAlive()&&!actor.isSpectator();}
   private static boolean attributed(SpellDamageSource source,ServerPlayer actor){
      var direct=source.getDirectEntity();return direct==actor||direct instanceof Projectile projectile&&projectile.getOwner()==actor&&projectile.level()==actor.level()&&actor.serverLevel().getEntity(projectile.getUUID())==projectile;
   }
   private static boolean attributionRetained(Pending row,SpellDamageSource source){
      if(source.getDirectEntity()!=row.direct)return false;if(row.direct==row.actor)return true;
      if(!(row.direct instanceof Projectile projectile)||projectile.getOwner()!=row.actor||projectile.level()!=row.actor.level())return false;
      var live=row.actor.serverLevel().getEntity(projectile.getUUID());
      return live==projectile||live==null&&projectile.isRemoved()&&(projectile.getRemovalReason()==Entity.RemovalReason.DISCARDED||projectile.getRemovalReason()==Entity.RemovalReason.KILLED);
   }
   @SubscribeEvent(priority=EventPriority.LOWEST)public static void damage(LivingDamageEvent event){
      if(!(event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level))return;var rows=PENDING.get(level.getServer());boolean duplicate=false;
      if(rows!=null)for(var row:rows)if(row.victim==event.getEntity()){row.ambiguous=true;duplicate=true;}
      if(duplicate||event.isCanceled()||!Float.isFinite(event.getAmount())||event.getAmount()<=0)return;
      try{
         if(!(event.getSource() instanceof SpellDamageSource source)||!(source.getEntity() instanceof ServerPlayer actor)||!actorReady(actor)||actor.level()!=level||!attributed(source,actor))return;
         var victim=event.getEntity();if(!(victim instanceof Enemy)||victim instanceof com.blueeyespark.schoolequipment.research.training.TrainingDummy||!victim.isAlive()||victim.isAlliedTo(actor)||actor.isAlliedTo(victim)||level.getEntity(victim.getUUID())!=victim||!Float.isFinite(victim.getHealth())||victim.getHealth()<=0)return;
         var book=GrimoireLocator.findMaster(actor);if(book.isEmpty()||!GrimoireData.hasPersistentBookId(book.get()))return;
         var spell=source.spell();if(spell==null||SpellRegistry.getSpell(spell.getSpellResource())!=spell)return;var school=spell.getSchoolType();if(school==null||SchoolRegistry.REGISTRY.get().getValue(school.getId())!=school)return;
         var type=BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());var data=ObservedBestiary.get(level);long now=level.getGameTime();
         if(data.readOnly()||data.rows(actor.getUUID()).stream().noneMatch(entry->entry.entityType().equals(type)&&entry.specimens().stream().anyMatch(sample->sample.entityId().equals(victim.getUUID())&&sample.observedAt()<=now)))return;
         var evidence=BestiaryCombatEvidence.get(level);if(evidence.readOnly()||evidence.rows(actor.getUUID()).size()>=BestiaryCombatEvidence.MAX_RECORDS||evidence.contains(actor.getUUID(),victim.getUUID(),school.getId()))return;
         float multiplier=DamageSources.getResist(victim,school);if(!Float.isFinite(multiplier)||multiplier<0||Float.floatToIntBits(multiplier)!=Float.floatToIntBits(DamageSources.getResist(victim,school)))return;
         rows=PENDING.computeIfAbsent(level.getServer(),k->new ArrayList<>());if(rows.size()>=MAX_PENDING||rows.stream().filter(r->r.actor==actor).count()>=8)return;
         rows.add(new Pending(actor,event,GrimoireData.bookId(book.get()),type,school.getId(),spell.getSpellResource(),data.revision(actor.getUUID()),multiplier));
      }catch(RuntimeException|LinkageError unavailable){ /* Unsupported attribution never creates evidence. */ }
   }
   private static void confirm(Pending row){try{
      var actor=row.actor;var victim=row.victim;long now=actor.level().getGameTime();float health=victim.getHealth(),amount=row.event.getAmount();
      if(row.ambiguous||row.event.isCanceled()||!Float.isFinite(amount)||amount<=0||!Float.isFinite(health)||health<0||health>=row.before||!actorReady(actor)||actor.level()!=victim.level()||!row.dimension.equals(actor.level().dimension().location())||now<row.tick||now-row.tick>1||victim.isAlliedTo(actor)||actor.isAlliedTo(victim)||!BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).equals(row.creature))return;
      if(!(row.event.getSource() instanceof SpellDamageSource source)||source.getEntity()!=actor||!attributionRetained(row,source)||source.spell()==null||SpellRegistry.getSpell(row.spell)!=source.spell()||!source.spell().getSchoolType().getId().equals(row.school))return;
      if(GrimoireLocator.findMaster(actor,row.book).filter(b->GrimoireData.hasPersistentBookId(b)&&GrimoireData.bookId(b).equals(row.book)).isEmpty())return;
      var live=actor.serverLevel().getEntity(victim.getUUID());if(live!=victim&&(live!=null||victim.isAlive()||!victim.isRemoved()||victim.getRemovalReason()!=Entity.RemovalReason.KILLED))return;
      float loss=row.before-health,expected=Math.min(row.before,amount);if(Math.abs(loss-expected)>Math.max(.0001F,expected*.0001F))return;
      var data=ObservedBestiary.get(actor.serverLevel());if(data.readOnly()||data.revision(actor.getUUID())!=row.revision)return;
      BestiaryCombatEvidence.get(actor.serverLevel()).record(actor.getUUID(),new BestiaryCombatEvidence.Evidence(victim.getUUID(),row.creature,row.school,row.spell,row.tick,row.multiplier,amount,loss),data.rows(actor.getUUID()));
   }catch(RuntimeException|LinkageError unavailable){ /* Retain previous observations unchanged. */ }}
   @SubscribeEvent(priority=EventPriority.LOWEST)public static void tick(TickEvent.ServerTickEvent event){if(event.phase!=TickEvent.Phase.END)return;var rows=PENDING.remove(event.getServer());if(rows!=null)rows.forEach(BestiaryCombatEvents::confirm);}
   @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer actor){var rows=PENDING.get(actor.server);if(rows!=null){rows.removeIf(r->r.actor==actor);if(rows.isEmpty())PENDING.remove(actor.server);}}}
   @SubscribeEvent public static void stopped(ServerStoppedEvent event){PENDING.remove(event.getServer());}
}
