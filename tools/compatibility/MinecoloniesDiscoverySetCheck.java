package com.blueeyespark.schoolequipment.compat;
import java.util.*;
public class MinecoloniesDiscoverySetCheck {
 static long comparisons;
 record Key(int item,int damage,int tag){}
 static final class Entry {
  final int item,damage,tag;final boolean ignoreDamage,ignoreTag,checked;
  Entry(int item,int damage,int tag,boolean id,boolean it,boolean checked){this.item=item;this.damage=damage;this.tag=tag;this.ignoreDamage=id;this.ignoreTag=it;this.checked=checked;}
  @Override public int hashCode(){return item;}
  @Override public boolean equals(Object o){comparisons++;return o instanceof Entry e&&item==e.item&&(ignoreDamage||e.ignoreDamage||damage==e.damage)&&(ignoreTag||e.ignoreTag||(checked&&e.checked?tag%7==e.tag%7:tag==e.tag));}
 }
 static Object key(Entry e){return e.ignoreDamage||e.ignoreTag?null:new Key(e.item,e.damage,e.checked?0:e.tag);}
 static Entry value(int tag){return new Entry(1,tag%5,tag,false,false,false);}
 static void require(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 public static void main(String[] args){
  var fast=new MinecoloniesDiscoverySet<Entry>(MinecoloniesDiscoverySetCheck::key);comparisons=0;
  for(int i=0;i<50000;i++)require(fast.add(value(i)),"Unique variant dropped");for(int i=0;i<50000;i++)require(!fast.add(value(i)),"Duplicate accepted");require(fast.size()==50000&&comparisons<=100000,"Index did not avoid collision scans");long indexed=comparisons;
  var baseline=new HashSet<Entry>();comparisons=0;for(int i=0;i<1000;i++)baseline.add(value(i));require(comparisons>100000,"Baseline did not exercise native-style hash collisions");
  var expected=new HashSet<Entry>();var actual=new MinecoloniesDiscoverySet<Entry>(MinecoloniesDiscoverySetCheck::key);var rng=new Random(17);
  for(int i=0;i<2000;i++){var e=value(rng.nextInt(250));switch(rng.nextInt(3)){case 0->require(expected.add(e)==actual.add(e),"Add differs");case 1->require(expected.remove(e)==actual.remove(e),"Remove differs");default->require(expected.contains(e)==actual.contains(e),"Contains differs");}require(expected.size()==actual.size(),"Size differs");}
  var a=new Entry(2,0,15,false,false,true);var b=new Entry(2,0,22,false,false,true);require(actual.add(a)&&!actual.add(b),"Checked NBT comparisons were changed");var wildcard=new Entry(2,0,99,false,true,false);require(actual.contains(wildcard)&&!actual.add(wildcard),"Wildcard lookup changed");
  var reverse=new MinecoloniesDiscoverySet<Entry>(MinecoloniesDiscoverySetCheck::key);require(reverse.add(wildcard)&&!reverse.add(a),"Wildcard-first insertion changed");
  int removed=0;for(var it=actual.iterator();it.hasNext();){it.next();it.remove();removed++;}require(actual.isEmpty()&&removed>0,"Iterator removal differs");fast.clear();require(fast.isEmpty(),"Clear failed");
  System.out.println("PASS: 50,000 distinct tagged variants retained and deduplicated with "+indexed+" comparisons; strict add/remove/contains parity, checked-NBT fallback, wildcard modes, iterator removal and clear verified. Generic algorithm fixture; native runtime acceptance is separate.");
 }
}
