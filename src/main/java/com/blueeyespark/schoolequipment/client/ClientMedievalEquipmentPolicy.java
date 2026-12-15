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
    private ClientMedievalEquipmentPolicy() {}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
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
