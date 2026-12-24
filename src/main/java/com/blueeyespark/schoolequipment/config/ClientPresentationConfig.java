package com.blueeyespark.schoolequipment.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** Local presentation choices; never edits a provider's config or stored model selection. */
public final class ClientPresentationConfig {
    public static final String FILE = "school_equipment_complements-client.toml";
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue NATIVE_COMBAT_PLAYER_MODELS;
    static {
        var builder = new ForgeConfigSpec.Builder();
        builder.push("packPresentation");
        NATIVE_COMBAT_PLAYER_MODELS = builder.comment(
            "Prefer ordinary player models and hands when Epic Fight and the reviewed YSM integration are present.",
            "Retains YSM's stored selections, menus, projectiles, vehicles and other content. False restores provider rendering preferences.",
            "Change live with /arcane_client player-model native or provider; status reports whether the reviewed adapter is available.")
            .define("nativeCombatPlayerModels", true);
        builder.pop();
        SPEC = builder.build();
    }
    private ClientPresentationConfig() {}
}
