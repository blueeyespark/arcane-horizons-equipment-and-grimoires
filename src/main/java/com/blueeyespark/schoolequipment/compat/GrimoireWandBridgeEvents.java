package com.blueeyespark.schoolequipment.compat;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import java.util.List;

/** Keeps an equipped Codex and a held Wizardry wand connected. */
@EventBusSubscriber(modid = "school_equipment_complements", bus = EventBusSubscriber.Bus.FORGE)
public final class GrimoireWandBridgeEvents {
   private GrimoireWandBridgeEvents() {}

   @SubscribeEvent
   public static void playerTick(TickEvent.PlayerTickEvent event) {
      if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide || event.player.tickCount % 5 != 0) return;
      ItemStack wand = event.player.getMainHandItem();
      if (!WizardryGrimoireCompatibility.isWand(wand)) return;
      GrimoireLocator.findMaster(event.player).ifPresent(master -> {
         ResourceLocation school = GrimoireData.activeSchool(master);
         List<ResourceLocation> supplied = GrimoireData.activeLoadoutSlots(master, school).stream()
            .filter(WizardryGrimoireCompatibility::owns).toList();
         // Empty is meaningful: it clears the previous class from the wand.
         WizardryGrimoireCompatibility.syncWandLoadout(wand, supplied);
      });
   }
}
