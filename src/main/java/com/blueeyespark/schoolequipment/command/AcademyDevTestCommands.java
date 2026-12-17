package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.gateway.GatewayDimensionTravel;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;

/** Dev-only commands. Entire class excluded from production artifacts. */
public final class AcademyDevTestCommands {
    private AcademyDevTestCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("arcane_horizons")
            .then(Commands.literal("test").requires(source -> source.hasPermission(2))
                .then(Commands.literal("ritual").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    var focus = player.blockPosition().below();
                    var state = player.serverLevel().getBlockState(focus);
                    if (!state.is(com.blueeyespark.schoolequipment.gateway.GatewayRunestones.MANA_FOCUS.get())) {
                        ctx.getSource().sendFailure(Component.literal(
                            "Stand directly on your real Mana Focus; its block must be beneath your feet."));
                        return 0;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        com.blueeyespark.schoolequipment.gateway.GatewayManaRitual
                            .inspection(player.serverLevel(), focus)), false);
                    return 1;
                }))
                .then(Commands.literal("schools").executes(ctx -> {
                    // Read actual loaded school IDs, not the 234-archive
                    // manifest's display names, which aren't registry proof.
                    var found = com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry
                            .discovered();
                    long addons = found.stream()
                        .filter(s -> s.legacyChalkIndex().isEmpty()).count();
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Live Iron school registry: " + found.size()
                        + " school IDs; " + addons + " addon schools. "
                        + "Addon runestones accept only installed IDs."), false);
                    for (var school : found) {
                        if (school.legacyChalkIndex().isPresent()) continue;
                        var runeId = new net.minecraft.resources.ResourceLocation(
                            school.id().getNamespace(), school.id().getPath() + "_rune");
                        boolean hasNativeRune = net.minecraftforge.registries.ForgeRegistries.ITEMS
                            .containsKey(runeId);
                        ctx.getSource().sendSuccess(() -> Component.literal(
                            school.id() + " | native rune item=" + hasNativeRune
                            + " | dedicated rune block=" + school.hasRunestone()
                            + " | generic Addon Runestone=available"), false);
                    }
                    return (int) addons;
                }))
                .then(Commands.literal("tools").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    var inventory = player.getInventory();
                    // No outside items, no other mods: issue one of each
                    // genuine chalk tier and our brush for visual comparison.
                    var samples = new net.minecraft.world.item.ItemStack[]{
                        new net.minecraft.world.item.ItemStack(
                            com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ARCANE_CHALK.get()),
                        new net.minecraft.world.item.ItemStack(
                            com.blueeyespark.schoolequipment.gateway.GatewayRunestones.INFUSED_CHALK.get()),
                        new net.minecraft.world.item.ItemStack(
                            com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ANCIENT_CHALK.get()),
                        new net.minecraft.world.item.ItemStack(
                            com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ARCANE_BRUSH.get())
                    };
                    int added = 0;
                    for (var stack : samples)
                        if (inventory.add(stack)) added++;
                    final int given = added;
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Gave " + given + "/4 authentic chalk/brush samples. "
                        + "Hold each in first/third person; right-click air to switch school "
                        + "and watch the colored nib update. Check inventory space if incomplete."), false);
                    return added;
                }))
                .then(Commands.literal("chalk").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    var level = player.serverLevel();
                    var origin = player.blockPosition().south(2);
                    // An intentionally tiny, non-invasive 9x4 ink palette.
                    // Every mark must have a rigid floor and empty target
                    // before any drawing happens.
                    for (int x = 0; x < 9; x++) for (int z = 0; z < 4; z++) {
                        var pos = origin.offset(x - 4, 0, z);
                        if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)
                                || !level.getBlockState(pos).isAir()
                                || !com.blueeyespark.schoolequipment.gateway.GatewayRunestones
                                    .CHALK_MARK.get().defaultBlockState().canSurvive(level, pos)) {
                            ctx.getSource().sendFailure(Component.literal(
                                "Chalk palette refused: use an open, level 9x4 plot with a solid floor."));
                            return 0;
                        }
                    }
                    for (int x = 0; x < 9; x++) for (int z = 0; z < 4; z++) {
                        var pos = origin.offset(x - 4, 0, z);
                        var stroke = switch (z) {
                            case 0 -> com.blueeyespark.schoolequipment.gateway.ChalkStroke.GLYPH;
                            case 1 -> com.blueeyespark.schoolequipment.gateway.ChalkStroke.LINE;
                            case 2 -> com.blueeyespark.schoolequipment.gateway.ChalkStroke.ARC;
                            default -> com.blueeyespark.schoolequipment.gateway.ChalkStroke.CIRCLE;
                        };
                        var mark = com.blueeyespark.schoolequipment.gateway.GatewayRunestones
                            .CHALK_MARK.get().defaultBlockState()
                            .setValue(com.blueeyespark.schoolequipment.gateway.ChalkMarkBlock.SCHOOL, x)
                            .setValue(com.blueeyespark.schoolequipment.gateway.ChalkMarkBlock.STROKE, stroke)
                            .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING,
                                net.minecraft.core.Direction.NORTH);
                        level.setBlock(pos, mark, 3);
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Chalk palette generated: nine schools across, glyph/line/arc/circle in four rows. "
                        + "Compare rune art and school-tinted strokes; no mana or ingredients spent."), false);
                    return 1;
                }))
                .then(Commands.literal("chapel").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    if (!player.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)) {
                        ctx.getSource().sendFailure(Component.literal(
                            "Chapel preview must run inside the Forgotten Realm in a disposable world."));
                        return 0;
                    }
                    var origin = player.blockPosition();
                    if (!com.blueeyespark.schoolequipment.gateway.ForgottenChapelFeature
                            .build(player.serverLevel(), origin, false)) {
                        ctx.getSource().sendFailure(Component.literal(
                            "No flat, clear 13x13 chapel plot here. Find solid, dry ground with ten clear blocks above."));
                        return 0;
                    }
                    // Report which optional pieces actually passed terrain safety.
                    boolean crypt = player.serverLevel().getBlockState(origin.offset(4, 0, -2))
                        .is(net.minecraft.world.level.block.Blocks.SPRUCE_TRAPDOOR);
                    boolean galleries = player.serverLevel().getBlockState(origin.offset(12, 0, 0))
                        .is(net.minecraft.world.level.block.Blocks.STONE_BRICKS)
                        || player.serverLevel().getBlockState(origin.offset(12, 0, 0))
                        .is(net.minecraft.world.level.block.Blocks.CHISELED_DEEPSLATE);
                    boolean outbuildings = player.serverLevel()
                        .getBlockState(origin.offset(8, 0, 11))
                        .is(net.minecraft.world.level.block.Blocks.SMITHING_TABLE);
                    boolean deeperArchive = player.serverLevel()
                        .getBlockState(origin.offset(-2, -5, -3))
                        .is(net.minecraft.world.level.block.Blocks.CHEST);
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Chapel preview placed. Library galleries=" + galleries
                        + ", underground scriptorium=" + crypt
                        + ", detached scholar houses=" + outbuildings
                        + ", lower guarded archive=" + deeperArchive
                        + ". Read the cache manuscript and repair the eastern chalk line."), false);
                    return 1;
                }))
                .then(Commands.literal("gateway").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    if (!com.blueeyespark.schoolequipment.gateway.GatewayTestArena.build(player))
                        return 0;
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Ritual test arena ready. Cast an actual Iron spell while standing on its Mana Focus."), false);
                    return 1;
                }))
                .then(Commands.literal("enter").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    if (!GatewayDimensionTravel.testingEnterAcademy(player)) {
                        ctx.getSource().sendFailure(Component.literal(
                            "Test entry blocked: already in the Realm, missing Realm/Academy, unsafe arrival, or an existing return ticket. Use a disposable world and check the server log."));
                        return 0;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Testing: arrived at the real saved Academy. Use /arcane_horizons test leave to return."), false);
                    return 1;
                }))
                .then(Commands.literal("leave").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    if (!player.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)) {
                        ctx.getSource().sendFailure(Component.literal("Test leave only works in the Forgotten Realm."));
                        return 0;
                    }
                    GatewayDimensionTravel.requestReturnHome(player);
                    return 1;
                }))
                .then(Commands.literal("academy").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    if (!GatewayDimensionTravel.recallToAcademy(player)) {
                        ctx.getSource().sendFailure(Component.literal(
                            "The saved Academy is not available or there is no safe landing."));
                        return 0;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal("Returned to the saved Academy."), false);
                    return 1;
                }))
                .then(Commands.literal("status").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    boolean inRealm = player.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM);
                    var realm = player.server.getLevel(GatewayDimensionTravel.FORGOTTEN_REALM);
                    var origin = realm == null ? null :
                        com.blueeyespark.schoolequipment.gateway.GatewayArrival.existingAcademyOrigin(realm);
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Arcane Horizons test: dimension=" + player.serverLevel().dimension().location()
                        + "; biome=" + player.serverLevel().getBiome(player.blockPosition())
                            .unwrapKey().map(key -> key.location().toString()).orElse("unknown")
                        + "; Academy=" + (origin == null ? "not initialized" : origin.toShortString())
                        + "; inside Realm=" + inRealm), false);
                    return 1;
                }))
                .then(Commands.literal("help").executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Testing commands: /arcane_horizons test tools | chalk | chapel | gateway | ritual | enter | leave | academy | status. "
                        + "These are operator-only and do not simulate the nine-school ritual."), false);
                    return 1;
                }))));
    }
}
