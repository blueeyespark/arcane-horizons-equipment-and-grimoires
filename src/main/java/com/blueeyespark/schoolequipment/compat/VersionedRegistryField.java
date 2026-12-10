package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;

/** Finds a public static provider field without initializing optional addon classes. */
public final class VersionedRegistryField {
    private VersionedRegistryField() {}

    public static Field resolve(ClassLoader loader, String name, Class<?> type, String... owners) {
        IllegalStateException failure = new IllegalStateException(
            "Unsupported addon registry API: " + name + " as " + type.getName() + " in " + Arrays.toString(owners));
        for (String owner : owners) {
            try {
                Field field = Class.forName(owner, false, loader).getField(name);
                if (Modifier.isStatic(field.getModifiers()) && field.getType() == type) return field;
                failure.addSuppressed(new NoSuchFieldException(owner + "." + name + ": static field signature differs"));
            } catch (ClassNotFoundException | NoSuchFieldException missing) {
                failure.addSuppressed(missing);
            }
        }
        throw failure;
    }
}
