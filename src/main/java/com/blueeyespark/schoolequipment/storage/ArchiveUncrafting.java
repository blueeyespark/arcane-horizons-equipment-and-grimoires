package com.blueeyespark.schoolequipment.storage;

import java.util.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.GameRules;

/** Reverse-crafting preview. Tag representatives are visible choices, never a claim of original provenance. */
public final class ArchiveUncrafting {
   /** Native default tags (for example Damage:0 on a new tool) are not custom item data. */
   public static boolean plain(ItemStack stack){
      if(!BookVaults.storable(stack))return false;if(BookServices.plain(stack,stack.getItem()))return true;
      var baseline=new ItemStack(stack.getItem(),stack.getCount());return BookVaults.storable(baseline)&&stack.save(new net.minecraft.nbt.CompoundTag()).equals(baseline.save(new net.minecraft.nbt.CompoundTag()));
   }
   public record Plan(ResourceLocation recipe,int cost,List<ItemStack> ingredients){
      public Plan{ingredients=ingredients.stream().map(ItemStack::copy).toList();}
      @Override public List<ItemStack> ingredients(){return ingredients.stream().map(ItemStack::copy).toList();}
   }
   public static List<Plan> plans(Player player,ItemStack source){
      if(!plain(source))return List.of();var found=new ArrayList<Plan>();
      for(var recipe:player.level().getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)){
         if(found.size()>=64)break;
         try{
            if(!(recipe instanceof ShapedRecipe)&&!(recipe instanceof ShapelessRecipe)||recipe.isSpecial())continue;
            if(player.level().getGameRules().getBoolean(GameRules.RULE_LIMITED_CRAFTING)&&player instanceof net.minecraft.server.level.ServerPlayer server&&!server.getRecipeBook().contains(recipe))continue;
            var result=recipe.getResultItem(player.level().registryAccess());if(!plain(result)||!ItemStack.isSameItemSameTags(source,result)||source.getCount()<result.getCount())continue;
            var input=new TransientCraftingContainer(new AbstractContainerMenu(null,-1){public boolean stillValid(Player p){return false;}public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}},3,3);
            var ingredients=recipe.getIngredients();if(ingredients.isEmpty()||ingredients.size()>9)continue;
            int width=recipe instanceof ShapedRecipe shape?shape.getWidth():3;boolean usable=true;
            for(int i=0;i<ingredients.size();i++){
               var ingredient=ingredients.get(i);if(ingredient.isEmpty())continue;
               var selected=representative(source,ingredient);if(selected.isEmpty()){usable=false;break;}
               input.setItem(i/width*3+i%width,selected);
            }
            if(!usable||!recipe.matches(input,player.level()))continue;
            var assembled=recipe.assemble(input,player.level().registryAccess());if(!ItemStack.matches(assembled,result)||!assembled.isItemEnabled(player.level().enabledFeatures()))continue;
            boolean leftovers=false;for(var rest:recipe.getRemainingItems(input))if(!rest.isEmpty())leftovers=true;
            if(leftovers)continue;var recovered=new ArrayList<ItemStack>();for(int i=0;i<9;i++)if(!input.getItem(i).isEmpty())recovered.add(input.getItem(i).copy());
            if(!recovered.isEmpty())found.add(new Plan(recipe.getId(),result.getCount(),recovered));
         }catch(RuntimeException|LinkageError unsupported){/* Provider-specific reverse rules require an explicit integration. */}
      }
      found.sort(Comparator.comparing(p->p.recipe().toString()));return List.copyOf(found);
   }
   /** Prefer the output's named material (oak stairs -> oak planks), then a stable registered choice. */
   private static ItemStack representative(ItemStack source,Ingredient ingredient){
      var sourceId=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(source.getItem());String stem=sourceId.getPath().split("_")[0];
      return Arrays.stream(ingredient.getItems()).filter(s->plain(s)&&ingredient.test(s.copy()))
         .sorted(Comparator.<ItemStack>comparingInt(s->{var id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem());return id.getNamespace().equals(sourceId.getNamespace())&&id.getPath().startsWith(stem+"_")?0:id.toString().equals("minecraft:oak_planks")?1:id.getNamespace().equals("minecraft")?2:3;})
            .thenComparing(s->net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString()))
         .findFirst().map(s->s.copyWithCount(1)).orElse(ItemStack.EMPTY);
   }
   public static UUID token(ItemStack source,List<ItemStack> preview,int cost,int position){
      var tag=new net.minecraft.nbt.CompoundTag();tag.put("Source",source.save(new net.minecraft.nbt.CompoundTag()));tag.putInt("Cost",cost);tag.putInt("Position",position);var list=new net.minecraft.nbt.ListTag();for(var item:preview)list.add(item.save(new net.minecraft.nbt.CompoundTag()));tag.put("Preview",list);return UUID.nameUUIDFromBytes(tag.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
   }
   private ArchiveUncrafting(){}
}
