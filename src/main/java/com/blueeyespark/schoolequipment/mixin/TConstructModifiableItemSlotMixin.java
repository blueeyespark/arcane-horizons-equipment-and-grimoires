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
 * ArsCurios adds synthetic equipment enum values, including a third hand slot.
 * Tinkers' held-attribute hook owns a fixed two-entry UUID array and therefore
 * cannot answer attribute queries for those foreign slots. Contain the query at
 * the concrete item boundary; Mixin 0.8.5 cannot inject safely into the static
 * interface method that owns the array.
 */
@Pseudo
@Mixin(targets = "slimeknights.tconstruct.library.tools.item.ModifiableItem", remap = false)
public abstract class TConstructModifiableItemSlotMixin {
    @Inject(
        method = "getAttributeModifiers(Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;Lnet/minecraft/world/entity/EquipmentSlot;)Lcom/google/common/collect/Multimap;",
        at = @At("HEAD"),
        cancellable = true,
        require = 0,
        remap = false
    )
    private void arcaneHorizons$ignoreSyntheticHeldSlot(@Coerce Object tool, EquipmentSlot slot,
            CallbackInfoReturnable<Multimap<Attribute, AttributeModifier>> callback) {
        if (slot != null && slot.getType() == EquipmentSlot.Type.HAND && slot.getIndex() >= 2) {
            callback.setReturnValue(ImmutableMultimap.of());
        }
    }
}
