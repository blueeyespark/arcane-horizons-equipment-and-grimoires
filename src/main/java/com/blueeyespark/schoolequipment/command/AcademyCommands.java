package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.gateway.AcademyGatewayWard;
import com.blueeyespark.schoolequipment.gateway.AcademyPortalLinks;
import com.blueeyespark.schoolequipment.gateway.GatewayDimensionTravel;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;

/**
 * Player-accessible emergency travel and observability.
 * This deliberately excludes the rejected infinite Living Academy sector grid.
 */
public final class AcademyCommands {
    private AcademyCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("arcane_horizons")
            .then(Commands.literal("grimoire")
                .then(Commands.literal("bind").executes(ctx ->
                    com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.bind(
                        ctx.getSource().getPlayerOrException()) ? 1 : 0))
                .then(Commands.literal("recall").executes(ctx ->
                    com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.recall(
                        ctx.getSource().getPlayerOrException()) ? 1 : 0))
                .then(Commands.literal("release").executes(ctx ->
                    com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.release(
                        ctx.getSource().getPlayerOrException()) ? 1 : 0)))
            .then(Commands.literal("academy")
                .then(Commands.literal("recall").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    if (!GatewayDimensionTravel.recallToAcademy(player)) {
                        ctx.getSource().sendFailure(Component.literal(
                            "The Academy recall court is unavailable here. Your saved return ticket is preserved."));
                        return 0;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Returned safely to the public Academy Gateway court."), false);
                    return 1;
                }))
                .then(Commands.literal("leave").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    if (!player.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)) {
                        ctx.getSource().sendFailure(Component.literal("You are not inside the Forgotten Realm."));
                        return 0;
                    }
                    GatewayDimensionTravel.requestReturnHome(player);
                    return 1;
                }))
                .then(Commands.literal("links").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    if (!player.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)) {
                        ctx.getSource().sendFailure(Component.literal("Check this inside the Forgotten Realm."));
                        return 0;
                    }
                    var links = AcademyPortalLinks.get(player.serverLevel());
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Shared physical-Gateway links: " + links.entranceCount()
                        + " entrances and " + links.exitCount() + " known world exits."), false);
                    return 1;
                }))
                .then(Commands.literal("syllabus")
                    .then(Commands.argument("school",
                            com.mojang.brigadier.arguments.StringArgumentType.word())
                        .suggests((ctx, builder) ->
                            net.minecraft.commands.SharedSuggestionProvider.suggest(
                                java.util.List.of("fire", "ice", "lightning", "holy",
                                    "blood", "evocation", "ender", "nature"), builder))
                        .executes(ctx -> {
                            var scholar = ctx.getSource().getPlayerOrException();
                            String name = com.mojang.brigadier.arguments.StringArgumentType
                                .getString(ctx, "school").toLowerCase(java.util.Locale.ROOT);
                            var legacy = java.util.Set.of("fire", "ice", "lightning", "holy",
                                "blood", "evocation", "ender", "nature");
                            // Do not expose an incomplete addon sanctuary or
                            // the secret forbidden ninth in public suggestions.
                            if (!legacy.contains(name)) {
                                ctx.getSource().sendFailure(Component.literal(
                                    "Only the eight public Foundations are listed here. The ninth curriculum is sealed."));
                                return 0;
                            }
                            boolean completed = com.blueeyespark.schoolequipment.gateway
                                .ForgottenSanctuaryTrial.completed(scholar, name);
                            String instruction = com.blueeyespark.schoolequipment.gateway
                                .SanctuarySchoolFocus.instruction(name);
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                "Academy " + name.toUpperCase(java.util.Locale.ROOT)
                                + " — " + (completed ? "Attuned" : "Unattuned")
                                + ". " + instruction
                                + " Charge the authentic rune, cast a matching native spell while the focus is active, "
                                + "then complete the offhand offering within five minutes."), false);
                            return 1;
                        })))
                .then(Commands.literal("library")
                    .then(Commands.argument("school",
                            com.mojang.brigadier.arguments.StringArgumentType.word())
                        .suggests((ctx, builder) ->
                            net.minecraft.commands.SharedSuggestionProvider.suggest(
                                java.util.List.of("fire", "ice", "lightning", "holy",
                                    "blood", "evocation", "ender", "nature"), builder))
                        .executes(ctx -> {
                            String school = com.mojang.brigadier.arguments.StringArgumentType
                                .getString(ctx, "school").toLowerCase(java.util.Locale.ROOT);
                            if (!com.blueeyespark.schoolequipment.gateway.AcademyLivingLibrary
                                    .request(ctx.getSource().getPlayerOrException(), school)) {
                                ctx.getSource().sendFailure(Component.literal(
                                    "No available study book. Visit the Academy Ward, use one of the eight public schools, or let the current reader finish."));
                                return 0;
                            }
                            return 1;
                        })))
                .then(Commands.literal("trials").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    var publicSchools = java.util.List.of("fire", "ice", "lightning", "holy",
                            "blood", "evocation", "ender", "nature");
                    long completed = publicSchools.stream()
                            .filter(school -> com.blueeyespark.schoolequipment.gateway.ForgottenSanctuaryTrial.completed(player, school))
                            .count();
                    ctx.getSource().sendSuccess(() -> Component.literal(
                            "Academy Foundation attunements: " + completed + " / 8"), false);
                    for (String school : publicSchools) {
                        boolean attained = com.blueeyespark.schoolequipment.gateway.ForgottenSanctuaryTrial.completed(player, school);
                        ctx.getSource().sendSuccess(() -> Component.literal(
                                "  " + Character.toUpperCase(school.charAt(0)) + school.substring(1)
                                + ": " + (attained ? "Attuned" : "Unattuned")), false);
                    }
                    if (com.blueeyespark.schoolequipment.gateway.ForgottenSanctuaryTrial.completed(player, "eldritch"))
                        ctx.getSource().sendSuccess(() -> Component.literal(
                                "A sealed ninth inscription also recognizes you."), false);
                    return 1;
                }))
                .then(Commands.literal("chamber").executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Available public Gateway Ward rooms: " + String.join(", ",
                            AcademyGatewayWard.CHAMBERS.stream().map(AcademyGatewayWard.Chamber::id).toList())
                        + ". Your arrival is determined by the physical source Gateway."), false);
                    return 1;
                }))));
        // The complete testing command tree lives in a dev-only class.
        // Production JARs omit it; no debug literal or command logic ships.
        if (AcademyCommands.class.getResource("/arcane_horizons_test_commands.enabled") != null) {
            AcademyDevTestCommands.register(event);
        }
    }
}
