package com.blueeyespark.schoolequipment.mixin;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Makes transient attribute installation an idempotent upsert. Epic Fight can
 * receive the same equipment-change notification twice in very large packs;
 * vanilla's strict duplicate-UUID check then crashes the server tick. Exact
 * repeats are ignored, while a changed modifier with the same stable UUID
 * replaces the stale value before vanilla installs it.
 */
@Mixin(AttributeInstance.class)
public abstract class AttributeInstanceDuplicateGuardMixin {
   @Inject(method = {"addModifier", "m_22133_"}, at = @At("HEAD"), cancellable = true, require = 1, remap = false)
   private void arcaneHorizons$upsertModifierAtVanillaBoundary(AttributeModifier incoming, CallbackInfo ci) {
      AttributeInstance self = (AttributeInstance)(Object)this;
      AttributeModifier existing = self.getModifier(incoming.getId());
      if (existing == null) return;

      if (existing.getAmount() == incoming.getAmount()
         && existing.getOperation() == incoming.getOperation()
         && existing.getName().equals(incoming.getName())) {
         ci.cancel();
         return;
      }

      self.removeModifier(existing.getId());
   }
}
