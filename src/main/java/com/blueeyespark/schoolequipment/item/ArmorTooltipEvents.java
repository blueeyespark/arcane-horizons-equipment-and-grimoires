package com.blueeyespark.schoolequipment.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

public final class ArmorTooltipEvents {
   private ArmorTooltipEvents() {
   }

   public static void initialize(ItemTooltipEvent event) {
      Item var2 = event.getItemStack().getItem();
      if (var2 instanceof EldritchArmorItem armor) {
         armor.initializeSpellContainer(event.getItemStack());
      }

   }

   public static void label(ItemTooltipEvent event) {
      if (new net.minecraft.resources.ResourceLocation("irons_spellbooks", "netherite_spell_book")
            .equals(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem()))) {
         event.getToolTip().add(Component.translatable("ritual.school_equipment_complements.tooltip").withStyle(ChatFormatting.LIGHT_PURPLE));
         event.getToolTip().add(Component.translatable("ritual.school_equipment_complements.layout").withStyle(ChatFormatting.GRAY));
         event.getToolTip().add(Component.translatable("ritual.school_equipment_complements.activation").withStyle(ChatFormatting.GRAY));
      }
      if (event.getItemStack().getItem() instanceof EldritchArmorItem) {
         event.getToolTip().add(1, Component.translatable("tooltip.school_equipment_complements.armor_mod").withStyle(ChatFormatting.BLUE));
      }

   }
}
