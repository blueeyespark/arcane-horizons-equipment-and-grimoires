package com.blueeyespark.schoolequipment.mixin.client;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Legendary Monsters 2.2.3 writes to ItemProperties' backing HashMap directly
 * from the parallel client-setup event. Defer that single operation to Forge's
 * main-thread work queue, as required by FMLClientSetupEvent.
 */
@Pseudo
@Mixin(targets = "net.miauczel.legendary_monsters.LegendaryMonsters$ClientModEvents", remap = false)
public abstract class LegendaryMonstersClientSetupMixin {
    private static final Logger SEC$LOGGER = LogUtils.getLogger();

    @Redirect(
            method = "onClientSetup",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/miauczel/legendary_monsters/item/ModItemProperties;addCustomItemProperties()V"
            ),
            require = 0
    )
    private static void sec$deferItemPropertyRegistration(FMLClientSetupEvent event) {
        event.enqueueWork(LegendaryMonstersClientSetupMixin::sec$registerItemProperties);
    }

    private static void sec$registerItemProperties() {
        try {
            Class<?> properties = Class.forName("net.miauczel.legendary_monsters.item.ModItemProperties");
            Method register = properties.getDeclaredMethod("addCustomItemProperties");
            register.invoke(null);
        } catch (ClassNotFoundException ignored) {
            // The compatibility target is optional and may not be installed.
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
            SEC$LOGGER.error("Could not safely register Legendary Monsters item properties", exception);
        }
    }
}
