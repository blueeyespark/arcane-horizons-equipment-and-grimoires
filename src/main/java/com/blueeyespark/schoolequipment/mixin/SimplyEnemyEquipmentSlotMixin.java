package com.blueeyespark.schoolequipment.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Keeps Simply Enemy's vanilla equipment-drop loop from consuming synthetic
 * EquipmentSlot enum values injected by ArsCurios. The synthetic slots remain
 * available to their owning mod; only this fixed-array vanilla loop is narrowed. */
@Pseudo
@Mixin(targets = "com.simplyenemy.entity.SimplyEnemyEntity", remap = false)
public abstract class SimplyEnemyEquipmentSlotMixin {
    @Redirect(
        method = "equipFromConfig",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EquipmentSlot;values()[Lnet/minecraft/world/entity/EquipmentSlot;"),
        require = 0,
        remap = false
    )
    private EquipmentSlot[] sec$vanillaEquipmentSlotsOnly() {
        // Construct a fresh array directly. Mixin 0.8.5 cannot reliably transform
        // the synthetic array clone() instruction inside a pseudo mixin.
        return new EquipmentSlot[] {
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.FEET,
            EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
        };
    }
}
