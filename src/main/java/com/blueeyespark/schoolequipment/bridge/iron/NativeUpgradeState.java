package com.blueeyespark.schoolequipment.bridge.iron;

import java.lang.reflect.InvocationTargetException;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Strict read-only investment boundary across the native Java and datapack API families.
 * Native decoders only receive copies. Unknown investment never becomes a fresh item. */
public final class NativeUpgradeState {
    private static final String MODERN = "irons_spellbooks:upgrade_data", LEGACY = "ISBUpgrades";
    public record Snapshot(Object nativeData, Map<ResourceLocation,Integer> counts, String slot) {
        public Snapshot { Objects.requireNonNull(nativeData); counts = Map.copyOf(counts); Objects.requireNonNull(slot); }
        public int total() { return counts.values().stream().mapToInt(Integer::intValue).sum(); }
    }
    private record Saved(Map<ResourceLocation,Integer> counts, String slot) {}
    private NativeUpgradeState() {}

    public static Snapshot read(ItemStack original, RegistryAccess access) {
        Objects.requireNonNull(original, "Native item required");
        ItemStack copy = original.copy();
        boolean modern = NativeOrbCatalog.usesDatapackRegistry();
        CompoundTag tag = copy.getTag();
        if (!modern && tag != null && tag.contains(MODERN))
            throw new IllegalArgumentException("Newer native investment cannot be interpreted by historical Iron");
        Saved saved = tag == null ? new Saved(Map.of(), "")
            : modern && tag.contains(MODERN) ? modern(tag)
            : tag.contains(LEGACY) ? legacy(tag, modern) : new Saved(Map.of(), "");
        Set<ResourceLocation> live = NativeOrbCatalog.ids(access);
        for (var id : saved.counts().keySet()) if (!live.contains(id))
            throw new IllegalArgumentException("Saved native upgrade definition unavailable: " + id);
        long total = 0;
        for (int count : saved.counts().values()) {
            total += count;
            if (total > Integer.MAX_VALUE) throw new IllegalArgumentException("Saved orb total exceeds native integer range");
        }
        Map<ResourceLocation,Integer> positive = new TreeMap<>();
        saved.counts().forEach((id,count) -> { if (count > 0) positive.put(id,count); });
        try {
            Class<?> dataType = Class.forName("io.redspace.ironsspellbooks." + (modern ? "api.item." : "capabilities.magic.") + "UpgradeData",
                true, NativeUpgradeState.class.getClassLoader());
            Object nativeData;
            if (saved.counts().isEmpty() && saved.slot().isEmpty()) nativeData = dataType.getField("NONE").get(null);
            else if (modern) {
                Registry<?> registry = NativeOrbCatalog.modernRegistry(access).orElseThrow(
                    () -> new IllegalArgumentException("Live native upgrade registry required"));
                Map<Holder<?>,Integer> resolved = new LinkedHashMap<>();
                saved.counts().forEach((id,count) -> resolved.put(holder(registry,id),count));
                // The native record constructor preserves live holders, slot and counts
                // without depending on Iron's process-wide backwards-compatibility cache.
                nativeData = dataType.getConstructor(Map.class,String.class).newInstance(Map.copyOf(resolved), saved.slot());
            } else nativeData = dataType.getMethod("getUpgradeData",ItemStack.class).invoke(null,copy);
            Map<ResourceLocation,Integer> decoded = new TreeMap<>();
            for (var entry : NativeUpgradeEntries.read(nativeData,access)) decoded.put(entry.id(),entry.count());
            if (!decoded.equals(positive)) throw new IllegalArgumentException("Native decoder lost saved upgrade investment");
            if (!saved.slot().isEmpty()) {
                Object slot = dataType.getMethod("getUpgradedSlot").invoke(nativeData);
                if (!saved.slot().equals(slot)) throw new IllegalArgumentException("Native decoder changed saved upgrade slot");
            }
            return new Snapshot(nativeData,positive,saved.slot());
        } catch (InvocationTargetException failedProvider) {
            throw new IllegalStateException("Native upgrade decoding failed",failedProvider.getCause());
        } catch (ReflectiveOperationException changedApi) {
            throw new IllegalStateException("Native upgrade state API unavailable",changedApi);
        }
    }
    private static Saved modern(CompoundTag tag) {
        if (!tag.contains(MODERN,Tag.TAG_COMPOUND)) throw new IllegalArgumentException("Invalid native upgrade root");
        CompoundTag root = tag.getCompound(MODERN);
        if (!root.contains("upgrades",Tag.TAG_COMPOUND)) throw new IllegalArgumentException("Invalid native upgrade map");
        CompoundTag encoded = root.getCompound("upgrades");
        if (encoded.size() > NativeUpgradeEntries.MAX_DEFINITIONS) throw new IllegalArgumentException("Saved orb definitions exceed the inspection limit");
        Map<ResourceLocation,Integer> counts = new LinkedHashMap<>();
        for (String key : encoded.getAllKeys()) put(counts,key,integer(encoded,key));
        return new Saved(counts,slot(root));
    }
    private static Saved legacy(CompoundTag tag, boolean acceptsModernLegacyCodec) {
        if (!(tag.get(LEGACY) instanceof ListTag list))
            throw new IllegalArgumentException("Invalid historical upgrade list");
        if (list.size() > NativeUpgradeEntries.MAX_DEFINITIONS)
            throw new IllegalArgumentException("Saved orb definitions exceed the inspection limit");
        Map<ResourceLocation,Integer> counts = new LinkedHashMap<>();
        String slot = null;
        for (Tag value : list) {
            if (!(value instanceof CompoundTag entry) || !entry.contains("id",Tag.TAG_STRING))
                throw new IllegalArgumentException("Invalid historical upgrade entry");
            String currentSlot = slot(entry);
            if (slot != null && !slot.equals(currentSlot)) throw new IllegalArgumentException("Conflicting historical upgrade slots");
            slot = currentSlot;
            int count;
            if (entry.contains("upgrades")) {
                count = integer(entry,"upgrades");
                if (entry.contains("count") && integer(entry,"count") != count)
                    throw new IllegalArgumentException("Conflicting historical upgrade counts");
            } else if (acceptsModernLegacyCodec) count = integer(entry,"count");
            else throw new IllegalArgumentException("Historical native upgrade count missing");
            put(counts,entry.getString("id"),count);
        }
        return new Saved(counts,slot == null ? "" : slot);
    }
    private static int integer(CompoundTag entry, String key) {
        if (!entry.contains(key,Tag.TAG_INT) || entry.getInt(key) < 0)
            throw new IllegalArgumentException("Invalid native upgrade count");
        return entry.getInt(key);
    }
    private static String slot(CompoundTag entry) {
        if (!entry.contains("slot",Tag.TAG_STRING)) throw new IllegalArgumentException("Native upgrade slot missing");
        String slot = entry.getString("slot");
        if (slot.isBlank() || slot.length() > 256) throw new IllegalArgumentException("Invalid native upgrade slot");
        return slot;
    }
    private static void put(Map<ResourceLocation,Integer> counts, String raw, int count) {
        ResourceLocation id = ResourceLocation.tryParse(raw);
        if (id == null || counts.putIfAbsent(id,count) != null) throw new IllegalArgumentException("Invalid or duplicate native upgrade identity");
    }
    private static <T> Holder<T> holder(Registry<T> registry, ResourceLocation id) {
        T value = registry.getOptional(id).orElseThrow(() -> new IllegalArgumentException("Native upgrade definition unavailable"));
        return registry.getResourceKey(value).flatMap(registry::getHolder)
            .orElseThrow(() -> new IllegalArgumentException("Native upgrade holder unavailable"));
    }
}
