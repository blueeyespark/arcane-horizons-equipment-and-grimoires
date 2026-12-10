package com.blueeyespark.schoolequipment.item;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.item.armor.ExtendedArmorMaterials;
import io.redspace.ironsspellbooks.item.armor.IronsExtendedArmorMaterial;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.crafting.Ingredient;

public final class SchoolArmorMaterial implements IronsExtendedArmorMaterial {
   private static final IronsExtendedArmorMaterial BASE = ExtendedArmorMaterials.SHADOWWALKER;
   private final ArmorItem.Type piece;

   public SchoolArmorMaterial(ArmorItem.Type piece) {
      this.piece = piece;
   }

   public int getDurabilityForType(ArmorItem.Type type) {
      return BASE.getDurabilityForType(type);
   }

   public int getDefenseForType(ArmorItem.Type type) {
      return BASE.getDefenseForType(type);
   }

   public int getEnchantmentValue() {
      return BASE.getEnchantmentValue();
   }

   public SoundEvent getEquipSound() {
      return BASE.getEquipSound();
   }

   public Ingredient getRepairIngredient() {
      return BASE.getRepairIngredient();
   }

   public String getName() {
      return "school_equipment_complements:eldritch_seer";
   }

   public float getToughness() {
      return BASE.getToughness();
   }

   public float getKnockbackResistance() {
      return BASE.getKnockbackResistance();
   }

   public Map<Attribute, AttributeModifier> getAdditionalAttributes() {
      Map<Attribute, AttributeModifier> attributes = new LinkedHashMap(BASE.getAdditionalAttributes());
      AttributeModifier ender = (AttributeModifier)attributes.remove(AttributeRegistry.ENDER_SPELL_POWER.get());
      if (ender == null) {
         throw new IllegalStateException("Iron's Shadowwalker school bonus is missing");
      } else {
         UUID id = UUID.nameUUIDFromBytes((this.piece.getName() + ":power").getBytes(StandardCharsets.UTF_8));
         attributes.put((Attribute)AttributeRegistry.ELDRITCH_SPELL_POWER.get(), new AttributeModifier(id, "Arcane Horizons eldritch power", ender.getAmount(), ender.getOperation()));
         return attributes;
      }
   }
}
