package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.registry.ArchiveMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class ArchiveClientSetup {
   private ArchiveClientSetup(){}
   @SubscribeEvent public static void setup(FMLClientSetupEvent event){event.enqueueWork(()->{MenuScreens.register(ArchiveMenus.ARCHIVE.get(),BookArchiveScreen::new);MenuScreens.register(ArchiveMenus.PROCESS.get(),BookProcessScreen::new);});}
}
