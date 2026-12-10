package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.iron.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;

/** Native write/read integration and malformed investment tests on both API families. */
public final class NativeUpgradeStateChecks {
    private static final String MODERN="irons_spellbooks:upgrade_data", LEGACY="ISBUpgrades";
    private NativeUpgradeStateChecks() {}
    public static void everyNativeInvestmentIsReadWithoutMutation(GameTestHelper h) {
        var access=h.getLevel().registryAccess(); int checked=0;
        for(var id:NativeOrbCatalog.ids(access)) {
            var stack=new ItemStack(Items.DIAMOND_HELMET,3);
            stack.getOrCreateTag().putString("fixture_unrelated","keep");
            applyNative(stack,id,access);applyNative(stack,id,access);
            var before=stack.save(new CompoundTag());var state=NativeUpgradeState.read(stack,access);
            h.assertTrue(state.total()==2&&state.counts().equals(Map.of(id,2))&&state.slot().equals("head"),"Native investment identity, slot or count changed");
            h.assertTrue(before.equals(stack.save(new CompoundTag())),"Inspection rewrote native or unrelated item data");
            boolean immutable=false;try{state.counts().clear();}catch(UnsupportedOperationException expected){immutable=true;}
            h.assertTrue(immutable,"Investment counts exposed mutable state");checked++;
        }
        h.assertTrue(checked>10,"Native registered upgrade definitions were not exercised");h.succeed();
    }
    public static void malformedInvestmentNeverBecomesFresh(GameTestHelper h) {
        var access=h.getLevel().registryAccess();var ids=NativeOrbCatalog.ids(access).stream().sorted().toList();
        for(int variant=0;variant<8;variant++) {
            var stack=encoded(Map.of(ids.get(0),1));
            String root=NativeOrbCatalog.usesDatapackRegistry()?MODERN:LEGACY;
            switch(variant) {
                case 0 -> stack.getOrCreateTag().putString(root,"invalid");
                case 1 -> stack=encoded(Map.of(ids.get(0),-1));
                case 2 -> stack=encoded(Map.of(new ResourceLocation("missing","orb"),1));
                case 3 -> stack=encoded(Map.of(ids.get(0),Integer.MAX_VALUE,ids.get(1),1));
                case 4 -> {if(NativeOrbCatalog.usesDatapackRegistry())stack.getTag().getCompound(MODERN).getCompound("upgrades").putString(ids.get(0).toString(),"1");
                    else stack.getTag().getList(LEGACY,Tag.TAG_COMPOUND).getCompound(0).putString("upgrades","1");}
                case 5 -> {if(NativeOrbCatalog.usesDatapackRegistry())stack.getTag().getCompound(MODERN).remove("slot");
                    else stack.getTag().getList(LEGACY,Tag.TAG_COMPOUND).getCompound(0).remove("slot");}
                case 6 -> {var map=new LinkedHashMap<ResourceLocation,Integer>();for(int i=0;i<257;i++)map.put(new ResourceLocation("missing","orb_"+i),1);stack=encoded(map);}
                case 7 -> {var rows=new ListTag();rows.add(row(ids.get(0),1));rows.add(row(ids.get(0),2));stack=new ItemStack(Items.DIAMOND_HELMET);stack.getOrCreateTag().put(LEGACY,rows);}
            }
            rejected(h,stack,access);
        }
        var fresh=new ItemStack(Items.STICK);var before=fresh.save(new CompoundTag());
        h.assertTrue(NativeUpgradeState.read(fresh,access).counts().isEmpty()&&before.equals(fresh.save(new CompoundTag())),"Fresh item inspection created upgrade data");
        var empty=encoded(Map.of());var emptyBefore=empty.save(new CompoundTag());var emptyState=NativeUpgradeState.read(empty,access);
        h.assertTrue(emptyState.total()==0&&emptyBefore.equals(empty.save(new CompoundTag()))
            &&(!NativeOrbCatalog.usesDatapackRegistry()||emptyState.slot().equals("head")),"Empty saved payload lost its native slot or was rewritten");
        h.succeed();
    }
    public static void historicalDataSurvivesModernInspectionAndDowngradeIsExplicit(GameTestHelper h) {
        var access=h.getLevel().registryAccess();var id=NativeOrbCatalog.ids(access).iterator().next();
        var stack=new ItemStack(Items.DIAMOND_HELMET);var rows=new ListTag();rows.add(row(id,3));stack.getOrCreateTag().put(LEGACY,rows);
        var before=stack.save(new CompoundTag());var state=NativeUpgradeState.read(stack,access);
        h.assertTrue(state.counts().equals(Map.of(id,3))&&before.equals(stack.save(new CompoundTag())),"Historical upgrade inspection changed or lost original-format investment");
        if(!NativeOrbCatalog.usesDatapackRegistry()) {
            var modern=new CompoundTag();var counts=new CompoundTag();counts.putInt(id.toString(),9);modern.put("upgrades",counts);modern.putString("slot","head");
            stack.getOrCreateTag().put(MODERN,modern);
            rejected(h,stack,access); // Never use a stale historical shadow while ignoring newer investment.
        } else {
            rows.getCompound(0).putInt("count",4);rejected(h,stack,access);
            rows.getCompound(0).remove("upgrades");var encodedBefore=stack.save(new CompoundTag());
            h.assertTrue(NativeUpgradeState.read(stack,access).counts().equals(Map.of(id,4))
                &&encodedBefore.equals(stack.save(new CompoundTag())),"Modern legacy-codec count format was lost or rewritten");
        }
        h.succeed();
    }
    public static void liveRegistryIsAuthoritativeInsteadOfGlobalCache(GameTestHelper h) {
        var access=h.getLevel().registryAccess();var id=NativeOrbCatalog.ids(access).iterator().next();var stack=encoded(Map.of(id,2));
        if(!NativeOrbCatalog.usesDatapackRegistry()) {
            h.assertTrue(NativeUpgradeState.read(stack,null).counts().equals(Map.of(id,2)),"Native Java registry identity required an unrelated datapack registry");
        } else {
            rejected(h,stack,null);
            try {
                @SuppressWarnings("unchecked") Map<Object,Object> cache=(Map<Object,Object>)Class.forName("io.redspace.ironsspellbooks.api.backwards_compat.UpgradeTypeCache").getField("CACHE").get(null);
                var before=new HashMap<>(cache);
                try {cache.clear();h.assertTrue(NativeUpgradeState.read(stack,access).counts().equals(Map.of(id,2))&&cache.isEmpty(),"Read depended on or populated the global cache");}
                finally {cache.clear();cache.putAll(before);}
            } catch(ReflectiveOperationException changedApi){throw new IllegalStateException(changedApi);}
        }
        h.succeed();
    }
    private static void rejected(GameTestHelper h,ItemStack stack,RegistryAccess access) {
        var before=stack.save(new CompoundTag());boolean rejected=false;
        try{NativeUpgradeState.read(stack,access);}catch(IllegalArgumentException|IllegalStateException expected){rejected=true;}
        h.assertTrue(rejected&&before.equals(stack.save(new CompoundTag())),"Invalid/unavailable investment became fresh or changed item data");
    }
    private static CompoundTag row(ResourceLocation id,int count) {
        var row=new CompoundTag();row.putString("id",id.toString());row.putString("slot","head");row.putInt("upgrades",count);return row;
    }
    private static ItemStack encoded(Map<ResourceLocation,Integer> counts) {
        var stack=new ItemStack(Items.DIAMOND_HELMET);
        if(NativeOrbCatalog.usesDatapackRegistry()) {
            var root=new CompoundTag();var encoded=new CompoundTag();counts.forEach((id,n)->encoded.putInt(id.toString(),n));
            root.putString("slot","head");root.put("upgrades",encoded);stack.getOrCreateTag().put(MODERN,root);
        } else {var rows=new ListTag();counts.forEach((id,n)->rows.add(row(id,n)));stack.getOrCreateTag().put(LEGACY,rows);}
        return stack;
    }
    private static void applyNative(ItemStack stack,ResourceLocation id,RegistryAccess access) {
        try {
            boolean modern=NativeOrbCatalog.usesDatapackRegistry();
            var api=Class.forName("io.redspace.ironsspellbooks."+(modern?"api.item.":"capabilities.magic.")+"UpgradeData");
            Object data=NativeUpgradeState.read(stack,access).nativeData();
            Object type;
            if(modern) type=nativeHolder(NativeOrbCatalog.modernRegistry(access).orElseThrow(),id);
            else type=((Map<?,?>)Class.forName("io.redspace.ironsspellbooks.item.armor.UpgradeType").getField("UPGRADE_REGISTRY").get(null)).get(id);
            Class<?> parameter=modern?Holder.class:Class.forName("io.redspace.ironsspellbooks.item.armor.UpgradeType");
            api.getMethod("addUpgrade",ItemStack.class,parameter,String.class).invoke(data,stack,type,"head");
        } catch(ReflectiveOperationException failure){throw new IllegalStateException(failure);}
    }
    private static <T> Holder<T> nativeHolder(Registry<T> registry,ResourceLocation id) {
        return registry.getResourceKey(registry.getOptional(id).orElseThrow()).flatMap(registry::getHolder).orElseThrow();
    }
}
