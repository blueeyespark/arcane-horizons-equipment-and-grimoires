package com.blueeyespark.schoolequipment.research;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

/** Death events are proposals; only an end-tick dead-state check commits practical evidence. */
@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class PracticalTrialEvents{
   private record Pending(ServerPlayer player,LivingEntity victim,LivingDeathEvent event,PracticalTrials.Proof proof,int revision,ResourceLocation dimension,UUID book){}
   private static final Map<MinecraftServer,List<Pending>> PENDING=new WeakHashMap<>();
   public static final int MAX_PENDING=128;
   private PracticalTrialEvents(){}
   @SubscribeEvent(priority=EventPriority.LOWEST)
   public static void onDeath(LivingDeathEvent event){
      if(event.isCanceled()||!(event.getSource() instanceof SpellDamageSource source)||!(source.getEntity() instanceof ServerPlayer player))return;
      try{
         LivingEntity victim=event.getEntity();
         var book=GrimoireLocator.findMaster(player);
         if(!(victim instanceof Enemy)||victim==player||victim.level()!=player.level()||victim.isAlliedTo(player)||player.isAlliedTo(victim)||!player.isAlive()||player.isSpectator()||book.isEmpty())return;
         if(player.serverLevel().getEntity(victim.getUUID())!=victim||!com.blueeyespark.schoolequipment.grimoire.GrimoireData.hasPersistentBookId(book.get()))return;
         var spell=source.spell();if(spell==null)return;ResourceLocation id=spell.getSpellResource();
         if(id==null||SpellRegistry.getSpell(id)!=spell)return;
         ResourceLocation creature=BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());
         if(creature==null||BuiltInRegistries.ENTITY_TYPE.get(creature)!=victim.getType())return;
         var data=PracticalTrials.get(player.serverLevel());var view=data.view(player.getUUID());long now=player.level().getGameTime();
         if(view.phase()!=PracticalTrials.Phase.ACTIVE||now<view.acceptedAt())return;
         var pending=PENDING.computeIfAbsent(player.server,a->new ArrayList<>());
         if(pending.size()>=MAX_PENDING||pending.stream().filter(row->row.player==player).count()>=8)return;
         pending.add(new Pending(player,victim,event,new PracticalTrials.Proof(victim.getUUID(),creature,id,now),view.revision(),player.level().dimension().location(),com.blueeyespark.schoolequipment.grimoire.GrimoireData.bookId(book.get())));
      }catch(RuntimeException|LinkageError unsupported){ /* Unverified outcomes cannot become practical progress. */ }
   }
   @SubscribeEvent(priority=EventPriority.LOWEST)
   public static void onTick(TickEvent.ServerTickEvent event){
      if(event.phase!=TickEvent.Phase.END)return;var pending=PENDING.remove(event.getServer());if(pending==null)return;
      for(var row:pending)if(!row.event.isCanceled())confirm(row.player,row.victim,row.proof,row.revision,row.dimension,row.book);
   }
   @SubscribeEvent
   public static void onStopped(net.minecraftforge.event.server.ServerStoppedEvent event){PENDING.remove(event.getServer());}
   @SubscribeEvent
   public static void onLogout(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event){
      if(event.getEntity() instanceof ServerPlayer player){var pending=PENDING.get(player.server);if(pending!=null){pending.removeIf(row->row.player==player);if(pending.isEmpty())PENDING.remove(player.server);}}
   }
   /** Shared end-tick verifier; public for dedicated integration regression fixtures. */
   public static boolean confirm(ServerPlayer player,LivingEntity victim,PracticalTrials.Proof proof,int enrollmentRevision,ResourceLocation dimension,UUID book){
      try{
         if(player==null||victim==null||proof==null||!player.isAlive()||player.isSpectator()||victim.level()!=player.level()||!dimension.equals(player.level().dimension().location())
            ||!(victim instanceof Enemy)||victim.isAlive()||!Float.isFinite(victim.getHealth())||victim.getHealth()>0||!victim.getUUID().equals(proof.victim())
            ||!BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).equals(proof.creature())||victim.isAlliedTo(player)||player.isAlliedTo(victim)
            ||GrimoireLocator.findMaster(player,book).filter(stack->com.blueeyespark.schoolequipment.grimoire.GrimoireData.hasPersistentBookId(stack)&&com.blueeyespark.schoolequipment.grimoire.GrimoireData.bookId(stack).equals(book)).isEmpty())return false;
         if(BuiltInRegistries.ENTITY_TYPE.get(proof.creature())!=victim.getType())return false;
         var live=player.serverLevel().getEntity(victim.getUUID());
         if(live!=victim&&(live!=null||!victim.isRemoved()||victim.getRemovalReason()!=net.minecraft.world.entity.Entity.RemovalReason.KILLED))return false;
         long now=player.level().getGameTime();if(now<proof.tick()||now-proof.tick()>1)return false;
         var data=PracticalTrials.get(player.serverLevel());var view=data.view(player.getUUID());
         // Multiple different deaths in one tick may share an enrollment revision; evidence only ever appends.
         if(view.phase()!=PracticalTrials.Phase.ACTIVE||enrollmentRevision<1||enrollmentRevision>view.revision()||proof.tick()<view.acceptedAt())return false;
         return data.recordDefeat(player.getUUID(),proof);
      }catch(RuntimeException|LinkageError unsupported){return false;}
   }
}
