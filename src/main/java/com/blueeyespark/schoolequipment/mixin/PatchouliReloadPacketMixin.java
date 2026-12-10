package com.blueeyespark.schoolequipment.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

/**
 * Patchouli 85 ignores the MinecraftServer supplied to sendToAll and instead
 * asks PacketDistributor for Forge's global server. During integrated-server
 * startup that global can still be null. Use the supplied server and address
 * each connected player directly.
 */
@Pseudo
@Mixin(targets = "vazkii.patchouli.forge.network.ForgeMessageReloadBookContents", remap = false)
public abstract class PatchouliReloadPacketMixin {
    private static final Logger SEC$LOGGER = LogUtils.getLogger();

    @Inject(method = "sendToAll", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void sec$sendUsingSuppliedServer(MinecraftServer server, CallbackInfo callback) {
        callback.cancel();
        if (server == null || server.getPlayerList() == null) {
            return;
        }

        try {
            Class<?> handlerClass = Class.forName("vazkii.patchouli.forge.network.ForgeNetworkHandler");
            Field channelField = handlerClass.getDeclaredField("CHANNEL");
            channelField.setAccessible(true);
            SimpleChannel channel = (SimpleChannel) channelField.get(null);

            Class<?> messageClass = Class.forName("vazkii.patchouli.forge.network.ForgeMessageReloadBookContents");
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                Object message = messageClass.getDeclaredConstructor().newInstance();
                channel.send(PacketDistributor.PLAYER.with(() -> player), message);
            }
        } catch (ReflectiveOperationException | ClassCastException exception) {
            SEC$LOGGER.error("Could not safely broadcast Patchouli's book reload packet", exception);
        }
    }
}
