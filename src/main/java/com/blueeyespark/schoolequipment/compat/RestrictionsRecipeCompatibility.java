package com.blueeyespark.schoolequipment.compat;

import com.blueeyespark.schoolequipment.policy.MedievalEquipmentPolicy;
import java.util.Collection;
import java.util.LinkedHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;

/** Scoped to Iron Restrictions' generated manuscripts, preserving every school identity. */
public final class RestrictionsRecipeCompatibility {
    private RestrictionsRecipeCompatibility() {}
    /** Some addon school display names deliberately omit a style colour. */
    public static Object displayColourOrDefault(Object colour) {
        return colour != null ? colour : net.minecraft.network.chat.TextColor.fromRgb(0xFFFFFF);
    }
    public static String schoolRecipePath(ResourceLocation school) {
        return school.getNamespace().equals("irons_spellbooks") ? school.getPath()
            : school.getNamespace() + "/" + school.getPath();
    }
    public static Collection<Recipe<?>> rawSnapshot(RecipeManager manager) {
        return MedievalEquipmentPolicy.rawRecipeSnapshot(manager);
    }
    public static void replaceGenerated(RecipeManager manager, Iterable<? extends Recipe<?>> recipes) {
        var merged = new LinkedHashMap<ResourceLocation, Recipe<?>>();
        int replacements = 0;
        for (Recipe<?> recipe : recipes) {
            var id = recipe.getId();
            if (merged.containsKey(id)) {
                if (!id.getNamespace().equals("irons_restrictions") || !id.getPath().endsWith("_manuscript"))
                    throw new IllegalStateException("Unexpected duplicate recipe outside manuscript integration: " + id);
                replacements++;
            }
            merged.put(id, recipe);
        }
        manager.replaceRecipes(merged.values());
        org.slf4j.LoggerFactory.getLogger("Arcane Horizons").info("AH_RESTRICTIONS_RECIPES_READY {} unique recipes; {} replaced manuscripts", merged.size(), replacements);
    }
}
