package com.blueeyespark.schoolequipment.storage;
import java.util.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.entity.player.Player;
/** Plans exact recipe-output custody before a browser-assisted reverse preview. Never creates ingredients. */
public final class ArchiveRecoveryTransfer {
 public record Plan(ItemStack input,Map<Integer,ItemStack> inventoryAfter,List<BookArchiveData.Withdrawal> withdrawals){}
 private ArchiveRecoveryTransfer(){}
 public static Plan plan(Player player,CraftingRecipe recipe,List<ItemStack> inventory,BookArchiveData.View view,boolean maximum){
  if(view.readOnly())return null;
  var output=recipe.getResultItem(player.level().registryAccess());
  if(output.isEmpty()||!ArchiveUncrafting.plain(output)||ArchiveUncrafting.plans(player,output).stream().noneMatch(p->p.recipe().equals(recipe.getId())))return null;
  long available=0;for(int i=0;i<Math.min(36,inventory.size());i++)if(ItemStack.isSameItemSameTags(output,inventory.get(i)))available+=inventory.get(i).getCount();
  for(var entry:view.items())if(ItemStack.isSameItemSameTags(output,entry.sample()))available+=Math.min(64,entry.amount());
  int cost=output.getCount(),limit=Math.min(64,output.getMaxStackSize());if(cost<1||cost>limit)return null;int amount=maximum?(int)Math.min(available,limit)/cost*cost:cost;
  if(amount<cost||available<amount)return null;
  int remaining=amount;var after=new LinkedHashMap<Integer,ItemStack>();var withdrawals=new ArrayList<BookArchiveData.Withdrawal>();
  for(int i=0;i<Math.min(36,inventory.size())&&remaining>0;i++)if(ItemStack.isSameItemSameTags(output,inventory.get(i))){var stack=inventory.get(i).copy();int take=Math.min(remaining,stack.getCount());stack.shrink(take);after.put(i,stack);remaining-=take;}
  for(var entry:view.items())if(remaining>0&&ItemStack.isSameItemSameTags(output,entry.sample())){int take=(int)Math.min(remaining,entry.amount());withdrawals.add(new BookArchiveData.Withdrawal(entry.id(),take));remaining-=take;}
  return remaining==0?new Plan(output.copyWithCount(amount),Collections.unmodifiableMap(after),List.copyOf(withdrawals)):null;
 }
}
