package com.blueeyespark.schoolequipment.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * ArsCurios extends EquipmentSlot.values() with synthetic slots. Mods that
 * iterate the enum can pass those slots into vanilla Mob#setDropChance, whose
 * backing arrays remain fixed at two hand and four armor entries. A foreign
 * slot has no vanilla drop-chance storage, so ignoring only that write is the
 * lossless behavior and prevents world-generation entity spawn crashes.
 */
@Mixin(Mob.class)
public abstract class MobDropChanceSlotGuardMixin {
   @Inject(method = {"setDropChance", "m_21409_"}, at = @At("HEAD"), cancellable = true, require = 1, remap = false)
   private void arcaneHorizons$ignoreSyntheticDropChance(EquipmentSlot slot, float chance, CallbackInfo ci) {
      if (slot == null
         || (slot.getType() == EquipmentSlot.Type.HAND && slot.getIndex() >= 2)
         || (slot.getType() == EquipmentSlot.Type.ARMOR && slot.getIndex() >= 4)) {
         ci.cancel();
      }
   }
}
