package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/** Session-local observed availability, not a background stock scanner or reservation. */
public final class WishAvailabilityTracker{
   private Set<ResourceLocation> wanted=Set.of();
   private final Map<ResourceLocation,Set<ResourceLocation>> observed=new LinkedHashMap<>();
   public void setWanted(List<ResourceLocation> items){
      Set<ResourceLocation> next=Set.copyOf(items);
      if(!next.equals(wanted)){wanted=next;observed.clear();}
   }
   public List<ResourceLocation> observe(ResourceLocation profession,List<VillagerInsightMarket.Entry> entries){
      Set<ResourceLocation> available=new TreeSet<>(Comparator.comparing(ResourceLocation::toString));
      for(var e:entries)if(e.profession().equals(profession) && e.maxUses()>0 && e.inStock() && !e.result().isEmpty()){
         var id=BuiltInRegistries.ITEM.getKey(e.result().getItem());if(wanted.contains(id))available.add(id);
      }
      var previous=observed.get(profession);
      if(previous==null && observed.size()>=64)observed.remove(observed.keySet().iterator().next());
      observed.put(profession,Set.copyOf(available));
      if(previous==null)return List.of(); // First view establishes a baseline; never spam on opening.
      available.removeAll(previous);return List.copyOf(available);
   }
}
