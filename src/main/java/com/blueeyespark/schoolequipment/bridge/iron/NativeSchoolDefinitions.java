package com.blueeyespark.schoolequipment.bridge.iron;

import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.registries.ForgeRegistries;

/** Read-only declared school metadata. Native casting hooks/configuration remain authoritative. */
public final class NativeSchoolDefinitions {
    public record Definition(ResourceLocation registeredId, ResourceLocation nativeId,
            Optional<ResourceLocation> power, Optional<ResourceLocation> resistance,
            Optional<ResourceLocation> focus, Optional<ResourceLocation> damageType,
            Optional<Boolean> requiresLearning, Optional<Boolean> allowLooting, List<String> unresolved) {
        public Definition { unresolved = List.copyOf(unresolved); }
    }
    public record Snapshot(List<Definition> definitions, Map<ResourceLocation, String> rejected) {
        public Snapshot { definitions = List.copyOf(definitions); rejected = Map.copyOf(rejected); }
        public static Snapshot empty() { return new Snapshot(List.of(), Map.of()); }
    }
    private NativeSchoolDefinitions() {}

    public static Snapshot snapshot(RegistryAccess access) {
        List<Definition> definitions = new ArrayList<>();
        Map<ResourceLocation, String> rejected = new TreeMap<>();
        for (var entry : SchoolRegistry.REGISTRY.get().getEntries()) {
            ResourceLocation id = entry.getKey().location();
            try { definitions.add(inspect(id, entry.getValue(), access)); }
            catch (RuntimeException | LinkageError failure) { rejected.put(id, failure.getClass().getSimpleName()); }
        }
        definitions.sort(Comparator.comparing(d -> d.registeredId().toString()));
        return new Snapshot(definitions, rejected);
    }

    /** Keep registry identity and native aliases separate; neither is renamed or fabricated. */
    public static Definition inspect(ResourceLocation registeredId, SchoolType school, RegistryAccess access) {
        Objects.requireNonNull(registeredId); Objects.requireNonNull(school);
        ResourceLocation nativeId = Objects.requireNonNull(school.getId(), "Native school ID unavailable");
        List<String> unresolved = new ArrayList<>();
        var power = attribute(school, "powerAttribute", unresolved);
        var resistance = attribute(school, "resistanceAttribute", unresolved);
        Optional<ResourceLocation> focus = Optional.empty(), damage = Optional.empty();
        try {
            Object raw = field("focus").get(school);
            if (raw instanceof TagKey<?> tag) focus = Optional.of(tag.location());
            else if (raw != null) unresolved.add("focus: unsupported native metadata");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) { unresolved.add("focus: unreadable"); }
        try {
            ResourceKey<?> key = school.getDamageType();
            if (key != null) {
                damage = Optional.of(key.location());
                if (access != null && access.registry(Registries.DAMAGE_TYPE).isPresent()
                        && !access.registryOrThrow(Registries.DAMAGE_TYPE).containsKey(key.location()))
                    unresolved.add("damageType: absent from live registry");
            }
        } catch (RuntimeException | LinkageError failure) { unresolved.add("damageType: unreadable"); }
        return new Definition(registeredId, nativeId, power, resistance, focus, damage,
                flag(school, "requiresLearning", unresolved), flag(school, "allowLooting", unresolved), unresolved);
    }

    private static Optional<ResourceLocation> attribute(SchoolType school, String name, List<String> unresolved) {
        try {
            Object raw = field(name).get(school);
            if (raw instanceof LazyOptional<?> lazy) raw = lazy.resolve().orElse(null);
            else if (raw instanceof Supplier<?> supplier) raw = supplier.get();
            if (raw == null) return Optional.empty(); // An absent native optional attribute is legitimate.
            if (raw instanceof Attribute attribute) {
                ResourceLocation id = ForgeRegistries.ATTRIBUTES.getKey(attribute);
                if (id != null && ForgeRegistries.ATTRIBUTES.getValue(id) == attribute) return Optional.of(id);
            }
            unresolved.add(name + ": unregistered or unsupported native attribute");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) { unresolved.add(name + ": unreadable"); }
        return Optional.empty();
    }

    private static Optional<Boolean> flag(SchoolType school, String name, List<String> unresolved) {
        try {
            Field field = field(name);
            if (field.getType() != boolean.class) throw new IllegalStateException("Unexpected native flag type");
            return Optional.of(field.getBoolean(school));
        } catch (NoSuchFieldException historicalApi) {
            return Optional.empty(); // Unknown is not an invented permission or restriction.
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            unresolved.add(name + ": unreadable"); return Optional.empty();
        }
    }

    private static Field field(String name) throws ReflectiveOperationException {
        Field field = SchoolType.class.getDeclaredField(name);
        if (!field.trySetAccessible()) throw new IllegalAccessException("Native school metadata unavailable");
        return field;
    }
}
