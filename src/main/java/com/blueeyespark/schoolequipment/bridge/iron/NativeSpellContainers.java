package com.blueeyespark.schoolequipment.bridge.iron;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import java.lang.reflect.Method;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Native container boundary for both Iron's mutable legacy API and its newer slot API.
 * No modern-only Iron class is linked while reading or writing a legacy container. */
public final class NativeSpellContainers {
    private NativeSpellContainers() {}

    public record Entry(AbstractSpell spell, int level, boolean locked) {}

    private record SlotReader(Method spell, Method level, Method locked) {}
    private static final ClassValue<SlotReader> READERS = new ClassValue<>() {
        @Override protected SlotReader computeValue(Class<?> type) {
            try {
                return new SlotReader(type.getMethod("getSpell"), type.getMethod("getLevel"), type.getMethod("isLocked"));
            } catch (ReflectiveOperationException e) { throw failure(e); }
        }
    };

    public static Entry entry(Object nativeSlot) {
        if (nativeSlot == null) return null;
        SlotReader reader = READERS.get(nativeSlot.getClass());
        try {
            return new Entry((AbstractSpell) reader.spell.invoke(nativeSlot),
                ((Number) reader.level.invoke(nativeSlot)).intValue(), (Boolean) reader.locked.invoke(nativeSlot));
        } catch (ReflectiveOperationException e) { throw failure(e); }
    }

    /** Changes remain private until commit, including legacy APIs which save during add. */
    public static Writer writer(ItemStack destination, int slots, boolean mustEquip, boolean wheel) {
        if (destination == null || destination.isEmpty() || slots < 1 || slots > 64)
            throw new IllegalArgumentException("Invalid native container destination or capacity");
        return new Writer(destination, slots, mustEquip, wheel);
    }

    public static final class Writer {
        private final ItemStack destination, staged;
        private final CompoundTag original;
        private final int slots;
        private final Object mutable;
        private final Method add, freeze, save;
        private boolean committed;

        private Writer(ItemStack destination, int slots, boolean mustEquip, boolean wheel) {
            this.destination = destination;
            this.original = destination.save(new CompoundTag());
            this.staged = destination.copy();
            this.slots = slots;
            ISpellContainer container = ISpellContainer.create(slots, mustEquip, wheel);
            Method modern;
            try { modern = ISpellContainer.class.getMethod("mutableCopy"); }
            catch (NoSuchMethodException legacy) { modern = null; }
            try {
                if (modern != null) {
                    mutable = modern.invoke(container);
                    Class<?> api = Class.forName("io.redspace.ironsspellbooks.api.spells.ISpellContainerMutable",
                        false, ISpellContainer.class.getClassLoader());
                    add = api.getMethod("addSpellAtIndex", AbstractSpell.class, int.class, int.class, boolean.class);
                    freeze = api.getMethod("toImmutable");
                    save = ISpellContainer.class.getMethod("set", ItemStack.class, ISpellContainer.class);
                } else {
                    mutable = container;
                    add = ISpellContainer.class.getMethod("addSpellAtIndex", AbstractSpell.class,
                        int.class, int.class, boolean.class, ItemStack.class);
                    freeze = null;
                    save = ISpellContainer.class.getMethod("save", ItemStack.class);
                }
            } catch (ReflectiveOperationException e) { throw failure(e); }
        }

        public boolean add(AbstractSpell spell, int level, int index, boolean locked) {
            if (committed) throw new IllegalStateException("Container already committed");
            if (spell == null || index < 0 || index >= slots || level < spell.getMinLevel() || level > spell.getMaxLevel())
                throw new IllegalArgumentException("Invalid native spell slot or level");
            try {
                Object result = freeze == null ? add.invoke(mutable, spell, level, index, locked, staged)
                    : add.invoke(mutable, spell, level, index, locked);
                return Boolean.TRUE.equals(result);
            } catch (ReflectiveOperationException e) { throw failure(e); }
        }

        public void commit() {
            if (committed) throw new IllegalStateException("Container already committed");
            if (!original.equals(destination.save(new CompoundTag())))
                throw new IllegalStateException("Native container destination changed during staging");
            try {
                if (freeze == null) save.invoke(mutable, staged);
                else save.invoke(null, staged, freeze.invoke(mutable));
                destination.setTag(staged.hasTag() ? staged.getTag().copy() : null);
                committed = true;
            } catch (ReflectiveOperationException e) { throw failure(e); }
        }
    }

    private static IllegalStateException failure(ReflectiveOperationException e) {
        return new IllegalStateException("Unsupported native Iron container operation", e);
    }
}
