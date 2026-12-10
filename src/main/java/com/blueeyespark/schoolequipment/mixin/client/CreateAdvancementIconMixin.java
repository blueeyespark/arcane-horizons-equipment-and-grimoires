package com.blueeyespark.schoolequipment.mixin.client;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(
   targets = {"com.simibubi.create.foundation.advancement.CreateAdvancement$Builder"},
   remap = false
)
public abstract class CreateAdvancementIconMixin {
   @Redirect(
      method = {"icon(Lcom/tterrag/registrate/util/entry/ItemProviderEntry;)Lcom/simibubi/create/foundation/advancement/CreateAdvancement$Builder;"},
      at = @At(
   value = "INVOKE",
   target = "Lcom/tterrag/registrate/util/entry/ItemProviderEntry;asStack()Lnet/minecraft/world/item/ItemStack;"
),
      require = 0
   )
   private ItemStack sec$safeCreateAdvancementIcon(@Coerce Object entry) {
      try {
         return (ItemStack)entry.getClass().getMethod("asStack").invoke(entry);
      } catch (RuntimeException | ReflectiveOperationException var3) {
         return new ItemStack(Items.BARRIER);
      }
   }
}
