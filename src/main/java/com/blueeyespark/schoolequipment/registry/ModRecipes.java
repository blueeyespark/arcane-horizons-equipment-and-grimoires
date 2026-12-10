package com.blueeyespark.schoolequipment.registry;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.recipe.MasterGrimoireRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRecipes {
   public static final DeferredRegister<RecipeType<?>> TYPES =
      DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, ArcaneHorizons.MODID);
   public static final RegistryObject<RecipeType<MasterGrimoireRecipe>> MASTER_GRIMOIRE_RITUAL =
      TYPES.register("master_grimoire_ritual", () -> new RecipeType<MasterGrimoireRecipe>() {
         @Override public String toString() { return ArcaneHorizons.MODID + ":master_grimoire_ritual"; }
      });
   public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
      DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, ArcaneHorizons.MODID);

   public static final RegistryObject<RecipeSerializer<MasterGrimoireRecipe>> MASTER_GRIMOIRE =
      SERIALIZERS.register("master_grimoire", () -> new SimpleCraftingRecipeSerializer<>(MasterGrimoireRecipe::new));

   private ModRecipes() {
   }
}
