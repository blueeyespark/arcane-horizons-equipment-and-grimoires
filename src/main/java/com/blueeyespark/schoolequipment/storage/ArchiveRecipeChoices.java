package com.blueeyespark.schoolequipment.storage;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

/** Native matching only. Choosing a recipe never assembles or consumes a crafting result. */
public final class ArchiveRecipeChoices {
   public static final int MAX_CHOICES=64;
   private ArchiveRecipeChoices(){}
   /** Native ResultSlot selects its own remainder recipe; expose alternatives only when their remainders agree. */
   public static boolean sameRemainders(List<ItemStack> left,List<ItemStack> right){
      if(left.size()!=right.size())return false;
      for(int i=0;i<left.size();i++)if(!left.get(i).save(new CompoundTag()).equals(right.get(i).save(new CompoundTag())))return false;
      return true;
   }
   public static List<CraftingRecipe> matching(Collection<CraftingRecipe> recipes,CraftingContainer inputs,Level level,List<ItemStack> nativeRemainders){
      var result=new ArrayList<CraftingRecipe>();var seen=new HashSet<ResourceLocation>();
      for(var recipe:recipes){
         try{if(recipe!=null&&recipe.getId()!=null&&!seen.contains(recipe.getId())&&recipe.matches(inputs,level)&&sameRemainders(recipe.getRemainingItems(inputs),nativeRemainders)){result.add(recipe);seen.add(recipe.getId());if(result.size()==MAX_CHOICES)break;}}
         catch(RuntimeException|LinkageError unavailable){/* An unsupported matcher cannot grant a result or hide other valid candidates. */}
      }return List.copyOf(result);
   }
   public static int selected(List<CraftingRecipe> recipes,ResourceLocation id){for(int i=0;i<recipes.size();i++)if(recipes.get(i).getId().equals(id))return i;return recipes.isEmpty()?-1:0;}
}
