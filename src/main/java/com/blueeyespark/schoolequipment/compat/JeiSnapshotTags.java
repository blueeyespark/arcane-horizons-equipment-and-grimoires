package com.blueeyespark.schoolequipment.compat;

import com.google.common.collect.Interner;
import com.google.common.collect.Interners;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.nbt.CompoundTag;

/** Only JEI's private defensive tag copies; never item tags or copies handed to callers. */
public final class JeiSnapshotTags {
 private static final Interner<CompoundTag> SNAPSHOTS=Interners.newWeakInterner();
 private static final AtomicBoolean PROBED=new AtomicBoolean();
 private static final AtomicLong QUERIES=new AtomicLong(),HITS=new AtomicLong();
 private JeiSnapshotTags(){}
 public static CompoundTag internDetached(CompoundTag tag){
  if(tag==null)return null;
  CompoundTag value=SNAPSHOTS.intern(tag);
  if(Boolean.getBoolean("arcane.clientStartupProbe")){
   if(PROBED.compareAndSet(false,true))probe();
   long queries=QUERIES.incrementAndGet();if(value!=tag)HITS.incrementAndGet();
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
