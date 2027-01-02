package com.blueeyespark.schoolequipment.compat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraftforge.registries.ForgeRegistries;

/** Read-only diagnostic, enabled only by the existing disposable-client probe. */
public final class JeiEnchantmentCensus {
 private static final AtomicBoolean REPORTED=new AtomicBoolean();
 private record Row(String id,String type,int max,boolean books){}
 private JeiEnchantmentCensus(){}
 public static void report(){
  if(!REPORTED.compareAndSet(false,true))return;
  Map<String,long[]> groups=new TreeMap<>();var rows=new ArrayList<Row>();
  for(var e:ForgeRegistries.ENCHANTMENTS.getValues()){
   String type=e.getClass().getName(),id=String.valueOf(ForgeRegistries.ENCHANTMENTS.getKey(e));int max=e.getMaxLevel();boolean books=e.isAllowedOnBooks();
   long[] group=groups.computeIfAbsent(type,key->new long[4]);group[0]++;if(books)group[1]++;group[2]+=Math.max(0,max);group[3]=Math.max(group[3],max);rows.add(new Row(id,type,max,books));
  }
  System.out.println("AH_JEI_ENCHANTMENT_CENSUS entries="+rows.size()+" classes="+groups.size());
  groups.forEach((type,g)->System.out.println("AH_JEI_ENCHANTMENT_CLASS "+type+" count="+g[0]+" book_eligible="+g[1]+" sum_levels="+g[2]+" max="+g[3]));
  rows.stream().sorted(Comparator.comparingInt(Row::max).reversed()).limit(16).forEach(e->System.out.println("AH_JEI_ENCHANTMENT_TOP "+e.id()+" max="+e.max()+" books="+e.books()+" class="+e.type()));
 }
}
