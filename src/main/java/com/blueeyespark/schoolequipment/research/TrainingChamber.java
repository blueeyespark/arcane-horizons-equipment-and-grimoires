package com.blueeyespark.schoolequipment.research;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.research.training.*;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** Ephemeral portable field practice. No data supplied by clients becomes measurement authority. */
@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class TrainingChamber{
   public static final UUID NONE=new UUID(0,0);
   public static final int DURATION=1200,MAX_DURATION=2400,MAX_SESSIONS=64,MAX_HITS=100000;
   public enum Preset{
      BARE("Bare",1000,0,0),ARMORED("Armored",1000,20,8),BURST("Burst",40,0,0);
      public final String title;public final double health,armor,toughness;
      Preset(String title,double health,double armor,double toughness){this.title=title;this.health=health;this.armor=armor;this.toughness=toughness;}
   }
   public record Settings(Preset preset,int seconds){
      public static final Settings DEFAULT=new Settings(Preset.BARE,60);
      public Settings{Objects.requireNonNull(preset);if(seconds!=30&&seconds!=60&&seconds!=120)throw new IllegalArgumentException("Unsupported training duration");}
      public int ticks(){return seconds*20;}
   }
   public static final double MAX_DAMAGE=10000000;
   public record View(UUID session,boolean active,int hits,double damage,int remaining,String lastSpell,String notice,boolean available,int casts,int differentSpells,Settings settings,int elapsedTicks,TrainingSupportMeasurements.Stats support){
      public View(UUID session,boolean active,int hits,double damage,int remaining,String lastSpell,String notice,boolean available,int casts,int differentSpells,Settings settings,int elapsedTicks){this(session,active,hits,damage,remaining,lastSpell,notice,available,casts,differentSpells,settings,elapsedTicks,TrainingSupportMeasurements.Stats.EMPTY);}
      public View(UUID session,boolean active,int hits,double damage,int remaining,String lastSpell,String notice,boolean available,int casts,int differentSpells){this(session,active,hits,damage,remaining,lastSpell,notice,available,casts,differentSpells,Settings.DEFAULT,active?DURATION-remaining:0);}
      public View(UUID session,boolean active,int hits,double damage,int remaining,String lastSpell,String notice,boolean available){this(session,active,hits,damage,remaining,lastSpell,notice,available,0,0);}
      public View withNotice(String text){return new View(session,active,hits,damage,remaining,lastSpell,text,available,casts,differentSpells,settings,elapsedTicks,support);}
      public View{
         Objects.requireNonNull(session);Objects.requireNonNull(lastSpell);Objects.requireNonNull(settings);Objects.requireNonNull(support);notice=ResearchLeads.clean(Objects.requireNonNull(notice),192);
         var spell=lastSpell.isEmpty()?null:ResourceLocation.tryParse(lastSpell);
         if(support.manaSamples()>elapsedTicks||session.equals(NONE)&&!support.equals(TrainingSupportMeasurements.Stats.EMPTY)||elapsedTicks<0||elapsedTicks>settings.ticks()||active&&elapsedTicks+remaining!=settings.ticks()||session.equals(NONE)&&(elapsedTicks!=0||!settings.equals(Settings.DEFAULT))
            ||casts<0||casts>MAX_HITS||differentSpells<0||differentSpells>casts||differentSpells>MAX_HITS
            ||session.equals(NONE)&&(casts!=0||differentSpells!=0)
            ||hits<0||hits>MAX_HITS||!Double.isFinite(damage)||damage<0||damage>MAX_DAMAGE||remaining<0||remaining>settings.ticks()||lastSpell.length()>192
            ||!lastSpell.isEmpty()&&(spell==null||!lastSpell.equals(spell.toString()))||active&&(session.equals(NONE)||remaining<1)
            ||session.equals(NONE)&&(active||hits!=0||damage!=0||remaining!=0||!lastSpell.isEmpty())||!active&&remaining!=0||!available&&!session.equals(NONE))
            throw new IllegalArgumentException("Invalid training view");
      }
   }
   private static final class Session{
      final ServerPlayer player;final UUID book,token;final TrainingDummy dummy;final long start;final ResourceLocation dimension;final Settings settings;final TrainingSupportMeasurements.State support;int elapsed;
      int casts;final Set<ResourceLocation> castSpells=new HashSet<>();
      boolean active=true;int hits,proposals;double damage;float baseline;long proposalTick=-1;String spell="",proposedSpell="",notice="Practice target ready. Use supported native spells, then REFRESH.";
      Session(ServerPlayer p,UUID book,UUID token,TrainingDummy dummy,long now,Settings settings){player=p;this.book=book;this.token=token;this.dummy=dummy;start=now;this.settings=settings;dimension=p.level().dimension().location();support=new TrainingSupportMeasurements.State(p);}
   }
   private static final Map<MinecraftServer,Map<UUID,Session>> SESSIONS=new WeakHashMap<>();
   private TrainingChamber(){}
   private static Map<UUID,Session> sessions(MinecraftServer server){return SESSIONS.computeIfAbsent(server,k->new LinkedHashMap<>());}
   private static Session session(ServerPlayer player){var map=SESSIONS.get(player.server);return map==null?null:map.get(player.getUUID());}
   private static boolean book(ServerPlayer player,UUID book){return GrimoireLocator.findMaster(player,book).filter(s->GrimoireData.hasPersistentBookId(s)&&GrimoireData.bookId(s).equals(book)).isPresent();}
   public static View unavailable(String notice){return new View(NONE,false,0,0,0,"",notice,false);}
   public static View view(ServerPlayer player){
      var row=session(player);if(row==null)return new View(NONE,false,0,0,0,"","No practice session is active. START creates a temporary target nearby.",true);
      int elapsed=row.active?(int)Math.max(0,Math.min(row.settings.ticks()-1,Math.max(row.elapsed,player.level().getGameTime()-row.start))):row.elapsed;
      int remaining=row.active?row.settings.ticks()-elapsed:0;
      return new View(row.token,row.active,row.hits,row.damage,remaining,row.spell,row.notice,true,row.casts,row.castSpells.size(),row.settings,elapsed,row.support.stats());
   }
   @SubscribeEvent(priority=EventPriority.LOWEST)
   public static void healing(io.redspace.ironsspellbooks.api.events.SpellHealEvent event){
      if(!(event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level))return;
      var map=SESSIONS.get(level.getServer());if(map==null)return;
      boolean duplicate=false;for(var row:map.values())if(row.active)duplicate|=row.support.invalidate(event.getTargetEntity());
      if(duplicate||!(event.getEntity() instanceof ServerPlayer actor))return;
      var row=session(actor);try{if(row!=null&&valid(row))row.support.propose(event);}catch(RuntimeException|LinkageError unsupported){if(row!=null)row.support.clear();}
   }
   @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
   public static void appliedHealing(net.minecraftforge.event.entity.living.LivingHealEvent event){
      if(!(event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level))return;
      var map=SESSIONS.get(level.getServer());if(map!=null)for(var row:map.values())if(row.active)row.support.healing(event);
   }
   @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
   public static void mixedHealingDamage(net.minecraftforge.event.entity.living.LivingDamageEvent event){
      if(!(event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level))return;
      var map=SESSIONS.get(level.getServer());if(map!=null)for(var row:map.values())if(row.active)row.support.invalidate(event.getEntity());
   }
   /** Completed native casts are activity evidence, not target hits or successful effects. */
   @SubscribeEvent(priority=EventPriority.LOWEST)
   public static void cast(io.redspace.ironsspellbooks.api.events.SpellOnCastEvent event){
      if(!(event.getEntity() instanceof ServerPlayer player))return;
      try{
         var row=session(player);if(row==null||!valid(row)||row.casts>=MAX_HITS)return;
         var id=ResourceLocation.tryParse(event.getSpellId());if(id==null||id.toString().length()>192)return;
         var registered=SpellRegistry.getSpell(id);
         if(event.getSchoolType()==null||!GrimoireCatalog.valid(registered,event.getSchoolType().getId())||!id.equals(registered.getSpellResource()))return;
         row.casts++;row.castSpells.add(id);
      }catch(RuntimeException|LinkageError unsupported){ /* Missing native evidence never becomes a measurement. */ }
   }
   private static void end(Session row,String notice){row.elapsed=(int)Math.max(row.elapsed,Math.max(0,Math.min(row.settings.ticks(),row.player.level().getGameTime()-row.start)));row.active=false;row.support.clear();row.proposals=0;row.proposalTick=-1;row.notice=notice;if(!row.dummy.isRemoved())row.dummy.discard();}
   private static boolean valid(Session row){
      long now=row.player.level().getGameTime();
      return identityValid(row)&&now>=row.start&&now-row.start<row.settings.ticks();
   }
   /** Identity/liveness remain required when confirming a last-tick proposal at the deadline. */
   private static boolean identityValid(Session row){
      return row.active&&row.player.isAlive()&&!row.player.isSpectator()&&row.player.level()==row.dummy.level()
         &&row.dimension.equals(row.player.level().dimension().location())&&book(row.player,row.book)
         &&row.player.distanceToSqr(row.dummy)<=256&&row.player.serverLevel().getEntity(row.dummy.getUUID())==row.dummy;
   }
   public static boolean ownedTarget(TrainingDummy dummy){
      var level=dummy.level();if(!(level instanceof net.minecraft.server.level.ServerLevel serverLevel))return false;
      var map=SESSIONS.get(serverLevel.getServer());var row=map==null?null:map.get(dummy.owner());return row!=null&&row.active&&row.dummy==dummy&&row.token.equals(dummy.session());
   }
   public static boolean allowed(TrainingDummy dummy,DamageSource source){
      try{
      if(!(source instanceof SpellDamageSource nativeSpell)||!(source.getEntity() instanceof ServerPlayer player)||!dummy.owner().equals(player.getUUID()))return false;
      var row=session(player);if(row==null||row.dummy!=dummy||!row.token.equals(dummy.session())||!valid(row))return false;
      var spell=nativeSpell.spell();var id=spell==null?null:spell.getSpellResource();return id!=null&&SpellRegistry.getSpell(id)==spell;
      }catch(RuntimeException|LinkageError unsupported){return false;}
   }
   public static void failed(TrainingDummy dummy){if(dummy.level() instanceof net.minecraft.server.level.ServerLevel level){var map=SESSIONS.get(level.getServer());var row=map==null?null:map.get(dummy.owner());if(row!=null&&row.dummy==dummy)end(row,"Practice ended because native target data could not be safely processed.");}}
   public static void proposedDamage(TrainingDummy dummy,DamageSource source,float before){
      if(!allowed(dummy,source)||!Float.isFinite(before)||before<=0)return;var player=(ServerPlayer)source.getEntity();var row=session(player);long now=player.level().getGameTime();
      if(row.proposalTick<0){row.proposalTick=now;row.baseline=before;row.proposals=0;}
      else if(now<row.proposalTick||now-row.proposalTick>1){
         end(row,"Practice ended because an unconfirmed measurement expired or time moved backward. Previous confirmed results were retained.");return;
      }
      // A native hit may arrive after this mod's END sampler. Keep its original health
      // baseline when the next tick adds another hit before the next confirmation.
      row.proposals=Math.min(1000,row.proposals+1);row.proposedSpell=((SpellDamageSource)source).spell().getSpellResource().toString();
   }
   private static boolean spot(ServerPlayer player,TrainingDummy dummy,BlockPos pos){
      var level=player.serverLevel();if(!level.hasChunksAt(pos.below(),pos.above(2))||!level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),Direction.UP)
         ||!level.getFluidState(pos).isEmpty()||!level.getFluidState(pos.above()).isEmpty())return false;
      dummy.moveTo(pos.getX()+0.5,pos.getY(),pos.getZ()+0.5,player.getYRot()+180,0);
      return level.getWorldBorder().isWithinBounds(dummy.getBoundingBox())&&level.noCollision(dummy)&&player.distanceToSqr(dummy)<=64;
   }
   public static String start(ServerPlayer player,UUID book,UUID expected){return start(player,book,expected,Settings.DEFAULT);}
   public static String start(ServerPlayer player,UUID book,UUID expected,Settings settings){
      Objects.requireNonNull(settings);
      var old=session(player);UUID current=old==null?NONE:old.token;
      if(!current.equals(expected))return "Session changed. REFRESH before starting.";
      if(old!=null&&old.active)return "Stop the current practice session before creating another target.";
      if(!player.isAlive()||player.isSpectator()||!book(player,book))return "Practice requires a living player carrying the identified Master Grimoire.";
      var map=sessions(player.server);
      UUID evictedOwner=null;
      if(old==null&&map.size()>=MAX_SESSIONS){var expired=map.entrySet().stream().filter(e->!e.getValue().active).map(Map.Entry::getKey).findFirst();if(expired.isEmpty())return "All practice sessions are occupied. Try again later.";evictedOwner=expired.get();}
      TrainingDummy dummy=TrainingEntities.DUMMY.get().create(player.serverLevel());if(dummy==null)return "The practice target is unavailable.";
      Vec3 forward=player.getLookAngle().multiply(1,0,1);if(forward.lengthSqr()<0.1)forward=new Vec3(0,0,1);forward=forward.normalize().scale(3);
      BlockPos origin=player.blockPosition();BlockPos aimed=BlockPos.containing(player.getX()+forward.x,player.getY(),player.getZ()+forward.z);
      boolean found=false;for(BlockPos candidate:List.of(aimed,origin.offset(3,0,0),origin.offset(-3,0,0),origin.offset(0,0,3),origin.offset(0,0,-3))){if(spot(player,dummy,candidate)){found=true;break;}}
      if(!found){dummy.discard();return "No clear supported spot nearby. Move to open solid ground, then START again.";}
      UUID token=UUID.randomUUID();dummy.bind(player.getUUID(),token);
      try{dummy.configure(settings.preset());}catch(RuntimeException|LinkageError unsupported){dummy.discard();return "The native target preset could not be configured. Previous results were retained.";}
      dummy.setCustomName(net.minecraft.network.chat.Component.literal(settings.preset().title+" practice: "+player.getGameProfile().getName()));
      Session row=new Session(player,book,token,dummy,player.level().getGameTime(),settings);
      try{
         if(!player.serverLevel().addFreshEntity(dummy)){dummy.discard();return "The world rejected the practice target. Previous results were retained.";}
      }catch(RuntimeException|LinkageError rejected){dummy.discard();return "The practice target could not be created safely. Previous results were retained.";}
      if(evictedOwner!=null)map.remove(evictedOwner);map.put(player.getUUID(),row);
      return settings.preset().title+" field practice started for up to "+settings.seconds()+" seconds. Native spells still affect normal surroundings.";
   }
   public static String stop(ServerPlayer player,UUID expected){
      var row=session(player);if(row==null||!row.token.equals(expected))return "Session changed. REFRESH before stopping.";
      if(!row.active)return "This practice session is already stopped.";end(row,"Practice stopped. Last confirmed measurements are retained until replacement or disconnect.");return row.notice;
   }
   /** One end-tick sample measures actual net health loss, never the damage event's proposed number. */
   public static void finishTick(MinecraftServer server){
      var map=SESSIONS.get(server);if(map==null)return;
      for(var row:List.copyOf(map.values())){
         if(!row.active)continue;
         try{
         long now=row.player.level().getGameTime();
         boolean expired=now>=row.start&&now-row.start>=row.settings.ticks();
         boolean damageSample=row.proposalTick>=row.start&&row.proposalTick-row.start<row.settings.ticks()&&now>=row.proposalTick&&now-row.proposalTick<=1;
         boolean lastSample=expired&&(damageSample||row.support.hasPendingBefore(row.start+row.settings.ticks())||now==row.start+row.settings.ticks())&&identityValid(row);
         if(!valid(row)&&!lastSample){end(row,"Practice ended: owner, book, world, range or time requirement changed.");continue;}
         row.elapsed=(int)Math.max(row.elapsed,Math.min(row.settings.ticks(),now-row.start));
         row.support.sample(now,now<=row.start+row.settings.ticks());float health=row.dummy.getHealth();
         if(row.proposalTick>=0&&now>=row.proposalTick&&now-row.proposalTick<=1&&Float.isFinite(health)){
            double loss=Math.max(0,(double)row.baseline-health);
            if(loss>0){row.damage=Math.min(MAX_DAMAGE,row.damage+loss);row.hits=Math.min(MAX_HITS,row.hits+row.proposals);row.spell=row.proposedSpell;}
         }
         row.proposals=0;row.proposalTick=-1;
         if(!row.dummy.isAlive()){end(row,"Practice target defeated. Final confirmed measurements retained.");continue;}
         if(expired){end(row,"Practice duration ended. Final confirmed measurements retained.");continue;}
         row.dummy.setHealth(row.dummy.getMaxHealth());row.dummy.clearFire();row.dummy.removeAllEffects();
         }catch(RuntimeException|LinkageError unsafeProvider){failed(row.dummy);}
      }
   }
   @SubscribeEvent(priority=EventPriority.LOWEST)public static void tick(TickEvent.ServerTickEvent event){if(event.phase==TickEvent.Phase.END)finishTick(event.getServer());}
   @SubscribeEvent public static void interact(PlayerInteractEvent.EntityInteract event){if(event.getTarget() instanceof TrainingDummy){event.setCanceled(true);event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);}}
   @SubscribeEvent public static void interactSpecific(PlayerInteractEvent.EntityInteractSpecific event){if(event.getTarget() instanceof TrainingDummy){event.setCanceled(true);event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);}}
   @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer player){var map=SESSIONS.get(player.server);if(map!=null){var row=map.remove(player.getUUID());if(row!=null)end(row,"Practice ended on logout.");}}}
   @SubscribeEvent public static void stopped(ServerStoppedEvent event){var map=SESSIONS.remove(event.getServer());if(map!=null)map.values().forEach(row->end(row,"Server stopped."));}
}
