package com.blueeyespark.schoolequipment.research;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** A damage event proposes a hit; actual net health loss and unchanged ownership confirm it. */
@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class MarksmanTrialEvents{
   private static final class Pending{
      final ServerPlayer player;final LivingEntity victim;final LivingDamageEvent event;
      final UUID book;final ResourceLocation dimension;final PracticalTrials.Proof proof;final int revision;final float before;
      boolean ambiguous;
      Pending(ServerPlayer player,LivingDamageEvent event,UUID book,PracticalTrials.Proof proof,int revision){
         this.player=player;victim=event.getEntity();this.event=event;this.book=book;this.proof=proof;this.revision=revision;
         dimension=player.level().dimension().location();before=victim.getHealth();
      }
   }
   public static final int MAX_PENDING=128;
   private static final Map<MinecraftServer,List<Pending>> PENDING=new WeakHashMap<>();
   private MarksmanTrialEvents(){}
   @SubscribeEvent(priority=EventPriority.LOWEST)
   public static void damage(LivingDamageEvent event){
      if(!(event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level))return;
      // A second damage proposal before confirmation makes the source of net loss ambiguous.
      var pending=PENDING.get(level.getServer());boolean duplicate=false;
      if(pending!=null)for(var row:pending)if(row.victim==event.getEntity()){row.ambiguous=true;duplicate=true;}
      if(duplicate||event.isCanceled()||!Float.isFinite(event.getAmount())||event.getAmount()<=0)return;
      try{
         if(!(event.getSource() instanceof SpellDamageSource source)||!(source.getEntity() instanceof ServerPlayer player)
            ||!(source.getDirectEntity() instanceof Projectile projectile)||projectile.getOwner()!=player||projectile.level()!=level
            ||level.getEntity(projectile.getUUID())!=projectile)return;
         var victim=event.getEntity();var book=GrimoireLocator.findMaster(player);
         if(!(victim instanceof Enemy)||!victim.isAlive()||!Float.isFinite(victim.getHealth())||victim.getHealth()<=0
            ||!player.isAlive()||player.isSpectator()||player.level()!=level||victim.isAlliedTo(player)||player.isAlliedTo(victim)
            ||level.getEntity(victim.getUUID())!=victim||book.isEmpty()||!GrimoireData.hasPersistentBookId(book.get()))return;
         var spell=source.spell();var id=spell==null?null:spell.getSpellResource();
         if(id==null||SpellRegistry.getSpell(id)!=spell)return;
         var creature=BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());
         if(creature==null||BuiltInRegistries.ENTITY_TYPE.get(creature)!=victim.getType())return;
         var view=PracticalTrials.get(level,PracticalTrials.Kind.MARKSMAN).view(player.getUUID());long now=level.getGameTime();
         if(view.phase()!=PracticalTrials.Phase.ACTIVE||now<view.acceptedAt())return;
         pending=PENDING.computeIfAbsent(player.server,k->new ArrayList<>());
         if(pending.size()>=MAX_PENDING||pending.stream().filter(row->row.player==player).count()>=8)return;
         pending.add(new Pending(player,event,GrimoireData.bookId(book.get()),new PracticalTrials.Proof(victim.getUUID(),creature,id,now),view.revision()));
      }catch(RuntimeException|LinkageError unsupported){ /* Unsupported attribution cannot become evidence. */ }
   }
   private static void confirm(Pending row){
      try{
         var player=row.player;var victim=row.victim;long now=player.level().getGameTime();float health=victim.getHealth();
         if(row.ambiguous||row.event.isCanceled()||!Float.isFinite(row.event.getAmount())||row.event.getAmount()<=0
            ||!Float.isFinite(health)||health<0||health>=row.before||!player.isAlive()||player.isSpectator()
            ||player.level()!=victim.level()||!row.dimension.equals(player.level().dimension().location())
            ||now<row.proof.tick()||now-row.proof.tick()>1||victim.isAlliedTo(player)||player.isAlliedTo(victim)
            ||!BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).equals(row.proof.creature())
            ||GrimoireLocator.findMaster(player,row.book).filter(s->GrimoireData.hasPersistentBookId(s)&&GrimoireData.bookId(s).equals(row.book)).isEmpty())return;
         var live=player.serverLevel().getEntity(victim.getUUID());
         if(live!=victim&&(live!=null||victim.isAlive()||!victim.isRemoved()||victim.getRemovalReason()!=net.minecraft.world.entity.Entity.RemovalReason.KILLED))return;
         var data=PracticalTrials.get(player.serverLevel(),PracticalTrials.Kind.MARKSMAN);var view=data.view(player.getUUID());
         if(view.phase()!=PracticalTrials.Phase.ACTIVE||view.revision()<row.revision||row.proof.tick()<view.acceptedAt())return;
         data.recordDefeat(player.getUUID(),row.proof);
      }catch(RuntimeException|LinkageError unsupported){ /* Retain previous evidence unchanged. */ }
   }
   @SubscribeEvent(priority=EventPriority.LOWEST)public static void tick(TickEvent.ServerTickEvent event){
      if(event.phase!=TickEvent.Phase.END)return;var pending=PENDING.remove(event.getServer());if(pending!=null)pending.forEach(MarksmanTrialEvents::confirm);
   }
   @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){
      if(event.getEntity() instanceof ServerPlayer player){var rows=PENDING.get(player.server);if(rows!=null){rows.removeIf(row->row.player==player);if(rows.isEmpty())PENDING.remove(player.server);}}
   }
   @SubscribeEvent public static void stopped(ServerStoppedEvent event){PENDING.remove(event.getServer());}
}
