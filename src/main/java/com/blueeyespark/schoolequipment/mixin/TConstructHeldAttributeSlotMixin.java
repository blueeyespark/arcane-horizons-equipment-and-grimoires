package com.blueeyespark.schoolequipment.mixin;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tinkers keeps two UUIDs for held-armor attributes. ArsCurios can ask every
 * item for attributes in synthetic hand slots whose index is 2 or greater,
 * notably while Minecraft rebuilds its recipe search tree. Such a slot cannot
 * own a vanilla held-item modifier, so returning an empty map is authoritative
 * and avoids indexing Tinkers' two-element UUID array.
 */
@Pseudo
@Mixin(targets = "slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook", remap = false)
public abstract class TConstructHeldAttributeSlotMixin {
    @Inject(method = "getHeldAttributeModifiers", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void sec$ignoreSyntheticHandAttributeSlot(@Coerce Object tool, EquipmentSlot slot,
            CallbackInfoReturnable<Multimap<Attribute, AttributeModifier>> callback) {
        if (slot != null && slot.getType() == EquipmentSlot.Type.HAND && slot.getIndex() >= 2) {
            callback.setReturnValue(ImmutableMultimap.of());
        }
    }
}
