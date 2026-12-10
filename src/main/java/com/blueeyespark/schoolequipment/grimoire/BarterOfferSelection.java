package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.resources.ResourceLocation;

/** Offer identity is profession/tier/slot/token, never a result name or filtered row index. */
public final class BarterOfferSelection {
   private BarterOfferSelection() {}
   public static String searchText(String name,ResourceLocation item,String providerName){
      return (name+" "+item+" "+providerName).toLowerCase(Locale.ROOT);
   }
   public static VillagerInsightMarket.Entry current(VillagerInsightMarket.Entry expected, ResourceLocation profession,
                                                      List<VillagerInsightMarket.Entry> entries) {
      if(!expected.profession().equals(profession))return null;
      return entries.stream().filter(e->e.profession().equals(profession) && e.level()==expected.level()
         && e.slot()==expected.slot() && e.token().equals(expected.token())).findFirst().orElse(null);
   }
   public static final class Page {
      private ResourceLocation profession;
      private String query="";
      private int offset;
      private List<VillagerInsightMarket.Entry> entries=List.of();
      public void clear(){entries=List.of();}
      public void paint(ResourceLocation profession,String query,int offset,List<VillagerInsightMarket.Entry> entries){
         this.profession=profession;this.query=query;this.offset=offset;this.entries=List.copyOf(entries);
      }
      public VillagerInsightMarket.Entry choose(ResourceLocation profession,String query,int offset,int row){
         if(!Objects.equals(this.profession,profession) || !this.query.equals(query) || this.offset!=offset || row<0 || row>=entries.size())return null;
         return entries.get(row);
      }
   }
}
