package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.compat.PlayerModelPresentation;
import com.blueeyespark.schoolequipment.config.ClientPresentationConfig;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "school_equipment_complements", value = Dist.CLIENT)
public final class ClientModelCommands {
    private ClientModelCommands() {}

    @SubscribeEvent
    public static void register(RegisterClientCommandsEvent event) {
        // A distinct client root keeps server /arcane_horizons commands reachable.
        event.getDispatcher().register(Commands.literal("arcane_client")
            .then(Commands.literal("player-model")
                .then(Commands.literal("status").executes(context -> status(context.getSource())))
                .then(Commands.literal("native").executes(context -> choose(context.getSource(), true)))
                .then(Commands.literal("provider").executes(context -> choose(context.getSource(), false)))));
    }

    private static int choose(net.minecraft.commands.CommandSourceStack source, boolean ordinary) {
        ClientPresentationConfig.NATIVE_COMBAT_PLAYER_MODELS.set(ordinary);
        ClientPresentationConfig.SPEC.save();
        return status(source);
    }

    private static int status(net.minecraft.commands.CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("Player rendering: "
            + (ClientPresentationConfig.NATIVE_COMBAT_PLAYER_MODELS.get() ? "prefer normal combat models" : "provider preferences")
            + "; reviewed YSM/Epic Fight adapter=" + PlayerModelPresentation.available()
            + ". Stored model selections are retained."), false);
        return 1;
    }
}
