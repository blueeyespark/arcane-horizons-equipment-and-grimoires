package com.blueeyespark.schoolequipment.research;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import io.redspace.ironsspellbooks.api.events.SpellHealEvent;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** Read-only native outcome hooks; enrollment and durable completion never modify native progress. */
@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class SupportLessonEvents {
   public static final ResourceLocation OAKSKIN=ResourceLocation.tryParse("irons_spellbooks:oakskin");
   public static final int MAX_PENDING=128;
   private record Owner(ServerPlayer actor,UUID book,ResourceLocation dimension,long enrolled,long tick){}
   private record Heal(Owner owner,TrainingSupportMeasurements.State sampler){}
   private record Cast(Owner owner,MobEffectInstance before){}
   private record Seal(Owner owner,MobEffectInstance effect,long expires){}
   private record Reduction(Seal seal,LivingEvent event,LivingEntity attacker,float before,long tick){}
   private static final class Defense{
      final Reduction reduction;final float after;LivingDamageEvent damage;float health;boolean ambiguous;
      Defense(Reduction reduction,float after){this.reduction=reduction;this.after=after;}
   }
   private static final class State{
      final Map<ServerPlayer,Heal> healing=new HashMap<>();final Map<ServerPlayer,Cast> casts=new HashMap<>();final Map<ServerPlayer,Seal> seals=new HashMap<>();
      final Map<LivingEvent,Reduction> reductions=new IdentityHashMap<>();final List<Defense> defense=new ArrayList<>();
   }
   private static final Map<MinecraftServer,State> STATES=new WeakHashMap<>();
   private SupportLessonEvents(){}
   private static Owner owner(ServerPlayer actor,SupportLessons.Kind kind){
      if(!actor.isAlive()||actor.isSpectator())return null;
      var book=GrimoireLocator.findMaster(actor);if(book.isEmpty()||!GrimoireData.hasPersistentBookId(book.get()))return null;
      var view=SupportLessons.get(actor.serverLevel(),kind).view(actor.getUUID());long now=actor.level().getGameTime();
      return view.phase()!=SupportLessons.Phase.ACTIVE||now<view.acceptedAt()?null:new Owner(actor,GrimoireData.bookId(book.get()),actor.level().dimension().location(),view.acceptedAt(),now);
   }
   private static boolean ready(Owner row,SupportLessons.Kind kind){
      var p=row.actor;if(!p.isAlive()||p.isSpectator()||!row.dimension.equals(p.level().dimension().location())
         ||GrimoireLocator.findMaster(p,row.book).filter(b->GrimoireData.hasPersistentBookId(b)&&GrimoireData.bookId(b).equals(row.book)).isEmpty())return false;
      var view=SupportLessons.get(p.serverLevel(),kind).view(p.getUUID());return view.phase()==SupportLessons.Phase.ACTIVE&&view.acceptedAt()==row.enrolled&&p.level().getGameTime()>=row.tick;
   }
   private static boolean same(Owner a,Owner b){return a.actor==b.actor&&a.book.equals(b.book)&&a.dimension.equals(b.dimension)&&a.enrolled==b.enrolled;}
   private static boolean recent(Owner row){long now=row.actor.level().getGameTime();return now>=row.tick&&now-row.tick<=1;}
   @SubscribeEvent(priority=EventPriority.LOWEST)
   public static void healing(SpellHealEvent event){
      if(!(event.getEntity() instanceof ServerPlayer actor))return;
      try{
         var state=STATES.get(actor.server);boolean duplicate=false;
         if(state!=null)for(var pending:state.healing.values())duplicate|=pending.sampler.invalidate(event.getTargetEntity());
         if(duplicate)return;Owner row=owner(actor,SupportLessons.Kind.HEALER);if(row==null)return;
         state=STATES.computeIfAbsent(actor.server,k->new State());var existing=state.healing.get(actor);
         if(existing!=null&&!same(existing.owner,row)){existing.sampler.clear();return;}
         if(existing==null){if(state.healing.size()>=MAX_PENDING)return;
            var sampler=new TrainingSupportMeasurements.State(actor,witness->confirmedHealing(row,witness),false);
            existing=new Heal(row,sampler);state.healing.put(actor,existing);
         }
         existing.sampler.propose(event);
      }catch(RuntimeException|LinkageError unsupported){ /* Unsupported attribution cannot become a lesson. */ }
   }
   private static void confirmedHealing(Owner row,TrainingSupportMeasurements.ConfirmedHeal witness){
      try{
         var target=witness.target();if(!ready(row,SupportLessons.Kind.HEALER)||!recent(row)||target instanceof Enemy
            ||witness.before()>witness.maximum()*.5F||witness.restored()<Math.min(4,witness.maximum()*.25D))return;
         var creature=BuiltInRegistries.ENTITY_TYPE.getKey(target.getType());if(creature==null||BuiltInRegistries.ENTITY_TYPE.get(creature)!=target.getType())return;
         SupportLessons.get(row.actor.serverLevel(),SupportLessons.Kind.HEALER).recordOutcome(row.actor.getUUID(),new SupportLessons.Proof(target.getUUID(),creature,witness.school(),witness.tick(),witness.restored()));
      }catch(RuntimeException|LinkageError unsupported){ /* Retain only verified supported outcomes. */ }
   }
   /** Called at native Oakskin onCast HEAD, before it replaces its effect. */
   public static void beforeWardCast(LivingEntity caster){
      if(!(caster instanceof ServerPlayer actor))return;
      try{var previous=STATES.get(actor.server);if(previous!=null)previous.casts.remove(actor);Owner row=owner(actor,SupportLessons.Kind.WARDEN);if(row==null)return;var state=STATES.computeIfAbsent(actor.server,k->new State());if(state.casts.size()<MAX_PENDING)state.casts.put(actor,new Cast(row,actor.getEffect(MobEffectRegistry.OAKSKIN.get())));}catch(RuntimeException|LinkageError unsupported){}
   }
   /** Called at native Oakskin onCast RETURN; a fresh actual effect is required. */
   public static void afterWardCast(LivingEntity caster){
      if(!(caster instanceof ServerPlayer actor))return;
      try{var state=STATES.get(actor.server);if(state==null)return;var cast=state.casts.remove(actor);if(cast==null||!ready(cast.owner,SupportLessons.Kind.WARDEN)||!recent(cast.owner))return;
         var effect=actor.getEffect(MobEffectRegistry.OAKSKIN.get());if(effect==null||effect==cast.before||effect.getDuration()<=0||state.seals.size()>=MAX_PENDING&&!state.seals.containsKey(actor))return;
         state.seals.put(actor,new Seal(cast.owner,effect,actor.level().getGameTime()+Math.min(12000,effect.getDuration())));
      }catch(RuntimeException|LinkageError unsupported){}
   }
   public static void beforeWardReduction(LivingHurtEvent event){beforeWardReduction(event,event.getSource(),event.getAmount());}
   public static void beforeWardReduction(LivingDamageEvent event){beforeWardReduction(event,event.getSource(),event.getAmount());}
   private static boolean canceled(LivingEvent event){return event.isCancelable()&&event.isCanceled();}
   private static float amount(LivingEvent event){return event instanceof LivingHurtEvent hurt?hurt.getAmount():((LivingDamageEvent)event).getAmount();}
   private static net.minecraft.world.damagesource.DamageSource source(LivingEvent event){return event instanceof LivingHurtEvent hurt?hurt.getSource():((LivingDamageEvent)event).getSource();}
   private static void beforeWardReduction(LivingEvent event,net.minecraft.world.damagesource.DamageSource source,float amount){
      if(!(event.getEntity() instanceof ServerPlayer actor))return;
      try{var state=STATES.get(actor.server);if(state==null)return;boolean duplicate=false;for(var p:state.defense)if(p.reduction.seal.owner.actor==actor){p.ambiguous=true;duplicate=true;}
         var seal=state.seals.get(actor);
         if(state.reductions.values().removeIf(r->r.seal.owner.actor==actor))duplicate=true;
         if(duplicate||seal==null||canceled(event)||!ready(seal.owner,SupportLessons.Kind.WARDEN)||actor.level().getGameTime()>=seal.expires
            ||actor.getEffect(MobEffectRegistry.OAKSKIN.get())!=seal.effect||!Float.isFinite(amount(event))||amount(event)<=0
            ||!(source.getEntity() instanceof LivingEntity attacker)||!(attacker instanceof Enemy)||!attacker.isAlive()||attacker.level()!=actor.level()
            ||actor.serverLevel().getEntity(attacker.getUUID())!=attacker||attacker.isAlliedTo(actor)||actor.isAlliedTo(attacker)
            ||source.getDirectEntity()!=attacker&&(!(source.getDirectEntity() instanceof Projectile projectile)||projectile.getOwner()!=attacker||actor.serverLevel().getEntity(projectile.getUUID())!=projectile)
            ||state.reductions.size()>=MAX_PENDING)return;
         state.reductions.put(event,new Reduction(seal,event,attacker,amount(event),actor.level().getGameTime()));
      }catch(RuntimeException|LinkageError unsupported){}
   }
   public static void afterWardReduction(LivingHurtEvent event){afterWardReduction((LivingEvent)event);}
   public static void afterWardReduction(LivingDamageEvent event){afterWardReduction((LivingEvent)event);}
   private static void afterWardReduction(LivingEvent event){
      if(!(event.getEntity() instanceof ServerPlayer actor))return;
      try{var state=STATES.get(actor.server);if(state==null)return;var reduction=state.reductions.remove(event);float after=amount(event);
         if(reduction==null||canceled(event)||!Float.isFinite(after)||after<=0||after>=reduction.before||state.defense.size()>=MAX_PENDING)return;
         var defense=new Defense(reduction,after);
         // Historical Iron reduces at the damage stage itself. Sample health before
         // that exact event applies, then retain the same cancellation checks.
         if(event instanceof LivingDamageEvent damage){defense.damage=damage;defense.health=actor.getHealth();}
         state.defense.add(defense);
      }catch(RuntimeException|LinkageError unsupported){}
   }
   @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
   public static void damage(LivingDamageEvent event){
      if(!(event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level))return;var state=STATES.get(level.getServer());if(state==null)return;
      for(var p:state.healing.values())p.sampler.invalidate(event.getEntity());
      for(var p:state.defense)if(p.reduction.seal.owner.actor==event.getEntity()){
         if(p.damage!=null&&p.damage!=event||event.getSource()!=source(p.reduction.event))p.ambiguous=true;else{p.damage=event;p.health=event.getEntity().getHealth();}
      }
   }
   @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
   public static void appliedHealing(LivingHealEvent event){
      if(!(event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level))return;var state=STATES.get(level.getServer());if(state==null)return;
      for(var p:state.healing.values())p.sampler.healing(event);
      for(var p:state.defense)if(p.reduction.seal.owner.actor==event.getEntity())p.ambiguous=true;
   }
   private static void confirmDefense(State state,Defense p){
      try{var r=p.reduction;var owner=r.seal.owner;var actor=owner.actor;var event=p.damage;var attacker=r.attacker;
         if(p.ambiguous||event==null||event.isCanceled()||canceled(r.event)||!ready(owner,SupportLessons.Kind.WARDEN)
            ||state.seals.get(actor)!=r.seal||!Float.isFinite(amount(r.event))||amount(r.event)<=0||amount(r.event)>p.after
            ||!Float.isFinite(event.getAmount())||event.getAmount()<=0||!Float.isFinite(p.health)||!Float.isFinite(actor.getHealth())||actor.getHealth()>=p.health
            ||attacker.level()!=actor.level()||actor.serverLevel().getEntity(attacker.getUUID())!=attacker||actor.isAlliedTo(attacker)||attacker.isAlliedTo(actor))return;
         // The seal may last for many ticks; the actual attack must be sampled on its own tick.
         long tick=actor.level().getGameTime();if(tick<r.tick||tick-r.tick>1)return;double lost=(double)p.health-actor.getHealth();double expected=Math.min(p.health,event.getAmount());
         if(Math.abs(lost-expected)>Math.max(.0001,expected*.0001))return;
         var creature=BuiltInRegistries.ENTITY_TYPE.getKey(attacker.getType());if(creature==null||BuiltInRegistries.ENTITY_TYPE.get(creature)!=attacker.getType())return;
         SupportLessons.get(actor.serverLevel(),SupportLessons.Kind.WARDEN).recordOutcome(actor.getUUID(),new SupportLessons.Proof(attacker.getUUID(),creature,OAKSKIN,r.tick,r.before-p.after));
      }catch(RuntimeException|LinkageError unsupported){}
   }
   public static void finishTick(MinecraftServer server){
      var state=STATES.get(server);if(state==null)return;
      var heals=List.copyOf(state.healing.values());state.healing.clear();for(var p:heals)try{if(ready(p.owner,SupportLessons.Kind.HEALER)&&recent(p.owner))p.sampler.sample(p.owner.actor.level().getGameTime(),false);}catch(RuntimeException|LinkageError unsupported){}
      for(var p:List.copyOf(state.defense))confirmDefense(state,p);state.defense.clear();state.reductions.clear();state.casts.clear();
      state.seals.entrySet().removeIf(e->{try{var s=e.getValue();return !ready(s.owner,SupportLessons.Kind.WARDEN)||e.getKey().level().getGameTime()>=s.expires||e.getKey().getEffect(MobEffectRegistry.OAKSKIN.get())!=s.effect;}catch(RuntimeException|LinkageError unsupported){return true;}});
      if(state.seals.isEmpty())STATES.remove(server);
   }
   @SubscribeEvent(priority=EventPriority.LOWEST)public static void tick(TickEvent.ServerTickEvent event){if(event.phase==TickEvent.Phase.END)finishTick(event.getServer());}
   @SubscribeEvent public static void stopped(ServerStoppedEvent event){STATES.remove(event.getServer());}
   @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer actor){var s=STATES.get(actor.server);if(s!=null){s.healing.remove(actor);s.casts.remove(actor);s.seals.remove(actor);s.defense.removeIf(p->p.reduction.seal.owner.actor==actor);s.reductions.values().removeIf(r->r.seal.owner.actor==actor);}}}
}
