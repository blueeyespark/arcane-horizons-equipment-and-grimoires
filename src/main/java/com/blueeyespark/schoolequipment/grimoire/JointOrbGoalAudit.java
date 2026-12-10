package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbTypeRegistry;
import java.util.*;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Read-only numerical feasibility for desired exact-orb TOTALS on one inspected copy. */
public final class JointOrbGoalAudit {
   public enum Status { MET, FITS, BLOCKED, UNAVAILABLE }
   public record Demand(ResourceLocation orb,ResourceLocation attribute,int desired,int installed,double amount,double maximum){}
   public record Result(Status status,int remaining,boolean nativeFirst,String reason){}
   private JointOrbGoalAudit(){}
   private static Result unknown(String reason){return new Result(Status.UNAVAILABLE,0,false,reason);}
   public static Result evaluate(List<Demand> goals,Map<ResourceLocation,Double> used,int installedTotal,int nativeLimit,boolean eligible){
      if(goals.isEmpty()||goals.size()>GrimoireBuildPlans.MAX_TARGETS||installedTotal<0||nativeLimit<0)return unknown("Invalid goal/count bounds.");
      for(var entry:used.entrySet())if(entry.getKey()==null||entry.getValue()==null||!Double.isFinite(entry.getValue())||entry.getValue()<0)return unknown("Installed attribute investment is not safely numeric.");
      Set<ResourceLocation> seen=new HashSet<>();Map<ResourceLocation,Double> extra=new HashMap<>(),caps=new HashMap<>();
      long remaining=0,nativeNeeded=0;boolean cappedNeeded=false;
      for(var goal:goals){
         if(goal.orb()==null||goal.attribute()==null||!seen.add(goal.orb())||goal.desired()<1||goal.desired()>64||goal.installed()<0||goal.installed()>installedTotal
               ||!Double.isFinite(goal.amount())||Math.abs(goal.amount())<=0||!Double.isFinite(goal.maximum()))return unknown("Unresolved, duplicate or invalid goal data.");
         int deficit=Math.max(0,goal.desired()-goal.installed());remaining+=deficit;
         if(deficit==0)continue;
         if(!Double.isFinite(Math.abs(goal.amount())*deficit))return unknown("Goal attribute arithmetic exceeds safe numeric limits.");
         if(goal.maximum()<0)nativeNeeded+=deficit;
         else{
            cappedNeeded=true;double added=Math.abs(goal.amount())*deficit;
            double combined=extra.getOrDefault(goal.attribute(),0D)+added;
            if(!Double.isFinite(added)||!Double.isFinite(combined))return unknown("Goal attribute arithmetic exceeds safe numeric limits.");
            extra.put(goal.attribute(),combined);caps.merge(goal.attribute(),goal.maximum(),Math::min);
         }
      }
      if((long)installedTotal+remaining>Integer.MAX_VALUE)return unknown("Final native upgrade count would overflow.");
      if(remaining==0)return new Result(Status.MET,0,false,"All saved exact-orb counts are met on this inspected copy.");
      if(!eligible)return new Result(Status.BLOCKED,(int)remaining,false,"Item is not eligible for additional AH orb applications.");
      // The actual anvil checks total only when adding an uncapped orb. Add these first.
      if(nativeNeeded>0&&(long)installedTotal+nativeNeeded>nativeLimit)
         return new Result(Status.BLOCKED,(int)remaining,false,"Existing investment plus required uncapped orbs exceeds the native total limit.");
      for(var entry:extra.entrySet()){
         double finalUsed=used.getOrDefault(entry.getKey(),0D)+entry.getValue();
         if(!Double.isFinite(finalUsed))return unknown("Combined attribute investment exceeds safe numeric limits.");
         if(finalUsed>caps.get(entry.getKey())+1.0E-7D)return new Result(Status.BLOCKED,(int)remaining,false,"Combined remaining goals exceed a shared attribute cap: "+entry.getKey());
      }
      boolean order=nativeNeeded>0&&cappedNeeded&&(long)installedTotal+remaining>nativeLimit;
      return new Result(Status.FITS,(int)remaining,order,order?"Numerical caps fit. Use uncapped additions before capped additions to avoid the native count gate; existing upgrades cannot be reordered."
         :"Remaining saved goals fit the current numerical AH caps on this copy.");
   }
   public static List<String> inspect(ItemStack candidate,List<GrimoireBuildPlans.Target> targets,RegistryAccess access,boolean owned){
      var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(candidate.getItem());
      var goals=targets.stream().filter(t->t.kind()==GrimoireBuildPlans.Kind.UPGRADE&&t.id().equals(item)).toList();
      if(goals.isEmpty())return List.of();
      List<String> lines=new ArrayList<>();lines.add("JOINT SAVED ORB GOALS | "+(owned?"this ONE owned variant":"BASE EXAMPLE ONLY; not owned completion"));
      try{
         var registry=UpgradeOrbTypeRegistry.registryOrThrow(access);
         var data=EquipmentPlanning.upgradesForPlanning(candidate.copy(),access);
         Map<ResourceLocation,Double> used=new HashMap<>();long total=0;
         for(var entry:data.upgrades().entrySet()){
            var type=entry.getKey().value();int count=entry.getValue();var attribute=OrbUpgrades.id(type);
            if(entry.getKey().unwrapKey().isEmpty()||count<0||attribute==null||!Double.isFinite(type.amount())||Math.abs(type.amount())<=0)throw new IllegalArgumentException("Invalid installed definition");
            total+=count;double added=Math.abs(type.amount())*count,combined=used.getOrDefault(attribute,0D)+added;
            if(total>Integer.MAX_VALUE||!Double.isFinite(added)||!Double.isFinite(combined))throw new IllegalArgumentException("Installed arithmetic overflow");
            used.put(attribute,combined);
         }
         List<Demand> demands=new ArrayList<>();
         for(var goal:goals){var type=registry.getOptional(goal.orb()).orElseThrow();int installed=UpgradeGoalProgress.exactCount(data,goal.orb());
            demands.add(new Demand(goal.orb(),OrbUpgrades.id(type),goal.amount(),installed,type.amount(),OrbUpgrades.maximumBonus(type)));
         }
         var result=evaluate(demands,used,(int)total,ServerConfigs.MAX_UPGRADES.get(),OrbUpgrades.canApplyTo(candidate.copy()));
         lines.add("Joint result: "+result.status()+" | "+result.reason());
         if(result.status()!=Status.UNAVAILABLE){
            lines.add("Existing total applications "+total+" | additional applications needed "+result.remaining());
            for(var demand:demands)lines.add("Goal "+demand.orb()+": desired total "+demand.desired()+" | installed on this copy "+demand.installed()+" | add "+Math.max(0,demand.desired()-demand.installed()));
         }
      }catch(RuntimeException|LinkageError unsafeProvider){lines.add("Joint result: UNAVAILABLE | saved/provider investment cannot be safely resolved; no fresh-item capacity is assumed.");}
      lines.add("This audit never combines upgrades across copies, reserves reagents or applies orbs. FITS checks numerical AH caps only, not XP, reagent availability, native recipe/slot restrictions or final effective stats. Confirm actual output at the Arcane Anvil.");
      lines.add("Individual routes below remain independent; their counts are not a combined-build completion guarantee.");return List.copyOf(lines);
   }
}
