package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Read-only class-local provenance. A compatible unabsorbed item is never a recorded source. */
public final class SourceLibraryCatalog {
   private SourceLibraryCatalog(){}
   public record Source(ResourceLocation item,List<ResourceLocation> spells){public Source{spells=List.copyOf(spells);}}
   public static List<Source> rows(ItemStack book,ResourceLocation school){
      if(school==null)return List.of();
      Map<ResourceLocation,Set<ResourceLocation>> recorded=new TreeMap<>(Comparator.comparing(ResourceLocation::toString));
      for(var entry:GrimoireCatalog.entries(book,school))for(var item:GrimoireData.sourceItemsForSpell(book,school,entry.id()))
         recorded.computeIfAbsent(item,key->new TreeSet<>(Comparator.comparing(ResourceLocation::toString))).add(entry.id());
      return recorded.entrySet().stream().map(entry->new Source(entry.getKey(),List.copyOf(entry.getValue()))).toList();
   }
}
