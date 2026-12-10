package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.iron.*;
import com.blueeyespark.schoolequipment.bridge.iron.upgrade.*;
import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import io.redspace.ironsspellbooks.gui.arcane_anvil.ArcaneAnvilMenu;
import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.*;

/** The same operations run against the real modern and historical full mods. */
public final class PortableUpgradeOperationsChecks {
    private PortableUpgradeOperationsChecks(){}
    private static ItemStack target(){var stack=new ItemStack(Items.DIAMOND_HELMET);stack.getOrCreateTag().putString("fixture_unrelated","keep");return stack;}
    public static void everyRegisteredOrbUsesNativeWriter(GameTestHelper h){
        var access=h.getLevel().registryAccess();var registry=UpgradeOrbTypeRegistry.registryOrThrow(access);int checked=0;
        var ids=Set.copyOf(NativeOrbCatalog.ids(access));
        for(var holder:registry.holders().toList()){
            var stack=target();var id=holder.key().location();
            UpgradeData.NONE.addUpgrade(stack,holder,"head");
            var result=NativeUpgradeState.read(stack,access);
            h.assertTrue(result.counts().equals(Map.of(id,1))&&stack.getTag().getString("fixture_unrelated").equals("keep"),"Native writer changed exact identity/count or unrelated data");
            var example=OrbUpgrades.reagentExample(holder,access);
            if(!example.isEmpty())h.assertTrue(OrbUpgrades.resolveOrb(example,access).flatMap(Holder::unwrapKey).map(k->k.location().equals(id)).orElse(false),"Native reagent resolved as another definition");
            checked++;
        }
        h.assertTrue(checked==ids.size()&&checked>10&&ids.equals(NativeOrbCatalog.ids(access)),"Writer omitted native definitions or changed native registrations");h.succeed();
    }
    public static void realAnvilRetainsInvestment(GameTestHelper h){
        var access=h.getLevel().registryAccess();
        var holder=UpgradeOrbTypeRegistry.registryOrThrow(access).holders().filter(v->!OrbUpgrades.reagentExample(v,access).isEmpty()).findFirst().orElseThrow();
        var stack=target();UpgradeData.NONE.addUpgrade(stack,holder,"head");
        var before=stack.save(new CompoundTag());var player=h.makeMockPlayer();
        var menu=new ArcaneAnvilMenu(0,player.getInventory(),ContainerLevelAccess.NULL);
        menu.getSlot(0).set(stack);menu.getSlot(1).set(OrbUpgrades.reagentExample(holder,access));menu.createResult();
        var output=menu.getSlot(2).getItem();var id=holder.key().location();
        h.assertTrue(!output.isEmpty()&&NativeUpgradeState.read(output,access).counts().equals(Map.of(id,2)),"Real native anvil failed to preserve and increment investment");
        h.assertTrue(before.equals(stack.save(new CompoundTag()))&&output.getTag().getString("fixture_unrelated").equals("keep"),"Anvil preview changed source data");h.succeed();
    }
    public static void commissionAndInvalidWritesAreAtomic(GameTestHelper h){
        var access=h.getLevel().registryAccess();var stack=target();
        h.assertTrue(OrbUpgrades.applyRandom(stack,access,RandomSource.create(173),2)==2&&NativeUpgradeState.read(stack,access).total()==2,"Commission did not use the native writer");
        var before=stack.save(new CompoundTag());var holder=UpgradeOrbTypeRegistry.registryOrThrow(access).holders().findFirst().orElseThrow();
        boolean rejected=false;
        try{OrbUpgrades.read(stack,access).addUpgrade(stack,holder,"");}catch(RuntimeException expected){rejected=true;}
        h.assertTrue(rejected&&before.equals(stack.save(new CompoundTag())),"Invalid native slot partially changed target");
        var malformed=target();malformed.getOrCreateTag().putString(NativeOrbCatalog.usesDatapackRegistry()?"irons_spellbooks:upgrade_data":"ISBUpgrades","invalid");
        var original=malformed.save(new CompoundTag());rejected=false;
        try{OrbUpgrades.applyRandom(malformed,access,RandomSource.create(1),2);}catch(RuntimeException expected){rejected=true;}
        h.assertTrue(rejected&&original.equals(malformed.save(new CompoundTag())),"Malformed investment became fresh commission capacity");h.succeed();
    }
    public static void nativeAttributesUseEffectiveCapsWithoutRewritingInvestment(GameTestHelper h){
        var access=h.getLevel().registryAccess();
        var holder=UpgradeOrbTypeRegistry.registryOrThrow(access).holders().filter(v->OrbUpgrades.cap(v.value())>0&&v.value().amount()>0&&
            com.blueeyespark.schoolequipment.upgrade.OrbLimits.rule(OrbUpgrades.id(v.value()).toString()).category()==com.blueeyespark.schoolequipment.upgrade.OrbLimits.Category.SCHOOL_POWER).findFirst().orElseThrow();
        int cap=OrbUpgrades.cap(holder.value());var stack=target();var data=new UpgradeData(Map.of(holder,cap+3),"head");
        Object nativeData=data.nativeUpgradeData();
        try{var nativeApi=Class.forName("io.redspace.ironsspellbooks."+(NativeOrbCatalog.usesDatapackRegistry()?"api.item.":"capabilities.magic.")+"UpgradeData");
            nativeApi.getMethod(NativeOrbCatalog.usesDatapackRegistry()?"set":"setUpgradeData",ItemStack.class,nativeApi).invoke(null,stack,nativeData);}
        catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
        var before=stack.save(new CompoundTag());var attribute=holder.value().attribute().value();
        double amount=stack.getAttributeModifiers(EquipmentSlot.HEAD).get(attribute).stream().mapToDouble(v->v.getAmount()).sum();
        h.assertTrue(Math.abs(amount-cap*holder.value().amount())<1E-6,"Real native attribute hook did not apply effective orb cap");
        h.assertTrue(before.equals(stack.save(new CompoundTag()))&&NativeUpgradeState.read(stack,access).total()==cap+3,"Effective caps rewrote saved investment");h.succeed();
    }
}
