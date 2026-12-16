package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.gateway.GatewayRunestones;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid="school_equipment_complements", bus=Mod.EventBusSubscriber.Bus.MOD, value={Dist.CLIENT})
public final class GatewayVisualClient {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer((Block)((Block)GatewayRunestones.GATEWAY_VEIL.get()), (RenderType)RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer((Block)((Block)GatewayRunestones.ARCANE_GLYPH.get()), (RenderType)RenderType.cutout());
        });
    }

    private GatewayVisualClient() {
    }
}
