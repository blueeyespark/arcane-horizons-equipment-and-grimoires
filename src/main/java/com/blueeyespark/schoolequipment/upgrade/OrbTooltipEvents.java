package com.blueeyespark.schoolequipment.upgrade;

import com.blueeyespark.schoolequipment.bridge.iron.upgrade.UpgradeData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.server.ServerLifecycleHooks;

@EventBusSubscriber(modid = "school_equipment_complements")
public final class OrbTooltipEvents {
   private OrbTooltipEvents() {}

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void tooltip(ItemTooltipEvent event) {
      if (!UpgradeData.hasUpgradeData(event.getItemStack())) return;
      UpgradeData data;
      try {
         var server = ServerLifecycleHooks.getCurrentServer();
         var access = event.getEntity() != null ? event.getEntity().level().registryAccess()
            : server == null ? null : server.registryAccess();
         data = OrbUpgrades.read(event.getItemStack(), access);
      } catch (RuntimeException | LinkageError unavailableInvestment) {
         event.getToolTip().add(Component.literal("Upgrade details unavailable; saved item data is preserved.").withStyle(ChatFormatting.GRAY));
         return;
      }
      event.getToolTip().removeIf(OrbTooltipEvents::isInternalAccountingLine);
      int schools = OrbUpgrades.convergenceSchools(data);
      int rank = OrbUpgrades.convergenceRank(data);
      if (schools > 0) {
         event.getToolTip().add(Component.translatable("tooltip.school_equipment_complements.orb_convergence",
            rank, OrbUpgrades.CONVERGENCE_MAX_RANK, schools).withStyle(ChatFormatting.LIGHT_PURPLE));
         if (rank > 0) {
            event.getToolTip().add(Component.translatable("tooltip.school_equipment_complements.orb_convergence_bonus",
               (int)Math.round(OrbUpgrades.convergencePower(data) * 100.0D),
               (int)Math.round(OrbUpgrades.convergenceMana(data))).withStyle(ChatFormatting.AQUA));
            if (OrbUpgrades.convergenceScale(data) > 1.0D) event.getToolTip().add(Component.translatable(
               "tooltip.school_equipment_complements.orb_convergence_addon",
               (int)Math.round(OrbUpgrades.convergenceScale(data) * 100.0D)).withStyle(ChatFormatting.GOLD));
         } else {
            event.getToolTip().add(Component.translatable("tooltip.school_equipment_complements.orb_convergence_next",
               OrbUpgrades.CONVERGENCE_SCHOOLS_PER_RANK - schools).withStyle(ChatFormatting.DARK_GRAY));
            event.getToolTip().add(Component.translatable("tooltip.school_equipment_complements.orb_convergence_preview",
               (int)Math.round(OrbUpgrades.CONVERGENCE_POWER_PER_RANK * 100.0D),
               (int)Math.round(OrbUpgrades.CONVERGENCE_MANA_PER_RANK)).withStyle(ChatFormatting.DARK_AQUA));
         }
      }
      java.util.List<RelicProvenance.Entry> history = RelicProvenance.read(event.getItemStack());
      if (!history.isEmpty()) {
         event.getToolTip().add(Component.translatable("tooltip.school_equipment_complements.relic_provenance",
            history.size()).withStyle(ChatFormatting.GOLD));
         event.getToolTip().add(Component.translatable(
            "tooltip.school_equipment_complements.relic_provenance_book").withStyle(ChatFormatting.DARK_GRAY));
      }
   }

   public static boolean isInternalAccountingLine(Component line) {
      String text = line.getString().toLowerCase(java.util.Locale.ROOT);
      if (text.contains("contribution")) return true;
      return line.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents translated
         && "tooltip.school_equipment_complements.orb_progress".equals(translated.getKey());
   }
}
