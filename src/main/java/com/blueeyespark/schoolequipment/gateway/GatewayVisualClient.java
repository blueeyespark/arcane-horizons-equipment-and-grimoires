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
            int school=state.getValue(ChalkMarkBlock.SCHOOL);
            // Keep the original warm circuit connector ink; Evocation's
            // actual rune-shaped glyph now follows its native green item.
            if(school==5&&state.getValue(ChalkMarkBlock.STROKE)!=ChalkStroke.GLYPH)return 0xFFC87B;
            return chalkSchoolColor(school);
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
            var id = ArcaneChalkItem.selectedSchoolId(stack);
            var nativeIndex = com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry
                    .legacyIndex(id);
            return nativeIndex.isPresent()
                    ? chalkSchoolColor(nativeIndex.get())
                    : addonRunestoneColor(id);
        }, GatewayRunestones.ARCANE_CHALK.get(),
                GatewayRunestones.INFUSED_CHALK.get(),
                GatewayRunestones.ANCIENT_CHALK.get());
    }

    /** Addon-school ground ink is read directly from the synchronized
     * namespaced inscription block entity. Thin white outlines remain
     * untinted, matching the actual native Chalk Mark visual language.
     */
    @SubscribeEvent
    public static void registerAddonChalkColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> {
            if (tint != 0 || level == null || pos == null) return 0xFFFFFF;
            var be = level.getBlockEntity(pos);
            return be instanceof SchoolChalkInscriptionBlockEntity mark
                    ? addonRunestoneColor(mark.schoolId()) : 0xFFFFFF;
        }, GatewayRunestones.SCHOOL_CHALK_INSCRIPTION.get());
    }

    /** One scalable visual accent for optional schools, derived from the
     * saved namespaced registry ID. No third-party textures or client API.
     */
    private static int addonRunestoneColor(net.minecraft.resources.ResourceLocation id) {
        if (id == null) return 0xD7B9EF;
        var school = io.redspace.ironsspellbooks.api.registry.SchoolRegistry.REGISTRY.get().getValue(id);
        if (school != null) {
            var color = school.getDisplayName().getStyle().getColor();
            if (color != null) return color.getValue();
        }
        int hue = (id.toString().hashCode() & Integer.MAX_VALUE) % 360;
        return net.minecraft.util.Mth.hsvToRgb(hue / 360.0F, .55F, .96F);
    }

    @SubscribeEvent
    public static void registerAddonRunestoneColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> {
            if (tint != 0 || level == null || pos == null) return 0xFFFFFF;
            var be = level.getBlockEntity(pos);
            return be instanceof AddonRunestoneBlockEntity stone
                    ? addonRunestoneColor(stone.schoolId()) : 0xFFFFFF;
        }, GatewayRunestones.ADDON_RUNESTONE.get());
    }

    @SubscribeEvent
    public static void registerAddonRunestoneItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tint) -> tint != 0 ? 0xFFFFFF
                : addonRunestoneColor(AddonRunestoneItem.boundSchool(stack)),
                GatewayRunestones.ADDON_RUNESTONE_ITEM.get());
    }

    private static int chalkSchoolColor(int school) {
        return switch (school) {
            case 0 -> 0xFF9F5E;
            case 1 -> 0x9CE8FF;
            case 2 -> 0xCDC4FF;
            case 3 -> 0xFFF6D3;
            case 4 -> 0xE66375;
            case 5 -> 0x7AF5A6;
            case 6 -> 0xE17DFF;
            case 7 -> 0x90E373;
            case 8 -> 0x79FFF8;
            default -> 0xFFFFFF;
        };
    }

    @SubscribeEvent
    public static void registerAdaptiveRuneRenderer(net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(GatewayRunestones.ADDON_RUNESTONE_ENTITY.get(),AdaptiveRuneFaceRenderer::new);
        event.registerBlockEntityRenderer(GatewayRunestones.SCHOOL_CHALK_ENTITY.get(),AddonChalkRuneRenderer::new);
    }

    @SubscribeEvent
    public static void registerGlyphReload(net.minecraftforge.client.event.RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) manager -> NativeRuneGlyphs.clear());
    }

    private GatewayVisualClient() {
    }
}
