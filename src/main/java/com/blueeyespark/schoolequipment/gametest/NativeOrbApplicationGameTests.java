package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import io.redspace.ironsspellbooks.api.item.UpgradeData;
import io.redspace.ironsspellbooks.item.UpgradeOrbTypeData;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class NativeOrbApplicationGameTests {
    private static ItemStack target() {
        var stack=new ItemStack(Items.DIAMOND_HELMET);
        stack.getOrCreateTag().putString("unrelated_provider_data","preserve");return stack;
    }
    private static void rejected(GameTestHelper h,Runnable action) {
        boolean rejected=false;try{action.run();}catch(IllegalArgumentException|IllegalStateException expected){rejected=true;}
        h.assertTrue(rejected,"Invalid or stale native upgrade operation accepted");
    }
    @GameTest(template="empty") public static void explicitRemovedOrbCannotBecomeAnotherLiveOrCachedOrb(GameTestHelper h) {
        var access=h.getLevel().registryAccess();
        var registry=access.registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
        var holder=registry.holders().filter(v->!OrbUpgrades.reagentExample(v,access).isEmpty()).findFirst().orElseThrow();
        var orb=OrbUpgrades.reagentExample(holder,access);
        var missing=net.minecraft.resources.ResourceKey.create(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY,
            new net.minecraft.resources.ResourceLocation("school_equipment_complements","removed_application_orb"));
        UpgradeOrbTypeData.set(orb,new UpgradeOrbTypeData(missing));
        var before=orb.save(new CompoundTag());
        var cache=io.redspace.ironsspellbooks.api.backwards_compat.UpgradeTypeCache.CACHE;
        var cached=new java.util.HashMap<>(cache);
        try {
            cache.put(missing,holder);
            h.assertTrue(OrbUpgrades.resolveOrb(orb,access).isEmpty(),"Removed explicit orb resolved as a cached or guessed live orb");
            var player=h.makeMockPlayer();
            var menu=new io.redspace.ironsspellbooks.gui.arcane_anvil.ArcaneAnvilMenu(911,
                player.getInventory(),net.minecraft.world.inventory.ContainerLevelAccess.NULL);
            var base=target();var baseBefore=base.save(new CompoundTag());
            menu.getSlot(0).set(base);menu.getSlot(1).set(orb);
            menu.createResult();
            h.assertTrue(menu.getSlot(2).getItem().isEmpty() && baseBefore.equals(base.save(new CompoundTag()))
                && before.equals(orb.save(new CompoundTag())),"Native anvil accepted removed explicit orb or changed an input");
            UpgradeOrbTypeData.set(orb,new UpgradeOrbTypeData(holder.unwrapKey().orElseThrow()));
            cache.put(holder.unwrapKey().orElseThrow(),holder);
            h.assertTrue(OrbUpgrades.resolveOrb(orb,net.minecraft.core.RegistryAccess.EMPTY).isEmpty(),"Unavailable server registry used stale cache");
            UpgradeOrbTypeData.set(orb,new UpgradeOrbTypeData(missing));
            h.assertTrue(before.equals(orb.save(new CompoundTag())),"Orb lookup changed native reagent data");
        } finally {cache.clear();cache.putAll(cached);}
        h.succeed();
    }
    @GameTest(template="empty") public static void failedCommissionUpgradeLeavesNoPartialInvestment(GameTestHelper h) {
        var stack=target();var before=stack.save(new CompoundTag());
        var random=new LegacyRandomSource(1L) {
            private int calls;
            @Override public int nextInt(int bound) {if(calls++>0)throw new IllegalStateException("Fixture provider failure");return 0;}
        };
        rejected(h,()->OrbUpgrades.applyRandom(stack,h.getLevel().registryAccess(),random,2));
        h.assertTrue(before.equals(stack.save(new CompoundTag())),"Failure committed partial upgrades or provenance");h.succeed();
    }
    @GameTest(template="empty") public static void stagedCommissionCannotOverwriteArrivingItemData(GameTestHelper h) {
        var stack=target();
        var random=new LegacyRandomSource(1L) {
            @Override public int nextInt(int bound) {stack.getOrCreateTag().putString("arrived_after_staging","keep");return 0;}
        };
        rejected(h,()->OrbUpgrades.applyRandom(stack,h.getLevel().registryAccess(),random,1));
        var expected=target();expected.getOrCreateTag().putString("arrived_after_staging","keep");
        h.assertTrue(expected.save(new CompoundTag()).equals(stack.save(new CompoundTag())),"Stale commit overwrote new item state");h.succeed();
    }
    @GameTest(template="empty") public static void successfulCommissionPersistsNativeCountsAndUnrelatedData(GameTestHelper h) {
        var stack=target();var access=h.getLevel().registryAccess();
        int applied=OrbUpgrades.applyRandom(stack,access,new LegacyRandomSource(1L),2);
        var entries=com.blueeyespark.schoolequipment.bridge.iron.NativeUpgradeEntries.read(OrbUpgrades.read(stack,access),access);
        h.assertTrue(applied==2&&entries.stream().mapToInt(e->e.count()).sum()==2
            &&stack.getCount()==1&&stack.getTag().getString("unrelated_provider_data").equals("preserve"),"Native upgrade commit lost counts or provider data");
        var before=stack.save(new CompoundTag());
        h.assertTrue(OrbUpgrades.applyRandom(stack,access,new LegacyRandomSource(1L),Integer.MAX_VALUE)==0
            &&before.equals(stack.save(new CompoundTag())),"Unbounded commission request changed the item");h.succeed();
    }
    @GameTest(template="empty") public static void unresolvedExistingUpgradeCannotBeReplacedByFreshCommission(GameTestHelper h) {
        var stack=target();var root=new CompoundTag();var counts=new CompoundTag();
        counts.putInt("missing_provider:old_investment",1);root.put(UpgradeData.UPGRADES,counts);
        root.putString(UpgradeData.SLOT,"head");stack.getOrCreateTag().put(UpgradeData.NBT,root);
        var before=stack.save(new CompoundTag());
        rejected(h,()->OrbUpgrades.applyRandom(stack,h.getLevel().registryAccess(),new LegacyRandomSource(1L),2));
        h.assertTrue(before.equals(stack.save(new CompoundTag())),"Unresolved native investment was rewritten or discarded");h.succeed();
    }
}
