package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.iron.NativeOrbDefinitions;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class NativeOrbDefinitionGameTests {
    @GameTest(template="empty") public static void everyNativeModifierIsPreserved(GameTestHelper h) {
        var registry=h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
        var snapshot=NativeOrbDefinitions.snapshot(h.getLevel().registryAccess());
        h.assertTrue(snapshot.rejected().isEmpty()&&snapshot.definitions().size()==registry.size()&&registry.size()>10,
                "Native/addon modifier census incomplete");
        for(var entry:snapshot.definitions()) {
            var nativeType=registry.get(entry.id());
            h.assertTrue(nativeType!=null&&nativeType.amount()==entry.amount()&&nativeType.operation()==entry.operation()
                    &&net.minecraftforge.registries.ForgeRegistries.ATTRIBUTES.getKey(nativeType.attribute().value()).equals(entry.attribute()),
                    "Exact native modifier changed: "+entry.id());
        }
        boolean immutable=false;try{snapshot.definitions().clear();}catch(UnsupportedOperationException expected){immutable=true;}
        h.assertTrue(immutable&&NativeOrbDefinitions.snapshot(null).definitions().isEmpty(),"Mutable snapshot or stale fallback");
        h.succeed();
    }

    @GameTest(template="empty") public static void invalidModifierCannotHideValidDefinitions(GameTestHelper h) {
        var live=h.getLevel().registryAccess().registryOrThrow(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
        var nativeType=live.holders().findFirst().orElseThrow().value();
        var key=net.minecraft.resources.ResourceKey.<io.redspace.ironsspellbooks.item.armor.UpgradeOrbType>createRegistryKey(
                new net.minecraft.resources.ResourceLocation("school_equipment_complements","definition_fixture"));
        var registry=new net.minecraft.core.MappedRegistry<>(key,com.mojang.serialization.Lifecycle.stable(),false);
        var good=new net.minecraft.resources.ResourceLocation("school_equipment_complements","valid_modifier");
        var bad=new net.minecraft.resources.ResourceLocation("school_equipment_complements","invalid_modifier");
        net.minecraft.core.Registry.register(registry,good,nativeType);
        net.minecraft.core.Registry.register(registry,bad,new io.redspace.ironsspellbooks.item.armor.UpgradeOrbType(
                nativeType.attribute(),Double.NaN,nativeType.operation(),nativeType.containerItem()));
        registry.freeze();
        var snapshot=NativeOrbDefinitions.fromRegistry(registry);
        h.assertTrue(snapshot.definitions().size()==1&&snapshot.definitions().get(0).id().equals(good)
                &&snapshot.rejected().equals(java.util.Set.of(bad)),"Unsafe modifier hid valid evidence or gained a fabricated value");
        boolean immutable=false;try{snapshot.rejected().clear();}catch(UnsupportedOperationException expected){immutable=true;}
        h.assertTrue(immutable&&registry.size()==2,"Rejected evidence was mutable or native registry changed");
        h.succeed();
    }
}
