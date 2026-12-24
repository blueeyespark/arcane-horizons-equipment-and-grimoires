package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Iterator;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.core.Holder;

/** Registration-local memoization of native UIDs for private immutable snapshots. */
public final class JeiImmutableIndexUids {
    public interface NativeUidAccess {
        Object arcane$nativeUid(Object snapshot);
    }

    private static final String SNAPSHOT = "mezz.jei.common.ingredients.itemStacks.NormalizedTypedItemStack";
    private static final String HELPER = "mezz.jei.library.plugins.vanilla.ingredients.ItemStackHelper";
    private static final String MANAGER = "mezz.jei.library.ingredients.subtypes.SubtypeManager";
    private static final String INTERPRETERS = "mezz.jei.library.ingredients.subtypes.SubtypeInterpreters";
    private static final String LEGACY = "mezz.jei.library.ingredients.subtypes.LegacyInterpreterAdapter";
    private static final String SCROLL = "io.redspace.ironsspellbooks.jei.ScrollJeiInterpreter";
    private static final AtomicLong QUERIES = new AtomicLong(), HITS = new AtomicLong();
    private static final AtomicInteger PROBED = new AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicBoolean COLLAPSE_PROBED = new java.util.concurrent.atomic.AtomicBoolean();
    private static final AtomicLong INDEX_ROWS_SAVED = new AtomicLong();
    private static final boolean PROBE = Boolean.getBoolean("arcane.clientStartupProbe");

    private JeiImmutableIndexUids() {}

    /** Owned by one native RecipeMap; compact() releases every cached key/value. */
    public static final class Cache {
        private final IdentityHashMap<Object, Access> helpers = new IdentityHashMap<>();
        private final IdentityHashMap<Object, Boolean> knownInterpreters = new IdentityHashMap<>();
        private final LinkedHashMap<Key, Entry> values = new LinkedHashMap<>(128, .75f, true);
        private final int capacity;
        private Api api;

        public Cache() { this(65_536); }
        Cache(int capacity) {
            if (capacity < 1) throw new IllegalArgumentException("capacity");
            this.capacity = capacity;
        }
        public synchronized void clear() { values.clear(); helpers.clear(); knownInterpreters.clear(); api = null; }
        synchronized int size() { return values.size(); }
    }

    private record Entry(Object uid, Object firstTag) {}

    private record Api(Object itemType, Class<?> managerType, Method getHelper) {
        static Api inspect(ClassLoader loader) throws ReflectiveOperationException {
            Class<?> type = Class.forName("mezz.jei.api.ingredients.IIngredientType", false, loader);
            Class<?> manager = Class.forName("mezz.jei.api.runtime.IIngredientManager", false, loader);
            Object item = Class.forName("mezz.jei.api.constants.VanillaTypes", true, loader)
                .getField("ITEM_STACK").get(null);
            return new Api(item, manager, manager.getMethod("getIngredientHelper", type));
        }
        Object helper(Object manager) throws ReflectiveOperationException {
            return getHelper.invoke(manager, itemType);
        }
    }

    private static final class Key {
        final Object helper, type, holder, item, interpreter, tag;
        final int hash;
        Key(Object helper, Object type, Object holder, Object item, Object interpreter, Object tag) {
            this.helper = helper; this.type = type; this.holder = holder;
            this.item = item; this.interpreter = interpreter; this.tag = tag;
            int h = 31 + System.identityHashCode(helper);
            h = 31 * h + System.identityHashCode(type);
            h = 31 * h + System.identityHashCode(holder);
            h = 31 * h + System.identityHashCode(item);
            h = 31 * h + System.identityHashCode(interpreter);
            h = 31 * h + System.identityHashCode(tag);
            hash = h;
        }
        @Override public int hashCode() { return hash; }
        @Override public boolean equals(Object value) {
            return value instanceof Key k && helper == k.helper && type == k.type && holder == k.holder
                && item == k.item && interpreter == k.interpreter && tag == k.tag;
        }
    }

    private record Access(Map<?, ?> interpreters) {
        static Access inspect(Object helper) {
            if (!helper.getClass().getName().equals(HELPER)) return new Access(null);
            try {
                Object manager = field(helper, "subtypeManager");
                if (!manager.getClass().getName().equals(MANAGER)) return new Access(null);
                Object registry = field(manager, "interpreters");
                if (!registry.getClass().getName().equals(INTERPRETERS)) return new Access(null);
                Object map = field(registry, "map");
                return new Access(map instanceof IdentityHashMap<?, ?> m ? m : null);
            } catch (ReflectiveOperationException | RuntimeException unsupported) {
                return new Access(null);
            }
        }
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        Field field = owner.getClass().getDeclaredField(name);
        if (!field.trySetAccessible()) throw new IllegalAccessException(name);
        return field.get(owner);
    }

    private static boolean knownScroll(Object interpreter) {
        if (!interpreter.getClass().getName().equals(LEGACY)) return false;
        try {
            Object delegate = field(interpreter, "legacyInterpreter");
            return delegate != null && delegate.getClass().getName().equals(SCROLL);
        } catch (ReflectiveOperationException | RuntimeException unsupported) {
            return false;
        }
    }

    /** The native local index stores only Boolean.TRUE once per type/UID, not row multiplicity. */
    public static Iterator<?> indexIterator(NativeUidAccess nativeMap, List<?> ingredients,
                                            Object manager, Cache cache) {
        Object constant = JeiSnapshotColumns.constantIndexHolder(ingredients);
        if (!(constant instanceof Holder<?> holder) || ingredients.size() < 2) return ingredients.iterator();
        synchronized (cache) {
            try {
                if (cache.api == null) cache.api = Api.inspect(ingredients.get(0).getClass().getClassLoader());
                if (!cache.api.managerType.isInstance(manager)) return ingredients.iterator();
                Object helper = cache.api.helper(manager);
                Access access = cache.helpers.computeIfAbsent(helper, Access::inspect);
                // Every row has one native item type and holder. Native no-subtype UID ignores the tag.
                // Interpreted, unknown and mixed-holder ingredients always retain their complete walk.
                if (access.interpreters == null || access.interpreters.containsKey(holder.value())) return ingredients.iterator();
                Object first = ingredients.get(0), last = ingredients.get(ingredients.size()-1);
                Object base = holder.value();
                if (nativeMap.arcane$nativeUid(first) != base || nativeMap.arcane$nativeUid(last) != base)
                    return ingredients.iterator();
                long saved = INDEX_ROWS_SAVED.addAndGet(ingredients.size()-1L);
                if (PROBE && COLLAPSE_PROBED.compareAndSet(false,true))
                    System.out.println("AH_JEI_INDEX_REPRESENTATIVE_PROBE PASS native first/last base UID identity; full display/focus rows retained");
                if (PROBE && saved/1_000_000 != (saved-ingredients.size()+1)/1_000_000)
                    System.out.println("AH_JEI_INDEX_REPRESENTATIVES redundant_boolean_index_rows_skipped="+saved);
                return java.util.Collections.singletonList(first).iterator();
            } catch (InvocationTargetException failedNativeHelper) {
                Throwable cause = failedNativeHelper.getCause();
                if (cause instanceof RuntimeException runtime) throw runtime;
                if (cause instanceof Error error) throw error;
                throw new IllegalStateException("Native ingredient helper failed",cause);
            } catch (ReflectiveOperationException | LinkageError unsupported) {
                return ingredients.iterator();
            }
        }
    }

    public static Object indexedUid(NativeUidAccess nativeMap, Object ingredient,
                                    Object manager, Cache cache) {
        if (!(ingredient instanceof JeiSnapshotColumns.Readable data)
                || !ingredient.getClass().getName().equals(SNAPSHOT))
            return nativeMap.arcane$nativeUid(ingredient);
        synchronized (cache) {
            Object helper;
            try {
                if (cache.api == null) cache.api = Api.inspect(ingredient.getClass().getClassLoader());
                if (!cache.api.managerType.isInstance(manager)) return nativeMap.arcane$nativeUid(ingredient);
                helper = cache.api.helper(manager);
            } catch (InvocationTargetException failedNativeHelper) {
                Throwable cause = failedNativeHelper.getCause();
                if (cause instanceof RuntimeException runtime) throw runtime;
                if (cause instanceof Error error) throw error;
                throw new IllegalStateException("Native ingredient helper failed", cause);
            } catch (ReflectiveOperationException | LinkageError unsupported) {
                return nativeMap.arcane$nativeUid(ingredient);
            }
            Access access = cache.helpers.computeIfAbsent(helper, Access::inspect);
            if (access.interpreters == null || !(data.arcane$holder() instanceof Holder<?> holder))
                return nativeMap.arcane$nativeUid(ingredient);
            Object item = holder.value();
            Object interpreter = access.interpreters.get(item);
            // Read the current interpreter every time. Unknown/custom interpreters retain the native path.
            if ((interpreter == null && access.interpreters.containsKey(item))
                    || (interpreter != null && !cache.knownInterpreters.computeIfAbsent(interpreter, JeiImmutableIndexUids::knownScroll)))
                return nativeMap.arcane$nativeUid(ingredient);

            Object tag = data.arcane$tag();
            // Native no-subtype UIDs depend only on the base item. Scrolls use the full private tag identity.
            Key key = new Key(helper, cache.api.itemType, holder, item, interpreter,
                              interpreter == null ? null : tag);
            Entry present = cache.values.get(key);
            Object uid;
            if (present == null) {
                uid = nativeMap.arcane$nativeUid(ingredient);
                cache.values.put(key, new Entry(uid, tag));
                if (cache.values.size() > cache.capacity)
                    cache.values.remove(cache.values.keySet().iterator().next());
            } else {
                uid = present.uid;
                HITS.incrementAndGet();
                int bit = interpreter == null ? 1 : 2;
                if (PROBE && (PROBED.get() & bit) == 0
                        && (interpreter != null || present.firstTag != tag)) {
                    Object original = nativeMap.arcane$nativeUid(ingredient);
                    if (!Objects.equals(uid, original) || !Objects.equals(original, uid)
                            || Objects.hashCode(uid) != Objects.hashCode(original))
                        throw new IllegalStateException("Native immutable recipe UID changed");
                    PROBED.getAndUpdate(value -> value | bit);
                    System.out.println("AH_JEI_UID_PROBE PASS " + (bit == 1 ? "native no-subtype cross-tag" : "native scroll full-tag")
                        + " UID equality/hash; original native resolver retained");
                }
            }
            long calls = QUERIES.incrementAndGet();
            if (PROBE && calls % 1_000_000 == 0)
                System.out.println("AH_JEI_INDEX_UIDS queries=" + calls + " native_uid_reuses=" + HITS.get());
            return uid;
        }
    }
}
