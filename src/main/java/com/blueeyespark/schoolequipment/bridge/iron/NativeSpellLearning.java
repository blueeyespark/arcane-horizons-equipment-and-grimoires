package com.blueeyespark.schoolequipment.bridge.iron;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Objects;

/** Reads the native per-spell research gate across Iron API families. */
public final class NativeSpellLearning {
    private static final Method REQUIREMENT = resolve();
    private NativeSpellLearning() {}

    private static Method resolve() {
        for (String name : new String[]{"requiresLearning", "needsLearning"}) {
            try {
                Method method = AbstractSpell.class.getMethod(name);
                if (method.getReturnType() != boolean.class)
                    throw new IllegalStateException("Invalid native spell learning hook: " + name);
                return method;
            } catch (NoSuchMethodException absentOnThisVersion) {
                // The historical API uses needsLearning; newer releases renamed it.
            }
        }
        throw new IllegalStateException("Native Iron spell learning API unavailable");
    }

    /** Invocation retains addon overrides. Unreadable requirements never grant access. */
    public static boolean requiresLearning(AbstractSpell spell) {
        Objects.requireNonNull(spell, "Native spell required");
        try {
            return (boolean) REQUIREMENT.invoke(spell);
        } catch (InvocationTargetException providerFailure) {
            throw new IllegalStateException("Native spell learning requirement failed", providerFailure.getCause());
        } catch (ReflectiveOperationException unreadable) {
            throw new IllegalStateException("Native spell learning requirement unavailable", unreadable);
        }
    }
}
