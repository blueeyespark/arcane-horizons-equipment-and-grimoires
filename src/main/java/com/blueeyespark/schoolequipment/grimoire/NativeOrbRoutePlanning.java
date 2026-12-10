package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeData;
import io.redspace.ironsspellbooks.gui.arcane_anvil.ArcaneAnvilMenu;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbType;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeOrbTypeRegistry;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

/** Native-menu output checks on disposable stacks, never result taking or live inventory edits. */
public final class NativeOrbRoutePlanning{
   public static final int MAX_STEPS=128;
   public enum Status{MET,VALIDATED,BLOCKED,UNAVAILABLE}
   public record Report(Status status,int validatedSteps,int applications,int missingReagents,OptionalInt nativeXpLevels,List<String> lines){
      public Report{Objects.requireNonNull(status);Objects.requireNonNull(nativeXpLevels);lines=List.copyOf(lines);}
   }
   private record Goal(ResourceLocation id,Holder<UpgradeOrbType> type,int desired,int installed,int need,int held,ItemStack reagent){}
   private NativeOrbRoutePlanning(){}
   /** Installed Iron 3.16.3's mayPickup/onTake orb path has no XP gate or debit. Unknown versions stay unknown. */
   public static OptionalInt nativeXpLevels(String ironsVersion,int applications){
      if(applications<0||applications>MAX_STEPS)return OptionalInt.empty();
      return applications==0||"1.20.1-3.16.3".equals(ironsVersion)?OptionalInt.of(0):OptionalInt.empty();
   }
   private static String nativeVersion(){return ModList.get().getModContainerById("irons_spellbooks").map(m->m.getModInfo().getVersion().toString()).orElse("");}
   private static Map<ResourceLocation,Integer> counts(UpgradeData data){
      var counts=new TreeMap<ResourceLocation,Integer>();
      for(var entry:data.upgrades().entrySet()){
         var id=entry.getKey().unwrapKey().orElseThrow().location();if(entry.getValue()<0||counts.putIfAbsent(id,entry.getValue())!=null)throw new IllegalArgumentException("Unresolved upgrade counts");
      }return counts;
   }
   /** Checks one native result without onTake, removed, result extraction, XP changes or inventory delivery. */
   public static ItemStack previewStep(Player player,ItemStack base,ItemStack reagent,ResourceLocation expectedOrb){
      if(player.level().isClientSide||base.isEmpty()||reagent.isEmpty()||expectedOrb==null)throw new IllegalArgumentException("Server orb inputs required");
      var access=player.level().registryAccess();
      if(!OrbUpgrades.resolveOrb(reagent.copy(),access).flatMap(Holder::unwrapKey).map(k->k.location().equals(expectedOrb)).orElse(false))throw new IllegalArgumentException("Reagent does not resolve to the exact goal");
      var before=counts(EquipmentPlanning.upgradesForPlanning(base.copy(),access));var expected=new TreeMap<>(before);
      expected.put(expectedOrb,Math.addExact(expected.getOrDefault(expectedOrb,0),1));
      // Native menus receive an isolated inventory: even constructor-side slot changes
      // must never reach the player's carried stacks during an inspection.
      var menu=new ArcaneAnvilMenu(0,new net.minecraft.world.entity.player.Inventory(player),ContainerLevelAccess.NULL);
      var left=base.copy();left.setCount(1);var right=reagent.copy();right.setCount(1);
      menu.getSlot(0).set(left);menu.getSlot(1).set(right);menu.createResult();var result=menu.getSlot(2).getItem().copy();
      if(result.isEmpty()||result.getItem()!=base.getItem()||result.getCount()!=1||!expected.equals(counts(EquipmentPlanning.upgradesForPlanning(result.copy(),access))))throw new IllegalArgumentException("Native output does not match one exact application");
      return result;
   }
   private static Report unavailable(List<String> lines,String reason){lines.add("UNAVAILABLE: "+reason);return new Report(Status.UNAVAILABLE,0,0,0,OptionalInt.empty(),lines);}
   public static Report describe(Player player,ItemStack original,List<GrimoireBuildPlans.Target> targets,boolean owned){
      var lines=new ArrayList<String>();lines.add("NATIVE ANVIL MATERIAL / XP ROUTE | "+(owned?"this ONE owned variant":"BASE EXAMPLE; not owned completion"));
      try{
         if(player.level().isClientSide||original.isEmpty()||targets.size()>GrimoireBuildPlans.MAX_TARGETS)return unavailable(lines,"server item or goal bounds are unresolved.");
         var candidate=original.copy();candidate.setCount(1);var access=player.level().registryAccess();var item=BuiltInRegistries.ITEM.getKey(candidate.getItem());
         var selected=targets.stream().filter(t->t.kind()==GrimoireBuildPlans.Kind.UPGRADE&&t.id().equals(item)).toList();
         if(selected.isEmpty()){lines.add("No saved exact-orb goals refer to this item.");return new Report(Status.MET,0,0,0,OptionalInt.of(0),lines);}
         var registry=UpgradeOrbTypeRegistry.registryOrThrow(access);var data=EquipmentPlanning.upgradesForPlanning(candidate.copy(),access);
         var main=new ArrayList<ItemStack>();for(int slot=0;slot<36;slot++)main.add(player.getInventory().getItem(slot).copy());var supplies=PlanningOrbSupplies.inspect(main,access);
         var goals=new ArrayList<Goal>();var seen=new HashSet<ResourceLocation>();int applications=0,missing=0;
         for(var goal:selected){
            if(goal.orb()==null||!seen.add(goal.orb())||goal.amount()<1||goal.amount()>64)throw new IllegalArgumentException("Invalid exact orb goal");
            var holder=registry.getHolder(net.minecraft.resources.ResourceKey.create(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY,goal.orb())).orElseThrow();int installed=UpgradeGoalProgress.exactCount(data,goal.orb()),need=Math.max(0,goal.amount()-installed);
            var reagent=OrbUpgrades.reagentExample(holder,access);
            if(need>0&&(reagent.isEmpty()||!OrbUpgrades.resolveOrb(reagent.copy(),access).flatMap(Holder::unwrapKey).map(k->k.location().equals(goal.orb())).orElse(false)))throw new IllegalArgumentException("Missing exact registered reagent example");
            int held=supplies.count(goal.orb());applications=Math.addExact(applications,need);missing=Math.addExact(missing,Math.max(0,need-held));
            goals.add(new Goal(goal.orb(),holder,goal.amount(),installed,need,held,reagent));
         }
         goals.sort(Comparator.comparing((Goal goal)->OrbUpgrades.cap(goal.type().value())>=0).thenComparing(goal->goal.id().toString()));
         lines.add("Additional applications "+applications+" | missing exact-definition reagents in MAIN inventory "+missing);
         lines.add("One application consumes one reagent and returns one upgraded item. Armor, offhand and Curios are never reagent stock here.");
         if(supplies.unsafeStacks()>0)lines.add("Some reagent stacks are unresolved; reported held counts are incomplete lower bounds.");
         for(var goal:goals)lines.add(goal.id()+" | desired "+goal.desired()+" | installed "+goal.installed()+" | add "+goal.need()+" | main have "+goal.held()+" | missing "+Math.max(0,goal.need()-goal.held()));
         if(applications>MAX_STEPS){lines.add("Native step inspection limit "+MAX_STEPS+" exceeded. Requirements above are counted, but the full output sequence is NOT validated.");return new Report(Status.UNAVAILABLE,0,applications,missing,OptionalInt.empty(),lines);}
         var xp=nativeXpLevels(nativeVersion(),applications);
         lines.add(xp.isPresent()?"Installed native Iron 3.16.3 orb path: "+xp.getAsInt()+" XP levels for this sequence. Your current level: "+player.experienceLevel+".":"Native XP cost unknown for the installed Iron version; no affordability claim.");
         lines.add("Order: uncapped native-limit additions first, then capped additions; exact IDs break ties. Each step checks a real Arcane Anvil menu output on disposable copies.");
         int checked=0;
         for(var goal:goals)for(int i=0;i<goal.need();i++){
            try{candidate=previewStep(player,candidate,goal.reagent(),goal.id());checked++;}
            catch(RuntimeException|LinkageError rejected){lines.add("BLOCKED at application "+(checked+1)+" ("+goal.id()+"): native output rejected or was not safely reconcilable. No live items were changed.");return new Report(Status.BLOCKED,checked,applications,missing,xp,lines);}
         }
         lines.add(applications==0?"All saved goal counts are already met on this copy; no new application is needed.":"Validated "+checked+" / "+applications+" native output steps for the registered reagent examples.");
         lines.add("This is not READY/craftable permission: station access, third-party menu patches, exact owned reagent variants and other native restrictions remain authoritative. Missing reagents are not granted; no result is taken and no XP is spent.");
         return new Report(applications==0?Status.MET:Status.VALIDATED,checked,applications,missing,xp,lines);
      }catch(RuntimeException|LinkageError unsupported){return unavailable(lines,"item, reagent, registry or native route data could not be safely inspected. No requirements or outputs are certified.");}
   }
   public static List<String> inspect(Player player,ItemStack candidate,List<GrimoireBuildPlans.Target> targets,boolean owned){
      var item=BuiltInRegistries.ITEM.getKey(candidate.getItem());if(targets.stream().noneMatch(t->t.kind()==GrimoireBuildPlans.Kind.UPGRADE&&t.id().equals(item)))return List.of();
      return describe(player,candidate,targets,owned).lines();
   }
}
