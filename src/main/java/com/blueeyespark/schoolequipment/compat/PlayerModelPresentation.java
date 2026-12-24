package com.blueeyespark.schoolequipment.compat;

import com.blueeyespark.schoolequipment.config.ClientPresentationConfig;
import net.minecraftforge.common.ForgeConfigSpec;

/** Wraps only reviewed native YSM render checks, leaving provider state and configuration intact. */
public final class PlayerModelPresentation {
    public static final String FLAG = "arcanehorizons.compat.ysm.native_player";
    private PlayerModelPresentation() {}

    public static boolean available() {
        return Boolean.getBoolean(FLAG);
    }

    public static Object disabledForCombat(ForgeConfigSpec.BooleanValue nativePreference) {
        boolean nativeDisabled = nativePreference.get();
        boolean preferOrdinary = available() && ClientPresentationConfig.SPEC.isLoaded()
            && ClientPresentationConfig.NATIVE_COMBAT_PLAYER_MODELS.get();
        return nativeDisabled || preferOrdinary;
    }
}
