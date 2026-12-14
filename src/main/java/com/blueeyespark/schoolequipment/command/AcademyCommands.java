package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.gateway.AcademyAddonExtensions;
import com.blueeyespark.schoolequipment.gateway.AcademyGatewayWard;
import com.blueeyespark.schoolequipment.gateway.GatewayDimensionTravel;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;

/** Read-only player diagnostics. No bypasses, teleports or arbitrary world edits. */
public final class AcademyCommands {
    private AcademyCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("arcane_horizons")
            .then(Commands.literal("academy")
                .then(Commands.literal("chamber").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    String assigned = GatewayDimensionTravel.assignedChamber(player);
                    ctx.getSource().sendSuccess(() -> Component.literal(assigned.isEmpty()
                        ? "No academy chamber assigned. First successful portal entry will choose one."
                        : "Your saved academy arrival chamber: " + assigned), false);
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Four currently built gateway chambers: " + String.join(", ",
                            AcademyGatewayWard.CHAMBERS.stream().map(AcademyGatewayWard.Chamber::id).toList())), false);
                    return 1;
                }))
                .then(Commands.literal("addons").executes(ctx -> {
                    var catalog = AcademyAddonExtensions.INSTANCE;
                    var eligible = catalog.available();
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Academy addon extension catalog: " + catalog.all().size()
                        + " registered, " + eligible.size() + " school/provider-compatible. "
                        + "These are definitions only; addon structures are not yet generated."), false);
                    eligible.stream().limit(40).forEach(extension ->
                        ctx.getSource().sendSuccess(() -> Component.literal(
                            "  " + extension.id() + " | " + extension.school() + " | "
                            + extension.kind().name().toLowerCase(java.util.Locale.ROOT)
                            + " | structure " + extension.structure()), false));
                    if (eligible.size() > 40)
                        ctx.getSource().sendSuccess(() -> Component.literal(
                            "Showing first 40 compatible definitions."), false);
                    return eligible.size();
                }))));
    }
}
