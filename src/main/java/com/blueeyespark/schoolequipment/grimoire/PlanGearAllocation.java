package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Count exact variants once, reserving copies which remain in unchanged equipment slots. */
public final class PlanGearAllocation {
   private PlanGearAllocation(){}
   public static boolean available(Player player,Map<EquipmentSlot,ItemStack> selected){return available(player,selected,Map.of());}
   public static boolean available(Player player,Map<EquipmentSlot,ItemStack> selected,Map<CurioPlanInspection.Address,ItemStack> selectedCurios){
      var needed=new HashMap<String,Long>();var ids=new HashSet<net.minecraft.resources.ResourceLocation>();
      var proposed=new ArrayList<ItemStack>(selected.values());proposed.addAll(selectedCurios.values());
      for(var stack:proposed){
         if(stack==null||stack.isEmpty()||GrimoireLocator.isMaster(stack))throw new IllegalArgumentException("Invalid selected gear");
         ids.add(BuiltInRegistries.ITEM.getKey(stack.getItem()));needed.merge(PlanEquipmentChoices.fingerprint(stack),1L,Long::sum);
      }
      if(needed.isEmpty())return true;
      var owned=new HashMap<String,Long>();
      for(var stack:GrimoireBuildPlans.ownedStacks(player))count(stack,ids,owned);
      var retained=new HashMap<String,Long>();
      for(var slot:EquipmentSlot.values())if(!selected.containsKey(slot))count(player.getItemBySlot(slot),ids,retained);
      for(var slot:CurioPlanInspection.slots(player))if(!selectedCurios.containsKey(slot.address()))count(slot.stack(),ids,retained);
      for(var row:needed.entrySet())if(owned.getOrDefault(row.getKey(),0L)<row.getValue()+retained.getOrDefault(row.getKey(),0L))return false;
      return true;
   }
   private static void count(ItemStack stack,Set<net.minecraft.resources.ResourceLocation> ids,Map<String,Long> counts){
      if(stack.isEmpty()||!ids.contains(BuiltInRegistries.ITEM.getKey(stack.getItem())))return;
      if(stack.getCount()<1||stack.getCount()>stack.getMaxStackSize())throw new IllegalArgumentException("Invalid owned stack count");
      counts.merge(PlanEquipmentChoices.fingerprint(stack),(long)stack.getCount(),Long::sum);
   }
}
