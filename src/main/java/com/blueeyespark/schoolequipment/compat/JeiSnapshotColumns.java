package com.blueeyespark.schoolequipment.compat;

import com.google.common.collect.Interner;
import com.google.common.collect.Interners;
import com.google.common.collect.MapMaker;
import java.util.AbstractList;
import java.util.Collection;
import java.util.BitSet;
import java.util.List;
import java.util.Objects;
import java.util.RandomAccess;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Lossless immutable columns for JEI's private count-one ingredient snapshots. */
public final class JeiSnapshotColumns {
 public interface Readable {
  Object arcane$holder();
  CompoundTag arcane$tag();
  Object arcane$newSnapshot(Object holder,CompoundTag tag);
  Object arcane$fromFrozen(Object holder,FrozenTag tag);
  Object arcane$readIngredient();
 }
 private static final String NATIVE="mezz.jei.common.ingredients.itemStacks.NormalizedTypedItemStack";
 private static final Interner<Column> COLUMNS=Interners.newWeakInterner();
 private static final java.util.concurrent.ConcurrentMap<CompoundTag,Integer> TAG_HASHES=new MapMaker().weakKeys().makeMap();
 private static final AtomicBoolean PROBED=new AtomicBoolean();
 private static final AtomicLong LISTS=new AtomicLong(),ROWS=new AtomicLong(),SHARED=new AtomicLong();
 private static volatile boolean detachedReads;
 /** Only captured private snapshot data can obtain this constructor token. */
 public static final class FrozenTag {
  private final CompoundTag tag;
  private FrozenTag(CompoundTag tag){this.tag=tag;}
  public CompoundTag arcane$tag(){return tag;}
 }
 private JeiSnapshotColumns(){}
 public static void enableDetachedReads(){detachedReads=true;}
 public static boolean snapshotEquals(Object left,Object right){
  if(left==right)return true;
  if(!detachedReads)return false;
  if(right==null||left.getClass()!=right.getClass())return false;
  Readable a=(Readable)left,b=(Readable)right;
  return a.arcane$holder()==b.arcane$holder()&&Objects.equals(a.arcane$tag(),b.arcane$tag());
 }
 public static int snapshotHash(Object value){
  if(!detachedReads)return System.identityHashCode(value);
  Readable data=(Readable)value;
  return 31*System.identityHashCode(data.arcane$holder())+frozenHash(data.arcane$tag());
 }
 /** Keys are only private immutable snapshot tags. Weak identity keys never retain a world or inventory tag. */
 private static int frozenHash(Object tag){return tag==null?0:TAG_HASHES.computeIfAbsent((CompoundTag)tag,CompoundTag::hashCode);}
 private static final class Column {
  final boolean identity;final int size,hash;final Object constant;final Object[] values;
  Column(Object[] data,boolean identity){
   this.identity=identity;size=data.length;Object first=data[0];boolean same=true;int h=identity?1231:1237;
   for(Object value:data){if(identity?value!=first:!Objects.equals(value,first))same=false;h=31*h+(identity?System.identityHashCode(value):frozenHash(value));}
   hash=h;constant=same?first:null;values=same?null:data;
  }
  Object at(int index){return values==null?constant:values[index];}
  @Override public int hashCode(){return hash;}
  @Override public boolean equals(Object other){
   if(this==other)return true;
   if(!(other instanceof Column c)||identity!=c.identity||size!=c.size||hash!=c.hash)return false;
   for(int i=0;i<size;i++)if(identity?at(i)!=c.at(i):!Objects.equals(at(i),c.at(i)))return false;
   return true;
  }
 }
 private static final class SnapshotList extends AbstractList<Object> implements RandomAccess {
  final Readable factory;final Column holders,tags;final BitSet missing;final int hash;
  SnapshotList(Readable factory,Column holders,Column tags,BitSet missing,int hash){this.factory=factory;this.holders=holders;this.tags=tags;this.missing=missing.isEmpty()?null:missing;this.hash=hash;}
  @Override public int size(){return tags.size;}
  @Override public Object get(int index){Objects.checkIndex(index,size());return missing!=null&&missing.get(index)?null:factory.arcane$fromFrozen(holders.at(index),new FrozenTag((CompoundTag)tags.at(index)));}
  @Override public int hashCode(){return hash;}
 }
 /** Used only by the native registration index; normal list reads retain every row. */
 public static Object constantIndexHolder(List<?> input){
  return input instanceof SnapshotList list&&list.missing==null&&list.holders.values==null?list.holders.constant:null;
 }
 public static List<?> compactSnapshots(Collection<?> input){
  if(input instanceof SnapshotList list){if(list.missing!=null)throw new NullPointerException("Null ingredient in native role list");return list;}
  return compactFrozen(List.copyOf(input));
 }
 /** Focus-link slots deliberately permit null placeholders; the native caller already copied and froze this list. */
 public static List<?> compactNullableSnapshots(List<?> original){
  if(original instanceof SnapshotList)return original;
  return compactFrozen(original);
 }
 private static List<?> compactFrozen(List<?> original){
  if(!detachedReads||original.size()<64)return original;
  Object[] holders=new Object[original.size()],tags=new Object[original.size()];BitSet missing=new BitSet(original.size());Readable factory=null;int hash=1;
  for(int i=0;i<original.size();i++){
   Object value=original.get(i);
   if(value==null){missing.set(i);hash=31*hash;continue;}
   if(!(value instanceof Readable data)||!value.getClass().getName().equals(NATIVE))return original;
   if(factory==null)factory=data;
   holders[i]=data.arcane$holder();tags[i]=data.arcane$tag();hash=31*hash+value.hashCode();
  }
  Column holderColumn=new Column(holders,true),tagColumn=new Column(tags,false);
  Column sharedHolders=COLUMNS.intern(holderColumn),sharedTags=COLUMNS.intern(tagColumn);
  SnapshotList result=new SnapshotList(factory,sharedHolders,sharedTags,missing,hash);
  if(Boolean.getBoolean("arcane.clientStartupProbe")){
   if(factory!=null&&PROBED.compareAndSet(false,true))probe(original,result);
   long lists=LISTS.incrementAndGet();ROWS.addAndGet(original.size());if(sharedHolders!=holderColumn)SHARED.incrementAndGet();if(sharedTags!=tagColumn)SHARED.incrementAndGet();
   if(lists%250==0)System.out.println("AH_JEI_SNAPSHOT_COLUMNS lists="+lists+" rows_preserved="+ROWS.get()+" repeated_columns_shared="+SHARED.get());
  }
  return result;
 }
 private static void probe(List<?> original,SnapshotList compact){
  if(original.size()!=compact.size()||!original.equals(compact)||!compact.equals(original)||original.hashCode()!=compact.hashCode())throw new IllegalStateException("Snapshot column value/order/hash changed");
  for(int i=0;i<original.size();i++){
   if(original.get(i)==null){if(compact.get(i)!=null)throw new IllegalStateException("Null focus position changed");continue;}
   Readable a=(Readable)original.get(i),b=(Readable)compact.get(i);
   if(a.arcane$holder()!=b.arcane$holder()||!Objects.equals(a.arcane$tag(),b.arcane$tag()))throw new IllegalStateException("Snapshot row changed at "+i);
  }
  int first=-1,middle=-1,last=-1;for(int i=0;i<original.size();i++)if(original.get(i)!=null){if(first<0)first=i;last=i;if(i>=original.size()/2&&middle<0)middle=i;}if(middle<0)middle=first;
  for(int i:new int[]{first,middle,last}){
   Readable row=(Readable)compact.get(i);ItemStack a=(ItemStack)row.arcane$readIngredient(),b=(ItemStack)row.arcane$readIngredient();
   if(a==b||a.getItem()!=b.getItem()||a.getCount()!=b.getCount()||!Objects.equals(a.getTag(),b.getTag()))throw new IllegalStateException("Detached native read changed");
   int count=b.getCount();CompoundTag saved=b.getTag()==null?null:b.getTag().copy();a.setCount(count+1);a.getOrCreateTag().putBoolean("AHJEIColumnMutation",true);
   ItemStack c=(ItemStack)row.arcane$readIngredient();if(c.getCount()!=count||!Objects.equals(c.getTag(),saved)||!Objects.equals(b.getTag(),saved))throw new IllegalStateException("Mutable stack escaped snapshot columns");
  }
  try{compact.set(0,original.get(0));throw new IllegalStateException("Snapshot list mutable");}catch(UnsupportedOperationException expected){}
  if(compactNullableSnapshots(compact)!=compact)throw new IllegalStateException("Snapshot list expanded again");
  System.out.println("AH_JEI_COLUMN_PROBE PASS all "+original.size()+" native rows retain holder identity, complete NBT, order, size, bidirectional list equality and stable hashes; first/middle/last native stack mutations stay detached; list immutable and idempotent");
 }
}
