package com.blueeyespark.schoolequipment.bridge.iron;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;

/** Detached installed-count evidence from native decoded data, never an NBT decoder
 * or upgrade writer. Callers remain responsible for validating serialized inputs. */
public final class NativeUpgradeEntries {
    public static final int MAX_DEFINITIONS = 256;
    public record Entry(ResourceLocation id, int count) {}
    private static final Class<?> DATA_TYPE;
    private static final Method COUNTS;
    static {
        try {
            DATA_TYPE = Class.forName(NativeOrbCatalog.usesDatapackRegistry()
                ? "io.redspace.ironsspellbooks.api.item.UpgradeData"
                : "io.redspace.ironsspellbooks.capabilities.magic.UpgradeData", false,
                NativeUpgradeEntries.class.getClassLoader());
            COUNTS = DATA_TYPE.getMethod(NativeOrbCatalog.usesDatapackRegistry() ? "upgrades" : "getUpgrades");
        } catch (ReflectiveOperationException changedApi) {
            throw new IllegalStateException("Native Iron upgrade evidence API changed", changedApi);
        }
    }
    private NativeUpgradeEntries() {}

    /** Reject unresolved identities instead of reporting a falsely empty investment.
     * Includes addon registrations and preserves separate definitions of one attribute. */
    public static List<Entry> read(Object nativeData, RegistryAccess access) {
        if (nativeData instanceof NativeUpgradeView view) nativeData = view.nativeUpgradeData();
        if (!DATA_TYPE.isInstance(nativeData)) throw new IllegalArgumentException("Native upgrade data required");
        try {
            Object value = COUNTS.invoke(nativeData);
            if (!(value instanceof Map<?, ?> counts) || counts.size() > MAX_DEFINITIONS)
                throw new IllegalArgumentException("Invalid or oversized native upgrade map");
            Registry<?> modern = NativeOrbCatalog.modernRegistry(access).orElse(null);
            Map<?, ?> legacy = null;
            if (!NativeOrbCatalog.usesDatapackRegistry()) {
                Class<?> api = Class.forName("io.redspace.ironsspellbooks.item.armor.UpgradeType", false,
                    NativeUpgradeEntries.class.getClassLoader());
                legacy = (Map<?, ?>) api.getField("UPGRADE_REGISTRY").get(null);
            }
            List<Entry> result = new ArrayList<>();
            java.util.Set<ResourceLocation> seen = new java.util.HashSet<>();
            long total = 0;
            for (var entry : counts.entrySet()) {
                if (!(entry.getValue() instanceof Integer count) || count < 0)
                    throw new IllegalArgumentException("Invalid native upgrade count");
                total += count;
                if (total > Integer.MAX_VALUE) throw new IllegalArgumentException("Native upgrade count overflow");
                ResourceLocation id;
                if (NativeOrbCatalog.usesDatapackRegistry()) {
                    if (!(entry.getKey() instanceof Holder<?> holder) || !holder.isBound() || modern == null)
                        throw new IllegalArgumentException("Native upgrade definition unavailable");
                    id = identity(modern, holder.value());
                } else {
                    Class<?> api = Class.forName("io.redspace.ironsspellbooks.item.armor.UpgradeType", false,
                        NativeUpgradeEntries.class.getClassLoader());
                    Object found = api.getMethod("getId").invoke(entry.getKey());
                    if (!(found instanceof ResourceLocation key) || legacy.get(key) != entry.getKey())
                        throw new IllegalArgumentException("Native legacy upgrade definition unavailable");
                    id = key;
                }
                if (id == null || !seen.add(id)) throw new IllegalArgumentException("Unresolved or duplicate native upgrade identity");
                if (count > 0) result.add(new Entry(id, count));
            }
            result.sort(Comparator.comparing(e -> e.id().toString()));
            return List.copyOf(result);
        } catch (ReflectiveOperationException changedApi) {
            throw new IllegalStateException("Cannot inspect native Iron upgrade evidence", changedApi);
        }
    }
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static ResourceLocation identity(Registry registry, Object type) {
        ResourceLocation id = registry.getKey(type);
        return id != null && registry.get(id) == type ? id : null;
    }
}
