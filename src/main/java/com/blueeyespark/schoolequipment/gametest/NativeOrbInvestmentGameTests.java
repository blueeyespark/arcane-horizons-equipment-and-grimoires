package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import io.redspace.ironsspellbooks.api.item.UpgradeData;
import io.redspace.ironsspellbooks.gui.arcane_anvil.ArcaneAnvilMenu;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class NativeOrbInvestmentGameTests {
    private static ItemStack orb(GameTestHelper h) {
        var access=h.getLevel().registryAccess();
        return access.registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY).holders()
            .map(v->OrbUpgrades.reagentExample(v,access)).filter(v->!v.isEmpty()).findFirst().orElseThrow();
    }
    private static CompoundTag root(CompoundTag counts) {
        var root=new CompoundTag();root.put(UpgradeData.UPGRADES,counts);root.putString(UpgradeData.SLOT,"head");return root;
    }
    private static void noOutput(GameTestHelper h,ItemStack base,ItemStack reagent) {
        var before=base.save(new CompoundTag());var reagentBefore=reagent.save(new CompoundTag());
        var menu=new ArcaneAnvilMenu(930,h.makeMockPlayer().getInventory(),ContainerLevelAccess.NULL);
        menu.getSlot(0).set(base);menu.getSlot(1).set(reagent);menu.createResult();
        h.assertTrue(menu.getSlot(2).getItem().isEmpty()&&before.equals(base.save(new CompoundTag()))
            &&reagentBefore.equals(reagent.save(new CompoundTag())),"Unsafe investment became an anvil output or changed an input");
    }
    @GameTest(template="empty") public static void malformedInvestmentCannotReachNativeOrbPreview(GameTestHelper h) {
        var registry=h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
        var ids=registry.keySet().stream().sorted(java.util.Comparator.comparing(Object::toString)).limit(2).toList();
        for(int variant=0;variant<6;variant++) {
            var base=new ItemStack(Items.DIAMOND_HELMET);var counts=new CompoundTag();var root=root(counts);
            switch(variant) {
                case 0 -> base.getOrCreateTag().putString(UpgradeData.NBT,"invalid root");
                case 1 -> {root.putString(UpgradeData.UPGRADES,"invalid map");base.getOrCreateTag().put(UpgradeData.NBT,root);}
                case 2 -> {counts.putInt(ids.get(0).toString(),-1);root.put(UpgradeData.UPGRADES,counts);base.getOrCreateTag().put(UpgradeData.NBT,root);}
                case 3 -> {counts.putString(ids.get(0).toString(),"1");root.put(UpgradeData.UPGRADES,counts);base.getOrCreateTag().put(UpgradeData.NBT,root);}
                case 4 -> {counts.putInt(ids.get(0).toString(),Integer.MAX_VALUE);counts.putInt(ids.get(1).toString(),1);root.put(UpgradeData.UPGRADES,counts);base.getOrCreateTag().put(UpgradeData.NBT,root);}
                case 5 -> {for(int i=0;i<257;i++)counts.putInt("missing:orb_"+i,1);root.put(UpgradeData.UPGRADES,counts);base.getOrCreateTag().put(UpgradeData.NBT,root);}
            }
            noOutput(h,base,orb(h));
            var tooltip=new java.util.ArrayList<net.minecraft.network.chat.Component>();
            var retained=net.minecraft.network.chat.Component.literal("Provider contribution detail");tooltip.add(retained);
            var before=base.save(new CompoundTag());
            com.blueeyespark.schoolequipment.upgrade.OrbTooltipEvents.tooltip(
                new net.minecraftforge.event.entity.player.ItemTooltipEvent(base,h.makeMockPlayer(),tooltip,TooltipFlag.Default.NORMAL));
            h.assertTrue(tooltip.contains(retained)&&tooltip.stream().anyMatch(line->line.getString().contains("Upgrade details unavailable"))
                &&before.equals(base.save(new CompoundTag())),"Unavailable tooltip inspection removed provider information or changed saved investment");
        }
        h.succeed();
    }
    @GameTest(template="empty") public static void removedAddonInvestmentCannotBePartiallyRewritten(GameTestHelper h) {
        var registry=h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
        var id=registry.keySet().iterator().next();
        var counts=new CompoundTag();counts.putInt(id.toString(),2);counts.putInt("removed_addon:retained_orb",3);
        var base=new ItemStack(Items.DIAMOND_HELMET);base.getOrCreateTag().put(UpgradeData.NBT,root(counts));
        noOutput(h,base,orb(h));h.succeed();
    }
    @GameTest(template="empty") public static void rejectedPreviewDoesNotPoisonReplacementEquipment(GameTestHelper h) {
        var menu=new ArcaneAnvilMenu(931,h.makeMockPlayer().getInventory(),ContainerLevelAccess.NULL);
        var invalid=new ItemStack(Items.DIAMOND_HELMET);invalid.getOrCreateTag().putString(UpgradeData.NBT,"invalid root");
        menu.getSlot(0).set(invalid);menu.getSlot(1).set(orb(h));menu.createResult();
        h.assertTrue(menu.getSlot(2).getItem().isEmpty(),"Malformed preview was not cleared");
        var valid=new ItemStack(Items.DIAMOND_HELMET);valid.getOrCreateTag().putString("provider_tag","keep");
        var before=valid.save(new CompoundTag());menu.getSlot(0).set(valid);menu.createResult();
        var output=menu.getSlot(2).getItem();
        h.assertTrue(!output.isEmpty()&&OrbUpgrades.read(output,h.getLevel().registryAccess()).getTotalUpgrades()==1
            &&output.getTag().getString("provider_tag").equals("keep")&&before.equals(valid.save(new CompoundTag())),
            "Rejected preview poisoned a valid replacement or changed source data");h.succeed();
    }
    @GameTest(template="empty") public static void coldNativeCachePreservesValidExistingInvestment(GameTestHelper h) {
        var access=h.getLevel().registryAccess();
        var holder=access.registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY).holders()
            .filter(v->!OrbUpgrades.reagentExample(v,access).isEmpty()).findFirst().orElseThrow();
        var counts=new CompoundTag();counts.putInt(holder.unwrapKey().orElseThrow().location().toString(),1);
        var base=new ItemStack(Items.DIAMOND_HELMET);base.getOrCreateTag().put(UpgradeData.NBT,root(counts));
        var before=base.save(new CompoundTag());var cache=io.redspace.ironsspellbooks.api.backwards_compat.UpgradeTypeCache.CACHE;
        var cached=new java.util.HashMap<>(cache);
        try {
            cache.clear();var player=h.makeMockPlayer();var menu=new ArcaneAnvilMenu(932,player.getInventory(),ContainerLevelAccess.NULL);
            try {
                var owner=ArcaneAnvilMenu.class.getDeclaredField("sec$menuPlayer");owner.setAccessible(true);
                var reader=ArcaneAnvilMenu.class.getDeclaredMethod("sec$registryAccess");reader.setAccessible(true);
                h.assertTrue(owner.get(menu)==player&&reader.invoke(menu)==player.level().registryAccess(),"Anvil lost the menu player's registry context");
            } catch(ReflectiveOperationException missingContext){throw new IllegalStateException(missingContext);}
            menu.getSlot(0).set(base);menu.getSlot(1).set(OrbUpgrades.reagentExample(holder,access));menu.createResult();
            var output=menu.getSlot(2).getItem();
            h.assertTrue(!output.isEmpty()&&OrbUpgrades.read(output,access).getTotalUpgrades()==2
                &&before.equals(base.save(new CompoundTag()))&&cache.isEmpty(),"Cold cache lost native investment, changed input or was globally repaired");
        } finally {cache.clear();cache.putAll(cached);}
        h.succeed();
    }
}
