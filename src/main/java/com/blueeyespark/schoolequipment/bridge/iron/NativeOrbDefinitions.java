package com.blueeyespark.schoolequipment.bridge.iron;

import java.lang.reflect.Method;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.registries.ForgeRegistries;

/** Detached native orb metadata across Java-registry and datapack-registry Iron releases.
 * Never consults the legacy compatibility cache or modifies native definitions. */
public final class NativeOrbDefinitions {
    public record Definition(ResourceLocation id, ResourceLocation attribute, double amount,
                             AttributeModifier.Operation operation) {}
    public record Snapshot(List<Definition> definitions, Set<ResourceLocation> rejected) {
        public Snapshot { definitions = List.copyOf(definitions); rejected = Set.copyOf(rejected); }
    }
    private static final Class<?> TYPE;
    private static final Method ATTRIBUTE, AMOUNT, OPERATION, LEGACY_ID;
    static {
        try {
            boolean modern = NativeOrbCatalog.usesDatapackRegistry();
            TYPE = Class.forName("io.redspace.ironsspellbooks.item.armor." + (modern ? "UpgradeOrbType" : "UpgradeType"),
                    false, NativeOrbDefinitions.class.getClassLoader());
            ATTRIBUTE = TYPE.getMethod(modern ? "attribute" : "getAttribute");
            AMOUNT = TYPE.getMethod(modern ? "amount" : "getAmountPerUpgrade");
            OPERATION = TYPE.getMethod(modern ? "operation" : "getOperation");
            LEGACY_ID = modern ? null : TYPE.getMethod("getId");
        } catch (ReflectiveOperationException changedApi) {
            throw new IllegalStateException("Native Iron orb definition API changed", changedApi);
        }
    }
    private NativeOrbDefinitions() {}

    public static Snapshot snapshot(RegistryAccess access) {
        if (NativeOrbCatalog.usesDatapackRegistry())
            return fromRegistry(NativeOrbCatalog.modernRegistry(access).orElse(null));
        try {
            Object raw = TYPE.getField("UPGRADE_REGISTRY").get(null);
            if (!(raw instanceof Map<?, ?> registry)) throw new IllegalStateException("Invalid native orb registry");
            Map<ResourceLocation, Object> entries = new TreeMap<>();
            for (var entry : registry.entrySet()) {
                if (!(entry.getKey() instanceof ResourceLocation id)) throw new IllegalStateException("Invalid native orb key");
                entries.put(id, entry.getValue());
            }
            return decode(entries);
        } catch (ReflectiveOperationException changedApi) {
            throw new IllegalStateException("Cannot inspect native orb definitions", changedApi);
        }
    }

    /** The supplied live registry is authoritative, including when it is absent. */
    public static Snapshot fromRegistry(Registry<?> registry) {
        if (!NativeOrbCatalog.usesDatapackRegistry() || registry == null) return new Snapshot(List.of(), Set.of());
        Map<ResourceLocation, Object> entries = new TreeMap<>();
        for (ResourceLocation id : registry.keySet()) entries.put(id, registry.get(id));
        return decode(entries);
    }

    private static Snapshot decode(Map<ResourceLocation, Object> entries) {
        List<Definition> result = new ArrayList<>();
        Set<ResourceLocation> rejected = new TreeSet<>();
        for (var entry : entries.entrySet()) {
            try {
                Object type = entry.getValue();
                if (!TYPE.isInstance(type) || LEGACY_ID != null && !entry.getKey().equals(LEGACY_ID.invoke(type)))
                    throw new IllegalArgumentException("Unresolved native orb identity");
                Object raw = ATTRIBUTE.invoke(type);
                if (raw instanceof Holder<?> holder) raw = holder.isBound() ? holder.value() : null;
                if (!(raw instanceof Attribute attribute)) throw new IllegalArgumentException("Native attribute unavailable");
                ResourceLocation attributeId = ForgeRegistries.ATTRIBUTES.getKey(attribute);
                if (attributeId == null || ForgeRegistries.ATTRIBUTES.getValue(attributeId) != attribute)
                    throw new IllegalArgumentException("Unregistered native attribute");
                Object amountValue = AMOUNT.invoke(type);
                Object operationValue = OPERATION.invoke(type);
                if (!(amountValue instanceof Number amount) || !Double.isFinite(amount.doubleValue())
                        || !(operationValue instanceof AttributeModifier.Operation operation))
                    throw new IllegalArgumentException("Invalid native orb modifier");
                result.add(new Definition(entry.getKey(), attributeId, amount.doubleValue(), operation));
            } catch (ReflectiveOperationException | RuntimeException | LinkageError unsafeDefinition) {
                rejected.add(entry.getKey());
            }
        }
        return new Snapshot(result, rejected);
    }
}
