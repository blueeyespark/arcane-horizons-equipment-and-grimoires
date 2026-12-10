package com.blueeyespark.schoolequipment.research;

import io.redspace.ironsspellbooks.api.events.SpellHealEvent;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHealEvent;

/** Native event proposals are confirmed against real health. Mana measures net pool changes, not spell costs. */
public final class TrainingSupportMeasurements {
   public record Stats(int heals,double healing,String lastSchool,int manaSamples,double manaSpent,double manaGained,boolean manaComplete){
      public static final Stats EMPTY=new Stats(0,0,"",0,0,0,false);
      public Stats{
         Objects.requireNonNull(lastSchool);var id=lastSchool.isEmpty()?null:ResourceLocation.tryParse(lastSchool);
         if(heals<0||heals>TrainingChamber.MAX_HITS||!amount(healing)||!amount(manaSpent)||!amount(manaGained)
            ||manaSamples<0||manaSamples>TrainingChamber.MAX_DURATION||lastSchool.length()>192
            ||!lastSchool.isEmpty()&&(id==null||!lastSchool.equals(id.toString()))
            ||(heals==0)!=(healing==0)||(heals==0)!=lastSchool.isEmpty()||manaSamples==0&&(manaSpent!=0||manaGained!=0))throw new IllegalArgumentException("Invalid support training statistics");
      }
   }
   public record ConfirmedHeal(LivingEntity target,ResourceLocation school,long tick,float before,float maximum,double restored){}
   private static boolean amount(double n){return Double.isFinite(n)&&n>=0&&n<=TrainingChamber.MAX_DAMAGE;}
   private static final class Healing{
      final SpellHealEvent nativeEvent;final LivingEntity target;final float before,max;final long tick;final String school;
      LivingHealEvent applied;boolean ambiguous;
      Healing(SpellHealEvent e,long tick){nativeEvent=e;target=e.getTargetEntity();before=target.getHealth();max=target.getMaxHealth();this.tick=tick;school=e.getSchoolType().getId().toString();}
   }
   /** Owned by one ephemeral training session; never serialized or used as mastery/reward evidence. */
   public static final class State{
      private final ServerPlayer owner;private final java.util.function.Consumer<ConfirmedHeal> confirmed;private final List<Healing> pending=new ArrayList<>();
      private int heals,manaSamples;private double healing,manaSpent,manaGained;private String lastSchool="";
      private MagicData manaData;private float mana;private long manaTick;private boolean baseline,manaComplete=true;
      public State(ServerPlayer owner){this(owner,witness->{},true);}
      public State(ServerPlayer owner,java.util.function.Consumer<ConfirmedHeal> confirmed,boolean trackMana){this.owner=Objects.requireNonNull(owner);this.confirmed=Objects.requireNonNull(confirmed);manaTick=owner.level().getGameTime();if(trackMana)captureBaseline();else manaComplete=false;}
      private void captureBaseline(){try{manaData=MagicData.getPlayerMagicData(owner);mana=manaData.getMana();baseline=Float.isFinite(mana)&&mana>=0;if(!baseline)manaComplete=false;}catch(RuntimeException|LinkageError missing){baseline=false;manaComplete=false;}}
      public Stats stats(){return new Stats(heals,healing,lastSchool,manaSamples,manaSpent,manaGained,manaComplete);}
      public void clear(){pending.clear();}
      public boolean hasPendingBefore(long deadline){return pending.stream().anyMatch(p->p.tick<deadline);}
      /** A second native proposal makes the recipient's change ambiguous, regardless of caster. */
      public boolean invalidate(LivingEntity target){boolean found=false;for(var p:pending)if(p.target==target){p.ambiguous=true;found=true;}return found;}
      public void propose(SpellHealEvent event){
         try{
            var target=event.getTargetEntity();var school=event.getSchoolType();
            if(event.getEntity()!=owner||event.isCanceled()||target==null||target instanceof com.blueeyespark.schoolequipment.research.training.TrainingDummy
               ||school==null||school.getId()==null||school.getId().toString().length()>192||SchoolRegistry.REGISTRY.get().getValue(school.getId())!=school
               ||!Float.isFinite(event.getHealAmount())||event.getHealAmount()<=0||target.level()!=owner.level()||!target.isAlive()
               ||!Float.isFinite(target.getHealth())||!Float.isFinite(target.getMaxHealth())||target.getHealth()<=0||target.getHealth()>=target.getMaxHealth()
               ||target!=owner&&owner.serverLevel().getEntity(target.getUUID())!=target||owner.distanceToSqr(target)>256||pending.size()>=8)return;
            pending.add(new Healing(event,owner.level().getGameTime()));
         }catch(RuntimeException|LinkageError unsupported){ /* No unsupported event becomes a measurement. */ }
      }
      public void healing(LivingHealEvent event){
         for(var p:pending)if(p.target==event.getEntity()){
            try{
            if(p.applied!=null||event.isCanceled()||!Float.isFinite(event.getAmount())||event.getAmount()<=0
               ||Math.abs(event.getAmount()-p.nativeEvent.getHealAmount())>.0001F||Float.floatToIntBits(p.before)!=Float.floatToIntBits(p.target.getHealth()))p.ambiguous=true;
            else p.applied=event;
            }catch(RuntimeException|LinkageError unsupported){p.ambiguous=true;}
         }
      }
      public void sample(long now){sample(now,true);}
      public void sample(long now,boolean manaInTime){
         for(var p:pending){
            float after=p.target.getHealth();
            if(p.ambiguous||p.nativeEvent.isCanceled()||p.applied==null||p.applied.isCanceled()||!Float.isFinite(p.applied.getAmount())||p.applied.getAmount()<=0
               ||Math.abs(p.applied.getAmount()-p.nativeEvent.getHealAmount())>.0001F||now<p.tick||now-p.tick>1||!p.target.isAlive()
               ||p.target.level()!=owner.level()||p.target!=owner&&owner.serverLevel().getEntity(p.target.getUUID())!=p.target
               ||owner.distanceToSqr(p.target)>256||Float.floatToIntBits(p.max)!=Float.floatToIntBits(p.target.getMaxHealth())||!Float.isFinite(after))continue;
            double restored=(double)after-p.before,expected=Math.min(p.max-p.before,p.applied.getAmount());
            if(restored<=0||Math.abs(restored-expected)>Math.max(.0001,expected*.0001))continue;
            heals=Math.min(TrainingChamber.MAX_HITS,heals+1);healing=Math.min(TrainingChamber.MAX_DAMAGE,healing+restored);lastSchool=p.school;confirmed.accept(new ConfirmedHeal(p.target,ResourceLocation.tryParse(p.school),p.tick,p.before,p.max,restored));
         }
         pending.clear();if(manaInTime)sampleMana(now);
      }
      private void sampleMana(long now){
         if(now==manaTick)return;
         if(now<manaTick){manaComplete=false;baseline=false;return;}
         if(now-manaTick!=1)manaComplete=false;
         try{
            var current=MagicData.getPlayerMagicData(owner);float value=current.getMana();
            if(!Float.isFinite(value)||value<0||current!=manaData){baseline=false;manaComplete=false;manaTick=now;captureBaseline();return;}
            if(baseline&&now>manaTick&&manaSamples<TrainingChamber.MAX_DURATION){double delta=(double)value-mana;manaSpent=Math.min(TrainingChamber.MAX_DAMAGE,manaSpent+Math.max(0,-delta));manaGained=Math.min(TrainingChamber.MAX_DAMAGE,manaGained+Math.max(0,delta));manaSamples++;}
            mana=value;baseline=true;manaTick=now;
         }catch(RuntimeException|LinkageError missing){baseline=false;manaComplete=false;manaTick=now;}
      }
   }
   private TrainingSupportMeasurements(){}
}
