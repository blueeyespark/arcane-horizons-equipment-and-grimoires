package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.gateway.GatewayRunestones;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;

@Mod.EventBusSubscriber(modid="school_equipment_complements", bus=Mod.EventBusSubscriber.Bus.MOD, value={Dist.CLIENT})
public final class GatewayVisualClient {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer((Block)((Block)GatewayRunestones.GATEWAY_VEIL.get()), (RenderType)RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer((Block)((Block)GatewayRunestones.ARCANE_GLYPH.get()), (RenderType)RenderType.cutout());
        });
    }

    /** Tint only the chalk LINE / ARC / CIRCLE models.
     * Existing glyph textures and approved runestones remain untouched.
     */
    @SubscribeEvent
    public static void registerChalkColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> {
            if (tintIndex != 0) return 0xFFFFFF;
            int school = state.getValue(ChalkMarkBlock.SCHOOL);
            return switch (school) {
                case 0 -> 0xEA805D; // Fire: ember orange
                case 1 -> 0xA1DEF0; // Ice: frost blue
                case 2 -> 0xE5D56C; // Lightning: amber-gold
                case 3 -> 0xF1E9B6; // Holy: pale gold
                case 4 -> 0xBE4C62; // Blood: crimson
                case 5 -> 0xB994DB; // Evocation: arcane violet
                case 6 -> 0xA18BCF; // Ender: astral lavender
                case 7 -> 0x83C487; // Nature: leaf green
                case 8 -> 0x8A6CAA; // Eldritch: forbidden violet
                default -> 0xFFFFFF;
            };
        }, GatewayRunestones.CHALK_MARK.get());
    }

    private GatewayVisualClient() {
    }
}
