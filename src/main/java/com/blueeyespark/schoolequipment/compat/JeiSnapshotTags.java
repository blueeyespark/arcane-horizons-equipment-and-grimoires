package com.blueeyespark.schoolequipment.compat;

import com.google.common.collect.Interner;
import com.google.common.collect.Interners;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Only JEI's private defensive tag copies; never item tags or copies handed to callers. */
public final class JeiSnapshotTags {
 private static final Interner<CompoundTag> SNAPSHOTS=Interners.newWeakInterner();
 private static final Cache<CompoundTag,CompoundTag> SCROLL_COPIES=CacheBuilder.newBuilder().weakKeys()
  .maximumWeight(64L*1024*1024).weigher((CompoundTag source,CompoundTag snapshot)->{
   int size=snapshot.sizeInBytes();return size<0?Integer.MAX_VALUE:Math.max(1024,size);
  }).build();
 private record PendingCopy(CompoundTag source,CompoundTag copy,boolean canonical,boolean memoize){}
 private static final ThreadLocal<PendingCopy> NATIVE_COPY=new ThreadLocal<>();
 private static final AtomicLong COPY_REUSES=new AtomicLong();
 private static final boolean PROBE=Boolean.getBoolean("arcane.clientStartupProbe");
 private static final AtomicBoolean PROBED=new AtomicBoolean();
 private static final AtomicLong QUERIES=new AtomicLong(),HITS=new AtomicLong();
 private JeiSnapshotTags(){}
 /** Only the reviewed count-one TypedItemStack.create call site uses this ingress. */
 public static CompoundTag copyForNormalization(CompoundTag source,ItemStack input){
  return copyForNormalization(source,input.getItem().getClass().getName().equals("io.redspace.ironsspellbooks.item.Scroll"));
 }
 static CompoundTag copyForNormalization(CompoundTag source,boolean memoize){
  NATIVE_COPY.remove();
  if(source==null)return null;
  // A custom Tag implementation keeps both original virtual-copy calls.
  if(source.getClass()!=CompoundTag.class)return source.copy();
  if(memoize){
   CompoundTag previous=SCROLL_COPIES.getIfPresent(source);
   if(previous!=null&&source.equals(previous)){
    NATIVE_COPY.set(new PendingCopy(source,previous,true,true));
    if(PROBE){long hits=COPY_REUSES.incrementAndGet();if(hits==1||hits%1_000_000==0)
     System.out.println("AH_JEI_COPY_SOURCE_REUSE validated_private_scroll_copies="+hits+" full source NBT rechecked");}
    return previous;
   }
  }
  CompoundTag detached=source.copy();NATIVE_COPY.set(new PendingCopy(memoize?source:null,detached,false,memoize));return detached;
 }
 /** A one-shot, already-private native copy may skip the second native copy. */
 public static boolean canReuseOwnedCopy(CompoundTag tag){
  PendingCopy pending=NATIVE_COPY.get();return tag!=null&&pending!=null&&pending.copy()==tag;
 }
 public static void finishNormalization(){NATIVE_COPY.remove();}
 public static void clearSourceCopies(){NATIVE_COPY.remove();SCROLL_COPIES.invalidateAll();SCROLL_COPIES.cleanUp();}
 static long sourceCopyCount(){SCROLL_COPIES.cleanUp();return SCROLL_COPIES.size();}
 public static CompoundTag internDetached(CompoundTag tag){
  PendingCopy pending=NATIVE_COPY.get();NATIVE_COPY.remove();
  if(tag==null)return null;
  boolean owned=pending!=null&&pending.copy()==tag;
  CompoundTag value=owned&&pending.canonical()?tag:SNAPSHOTS.intern(tag);
  if(owned&&pending.memoize()&&!pending.canonical())SCROLL_COPIES.put(pending.source(),value);
  if(PROBE){
   if(PROBED.compareAndSet(false,true))probe();
   long queries=QUERIES.incrementAndGet();if(value!=tag||(owned&&pending.canonical()))HITS.incrementAndGet();
   if(queries%250000==0)System.out.println("AH_JEI_SNAPSHOT_TAGS queries="+queries+" equal_private_snapshots_shared="+HITS.get());
  }
  return value;
 }
 private static void probe(){
  CompoundTag source=new CompoundTag(),nested=new CompoundTag();nested.putInt("value",1);source.put("AHJEISnapshotTest",nested);
  CompoundTag a=internDetached(source.copy()),b=internDetached(source.copy());
  if(a!=b||!a.equals(source))throw new IllegalStateException("Equal private snapshot tags did not share");
  nested.putInt("value",2);if(a.equals(source))throw new IllegalStateException("Source mutation reached private snapshot");
  CompoundTag returned=a.copy();returned.getCompound("AHJEISnapshotTest").putInt("value",3);
  if(returned.equals(a)||internDetached(source.copy())==a)throw new IllegalStateException("Distinct or returned-copy mutation lost");
  if(internDetached(null)!=null)throw new IllegalStateException("Null snapshot changed");
  System.out.println("AH_JEI_SNAPSHOT_PROBE PASS native nested NBT equality, source isolation, distinct values, returned-copy independence and null; weak interner retains no snapshot strongly");
 }
}
