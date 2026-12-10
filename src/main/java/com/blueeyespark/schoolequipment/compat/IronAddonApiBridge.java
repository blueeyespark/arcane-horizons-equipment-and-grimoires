package com.blueeyespark.schoolequipment.compat;

import io.redspace.ironsspellbooks.entity.mobs.goals.GenericCopyOwnerTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericFollowOwnerGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericOwnerHurtByTargetGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.GenericOwnerHurtTargetGoal;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

/** Narrow runtime adapters for original addon call sites compiled against older Iron APIs. */
public final class IronAddonApiBridge {
    private static final ConcurrentHashMap<String, Supplier<?>> PARTICLES = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Constructor<?>> GOALS = new ConcurrentHashMap<>();
    private static volatile Constructor<?> shockwaveConstructor;

    private IronAddonApiBridge() {}

    public static Object particle(String name) {
        if (!"BLOOD_PARTICLE".equals(name) && !"FIRE_PARTICLE".equals(name)) {
            throw new IllegalArgumentException("Unreviewed native particle: " + name);
        }
        return PARTICLES.computeIfAbsent(name, key -> {
            try {
                Object value = Class.forName("io.redspace.ironsspellbooks.registries.ParticleRegistry").getField(key).get(null);
                if (value instanceof Supplier<?> supplier) return supplier;
                throw new IllegalStateException("Native particle field is not a Supplier: " + key);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Native particle API changed: " + key, failure);
            }
        }).get();
    }

    public static Object shockwave(Vec3 position, float radius, ParticleType<?> particle) {
        Constructor<?> constructor = shockwaveConstructor;
        if (constructor == null) {
            for (String name : new String[] {
                    "io.redspace.ironsspellbooks.network.spell.ClientboundParticleShockwave",
                    "io.redspace.ironsspellbooks.network.particles.ShockwaveParticlesPacket"}) {
                try {
                    constructor = Class.forName(name).getConstructor(Vec3.class, float.class, ParticleType.class);
                    break;
                } catch (ClassNotFoundException absent) {
                    // Only the documented package migration is supported.
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Native shockwave constructor changed: " + name, failure);
                }
            }
            if (constructor == null) throw new IllegalStateException("No supported native shockwave packet");
            shockwaveConstructor = constructor;
        }
        return construct(constructor, new Object[] {position, radius, particle});
    }

    public static GenericOwnerHurtByTargetGoal hurtBy(Mob mob, Supplier<? extends Entity> owner) {
        return goal(GenericOwnerHurtByTargetGoal.class, Mob.class, mob, owner);
    }

    public static GenericOwnerHurtTargetGoal hurtTarget(Mob mob, Supplier<? extends Entity> owner) {
        return goal(GenericOwnerHurtTargetGoal.class, Mob.class, mob, owner);
    }

    public static GenericCopyOwnerTargetGoal copyTarget(PathfinderMob mob, Supplier<? extends Entity> owner) {
        return goal(GenericCopyOwnerTargetGoal.class, PathfinderMob.class, mob, owner);
    }

    public static GenericFollowOwnerGoal follow(PathfinderMob mob, Supplier<? extends Entity> owner,
            double speed, float start, float stop, boolean canFly, float teleportDistance) {
        return goal(GenericFollowOwnerGoal.class, PathfinderMob.class, mob, owner,
                speed, start, stop, canFly, teleportDistance);
    }

    private static <T> T goal(Class<T> type, Class<?> mobType, Object mob,
            Supplier<? extends Entity> owner, Object... tail) {
        Constructor<?> constructor = GOALS.computeIfAbsent(type, key -> {
            Class<?>[] parameters = tail.length == 0
                    ? new Class<?>[] {mobType, Supplier.class}
                    : new Class<?>[] {mobType, Supplier.class, double.class, float.class, float.class, boolean.class, float.class};
            try {
                try {
                    return key.getConstructor(parameters);
                } catch (NoSuchMethodException oldApi) {
                    parameters[1] = Class.forName("io.redspace.ironsspellbooks.entity.mobs.goals.OwnerGetter");
                    return key.getConstructor(parameters);
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Native owner-goal API changed: " + key.getName(), failure);
            }
        });
        Class<?> ownerType = constructor.getParameterTypes()[1];
        Object callback = owner;
        if (ownerType != Supplier.class) {
            callback = Proxy.newProxyInstance(ownerType.getClassLoader(), new Class<?>[] {ownerType}, (proxy, method, args) -> {
                if (method.getName().equals("get") && method.getParameterCount() == 0) return owner.get();
                if (method.getDeclaringClass() == Object.class) return switch (method.getName()) {
                    case "equals" -> proxy == args[0];
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "toString" -> "Arcane Horizons native owner callback";
                    default -> throw new UnsupportedOperationException(method.toString());
                };
                throw new UnsupportedOperationException("Unreviewed native owner method: " + method);
            });
        }
        Object[] arguments = new Object[tail.length + 2];
        arguments[0] = mob;
        arguments[1] = callback;
        System.arraycopy(tail, 0, arguments, 2, tail.length);
        return type.cast(construct(constructor, arguments));
    }

    private static Object construct(Constructor<?> constructor, Object[] arguments) {
        try {
            return constructor.newInstance(arguments);
        } catch (InvocationTargetException failure) {
            Throwable cause = failure.getCause();
            if (cause instanceof RuntimeException runtime) throw runtime;
            if (cause instanceof Error error) throw error;
            throw new IllegalStateException("Native constructor failed", cause);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Native API is inaccessible", failure);
        }
    }
}
