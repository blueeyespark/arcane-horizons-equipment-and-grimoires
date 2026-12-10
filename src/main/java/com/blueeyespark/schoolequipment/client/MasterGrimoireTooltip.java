package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(
   modid = "school_equipment_complements",
   value = {Dist.CLIENT},
   bus = Bus.FORGE
)
public final class MasterGrimoireTooltip {
   private MasterGrimoireTooltip() {
   }

   @SubscribeEvent
   public static void appendLiveKeybinds(ItemTooltipEvent event) {
      if (event.getItemStack().is((Item)ModItems.MASTER_GRIMOIRE.get())) {
         event.getToolTip().add(Component.translatable("tooltip.school_equipment_complements.master_grimoire.control_cycle", new Object[]{GrimoireKeybinds.CYCLE_PAGE.getTranslatedKeyMessage()}).withStyle(ChatFormatting.DARK_GRAY));
         event.getToolTip().add(Component.translatable("tooltip.school_equipment_complements.master_grimoire.control_previous", GrimoireKeybinds.PREVIOUS_PAGE.getTranslatedKeyMessage()).withStyle(ChatFormatting.DARK_GRAY));
         event.getToolTip().add(Component.translatable("tooltip.school_equipment_complements.master_grimoire.control_absorb", new Object[]{GrimoireKeybinds.BIND_BOOK.getTranslatedKeyMessage()}).withStyle(ChatFormatting.DARK_GRAY));
         event.getToolTip().add(Component.translatable("tooltip.school_equipment_complements.master_grimoire.control_open", new Object[]{GrimoireKeybinds.OPEN_GRIMOIRE.getTranslatedKeyMessage()}).withStyle(ChatFormatting.DARK_GRAY));
         event.getToolTip().add(Component.literal("Storage & Workshop: ").append(
            GrimoireKeybinds.OPEN_STORAGE.isUnbound() ? Component.literal("assign a key in Controls") : GrimoireKeybinds.OPEN_STORAGE.getTranslatedKeyMessage()).withStyle(ChatFormatting.DARK_GRAY));
      }
   }
}
