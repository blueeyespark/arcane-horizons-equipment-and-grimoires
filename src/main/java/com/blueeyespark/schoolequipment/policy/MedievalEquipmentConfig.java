package com.blueeyespark.schoolequipment.policy;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;

/** Server-owned pack option. Standalone mod defaults leave all other equipment alone. */
public final class MedievalEquipmentConfig {
    public static final String FILE = "school_equipment_complements-medieval-server.toml";
    public static final List<String> DEFAULT_ITEMS = List.of(
        "cataclysm:laser_gatling", "cataclysm:wither_assault_shoulder_weapon",
        "cataclysm:void_assault_shoulder_weapon", "cataclysm:meat_shredder");
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOCKED_ITEMS;
    static {
        var builder = new ForgeConfigSpec.Builder();
        builder.push("medievalEquipment");
        ENABLED = builder.comment("Optional medieval equipment rule. False restores normal recipes, loot and use. No foreign files or saved items are deleted.")
            .define("enabled", false);
        BLOCKED_ITEMS = builder.comment("Exact player equipment IDs disabled when enabled. Missing optional mods are harmless. Up to 256 IDs; configure on the server.")
            .defineListAllowEmpty("blockedItems", DEFAULT_ITEMS,
                value -> value instanceof String text && text.length() <= 256 && ResourceLocation.tryParse(text) != null);
        builder.pop();
        SPEC = builder.build();
    }
    private MedievalEquipmentConfig() {}
}
