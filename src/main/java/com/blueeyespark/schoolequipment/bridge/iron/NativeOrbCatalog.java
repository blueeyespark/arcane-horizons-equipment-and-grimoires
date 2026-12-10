package com.blueeyespark.schoolequipment.bridge.iron;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/** Reads the installed native orb registry without linking modern-only Iron classes.
 * The datapack registry is authoritative when that API exists; an unavailable datapack
 * registry is never replaced with potentially stale legacy compatibility-cache entries. */
public final class NativeOrbCatalog {
    private NativeOrbCatalog() {}
    private static final Field MODERN_KEY = modernKey();

    private static Field modernKey() {
        try {
            return Class.forName("io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry", false,
                NativeOrbCatalog.class.getClassLoader()).getField("UPGRADE_ORB_REGISTRY_KEY");
        } catch (ClassNotFoundException legacy) {
            return null;
        } catch (ReflectiveOperationException brokenApi) {
            throw new IllegalStateException("Native Iron orb registry API changed", brokenApi);
        }
    }

    public static boolean usesDatapackRegistry() { return MODERN_KEY != null; }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Optional<Registry<?>> modernRegistry(RegistryAccess access) {
        if (MODERN_KEY == null || access == null) return Optional.empty();
        try {
            return Optional.ofNullable((Registry<?>) access.registry((ResourceKey) MODERN_KEY.get(null)).orElse(null));
        } catch (IllegalAccessException brokenApi) {
            throw new IllegalStateException("Cannot read native Iron orb registry key", brokenApi);
        }
    }

    /** Detached immutable IDs, including addon registrations. No native item or registry is modified. */
    public static Set<ResourceLocation> ids(RegistryAccess access) {
        if (MODERN_KEY != null)
            return modernRegistry(access).map(r -> Set.copyOf(r.keySet())).orElseGet(Set::of);
        try {
            Class<?> api = Class.forName("io.redspace.ironsspellbooks.item.armor.UpgradeType", true,
                NativeOrbCatalog.class.getClassLoader());
            Object value = api.getField("UPGRADE_REGISTRY").get(null);
            if (!(value instanceof Map<?, ?> registry)) throw new IllegalStateException("Invalid native legacy orb registry");
            Set<ResourceLocation> ids = new TreeSet<>();
            for (Object id : registry.keySet()) {
                if (!(id instanceof ResourceLocation key)) throw new IllegalStateException("Invalid native legacy orb identity");
                ids.add(key);
            }
            return Set.copyOf(ids);
        } catch (ReflectiveOperationException brokenApi) {
            throw new IllegalStateException("Cannot read native legacy Iron orb registry", brokenApi);
        }
    }
}
