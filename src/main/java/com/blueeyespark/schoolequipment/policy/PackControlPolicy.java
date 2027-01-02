package com.blueeyespark.schoolequipment.policy;

import com.mojang.brigadier.arguments.BoolArgumentType;
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.server.ServerLifecycleHooks;

/** Server-owned selection of reviewed gameplay components. Defaults preserve upstream rules. */
public final class PackControlPolicy {
    public static final String FILE = "school_equipment_complements-pack-server.toml";
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue DAC_REPLACEMENTS;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> DAC_ORIGINAL_MOBS;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOCKED_SPELLS;
    static {
        var builder = new ForgeConfigSpec.Builder();
        builder.push("packControl");
        DAC_REPLACEMENTS = builder.comment("Allow Dungeons and Combat EpicFied to replace original mobs. False keeps original mobs on future joins; existing EpicFied mobs keep their gear, stats and AI. Requires the reviewed runtime adapter.")
            .define("dacMobReplacements", true);
        DAC_ORIGINAL_MOBS = builder.comment("Exact ORIGINAL entity IDs excluded from EpicFied replacement, even when replacements are enabled. No entity deletion or spawn cancellation. Other addon handlers remain native. Maximum 256 IDs.")
            .defineListAllowEmpty("dacOriginalMobs", List.<String>of(), PackControlPolicy::validId);
        BLOCKED_SPELLS = builder.comment("Exact spell IDs denied at Iron's cancellable player pre-cast event, before casting costs. Does not delete learned spells or affect NPC/direct addon casting that bypasses this event. Maximum 256 IDs.")
            .defineListAllowEmpty("blockedPlayerSpells", List.<String>of(), PackControlPolicy::validId);
        builder.pop();
        SPEC = builder.build();
    }
    private PackControlPolicy() {}
    private static boolean validId(Object value) {
        return value instanceof String id && id.length() <= 256 && ResourceLocation.tryParse(id) != null;
    }
    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SPEC, FILE);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, PackControlPolicy::preCast);
        MinecraftForge.EVENT_BUS.addListener(PackControlPolicy::commands);
    }
    /** Called only at the original addon's replacement decision, after its own entity initialization. */
    public static boolean keepOriginalDacMob(ResourceLocation originalId) {
        return ServerLifecycleHooks.getCurrentServer() != null && SPEC.isLoaded()
            && keepOriginal(DAC_REPLACEMENTS.get(), DAC_ORIGINAL_MOBS.get(), originalId);
    }
    static boolean keepOriginal(boolean replacements, List<? extends String> exceptions, ResourceLocation id) {
        return !replacements || id != null && exceptions.contains(id.toString());
    }
    private static void preCast(SpellPreCastEvent event) {
        if (event.getEntity().level().isClientSide || !SPEC.isLoaded() || event.isCanceled()) return;
        if (BLOCKED_SPELLS.get().contains(event.getSpellId())) {
            event.setCanceled(true);
            event.getEntity().displayClientMessage(Component.literal("This spell is disabled by this server's pack rules."), true);
        }
    }
    private static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("arcane_horizons")
            .then(Commands.literal("pack").requires(source -> source.hasPermission(2))
                .then(Commands.literal("status").executes(context -> {
                    context.getSource().sendSuccess(() -> Component.literal("Arcane Horizons pack controls: DAC replacements="
                        + DAC_REPLACEMENTS.get() + "; original-mob exceptions=" + DAC_ORIGINAL_MOBS.get().size()
                        + "; blocked player spells=" + BLOCKED_SPELLS.get().size()
                        + "; DAC reviewed adapter=" + Boolean.getBoolean("arcanehorizons.compat.dac.selection")
                        + ". Server file: " + FILE), false);
                    return 1;
                }))
                .then(Commands.literal("dac-replacements").then(Commands.argument("enabled", BoolArgumentType.bool()).executes(context -> {
                    if (!Boolean.getBoolean("arcanehorizons.compat.dac.selection")) {
                        context.getSource().sendFailure(Component.literal("The reviewed DAC replacement adapter is unavailable. Provider behavior is unchanged."));
                        return 0;
                    }
                    DAC_REPLACEMENTS.set(BoolArgumentType.getBool(context, "enabled"));
                    SPEC.save();
                    context.getSource().sendSuccess(() -> Component.literal("DAC replacement rule saved; applies on future entity joins."), true);
                    return 1;
                })))
                .then(Commands.literal("dac-original").then(Commands.argument("entity", ResourceLocationArgument.id())
                    .then(Commands.argument("keepOriginal", BoolArgumentType.bool()).executes(context -> edit(context.getSource(), DAC_ORIGINAL_MOBS,
                        ResourceLocationArgument.getId(context, "entity"), BoolArgumentType.getBool(context, "keepOriginal"))))))
                .then(Commands.literal("spell-block").then(Commands.argument("spell", ResourceLocationArgument.id())
                    .then(Commands.argument("blocked", BoolArgumentType.bool()).executes(context -> edit(context.getSource(), BLOCKED_SPELLS,
                        ResourceLocationArgument.getId(context, "spell"), BoolArgumentType.getBool(context, "blocked"))))))));
    }
    private static int edit(net.minecraft.commands.CommandSourceStack source,
            ForgeConfigSpec.ConfigValue<List<? extends String>> option, ResourceLocation id, boolean add) {
        var values = new ArrayList<String>(option.get());
        values.remove(id.toString());
        if (add) {
            if (values.size() >= 256) {
                source.sendFailure(Component.literal("Pack policy is limited to 256 exact IDs."));
                return 0;
            }
            values.add(id.toString());
        }
        option.set(List.copyOf(values));
        SPEC.save();
        source.sendSuccess(() -> Component.literal("Pack rule saved: " + id + " = " + add + ". See /arcane_horizons pack status."), true);
        return 1;
    }
}
