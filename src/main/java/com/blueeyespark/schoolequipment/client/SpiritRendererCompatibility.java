package com.blueeyespark.schoolequipment.client;

/** Choose the provider's existing supported renderer branch without changing its config. */
public final class SpiritRendererCompatibility {
    private static final String ROOT = "com/github/L_Ender/cataclysm/client/render/entity/";
    private SpiritRendererCompatibility() {}
    public static boolean useLatest(boolean configured) {
        if (configured) return true;
        ClassLoader loader = SpiritRendererCompatibility.class.getClassLoader();
        boolean legacy = loader.getResource(ROOT + "Ancient_Remnant_Rework_Renderer.class") != null;
        boolean latest = loader.getResource(ROOT + "Ancient_Remnant_Renderer.class") != null;
        if (!legacy && latest) {
            org.slf4j.LoggerFactory.getLogger("Arcane Horizons").info("AH_SPIRIT_RENDERER_NATIVE_AUTO latest");
            return true;
        }
        return false;
    }
}
