package com.blueeyespark.schoolequipment.research;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/** A local display observation only; transaction authority stays with the server. */
public final class ShopInventoryObservation {
   private List<ItemStack> previous=List.of();
   public boolean observe(List<ItemStack> current){
      List<ItemStack> next=new ArrayList<>(current.size());
      for(var stack:current){try{next.add(stack==null?ItemStack.EMPTY:stack.copy());}catch(RuntimeException|LinkageError unsafe){next.add(ItemStack.EMPTY);}}
      boolean changed=next.size()!=previous.size();
      if(!changed)for(int i=0;i<next.size();i++)if(!matches(previous.get(i),next.get(i))){changed=true;break;}
      previous=List.copyOf(next);return changed;
   }
   public static boolean matches(ItemStack expected,ItemStack actual){try{return expected!=null&&actual!=null&&ItemStack.matches(expected,actual);}catch(RuntimeException|LinkageError unsafe){return false;}}
}
