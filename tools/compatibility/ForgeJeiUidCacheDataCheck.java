package net.minecraftforge.coremod;

import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.jar.JarFile;
import javax.script.*;
import org.objectweb.asm.tree.ClassNode;
import com.blueeyespark.schoolequipment.compat.JeiImmutableIndexUids;
import com.blueeyespark.schoolequipment.compat.JeiSnapshotColumns;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;

/** Native metadata classes and snapshot constructors; resolver payloads remain data-only. */
public final class ForgeJeiUidCacheDataCheck {
    static void require(boolean value, String message) { if (!value) throw new IllegalStateException(message); }
    static Object read(Object owner, String name) throws Exception {
        Field field = owner.getClass().getDeclaredField(name); field.setAccessible(true); return field.get(owner);
    }
    static void write(Object owner, String name, Object value) throws Exception {
        Field field = owner.getClass().getDeclaredField(name); field.setAccessible(true); field.set(owner, value);
    }
    static Object allocate(Class<?> type) throws Exception {
        Field field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); field.setAccessible(true);
        return ((sun.misc.Unsafe) field.get(null)).allocateInstance(type);
    }
    static final class Loader extends ForgeJeiColumnDataCheck.NativeLoader {
        final JarFile iron;
        Loader(String jei, String iron, Function<ClassNode,ClassNode> bridge,
               Function<ClassNode,ClassNode> detached) throws Exception {
            super(jei, bridge, detached); this.iron = new JarFile(iron);
        }
        @Override protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (!name.equals("io.redspace.ironsspellbooks.jei.ScrollJeiInterpreter"))
                return super.loadClass(name, resolve);
            synchronized (getClassLoadingLock(name)) {
                Class<?> type = findLoadedClass(name);
                if (type == null) try {
                    byte[] bytes = iron.getInputStream(iron.getJarEntry(name.replace('.', '/')+".class")).readAllBytes();
                    type = defineClass(name, bytes, 0, bytes.length);
                } catch (Exception error) { throw new ClassNotFoundException(name, error); }
                if (resolve) resolveClass(type); return type;
            }
        }
        @Override public void close() throws Exception { super.close(); iron.close(); }
    }

    public static void main(String[] args) throws Exception {
        String flag = "arcanehorizons.compat.jei.compact_snapshot_columns";
        System.setProperty(flag, "true"); System.setProperty("coremod."+flag, flag);
        var engine = NashornFactory.createEngine(); engine.eval(Files.readString(Path.of(args[0])));
        var definitions = (Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");
        Function<ClassNode,ClassNode> bridge = NashornFactory.getFunction((Bindings)((Bindings)definitions.get("jei_snapshot_records")).get("transformer"));
        Function<ClassNode,ClassNode> detached = NashornFactory.getFunction((Bindings)((Bindings)definitions.get("jei_snapshot_detached_reads")).get("transformer"));
        try (var loader = new Loader(args[1], args[2], bridge, detached)) {
            Class<?> snapshot = Class.forName("mezz.jei.common.ingredients.itemStacks.NormalizedTypedItemStack", true, loader);
            var constructor = snapshot.getDeclaredConstructor(Holder.class, CompoundTag.class); constructor.setAccessible(true);
            Class<?> registryClass = loader.loadClass("mezz.jei.library.ingredients.subtypes.SubtypeInterpreters");
            Object registry = registryClass.getConstructor().newInstance();
            Map<Object,Object> interpreters = (Map<Object,Object>)read(registry, "map");
            Class<?> managerClass = loader.loadClass("mezz.jei.library.ingredients.subtypes.SubtypeManager");
            Object subtypeManager = managerClass.getConstructor(registryClass).newInstance(registry);
            Class<?> helperClass = loader.loadClass("mezz.jei.library.plugins.vanilla.ingredients.ItemStackHelper");
            Object helper = allocate(helperClass); write(helper, "subtypeManager", subtypeManager);
            Object[] currentHelper = {helper};
            Class<?> managerApi = loader.loadClass("mezz.jei.api.runtime.IIngredientManager");
            Object manager = java.lang.reflect.Proxy.newProxyInstance(loader, new Class<?>[]{managerApi}, (proxy, method, values) -> {
                if (method.getName().equals("getIngredientHelper")) return currentHelper[0];
                throw new UnsupportedOperationException(method.getName());
            });
            Holder<Object> item = Holder.direct(new Object());
            AtomicInteger calls = new AtomicInteger();
            JeiImmutableIndexUids.NativeUidAccess original = ingredient -> {
                calls.incrementAndGet();
                if (!(ingredient instanceof JeiSnapshotColumns.Readable data)) return "unsupported";
                Object base = ((Holder<?>)data.arcane$holder()).value();
                Object interpreter = interpreters.get(base);
                return interpreter == null ? base : "scroll:"+data.arcane$tag().getInt("level");
            };
            var cache = new JeiImmutableIndexUids.Cache();
            for (int i = 0; i < 1_000; i++) {
                CompoundTag tag = new CompoundTag(); tag.putInt("level", i);
                Object value = constructor.newInstance(item, tag);
                require(JeiImmutableIndexUids.indexedUid(original, value, manager, cache) == item.value(), "No-subtype base identity changed");
            }
            require(calls.get() == 1, "No-subtype UID was regenerated across private-tag variants");
            var variants = new ArrayList<Object>();
            for(int i=0;i<4096;i++) { CompoundTag privateTag=new CompoundTag();privateTag.putInt("level",i);
                variants.add(constructor.newInstance(item,privateTag)); }
            List<?> fullRows=JeiSnapshotColumns.compactSnapshots(variants);
            var reduced=JeiImmutableIndexUids.indexIterator(original,fullRows,manager,cache);
            var originalUids=new HashSet<Object>();for(Object row:fullRows)originalUids.add(original.arcane$nativeUid(row));
            var reducedUids=new HashSet<Object>();int walked=0;
            while(reduced.hasNext()){reducedUids.add(original.arcane$nativeUid(reduced.next()));walked++;}
            require(walked==1&&originalUids.equals(reducedUids)&&fullRows.size()==4096,"Constant-holder native UID set changed or display rows removed");
            require(JeiImmutableIndexUids.indexIterator(original,variants,manager,cache).next()==variants.get(0),"Unsupported list path changed");
            Holder<Object> secondItem=Holder.direct(new Object());
            var mixed=new ArrayList<Object>(variants);mixed.set(2048,constructor.newInstance(secondItem,new CompoundTag()));
            var mixedIterator=JeiImmutableIndexUids.indexIterator(original,JeiSnapshotColumns.compactSnapshots(mixed),manager,cache);
            walked=0;while(mixedIterator.hasNext()){mixedIterator.next();walked++;}
            require(walked==4096,"Mixed-holder rows collapsed");

            Class<?> legacyApi = loader.loadClass("mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter");
            Object scroll = loader.loadClass("io.redspace.ironsspellbooks.jei.ScrollJeiInterpreter").getConstructor().newInstance();
            Object legacy = loader.loadClass("mezz.jei.library.ingredients.subtypes.LegacyInterpreterAdapter")
                .getConstructor(legacyApi).newInstance(scroll);
            interpreters.put(item.value(), legacy);
            var scrollWalk=JeiImmutableIndexUids.indexIterator(original,fullRows,manager,cache);
            walked=0;while(scrollWalk.hasNext()){scrollWalk.next();walked++;}
            require(walked==4096,"Registered subtype interpreter lost distinct spell-level rows");
            CompoundTag tag = new CompoundTag(); tag.putInt("level", 7);
            Object source = constructor.newInstance(item, tag);
            List<?> frozen = JeiSnapshotColumns.compactSnapshots(Collections.nCopies(128, source));
            int before = calls.get();
            for (int i = 0; i < 1_000; i++)
                require(JeiImmutableIndexUids.indexedUid(original, frozen.get(i%128), manager, cache).equals("scroll:7"), "Scroll tag identity UID changed");
            require(calls.get() == before+1, "Frozen native scroll snapshots did not reuse their UID");
            CompoundTag levelEight = new CompoundTag(); levelEight.putInt("level", 8);
            Object otherLevel = constructor.newInstance(item, levelEight);
            require(JeiImmutableIndexUids.indexedUid(original, otherLevel, manager, cache).equals("scroll:8"), "Distinct spell level merged");

            Object unknown = java.lang.reflect.Proxy.newProxyInstance(loader,
                new Class<?>[]{loader.loadClass("mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter")},
                (proxy, method, values) -> "dynamic");
            interpreters.put(item.value(), unknown); before = calls.get();
            JeiImmutableIndexUids.indexedUid(original, source, manager, cache);
            JeiImmutableIndexUids.indexedUid(original, source, manager, cache);
            require(calls.get() == before+2, "Unknown subtype interpreter was cached");
            interpreters.remove(item.value()); before = calls.get();
            require(JeiImmutableIndexUids.indexedUid(original, source, manager, cache) == item.value(), "Interpreter removal retained scroll UID");
            cache.clear(); before = calls.get();
            JeiImmutableIndexUids.indexedUid(original, source, manager, cache);
            require(calls.get() == before+1, "Native compact did not release cache entries");

            Object foreignHelper = java.lang.reflect.Proxy.newProxyInstance(loader,
                new Class<?>[]{loader.loadClass("mezz.jei.api.ingredients.IIngredientHelper")},
                (proxy, method, values) -> { throw new UnsupportedOperationException(method.getName()); });
            currentHelper[0] = foreignHelper; before = calls.get();
            var unknownWalk=JeiImmutableIndexUids.indexIterator(original,fullRows,manager,cache);
            walked=0;while(unknownWalk.hasNext()){unknownWalk.next();walked++;}
            require(walked==4096,"Custom ingredient helper walk collapsed");
            JeiImmutableIndexUids.indexedUid(original, source, manager, cache);
            JeiImmutableIndexUids.indexedUid(original, source, manager, cache);
            require(calls.get() == before+2, "Unknown ingredient helper was cached");
            currentHelper[0] = helper;
            var smallConstructor = JeiImmutableIndexUids.Cache.class.getDeclaredConstructor(int.class); smallConstructor.setAccessible(true);
            var small = smallConstructor.newInstance(2); List<Object> values = new ArrayList<>();
            for (int i = 0; i < 3; i++) values.add(constructor.newInstance(Holder.direct(new Object()), new CompoundTag()));
            before = calls.get();
            for (Object value : values) JeiImmutableIndexUids.indexedUid(original, value, manager, small);
            JeiImmutableIndexUids.indexedUid(original, values.get(0), manager, small);
            require(calls.get() == before+4, "Evicted UID failed to fall back to native recomputation");
            require(JeiImmutableIndexUids.indexedUid(original, "foreign ingredient", manager, small).equals("unsupported"), "Unknown snapshot path changed");
            System.out.println("PASS: real native JEI helper/subtype metadata and private snapshot constructors, with synthetic holder payloads and resolver, verify cross-tag no-subtype reuse, full-tag scroll separation, interpreter replacement/removal, unsupported helper/interpreter/snapshot fallback, bounded eviction and cache release. Native ItemStack/getUid behavior and gameplay remain separate live-probe gates.");
        }
    }
}
