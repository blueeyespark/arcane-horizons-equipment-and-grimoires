package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.gateway.AcademyAddonExtensions;
import com.blueeyespark.schoolequipment.gateway.AcademyPortalLinks;
import com.blueeyespark.schoolequipment.gateway.AcademyGatewayWard;
import com.blueeyespark.schoolequipment.gateway.GatewayArrival;
import com.blueeyespark.schoolequipment.gateway.GatewayDimensionTravel;
import com.blueeyespark.schoolequipment.gateway.LivingAcademySectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;

/** Academy player diagnostics + operator-controlled non-destructive sector tests. */
public final class AcademyCommands {
    private AcademyCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("arcane_horizons")
            .then(Commands.literal("academy")
                .then(Commands.literal("chamber").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    String assigned = GatewayDimensionTravel.assignedChamber(player);
                    ctx.getSource().sendSuccess(() -> Component.literal(assigned.isEmpty()
                        ? "No legacy personal chamber assignment. Destinations are now shared by source Gateway."
                        : "Legacy saved personal chamber: " + assigned + " (not used for new portal routing)"), false);
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Last linked destination: " + GatewayDimensionTravel.lastChamber(player)), false);
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Four starting gateway chambers: " + String.join(", ",
                            AcademyGatewayWard.CHAMBERS.stream().map(AcademyGatewayWard.Chamber::id).toList())), false);
                    return 1;
                }))
                .then(Commands.literal("addons").executes(ctx -> {
                    var catalog = AcademyAddonExtensions.INSTANCE;
                    var eligible = catalog.available();
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Academy addon extension catalog: " + catalog.all().size()
                        + " definitions, " + eligible.size() + " school/provider-compatible. "
                        + "Addon structures are not yet generated."), false);
                    eligible.stream().limit(40).forEach(extension ->
                        ctx.getSource().sendSuccess(() -> Component.literal(
                            "  " + extension.id() + " | " + extension.school() + " | "
                            + extension.kind().name().toLowerCase(java.util.Locale.ROOT)
                            + " | structure " + extension.structure()), false));
                    return eligible.size();
                }))
                .then(Commands.literal("sectors").executes(ctx -> {
                    var level = ctx.getSource().getLevel();
                    if (!level.dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)) {
                        ctx.getSource().sendFailure(Component.literal("Enter the Forgotten Realm first."));
                        return 0;
                    }
                    var origin = GatewayArrival.existingAcademyOrigin(level);
                    if (origin == null) {
                        ctx.getSource().sendFailure(Component.literal("This legacy world has no new Academy Gateway Ward."));
                        return 0;
                    }
                    int count = LivingAcademySectors.get(level).count();
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Living Academy playtest: " + count + "/48 permanently generated sectors. "
                        + "Walk to the end of a public corridor to generate another, or ask an operator to use /arcane_horizons academy expand."), false);
                    return count+1;
                }))
                .then(Commands.literal("recall").executes(ctx -> {
                    var player=ctx.getSource().getPlayerOrException();
                    if(!GatewayDimensionTravel.recallToAcademy(player)) {
                        ctx.getSource().sendFailure(Component.literal("No safe central Academy return is available."));
                        return 0;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "The Academy has brought you safely back to its public Gateway court."),false);
                    return 1;
                }))
                .then(Commands.literal("leave").executes(ctx -> {
                    var player=ctx.getSource().getPlayerOrException();
                    if(!player.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)) {
                        ctx.getSource().sendFailure(Component.literal("You are not inside the Forgotten Realm."));
                        return 0;
                    }
                    GatewayDimensionTravel.requestReturnHome(player);
                    return 1;
                }))
                .then(Commands.literal("links").executes(ctx -> {
                    var player=ctx.getSource().getPlayerOrException();
                    if(!player.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)) {
                        ctx.getSource().sendFailure(Component.literal("Check this inside the Forgotten Realm."));
                        return 0;
                    }
                    var saved=AcademyPortalLinks.get(player.serverLevel());
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Academy portal network: " + saved.entranceCount()
                        + " shared entrance links and " + saved.exitCount()
                        + " discovered Overworld exit links."),false);
                    return 1;
                }))
                .then(Commands.literal("expand").requires(s -> s.hasPermission(2))
                    .executes(ctx -> expand(ctx.getSource())))));
    }

    private static int expand(CommandSourceStack source) {
        var level = source.getLevel();
        if (!level.dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)) {
            source.sendFailure(Component.literal("Enter the Forgotten Realm before expanding the Academy."));
            return 0;
        }
        var origin = GatewayArrival.existingAcademyOrigin(level);
        if (origin == null) {
            source.sendFailure(Component.literal("No version-1 Academy Gateway Ward exists in this realm. Existing worlds are not rebuilt."));
            return 0;
        }
        var result = LivingAcademySectors.get(level).expand(level,origin);
        if (!result.success()) {
            source.sendFailure(Component.literal(result.message()));
            return 0;
        }
        source.sendSuccess(() -> Component.literal(result.message()),false);
        return 1;
    }
}
