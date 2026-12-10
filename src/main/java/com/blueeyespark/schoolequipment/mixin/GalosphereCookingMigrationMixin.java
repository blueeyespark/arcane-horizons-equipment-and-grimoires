package com.blueeyespark.schoolequipment.mixin;

import com.blueeyespark.schoolequipment.compat.GalosphereCookingMigration;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Runs before recipe deserialization, on both dedicated and integrated servers. */
@Mixin(RecipeManager.class)
public abstract class GalosphereCookingMigrationMixin {
   @ModifyVariable(method = {
         "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
         "m_5787_(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V"
      }, at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 1, remap = false)
   private Map<ResourceLocation, JsonElement> ah$migrateRenamedGalosphereCooking(Map<ResourceLocation, JsonElement> recipes) {
      Map<ResourceLocation, JsonElement> result = null;
      for (var entry : recipes.entrySet()) {
         JsonElement migrated = GalosphereCookingMigration.migrate(entry.getKey().toString(), entry.getValue(),
               id -> ForgeRegistries.ITEMS.containsKey(new ResourceLocation(id)));
         if (migrated == entry.getValue()) continue;
         if (result == null) result = new LinkedHashMap<>(recipes);
         result.put(entry.getKey(), migrated);
         LogUtils.getLogger().info("Arcane Horizons migrated {} to Galosphere's registered palladium ingot", entry.getKey());
      }
      return result == null ? recipes : result;
   }
}
