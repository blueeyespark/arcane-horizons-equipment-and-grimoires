package com.blueeyespark.schoolequipment.storage;
import java.util.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
/** Bounded dry-run assignment. No ingredient is consumed until the menu validates the native recipe. */
public final class ArchiveRecipeTransfer {
 private ArchiveRecipeTransfer(){}
 private record Source(int inventory,UUID entry,ItemStack sample,long amount){}
 public record Plan(List<ItemStack> grid,Map<Integer,ItemStack> inventoryAfter,List<BookArchiveData.Withdrawal> withdrawals,int sets){}
 public static Plan plan(Recipe<?> recipe,List<ItemStack> inventory,BookArchiveData.View view,boolean maximum){
  if(recipe==null||view.readOnly()||ArchiveRecipeRoute.of(recipe)==null)return null;
  var predicates=new ArrayList<java.util.function.Predicate<ItemStack>>();var slots=new ArrayList<Integer>();
  if(recipe instanceof SmithingRecipe smith){predicates.add(smith::isTemplateIngredient);predicates.add(smith::isBaseIngredient);predicates.add(smith::isAdditionIngredient);slots.addAll(List.of(0,1,2));}
  else{var ingredients=recipe.getIngredients();if(ingredients.isEmpty()||ingredients.size()>9)return null;int width=recipe instanceof ShapedRecipe shaped?shaped.getWidth():3;
   if(width<1||width>3||recipe instanceof ShapedRecipe shaped&&shaped.getHeight()>3)return null;
   for(int i=0;i<ingredients.size();i++){var ingredient=ingredients.get(i);if(ingredient.isEmpty())continue;int slot=recipe instanceof ShapedRecipe?(i/width)*3+i%width:i;if(slot>=9)return null;predicates.add(ingredient::test);slots.add(slot);}
  }
  var sources=new ArrayList<Source>();for(int i=0;i<Math.min(36,inventory.size());i++){var sample=inventory.get(i);if(!sample.isEmpty()&&BookVaults.storable(sample))sources.add(new Source(i,null,sample.copyWithCount(1),sample.getCount()));}
  for(var e:view.items())sources.add(new Source(-1,e.id(),e.sample(),e.amount()));
  var choices=new ArrayList<int[]>();
  for(var predicate:predicates){var candidates=new ArrayList<Integer>();for(int j=0;j<sources.size();j++)if(predicate.test(sources.get(j).sample().copy()))candidates.add(j);if(candidates.isEmpty())return null;choices.add(candidates.stream().mapToInt(Integer::intValue).toArray());}
  if(slots.isEmpty())return null;Integer[] order=new Integer[slots.size()];for(int i=0;i<order.length;i++)order[i]=i;Arrays.sort(order,Comparator.comparingInt(i->choices.get(i).length));int[] assigned=new int[slots.size()],used=new int[sources.size()],budget={10000};Arrays.fill(assigned,-1);
  if(!assign(0,order,choices,sources,assigned,used,budget))return null;int sets=maximum?64:1;
  for(int i=0;i<used.length;i++)if(used[i]>0)sets=(int)Math.min(sets,sources.get(i).amount()/used[i]);for(int i:assigned)sets=Math.min(sets,Math.min(64,sources.get(i).sample().getMaxStackSize()));if(sets<1)return null;
  var grid=new ArrayList<ItemStack>(Collections.nCopies(9,ItemStack.EMPTY));var after=new LinkedHashMap<Integer,ItemStack>();var withdrawals=new ArrayList<BookArchiveData.Withdrawal>();
  for(int i=0;i<assigned.length;i++){var source=sources.get(assigned[i]);grid.set(slots.get(i),source.sample().copyWithCount(sets));if(source.entry()!=null)withdrawals.add(new BookArchiveData.Withdrawal(source.entry(),sets));}
  for(int i=0;i<used.length;i++)if(used[i]>0&&sources.get(i).inventory()>=0){var source=sources.get(i);var remaining=inventory.get(source.inventory()).copy();remaining.shrink(used[i]*sets);after.put(source.inventory(),remaining);}
  return new Plan(List.copyOf(grid),Collections.unmodifiableMap(after),List.copyOf(withdrawals),sets);
 }
 private static boolean assign(int depth,Integer[] order,List<int[]> choices,List<Source> sources,int[] assigned,int[] used,int[] budget){
  if(depth==order.length)return true;if(--budget[0]<0)return false;int slot=order[depth];for(int source:choices.get(slot))if(used[source]<sources.get(source).amount()){assigned[slot]=source;used[source]++;if(assign(depth+1,order,choices,sources,assigned,used,budget))return true;used[source]--;}assigned[slot]=-1;return false;
 }
}
