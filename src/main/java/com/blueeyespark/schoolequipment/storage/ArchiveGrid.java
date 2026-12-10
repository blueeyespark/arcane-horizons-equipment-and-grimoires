package com.blueeyespark.schoolequipment.storage;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;

/** Pure view projection. View order never changes persistent entry identities or quantities. */
public final class ArchiveGrid {
   public static final int COLUMNS=9,ROWS=6,PAGE_SIZE=COLUMNS*ROWS;
   public enum Sort { NAME, QUANTITY, MOD }
   public record Page(int row,int total,List<BookArchiveData.Item> items){public Page{items=List.copyOf(items);}}
   private ArchiveGrid(){}
   public static int maxRow(int total){return Math.max(0,(total+COLUMNS-1)/COLUMNS-ROWS);}
   public static int readingKey(int key,int row,int total){
      int max=maxRow(total),current=Math.max(0,Math.min(row,max));
      return switch(key){case 266->Math.max(0,current-ROWS);case 267->Math.min(max,current+ROWS);case 268->0;case 269->max;default->current;};
   }
   public static Page page(BookArchiveData.View view,String query,Sort sort,int row){
      var items=new ArrayList<BookArchiveData.Item>();
      var namespaces=new ArrayList<String>();var tags=new ArrayList<String>();var plain=new ArrayList<String>();
      String filter=query==null?"":query.trim().toLowerCase(Locale.ROOT);
      for(String word:filter.split("\\s+")){if(word.startsWith("@"))namespaces.add(word.substring(1));else if(word.startsWith("#"))tags.add(word.substring(1));else if(!word.isEmpty())plain.add(word);}
      String words=String.join(" ",plain);
      for(var item:view.items()){
         var sample=item.sample();String namespace=BuiltInRegistries.ITEM.getKey(sample.getItem()).getNamespace();
         if(namespaces.stream().anyMatch(term->!namespace.contains(term)))continue;
         if(tags.stream().anyMatch(term->sample.getTags().noneMatch(tag->tag.location().toString().contains(term))))continue;
         if(VaultSearch.matches(sample,words))items.add(item);
      }
      Comparator<BookArchiveData.Item> byName=Comparator.comparing(item->{try{return item.sample().getHoverName().getString().toLowerCase(Locale.ROOT);}catch(RuntimeException|LinkageError unavailable){return BuiltInRegistries.ITEM.getKey(item.sample().getItem()).toString();}});
      Comparator<BookArchiveData.Item> order=switch(sort){case NAME->byName;case QUANTITY->Comparator.comparingLong(BookArchiveData.Item::amount).reversed().thenComparing(byName);case MOD->Comparator.comparing((BookArchiveData.Item i)->BuiltInRegistries.ITEM.getKey(i.sample().getItem()).getNamespace()).thenComparing(byName);};
      items.sort(order.thenComparing(i->i.id().toString()));int first=Math.max(0,Math.min(row,maxRow(items.size())));int start=first*COLUMNS;
      return new Page(first,items.size(),items.subList(Math.min(start,items.size()),Math.min(start+PAGE_SIZE,items.size())));
   }
}
