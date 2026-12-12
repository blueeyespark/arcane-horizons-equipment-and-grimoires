package com.blueeyespark.schoolequipment.gateway;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
@Mod.EventBusSubscriber(modid="school_equipment_complements",bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class GatewayVisualClient {
 @SubscribeEvent public static void setup(FMLClientSetupEvent event) {
   event.enqueueWork(()->{ ItemBlockRenderTypes.setRenderLayer(GatewayRunestones.GATEWAY_VEIL.get(),RenderType.translucent());
   ItemBlockRenderTypes.setRenderLayer(GatewayRunestones.ARCANE_GLYPH.get(),RenderType.cutout()); });
 }
 private GatewayVisualClient(){}
}