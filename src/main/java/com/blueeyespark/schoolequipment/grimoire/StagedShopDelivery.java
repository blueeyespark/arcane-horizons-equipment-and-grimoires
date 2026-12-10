package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Native stack compatibility and item limits are inspected before any payment or live mutation. */
public final class StagedShopDelivery {
   private StagedShopDelivery(){}
   public static final class Plan {
      private final Inventory inventory;
      private final Map<Integer,ItemStack> replacements;
      private boolean committed;
      private Plan(Inventory inventory,Map<Integer,ItemStack> replacements){this.inventory=inventory;this.replacements=replacements;}
      /** Called once, immediately after staging payment on the same server thread. No providers are queried. */
      public void commit(){
         if(committed)throw new IllegalStateException("Delivery plan was already consumed");
         committed=true;replacements.forEach(inventory::setItem);inventory.setChanged();
      }
   }
   public static Optional<Plan> prepare(Player player,List<ItemStack> rewards){
      if(rewards==null||rewards.isEmpty()||rewards.size()>16)return Optional.empty();
      Inventory inventory=player.getInventory();int containerLimit=Math.min(64,inventory.getMaxStackSize());
      if(containerLimit<1)return Optional.empty();
      Map<Integer,ItemStack> replacements=new LinkedHashMap<>();
      for(ItemStack original:rewards){
         if(original==null||original.isEmpty()||GrimoireLocator.isMaster(original))return Optional.empty();
         ItemStack pending=original.copy();int itemLimit=Math.min(containerLimit,pending.getMaxStackSize());
         if(itemLimit<1)return Optional.empty();
         // Forge's isSameItemSameTags includes native capability compatibility.
         for(int slot=0;slot<36&&!pending.isEmpty();slot++){
            ItemStack existing=replacements.getOrDefault(slot,inventory.getItem(slot));
            if(existing.isEmpty()||!ItemStack.isSameItemSameTags(existing,pending))continue;
            int limit=Math.min(itemLimit,existing.getMaxStackSize());int room=Math.max(0,limit-existing.getCount());
            if(room==0)continue;int moved=Math.min(room,pending.getCount());
            ItemStack merged=existing.copy();merged.grow(moved);replacements.put(slot,merged);pending.shrink(moved);
         }
         for(int slot=0;slot<36&&!pending.isEmpty();slot++){
            ItemStack existing=replacements.getOrDefault(slot,inventory.getItem(slot));if(!existing.isEmpty())continue;
            int moved=Math.min(itemLimit,pending.getCount());ItemStack placed=pending.copy();placed.setCount(moved);
            replacements.put(slot,placed);pending.shrink(moved);
         }
         if(!pending.isEmpty())return Optional.empty();
      }
      return Optional.of(new Plan(inventory,replacements));
   }
}
