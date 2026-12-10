package com.blueeyespark.schoolequipment.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * ArsCurios adds synthetic hand slots after Minecraft's six vanilla equipment
 * slots. Tinkers' Construct 3.11.2 keeps fixed six-element equipment arrays,
 * so its modifier watcher must not process those foreign synthetic slots.
 */
@Pseudo
@Mixin(targets = "slimeknights.tconstruct.tools.logic.EquipmentChangeWatcher", remap = false)
public abstract class TConstructExtendedEquipmentSlotMixin {
    private static final int VANILLA_EQUIPMENT_SLOT_COUNT = 6;

    @Inject(method = "runModifierHooks", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void sec$ignoreSyntheticEquipmentSlots(LivingEntity entity, EquipmentSlot slot,
                                                           ItemStack original, ItemStack replacement,
                                                           CallbackInfo callback) {
        // TConstruct indexes a fixed six-element vanilla equipment array with the
        // slot filter flag. ArsCurios synthetic slots deliberately reuse a hand
        // index (2+) but receive filter flags 6+, so getIndex() cannot identify
        // them and allowed the watcher to address past the end of that array.
        if (slot != null && slot.getFilterFlag() >= VANILLA_EQUIPMENT_SLOT_COUNT) {
            callback.cancel();
        }
    }
}
