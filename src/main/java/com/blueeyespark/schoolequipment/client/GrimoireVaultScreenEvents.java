package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Presentation replacement only; the authenticated native server menu still controls custody. */
@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID,value=Dist.CLIENT)
public final class GrimoireVaultScreenEvents {
   private GrimoireVaultScreenEvents(){}
   @SubscribeEvent public static void opening(ScreenEvent.Opening event){
      if(event.getNewScreen() instanceof ContainerScreen screen&&!(screen instanceof GrimoireVaultScreen)&&screen.getMenu().getRowCount()==6&&screen.getTitle().getString().equals("Master Grimoire - Personal Vault")){
         var player=Minecraft.getInstance().player;if(player!=null)event.setNewScreen(new GrimoireVaultScreen(screen.getMenu(),player.getInventory(),screen.getTitle()));
      }
   }
}
