package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.MasterGrimoireItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/** A single native casting circle for non-Iron providers.  These spells cannot
 * truthfully be inserted into Iron's SpellActionbar container, so the Grimoire
 * exposes the selected native spell beside it instead of showing a fake slot. */
@EventBusSubscriber(modid = "school_equipment_complements", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.FORGE)
public final class NativeGrimoireHud {
   private NativeGrimoireHud() {}

   @SubscribeEvent
   public static void render(RenderGuiOverlayEvent.Post event) {
      // The Codex is now management-only. Provider-native HUDs own all
      // in-world spell display, preventing duplicate or misleading circles.
   }
}
