package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.IronSpellBridge;
import com.blueeyespark.schoolequipment.bridge.iron.NativeOrbCatalog;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class NativeOrbCatalogGameTests {
    @GameTest(template="empty") public static void nativeReagentExamplesResolveExactlyWithoutTemplateChanges(GameTestHelper h) {
        var access=h.getLevel().registryAccess();
        var registry=access.registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);int checked=0;
        var nativeItemKeys=new java.util.HashSet<net.minecraft.resources.ResourceKey<io.redspace.ironsspellbooks.item.armor.UpgradeOrbType>>();
        for(var item:net.minecraftforge.registries.ForgeRegistries.ITEMS.getValues()) {
            if(!(item instanceof io.redspace.ironsspellbooks.item.UpgradeOrbItem nativeItem)
                ||!net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item).getNamespace().equals("irons_spellbooks"))continue;
            var key=nativeItem.upgradeOrbTypeResourceKey;
            if(key==null||!registry.containsKey(key.location())||!nativeItemKeys.add(key))continue;
            var holder=registry.getHolder(key).orElseThrow();
            var template=holder.value().containerItem();
            var before=template.map(v->v.save(new net.minecraft.nbt.CompoundTag()));
            var example=com.blueeyespark.schoolequipment.upgrade.OrbUpgrades.reagentExample(holder,access);
            h.assertTrue(!example.isEmpty()&&example.getCount()==1
                &&com.blueeyespark.schoolequipment.upgrade.OrbUpgrades.resolveOrb(example,access)
                    .map(resolved->resolved.value().nativeKey()==holder).orElse(false),"Native registered orb had no exact reagent example: "+holder.unwrapKey());
            example.getOrCreateTag().putString("fixture_not_a_template","copy only");
            var again=com.blueeyespark.schoolequipment.upgrade.OrbUpgrades.reagentExample(holder,access);
            h.assertTrue(!again.getOrCreateTag().contains("fixture_not_a_template")
                &&before.equals(template.map(v->v.save(new net.minecraft.nbt.CompoundTag()))),"Reagent discovery exposed mutable native templates");checked++;
        }
        h.assertTrue(checked>10,"Native registered reagent items not exercised");
        for(var holder:registry.holders().toList())if(holder.value().containerItem().isEmpty()
            &&holder.unwrapKey().orElseThrow().location().getNamespace().equals("irons_spellbooks")
            &&!nativeItemKeys.contains(holder.unwrapKey().orElseThrow()))
            h.assertTrue(com.blueeyespark.schoolequipment.upgrade.OrbUpgrades.reagentExample(holder,access).isEmpty(),
                "Definition without a native reagent item gained an invented example");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void installedEvidencePreservesEveryNativeDefinitionAndCount(GameTestHelper h) {
        var access=h.getLevel().registryAccess();
        var registry=access.registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
        int checked=0;
        for(var holder:registry.holders().toList()) {
            var counts=new java.util.HashMap<net.minecraft.core.Holder<io.redspace.ironsspellbooks.item.armor.UpgradeOrbType>,Integer>();
            counts.put(holder,3);
            var data=new io.redspace.ironsspellbooks.api.item.UpgradeData(counts,"head");
            var result=com.blueeyespark.schoolequipment.bridge.iron.NativeUpgradeEntries.read(data,access);
            h.assertTrue(result.size()==1 && result.get(0).id().equals(holder.unwrapKey().orElseThrow().location())
                && result.get(0).count()==3,"Installed native/addon orb count or identity changed");
            counts.clear();
            h.assertTrue(result.size()==1,"Snapshot retained mutable native map");
            boolean immutable=false;try{result.clear();}catch(UnsupportedOperationException expected){immutable=true;}
            h.assertTrue(immutable,"Installed evidence was mutable");checked++;
        }
        h.assertTrue(checked>10,"Native installed definitions not exercised");h.succeed();
    }
    @GameTest(template="empty")
    public static void invalidInstalledEvidenceCannotBecomeEmptyInvestment(GameTestHelper h) {
        var access=h.getLevel().registryAccess();
        var holder=access.registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY).holders().findFirst().orElseThrow();
        var negative=new io.redspace.ironsspellbooks.api.item.UpgradeData(java.util.Map.of(holder,-1),"head");
        var valid=new io.redspace.ironsspellbooks.api.item.UpgradeData(java.util.Map.of(holder,1),"head");
        for(Runnable invalid:java.util.List.<Runnable>of(
            ()->com.blueeyespark.schoolequipment.bridge.iron.NativeUpgradeEntries.read(negative,access),
            ()->com.blueeyespark.schoolequipment.bridge.iron.NativeUpgradeEntries.read(valid,null),
            ()->com.blueeyespark.schoolequipment.bridge.iron.NativeUpgradeEntries.read(new Object(),access))) {
            boolean rejected=false;try{invalid.run();}catch(IllegalArgumentException expected){rejected=true;}
            h.assertTrue(rejected,"Unresolved native counts were silently accepted");
        }
        h.assertTrue(com.blueeyespark.schoolequipment.bridge.iron.NativeUpgradeEntries.read(
            io.redspace.ironsspellbooks.api.item.UpgradeData.NONE,null).isEmpty(),"Actual empty data not recognized");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void removedCacheOnlyOrbsCannotRaiseLiveUpgradeLimits(GameTestHelper h) {
        var registry=h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
        var cache=io.redspace.ironsspellbooks.api.backwards_compat.UpgradeTypeCache.CACHE;
        var before=new java.util.HashMap<>(cache);
        var nativeIds=java.util.Set.copyOf(registry.keySet());
        try {
            cache.clear();
            com.blueeyespark.schoolequipment.compat.AdaptiveBalanceProfile.refreshOrbProfile(registry);
            var expected=com.blueeyespark.schoolequipment.compat.AdaptiveBalanceProfile.orbTier();
            var original=registry.holders().filter(holder -> {
                var id=com.blueeyespark.schoolequipment.upgrade.OrbUpgrades.id(holder.value());
                return id!=null && com.blueeyespark.schoolequipment.upgrade.OrbLimits.rule(id.toString()).category()
                    ==com.blueeyespark.schoolequipment.upgrade.OrbLimits.Category.SCHOOL_POWER;
            }).findFirst().orElseThrow().value();
            var stale=new io.redspace.ironsspellbooks.item.armor.UpgradeOrbType(
                original.attribute(),1000.0D,original.operation(),original.containerItem());
            var key=net.minecraft.resources.ResourceKey.create(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY,
                new net.minecraft.resources.ResourceLocation("school_equipment_complements","removed_test_orb"));
            cache.put(key,net.minecraft.core.Holder.direct(stale));
            IronSpellBridge.INSTANCE.refresh(h.getLevel().registryAccess());
            h.assertTrue(com.blueeyespark.schoolequipment.compat.AdaptiveBalanceProfile.orbTier()==expected,
                "Stale cache-only orb changed the live pack's upgrade limits");
            h.assertTrue(nativeIds.equals(registry.keySet()) && cache.size()==1 && cache.containsKey(key),
                "Balance refresh mutated native registrations or repaired the foreign cache");
        } finally {
            cache.clear();cache.putAll(before);
            IronSpellBridge.INSTANCE.refresh(h.getLevel().registryAccess());
        }
        h.succeed();
    }
    @GameTest(template="empty")
    public static void missingRegistryClearsPriorWorldOrbBenchmark(GameTestHelper h) {
        try {
            IronSpellBridge.INSTANCE.refresh(h.getLevel().registryAccess());
            IronSpellBridge.INSTANCE.refresh(null);
            h.assertTrue(IronSpellBridge.INSTANCE.orbTypes().isEmpty()
                && com.blueeyespark.schoolequipment.compat.AdaptiveBalanceProfile.orbTier()
                    ==com.blueeyespark.schoolequipment.compat.AdaptiveBalanceProfile.OrbTier.BASE,
                "Missing registry retained another world's orb benchmark");
        } finally { IronSpellBridge.INSTANCE.refresh(h.getLevel().registryAccess()); }
        h.succeed();
    }
    @GameTest(template="empty")
    public static void discoveryMatchesEveryNativeDatapackOrb(GameTestHelper h) {
        var access=h.getLevel().registryAccess();
        var nativeRegistry=access.registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
        h.assertTrue(NativeOrbCatalog.usesDatapackRegistry() && nativeRegistry.size()>10,"Native orb registry not loaded");
        h.assertTrue(NativeOrbCatalog.ids(access).equals(nativeRegistry.keySet()),"Native orb identities were dropped or invented");
        IronSpellBridge.INSTANCE.refresh(access);
        h.assertTrue(IronSpellBridge.INSTANCE.orbTypes().equals(nativeRegistry.keySet()),"Product bridge lost native orb types");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void discoveryCannotMutateNativeRegistryOrUseStaleFallback(GameTestHelper h) {
        var access=h.getLevel().registryAccess();
        var nativeRegistry=access.registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
        var before=java.util.Set.copyOf(nativeRegistry.keySet());
        var snapshot=NativeOrbCatalog.ids(access);boolean immutable=false;
        try { snapshot.clear(); } catch(UnsupportedOperationException expected) { immutable=true; }
        h.assertTrue(immutable && before.equals(nativeRegistry.keySet()),"Discovery exposed a mutable native registry view");
        h.assertTrue(NativeOrbCatalog.ids(null).isEmpty() && NativeOrbCatalog.modernRegistry(null).isEmpty(),"Missing modern registry used stale legacy data");
        h.succeed();
    }
}
