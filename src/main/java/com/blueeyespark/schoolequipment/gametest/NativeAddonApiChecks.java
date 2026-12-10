package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.compat.IronAddonApiBridge;
import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** Actual native constructors and live owner callbacks, including historical OwnerGetter APIs. */
public final class NativeAddonApiChecks {
    private NativeAddonApiChecks() {}

    public static void nativeInkPropertiesAndLazyFluidRemainExact(GameTestHelper h) {
        try {
            var type = io.redspace.ironsspellbooks.item.InkItem.class;
            var rarity = io.redspace.ironsspellbooks.api.spells.SpellRarity.EPIC;
            h.assertTrue(NativeInkFixtures.failure == null, "Native registration failed: " + NativeInkFixtures.failure);
            if (!NativeInkFixtures.fluidApi) {
                boolean invented = false;
                try { type.getConstructor(rarity.getClass(), Supplier.class, net.minecraft.world.item.Item.Properties.class); invented = true; }
                catch (NoSuchMethodException historical) { /* No historical fluid API is invented. */ }
                h.assertTrue(!invented && NativeInkFixtures.existing != null
                        && NativeInkFixtures.existing.getRarity() == rarity, "Historical ink API changed");
                h.succeed(); return;
            }
            var ink = NativeInkFixtures.extended;
            h.assertTrue(ink != null && ink.getRarity() == rarity && ink.getDefaultInstance().getMaxStackSize() == 7
                    && ink.isFireResistant(), "Native ink constructor lost rarity or caller-supplied properties");
            var fluid = NativeInkFixtures.FLUID;
            h.assertTrue(NativeInkFixtures.callsAfterConstruction == 0 && type.getMethod("fluid").invoke(ink) == fluid,
                    "Native ink eagerly resolved or replaced the fluid supplier");
            int before = NativeInkFixtures.CALLS.get();
            h.assertTrue(fluid.get() == net.minecraft.world.level.material.Fluids.WATER && NativeInkFixtures.CALLS.get() == before + 1,
                    "Native fluid identity was substituted");
            if (NativeInkFixtures.oldConstructorPresent) {
                var old = NativeInkFixtures.existing;
                h.assertTrue(old != null && old.getRarity() == rarity && type.getMethod("fluid").invoke(old) == fluid,
                        "Existing two-argument native constructor changed");
            }
            h.succeed();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Native ink API extension contract failed", failure);
        }
    }

    public static void nativeParticlesAndLiveSummonOwners(GameTestHelper h) {
        var mob = EntityType.ZOMBIE.create(h.getLevel());
        var first = EntityType.PIG.create(h.getLevel());
        var second = EntityType.PIG.create(h.getLevel());
        h.assertTrue(mob != null && first != null && second != null, "Native fixture entities missing");
        AtomicReference<Entity> owner = new AtomicReference<>(first);
        List<Goal> goals = List.of(IronAddonApiBridge.hurtBy(mob, owner::get),
                IronAddonApiBridge.hurtTarget(mob, owner::get), IronAddonApiBridge.copyTarget(mob, owner::get),
                IronAddonApiBridge.follow(mob, owner::get, 1.25, 7.0f, 2.0f, false, 16.0f));
        for (Goal goal : goals) {
            Object callback = null;
            try {
                for (Field field : goal.getClass().getDeclaredFields()) {
                    if (Supplier.class.isAssignableFrom(field.getType())
                            || field.getType().getName().equals("io.redspace.ironsspellbooks.entity.mobs.goals.OwnerGetter")) {
                        field.setAccessible(true);
                        h.assertTrue(callback == null, "Ambiguous native owner callback");
                        callback = field.get(goal);
                    }
                }
                h.assertTrue(callback != null, "Native goal lost its owner callback");
                owner.set(first);
                Object observed = callback instanceof Supplier<?> supplier ? supplier.get()
                        : callback.getClass().getInterfaces()[0].getMethod("get").invoke(callback);
                h.assertTrue(observed == first, "Owner identity was replaced");
                owner.set(second);
                observed = callback instanceof Supplier<?> supplier ? supplier.get()
                        : callback.getClass().getInterfaces()[0].getMethod("get").invoke(callback);
                h.assertTrue(observed == second, "Owner callback was frozen instead of remaining live");
                owner.set(null);
                observed = callback instanceof Supplier<?> supplier ? supplier.get()
                        : callback.getClass().getInterfaces()[0].getMethod("get").invoke(callback);
                h.assertTrue(observed == null, "Native owner disappearance was concealed");
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Native owner-goal inspection failed", failure);
            }
        }
        Object blood = IronAddonApiBridge.particle("BLOOD_PARTICLE");
        Object fire = IronAddonApiBridge.particle("FIRE_PARTICLE");
        h.assertTrue(blood instanceof ParticleType<?> && fire instanceof ParticleType<?>, "Native particles were replaced");
        Object packet = IronAddonApiBridge.shockwave(new Vec3(1, 2, 3), 4.0f, (ParticleType<?>) fire);
        h.assertTrue(packet.getClass().getName().equals("io.redspace.ironsspellbooks.network.spell.ClientboundParticleShockwave")
                || packet.getClass().getName().equals("io.redspace.ironsspellbooks.network.particles.ShockwaveParticlesPacket"),
                "Shockwave is not a registered native packet class");
        boolean guarded = false;
        try { IronAddonApiBridge.particle("UNREVIEWED_PARTICLE"); }
        catch (IllegalArgumentException expected) { guarded = true; }
        h.assertTrue(guarded, "Adapter accepts arbitrary native fields");
        h.succeed();
    }
}
