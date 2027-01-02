package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.world.item.ItemStack;

/** Fast index for MineColonies' temporary discovery set; native equals remains authoritative. */
public final class MinecoloniesDiscoverySet<T> extends AbstractSet<T> {
 private final Map<Object,List<T>> buckets=new LinkedHashMap<>();
 private final Function<T,Object> keys;
 private int count;
 public MinecoloniesDiscoverySet(){this(value->nativeKey(value));}
 public MinecoloniesDiscoverySet(Function<T,Object> keys){this.keys=keys;}
 @Override public int size(){return count;}
 @SuppressWarnings("unchecked") private Object key(Object value){try{return keys.apply((T)value);}catch(ClassCastException e){return null;}}
 private List<T> candidates(Object key){if(key==null){List<T> all=new ArrayList<>();buckets.values().forEach(all::addAll);return all;}List<T> values=new ArrayList<>(buckets.getOrDefault(key,List.of()));values.addAll(buckets.getOrDefault(null,List.of()));return values;}
 @Override public boolean add(T value){Object key=key(value);for(T existing:candidates(key))if(Objects.equals(value,existing))return false;buckets.computeIfAbsent(key,ignored->new ArrayList<>()).add(value);count++;return true;}
 @Override public boolean contains(Object value){for(T existing:candidates(key(value)))if(Objects.equals(value,existing))return true;return false;}
 @Override public boolean remove(Object value){for(T existing:candidates(key(value)))if(Objects.equals(value,existing)){for(var it=buckets.values().iterator();it.hasNext();){var bucket=it.next();for(int i=0;i<bucket.size();i++)if(bucket.get(i)==existing){bucket.remove(i);count--;if(bucket.isEmpty())it.remove();return true;}}}return false;}
 @Override public void clear(){buckets.clear();count=0;}
 @Override public Iterator<T> iterator(){List<T> snapshot=new ArrayList<>();buckets.values().forEach(snapshot::addAll);var iterator=snapshot.iterator();return new Iterator<>(){T last;boolean removable;public boolean hasNext(){return iterator.hasNext();}public T next(){last=iterator.next();removable=true;return last;}public void remove(){if(!removable)throw new IllegalStateException();MinecoloniesDiscoverySet.this.remove(last);removable=false;}};}
 private record Key(int item,int damage,int tag){}
 private record Access(Method stack,Field damage,Field nbt,Field checked){}
 private static final ClassValue<Access> ACCESS=new ClassValue<>(){
  @Override protected Access computeValue(Class<?> type){
   try{
    if(!type.getName().equals("com.minecolonies.api.crafting.ItemStorage"))return new Access(null,null,null,null);
    Field damage=type.getDeclaredField("shouldIgnoreDamageValue"),nbt=type.getDeclaredField("shouldIgnoreNBTValue");damage.setAccessible(true);nbt.setAccessible(true);
    Class<?> utils=Class.forName("com.minecolonies.api.util.ItemStackUtils",false,type.getClassLoader());Field checked=utils.getDeclaredField("CHECKED_NBT_KEYS");checked.setAccessible(true);
    return new Access(type.getMethod("getItemStack"),damage,nbt,checked);
   }catch(ReflectiveOperationException e){return new Access(null,null,null,null);}
  }
 };
 private static Object nativeKey(Object value){
  if(value==null)return null;Access access=ACCESS.get(value.getClass());if(access.stack()==null)return null;
  try{
   // Wildcard comparison modes and unknown subclasses retain a full native search.
   if(access.damage().getBoolean(value)||access.nbt().getBoolean(value))return null;
   Object raw=access.stack().invoke(value);if(!(raw instanceof ItemStack stack))return null;
   if(stack.isEmpty())return new Key(0,0,0);
   Map<?,?> checked=(Map<?,?>)access.checked().get(null);
   // Registered CheckedNbtKey comparators can ignore tag fields: retain their
   // native comparison in the item/damage bucket rather than hashing full NBT.
   int tag=checked.containsKey(stack.getItem())?0:Objects.hashCode(stack.getTag());
   return new Key(System.identityHashCode(stack.getItem()),stack.getDamageValue(),tag);
  }catch(ReflectiveOperationException|RuntimeException e){return null;}
 }
}
