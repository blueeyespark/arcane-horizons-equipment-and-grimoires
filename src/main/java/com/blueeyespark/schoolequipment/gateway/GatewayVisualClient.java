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
            return chalkSchoolColor(state.getValue(ChalkMarkBlock.SCHOOL));
        }, GatewayRunestones.CHALK_MARK.get());
    }

    /** The tool's nib and painted emblem reflect the school actually
     * selected in the held chalk NBT. No duplicate item IDs or 27 extra
     * variant textures: the three models share one nine-school palette.
     */
    @SubscribeEvent
    public static void registerChalkItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex != 0 || !(stack.getItem() instanceof ArcaneChalkItem))
                return 0xFFFFFF;
            int school = com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry
                    .legacyIndex(ArcaneChalkItem.selectedSchoolId(stack))
                    .orElse(ArcaneChalkItem.selectedSchool(stack));
            return chalkSchoolColor(school);
        }, GatewayRunestones.ARCANE_CHALK.get(),
                GatewayRunestones.INFUSED_CHALK.get(),
                GatewayRunestones.ANCIENT_CHALK.get());
    }

    private static int chalkSchoolColor(int school) {
        return switch (school) {
            case 0 -> 0xEA805D;
            case 1 -> 0xA1DEF0;
            case 2 -> 0xE5D56C;
            case 3 -> 0xF1E9B6;
            case 4 -> 0xBE4C62;
            case 5 -> 0xB994DB;
            case 6 -> 0xA18BCF;
            case 7 -> 0x83C487;
            case 8 -> 0x8A6CAA;
            default -> 0xFFFFFF;
        };
    }

    private GatewayVisualClient() {
    }
}
