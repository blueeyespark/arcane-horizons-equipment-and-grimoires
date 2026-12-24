package com.blueeyespark.schoolequipment.compat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Construction-local sharing of equal, detached JEI display results, never gameplay inventory. */
public final class JeiGrindstoneOutputs extends ArrayList<Object> {
 private static final java.util.concurrent.atomic.AtomicBoolean PROBED=new java.util.concurrent.atomic.AtomicBoolean();
 private final Map<CompoundTag,ItemStack> results=new HashMap<>();
 private long calls,hits;
 public static ItemStack share(ItemStack stack,Object recipes){
  if(!(recipes instanceof JeiGrindstoneOutputs index)||stack.isEmpty())return stack;
  if(Boolean.getBoolean("arcane.clientStartupProbe")&&PROBED.compareAndSet(false,true))probe(stack);
  index.calls++;
  try{
   CompoundTag key=stack.serializeNBT();ItemStack previous=index.results.get(key);
   if(previous!=null&&ItemStack.matches(previous,stack)&&previous.areCapsCompatible(stack)&&stack.areCapsCompatible(previous)&&previous.serializeNBT().equals(key)){
    index.hits++;return previous;
   }
   if(previous==null&&index.results.size()<32768)index.results.put(key.copy(),stack);
  }catch(RuntimeException ignored){/* An uncooperative provider retains its original detached result. */}
  return stack;
 }
 private static void probe(ItemStack sample){
  var cache=new JeiGrindstoneOutputs();ItemStack a=sample.copy(),b=sample.copy();
  if(share(a,cache)!=a||share(b,cache)!=a)throw new IllegalStateException("Equal detached grindstone outputs did not share");
  ItemStack tag=sample.copy();tag.getOrCreateTag().putBoolean("AHJEITest",true);
  if(share(tag,cache)!=tag)throw new IllegalStateException("Distinct output NBT lost");
  ItemStack count=sample.copy();count.setCount(sample.getCount()+1);
  if(share(count,cache)!=count)throw new IllegalStateException("Distinct output count lost");
  a.getOrCreateTag().putBoolean("AHJEIMutated",true);ItemStack fresh=sample.copy();
  if(share(fresh,cache)!=fresh)throw new IllegalStateException("Mutated display reused");
  var separate=new JeiGrindstoneOutputs();ItemStack isolated=sample.copy();
  if(share(isolated,separate)!=isolated)throw new IllegalStateException("Cross-build cache retained");
  cache.stream().close();if(!cache.results.isEmpty())throw new IllegalStateException("Construction cache not released");
  System.out.println("AH_JEI_GRINDSTONE_OUTPUT_PROBE PASS native ItemStack copies, full NBT/capability serialization and compatibility, differing tags/counts, mutation fallback, build isolation and cache release; sample="+sample.getItem());
 }
 @Override public Stream<Object> stream(){
  if(Boolean.getBoolean("arcane.clientStartupProbe"))System.out.println("AH_JEI_GRINDSTONE_OUTPUTS calls="+calls+" equal_results_shared="+hits+" unique_results="+results.size()+" recipes="+size());
  results.clear(); // The native returned recipe stream owns results from here; no cross-reload cache.
  return super.stream();
 }
}
