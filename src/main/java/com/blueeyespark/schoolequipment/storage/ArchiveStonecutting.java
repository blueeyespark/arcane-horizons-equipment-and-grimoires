package com.blueeyespark.schoolequipment.storage;
import java.util.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.SimpleContainer;
import net.minecraft.resources.ResourceLocation;
public final class ArchiveStonecutting {
   public record Plan(ResourceLocation recipe,ItemStack output,UUID token){public Plan{output=output.copy();}@Override public ItemStack output(){return output.copy();}}
   public static List<Plan> plans(Player actor,ItemStack input){
      if(input.isEmpty()||!BookVaults.storable(input))return List.of();var plans=new ArrayList<Plan>();var container=new SimpleContainer(input.copy());
      for(var recipe:actor.level().getRecipeManager().getRecipesFor(RecipeType.STONECUTTING,container,actor.level()))try{
         var output=recipe.assemble(container,actor.level().registryAccess());if(!BookVaults.storable(output)||!output.isItemEnabled(actor.level().enabledFeatures()))continue;
         plans.add(new Plan(recipe.getId(),output,ArchiveUncrafting.token(input,List.of(output),1,recipe.getId().toString().hashCode())));
      }catch(RuntimeException|LinkageError unsupported){}plans.sort(Comparator.comparing(p->p.recipe().toString()));return List.copyOf(plans.subList(0,Math.min(64,plans.size())));
   }
   private ArchiveStonecutting(){}
}
