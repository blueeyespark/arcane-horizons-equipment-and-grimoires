package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.policy.MedievalEquipmentPolicy;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = ArcaneHorizons.MODID, value = Dist.CLIENT)
public final class ClientMedievalEquipmentPolicy {
    /** Optional JEI/REI adapter installs a callback only while its runtime is live. */
    public static Runnable ingredientRefresh;
    private static MedievalEquipmentPolicy.Snapshot last;
    private static boolean reportedTitle;
    private static boolean tooltipProbed;
    private static int performanceTicks;
    private static final boolean STARTUP_PROBE = Boolean.getBoolean("arcane.clientStartupProbe");
    private static net.minecraft.client.gui.screens.Screen probeScreen;
    private ClientMedievalEquipmentPolicy() {}
    @SubscribeEvent public static void screen(ScreenEvent.Opening event) {
        if (!reportedTitle && event.getNewScreen() instanceof net.minecraft.client.gui.screens.TitleScreen) {
            reportedTitle = true;
            org.slf4j.LoggerFactory.getLogger("Arcane Horizons").info("AH_CLIENT_TITLE_READY");
            if (STARTUP_PROBE) {
                try {
                    // Transform this otherwise-lazy target before a long diagnostic JEI run.
                    Class.forName("io.redspace.ironsspellbooks.util.TooltipsUtils", false,
                        ClientMedievalEquipmentPolicy.class.getClassLoader());
                    org.slf4j.LoggerFactory.getLogger("Arcane Horizons").info("AH_CLIENT_TOOLTIP_CLASS_READY");
                } catch (ClassNotFoundException exception) {
                    throw new IllegalStateException("Diagnostic tooltip target is unavailable", exception);
                }
            }
        }
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (STARTUP_PROBE) {
            var screen = Minecraft.getInstance().screen;
            if (!tooltipProbed && (screen instanceof net.minecraft.client.gui.screens.TitleScreen
                    || screen instanceof net.minecraft.client.gui.screens.worldselection.SelectWorldScreen
                    || screen instanceof net.minecraft.client.gui.screens.worldselection.CreateWorldScreen)) {
                tooltipProbed = true;
                try {
                    Class.forName("io.redspace.ironsspellbooks.util.TooltipsUtils", false, ClientMedievalEquipmentPolicy.class.getClassLoader());
                    org.slf4j.LoggerFactory.getLogger("Arcane Horizons").info("AH_CLIENT_TOOLTIP_CLASS_READY");
                } catch (ClassNotFoundException exception) {
                    throw new IllegalStateException("Diagnostic tooltip target is unavailable", exception);
                }
            }
            if (Minecraft.getInstance().player != null && ++performanceTicks % 100 == 0) {
                org.slf4j.LoggerFactory.getLogger("Arcane Horizons").info("AH_CLIENT_PERFORMANCE fps={} heap_used_mib={} screen={}",
                    Minecraft.getInstance().getFps(), (Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())/1048576,
                    screen == null ? "world" : screen.getClass().getSimpleName());
            }
            if (screen != null && screen != probeScreen) {
                probeScreen = screen;
                var buttons = screen.children().stream().filter(child -> child instanceof net.minecraft.client.gui.components.AbstractButton)
                    .map(child -> ((net.minecraft.client.gui.components.AbstractButton) child).getMessage().getString()).toList();
                org.slf4j.LoggerFactory.getLogger("Arcane Horizons").info("AH_CLIENT_SCREEN {} buttons={}", screen.getClass().getName(), buttons);
            }
        }
        var current = MedievalEquipmentPolicy.effectiveSnapshot();
        if (current.equals(last)) return;
        last = current;
        if (ingredientRefresh != null) ingredientRefresh.run();
        var minecraft = Minecraft.getInstance();
        if (minecraft.level != null && minecraft.player != null) {
            ObfuscationReflectionHelper.setPrivateValue(CreativeModeTabs.class, null, null, "f_268496_");
            CreativeModeTabs.tryRebuildTabContents(minecraft.level.enabledFeatures(),
                minecraft.player.canUseGameMasterBlocks() && minecraft.options.operatorItemsTab().get(), minecraft.level.registryAccess());
        }
    }
    @SubscribeEvent public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        com.blueeyespark.schoolequipment.compat.JeiSnapshotTags.clearSourceCopies();
        MedievalEquipmentPolicy.clearClientSnapshot(); last = null;
    }
    @SubscribeEvent public static void tooltip(ItemTooltipEvent event) {
        if (MedievalEquipmentPolicy.isBlocked(event.getItemStack())) {
            event.getToolTip().add(Component.literal("Disabled by this server's medieval equipment rule.").withStyle(ChatFormatting.RED));
        }
    }
    @Mod.EventBusSubscriber(modid = ArcaneHorizons.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class CreativeEvents {
        @SubscribeEvent public static void contents(BuildCreativeModeTabContentsEvent event) {
            var rule = MedievalEquipmentPolicy.effectiveSnapshot();
            if (!rule.enabled()) return;
            for (var id : rule.items()) {
                if (ForgeRegistries.ITEMS.containsKey(id)) event.getEntries().remove(new ItemStack(ForgeRegistries.ITEMS.getValue(id)));
            }
        }
    }
}
