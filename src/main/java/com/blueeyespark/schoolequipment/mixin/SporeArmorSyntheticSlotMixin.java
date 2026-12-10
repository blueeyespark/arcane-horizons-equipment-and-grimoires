package com.blueeyespark.schoolequipment.mixin;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Spore 2.2.0j stores armor modifier UUIDs in a map containing only vanilla
 * armor slots. ArsCurios adds synthetic enum slots; asking Spore armor for one
 * otherwise supplies a null UUID to AttributeModifier. The foreign slot owns
 * no Spore armor attributes, so an empty result is the safe answer.
 */
@Pseudo
@Mixin(targets = "com.Harbinger.Spore.Sitems.BaseWeapons.SporeBaseArmor", remap = false)
public abstract class SporeArmorSyntheticSlotMixin {
   @Inject(
      method = "getAttributeModifiers(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;)Lcom/google/common/collect/Multimap;",
      at = @At("HEAD"), cancellable = true, require = 0, remap = false
   )
   private void arcaneHorizons$ignoreSyntheticSlot(EquipmentSlot slot, ItemStack stack,
         CallbackInfoReturnable<Multimap<Attribute, AttributeModifier>> callback) {
      if (slot == null || slot.getType() != EquipmentSlot.Type.ARMOR || slot.getIndex() < 0 || slot.getIndex() > 3) {
         callback.setReturnValue(ImmutableMultimap.of());
      }
   }
}
