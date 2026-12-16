package com.blueeyespark.schoolequipment.mixin;

import com.blueeyespark.schoolequipment.policy.MedievalEquipmentPolicy;
import com.mojang.datafixers.util.Pair;
import java.util.*;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Filter views/lookups only. The original recipe maps stay intact for toggling off. */
@Mixin(RecipeManager.class)
public abstract class MedievalRecipePolicyMixin {
    @Inject(method = {
        "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
        "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;",
        "byKey(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;",
        "m_44015_(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
        "m_220248_(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;",
        "m_44043_(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;"
    }, at = @At("RETURN"), cancellable = true, require = 1, remap = false)
    private void arcane$filterOptionalRecipe(CallbackInfoReturnable<Optional<?>> callback) {
        Optional<?> result = callback.getReturnValue();
        if (result == null || result.isEmpty() || !MedievalEquipmentPolicy.effectiveSnapshot().enabled()) return;
        Object value = result.get();
        if (value instanceof Pair<?, ?> pair) value = pair.getSecond();
        if (value instanceof Recipe<?> recipe && MedievalEquipmentPolicy.isRecipeBlocked(recipe)) callback.setReturnValue(Optional.empty());
    }
    @Inject(method = {
        "getRecipes()Ljava/util/Collection;",
        "getAllRecipesFor(Lnet/minecraft/world/item/crafting/RecipeType;)Ljava/util/List;",
        "getRecipesFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Ljava/util/List;",
        "m_44051_()Ljava/util/Collection;",
        "m_44013_(Lnet/minecraft/world/item/crafting/RecipeType;)Ljava/util/List;",
        "m_44056_(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/Container;Lnet/minecraft/world/level/Level;)Ljava/util/List;"
    }, at = @At("RETURN"), cancellable = true, require = 1, remap = false)
    private void arcane$filterRecipeViews(CallbackInfoReturnable<Object> callback) {
        if (!MedievalEquipmentPolicy.effectiveSnapshot().enabled() || !(callback.getReturnValue() instanceof Collection<?> recipes)) return;
        var filtered = new ArrayList<Object>(recipes.size());
        for (Object value : recipes) if (!(value instanceof Recipe<?> recipe) || !MedievalEquipmentPolicy.isRecipeBlocked(recipe)) filtered.add(value);
        if (filtered.size() != recipes.size()) callback.setReturnValue(filtered);
    }
}
