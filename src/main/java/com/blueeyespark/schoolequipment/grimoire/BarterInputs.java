package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** One trade's original inputs, sharing precisely the checkout allocation rules. No reservations. */
public final class BarterInputs {
   private BarterInputs() {}
   public record Use(int slot, int count) {}
   public record Plan(int requiredA, int allocatedA, int requiredB, int allocatedB, List<Use> uses, String issue) {
      public Plan { uses = List.copyOf(uses); }
      public int missingA() { return Math.max(0, requiredA - allocatedA); }
      public int missingB() { return Math.max(0, requiredB - allocatedB); }
      public boolean ready() { return issue.isEmpty() && requiredA > 0 && missingA() == 0 && missingB() == 0; }
   }
   public static Plan plan(Player player, ItemStack a, ItemStack b) {
      int requiredA = a.getCount(), requiredB = b.getCount();
      if (a.isEmpty()) return new Plan(0,0,requiredB,0,List.of(),"Primary trade input is missing.");
      try {
         a = a.copy(); b = b.copy();
         int needA = requiredA, needB = requiredB;
         List<Use> uses = new ArrayList<>();
         // Exclusive matches first; reserve scarce NBT-specific matches before shared matches.
         for (int pass=0;pass<2;pass++) for (int slot=0;slot<Math.min(41,player.getInventory().getContainerSize());slot++) {
            if(slot>=36 && slot<40)continue;
            ItemStack stack=player.getInventory().getItem(slot);
            if(stack.isEmpty() || stack.getItem() instanceof MasterGrimoireItem)continue;
            ItemStack copy=stack.copy();
            boolean ma=matches(a,copy), mb=!b.isEmpty() && matches(b,copy);
            if((ma && mb)!=(pass==1))continue;
            int available=copy.getCount(), forA=ma?Math.min(needA,available):0;
            available-=forA;needA-=forA;
            int forB=mb?Math.min(needB,available):0;needB-=forB;
            if(forA+forB>0)uses.add(new Use(slot,forA+forB));
         }
         return new Plan(requiredA,requiredA-needA,requiredB,requiredB-needB,uses,"");
      }catch(RuntimeException | LinkageError unsafeProvider){
         return new Plan(requiredA,0,requiredB,0,List.of(),"Input matching unavailable for this provider; no items are allocated.");
      }
   }
   private static boolean matches(ItemStack required,ItemStack candidate){
      if(!ItemStack.isSameItem(required,candidate))return false;
      if(!required.hasTag())return true;
      ItemStack normalized=candidate.copy();
      if(normalized.getItem().isDamageable(normalized))normalized.setDamageValue(normalized.getDamageValue());
      return normalized.hasTag() && NbtUtils.compareNbt(required.getTag(),normalized.getTag(),false);
   }
}
